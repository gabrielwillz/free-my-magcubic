# Compila o Glass Home sem Gradle (JDK 17 + Android SDK).
# Antes de rodar: ajuste os caminhos abaixo, crie launcher\tmdb.key e defina $env:GLASS_KS_PASS.
$ErrorActionPreference = "Stop"
if (-not $env:JAVA_HOME) { $env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17-hotspot" }
$jbin = "$env:JAVA_HOME\bin"
$sdk  = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { "C:\Android\sdk" }
$bt   = "$sdk\build-tools\30.0.3"
$jar  = "$sdk\platforms\android-30\android.jar"
$root = $PSScriptRoot
$out  = "$root\build"
$pass = $env:GLASS_KS_PASS
if (-not $pass) { throw "Defina a senha da chave: `$env:GLASS_KS_PASS = '...'" }

if (Test-Path $out) { Remove-Item $out -Recurse -Force }
New-Item -ItemType Directory -Force "$out\classes","$out\dex" | Out-Null

# 0. Secrets.java gerado a partir de tmdb.key (a chave nao fica no Git).
#    Sem chave, o app funciona normalmente, so sem a faixa de filmes/series.
$key = ""
if (Test-Path "$root\tmdb.key") { $key = ([string](Get-Content "$root\tmdb.key" -Raw)).Trim() }
if ($key -like "COLE_AQUI*") { $key = "" }
if (-not $key) { Write-Host "Aviso: launcher\tmdb.key vazio ou ausente. O app sera compilado sem recomendacoes de filmes." -ForegroundColor Yellow }
Set-Content "$root\src\br\projetor\glass\Secrets.java" -Value ('package br.projetor.glass; final class Secrets { static final String TMDB_KEY = ' + [char]34 + $key + [char]34 + '; }') -Encoding ascii

# 1. manifest -> apk base
& "$bt\aapt2.exe" link -o "$out\base.apk" -I $jar --manifest "$root\src\AndroidManifest.xml" --min-sdk-version 24 --target-sdk-version 29
# 2. javac
$srcs = Get-ChildItem "$root\src" -Recurse -Filter *.java | ForEach-Object FullName
& "$jbin\javac.exe" -encoding UTF-8 -source 8 -target 8 -bootclasspath $jar -d "$out\classes" $srcs
# 3. dex
$classes = Get-ChildItem "$out\classes" -Recurse -Filter *.class | ForEach-Object FullName
& "$jbin\java.exe" -cp "$bt\lib\d8.jar" com.android.tools.r8.D8 --lib $jar --min-api 24 --output "$out\dex" @classes
if (-not (Test-Path "$out\dex\classes.dex")) { throw "d8 nao gerou classes.dex" }
# 4. dex dentro do apk
Push-Location "$out\dex"
& "$jbin\jar.exe" uf "$out\base.apk" classes.dex
Pop-Location
# 5. chave de assinatura (criada uma vez; GUARDE o key.jks, ele nao vai para o Git)
$ks = "$root\key.jks"
if (-not (Test-Path $ks)) {
    & "$jbin\keytool.exe" -genkeypair -keystore $ks -alias glass -keyalg RSA -keysize 2048 -validity 10000 -storepass $pass -keypass $pass -dname "CN=GlassHome"
}
& "$bt\zipalign.exe" -f 4 "$out\base.apk" "$out\aligned.apk"
& "$bt\apksigner.bat" sign --ks $ks --ks-pass "pass:$pass" --key-pass "pass:$pass" --out "$root\GlassHome.apk" "$out\aligned.apk"
Get-Item "$root\GlassHome.apk" | Select-Object FullName, Length
