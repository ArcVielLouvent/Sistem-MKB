# Menjalankan backend ke database Neon tanpa ada secret yang disalin antar laptop (versi Windows PowerShell).
# Login Neon lewat browser (OAuth) sekali; kredensial diambil on-demand oleh neonctl dan hanya hidup di proses ini.
# Syarat: Node.js (npx), JDK 21, Maven, akun Neon sudah diundang ke project (lihat docs/DATABASE.md).
$ErrorActionPreference = "Stop"

$ProjectId = if ($env:NEON_PROJECT_ID) { $env:NEON_PROJECT_ID } else { "fancy-haze-36499301" }
$Database  = if ($env:NEON_DATABASE) { $env:NEON_DATABASE } else { "neondb" }
$Branch    = $env:NEON_BRANCH

if (-not (Get-Command npx -ErrorAction SilentlyContinue)) { throw "Butuh Node.js (npx) untuk neonctl." }

npx --yes neonctl@latest me *> $null
if ($LASTEXITCODE -ne 0) {
    Write-Host "Belum login Neon. Browser akan terbuka untuk login..."
    npx --yes neonctl@latest auth
}

$neonArgs = @("connection-string")
if ($Branch) { $neonArgs += $Branch }
$neonArgs += @("--project-id", $ProjectId, "--database-name", $Database, "--pooled")
$uri = (npx --yes neonctl@latest @neonArgs | Out-String).Trim()

if ($uri -notmatch '^postgres(ql)?://([^:]+):([^@]+)@([^/]+)/([^?]+)') { throw "Format connection string tidak dikenali." }
$env:DATABASE_USERNAME = $Matches[2]
$env:DATABASE_PASSWORD = $Matches[3]
$env:DATABASE_URL = "jdbc:postgresql://$($Matches[4])/$($Matches[5])?sslmode=require"
$env:SPRING_PROFILES_ACTIVE = "postgres"

Set-Location (Join-Path $PSScriptRoot "..\backend")
mvn -B spring-boot:run
