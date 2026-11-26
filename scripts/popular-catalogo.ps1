<#
  Popula o catalogo com os 5 servicos do design (design/concept.html), via API, como ADMIN.
  Dados: scripts\catalogo-inicial.json (mesma fonte usada para conferir o design).
  Requisito: aplicacao no ar (docker compose up -d) e .env criado (scripts\preparar-ambiente).
  Uso (cmd ou PowerShell, na raiz do projeto):
      scripts\popular-catalogo.cmd
      powershell -ExecutionPolicy Bypass -File scripts\popular-catalogo.ps1 [-Substituir]
  Idempotente: servicos com o mesmo nome sao ignorados.
  -Substituir : apaga e recria os servicos de mesmo nome (nao mexe nos demais).
#>
param([switch]$Substituir)

$ErrorActionPreference = 'Continue'
$Raiz = Split-Path -Parent $PSScriptRoot
Set-Location $Raiz
$EnvArquivo = Join-Path $Raiz '.env'
if (-not (Test-Path $EnvArquivo)) {
    Write-Host '.env nao encontrado. Rode scripts\preparar-ambiente.ps1 e suba o Compose (docker compose up --build -d).' -ForegroundColor Red
    exit 2
}
$Porta = 80
$Senha = 'admin123'
$l = Select-String -Path $EnvArquivo -Pattern '^\s*OFICINA_PORTA=(\d+)' | Select-Object -First 1
if ($l) { $Porta = [int]$l.Matches[0].Groups[1].Value }
$l = Select-String -Path $EnvArquivo -Pattern '^\s*OFICINA_ADMIN_SENHA=(.+)$' | Select-Object -First 1
if ($l) { $Senha = $l.Matches[0].Groups[1].Value.Trim() }
$Base = "http://localhost:$Porta"

function Chamar([string]$Metodo, [string]$Caminho, [string]$Corpo = '', [string]$Token = '') {
    $cabecalhos = @{}
    if ($Token) { $cabecalhos['Authorization'] = "Bearer $Token" }
    $p = @{ Uri = ($Base + $Caminho); Method = $Metodo; Headers = $cabecalhos; UseBasicParsing = $true; TimeoutSec = 30 }
    if ($Corpo) {
        $p['Body'] = [System.Text.Encoding]::UTF8.GetBytes($Corpo)
        $p['ContentType'] = 'application/json; charset=utf-8'
    }
    try {
        $r = Invoke-WebRequest @p
        return [pscustomobject]@{ Status = [int]$r.StatusCode; Body = [string]$r.Content }
    } catch {
        $resp = $_.Exception.Response
        if ($resp) {
            $texto = ''
            try { $sr = New-Object System.IO.StreamReader($resp.GetResponseStream()); $texto = $sr.ReadToEnd() } catch { }
            return [pscustomobject]@{ Status = [int]$resp.StatusCode; Body = $texto }
        }
        return [pscustomobject]@{ Status = 0; Body = $_.Exception.Message }
    }
}

# No Windows PowerShell 5.1, ConvertFrom-Json entrega um array JSON como um unico objeto no pipeline.
function ParaLista([string]$Corpo) {
    $o = $Corpo | ConvertFrom-Json
    if ($null -eq $o) { return ,@() }
    return ,@($o | ForEach-Object { $_ })
}

Write-Host "Populando o catalogo em $Base ..." -ForegroundColor Cyan

# 1. login ADMIN
$r = Chamar 'POST' '/api/auth/login' (@{ senha = $Senha } | ConvertTo-Json -Compress)
if ($r.Status -ne 200) {
    Write-Host "Login falhou (status $($r.Status)). A aplicacao esta no ar? Rode: docker compose up --build -d" -ForegroundColor Red
    exit 1
}
$Token = ($r.Body | ConvertFrom-Json).token

# 2. dados do design
$arquivo = Join-Path $PSScriptRoot 'catalogo-inicial.json'
$itens = ParaLista (Get-Content -Raw -Encoding UTF8 $arquivo)

# 3. servicos ja cadastrados
$r = Chamar 'GET' '/api/servicos'
$existentes = @()
if ($r.Status -eq 200) { $existentes = ParaLista $r.Body }

$falhas = 0
foreach ($item in $itens) {
    $nome = $item.nome
    $igual = @($existentes | Where-Object { $_.nome -eq $nome })
    if ($igual.Count -gt 0) {
        if (-not $Substituir) {
            Write-Host ("  [IGNORADO] {0} (ja existe; use -Substituir para recriar)" -f $nome) -ForegroundColor Yellow
            continue
        }
        foreach ($e in $igual) {
            $d = Chamar 'DELETE' ("/api/servicos/" + $e.id) '' $Token
            if ($d.Status -ne 204) { Write-Host ("  [FALHOU] nao consegui apagar {0} (status {1})" -f $nome, $d.Status) -ForegroundColor Red }
        }
    }
    $corpo = $item | ConvertTo-Json -Depth 8 -Compress
    $c = Chamar 'POST' '/api/servicos' $corpo $Token
    if ($c.Status -eq 201) { Write-Host ("  [CRIADO]   {0}" -f $nome) -ForegroundColor Green }
    else { $falhas++; Write-Host ("  [FALHOU]   {0} (status {1}) {2}" -f $nome, $c.Status, $c.Body) -ForegroundColor Red }
}

# 4. conferencia: ordem, categoria e total de cada servico contra o esperado do design
Write-Host "`nConferencia do catalogo (GET /api/servicos):" -ForegroundColor Cyan
$r = Chamar 'GET' '/api/servicos'
$lista = @()
if ($r.Status -eq 200) { $lista = ParaLista $r.Body }
$i = 0
foreach ($s in $lista) {
    $i++
    Write-Host ("  {0:00} / {1,-9} {2,-36} R$ {3}" -f $i, $s.categoria, $s.nome, $s.precoTotalReferencia)
}
foreach ($item in $itens) {
    $esperado = 0.0
    foreach ($c in $item.componentesPreco) { $esperado += [math]::Round([double]$c.quantidade * [double]$c.valorUnitario, 2) }
    $achado = @($lista | Where-Object { $_.nome -eq $item.nome }) | Select-Object -First 1
    if ($achado -and ([double]$achado.precoTotalReferencia -eq $esperado)) {
        Write-Host ("  [PASSOU] {0}: total {1} confere" -f $item.nome, $esperado) -ForegroundColor Green
    } else {
        $falhas++
        Write-Host ("  [FALHOU] {0}: esperado {1}" -f $item.nome, $esperado) -ForegroundColor Red
    }
}

Write-Host ''
if ($falhas -eq 0) {
    Write-Host "Catalogo pronto. Abra $Base e compare a secao 'Servicos em destaque' com design\concept.html." -ForegroundColor Green
    exit 0
}
Write-Host "$falhas problema(s). Veja as mensagens acima." -ForegroundColor Red
exit 1
