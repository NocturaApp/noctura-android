# Cum iese o versiune nouă

Un tag `v…` împins pe GitHub pornește `.github/workflows/release.yml`: acesta
construiește APK-ul, îl semnează și îl pune într-un release, de unde se descarcă.

```sh
git tag v0.2.0
git push origin v0.2.0
```

Versiunea din aplicație vine din tag (`0.2.0`). Numărul pe care îl compară Android
la actualizare se face din ea (`0.2.0` → 200), deci fiecare tag nou trebuie să fie
mai mare decât cel dinainte.

## Cheia de semnare (o singură dată)

Android acceptă o actualizare doar dacă e semnată cu aceeași cheie ca versiunea
instalată. Cheia se face o singură dată, pe calculatorul tău, și se păstrează
bine: pierdută, oamenii trebuie să dezinstaleze aplicația ca să primească
versiunea nouă.

```sh
keytool -genkeypair -v -keystore noctura.jks -alias noctura \
    -keyalg RSA -keysize 4096 -validity 36500
```

`keytool` cere o parolă și câteva date (numele pot rămâne goale). Apoi pune
cheia și parolele în secretele repo-ului; `gh` le cere fără să apară pe ecran:

```sh
base64 -i noctura.jks | gh secret set NOCTURA_KEYSTORE_BASE64 -R NocturaApp/noctura-android
gh secret set NOCTURA_KEYSTORE_PASSWORD -R NocturaApp/noctura-android
gh secret set NOCTURA_KEY_ALIAS -R NocturaApp/noctura-android --body noctura
gh secret set NOCTURA_KEY_PASSWORD -R NocturaApp/noctura-android
```

Fără un `-keypass` separat, parola cheii e aceeași cu a fișierului.
Păstrează `noctura.jks` și parola în afara repo-ului, de exemplu într-un manager
de parole; `.gitignore` oprește oricum fișierele `.jks`.
