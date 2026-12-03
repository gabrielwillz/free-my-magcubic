# Funcoes usadas pelos outros scripts. Nao precisa rodar este arquivo.

function Find-Adb {
    $adb = (Get-Command adb -ErrorAction SilentlyContinue).Source
    if (-not $adb) {
        $adb = @("$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe", "$env:ANDROID_HOME\platform-tools\adb.exe",
                 "C:\Android\sdk\platform-tools\adb.exe") | Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
    }
    if (-not $adb) {
        Write-Host "adb nao encontrado. Rode: winget install Google.PlatformTools  e abra um PowerShell novo." -ForegroundColor Red
        exit 1
    }
    return $adb
}

# Conecta e confere se o projetor respondeu. Devolve o endereco "IP:5555".
function Connect-Projetor([string]$adb, [string]$IP) {
    $s = "${IP}:5555"
    & $adb connect $s | Out-Null
    Start-Sleep 2
    if ((& $adb -s $s get-state 2>&1) -notmatch "device") {
        Write-Host "Nao conectou. Veja se o projetor esta ligado, no mesmo Wi-Fi, com Depuracao ADB ligada, e aceite o aviso na tela." -ForegroundColor Red
        exit 1
    }
    return $s
}

function Get-Prop([string]$adb, [string]$s, [string]$nome) {
    return ([string](& $adb -s $s shell getprop $nome)).Trim()
}

# Descobre modelo, chip e versao do Android.
function Get-Aparelho([string]$adb, [string]$s) {
    $modelo  = Get-Prop $adb $s "ro.product.model"
    $hw      = Get-Prop $adb $s "ro.hardware"
    $soc     = Get-Prop $adb $s "ro.soc.manufacturer"
    $socMod  = Get-Prop $adb $s "ro.soc.model"
    $android = Get-Prop $adb $s "ro.build.version.release"

    $fabricante = "desconhecido"
    if ($hw -like "sun*" -or $soc -match "(?i)allwinner") { $fabricante = "Allwinner" }
    elseif ($hw -match "(?i)amlogic" -or $soc -match "(?i)amlogic") { $fabricante = "Amlogic" }
    elseif ($hw -match "(?i)^mt|mediatek" -or $soc -match "(?i)mediatek") { $fabricante = "MediaTek" }
    elseif ($hw -match "(?i)rk|rockchip" -or $soc -match "(?i)rockchip") { $fabricante = "Rockchip" }

    $chip = if ($hw -eq "sun50iw12p1") { "H713" } elseif ($socMod) { $socMod } else { $hw }

    return [pscustomobject]@{
        Modelo     = $modelo
        Fabricante = $fabricante
        Chip       = $chip
        Android    = $android
    }
}

function Show-Aparelho($a) {
    Write-Host ("Aparelho: {0}  |  chip {1} {2}  |  Android {3}" -f $a.Modelo, $a.Fabricante, $a.Chip, $a.Android) -ForegroundColor Cyan
    $p = Get-Perfil $a.Modelo
    if ($p) { Write-Host ("Modelo reconhecido: {0} ({1}). Guia: modelos\{2}\README.md" -f $p.Nome, $p.Situacao, $p.Pasta) }
    else { Write-Host "Modelo sem pasta propria em modelos\. Os scripts funcionam, mas sem a limpeza." -ForegroundColor Yellow }
}

# ===================== perfis dos modelos (modelos\<pasta>\perfil.psd1) =====================
function Get-TodosPerfis {
    $raiz = Join-Path $PSScriptRoot "..\modelos"
    Get-ChildItem $raiz -Directory -ErrorAction SilentlyContinue | ForEach-Object {
        $arq = Join-Path $_.FullName "perfil.psd1"
        if (Test-Path $arq) {
            $p = Import-PowerShellDataFile $arq
            $p.Pasta = $_.Name
            [pscustomobject]$p
        }
    }
}

function ConvertTo-NomeSimples([string]$n) { return ($n.ToLower() -replace '[^a-z0-9]', '') }

# Perfil pelo nome do aparelho (ro.product.model) ou pelo nome da pasta (-Modelo hy320).
function Get-Perfil([string]$nome) {
    if (-not $nome) { return $null }
    $alvo = ConvertTo-NomeSimples $nome
    foreach ($p in Get-TodosPerfis) {
        $nomes = @($p.Pasta, $p.Nome) + $p.NomesNoAparelho
        if ($nomes | Where-Object { (ConvertTo-NomeSimples $_) -eq $alvo }) { return $p }
    }
    return $null
}

# Tela inicial de fabrica: a primeira tela inicial instalada que nao e o Glass Home,
# o FLauncher nem a tela de emergencia do Android.
function Get-HomeFabrica([string]$adb, [string]$s) {
    $fora = 'br\.projetor\.glass/|me\.efesser\.flauncher/|FallbackHome|com\.android\.settings/'
    $linhas = & $adb -s $s shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME
    $homes = $linhas | ForEach-Object { $_.Trim() } | Where-Object { $_ -match '^[\w\.]+/[\w\.\$]+$' -and $_ -notmatch $fora }
    return ($homes | Select-Object -First 1)
}

# O aparelho tem a regra que desliga o pendrive alguns segundos depois de ligar?
# (persist.sys.usb0device=1 passa a porta USB para modo dispositivo.)
function Test-RegraPendrive([string]$adb, [string]$s) {
    $r = & $adb -s $s shell "grep -rl 'persist.sys.usb0device' /vendor/etc/init /odm/etc/init /system/etc/init 2>/dev/null"
    return [bool]($r | Where-Object { $_ -match '\.rc$' })
}
