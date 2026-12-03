# HY320 Pro

**Situação: ainda não testado.** Ninguém testou este projeto neste modelo ainda. Se você tem um, [ajude a testar](../../README.md#tem-outro-modelo-ajude-a-testar).

| | |
|---|---|
| Chip | Allwinner H726 (provável) |
| Android | 14 |
| Nome que o aparelho informa | `HY320 Pro` (palpite) |

## O que se sabe

Mesma família de chip do HY300, mas com Android 14. A tela inicial, os filmes e os favoritos devem funcionar. O que mais pode mudar é a permissão de arquivos.

## O que esperar

| Recurso | Expectativa |
|---|---|
| Glass Home (filmes, favoritos, idiomas, Arquivos) | Deve funcionar: é um app Android comum |
| Botão de HDMI | Deve abrir o seletor de fonte da Allwinner. Se não abrir, o app tenta o caminho padrão do Android. |
| Pendrive | O `corrigir-pendrive.ps1` confere se a regra existe antes de mexer. No Android 14, a permissão para ler o pendrive pode pedir outro passo. |
| Limpeza (`limpeza.ps1`) | Ainda não tem lista para este modelo: o script avisa e não mexe em nada |
| Desfazer tudo | Deve funcionar: o script descobre sozinho a tela inicial de fábrica |

## Para quem for testar

Anote o que aconteceu em cada linha da tabela acima e mande junto com a coleta (veja o [README principal](../../README.md#tem-outro-modelo-ajude-a-testar)). Com isso dá para:
- confirmar o nome que o aparelho informa e corrigir o [perfil.psd1](perfil.psd1);
- montar uma lista de limpeza própria para este modelo;
- mudar a situação para "testado".

## Fontes

- [Android PC TV: HY320 Pro com Android 14](https://androidpctv.com/magcubic-hy320-pro/)
- [battleof3/magcubic-h726-cleanup](https://github.com/battleof3/magcubic-h726-cleanup): limpeza feita por outra pessoa para aparelhos com H726. Não testada aqui.