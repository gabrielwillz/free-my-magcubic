# HY300

**Situação: testado.** É o projetor em que o projeto foi feito.

| | |
|---|---|
| Chip | Allwinner H713 (`sun50iw12p1`) |
| Android | 11 (interface de TV) |
| Nome que o aparelho informa | `HY300` |
| Tela inicial de fábrica | `com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity` |

## O que funciona

| Recurso | Situação |
|---|---|
| Glass Home (filmes, favoritos, idiomas, Arquivos) | Funciona |
| Botão de HDMI | Funciona: abre o seletor de fonte do projetor (HDMI1, HDMI2, HDMI3, CVBS) |
| Pendrive | Funciona depois de rodar `corrigir-pendrive.ps1` (só FAT32) |
| Limpeza (`limpeza.ps1`) | Testada: libera cerca de 200 MB de RAM |
| Desfazer tudo | Funciona |

## Mais detalhes

- [aparelho.md](aparelho.md): hardware e manias do HY300 (fuso errado de fábrica, Netflix que não abre, por que o pendrive some).
- [pacotes.md](pacotes.md): o que a limpeza desativa, o que **nunca** desativar e o porquê de cada app.
- [historico.md](historico.md): tudo que fiz no meu, em ordem, com o comando que desfaz cada passo.
- [estado-atual.md](estado-atual.md): como o meu ficou no fim.
- [perfil.psd1](perfil.psd1): a lista que os scripts usam neste modelo.
