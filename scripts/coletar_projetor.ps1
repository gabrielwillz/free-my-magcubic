# Coleta o estado atual do projetor via ADB (somente leitura, nao altera nada).
# Uso:  powershell -ExecutionPolicy Bypass -File .\coletar_projetor.ps1 -IP 192.168.x.x
# ATENCAO: a coleta completa contem dados do SEU aparelho (serial, MAC, rede Wi-Fi).
#          Nao publique essa pasta.
# Para enviar numa issue do GitHub, use -ParaCompartilhar: pula Wi-Fi, Bluetooth, logs e a
# captura de tela, e tira serial, MAC e nome do aparelho dos arquivos que ficam.
param(
    [Parameter(Mandatory = $true)][string]$IP,
    [string]$Saida = (Join-Path (Get-Location) "coletas"),
    [switch]$ParaCompartilhar
)

$ErrorActionPreference = "Continue"

# 1. Localizar o adb (PATH, winget ou Android SDK)
$adb = (Get-Command adb -ErrorAction SilentlyContinue).Source
if (-not $adb) {
    $candidatos = @(
        "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe",
        "$env:ANDROID_HOME\platform-tools\adb.exe",
        "$env:ANDROID_SDK_ROOT\platform-tools\adb.exe",
        "C:\Android\sdk\platform-tools\adb.exe",
        "C:\Android\platform-tools\adb.exe"
    )
    $adb = $candidatos | Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
}
if (-not $adb) { Write-Host "adb nao encontrado. Instale com: winget install Google.PlatformTools" -ForegroundColor Red; exit 1 }
Write-Host "Usando adb: $adb"

# 2. Conectar
& $adb connect "${IP}:5555"
Start-Sleep -Seconds 2
$estado = & $adb -s "${IP}:5555" get-state 2>&1
Write-Host "Estado: $estado"
if ($estado -notmatch "device") {
    Write-Host "Nao conectou. Confira: projetor ligado, mesmo Wi-Fi, IP certo, Depuracao ADB ligada e aviso aceito no projetor." -ForegroundColor Red
    exit 1
}

# 3. Pasta de saida
$data = Get-Date -Format "yyyyMMdd_HHmm"
$pasta = Join-Path $Saida "coleta_$data"
New-Item -ItemType Directory -Force -Path $pasta | Out-Null

# Arquivos que so entram na coleta completa (tem rede, contas, logs ou o que esta na tela)
$privados = "02_data_fuso.txt", "44_servicos_rodando.txt", "50_wifi.txt", "51_conectividade.txt", "53_dns_host.txt",
    "70_dumpsys_package.txt", "72_admin_dispositivo.txt", "80_logcat_crash.txt", "81_logcat_erros.txt",
    "82_janela_foco.txt", "84_bluetooth.txt"

function Coletar($arquivo, $comando) {
    if ($ParaCompartilhar -and $privados -contains $arquivo) { return }
    Write-Host "-> $arquivo"
    cmd /c "`"$adb`" -s ${IP}:5555 $comando > `"$pasta\$arquivo`" 2>&1"
}

Coletar "00_id.txt"                  "shell id"
Coletar "01_getprop.txt"             "shell getprop"
Coletar "02_data_fuso.txt"           "shell date"

Coletar "10_pacotes_todos.txt"       "shell pm list packages -f -i -U"
Coletar "11_pacotes_sistema.txt"     "shell pm list packages -s"
Coletar "12_pacotes_terceiros.txt"   "shell pm list packages -3"
Coletar "13_pacotes_desativados.txt" "shell pm list packages -d"
Coletar "14_pacotes_ativos.txt"      "shell pm list packages -e"

Coletar "20_settings_global.txt"     "shell settings list global"
Coletar "21_settings_system.txt"     "shell settings list system"
Coletar "22_settings_secure.txt"     "shell settings list secure"

Coletar "30_home_ativa.txt"          "shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME"
Coletar "31_home_resolvida.txt"      "shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME"
Coletar "32_leanback.txt"            "shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER"

Coletar "40_proc_meminfo.txt"        "shell cat /proc/meminfo"
Coletar "41_dumpsys_meminfo.txt"     "shell dumpsys meminfo"
Coletar "42_top.txt"                 "shell top -b -n 1 -m 25"
Coletar "43_ps.txt"                  "shell ps -A"
Coletar "44_servicos_rodando.txt"    "shell dumpsys activity services"
Coletar "45_armazenamento.txt"       "shell df -h"
Coletar "46_uptime.txt"              "shell uptime"

Coletar "50_wifi.txt"                "shell dumpsys wifi"
Coletar "51_conectividade.txt"       "shell dumpsys connectivity"
Coletar "52_dns.txt"                 "shell settings get global private_dns_mode"
Coletar "53_dns_host.txt"            "shell settings get global private_dns_specifier"

Coletar "61_netflix.txt"             "shell dumpsys package com.netflix.ninja"
Coletar "70_dumpsys_package.txt"     "shell dumpsys package"
Coletar "71_acessibilidade.txt"      "shell settings get secure enabled_accessibility_services"
Coletar "72_admin_dispositivo.txt"   "shell dumpsys device_policy"

Coletar "80_logcat_crash.txt"        "logcat -b crash -d"
Coletar "81_logcat_erros.txt"        "logcat -b main -d *:E"
Coletar "82_janela_foco.txt"         "shell dumpsys window windows"
Coletar "83_entradas_tv.txt"         "shell dumpsys tv_input"
Coletar "84_bluetooth.txt"           "shell dumpsys bluetooth_manager"
Coletar "85_tela.txt"                "shell wm size"
Coletar "86_regra_usb.txt"           "shell grep -r usb0device /vendor/etc/init /odm/etc/init /system/etc/init"

if ($ParaCompartilhar) {
    # Tira linhas com identificadores do aparelho e mascara enderecos MAC.
    $sensivel = "(?i)serial|\bsn\b|guid|ssid|wifi_|bluetooth_(address|name)|android_id|device_name|imei|chipid|cpu\.id|mac_?addr|wlan|ro\.boot\.(serialno|mac)"
    $serial = ([string](& $adb -s "${IP}:5555" shell getprop ro.serialno)).Trim()
    Get-ChildItem $pasta -Filter *.txt | ForEach-Object {
        $linhas = Get-Content $_.FullName | Where-Object { $_ -notmatch $sensivel } |
            ForEach-Object { $_ -replace "([0-9A-Fa-f]{2}[:-]){5}[0-9A-Fa-f]{2}", "xx:xx:xx:xx:xx:xx" } |
            ForEach-Object { if ($serial.Length -ge 6) { $_.Replace($serial, "<serial>") } else { $_ } }
        Set-Content $_.FullName $linhas -Encoding utf8
    }
} else {
# Captura da tela atual (feita direto para o PC, nada e gravado no projetor)
cmd /c "`"$adb`" -s ${IP}:5555 exec-out screencap -p > `"$pasta\90_tela.png`""
}

Compress-Archive -Path "$pasta\*" -DestinationPath "$pasta.zip" -Force
Write-Host ""
Write-Host "Pronto: $pasta.zip" -ForegroundColor Green
