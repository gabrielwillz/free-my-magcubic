# Desfaz as mudancas descritas em docs/historico.md, na ordem inversa.
# Uso:  powershell -ExecutionPolicy Bypass -File .\scripts\desfazer-tudo.ps1 -IP 192.168.x.x
# Opcional: -PastaApks <pasta> reinstala os APKs guardados antes de remover apps.
param(
    [Parameter(Mandatory = $true)][string]$IP,
    [string]$PastaApks = ""
)
. "$PSScriptRoot\comum.ps1"

$adb = Find-Adb
$s = Connect-Projetor $adb $IP
Show-Aparelho (Get-Aparelho $adb $s)

Write-Host "Isto vai reverter TODAS as mudancas do projeto no projetor $IP." -ForegroundColor Yellow
$r = Read-Host "Digite SIM para continuar"
if ($r -ne "SIM") { Write-Host "Cancelado."; exit 0 }

# 1. (Opcional) reinstalar apps removidos
if ($PastaApks -and (Test-Path $PastaApks)) {
    Get-ChildItem $PastaApks -Filter *.apk | ForEach-Object {
        Write-Host "Reinstalando $($_.Name)"
        & $adb -s $s install $_.FullName
    }
}

# 2. Tela inicial de fabrica (descoberta no proprio aparelho)
$inicial = Get-HomeFabrica $adb $s
if ($inicial) {
    Write-Host "Voltando a tela inicial de fabrica: $inicial"
    & $adb -s $s shell cmd package set-home-activity $inicial
} else {
    Write-Host "Nao achei a tela inicial de fabrica. Desinstale o Glass Home (adb uninstall br.projetor.glass) e o projetor volta para ela sozinho." -ForegroundColor Yellow
}

# 3. DNS privado desligado
& $adb -s $s shell settings put global private_dns_mode off

# 4. Animacoes no padrao
& $adb -s $s shell settings put global window_animation_scale 1.0
& $adb -s $s shell settings put global transition_animation_scale 1.0

# 5. Reativar os apps que a limpeza desativa (so os que existem neste aparelho).
#    com.android.nfc fica de fora: ja vinha desativado de fabrica.
$pacotes = @(
    "com.htc.htcotaupdate", "android.rockchip.update.service", "org.courville.nova",
    "com.softwinner.awlogsettings", "com.softwinner.agingdragonbox", "com.softwinner.dragonbox",
    "com.softwinner.dragonatt", "com.htc.hyk_test", "com.hotack.writesn",
    "com.hotack.hotackfeaturestest", "com.hotack.banner"
)
$instalados = (& $adb -s $s shell pm list packages) -replace '^package:', ''
foreach ($p in $pacotes | Where-Object { $instalados -contains $_ }) {
    Write-Host "Reativando $p"
    & $adb -s $s shell pm enable $p | Out-Null
}

# 6. Porta USB como veio de fabrica (so se o aparelho tiver a regra e ela tiver sido mudada)
$reiniciar = $false
if ((Test-RegraPendrive $adb $s) -and (Get-Prop $adb $s "persist.sys.usb0device") -eq "0") {
    Write-Host "Voltando a porta USB para o modo de fabrica (o pendrive volta a sumir depois de ligar)."
    & $adb -s $s shell setprop persist.sys.usb0device 1
    $reiniciar = $true
}

Write-Host ""
Write-Host "Pronto. O fuso horario e o protetor de tela nao foram revertidos (o padrao de fabrica era pior)." -ForegroundColor Green
Write-Host "Glass Home e FLauncher continuam instalados; para remover: adb uninstall br.projetor.glass / me.efesser.flauncher"
if ($reiniciar) { Write-Host "Reinicie o projetor para a mudanca da porta USB valer." }
