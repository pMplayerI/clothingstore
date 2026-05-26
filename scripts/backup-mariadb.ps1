$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$backupDir = Join-Path $root "backups\mariadb"
New-Item -ItemType Directory -Force -Path $backupDir | Out-Null

$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$output = Join-Path $backupDir "BanHangDB-$timestamp.sql"

Push-Location $root
try {
    docker compose exec -T mariadb mariadb-dump -uroot -pclothingstore_root BanHangDB | Out-File -FilePath $output -Encoding utf8
}
finally {
    Pop-Location
}

Write-Output $output
