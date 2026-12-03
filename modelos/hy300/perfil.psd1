# Perfil do HY300. Lido pelos scripts (limpeza.ps1, desfazer-tudo.ps1).
@{
    Nome            = "HY300"
    # Nome que o aparelho informa em ro.product.model
    NomesNoAparelho = @("HY300")
    Chip            = "Allwinner H713"
    Android         = "11"
    Situacao        = "Testado"
    # Apps que a limpeza desativa, em grupos. Cada grupo pede confirmacao.
    Limpeza         = @(
        @{
            Grupo   = "Grupo 1 - testes de fabrica e app de anuncio"
            Pacotes = @("com.hotack.banner", "com.hotack.hotackfeaturestest", "com.hotack.writesn", "com.htc.hyk_test",
                        "com.softwinner.dragonatt", "com.softwinner.dragonbox", "com.softwinner.agingdragonbox",
                        "com.softwinner.awlogsettings")
        },
        @{
            Grupo   = "Grupo 2 - atualizadores de fabrica e player duplicado"
            Pacotes = @("android.rockchip.update.service", "com.htc.htcotaupdate", "org.courville.nova")
        }
    )
}
