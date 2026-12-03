# Free My Magcubic

**Liberte seu projetor Magcubic.** Inspirado no projeto *free-my-tv*: uma tela inicial bonita e leve para os projetores Android da Magcubic (HY300, HY320, L018, HY350 Max e outros), com **filmes e séries em alta** e seus apps favoritos. Mais um guia para deixar o projetor mais rápido. **Sem root, sem apagar nada, tudo reversível.**

![Navegando pelos filmes em alta](imagens/demo-filmes.gif)

| | |
|---|---|
| ![Home](imagens/01-home.png) | ![Painel de detalhes](imagens/02-painel-filme.png) |
| Home: relógio, filmes em alta e seus apps | Passe a seleção num filme: sinopse, gêneros e nota |
| ![Séries em alta](imagens/04-painel-serie.png) | ![Todos os apps](imagens/05-todos-os-apps.png) |
| Aba de séries em alta | Todos os apps: segure OK para favoritar |
| ![Arquivos](imagens/06-arquivos.png) | ![Entrada HDMI](imagens/07-entrada-hdmi.png) |
| Arquivos: memória interna e pendrive separados | Botão de HDMI: abre o seletor de fonte do projetor |

**Novo:** uma pasta para cada modelo em [modelos/](modelos), com o que funciona em cada um. Os scripts reconhecem o modelo sozinhos.

**Na v1.2:** o botão de HDMI tenta outros caminhos quando não acha o seletor da Allwinner, e o pendrive se corrige com um script que só mexe no aparelho se ele precisar.

**Na v1.1:** botões no topo para **trocar para a entrada HDMI**, abrir os **Arquivos** (gerenciador próprio, com pendrive) e **mudar o idioma**. O Glass Home fala português, inglês e espanhol e acompanha o idioma do sistema.

---

## Modelos

O guia é o mesmo para todos (os passos abaixo). Cada modelo tem uma página com o que funciona nele e o que muda. O projeto foi feito num HY300; os outros ainda precisam de alguém que teste.

| Modelo | Chip | Android | Situação | Página |
|---|---|---|---|---|
| HY300 | Allwinner H713 | 11 | **Testado** | [modelos/hy300](modelos/hy300/README.md) |
| HY300 Pro | Allwinner H713 | 11 | Deve funcionar | [modelos/hy300-pro](modelos/hy300-pro/README.md) |
| HY320 | Allwinner H713 | 11 | Deve funcionar | [modelos/hy320](modelos/hy320/README.md) |
| L018 | Allwinner H713 ou H726 | 11 ou 14 | Ainda não testado | [modelos/l018](modelos/l018/README.md) |
| HY320 Pro | Allwinner H726 (provável) | 14 | Ainda não testado | [modelos/hy320-pro](modelos/hy320-pro/README.md) |
| HY350 Max | Allwinner H726 | 14 | Ainda não testado | [modelos/hy350-max](modelos/hy350-max/README.md) |
| HY320 NTV / L018 NTV | Amlogic | 13 (Google TV) | Ainda não testado | [modelos/ntv](modelos/ntv/README.md) |

O seu não está na lista? Os passos funcionam do mesmo jeito; só a limpeza fica de fora até alguém montar a lista do modelo.

O que muda de um modelo para outro:
- **A tela inicial, os filmes, os favoritos, os idiomas e os Arquivos** são de um app Android comum e devem funcionar em qualquer um deles.
- **Botão de HDMI:** nos Allwinner abre o seletor de fonte do projetor. Nos outros, o app tenta abrir a entrada HDMI pelo caminho padrão do Android. Se nenhum caminho existir, o botão não aparece.
- **Pendrive no Android 14:** a permissão para ler o pendrive pode pedir outro passo. Ainda não sei.
- **Limpeza:** cada modelo tem a sua lista. Por enquanto, só o HY300 tem uma. Nos outros, o script avisa e não mexe em nada.
### Tem outro modelo? Ajude a testar

1. Siga os passos abaixo até o passo 6 e veja o que funciona.
2. Rode o "raio-X" do aparelho no modo para compartilhar (só lê, não muda nada):
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\scripts\coletar_projetor.ps1 -IP 192.168.1.50 -ParaCompartilhar
   ```
   Nesse modo ele não coleta Wi-Fi, Bluetooth, logs nem a tela, e tira o número de série e os endereços MAC dos arquivos.
3. Ele cria um arquivo `coletas\coleta_....zip`. Se quiser, abra e dê uma olhada antes de enviar.
4. Abra uma [issue no GitHub](https://github.com/gabrielwillz/free-my-magcubic/issues/new) com o nome do modelo, o que funcionou e o que não funcionou, e anexe esse ZIP.

---

## Do que você precisa

- Um **PC com Windows** na **mesma rede Wi-Fi** do projetor.
- Uns **15 minutos**.
- Opcional: uma conta grátis no **TMDB**, para aparecerem os filmes (passo 5).

---

## Passo 1. Ligar o "modo desenvolvedor" no projetor

O ADB é a ferramenta que deixa o PC conversar com o projetor pela rede. Para liberar:

1. No projetor, abra **Configurações > Preferências do dispositivo > Sobre**.
2. Clique **7 vezes seguidas** em **Build** (ou "Versão"). Vai aparecer "Você agora é um desenvolvedor".
3. Volte, abra **Opções do desenvolvedor** e ligue **Depuração USB** (em alguns aparelhos, "Depuração ADB" ou "Depuração por rede").

## Passo 2. Descobrir o IP do projetor

No projetor: **Configurações > Rede e Internet** (ou **Wi-Fi**) > clique na rede conectada. Anote o **endereço IP**, algo como `192.168.1.50`.

## Passo 3. Instalar o ADB no PC

1. Abra o **PowerShell** (clique no Iniciar, digite `PowerShell` e aperte Enter).
2. Copie e cole este comando e aperte Enter:
   ```powershell
   winget install Google.PlatformTools
   ```
3. **Feche o PowerShell e abra de novo** (senão o comando `adb` não é encontrado).

## Passo 4. Baixar este projeto

1. Nesta página, clique no botão verde **Code > Download ZIP** e extraia o ZIP, por exemplo na pasta **Downloads**.
2. Na coluna da direita desta página, em **Releases**, baixe o arquivo **GlassHome.apk** e salve na pasta **Downloads**.
3. No PowerShell, entre na pasta do projeto (ajuste o nome se for diferente):
   ```powershell
   cd $env:USERPROFILE\Downloads\free-my-magcubic-main
   ```

## Passo 5. Criar sua chave do TMDB (grátis, opcional)

É ela que traz os pôsteres, sinopses e notas. **Cada pessoa usa a sua**, este projeto não vem com nenhuma.

1. Crie uma conta em [themoviedb.org](https://www.themoviedb.org/signup) e confirme o e-mail.
2. Abra [themoviedb.org/settings/api](https://www.themoviedb.org/settings/api) e peça uma chave (uso pessoal).
3. Copie a **Chave da API** (o código curto, de 32 letras e números; **não** o "token de leitura", que é bem longo).

Sem chave a home funciona igual, só sem os filmes.

## Passo 6. Instalar o Glass Home

Com o projetor ligado, rode (troque o IP e a chave pelos seus):

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\instalar-glass-home.ps1 -IP 192.168.1.50 -Chave COLE_SUA_CHAVE_AQUI
```

Na primeira vez, **aparece um aviso na tela do projetor** pedindo para permitir a depuração: marque "Sempre permitir" e aceite.

O script instala o app, coloca como tela inicial e salva a sua chave. Pronto!

**Como usar:**
- Setas do controle para navegar. Subindo até um pôster, abre o painel com os detalhes.
- **OK** num pôster abre uma busca do filme no Chrome.
- Em **Todos os apps**, **segure OK** num app para colocar ou tirar dos favoritos.
- Botões redondos do topo, da esquerda para a direita: **Entrada HDMI**, **Arquivos**, **Idioma**, Miracast, configurações e todos os apps.
- Em **Arquivos**, OK abre a pasta ou o arquivo (no app que você escolher) e Voltar sobe uma pasta. Na primeira vez, o projetor pede permissão para ler os arquivos: aceite.

---

## Opcional: deixar o projetor mais leve

Os projetores vêm com apps de teste de fábrica, atualizadores e até app de anúncio rodando à toa. No HY300, desativá-los liberou cerca de **200 MB de RAM** (de ~325 MB para ~520 MB livres).

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\limpeza.ps1 -IP 192.168.1.50
```

O script reconhece o modelo e usa a lista dele, que fica em `modelos\<modelo>\perfil.psd1`. **Por enquanto, só o HY300 tem lista.** Nos outros modelos, o script avisa e não mexe em nada.

Ele mostra cada grupo e **pergunta antes** de desativar. Depois de cada grupo, confira se o trapézio, o foco, o HDMI e a tela inicial continuam funcionando.

No HY300, a lista completa, o que **nunca** desativar e o porquê de cada app estão em [modelos/hy300/pacotes.md](modelos/hy300/pacotes.md).

---

## Opcional: fazer o pendrive funcionar

No HY300 (e talvez em outros modelos), o pendrive aparece por alguns segundos e some. É uma configuração de fábrica: logo depois de ligar, o projetor tira a porta USB do "modo pendrive". Para corrigir:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\corrigir-pendrive.ps1 -IP 192.168.1.50
```

O script primeiro confere se o seu aparelho tem essa configuração. Se não tiver, ele avisa e não muda nada. Se tiver, ele pergunta, corrige e reinicia o projetor. Depois disso, com o pendrive encaixado, ele aparece em **Arquivos**, no cartão **Pendrive**.

O projetor só lê pendrive formatado em **FAT32**.

---

## Desfazer tudo

Voltar a tela inicial de fábrica, reativar os apps e devolver a porta USB como veio de fábrica:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\desfazer-tudo.ps1 -IP 192.168.1.50
```

O script descobre sozinho qual é a tela inicial de fábrica do seu modelo.

Remover o Glass Home: `adb uninstall br.projetor.glass` (o projetor volta para a tela de fábrica sozinho).

Só desfazer a correção do pendrive:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\corrigir-pendrive.ps1 -IP 192.168.1.50 -Desfazer
```

## No final

Por segurança, **desligue a Depuração USB** nas Opções do desenvolvedor do projetor quando terminar.

---

## Problemas comuns

| Problema | Solução |
|---|---|
| `adb` não é reconhecido | Feche e abra o PowerShell de novo depois do passo 3. |
| "cannot connect" / "Nao conectou" | Projetor ligado? Mesmo Wi-Fi do PC? IP certo? Depuração ligada? |
| "unauthorized" | Aceite o aviso na tela do projetor e rode o comando de novo. |
| "a execução de scripts foi desabilitada" | Use o comando exatamente como está aqui, começando com `powershell -ExecutionPolicy Bypass`. |
| A home mostra "falta a chave do TMDB" | Rode o passo 6 de novo com `-Chave`. |
| Apareceu "Activity not started, intent has been delivered" | É normal, pode ignorar. |
| O IP mudou | Acontece depois de reiniciar o roteador. Veja de novo no passo 2. |
| "Nenhum pendrive conectado" com o pendrive encaixado | Faça o passo "Opcional: fazer o pendrive funcionar". Se continuar, confira se o pendrive está em FAT32 e encaixe de novo, até o fim. |
| O botão de HDMI não aparece | O app não achou um jeito de abrir a entrada HDMI no seu modelo. Use o botão de fonte do controle e, se puder, abra uma issue (veja "Modelos"). |

## Para quem quer ir além

- [docs/glass-home.md](docs/glass-home.md): personalizar (favoritos, cores) e compilar o app do zero.
- [modelos/](modelos): uma pasta por modelo, com o guia e o `perfil.psd1` que os scripts usam.
- [modelos/hy300/aparelho.md](modelos/hy300/aparelho.md): detalhes e manias do HY300.
- [modelos/hy300/historico.md](modelos/hy300/historico.md): tudo que fiz no meu HY300, em ordem, com o comando que desfaz cada passo.

### Acrescentar um modelo

1. Copie a pasta de um modelo parecido em `modelos\` e dê o nome do seu (ex.: `modelos\hy450`).
2. No `perfil.psd1`, coloque o nome que o aparelho informa (o comando `adb shell getprop ro.product.model` mostra), o chip e o Android.
3. Só coloque apps na lista `Limpeza` depois de testar cada um no seu aparelho.
4. Mande pelo GitHub (pull request ou issue).
- [scripts/coletar_projetor.ps1](scripts/coletar_projetor.ps1): tira um "raio-X" do aparelho, só leitura. Sem `-ParaCompartilhar`, a pasta gerada tem dados do seu aparelho (serial, MAC, Wi-Fi): não publique.

## Aviso

Use por sua conta e risco. Cada lote de projetor pode vir com apps diferentes.

Os pôsteres e sinopses vêm do TMDB. Este projeto usa a API do TMDB, mas não é endossado nem certificado pelo TMDB.

## Nome antigo

Este projeto começou num HY300 e se chamava *Free My HY300*. Hoje é para os projetores Magcubic em geral. Links antigos continuam funcionando.

## Licença

[MIT](LICENSE): use, modifique e compartilhe à vontade, mantendo o crédito.

## Referências

- [Ansub/tv-detox](https://github.com/Ansub/tv-detox)
- [battleof3/magcubic-h726-cleanup](https://github.com/battleof3/magcubic-h726-cleanup)
- [micha102/hy300pro-debloat](https://github.com/micha102/hy300pro-debloat)
