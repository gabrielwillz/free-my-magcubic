# Faz o pendrive parar de sumir alguns segundos depois de ligar o projetor.
# So mexe no aparelho se ele tiver a regra de fabrica que desliga o pendrive (como o HY300); senao, avisa e nao faz nada.
# Uso:      powershell -ExecutionPolicy Bypass -File .\scripts\corrigir-pendrive.ps1 -IP 192.168.x.x
# Desfazer: powershell -ExecutionPolicy Bypass -File .\scripts\corrigir-pendrive.ps1 -IP 192.168.x.x -Desfazer
param(
    [Parameter(Mandatory = $true)][string]$IP,
    [switch]$Desfazer
)
. "$PSScriptRoot\comum.ps1"

$adb = Find-Adb
$s = Connect-Projetor $adb $IP
Show-Aparelho (Get-Aparelho $adb $s)

if (-not (Test-RegraPendrive $adb $s)) {
    Write-Host "Este aparelho nao tem a regra de fabrica que desliga o pendrive. Nada foi alterado." -ForegroundColor Yellow
    Write-Host "Se o pendrive nao aparece, confira se ele esta em FAT32 e encaixado ate o fim."
    exit 0
}

$atual = Get-Prop $adb $s "persist.sys.usb0device"
$quer  = if ($Desfazer) { "1" } else { "0" }
if ($atual -eq $quer) {
    if ($Desfazer) { Write-Host "A porta USB ja esta como veio de fabrica. Nada a fazer." -ForegroundColor Green }
    else { Write-Host "A correcao ja esta aplicada. Nada a fazer." -ForegroundColor Green }
    exit 0
}

if ($Desfazer) { Write-Host "Vou voltar a porta USB para o modo de fabrica e reiniciar o projetor." }
else { Write-Host "Vou deixar a porta USB sempre em modo pendrive e reiniciar o projetor." }
if ((Read-Host "Continuar? (s/n)") -ne "s") { Write-Host "Cancelado."; exit 0 }

& $adb -s $s shell setprop persist.sys.usb0device $quer
if ((Get-Prop $adb $s "persist.sys.usb0device") -ne $quer) {
    Write-Host "O projetor nao aceitou a mudanca. Nada foi alterado." -ForegroundColor Red
    exit 1
}
& $adb -s $s reboot
Write-Host "Pronto. O projetor esta reiniciando." -ForegroundColor Green
if (-not $Desfazer) { Write-Host "Com o pendrive encaixado, ele aparece em Arquivos, no cartao Pendrive. So funciona pendrive em FAT32." }
