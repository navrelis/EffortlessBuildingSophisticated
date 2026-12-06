# Downloads and installs everything the benchmark needs under local/bench (git-ignored):
# the original mod's jar, Fabric API, production NeoForge and Fabric dedicated servers.
# Dot-sourced by run-bench.ps1.

$BenchVersions = [ordered]@{
    Minecraft      = '1.21.1'
    NeoForge       = '21.1.251'
    FabricLoader   = '0.19.5'
    FabricInstaller = '1.1.2'
    FabricApi      = '0.116.19+1.21.1'
    Upstream       = '4.2+1.21.1'
}

$Downloads = @(
    @{ Name = 'effortlessbuilding-4.2+1.21.1.jar'; Dir = 'jars/upstream'
       Url = 'https://cdn.modrinth.com/data/DYtfQEYj/versions/YxnBXtLv/effortlessbuilding-4.2%2B1.21.1.jar'
       Sha1 = '34af0d5e57f771fa9a37e6b1b5e59c38a03afd01' },
    @{ Name = 'fabric-api-0.116.19+1.21.1.jar'; Dir = 'jars/deps'
       Url = 'https://cdn.modrinth.com/data/P7dR8mSH/versions/xAFIszFy/fabric-api-0.116.19%2B1.21.1.jar'
       Sha1 = '4f99f687dd94ef664b6c43f7ad038f1cf861e8cf' },
    @{ Name = 'neoforge-21.1.251-installer.jar'; Dir = 'installers'
       Url = 'https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.251/neoforge-21.1.251-installer.jar' },
    @{ Name = 'fabric-server-launch.jar'; Dir = 'installers'
       Url = 'https://meta.fabricmc.net/v2/versions/loader/1.21.1/0.19.5/1.1.2/server/jar' }
)

function Get-FileSha1([string]$Path) { (Get-FileHash -Algorithm SHA1 $Path).Hash.ToLower() }
function Get-FileSha256([string]$Path) { (Get-FileHash -Algorithm SHA256 $Path).Hash.ToLower() }

function Initialize-Downloads([string]$BenchDir) {
    foreach ($d in $Downloads) {
        $dir = Join-Path $BenchDir $d.Dir
        New-Item -ItemType Directory -Force $dir | Out-Null
        $file = Join-Path $dir $d.Name
        if (-not (Test-Path $file)) {
            Write-Host "Downloading $($d.Name)"
            Invoke-WebRequest -UseBasicParsing -Uri $d.Url -OutFile $file
        }
        if ($d.Sha1 -and (Get-FileSha1 $file) -ne $d.Sha1) { throw "SHA-1 mismatch: $file" }
    }
}

function Set-ServerProperties([string]$ServerDir, [hashtable]$Values) {
    $file = Join-Path $ServerDir 'server.properties'
    $lines = if (Test-Path $file) { Get-Content $file } else { @() }
    $seen = @{}
    $out = @(foreach ($line in $lines) {
        if ($line -match '^([^#=]+)=') {
            $key = $Matches[1]
            if ($Values.ContainsKey($key)) { $seen[$key] = $true; "$key=$($Values[$key])"; continue }
        }
        $line
    })
    foreach ($k in $Values.Keys) { if (-not $seen[$k]) { $out += "$k=$($Values[$k])" } }
    Set-Content -Encoding ascii $file $out
}

# Production dedicated servers: <bench>/servers/neoforge and <bench>/servers/fabric
function Initialize-Servers([string]$BenchDir) {
    $neo = Join-Path $BenchDir 'servers/neoforge'
    if (-not (Test-Path (Join-Path $neo 'libraries/net/neoforged/neoforge/21.1.251/win_args.txt'))) {
        New-Item -ItemType Directory -Force $neo | Out-Null
        Write-Host 'Installing the NeoForge server'
        & java -jar (Join-Path $BenchDir 'installers/neoforge-21.1.251-installer.jar') --install-server $neo | Out-Null
        if ($LASTEXITCODE -ne 0) { throw 'NeoForge server install failed' }
    }
    $fab = Join-Path $BenchDir 'servers/fabric'
    New-Item -ItemType Directory -Force $fab | Out-Null
    Copy-Item -Force (Join-Path $BenchDir 'installers/fabric-server-launch.jar') $fab
    foreach ($dir in @($neo, $fab)) {
        # The Minecraft EULA (https://aka.ms/MinecraftEULA) must be accepted by the user: eula=true in <server>/eula.txt
        if (-not (Select-String -Quiet -Pattern "^eula=true" -Path (Join-Path $dir "eula.txt") -ErrorAction SilentlyContinue)) {
            throw "Accept the Minecraft EULA for the bench server first: write eula=true into $(Join-Path $dir "eula.txt")"
        }
        Set-ServerProperties $dir @{
            'online-mode' = 'false'; 'enforce-secure-profile' = 'false'; 'server-port' = '25599'
            'level-type' = 'minecraft\:flat'; 'generate-structures' = 'false'; 'spawn-protection' = '0'
            'view-distance' = '8'; 'simulation-distance' = '8'; 'difficulty' = 'peaceful'
            'spawn-monsters' = 'false'; 'spawn-animals' = 'false'; 'spawn-npcs' = 'false'
            'network-compression-threshold' = '256'; 'max-tick-time' = '-1'; 'sync-chunk-writes' = 'false'
        }
    }
}

# The java command line of a production server (without JVM heap options), relative to its directory.
function Get-ServerCommand([string]$Loader) {
    if ($Loader -eq 'neoforge') { return @('@libraries/net/neoforged/neoforge/21.1.251/win_args.txt', 'nogui') }
    return @('-jar', 'fabric-server-launch.jar', 'nogui')
}
