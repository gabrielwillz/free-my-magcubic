# Perfil do HY350 Max. Lido pelos scripts (limpeza.ps1, desfazer-tudo.ps1).
# Ainda nao testado: o nome no aparelho e um palpite e a lista de limpeza esta vazia.
@{
    Nome            = "HY350 Max"
    # Nome que o aparelho informa em ro.product.model (a confirmar)
    NomesNoAparelho = @("HY350 Max", "HY350Max", "HY350_Max")
    Chip            = "Allwinner H726"
    Android         = "14"
    Situacao        = "Ainda nao testado"
    # Vazio ate alguem testar neste modelo. Veja modelos/hy300/perfil.psd1 como exemplo.
    Limpeza         = @()
}
