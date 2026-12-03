# Estado atual (verificado em 21/11/2026)

| Item | Valor |
|---|---|
| Home ativa | Glass Home (`br.projetor.glass/.MainActivity`) |
| Homes reserva instaladas | FLauncher, home de fábrica, FallbackHome do Android |
| DNS privado | `hostname` → `dns.adguard-dns.com` |
| Fuso | `America/Sao_Paulo`, hora automática ligada |
| Animações | `window_animation_scale` e `transition_animation_scale` = 0.5 |
| Protetor de tela | Desligado (`screensaver_enabled=0`) |
| Desligar tela | Nunca (`screen_off_timeout` no máximo) |
| Localização | Ligada (`location_mode=3`) |
| Fontes desconhecidas | Permitidas (`install_non_market_apps=1`) |
| Serviços de acessibilidade | Nenhum |
| RAM | 954 MB total, ~520 MB disponível 6 min após ligar |
| Armazenamento (/data) | 4,5 GB, 2,0 GB livres |
| Crashes | Nenhum no buffer de crash |

## Layout da home (Glass Home)

![Home](../../imagens/01-home.png)

De cima para baixo:

1. **Topo:** relógio e data à esquerda. À direita, botões redondos: Miracast (espelhar tela), configurações e uma grade que abre "Todos os apps".
2. **Abas "Filmes em alta" e "Séries em alta"** e a fileira de pôsteres. Ao focar um pôster, abre ao lado um painel com sinopse, gêneros e nota. OK num pôster abre uma busca no Chrome.
3. **Prateleira de vidro:** favoritos (Stremio, YouCine, Chrome, Kodi, Configurações) e o botão "+ Todos os apps".

Na tela "Todos os apps", **segurar OK** num app adiciona ou tira dos favoritos.

## Entradas e hardware

- Controle infravermelho (`sunxi-ir`), teclado do painel (`sunxi-keyboard`), saída de áudio P2 (`audiocodec`).
- Nenhuma entrada de TV oculta configurada (`tv_input_hidden_inputs` vazio).

## Ainda pendente

- Limpeza extra (candidatos em [pacotes.md](pacotes.md)).
- Desligar a tela após 2 h, desligar a localização, compilar os apps principais em modo `speed`.
- Controle pelo iPhone (CetusPlay ou outra alternativa).
- No final: desligar a Depuração ADB.
