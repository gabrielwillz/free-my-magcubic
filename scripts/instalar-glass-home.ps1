# Instala o Glass Home no projetor, define como tela inicial e (opcional) salva a sua chave do TMDB.
# Uso:
#   powershell -ExecutionPolicy Bypass -File .\scripts\instalar-glass-home.ps1 -IP 192.168.x.x -Chave SUA_CHAVE_TMDB
# O GlassHome.apk precisa estar na mesma pasta deste script, na pasta acima ou informado com -Apk.
param(
    [Parameter(Mandatory = $true)][string]$IP,
    [string]$Chave = "",
    [string]$Apk = ""
)
. "$PSScriptRoot\comum.ps1"

$adb = Find-Adb

if (-not $Apk) {
    $Apk = @("$PSScriptRoot\GlassHome.apk", "$PSScriptRoot\..\GlassHome.apk", "$PSScriptRoot\..\launcher\GlassHome.apk", "$env:USERPROFILE\Downloads\GlassHome.apk") |
        Where-Object { Test-Path $_ } | Select-Object -First 1
}
if (-not $Apk -or -not (Test-Path $Apk)) { Write-Host "GlassHome.apk nao encontrado. Baixe em Releases e coloque na pasta Downloads." -ForegroundColor Red; exit 1 }

$s = Connect-Projetor $adb $IP
$aparelho = Get-Aparelho $adb $s
Show-Aparelho $aparelho
$perfil = Get-Perfil $aparelho.Modelo
if (-not $perfil -or $perfil.Situacao -ne "Testado") {
    Write-Host "Este modelo ainda nao foi testado. Deve funcionar; se algo der errado, abra uma issue no GitHub (veja o README)." -ForegroundColor Yellow
}
$fabrica = Get-HomeFabrica $adb $s
if ($fabrica) { Write-Host "Tela inicial de fabrica: $fabrica (para voltar a ela, use desfazer-tudo.ps1)" }

Write-Host "1/3 Instalando $Apk ..."
& $adb -s $s install -r $Apk

Write-Host "2/3 Definindo como tela inicial ..."
& $adb -s $s shell cmd package set-home-activity br.projetor.glass/.MainActivity

if ($Chave) {
    Write-Host "3/3 Salvando a chave do TMDB no projetor ..."
    & $adb -s $s shell am start -n br.projetor.glass/.MainActivity --es tmdb_key $Chave | Out-Null
} else {
    Write-Host "3/3 Nenhuma chave nova do TMDB. Se voce ja tinha salvo uma, ela continua. Se nunca salvou, rode de novo com -Chave." -ForegroundColor Yellow
}
& $adb -s $s shell input keyevent KEYCODE_HOME
Write-Host ""
Write-Host "Pronto! Olhe para o projetor." -ForegroundColor Green
if (Test-RegraPendrive $adb $s) {
    if ((Get-Prop $adb $s "persist.sys.usb0device") -ne "0") {
        Write-Host "Dica: neste aparelho o pendrive some depois de ligar. Para corrigir, rode corrigir-pendrive.ps1 (veja o README)."
    }
}
