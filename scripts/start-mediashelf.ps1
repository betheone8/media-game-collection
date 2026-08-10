Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
Set-Location -LiteralPath $projectRoot

function Test-TcpPort {
    param(
        [Parameter(Mandatory = $true)][string]$HostName,
        [Parameter(Mandatory = $true)][int]$Port
    )

    $client = [System.Net.Sockets.TcpClient]::new()
    try {
        return $client.ConnectAsync($HostName, $Port).Wait(1000) -and $client.Connected
    } catch {
        return $false
    } finally {
        $client.Dispose()
    }
}

function Test-MediaShelf {
    param([Parameter(Mandatory = $true)][string]$Url)

    try {
        $response = Invoke-WebRequest -UseBasicParsing -Uri $Url -TimeoutSec 2
        return $response.StatusCode -eq 200 -and $response.Content -match 'MediaShelf'
    } catch {
        return $false
    }
}

Write-Host ''
Write-Host '========================================'
Write-Host '  MediaShelf - One-click local launcher'
Write-Host '========================================'
Write-Host ''

$wrapper = Join-Path $projectRoot 'mvnw.cmd'
if (-not (Test-Path -LiteralPath $wrapper -PathType Leaf)) {
    Write-Host '[ERROR] mvnw.cmd is missing. Run this launcher from a complete project checkout.'
    exit 1
}

if ($null -eq (Get-Command java -ErrorAction SilentlyContinue)) {
    Write-Host '[ERROR] Java was not found. Install JDK 21 and add java to PATH.'
    exit 1
}

$port = 8080
if (-not [string]::IsNullOrWhiteSpace($env:MEDIASHELF_PORT)) {
    $parsedPort = 0
    $validPort = [int]::TryParse($env:MEDIASHELF_PORT, [ref]$parsedPort)
    if (-not $validPort -or $parsedPort -lt 1 -or $parsedPort -gt 65535) {
        Write-Host '[ERROR] MEDIASHELF_PORT must be an integer from 1 to 65535.'
        exit 1
    }
    $port = $parsedPort
}

$appUrl = "http://127.0.0.1:$port/"
if (Test-MediaShelf -Url $appUrl) {
    Write-Host "[READY] MediaShelf is already running at $appUrl"
    if ($env:MEDIASHELF_NO_BROWSER -ne '1') {
        Start-Process $appUrl
    }
    exit 0
}

if ([string]::IsNullOrWhiteSpace($env:MYSQL_PASSWORD)) {
    Write-Host '[ERROR] MYSQL_PASSWORD is not set.'
    Write-Host 'Set it as described in README.md or docs/USER_GUIDE.md, then run start.cmd again.'
    Write-Host 'Do not store the real password in project files.'
    exit 1
}

Write-Host '[1/3] Checking local MySQL...'
if (-not (Test-TcpPort -HostName '127.0.0.1' -Port 3306)) {
    $service = Get-Service -ErrorAction SilentlyContinue |
            Where-Object { $_.Name -match 'mysql|maria' -or $_.DisplayName -match 'mysql|maria' } |
            Select-Object -First 1

    if ($null -eq $service) {
        Write-Host '[ERROR] No MySQL/MariaDB service was found and 127.0.0.1:3306 is unavailable.'
        exit 1
    }

    try {
        Start-Service -Name $service.Name
    } catch {
        Write-Host "[ERROR] Could not start database service $($service.Name). Start it as an administrator and retry."
        exit 1
    }

    $mysqlReady = $false
    for ($attempt = 0; $attempt -lt 20; $attempt++) {
        if (Test-TcpPort -HostName '127.0.0.1' -Port 3306) {
            $mysqlReady = $true
            break
        }
        Start-Sleep -Milliseconds 500
    }
    if (-not $mysqlReady) {
        Write-Host '[ERROR] The database service was started, but 127.0.0.1:3306 is still unavailable.'
        exit 1
    }
}
Write-Host '[OK] MySQL is reachable.'

Write-Host '[2/3] Preparing process-only local database settings...'
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://127.0.0.1:3306/media_game_collection?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8'
$env:SERVER_PORT = [string]$port
Write-Host '[OK] Repository configuration files were not changed.'

Write-Host '[3/3] Starting MediaShelf...'
Write-Host "Application URL: $appUrl"
Write-Host 'Press Ctrl+C in this window to stop the application.'
Write-Host ''

$browserJob = $null
if ($env:MEDIASHELF_NO_BROWSER -ne '1') {
    $browserJob = Start-Job -ScriptBlock {
        param($Url)
        $ProgressPreference = 'SilentlyContinue'
        for ($attempt = 0; $attempt -lt 60; $attempt++) {
            try {
                $response = Invoke-WebRequest -UseBasicParsing -Uri $Url -TimeoutSec 2
                if ($response.StatusCode -eq 200) {
                    Start-Process $Url
                    return
                }
            } catch {
            }
            Start-Sleep -Seconds 1
        }
    } -ArgumentList $appUrl
}

try {
    & $wrapper spring-boot:run
    $appExitCode = $LASTEXITCODE
} finally {
    if ($null -ne $browserJob) {
        if ($browserJob.State -eq 'Running') {
            Stop-Job -Job $browserJob
        }
        Remove-Job -Job $browserJob -Force
    }
}

if ($appExitCode -ne 0) {
    Write-Host ''
    Write-Host "[ERROR] MediaShelf stopped with exit code $appExitCode."
    Write-Host 'Review the Maven/Spring Boot log above and see docs/USER_GUIDE.md.'
} else {
    Write-Host ''
    Write-Host 'MediaShelf has stopped.'
}

exit $appExitCode
