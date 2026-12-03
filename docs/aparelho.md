# O aparelho

| Item | Valor |
|---|---|
| Modelo | HY300 |
| Sistema | Android 11 (interface de TV), build `UI_Veng.projector.20240130.111909` |
| Plataforma | Allwinner `sun50iw12p1` (família H713) |
| Arquitetura | **Só 32 bits (`armeabi-v7a`)**. Todo APK instalado precisa ser dessa arquitetura. |
| RAM | 954 MB, com ZRAM (swap comprimida) de ~840 MB |
| Armazenamento | 8 GB no total, ~4,5 GB na partição de dados |
| Tela | 1280x720, densidade 250 |
| Controle | Infravermelho (`sunxi-ir`) |
| Root | Não. Tudo foi feito como usuário `shell` do ADB. |

## Particularidades

- **Fuso errado de fábrica:** vinha em `America/Costa_Rica`. Corrigido com `settings put global time_zone America/Sao_Paulo` (ou pelo menu).
- **Menu de configurações do Android trava** ao fechar pela primeira vez. É defeito de fábrica, não tem relação com as mudanças.
- **Netflix de fábrica** (`com.netflix.ninja` 2.7) dá erro -121: o aparelho não é certificado. A alternativa é usar netflix.com no Chrome.
- **"Android TV Remote Service" não aparece na Play Store**, então o app Google TV do celular não encontra o projetor.
- **Home de fábrica:** `com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity`. Nunca desative, ela é a reserva.
- **Home de emergência do Android:** `com.android.tv.settings/.system.FallbackHome`. Não mexer.
- **Pendrive some uns 18 s depois de ligar:** de fábrica, `persist.sys.usb0device=1` faz o init (`/vendor/etc/init/hw/init.sun50iw12p1.usb.rc`) passar a porta USB (`usbc0`) para modo dispositivo. No boot ela é host e reconhece o pendrive; quando essa propriedade é aplicada, o pendrive cai (`reset error -110`, `unable to enumerate`). Com `adb shell setprop persist.sys.usb0device 0` e reiniciar, a porta fica em modo host. O ADB pelo Wi-Fi continua funcionando.
- **Formatos de pendrive:** o sistema só monta FAT32 (`vfat`), ext4 e f2fs. exFAT e NTFS não montam.
- **Partições de sistema cheias (100%)** é normal: são somente leitura.
- Erro repetido `DatabaseUtils ... WRITE_DEVICE_CONFIG` no logcat é o Google Play Services tentando mudar uma configuração protegida. Inofensivo.

## Voltar para a home de fábrica

```powershell
adb shell cmd package set-home-activity com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity
```
