# Free My HY300

**Liberte seu projetor HY300 / Magcubic.** Inspirado no projeto *free-my-tv*: uma tela inicial bonita e leve para projetores Android baratos, com **filmes e séries em alta** e seus apps favoritos. Mais um guia para deixar o projetor mais rápido. **Sem root, sem apagar nada, tudo reversível.**

![Navegando pelos filmes em alta](imagens/demo-filmes.gif)

| | |
|---|---|
| ![Home](imagens/01-home.png) | ![Painel de detalhes](imagens/02-painel-filme.png) |
| Home: relógio, filmes em alta e seus apps | Passe a seleção num filme: sinopse, gêneros e nota |
| ![Séries em alta](imagens/04-painel-serie.png) | ![Todos os apps](imagens/05-todos-os-apps.png) |
| Aba de séries em alta | Todos os apps: segure OK para favoritar |
| ![Arquivos](imagens/06-arquivos.png) | ![Entrada HDMI](imagens/07-entrada-hdmi.png) |
| Arquivos: memória interna e pendrive separados | Botão de HDMI: abre o seletor de fonte do projetor |

**Novo na v1.1:** botões no topo para **trocar para a entrada HDMI**, abrir os **Arquivos** (gerenciador próprio, com pendrive) e **mudar o idioma**. O Glass Home agora fala português, inglês e espanhol e acompanha o idioma do sistema.

> Testado num HY300 (Android 11). Deve funcionar em outros projetores e TV boxes com Android 7 ou mais novo.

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
   cd $env:USERPROFILE\Downloads\free-my-hy300-main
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

O HY300 vem com apps de teste de fábrica, atualizadores e um app de anúncio rodando à toa. Desativá-los liberou cerca de **200 MB de RAM** no meu (de ~325 MB para ~520 MB livres).

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\limpeza-hy300.ps1 -IP 192.168.1.50
```

O script mostra cada grupo e **pergunta antes** de desativar. Depois de cada grupo, confira se o trapézio, o foco, o HDMI e a tela inicial continuam funcionando.

A lista completa, o que **nunca** desativar e o porquê de cada app estão em [docs/pacotes.md](docs/pacotes.md).

---

## Opcional: fazer o pendrive funcionar

No HY300, o pendrive aparece por alguns segundos e some. É uma configuração de fábrica: logo depois de ligar, o projetor tira a porta USB do "modo pendrive". Para corrigir, rode estes dois comandos:

```powershell
adb shell setprop persist.sys.usb0device 0
```

```powershell
adb reboot
```

O projetor reinicia. Depois disso, com o pendrive encaixado, ele aparece em **Arquivos**, no cartão **Pendrive**.

O projetor só lê pendrive formatado em **FAT32**.

---

## Desfazer tudo

Voltar a tela inicial de fábrica e reativar os apps:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\desfazer-tudo.ps1 -IP 192.168.1.50
```

Só voltar a tela inicial de fábrica do HY300:

```powershell
adb shell cmd package set-home-activity com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity
```

Remover o Glass Home: `adb uninstall br.projetor.glass`

Voltar a porta USB como veio de fábrica: `adb shell setprop persist.sys.usb0device 1`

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

## Para quem quer ir além

- [docs/glass-home.md](docs/glass-home.md): personalizar (favoritos, cores) e compilar o app do zero.
- [docs/aparelho.md](docs/aparelho.md): detalhes e manias do HY300.
- [docs/historico.md](docs/historico.md): tudo que fiz no meu, em ordem, com o comando que desfaz cada passo.
- [scripts/coletar_projetor.ps1](scripts/coletar_projetor.ps1): tira um "raio-X" do aparelho, só leitura. A pasta gerada tem dados do seu aparelho: não publique.

## Aviso

Use por sua conta e risco. Cada lote de projetor pode vir com apps diferentes.

Os pôsteres e sinopses vêm do TMDB. Este projeto usa a API do TMDB, mas não é endossado nem certificado pelo TMDB.

## Licença

[MIT](LICENSE): use, modifique e compartilhe à vontade, mantendo o crédito.

## Referências

- [Ansub/tv-detox](https://github.com/Ansub/tv-detox)
- [battleof3/magcubic-h726-cleanup](https://github.com/battleof3/magcubic-h726-cleanup)
- [micha102/hy300pro-debloat](https://github.com/micha102/hy300pro-debloat)
