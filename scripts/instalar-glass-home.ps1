# Instala o Glass Home no projetor, define como tela inicial e (opcional) salva a sua chave do TMDB.
# Uso:
#   powershell -ExecutionPolicy Bypass -File .\scripts\instalar-glass-home.ps1 -IP 192.168.x.x -Chave SUA_CHAVE_TMDB
# O GlassHome.apk precisa estar na mesma pasta deste script, na pasta acima ou informado com -Apk.
param(
    [Parameter(Mandatory = $true)][string]$IP,
    [string]$Chave = "",
    [string]$Apk = ""
)

$adb = (Get-Command adb -ErrorAction SilentlyContinue).Source
if (-not $adb) { Write-Host "adb nao encontrado. Rode: winget install Google.PlatformTools  e abra um PowerShell novo." -ForegroundColor Red; exit 1 }

if (-not $Apk) {
    $Apk = @("$PSScriptRoot\GlassHome.apk", "$PSScriptRoot\..\GlassHome.apk", "$PSScriptRoot\..\launcher\GlassHome.apk", "$env:USERPROFILE\Downloads\GlassHome.apk") |
        Where-Object { Test-Path $_ } | Select-Object -First 1
}
if (-not $Apk -or -not (Test-Path $Apk)) { Write-Host "GlassHome.apk nao encontrado. Baixe em Releases e coloque na pasta Downloads." -ForegroundColor Red; exit 1 }

$s = "${IP}:5555"
& $adb connect $s
Start-Sleep 2
if ((& $adb -s $s get-state 2>&1) -notmatch "device") {
    Write-Host "Nao conectou. Veja se o projetor esta ligado, no mesmo Wi-Fi, com Depuracao ADB ligada, e aceite o aviso na tela." -ForegroundColor Red
    exit 1
}

Write-Host "1/3 Instalando $Apk ..."
& $adb -s $s install -r $Apk

Write-Host "2/3 Definindo como tela inicial ..."
& $adb -s $s shell cmd package set-home-activity br.projetor.glass/.MainActivity

if ($Chave) {
    Write-Host "3/3 Salvando a chave do TMDB no projetor ..."
    & $adb -s $s shell am start -n br.projetor.glass/.MainActivity --es tmdb_key $Chave | Out-Null
} else {
    Write-Host "3/3 Sem chave do TMDB: a home funciona, mas sem os filmes. Rode de novo com -Chave quando tiver uma." -ForegroundColor Yellow
}
& $adb -s $s shell input keyevent KEYCODE_HOME
Write-Host ""
Write-Host "Pronto! Olhe para o projetor." -ForegroundColor Green
