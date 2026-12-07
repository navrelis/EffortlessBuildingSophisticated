# Medians of the measured (non warm-up) runs in docs/comparison/data -> summary-building.csv, summary-startup.csv
# and summary.md (the tables of benchmark.md).
param([Parameter(Mandatory)][string]$DataDir)
$ErrorActionPreference = 'Stop'

function Get-Median([double[]]$Values) {
    $v = @($Values | Sort-Object)
    if ($v.Count -eq 0) { return $null }
    if ($v.Count % 2) { return $v[[int][math]::Floor($v.Count / 2)] }
    return ($v[$v.Count / 2 - 1] + $v[$v.Count / 2]) / 2
}
function Format-Num($x, [int]$d = 1) { if ($null -eq $x) { '' } else { ([math]::Round([double]$x, $d)).ToString([cultureinfo]::InvariantCulture) } }

$md = [System.Collections.Generic.List[string]]::new()

# ---- building ----
$rows = foreach ($file in Get-ChildItem $DataDir -Filter 'building-*.jsonl') {
    $loader, $mod = $file.BaseName -replace '^building-' -split '-', 2
    $recs = Get-Content $file.FullName | Where-Object { $_ } | ForEach-Object { $_ | ConvertFrom-Json } | Where-Object { -not $_.error -and -not $_.warmup }
    foreach ($g in $recs | Group-Object scenario) {
        $runs = $g.Group
        $modBytes = foreach ($r in $runs) {
            $sum = 0
            foreach ($p in $r.server.net.c2sByType.PSObject.Properties) { if ($p.Name -match '^custom:effortlessbuilding') { $sum += $p.Value.bytes } }
            $sum
        }
        $modPackets = foreach ($r in $runs) {
            $sum = 0
            foreach ($p in $r.server.net.c2sByType.PSObject.Properties) { if ($p.Name -match '^custom:effortlessbuilding') { $sum += $p.Value.count } }
            $sum
        }
        $s2cMod = foreach ($r in $runs) {
            $sum = 0
            foreach ($p in $r.server.net.s2cByType.PSObject.Properties) { if ($p.Name -match '^custom:effortlessbuilding') { $sum += $p.Value } }
            $sum
        }
        [pscustomobject][ordered]@{
            loader = $loader; mod = $mod; scenario = $g.Name; suite = $(if ($g.Name -match '^cube_(30k|100k)') { 'extreme' } else { 'normal' }); blocks = $runs[0].blocks
            runs = $runs.Count; placed = Get-Median ($runs | ForEach-Object { $_.server.placed }); complete = @($runs | Where-Object { $_.server.complete }).Count
            serverCompleteMs = Get-Median ($runs | Where-Object { $_.serverCompleteMs -ge 0 } | ForEach-Object serverCompleteMs)
            clientVisibleMs = Get-Median ($runs | Where-Object { $_.clientVisibleMs -ge 0 } | ForEach-Object clientVisibleMs)
            peakTickMs = Get-Median ($runs | ForEach-Object { $_.server.peakTickMs })
            meanTickMs = Get-Median ($runs | ForEach-Object { $_.server.meanTickMs })
            workMs = Get-Median ($runs | ForEach-Object { $_.server.workMs })
            windowTicks = Get-Median ($runs | ForEach-Object { $_.server.windowTicks })
            maxTickIntervalMs = Get-Median ($runs | ForEach-Object { $_.server.maxTickIntervalMs })
            idleTickMs = Get-Median ($runs | ForEach-Object { $_.server.idleTickMs })
            c2sBytes = Get-Median ($runs | ForEach-Object { $_.server.net.c2sBytes })
            c2sPackets = Get-Median ($runs | ForEach-Object { $_.server.net.c2sPackets })
            c2sModBytes = Get-Median $modBytes
            c2sModPackets = Get-Median $modPackets
            s2cBytes = Get-Median ($runs | ForEach-Object { $_.server.net.s2cBytes })
            s2cPackets = Get-Median ($runs | ForEach-Object { $_.server.net.s2cPackets })
            s2cModPackets = Get-Median $s2cMod
            heapBeforeMiB = Get-Median ($runs | ForEach-Object { $_.server.heapBeforeMiB })
            heapAfterMiB = Get-Median ($runs | ForEach-Object { $_.server.heapAfterMiB })
            idleFps = Get-Median ($runs | ForEach-Object { $_.frames.idle.fps })
            previewFps = Get-Median ($runs | ForEach-Object { $_.frames.preview.fps })
            previewP99Ms = Get-Median ($runs | ForEach-Object { $_.frames.preview.p99Ms })
            placingFps = Get-Median ($runs | ForEach-Object { $_.frames.placing.fps })
            placingP99Ms = Get-Median ($runs | ForEach-Object { $_.frames.placing.p99Ms })
            placingMaxMs = Get-Median ($runs | ForEach-Object { $_.frames.placing.maxMs })
        }
    }
}
$rows = @($rows | Sort-Object suite, loader, scenario, mod)
$rows | Export-Csv -NoTypeInformation -Encoding utf8 (Join-Path $DataDir 'summary-building.csv')

# a build over the original's hard cap (100,000, ServerConfig.java) is refused: no number, the reason instead
function Test-Capped($r) { $r.mod -eq 'original' -and $r.scenario -like 'cube_100k*' -and [double]$r.placed -eq 0 }
function Add-Table([string]$Title, [string[]]$Columns, [scriptblock[]]$Cells, $Rows) {
    $md.Add("#### $Title"); $md.Add('')
    $md.Add('| Loader | Scenario | Mod | ' + ($Columns -join ' | ') + ' |')
    $md.Add('|---|---|---|' + ('---:|' * $Columns.Count))
    foreach ($r in $Rows) {
        $vals = if (Test-Capped $r) { @('not possible (cap 100,000)') + @('-') * ($Columns.Count - 1) } else { $Cells | ForEach-Object { & $_ $r } }
        $md.Add("| $($r.loader) | $($r.scenario) | $($r.mod) | " + ($vals -join ' | ') + ' |')
    }
    $md.Add('')
}
foreach ($suite in 'normal', 'extreme') {
    $sr = @($rows | Where-Object suite -eq $suite)
    if (-not $sr.Count) { continue }
    $md.Add($(if ($suite -eq 'normal') { '## Normal test' } else { '## Extreme test' })); $md.Add('')
    Add-Table 'Speed and server lag' @('Complete', 'Blocks changed', 'Server done (ms)', 'Visible on client (ms)', 'Peak tick (ms)', 'Mean tick (ms)', 'Server work (ms)', 'Ticks', 'Max tick interval (ms)') @(
        { param($r) "$($r.complete)/$($r.runs)" }, { param($r) Format-Num $r.placed 0 }, { param($r) Format-Num $r.serverCompleteMs 0 }, { param($r) Format-Num $r.clientVisibleMs 0 },
        { param($r) Format-Num $r.peakTickMs }, { param($r) Format-Num $r.meanTickMs }, { param($r) Format-Num $r.workMs }, { param($r) Format-Num $r.windowTicks 0 }, { param($r) Format-Num $r.maxTickIntervalMs }) $sr
    Add-Table 'Network (whole operation window, wire bytes after compression)' @('C2S bytes', 'C2S packets', 'C2S mod bytes', 'C2S mod packets', 'S2C bytes', 'S2C packets', 'S2C mod packets') @(
        { param($r) Format-Num $r.c2sBytes 0 }, { param($r) Format-Num $r.c2sPackets 0 }, { param($r) Format-Num $r.c2sModBytes 0 }, { param($r) Format-Num $r.c2sModPackets 0 },
        { param($r) Format-Num $r.s2cBytes 0 }, { param($r) Format-Num $r.s2cPackets 0 }, { param($r) Format-Num $r.s2cModPackets 0 }) $sr
    Add-Table 'Client frames' @('Idle FPS', 'Preview FPS', 'Preview p99 (ms)', 'Placing FPS', 'Placing p99 (ms)', 'Placing max (ms)') @(
        { param($r) Format-Num $r.idleFps 0 }, { param($r) Format-Num $r.previewFps 0 }, { param($r) Format-Num $r.previewP99Ms }, { param($r) Format-Num $r.placingFps 0 },
        { param($r) Format-Num $r.placingP99Ms }, { param($r) Format-Num $r.placingMaxMs }) $sr
    Add-Table 'Server heap (after full GC)' @('Before op (MiB)', 'After op (MiB)') @({ param($r) Format-Num $r.heapBeforeMiB }, { param($r) Format-Num $r.heapAfterMiB }) $sr
}
# ---- startup ----
$startupFile = Join-Path $DataDir 'startup.jsonl'
if (Test-Path $startupFile) {
    $recs = Get-Content $startupFile | Where-Object { $_ } | ForEach-Object { $_ | ConvertFrom-Json } | Where-Object { -not $_.warmup }
    $srows = foreach ($g in $recs | Group-Object loader, mod) {
        [pscustomobject][ordered]@{
            loader = $g.Group[0].loader; mod = $g.Group[0].mod; runs = $g.Count
            wallToDoneMs = Get-Median ($g.Group | ForEach-Object wallToDoneMs)
            doneSeconds = Get-Median ($g.Group | ForEach-Object doneSeconds)
            heapAfterStartupMiB = Get-Median ($g.Group | ForEach-Object heapAfterStartupMiB)
        }
    }
    $srows | Export-Csv -NoTypeInformation -Encoding utf8 (Join-Path $DataDir 'summary-startup.csv')
    $md.Add('## Startup'); $md.Add('')
    $md.Add('| Loader | Mods | Runs | Process start to "Done" (ms) | Server "Done (s)" | Heap after startup (MiB) |')
    $md.Add('|---|---|---:|---:|---:|---:|')
    foreach ($r in $srows) { $md.Add("| $($r.loader) | $($r.mod) | $($r.runs) | $(Format-Num $r.wallToDoneMs 0) | $(Format-Num $r.doneSeconds 2) | $(Format-Num $r.heapAfterStartupMiB) |") }
    $md.Add('')
}

# ---- feature checklist ----
$checks = foreach ($file in Get-ChildItem $DataDir -Filter 'checklist-*.jsonl') {
    $label = $file.BaseName -replace '^checklist-'
    Get-Content $file.FullName | Where-Object { $_ } | ForEach-Object { $c = $_ | ConvertFrom-Json; $c | Add-Member -Force label $label; $c }
}
if ($checks) {
    $labels = @($checks.label | Sort-Object -Unique)
    $md.Add('## Feature checklist'); $md.Add('')
    $md.Add('| Check | ' + ($labels -join ' | ') + ' |')
    $md.Add('|---|' + ('---|' * $labels.Count))
    foreach ($name in $checks.check | Select-Object -Unique) {
        $cells = foreach ($l in $labels) { $c = $checks | Where-Object { $_.label -eq $l -and $_.check -eq $name }; if ($c) { if ($c.pass) { 'pass' } else { 'FAIL' } } else { 'n/a' } }
        $md.Add("| $name | " + ($cells -join ' | ') + ' |')
    }
    $md.Add('')
}

Set-Content -Encoding utf8 (Join-Path $DataDir 'summary.md') $md
Write-Host "Wrote $(Join-Path $DataDir 'summary.md')"
