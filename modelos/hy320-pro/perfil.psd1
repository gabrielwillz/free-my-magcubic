# Perfil do HY320 Pro. Lido pelos scripts (limpeza.ps1, desfazer-tudo.ps1).
# Ainda nao testado: o nome no aparelho e um palpite e a lista de limpeza esta vazia.
@{
    Nome            = "HY320 Pro"
    # Nome que o aparelho informa em ro.product.model (a confirmar)
    NomesNoAparelho = @("HY320 Pro", "HY320Pro", "HY320_Pro")
    Chip            = "Allwinner H726 (provavel)"
    Android         = "14"
    Situacao        = "Ainda nao testado"
    # Vazio ate alguem testar neste modelo. Veja modelos/hy300/perfil.psd1 como exemplo.
    Limpeza         = @()
}
