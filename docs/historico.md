# Histórico de mudanças

Formato: data | mudança | como desfazer.

| Data | Mudança | Desfazer |
|---|---|---|
| out/2026 | Backup de pacotes, configurações e memória | - |
| out/2026 | Grupo 1: 8 apps de teste/fábrica e o app de anúncio desativados (ver [pacotes.md](pacotes.md)) | `adb shell pm enable <pacote>` |
| out/2026 | Grupo 2: NOVA, atualizador Rockchip e OTA desativados. App de nome aleatório `com.flpapp.eyionjc.pyfk` removido | `adb shell pm enable <pacote>` |
| out/2026 | Grupo 3: fuso `America/Sao_Paulo`, animações 0.5, protetor de tela desligado | `adb shell settings put global window_animation_scale 1.0` (idem `transition_animation_scale`) |
| out/2026 | DNS privado `dns.adguard-dns.com` | `adb shell settings put global private_dns_mode off` |
| out/2026 | FLauncher (Play Store) instalado e definido como home | `adb shell cmd package set-home-activity com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity` |
| 15/11/2026 | Glass Home (launcher próprio) instalado e definido como home | `adb shell cmd package set-home-activity me.efesser.flauncher/.MainActivity` |
| 21/11/2026 | Verificação completa: tudo estável, nenhum crash, ~520 MB de RAM disponível após ligar | - |
| 21/11/2026 | Grupo 4 (segurança): removidos `com.askchat.andmiapkpure.ftetntgt` e `io.github.sherazi5110.cloudstream` (APKs guardados antes) | `adb install <apk guardado>` |

| 21/11/2026 | Glass Home atualizado: abas "Filmes em alta" / "Séries em alta", painel de detalhes (sinopse, gêneros, nota), navegação cima/baixo previsível, aviso quando falta a chave do TMDB | reinstalar o APK anterior |
| 02/12/2026 | Glass Home v1.1: botões Entrada HDMI, Arquivos (gerenciador próprio) e Idioma; textos em português, inglês e espanhol | `adb install -r GlassHome.apk` da v1.0 (Releases) |
| 03/12/2026 | Porta USB em modo host (`persist.sys.usb0device=0`): o pendrive passou a funcionar | `adb shell setprop persist.sys.usb0device 1` |

## Comandos úteis

```powershell
adb shell pm list packages -d          # apps desativados
adb shell pm list packages -3 -i       # apps instalados pelo usuário e de onde vieram
adb shell dumpsys meminfo | findstr "RAM:"
adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME   # home ativa
adb logcat -b crash -d                 # travamentos
```
