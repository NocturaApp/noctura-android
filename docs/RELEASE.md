# Cum iese o versiune nouă

`.github/workflows/release.yml` construiește APK-ul, îl semnează și îl pune
într-un release, de unde se descarcă. Sunt două canale, ca pe desktop:

- **Stabil.** Un tag `v…` împins pe GitHub face versiunea stabilă:

  ```sh
  git tag v0.2.0
  git push origin v0.2.0
  ```

  Versiunea din aplicație vine din tag (`0.2.0`). Site-ul și aplicațiile de pe
  canalul stabil o iau de la `releases/latest`.
- **Test.** Fiecare push pe main face un pre-release `v0.2.0.57`: ultima versiune
  stabilă plus numărul rulării. Îl primesc doar cei cu „Primește versiunile de
  test” pornit în Setări → Actualizări. Rămân doar ultimele cinci.

Numărul pe care îl compară Android la actualizare se face din versiune
(`0.2.0` → 2000000, `0.2.0.57` → 2000057, `0.2.1` → 2010000), deci fiecare tag
nou trebuie să fie mai mare decât cel dinainte.

Aplicația caută singură o versiune nouă la pornire (nu și un build de debug de pe
calculator), o descarcă și o dă instalatorului Android (`Updater.kt`).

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
