# Perfil do HY300 Pro. Lido pelos scripts (limpeza.ps1, desfazer-tudo.ps1).
# Ainda nao testado: o nome no aparelho e um palpite e a lista de limpeza esta vazia.
@{
    Nome            = "HY300 Pro"
    # Nome que o aparelho informa em ro.product.model (a confirmar)
    NomesNoAparelho = @("HY300 Pro", "HY300Pro", "HY300_Pro")
    Chip            = "Allwinner H713"
    Android         = "11"
    Situacao        = "Deve funcionar"
    # Vazio ate alguem testar neste modelo. Veja modelos/hy300/perfil.psd1 como exemplo.
    Limpeza         = @()
}
