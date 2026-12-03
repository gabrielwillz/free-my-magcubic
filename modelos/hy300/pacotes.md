# Pacotes

## Desativados (`pm disable-user --user 0`)

Desfazer: `adb shell pm enable <pacote>`

| Grupo | Pacote | O que é |
|---|---|---|
| 0 | `com.android.nfc` | NFC. Já vinha desativado de fábrica. |
| 1 | `com.hotack.banner` | App de anúncio instalado em /data (suspeito) |
| 1 | `com.hotack.hotackfeaturestest` | Teste de fábrica |
| 1 | `com.hotack.writesn` | Gravação de número de série/MAC na fábrica |
| 1 | `com.htc.hyk_test` | Teste de fábrica |
| 1 | `com.softwinner.dragonatt` | Teste de fábrica |
| 1 | `com.softwinner.dragonbox` | Teste de fábrica |
| 1 | `com.softwinner.agingdragonbox` | Teste de envelhecimento |
| 1 | `com.softwinner.awlogsettings` | Logs de fábrica |
| 2 | `org.courville.nova` | NOVA Video Player (duplicado do Kodi) |
| 2 | `android.rockchip.update.service` | Atualizador de fábrica |
| 2 | `com.htc.htcotaupdate` | Atualização OTA de fábrica |

## Removidos (apps instalados pelo usuário, de origem desconhecida)

| Pacote | Motivo |
|---|---|
| `com.flpapp.eyionjc.pyfk` | Nome aleatório, ninguém reconhecia |
| `com.askchat.andmiapkpure.ftetntgt` | Nome aleatório; por dentro, um jogo reempacotado com SDK de anúncios; pedia câmera, microfone, sobrepor a tela e instalar outros apps |
| `io.github.sherazi5110.cloudstream` | Cópia não oficial do CloudStream, de fonte desconhecida |

Dica: liste os apps instalados fora da loja com `adb shell pm list packages -3 -i` e desconfie de nomes aleatórios ou de `installer=com.android.packageinstaller` (instalado manualmente).

## Nunca desativar

`com.htc.htcsettings` (menu do projetor: trapézio, foco), a home de fábrica (`com.htc.htclauncherhighenglishd08`), `com.softwinner.vis`, `com.softwinner.awsource`, `com.softwinner.awlivetv`, `com.softwinner.tvvolume`, `com.softwinner.awmanager`, `com.softwinner.provision`, `com.softwinner.settingssetup`, `com.softwinner.settingsassist`, `com.softwinner.screenshot`, `com.allwinnertech.packageoverride`, `com.htc.closedialog` (função desconhecida), `com.softwinner.update`, `com.android.tv.settings`, SystemUI, Google Play Services/GSF/Play Store, WebView, Bluetooth, teclado (LatinIME), TvProvider, Miracast (`com.softwinner.miracastReceiver`), AirPlay (`com.waxrain.airplaydmr2`), Chrome.

## Mantidos de propósito

Stremio, YouCine, Kodi, Chrome, AirPin/AirPlay (espelhar iPhone), Miracast, Send Files to TV, FLauncher (home reserva).

## Candidatos a uma próxima limpeza (ainda não feito)

`com.mobisystems.office` (fica rodando e gasta ~96 MB), `com.hbo.hbonow`, `com.amazon.avod.thirdpartyclient`, `com.disney.disneyplus`, `com.netflix.ninja` (quebrado), `com.android.gallery3d`, `com.android.music`, `com.android.calculator2`, `com.android.egg`, `com.android.printspooler`, `com.android.bips`, `com.android.printservice.recommendation`, `com.android.htmlviewer`, `com.softwinner.tvgif`, `com.android.bluetoothmidiservice`, `com.android.dreams.basic`, Aptoide TV (`cm.aptoidetv.pt`, loja de terceiros que vem de fábrica).
