# HY300 Pro

**Situação: deve funcionar.** Ninguém testou este projeto neste modelo ainda. Se você tem um, [ajude a testar](../../README.md#tem-outro-modelo-ajude-a-testar).

| | |
|---|---|
| Chip | Allwinner H713 |
| Android | 11 |
| Nome que o aparelho informa | `HY300 Pro` (palpite) |

## O que se sabe

É a versão melhorada do HY300, com o mesmo chip e o mesmo Android. Deve se comportar quase igual.

## O que esperar

| Recurso | Expectativa |
|---|---|
| Glass Home (filmes, favoritos, idiomas, Arquivos) | Deve funcionar: é um app Android comum |
| Botão de HDMI | Deve funcionar como no HY300 (seletor de fonte da Allwinner). |
| Pendrive | Deve ter a mesma regra do HY300. O `corrigir-pendrive.ps1` confere antes de mexer. |
| Limpeza (`limpeza.ps1`) | Ainda não tem lista para este modelo: o script avisa e não mexe em nada |
| Desfazer tudo | Deve funcionar: o script descobre sozinho a tela inicial de fábrica |

## Para quem for testar

Anote o que aconteceu em cada linha da tabela acima e mande junto com a coleta (veja o [README principal](../../README.md#tem-outro-modelo-ajude-a-testar)). Com isso dá para:
- confirmar o nome que o aparelho informa e corrigir o [perfil.psd1](perfil.psd1);
- montar uma lista de limpeza própria para este modelo;
- mudar a situação para "testado".

## Fontes

- [micha102/hy300pro-debloat](https://github.com/micha102/hy300pro-debloat): lista de limpeza feita por outra pessoa para este modelo. Não testada aqui.