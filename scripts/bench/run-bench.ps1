<#
.SYNOPSIS
Benchmarks Effortless Building Remastered 6.0.0 against the original Effortless Building 4.2 on Minecraft 1.21.1
(NeoForge and Fabric). See scripts/bench/README.md and docs/comparison/benchmark.md.

.DESCRIPTION
1. Downloads the original's jar, Fabric API and the loaders' server installers into local/bench (git-ignored) and
   installs production NeoForge and Fabric dedicated servers there.
2. Builds the dev-only harness mod "ebbench" (scripts/bench/neoforge, scripts/bench/fabric).
3. Startup: each dedicated server with no mod / our mod / the original (+ Fabric API on Fabric), 1 warm-up + N starts:
   time from process start to the "Done" line, heap in use after a full GC (jcmd).
4. Building: per loader and mod, a production dedicated server (mod + ebbench) and a muted dev client on the second
   monitor (mod + ebbench) that plays every scenario 1 + N times (see Scenario.java), JSON lines per run.
5. Aggregates everything into docs/comparison/data.
One game instance (one server + its client) at a time.
#>
param(
    [string[]]$Loaders = @('neoforge', 'fabric'),
    [string[]]$Mods = @('ours', 'original'),
    [int]$Runs = 5,
    [int]$StartupRuns = 5,
    [string]$Scenarios = 'all',
    [switch]$SkipStartup,
    [switch]$SkipBuilding,
    # feature checklist instead of the building benchmark (implies -SkipStartup)
    [switch]$Checklist
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'lib/Setup.ps1')

$script:Started = @()
# a failed run never leaves a server started by this script running
trap { foreach ($p in $script:Started) { if (-not $p.HasExited) { $p.Kill($true) } }; break }

$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$MainRoot = Split-Path -Parent (Resolve-Path (git -C $RepoRoot rev-parse --git-common-dir)).Path
$Bench = Join-Path $MainRoot 'local/bench'
$VersionDir = Join-Path $MainRoot 'versions/1.21.1'
$DataDir = Join-Path $RepoRoot 'docs/comparison/data'
$Logs = Join-Path $Bench 'logs'
New-Item -ItemType Directory -Force $Bench, $DataDir, $Logs | Out-Null

$ModJars = @{
    'neoforge/ours'     = Join-Path $VersionDir 'neoforge/release/effortlessbuildingremastered-neoforge-1.21.1-6.0.0.jar'
    'fabric/ours'       = Join-Path $VersionDir 'fabric/release/effortlessbuildingremastered-fabric-1.21.1-6.0.0.jar'
    'neoforge/original' = Join-Path $Bench 'jars/upstream/effortlessbuilding-4.2+1.21.1.jar'
    'fabric/original'   = Join-Path $Bench 'jars/upstream/effortlessbuilding-4.2+1.21.1.jar'
}
$FabricApi = Join-Path $Bench 'jars/deps/fabric-api-0.116.19+1.21.1.jar'
$ServerJvm = @('-Xms4G', '-Xmx4G')

function Get-HarnessJar([string]$Loader) { Join-Path $PSScriptRoot "$Loader/build/libs/ebbench-$Loader-1.21.1-1.0.0.jar" }
function Get-Gradlew([string]$Loader) { Join-Path $VersionDir "$Loader/gradlew.bat" }

function Set-ServerMods([string]$Loader, [string]$Mod, [bool]$WithHarness) {
    $mods = Join-Path $Bench "servers/$Loader/mods"
    New-Item -ItemType Directory -Force $mods | Out-Null
    Get-ChildItem $mods -File | Remove-Item -Force
    if ($Loader -eq 'fabric') { Copy-Item $FabricApi $mods }
    if ($Mod -ne 'none') { Copy-Item $ModJars["$Loader/$Mod"] $mods }
    if ($WithHarness) { Copy-Item (Get-HarnessJar $Loader) $mods }
}

# Starts a production server; stdout/stderr are copied to $Log. Returns the process.
function Start-Server([string]$Loader, [string]$Log, [string[]]$ExtraJvm = @()) {
    $dir = Join-Path $Bench "servers/$Loader"
    $psi = [System.Diagnostics.ProcessStartInfo]::new('java')
    foreach ($a in ($ServerJvm + $ExtraJvm + (Get-ServerCommand $Loader))) { $psi.ArgumentList.Add($a) }
    $psi.WorkingDirectory = $dir
    $psi.UseShellExecute = $false
    $psi.RedirectStandardInput = $true
    $psi.RedirectStandardOutput = $true
    $p = [System.Diagnostics.Process]::new()
    $p.StartInfo = $psi
    $null = $p.Start()
    $script:Started += $p
    $out = [System.IO.FileStream]::new($Log, 'Create', 'Write', 'ReadWrite', 1)
    $null = $p.StandardOutput.BaseStream.CopyToAsync($out)
    $p | Add-Member -NotePropertyName LogStream -NotePropertyValue $out
    return $p
}

function Wait-ServerDone($Process, [string]$Log, [int]$TimeoutSec = 300) {
    $deadline = (Get-Date).AddSeconds($TimeoutSec)
    while ((Get-Date) -lt $deadline) {
        if ($Process.HasExited) { throw "Server exited early, see $Log" }
        $text = Get-Content -Raw -ErrorAction SilentlyContinue $Log
        if ($text -match 'Done \(([\d.,]+)s\)!') { return [double]($Matches[1] -replace ',', '.') }
        Start-Sleep -Milliseconds 20
    }
    throw "Server did not start within $TimeoutSec s, see $Log"
}

function Stop-Server($Process) {
    if (-not $Process.HasExited) {
        $Process.StandardInput.WriteLine('stop')
        $Process.StandardInput.Flush()
        if (-not $Process.WaitForExit(120000)) { $Process.Kill($true) }
    }
    Start-Sleep -Milliseconds 500
    $Process.LogStream.Dispose()
}

function Get-HeapUsedMiB([int]$ProcessId) {
    & jcmd $ProcessId GC.run | Out-Null
    $info = (& jcmd $ProcessId GC.heap_info) -join "`n"
    if ($info -match 'garbage-first heap\s+total (?:reserved )?\d+K, (?:committed \d+K, )?used (\d+)K') { return [math]::Round([double]$Matches[1] / 1024, 1) }
    throw "Unexpected jcmd output: $info"
}

# Raises our mod's creative limit (10000 by default) to the original's (50000) so the 30k cube is allowed by both.
function Set-OursLimits([string]$Root) {
    Get-ChildItem -Recurse -File $Root -Include 'effortlessbuildingremastered-*' -ErrorAction SilentlyContinue | ForEach-Object {
        $text = Get-Content -Raw $_.FullName
        $new = $text -replace '(maxBlocksPlacedAtOnce(?:Creative)?"?\s*[=:]\s*)10000', '${1}50000'
        if ($new -ne $text) { [System.IO.File]::WriteAllText($_.FullName, $new); Write-Host "  limit 50000: $($_.FullName)" }
    }
}

# ---------------------------------------------------------------------------------------------------------------

Initialize-Downloads $Bench
Initialize-Servers $Bench

foreach ($loader in $Loaders) {
    Write-Host "Building the harness ($loader)"
    & (Get-Gradlew $loader) -p (Join-Path $PSScriptRoot $loader) build --no-daemon -q *> (Join-Path $Logs "harness-$loader.log")
    if ($LASTEXITCODE -ne 0) { throw "Harness build failed ($loader), see $Logs" }
}

$env_info = [ordered]@{
    date = (Get-Date).ToString('s')
    cpu = (Get-CimInstance Win32_Processor | Select-Object -First 1).Name.Trim()
    cores = (Get-CimInstance Win32_Processor | Measure-Object NumberOfCores -Sum).Sum
    threads = [Environment]::ProcessorCount
    ramGiB = [math]::Round((Get-CimInstance Win32_ComputerSystem).TotalPhysicalMemory / 1GB, 1)
    gpu = ((Get-CimInstance Win32_VideoController).Name -join '; ')
    os = (Get-CimInstance Win32_OperatingSystem).Caption
    java = ((& java -version 2>&1) | Select-Object -First 3) -join ' | '
    serverJvmArgs = $ServerJvm -join ' '
    clientJvmArgs = '-Xms4G -Xmx4G (dev client)'
    versions = $BenchVersions
    jars = [ordered]@{}
}
foreach ($k in $ModJars.Keys | Sort-Object) { $env_info.jars[$k] = [ordered]@{ file = Split-Path -Leaf $ModJars[$k]; bytes = (Get-Item $ModJars[$k]).Length; sha256 = Get-FileSha256 $ModJars[$k] } }
$env_info.jars['fabric-api'] = [ordered]@{ file = Split-Path -Leaf $FabricApi; bytes = (Get-Item $FabricApi).Length; sha256 = Get-FileSha256 $FabricApi }
$env_info | ConvertTo-Json -Depth 5 | Set-Content -Encoding utf8 (Join-Path $DataDir 'environment.json')

# ---- startup and memory ----
if (-not $SkipStartup -and -not $Checklist) {
    $startupFile = Join-Path $DataDir 'startup.jsonl'
    Remove-Item -ErrorAction SilentlyContinue $startupFile
    foreach ($loader in $Loaders) {
        foreach ($mod in @('none') + $Mods) {
            Set-ServerMods $loader $mod $false
            Set-ServerProperties (Join-Path $Bench "servers/$loader") @{ 'level-name' = "startup-$mod" }
            for ($r = 0; $r -le $StartupRuns; $r++) {
                $log = Join-Path $Logs "startup-$loader-$mod-$r.log"
                $sw = [System.Diagnostics.Stopwatch]::StartNew()
                $p = Start-Server $loader $log
                $doneSeconds = Wait-ServerDone $p $log
                $wallMs = $sw.ElapsedMilliseconds
                $heap = Get-HeapUsedMiB $p.Id
                Stop-Server $p
                $rec = [ordered]@{ loader = $loader; mod = $mod; run = $r; warmup = ($r -eq 0); wallToDoneMs = $wallMs; doneSeconds = $doneSeconds; heapAfterStartupMiB = $heap }
                ($rec | ConvertTo-Json -Compress) | Add-Content -Encoding utf8 $startupFile
                Write-Host "startup $loader/$mod #$r : $wallMs ms, heap $heap MiB"
            }
        }
    }
}

# ---- building ----
if (-not $SkipBuilding) {
    foreach ($loader in $Loaders) {
        foreach ($mod in $Mods) {
            $label = "$loader-$mod"
            Write-Host "Building benchmark: $label"
            $serverDir = Join-Path $Bench "servers/$loader"
            Set-ServerMods $loader $mod $true
            Set-ServerProperties $serverDir @{ 'level-name' = "bench-$mod" }
            Remove-Item -Recurse -Force -ErrorAction SilentlyContinue (Join-Path $serverDir "bench-$mod")
            $out = Join-Path $Bench "out/$label"
            Remove-Item -Recurse -Force -ErrorAction SilentlyContinue $out
            New-Item -ItemType Directory -Force $out | Out-Null

            # first start creates the configs, then our creative limit is raised to the original's
            $log = Join-Path $Logs "bench-$label-server-init.log"
            $p = Start-Server $loader $log @("-Debbench.out=$out")
            $null = Wait-ServerDone $p $log
            Stop-Server $p
            if ($mod -eq 'ours') { Set-OursLimits $serverDir }

            $log = Join-Path $Logs "bench-$label-server.log"
            $server = Start-Server $loader $log @("-Debbench.out=$out")
            $null = Wait-ServerDone $server $log

            $clientDir = Join-Path $Bench "clients/$loader"
            New-Item -ItemType Directory -Force (Join-Path $clientDir 'mods'), (Join-Path $clientDir 'config') | Out-Null
            Get-ChildItem (Join-Path $clientDir 'mods') -File | Remove-Item -Force
            Copy-Item $ModJars["$loader/$mod"] (Join-Path $clientDir 'mods')
            if ($mod -eq 'ours') { Set-OursLimits $clientDir }
            Set-Content -Encoding ascii (Join-Path $clientDir 'options.txt') @(
                'onboardAccessibility:false', 'skipMultiplayerWarning:true', 'joinedFirstServer:true', 'tutorialStep:none',
                'pauseOnLostFocus:false', 'maxFps:260', 'enableVsync:false', 'renderDistance:8', 'simulationDistance:8',
                'soundCategory_master:0.0', 'narrator:0', 'fullscreen:false', 'guiScale:2', 'fov:0.0')
            if ($loader -eq 'neoforge') { Set-Content -Encoding ascii (Join-Path $clientDir 'config/fml.toml') 'earlyWindowControl = false' }

            $clientLog = Join-Path $Logs "bench-$label-client.log"
            & (Get-Gradlew $loader) -p (Join-Path $PSScriptRoot $loader) runClient --no-daemon `
                "-PbenchClientDir=$clientDir" "-PbenchOut=$out" "-PbenchLabel=$label" "-PbenchRuns=$Runs" "-PbenchScenarios=$Scenarios" "-PbenchChecklist=$($Checklist.IsPresent.ToString().ToLower())" *> $clientLog
            Write-Host "  client exited ($LASTEXITCODE)"
            if (-not $server.WaitForExit(60000)) { Stop-Server $server } else { $server.LogStream.Dispose() }

            $results = Join-Path $out $(if ($Checklist) { 'checklist.jsonl' } else { 'client-results.jsonl' })
            if (-not (Test-Path $results)) { throw "No results for $label, see $clientLog" }
            Copy-Item $results (Join-Path $DataDir "$(if ($Checklist) { 'checklist' } else { 'building' })-$label.jsonl")
        }
    }
}

& (Join-Path $PSScriptRoot 'lib/Aggregate.ps1') -DataDir $DataDir
