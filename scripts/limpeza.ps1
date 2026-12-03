# Desativa apps de fabrica que nao fazem falta (testes de fabrica, atualizadores, app de anuncio).
# A lista vem do perfil do modelo: modelos\<modelo>\perfil.psd1. Cada grupo pede confirmacao.
# Nada e apagado: cada app pode ser reativado com  adb shell pm enable <pacote>  ou com desfazer-tudo.ps1.
# Uso:  powershell -ExecutionPolicy Bypass -File .\scripts\limpeza.ps1 -IP 192.168.x.x
# Para usar a lista de outro modelo (por sua conta e risco):  -Modelo hy300
param(
    [Parameter(Mandatory = $true)][string]$IP,
    [string]$Modelo = ""
)
. "$PSScriptRoot\comum.ps1"

$adb = Find-Adb
$s = Connect-Projetor $adb $IP
$aparelho = Get-Aparelho $adb $s
Show-Aparelho $aparelho

if ($Modelo) {
    $perfil = Get-Perfil $Modelo
    if (-not $perfil) {
        Write-Host "Nao conheco o modelo '$Modelo'. Opcoes: $((Get-TodosPerfis).Pasta -join ', ')" -ForegroundColor Red
        exit 1
    }
    Write-Host "Usando a lista do $($perfil.Nome), como voce pediu." -ForegroundColor Yellow
} else {
    $perfil = Get-Perfil $aparelho.Modelo
}

if (-not $perfil -or -not $perfil.Limpeza) {
    Write-Host "Ainda nao ha uma lista de limpeza testada para este modelo. Nada foi alterado." -ForegroundColor Yellow
    Write-Host "Se voce testar uma, mande pelo GitHub (veja 'Tem outro modelo? Ajude a testar' no README)."
    exit 0
}

$instalados = (& $adb -s $s shell pm list packages) -replace '^package:', ''
foreach ($g in $perfil.Limpeza) {
    $lista = $g.Pacotes | Where-Object { $instalados -contains $_ }
    if (-not $lista) { Write-Host "$($g.Grupo) : nada para fazer neste aparelho."; continue }
    Write-Host ""
    Write-Host $g.Grupo -ForegroundColor Cyan
    $lista | ForEach-Object { Write-Host "  $_" }
    if ((Read-Host "Desativar estes apps? (s/n)") -ne "s") { continue }
    foreach ($p in $lista) { & $adb -s $s shell pm disable-user --user 0 $p }
    Write-Host "Feito. Confira no projetor: trapezio, foco, HDMI e tela inicial. Se algo parou, rode desfazer-tudo.ps1." -ForegroundColor Green
    Read-Host "Aperte Enter para continuar"
}
