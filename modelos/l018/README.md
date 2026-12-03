# L018

**Situação: ainda não testado.** Ninguém testou este projeto neste modelo ainda. Se você tem um, [ajude a testar](../../README.md#tem-outro-modelo-ajude-a-testar).

| | |
|---|---|
| Chip | Allwinner H713 (versão antiga, 650 ANSI) ou H726 (versão nova) |
| Android | 11 (versão antiga) ou 14 (versão nova) |
| Nome que o aparelho informa | `L018` (palpite) |

## O que se sabe

Existem duas versões com o mesmo nome. A antiga é parecida com o HY300. A nova tem chip e Android mais novos. Para saber qual é a sua, veja a versão do Android em **Configurações > Sobre**.

## O que esperar

| Recurso | Expectativa |
|---|---|
| Glass Home (filmes, favoritos, idiomas, Arquivos) | Deve funcionar: é um app Android comum |
| Botão de HDMI | Deve abrir o seletor de fonte da Allwinner nas duas versões. Se não abrir, o app tenta o caminho padrão do Android. |
| Pendrive | O `corrigir-pendrive.ps1` confere se a regra existe antes de mexer. No Android 14, a permissão para ler o pendrive pode pedir outro passo. |
| Limpeza (`limpeza.ps1`) | Ainda não tem lista para este modelo: o script avisa e não mexe em nada |
| Desfazer tudo | Deve funcionar: o script descobre sozinho a tela inicial de fábrica |

## Para quem for testar

Anote o que aconteceu em cada linha da tabela acima e mande junto com a coleta (veja o [README principal](../../README.md#tem-outro-modelo-ajude-a-testar)). Com isso dá para:
- confirmar o nome que o aparelho informa e corrigir o [perfil.psd1](perfil.psd1);
- montar uma lista de limpeza própria para este modelo;
- mudar a situação para "testado".

## Fontes

- [Android PC TV: análise do L018](https://androidpctv.com/magcubic-l018-review)
- [Anodas: L018](https://www.anodas.lt/en/magcubic-l018-projector)