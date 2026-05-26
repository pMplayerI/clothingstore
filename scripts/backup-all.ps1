$ErrorActionPreference = "Stop"

& (Join-Path $PSScriptRoot "backup-mariadb.ps1")
& (Join-Path $PSScriptRoot "backup-minio.ps1")
