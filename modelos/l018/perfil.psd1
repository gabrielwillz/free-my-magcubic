# Perfil do L018. Lido pelos scripts (limpeza.ps1, desfazer-tudo.ps1).
# Ainda nao testado: o nome no aparelho e um palpite e a lista de limpeza esta vazia.
@{
    Nome            = "L018"
    # Nome que o aparelho informa em ro.product.model (a confirmar)
    NomesNoAparelho = @("L018")
    Chip            = "Allwinner H713 ou H726"
    Android         = "11 ou 14"
    Situacao        = "Ainda nao testado"
    # Vazio ate alguem testar neste modelo. Veja modelos/hy300/perfil.psd1 como exemplo.
    Limpeza         = @()
}
