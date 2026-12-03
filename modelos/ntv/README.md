# Versões NTV (HY320 NTV, L018 NTV)

**Situação: ainda não testado.** Ninguém testou este projeto neste modelo ainda. Se você tem um, [ajude a testar](../../README.md#tem-outro-modelo-ajude-a-testar).

| | |
|---|---|
| Chip | Amlogic |
| Android | 13 (Google TV) |
| Nome que o aparelho informa | `HY320 NTV` ou `L018 NTV` (palpite) |

## O que se sabe

Por dentro, é outro sistema: chip Amlogic e Google TV, não Allwinner. O Glass Home é um app Android comum e deve abrir, mas o Google TV às vezes volta para a própria tela inicial depois de um tempo.

## O que esperar

| Recurso | Expectativa |
|---|---|
| Glass Home (filmes, favoritos, idiomas, Arquivos) | Deve funcionar: é um app Android comum |
| Botão de HDMI | Não existe o seletor da Allwinner. O app tenta abrir a entrada HDMI pelo caminho padrão do Android. Se não achar, o botão não aparece. |
| Pendrive | Não deve ter a regra do HY300, então o `corrigir-pendrive.ps1` só avisa e não mexe em nada. |
| Limpeza (`limpeza.ps1`) | Ainda não tem lista para este modelo: o script avisa e não mexe em nada |
| Desfazer tudo | Deve funcionar: o script descobre sozinho a tela inicial de fábrica |

## Para quem for testar

Anote o que aconteceu em cada linha da tabela acima e mande junto com a coleta (veja o [README principal](../../README.md#tem-outro-modelo-ajude-a-testar)). Com isso dá para:
- confirmar o nome que o aparelho informa e corrigir o [perfil.psd1](perfil.psd1);
- montar uma lista de limpeza própria para este modelo;
- mudar a situação para "testado".

## Fontes

- [ProjectorCentral: HY320 NTV](https://www.projectorcentral.com/magcubic-hy320.htm)