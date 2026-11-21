# Desfaz as mudanças descritas em docs/historico.md, na ordem inversa.
# Uso:  powershell -ExecutionPolicy Bypass -File .\desfazer-tudo.ps1 -IP 192.168.x.x
# Opcional: -PastaApks <pasta> reinstala os APKs guardados antes de remover apps.
param(
    [Parameter(Mandatory = $true)][string]$IP,
    [string]$PastaApks = ""
)

$adb = (Get-Command adb -ErrorAction SilentlyContinue).Source
if (-not $adb) { Write-Host "adb nao encontrado." -ForegroundColor Red; exit 1 }
$s = "${IP}:5555"
& $adb connect $s | Out-Null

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

# 2. Home de fabrica
& $adb -s $s shell cmd package set-home-activity com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity

# 3. DNS privado desligado
& $adb -s $s shell settings put global private_dns_mode off

# 4. Animacoes no padrao
& $adb -s $s shell settings put global window_animation_scale 1.0
& $adb -s $s shell settings put global transition_animation_scale 1.0

# 5. Reativar pacotes (com.android.nfc fica de fora: ja vinha desativado de fabrica)
$pacotes = @(
    "com.htc.htcotaupdate", "android.rockchip.update.service", "org.courville.nova",
    "com.softwinner.awlogsettings", "com.softwinner.agingdragonbox", "com.softwinner.dragonbox",
    "com.softwinner.dragonatt", "com.htc.hyk_test", "com.hotack.writesn",
    "com.hotack.hotackfeaturestest", "com.hotack.banner"
)
foreach ($p in $pacotes) {
    Write-Host "Reativando $p"
    & $adb -s $s shell pm enable $p
}

Write-Host ""
Write-Host "Pronto. O fuso horario e o protetor de tela nao foram revertidos (o padrao de fabrica era pior)." -ForegroundColor Green
Write-Host "Glass Home e FLauncher continuam instalados; para remover: adb uninstall br.projetor.glass / me.efesser.flauncher"
