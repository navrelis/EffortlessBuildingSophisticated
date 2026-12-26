#requires -Version 7.0
<#
    Helper functions for scripts/test-all-versions.ps1. Dot-sourced by the main script; not meant to be run
    directly. Kept in its own file purely for readability - nothing here is reused anywhere else.

    Process-safety rules these helpers exist to enforce (see docs/TESTING.md):
      - every gradlew invocation passes --no-daemon (never starts a daemon, never needs `gradlew --stop`, which
        would kill every daemon of that Gradle version on the machine, including other agents' builds)
      - every started process is tracked in $script:TrackedProcesses and only ITS OWN tracked PIDs are ever
        killed - by PID, via taskkill /T /F (kills that process's own tree), never by name/pattern matching
      - nothing here touches versions/1.21.4 or versions/1.20.4, and nothing here matches processes by name
        (which could accidentally hit another project's Java processes) - only PIDs this script itself started
#>

Set-StrictMode -Version Latest

# ---------------------------------------------------------------------------------------------------------------
# Process tracking - every process we Start() goes in here so timeout/Ctrl+C/finally can clean it up by PID only.
# ---------------------------------------------------------------------------------------------------------------

$script:TrackedProcesses = [System.Collections.Generic.List[System.Diagnostics.Process]]::new()

function Register-TrackedProcess {
    param([Parameter(Mandatory)][System.Diagnostics.Process]$Process)
    $script:TrackedProcesses.Add($Process)
}

function Unregister-TrackedProcess {
    param([Parameter(Mandatory)][System.Diagnostics.Process]$Process)
    [void]$script:TrackedProcesses.Remove($Process)
}

function Stop-ProcessTree {
    <#
        Kills exactly one process tree by PID (taskkill /T kills the given PID and everything it spawned -
        cmd.exe -> gradlew.bat -> java.exe). Never touches any other process. Safe to call on an already-exited
        process (taskkill just reports "not found", which we ignore).
    #>
    param([Parameter(Mandatory)][int]$ProcessId)
    try {
        & taskkill.exe /PID $ProcessId /T /F 2>&1 | Out-Null
    } catch {
        # Process already gone, or taskkill unavailable - nothing more we can do for this one PID.
    }
}

function Stop-AllTrackedProcesses {
    <# Called from the main script's finally block and from the Ctrl+C handler. Kills only what WE started. #>
    foreach ($proc in @($script:TrackedProcesses)) {
        try {
            if (-not $proc.HasExited) {
                Write-Host "  (cleanup) stopping tracked process PID $($proc.Id) ..." -ForegroundColor DarkYellow
                Stop-ProcessTree -ProcessId $proc.Id
            }
        } catch {
            # Process object may already be disposed - fine, ignore.
        }
    }
    $script:TrackedProcesses.Clear()
}

# ---------------------------------------------------------------------------------------------------------------
# Gradle process launch. Output is redirected to a log file by cmd.exe itself (`> log 2>&1`), not by .NET pipes -
# this lets us ALSO redirect stdin for the server "stop" command without juggling async output-read events.
# ---------------------------------------------------------------------------------------------------------------

function Start-GradleProcess {
    <#
        Launches "cmd.exe /c <gradlewBat> <TaskArgs...> > <LogPath> 2>&1". TaskArgs is a real string ARRAY
        (one Gradle CLI token per element, e.g. @('build','--no-daemon','--stacktrace')) added one at a time to
        ProcessStartInfo.ArgumentList, which lets .NET do Win32 argv quoting/escaping per element - this is
        what makes an already-quoted path (e.g. an --init-script argument with a space in it) come through
        intact instead of getting mangled by hand-rolled string concatenation.

        -JavaHome (from Resolve-LoaderGradleJdk) sets JAVA_HOME for this child process only (its own
        ProcessStartInfo environment), so gradlew runs Gradle on the JDK the loader folder asks for; this script's
        own environment and every other process keep theirs. Empty = inherit JAVA_HOME unchanged.
    #>
    param(
        [Parameter(Mandatory)][string]$LoaderDir,
        [Parameter(Mandatory)][string[]]$TaskArgs,
        [Parameter(Mandatory)][string]$LogPath,
        [switch]$RedirectInput,
        [string]$JavaHome
    )
    $gradlewBat = Join-Path $LoaderDir 'gradlew.bat'
    if (-not (Test-Path $gradlewBat)) {
        throw "gradlew.bat not found at '$gradlewBat'."
    }

    $psi = [System.Diagnostics.ProcessStartInfo]::new()
    $psi.FileName = 'cmd.exe'
    $psi.WorkingDirectory = $LoaderDir
    $psi.UseShellExecute = $false
    $psi.CreateNoWindow = $true
    $psi.RedirectStandardInput = [bool]$RedirectInput
    if ($JavaHome) {
        $psi.Environment['JAVA_HOME'] = $JavaHome
    }
    [void]$psi.ArgumentList.Add('/c')
    [void]$psi.ArgumentList.Add($gradlewBat)
    foreach ($a in $TaskArgs) { [void]$psi.ArgumentList.Add($a) }
    [void]$psi.ArgumentList.Add('>')
    [void]$psi.ArgumentList.Add($LogPath)
    [void]$psi.ArgumentList.Add('2>&1')

    $proc = [System.Diagnostics.Process]::new()
    $proc.StartInfo = $psi
    [void]$proc.Start()
    Register-TrackedProcess -Process $proc
    return $proc
}

function Wait-GradleProcess {
    <#
        Synchronous wait for build/gametest/smoke. Ends the wait early when
          - the timeout elapses (-TimeoutMinutes), or
          - -StallMinutes > 0 and -WatchPath (the stage's console log) has not grown for that long while the process
            still runs (no-progress watchdog: a hung game test server stops logging long before the stage timeout).
        Either way it first saves thread dumps of every Java process in the stage's own process tree into -DumpDir
        (Save-ThreadDumps; none when -DumpDir is empty), then kills the tree. Returns
        { TimedOut (also true for a stall); Stalled; ExitCode; ThreadDumps (file paths) }.
    #>
    param(
        [Parameter(Mandatory)][System.Diagnostics.Process]$Process,
        [Parameter(Mandatory)][double]$TimeoutMinutes,
        [double]$StallMinutes = 0,
        [string]$WatchPath,
        [string]$DumpDir,
        [string]$DumpPrefix = 'stage',
        [int]$DumpRounds = 2,
        [int]$DumpIntervalSeconds = 15,
        [int]$PollMilliseconds = 2000
    )
    $deadline = (Get-Date).AddMinutes([Math]::Max(0.05, $TimeoutMinutes))
    $lastLength = -1L
    $lastGrowth = Get-Date
    $reason = $null
    while (-not $Process.WaitForExit($PollMilliseconds)) {
        $now = Get-Date
        if ($now -ge $deadline) { $reason = 'timeout'; break }
        if ($StallMinutes -gt 0 -and $WatchPath) {
            $length = Get-LogBaselineLength -Path $WatchPath
            if ($length -ne $lastLength) {
                $lastLength = $length
                $lastGrowth = $now
            } elseif (($now - $lastGrowth).TotalMinutes -ge $StallMinutes) {
                $reason = 'stall'
                break
            }
        }
    }
    $dumps = @()
    if ($reason) {
        if ($DumpDir) {
            $dumps = @(Save-ThreadDumps -RootProcessId $Process.Id -OutDir $DumpDir -Prefix $DumpPrefix -Rounds $DumpRounds -IntervalSeconds $DumpIntervalSeconds)
        }
        Stop-ProcessTree -ProcessId $Process.Id
        # Give the kill a moment to land so ExitCode below doesn't throw on a still-live handle.
        try { $Process.WaitForExit(5000) | Out-Null } catch {}
    }
    $exitCode = $null
    try { $exitCode = $Process.ExitCode } catch { $exitCode = -1 }
    Unregister-TrackedProcess -Process $Process
    return [pscustomobject]@{ TimedOut = [bool]$reason; Stalled = ($reason -eq 'stall'); ExitCode = $exitCode; ThreadDumps = $dumps }
}

function Format-WaitFailure {
    <# "timed out after N min" / "no output for N min (stalled), killed", plus the thread dump file names. #>
    param([Parameter(Mandatory)]$Wait, [double]$TimeoutMinutes, [double]$StallMinutes)
    $text = if ($Wait.Stalled) { "no output for $StallMinutes min (stalled), killed" } else { "timed out after $TimeoutMinutes min" }
    $dumps = @($Wait.ThreadDumps)
    if ($dumps.Count -gt 0) {
        $text += "; thread dumps: $(($dumps | ForEach-Object { Split-Path -Leaf $_ }) -join ', ')"
    }
    return $text
}

function Get-ProcessDescendants {
    <# Every process below $RootId in the parent chain (children, grandchildren, ...), from Win32_Process or from
       -ProcessTable (objects with ProcessId and ParentProcessId; offline tests). Only ever used on a process tree
       this script started itself. #>
    param([Parameter(Mandatory)][int]$RootId, [object[]]$ProcessTable)
    if ($null -eq $ProcessTable) {
        $ProcessTable = @(Get-CimInstance Win32_Process -ErrorAction SilentlyContinue)
    }
    $byParent = @{}
    foreach ($p in $ProcessTable) {
        $parent = [int]$p.ParentProcessId
        if (-not $byParent.ContainsKey($parent)) { $byParent[$parent] = [System.Collections.Generic.List[object]]::new() }
        $byParent[$parent].Add($p)
    }
    $result = [System.Collections.Generic.List[object]]::new()
    $seen = [System.Collections.Generic.HashSet[int]]::new()
    $queue = [System.Collections.Generic.Queue[int]]::new()
    $queue.Enqueue($RootId)
    [void]$seen.Add($RootId)
    while ($queue.Count -gt 0) {
        $current = $queue.Dequeue()
        if (-not $byParent.ContainsKey($current)) { continue }
        foreach ($child in $byParent[$current]) {
            $childId = [int]$child.ProcessId
            if ($seen.Add($childId)) {
                $result.Add($child)
                $queue.Enqueue($childId)
            }
        }
    }
    return @($result)
}

function Get-JavaProcessKind {
    <# 'game' (a Minecraft dev runtime: Loom dev launch, FML/NeoForge/ModLauncher boot), 'gradle' (the Gradle wrapper
       client or the single-use daemon), else 'java' - only used to name the dump files. #>
    param([AllowEmptyString()][string]$CommandLine)
    if ($CommandLine -match 'devlaunchinjector|fabric\.dli|cpw\.mods|net\.minecraftforge\.bootstrap|net\.neoforged\.|BootstrapLauncher|--gameDir|net\.fabricmc\.loader') { return 'game' }
    if ($CommandLine -match 'GradleWrapperMain|org\.gradle\.|GradleDaemon|gradle-launcher') { return 'gradle' }
    return 'java'
}

function Save-ThreadDumps {
    <#
        Evidence for a hung stage, taken right before the kill: -Rounds thread dumps, -IntervalSeconds apart, of every
        java.exe below -RootProcessId (the stage's own cmd.exe: Gradle client, Gradle daemon, game JVM), with
        "jcmd <pid> Thread.print -l" (jstack -l as fallback) of the JDK that runs that process (its bin folder). Each
        file starts with the process's command line. The tool is bounded by -JcmdTimeoutSeconds and killed (by its own
        PID) if it does not return. Returns the dump file paths; never throws.
    #>
    param(
        [Parameter(Mandatory)][int]$RootProcessId,
        [Parameter(Mandatory)][string]$OutDir,
        [string]$Prefix = 'stage',
        [int]$Rounds = 2,
        [int]$IntervalSeconds = 15,
        [int]$JcmdTimeoutSeconds = 30
    )
    $files = [System.Collections.Generic.List[string]]::new()
    try {
        New-Item -ItemType Directory -Path $OutDir -Force -WhatIf:$false | Out-Null
        for ($round = 1; $round -le [Math]::Max(1, $Rounds); $round++) {
            if ($round -gt 1) { Start-Sleep -Seconds $IntervalSeconds }
            $javas = @(Get-ProcessDescendants -RootId $RootProcessId | Where-Object { $_.Name -eq 'java.exe' })
            foreach ($java in $javas) {
                $kind = Get-JavaProcessKind -CommandLine ([string]$java.CommandLine)
                $file = Join-Path $OutDir ('{0}.threaddump-{1}-pid{2}-round{3}.txt' -f $Prefix, $kind, $java.ProcessId, $round)
                $header = "# $(Get-Date -Format o) pid $($java.ProcessId) ($kind)`n# $($java.CommandLine)`n"
                $binDir = if ($java.ExecutablePath) { Split-Path -Parent $java.ExecutablePath } else { $null }
                $tool = @('jcmd.exe', 'jstack.exe') | ForEach-Object { if ($binDir) { Join-Path $binDir $_ } } |
                    Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
                if (-not $tool) {
                    Set-Content -LiteralPath $file -Value ($header + "# no jcmd/jstack next to $($java.ExecutablePath)") -Encoding utf8
                    $files.Add($file)
                    continue
                }
                $toolArgs = if ($tool -like '*jcmd.exe') { @("$($java.ProcessId)", 'Thread.print', '-l') } else { @('-l', "$($java.ProcessId)") }
                $raw = "$file.raw"
                $dumper = Start-Process -FilePath $tool -ArgumentList $toolArgs -NoNewWindow -PassThru `
                    -RedirectStandardOutput $raw -RedirectStandardError "$raw.err"
                if (-not $dumper.WaitForExit($JcmdTimeoutSeconds * 1000)) {
                    Stop-ProcessTree -ProcessId $dumper.Id
                    $header += "# $(Split-Path -Leaf $tool) did not return within $JcmdTimeoutSeconds s (killed)`n"
                }
                $body = ''
                foreach ($part in @($raw, "$raw.err")) {
                    if (Test-Path -LiteralPath $part) {
                        $body += (Get-Content -LiteralPath $part -Raw -ErrorAction SilentlyContinue)
                        Remove-Item -LiteralPath $part -Force -ErrorAction SilentlyContinue
                    }
                }
                Set-Content -LiteralPath $file -Value ($header + $body) -Encoding utf8
                $files.Add($file)
            }
        }
    } catch {
        Write-Warning "Thread dumps incomplete: $($_.Exception.Message)"
    }
    return @($files)
}

# ---------------------------------------------------------------------------------------------------------------
# Log polling - used for server "Done (" / client "logged in with entity id" waits, without re-reading the whole
# file from scratch every poll.
# ---------------------------------------------------------------------------------------------------------------

function Get-LogBaselineLength {
    <#
        Byte length of $Path right now, or 0 if it doesn't exist yet. Call this immediately BEFORE starting the
        next gradlew run/server/client process, and pass the result as Wait-ForLogPattern's -BaselineLength - see
        that function's own comment for why this is needed (a previous stage's run/logs/latest.log can still be
        sitting there, unrotated, when the new process's log-pattern wait starts polling).
    #>
    param([Parameter(Mandatory)][string]$Path)
    try {
        if (Test-Path -LiteralPath $Path) { return (Get-Item -LiteralPath $Path).Length }
    } catch {
        # Vanishes/locked between Test-Path and Get-Item - treat as "nothing there yet".
    }
    return 0
}

function Wait-ForLogPattern {
    <#
        Polls $Path (created late - e.g. run/logs/latest.log doesn't exist until the game starts logging) for a
        line matching $Pattern, up to $TimeoutMinutes. Returns the matched line, or $null on timeout. Also stops
        early (returns $null) if $Process exits before the pattern shows up.

        -BaselineLength (byte length of $Path immediately BEFORE the new process was started, via
        Get-LogBaselineLength - 0 if the file didn't exist yet) exists to close a real race: run/logs/latest.log
        gets rotated away by log4j2 (renamed into a dated .log.gz, replaced by a fresh, much smaller file) when a
        new session starts logging, but that rotation happens on the NEW game JVM's own log4j2 init - which can
        lag well behind this wait's first poll (gradlew.bat itself has to start, resolve/launch the game JVM,
        etc). Scanning the WHOLE file from byte 0 on every poll, as this used to do unconditionally, could then
        match a line already sitting in the STILL-UNROTATED previous run's latest.log (e.g. a stale "logged in
        with entity id" from an earlier client stage, or a stale "Done (" from an earlier server stage) before
        the new process has logged anything at all - a false-positive "reached the join line"/"server ready"
        long before this run's own game state actually got there.

        Fix: content at or before byte offset $BaselineLength is treated as stale and never scanned - matches
        only ever come from bytes written after the new process's launch. $BaselineLength is captured as an
        exact file-length snapshot (Get-LogBaselineLength) taken before anything new is written, so seeking to
        it always lands exactly on a line boundary (the true end-of-file at capture time) - never mid-line -
        which is what makes seek-and-scan-the-rest safe without any extra bookkeeping for a partial leading
        line. If the file's current length ever drops below the tracked offset, that IS the rotation happening
        (the old file was replaced by a smaller new one), so the offset resets to 0 and the new file is scanned
        from its own start onward. This handles both shapes seen in practice: pure in-place appending (offset
        never moves; the stale prefix is just permanently skipped) and rotate-then-grow (offset resets to 0 the
        first time the file is observed shorter than it was pre-launch). Re-reads the tail on every poll rather
        than keeping a live stream position across polls - log files here are at most a few MB and this only
        runs for a few minutes at a 2s poll interval, so this is cheap enough to not be worth a stickier
        offset-tracking scheme.
    #>
    param(
        [Parameter(Mandatory)][string]$Path,
        [Parameter(Mandatory)][string]$Pattern,
        [Parameter(Mandatory)][int]$TimeoutMinutes,
        [System.Diagnostics.Process]$Process,
        [int]$PollSeconds = 2,
        [long]$BaselineLength = 0
    )
    $staleOffset = [Math]::Max(0, $BaselineLength)
    $deadline = (Get-Date).AddMinutes($TimeoutMinutes)
    while ((Get-Date) -lt $deadline) {
        if (Test-Path -LiteralPath $Path) {
            try {
                $stream = [System.IO.File]::Open($Path, [System.IO.FileMode]::Open, [System.IO.FileAccess]::Read, [System.IO.FileShare]::ReadWrite)
                try {
                    if ($stream.Length -lt $staleOffset) {
                        # Shorter than it was before launch: log4j2 rotated it away and started a fresh file: the
                        # whole thing (from here on, including this and every later poll) is new content.
                        $staleOffset = 0
                    }
                    if ($staleOffset -gt 0) {
                        [void]$stream.Seek($staleOffset, [System.IO.SeekOrigin]::Begin)
                    }
                    $reader = [System.IO.StreamReader]::new($stream)
                    $content = $reader.ReadToEnd()
                    foreach ($line in ($content -split "`r?`n")) {
                        if ($line -match $Pattern) {
                            return $line
                        }
                    }
                } finally {
                    $stream.Dispose()
                }
            } catch {
                # File locked mid-write by the JVM for an instant, or mid-rotation - just retry next poll.
            }
        }
        if ($Process -and $Process.HasExited) {
            return $null
        }
        Start-Sleep -Seconds $PollSeconds
    }
    return $null
}

# ---------------------------------------------------------------------------------------------------------------
# Gradle JDK per loader folder. Each loader folder names the JDK its Gradle needs in gradle.properties
# (ci_gradle_jdk=<n>, the same key .github/workflows/build.yml reads: 21 up to 1.21.11, 25 for 26.x). Resolution:
# the environment variable SB_JDK_<n> (a JDK home), then a Gradle-provisioned JDK <GRADLE_USER_HOME or
# ~/.gradle>/jdks/*-<n>-* (e.g. eclipse_adoptium-25-amd64-windows.2), then the default JAVA_HOME if it is JDK <n>.
# Nothing found = an error the stage reports; nothing is ever set globally (Start-GradleProcess -JavaHome).
# ---------------------------------------------------------------------------------------------------------------

function Get-GradleJdkRequirement {
    <# The ci_gradle_jdk=<n> of <LoaderDir>/gradle.properties as an int, or $null (no file, no key, not a number). #>
    param([Parameter(Mandatory)][string]$LoaderDir)
    $props = Join-Path $LoaderDir 'gradle.properties'
    if (-not (Test-Path -LiteralPath $props)) { return $null }
    foreach ($line in (Get-Content -LiteralPath $props -ErrorAction SilentlyContinue)) {
        if ($line -match '^\s*ci_gradle_jdk\s*[=:]\s*(\d+)\s*$') { return [int]$Matches[1] }
    }
    return $null
}

function Test-JavaHome {
    <# True if $JavaHome is a JDK/JRE home with a java launcher in bin/. #>
    param([string]$JavaHome)
    if ([string]::IsNullOrWhiteSpace($JavaHome)) { return $false }
    return (Test-Path -LiteralPath (Join-Path $JavaHome 'bin/java.exe')) -or (Test-Path -LiteralPath (Join-Path $JavaHome 'bin/java'))
}

function Get-JavaHomeMajorVersion {
    <# Major version from <JavaHome>/release (JAVA_VERSION="25.0.2" -> 25, "1.8.0_504" -> 8), or $null if unknown. #>
    param([string]$JavaHome)
    if ([string]::IsNullOrWhiteSpace($JavaHome)) { return $null }
    $release = Join-Path $JavaHome 'release'
    if (-not (Test-Path -LiteralPath $release)) { return $null }
    foreach ($line in (Get-Content -LiteralPath $release -ErrorAction SilentlyContinue)) {
        if ($line -match '^JAVA_VERSION="?1\.(\d+)') { return [int]$Matches[1] }
        if ($line -match '^JAVA_VERSION="?(\d+)') { return [int]$Matches[1] }
    }
    return $null
}

function Resolve-GradleJdk {
    <#
        Finds a JDK <Version> home for Gradle. Returns { Version; JavaHome; Source; Error } - Error is set (and
        JavaHome $null) when none is found or SB_JDK_<Version> points to something unusable (an explicit override
        is never silently replaced by another JDK). -OverrideHome / -JdksRoot / -DefaultJavaHome default to the real
        environment and exist for the offline tests.
    #>
    param(
        [Parameter(Mandatory)][int]$Version,
        [string]$OverrideHome = [Environment]::GetEnvironmentVariable("SB_JDK_$Version"),
        [string]$JdksRoot = (Join-Path ($env:GRADLE_USER_HOME ? $env:GRADLE_USER_HOME : (Join-Path $HOME '.gradle')) 'jdks'),
        [string]$DefaultJavaHome = $env:JAVA_HOME
    )
    $found = { param($jdkHome, $source) [pscustomobject]@{ Version = $Version; JavaHome = $jdkHome; Source = $source; Error = $null } }
    $failed = { param($message) [pscustomobject]@{ Version = $Version; JavaHome = $null; Source = $null; Error = $message } }

    if (-not [string]::IsNullOrWhiteSpace($OverrideHome)) {
        if (-not (Test-JavaHome -JavaHome $OverrideHome)) {
            return & $failed "SB_JDK_$Version='$OverrideHome' has no bin/java; point it to a JDK $Version home"
        }
        $major = Get-JavaHomeMajorVersion -JavaHome $OverrideHome
        if ($null -ne $major -and $major -ne $Version) {
            return & $failed "SB_JDK_$Version='$OverrideHome' is JDK $major, not $Version"
        }
        return & $found $OverrideHome "SB_JDK_$Version"
    }

    if ($JdksRoot -and (Test-Path -LiteralPath $JdksRoot)) {
        $candidates = @(Get-ChildItem -LiteralPath $JdksRoot -Directory -Filter "*-$Version-*" -ErrorAction SilentlyContinue |
            Where-Object {
                $major = Get-JavaHomeMajorVersion -JavaHome $_.FullName
                (Test-JavaHome -JavaHome $_.FullName) -and ($null -eq $major -or $major -eq $Version)
            } | Sort-Object Name)
        if ($candidates.Count -gt 0) {
            return & $found $candidates[-1].FullName 'Gradle jdks folder'
        }
    }

    $defaultMajor = Get-JavaHomeMajorVersion -JavaHome $DefaultJavaHome
    if ((Test-JavaHome -JavaHome $DefaultJavaHome) -and $defaultMajor -eq $Version) {
        return & $found $DefaultJavaHome 'default JAVA_HOME'
    }
    $defaultText = if ([string]::IsNullOrWhiteSpace($DefaultJavaHome)) { 'not set' } elseif ($null -eq $defaultMajor) { "'$DefaultJavaHome' (version unknown)" } else { "'$DefaultJavaHome' (JDK $defaultMajor)" }
    return & $failed ("JDK $Version for Gradle not found: SB_JDK_$Version is not set, no JDK $Version under '$JdksRoot' " +
        "(folder *-$Version-*), default JAVA_HOME $defaultText. Set SB_JDK_$Version to a JDK $Version home.")
}

function Resolve-LoaderGradleJdk {
    <# The Gradle JDK for one loader folder: ci_gradle_jdk=<n> -> Resolve-GradleJdk <n>; no ci_gradle_jdk -> the
       default JAVA_HOME, unchanged (JavaHome $null = inherit). Adds RequiredBy (the gradle.properties path). #>
    param([Parameter(Mandatory)][string]$LoaderDir, [hashtable]$ResolveArgs = @{})
    $version = Get-GradleJdkRequirement -LoaderDir $LoaderDir
    if ($null -eq $version) {
        return [pscustomobject]@{ Version = $null; JavaHome = $null; Source = 'default JAVA_HOME (no ci_gradle_jdk)'; Error = $null; RequiredBy = $null }
    }
    $resolved = Resolve-GradleJdk -Version $version @ResolveArgs
    $resolved | Add-Member -NotePropertyName RequiredBy -NotePropertyValue (Join-Path $LoaderDir 'gradle.properties')
    return $resolved
}

function Format-GradleJdk {
    <# One line for the console and the report, e.g. "JDK 25: C:\...\eclipse_adoptium-25-amd64-windows.2 (Gradle jdks folder)". #>
    param([Parameter(Mandatory)]$Jdk)
    if ($Jdk.Error) { return "JDK $($Jdk.Version): NOT FOUND - $($Jdk.Error)" }
    if ($null -eq $Jdk.Version) { return "$($Jdk.Source): $($env:JAVA_HOME)" }
    return "JDK $($Jdk.Version): $($Jdk.JavaHome) ($($Jdk.Source))"
}

# ---------------------------------------------------------------------------------------------------------------
# Loader / branch discovery (mirrors build-all.ps1 / release.ps1 / .github/workflows/build.yml).
# ---------------------------------------------------------------------------------------------------------------

function Get-VersionWorktrees {
    param([Parameter(Mandatory)][string]$VersionsDir, [string[]]$Mc)
    if (-not (Test-Path $VersionsDir)) {
        return @()
    }
    $dirs = @(Get-ChildItem -LiteralPath $VersionsDir -Directory -ErrorAction SilentlyContinue | Sort-Object Name)
    if ($Mc -and $Mc.Count -gt 0) {
        $dirs = @($dirs | Where-Object { $Mc -contains $_.Name })
    }
    return $dirs
}

function Get-LoaderFolders {
    <# Any top-level folder with settings.gradle + gradlew, same rule as build-all.ps1/release.ps1/CI. #>
    param([Parameter(Mandatory)][string]$McDir, [string[]]$Loader)
    $found = Get-ChildItem -LiteralPath $McDir -Directory -ErrorAction SilentlyContinue |
        Where-Object {
            (Test-Path (Join-Path $_.FullName 'settings.gradle')) -and (Test-Path (Join-Path $_.FullName 'gradlew'))
        } |
        Sort-Object Name |
        ForEach-Object { $_.Name }
    if ($Loader -and $Loader.Count -gt 0) {
        $found = $found | Where-Object { $Loader -contains $_ }
    }
    return @($found)
}

function Test-HasGametest {
    param([Parameter(Mandatory)][string]$LoaderDir)
    return Test-Path (Join-Path $LoaderDir 'src/gametest')
}

function Get-LoaderSourceDirs {
    <# The loader folder itself, plus - for a <loader>-<mc> folder such as forge-1.18 or forge-1.16.4 - its base
       loader folder (../forge): such a folder compiles a copy of the base folder's src/ without the files its own
       src/ overrides (docs/ARCHITECTURE.md), so its resources and metadata templates come from there unless it has
       its own. Own folder first. #>
    param([Parameter(Mandatory)][string]$LoaderDir)
    $dirs = @($LoaderDir)
    $name = Split-Path -Leaf $LoaderDir
    if ($name -match '^(fabric|forge|neoforge)-\d') {
        $base = Join-Path (Split-Path -Parent $LoaderDir) $Matches[1]
        if (Test-Path -LiteralPath $base) { $dirs += $base }
    }
    return $dirs
}

function Test-HasBackpackIntegration {
    <# SB availability contract: a META-INF/services registration for IBackpackIntegration in this loader's
       resources - see docs/ARCHITECTURE.md "Optional integration: Sophisticated Backpacks". A <loader>-<mc> folder
       (forge-1.16.4, forge-1.18, forge-1.19, forge-1.21) ships its base folder's registration (Get-LoaderSourceDirs).
       A gradle.properties with sophisticated_integration=false leaves the registration out of the build. #>
    param([Parameter(Mandatory)][string]$LoaderDir)
    $props = Join-Path $LoaderDir 'gradle.properties'
    if ((Test-Path -LiteralPath $props) -and (Select-String -LiteralPath $props -Pattern '^\s*sophisticated_integration\s*=\s*false\s*$' -Quiet)) { return $false }
    foreach ($dir in (Get-LoaderSourceDirs -LoaderDir $LoaderDir)) {
        $svc = Join-Path $dir 'src/main/resources/META-INF/services/sophisticated.building.platform.services.IBackpackIntegration'
        if (Test-Path -LiteralPath $svc) { return $true }
    }
    return $false
}

function Get-LoaderModMetadataFile {
    <# The mod metadata source of a loader folder: fabric.mod.json, META-INF/neoforge.mods.toml or META-INF/mods.toml
       under src/main/templates or src/main/resources, of the folder itself or else of its base folder
       (Get-LoaderSourceDirs). $null if there is none. #>
    param([Parameter(Mandatory)][string]$LoaderDir)
    foreach ($dir in (Get-LoaderSourceDirs -LoaderDir $LoaderDir)) {
        foreach ($rel in @('src/main/templates/META-INF/neoforge.mods.toml', 'src/main/templates/META-INF/mods.toml',
                           'src/main/resources/META-INF/neoforge.mods.toml', 'src/main/resources/META-INF/mods.toml',
                           'src/main/resources/fabric.mod.json')) {
            $path = Join-Path $dir $rel
            if (Test-Path -LiteralPath $path) { return $path }
        }
    }
    return $null
}

function Test-SbCoreRequired {
    <#
        Whether the server stage must see a sophisticatedcore mod next to sophisticatedbackpacks: iff the loader
        folder's mod metadata declares a dependency on sophisticatedcore (a TOML [[dependencies]] entry
        modId="sophisticatedcore", or a "sophisticatedcore" key in fabric.mod.json). That follows the Sophisticated
        Backpacks build the folder is made for: SB 1.16.x, 1.17.1 and 1.18 have no Core mod (their metadata declares
        none, a comment mentioning it does not count), SB 1.18.1 ships sophisticatedcore inside the backpacks jar,
        1.18.2 and later have a separate Core mod.
    #>
    param([Parameter(Mandatory)][string]$LoaderDir)
    $metadata = Get-LoaderModMetadataFile -LoaderDir $LoaderDir
    if (-not $metadata) { return $false }
    $content = Get-Content -LiteralPath $metadata -Raw
    if ($metadata -like '*.json') {
        return $content -match '"sophisticatedcore"\s*:'
    }
    return $content -match '(?m)^\s*modId\s*=\s*"sophisticatedcore"'
}

function Test-ModListedInLog {
    <#
        True if $ModId shows up as a loaded mod in the log text. Formats (all seen in real runs):
          - Fabric Loader: "Loading N mods:" followed by "\t- <modid> <version>" lines
          - FML (NeoForge/Forge) ModDiscoverer mod list: "Name Version (<modid>)" lines; the NeoForge/FML ModList
            dump: " - <modid> (jar(...))" lines
          - FML ModFileInfo (every Forge from 36 on and NeoForge 20.4, at DEBUG: in run/logs/debug.log and the
            Gradle console, not in latest.log): "Found valid mod file <file> with {<modid>[,<modid>...]} mods -
            versions {...}" - one jar can carry several mods (SB 1.18.1: {sophisticatedbackpacks,sophisticatedcore})
    #>
    param([Parameter(Mandatory)][AllowEmptyString()][string]$LogContent, [Parameter(Mandatory)][string]$ModId)
    $id = [regex]::Escape($ModId)
    if ($LogContent -match "(?m)^\s*-\s*$id\b") { return $true }
    if ($LogContent -match "\($id\)") { return $true }
    if ($LogContent -match "Found valid mod file \S+ with \{([a-z0-9_,\s-]*,\s*)?$id(\s*,[a-z0-9_,\s-]*)?\}") { return $true }
    return $false
}

function Get-MissingAssetLines {
    <# Client log lines about a model or texture that could not be loaded for one of this mod's namespaces
       (effortlessbuilding*) or Sophisticated Backpacks' (sophisticated*): the game keeps running with the purple
       placeholder, so only the log shows the broken visuals. Not counted: Sophisticated Backpacks 26.4.1-3.26.30's own
       sleeping_bag_preview model, which names no particle texture. #>
    param([string]$LogContent)
    if (-not $LogContent) { return @() }
    return @(($LogContent -split "`r?`n") | Where-Object {
        $_ -match "(?i)Missing (block|item) model|Unable to load model|missing textures?\b" -and $_ -match "(?i)effortlessbuilding\w*|sophisticated\w*" -and
        $_ -notmatch "sophisticatedbackpacks:item/sleeping_bag_preview:"
    })
}

function Test-SbModsLoaded {
    <# The server stage's "SB is loaded" evidence: sophisticatedbackpacks listed, and sophisticatedcore listed when
       -RequireCore (Test-SbCoreRequired). Returns { Backpacks; Core; CoreRequired; Ok; Problem }. #>
    param([Parameter(Mandatory)][AllowEmptyString()][string]$LogContent, [bool]$RequireCore = $true)
    $backpacks = Test-ModListedInLog -LogContent $LogContent -ModId 'sophisticatedbackpacks'
    $core = Test-ModListedInLog -LogContent $LogContent -ModId 'sophisticatedcore'
    $missing = @()
    if (-not $backpacks) { $missing += 'sophisticatedbackpacks' }
    if ($RequireCore -and -not $core) { $missing += 'sophisticatedcore' }
    return [pscustomobject]@{
        Backpacks    = $backpacks
        Core         = $core
        CoreRequired = $RequireCore
        Ok           = ($missing.Count -eq 0)
        Problem      = if ($missing.Count -gt 0) { "$($missing -join ' and ') not listed as loaded mod(s) in latest.log, debug.log or the console" } else { $null }
    }
}
# ---------------------------------------------------------------------------------------------------------------
# JUnit XML parsing (build/test-results/test/*.xml and the fabric gametest report).
# ---------------------------------------------------------------------------------------------------------------

function Get-XmlIntAttribute {
    <# Integer value of an attribute of an XmlElement, 0 when it is missing or not a number. Strict-mode safe (dot
       access to a missing attribute throws under Set-StrictMode): JUnit writers differ in which counters they write
       (the 1.16.x server test runner writes only tests and failures). #>
    param([Parameter(Mandatory)][System.Xml.XmlElement]$Element, [Parameter(Mandatory)][string]$Name)
    $value = 0
    if ([int]::TryParse($Element.GetAttribute($Name), [ref]$value)) { return $value }
    return 0
}

function Get-JUnitSummary {
    <# Sums tests/failures/errors/skipped across every matching *.xml under $ResultsDir. #>
    param([Parameter(Mandatory)][string]$ResultsDir)
    $summary = [pscustomobject]@{ Tests = 0; Failures = 0; Errors = 0; Skipped = 0; FileCount = 0 }
    if (-not (Test-Path $ResultsDir)) { return $summary }
    $files = Get-ChildItem -LiteralPath $ResultsDir -Filter '*.xml' -File -ErrorAction SilentlyContinue
    foreach ($file in $files) {
        try {
            [xml]$xml = Get-Content -LiteralPath $file.FullName -Raw
        } catch {
            continue
        }
        # XPath instead of dot-property access: under Set-StrictMode, "$xml.testsuites" throws
        # PropertyNotFoundException when the root element is actually <testsuite> (no wrapping <testsuites>),
        # which is exactly the shape Gradle's own JUnit XML report writer uses.
        $suites = @($xml.SelectNodes('//testsuite'))
        foreach ($suite in $suites) {
            $summary.Tests += Get-XmlIntAttribute -Element $suite -Name 'tests'
            $summary.Failures += Get-XmlIntAttribute -Element $suite -Name 'failures'
            $summary.Errors += Get-XmlIntAttribute -Element $suite -Name 'errors'
            $summary.Skipped += Get-XmlIntAttribute -Element $suite -Name 'skipped'
            $summary.FileCount++
        }
    }
    return $summary
}

function Get-JUnitTestNames {
    <# classname+name of every <testcase> in one JUnit XML file (used for the "Backpack" gametest filter). #>
    param([Parameter(Mandatory)][string]$XmlPath)
    if (-not (Test-Path -LiteralPath $XmlPath)) { return @() }
    try {
        [xml]$xml = Get-Content -LiteralPath $XmlPath -Raw
    } catch {
        return @()
    }
    # GetAttribute instead of dot-property access: under Set-StrictMode "$_.classname" throws
    # PropertyNotFoundException when the attribute is missing, and the server test runner of the 1.16.x branches (no
    # GameTest API; fabric/src/gametest FabricServerTests on mc/1.16.x) writes <testcase name="..." time="..."/>
    # without a classname. A missing attribute reads as ''.
    $cases = @($xml.SelectNodes('//testcase'))
    return $cases | ForEach-Object {
        [pscustomobject]@{
            ClassName = $_.GetAttribute('classname')
            Name      = $_.GetAttribute('name')
            Failed    = ($null -ne $_.SelectSingleNode('failure'))
            Errored   = ($null -ne $_.SelectSingleNode('error'))
        }
    }
}

function Get-CrashReportClassification {
    <#
        Classifies a crash report's content as 'known-upstream' (a specific, previously-confirmed Forge-only
        engine race with no Sophisticated Building frames anywhere in it - see docs/TESTING.md "process
        safety") or 'unclassified' (anything else, including a crash that merely LOOKS similar but does
        reference the mod - never auto-classify one of those away). Only ever downgrades a crash from "fail"
        to "warn" when BOTH the exact signature matches AND no sophisticated.building/sophisticatedbuilding
        frame appears anywhere in the report - matching the signature alone is not enough.
    #>
    param([Parameter(Mandatory)][AllowEmptyString()][string]$CrashReportContent)
    if (-not $CrashReportContent) { return 'unclassified' }

    # Only the crash/stack-trace portion counts for "no mod frames" - a Minecraft crash report's
    # "-- System Details --" footer lists every loaded mod (and "Active/Available Data Packs" lists every
    # data pack a mod contributes) regardless of whether that mod had anything to do with the actual crash, so
    # searching the WHOLE file would find "sophisticatedbuilding" in the mod list of nearly every crash on this
    # branch and never classify anything - confirmed against a real saved crash report, which mentions
    # sophisticatedbuilding twice in "Active/Available Data Packs" and once in the System Details mod table,
    # with zero sophisticated.building stack frames anywhere in the actual trace.
    $systemDetailsMarker = [regex]::Match($CrashReportContent, '(?m)^-- System Details --\s*$')
    $traceSection = if ($systemDetailsMarker.Success) { $CrashReportContent.Substring(0, $systemDetailsMarker.Index) } else { $CrashReportContent }

    $isKnownForgeSignature = $traceSection -match 'IllegalStateException: Can not retrieve LootModifierManager until resources have loaded once' -and
        $traceSection -match 'ForgeInternalHandler\.getLootModifierManager'
    $mentionsMod = $traceSection -match 'sophisticatedbuilding|sophisticated\.building'
    if ($isKnownForgeSignature -and -not $mentionsMod) {
        return 'known-upstream'
    }
    return 'unclassified'
}

function Get-FreeTcpPort {
    <# A random free TCP port on loopback, so the server stage never collides with another Minecraft server
       already listening on 25565 - a real risk on a machine where other agents/processes may be running their
       own dev servers at the same time. Small inherent TOCTOU race (freed right before Minecraft binds it),
       but far safer than always using the fixed default port. #>
    $listener = [System.Net.Sockets.TcpListener]::new([System.Net.IPAddress]::Loopback, 0)
    $listener.Start()
    try { return $listener.LocalEndpoint.Port } finally { $listener.Stop() }
}

function Set-ServerPort {
    <# Ensures <runDir>/server.properties pins server-port to $Port, preserving every other existing line
       (or creating a minimal file - the dedicated server fills in the rest of the defaults for any key that's
       still missing). #>
    param([Parameter(Mandatory)][string]$RunDir, [Parameter(Mandatory)][int]$Port)
    $propsPath = Join-Path $RunDir 'server.properties'
    $lines = @()
    if (Test-Path -LiteralPath $propsPath) {
        $lines = @(Get-Content -LiteralPath $propsPath | Where-Object { $_ -notmatch '^server-port=' })
    }
    $lines += "server-port=$Port"
    Set-Content -LiteralPath $propsPath -Value $lines -Encoding utf8
}

function Test-HasSmokeClientTask {
    <# Cheap, side-effect-free heuristic (no Gradle invocation) for whether this loader's build defines a
       runSmokeClient task, used to skip the plain "does it boot and join" client stage once the richer smoke
       harness already covers that ground - avoids launching a second, redundant Minecraft client window just
       to re-check what runSmokeClient's own join already verifies. Text search rather than an actual
       `gradlew tasks` probe: cheap, and a false negative (misses a dynamically-registered task) only costs a
       redundant-but-harmless plain client run, which is exactly the documented fallback behavior; a false
       positive is very unlikely since nothing else would have a reason to mention that exact task name. #>
    param([Parameter(Mandatory)][string]$LoaderDir)
    $buildFiles = @(Get-ChildItem -LiteralPath $LoaderDir -Filter '*.gradle' -File -ErrorAction SilentlyContinue)
    foreach ($f in $buildFiles) {
        try {
            if ((Get-Content -LiteralPath $f.FullName -Raw -ErrorAction SilentlyContinue) -match 'runSmokeClient') {
                return $true
            }
        } catch {}
    }
    return $false
}

function Test-GradleTaskMissing {
    <# Detects Gradle's own "no such task" failure in a captured log, so the smoke stage can tell "harness not
       added yet" apart from "harness ran and failed". #>
    param([Parameter(Mandatory)][string]$LogContent, [Parameter(Mandatory)][string]$TaskName)
    if ($LogContent -match "Task '$([regex]::Escape($TaskName))' not found") { return $true }
    if ($LogContent -match 'Cannot locate tasks? that match') { return $true }
    return $false
}

# ---------------------------------------------------------------------------------------------------------------
# Misc helpers
# ---------------------------------------------------------------------------------------------------------------

function Get-JsonProp {
    <# Safe property read for a ConvertFrom-Json result: under Set-StrictMode, "$obj.name" throws
       PropertyNotFoundException if that key isn't present in the JSON (e.g. an incomplete/older
       smoketest-result.json). Reading through the Properties collection instead never throws - a missing key
       just yields $Default. #>
    param($Obj, [Parameter(Mandatory)][string]$Name, $Default = $null)
    if ($null -eq $Obj) { return $Default }
    $prop = $Obj.PSObject.Properties[$Name]
    if ($null -eq $prop) { return $Default }
    return $prop.Value
}

function Copy-IfExists {
    param([string]$Path, [string]$Destination)
    if ($Path -and (Test-Path -LiteralPath $Path)) {
        New-Item -ItemType Directory -Path (Split-Path -Parent $Destination) -Force | Out-Null
        Copy-Item -LiteralPath $Path -Destination $Destination -Force -Recurse -ErrorAction SilentlyContinue
        return $true
    }
    return $false
}

function New-StageResult {
    param(
        [string]$Mc, [string]$Loader, [string]$Stage, [string]$Result, [string]$Detail = '',
        [double]$DurationSeconds = 0, [string]$LogPath = '', [hashtable]$Extra = $null
    )
    $obj = [ordered]@{
        mc              = $Mc
        loader          = $Loader
        stage           = $Stage
        result          = $Result          # pass | fail | warn | n/a
        detail          = $Detail
        durationSeconds = [Math]::Round($DurationSeconds, 1)
        logPath         = $LogPath
    }
    if ($Extra) {
        foreach ($key in $Extra.Keys) { $obj[$key] = $Extra[$key] }
    }
    return [pscustomobject]$obj
}
