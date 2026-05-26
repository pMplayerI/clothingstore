$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$backupDir = Join-Path $root "backups\minio"
New-Item -ItemType Directory -Force -Path $backupDir | Out-Null

$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$outputName = "clothes-$timestamp"

Push-Location $root
try {
    docker run --rm --network clothingstore_default -v "${backupDir}:/backup" --entrypoint /bin/sh minio/mc -c "mc alias set local http://minio:9000 minioadmin minioadmin && mc mirror local/clothes /backup/$outputName"
}
finally {
    Pop-Location
}

Write-Output (Join-Path $backupDir $outputName)
