# Glass Home

Tela inicial própria, feita para projetores Android fracos: um único arquivo Java, sem bibliotecas e sem Gradle. O APK tem uns 25 KB.

![Navegação](../imagens/demo-filmes.gif)

## Funções

- Relógio e data em português.
- Botões rápidos no topo: Miracast (espelhar tela), configurações e "Todos os apps".
- Abas **Filmes em alta** e **Séries em alta** (tendências da semana no TMDB, em português).
- **Painel de detalhes:** ao passar a seleção num pôster, os pôsteres abrem espaço e aparecem ao lado o título, o ano, a nota do TMDB, os gêneros e a sinopse. Ao sair dos pôsteres, o painel some.
- OK num pôster abre uma busca "assistir <título>" no Chrome.
- Prateleira de favoritos. Na tela "Todos os apps", **segure OK** num app para adicionar ou tirar dos favoritos.
- Navegação pensada para o controle: cima e baixo sempre levam para o mesmo lugar (abas, pôsteres, apps).

![Painel de série](../imagens/04-painel-serie.png)

## Personalizar

Tudo fica em `launcher/src/br/projetor/glass/MainActivity.java`:

| O que | Onde |
|---|---|
| Favoritos iniciais | `DEFAULT_FAVS` (nomes de pacote separados por vírgula) |
| Botões redondos do topo | `TOP_BTNS` |
| Idioma das recomendações | `language=pt-BR` nas URLs do TMDB |
| Cores | os valores `0xAARRGGBB` em `build()`, `tileBg()` e `buildInfoPanel()` |

Para ver o nome de pacote dos seus apps: `adb shell pm list packages -3`.

## Chave do TMDB

Há dois jeitos de colocar a chave:

- **Sem compilar (recomendado):** use o APK pronto e envie a chave pelo ADB. Ela fica salva no projetor:
  ```powershell
  adb shell am start -n br.projetor.glass/.MainActivity --es tmdb_key SUA_CHAVE
  ```
  Para apagar a chave: o mesmo comando com `--es tmdb_key ""`.
- **Compilada no app:** coloque a chave em `launcher/tmdb.key` antes de compilar (veja abaixo).

Se as duas existirem, vale a enviada pelo ADB.

## Compilar (Windows)

Precisa de JDK 17 e do Android SDK (build-tools 30.0.3 e platform android-30). Não precisa do Android Studio.

Instalação rápida:

1. JDK: `winget install EclipseAdoptium.Temurin.17.JDK`
2. SDK: baixe as "Command line tools only" em [developer.android.com/studio](https://developer.android.com/studio#command-tools), extraia em `C:\Android\sdk\cmdline-tools\latest` e rode:
   ```powershell
   C:\Android\sdk\cmdline-tools\latest\bin\sdkmanager.bat --sdk_root=C:\Android\sdk "build-tools;30.0.3" "platforms;android-30"
   ```

1. **Chave do TMDB:** crie uma conta gratuita em [themoviedb.org](https://www.themoviedb.org/settings/api), copie `launcher/tmdb.key.example` para `launcher/tmdb.key` e cole a sua chave nele. Sem esse arquivo o app compila e funciona, só sem os pôsteres.
2. Ajuste os caminhos do JDK e do SDK no topo de `launcher/build.ps1` (ou defina `JAVA_HOME` e `ANDROID_HOME`).
3. Escolha uma senha para a chave de assinatura e compile:
   ```powershell
   $env:GLASS_KS_PASS = "<sua-senha>"
   powershell -ExecutionPolicy Bypass -File .\launcher\build.ps1
   ```
   Na primeira vez é criado `launcher/key.jks`. **Guarde esse arquivo e a senha**: sem eles não dá para atualizar o app já instalado.

## Instalar e definir como home

```powershell
adb install -r .\launcher\GlassHome.apk
adb shell cmd package set-home-activity br.projetor.glass/.MainActivity
```

Para voltar à home de fábrica do HY300:

```powershell
adb shell cmd package set-home-activity com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity
```

Em outros aparelhos, descubra a home de fábrica com:

```powershell
adb shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

## Permissões

- `QUERY_ALL_PACKAGES`: listar os apps instalados.
- `INTERNET`: só para baixar a lista e os pôsteres do TMDB.
