# Desativa os apps de fabrica que testei no HY300 (testes de fabrica, atualizadores, app de anuncio).
# Nada e apagado: cada app pode ser reativado com  adb shell pm enable <pacote>  ou com desfazer-tudo.ps1.
# Uso:  powershell -ExecutionPolicy Bypass -File .\scripts\limpeza-hy300.ps1 -IP 192.168.x.x
param([Parameter(Mandatory = $true)][string]$IP)

$adb = (Get-Command adb -ErrorAction SilentlyContinue).Source
if (-not $adb) { Write-Host "adb nao encontrado. Rode: winget install Google.PlatformTools  e abra um PowerShell novo." -ForegroundColor Red; exit 1 }
$s = "${IP}:5555"
& $adb connect $s | Out-Null

$grupos = [ordered]@{
    "Grupo 1 - testes de fabrica e app de anuncio" = @(
        "com.hotack.banner", "com.hotack.hotackfeaturestest", "com.hotack.writesn", "com.htc.hyk_test",
        "com.softwinner.dragonatt", "com.softwinner.dragonbox", "com.softwinner.agingdragonbox", "com.softwinner.awlogsettings")
    "Grupo 2 - atualizadores de fabrica e player duplicado" = @(
        "android.rockchip.update.service", "com.htc.htcotaupdate", "org.courville.nova")
}

$instalados = (& $adb -s $s shell pm list packages) -replace '^package:', ''
foreach ($g in $grupos.Keys) {
    $lista = $grupos[$g] | Where-Object { $instalados -contains $_ }
    if (-not $lista) { Write-Host "$g : nada para fazer neste aparelho."; continue }
    Write-Host ""
    Write-Host $g -ForegroundColor Cyan
    $lista | ForEach-Object { Write-Host "  $_" }
    if ((Read-Host "Desativar estes apps? (s/n)") -ne "s") { continue }
    foreach ($p in $lista) { & $adb -s $s shell pm disable-user --user 0 $p }
    Write-Host "Feito. Confira no projetor: trapezio, foco, HDMI e tela inicial. Se algo parou, rode desfazer-tudo.ps1." -ForegroundColor Green
    Read-Host "Aperte Enter para continuar"
}
