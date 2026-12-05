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
instalată. Cheia se face o singură dată, pe calculatorul tău:

```sh
sh scripts/make-signing-key.sh
```

Scriptul face cheia cu o parolă aleatoare, o pune în secretele repo-ului (cu
`gh`) și lasă cheia și parola în `~/Documents/noctura-signing`. Păstrează folderul
acela bine, de exemplu și într-un manager de parole: pierdută, oamenii trebuie să
dezinstaleze aplicația ca să primească versiunea nouă. `.gitignore` oprește
oricum fișierele `.jks`.
