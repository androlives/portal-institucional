# Cria o .env local a partir do .env.example: senha demonstrativa e chave JWT aleatória por máquina.
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
if (Test-Path .env) { Write-Host '.env já existe; nada foi alterado.'; exit 0 }
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$chave = [Convert]::ToBase64String($bytes).Replace('+', '-').Replace('/', '_').TrimEnd('=')
$texto = (Get-Content .env.example -Raw -Encoding UTF8).Replace('<senha-administrativa-local>', 'admin123').Replace('<chave-base64url-gerada>', $chave)
# UTF-8 sem BOM, para o Compose ler o nome da primeira variável corretamente
[System.IO.File]::WriteAllText((Join-Path (Get-Location) '.env'), $texto, (New-Object System.Text.UTF8Encoding $false))
Write-Host '.env criado. Senha de demonstração do ambiente local: admin123 (troque em .env se quiser).'
