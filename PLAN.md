# Noctura pentru Android

Aplicația de telefon a lui Noctura. Designul și motivele din spatele lui sunt în
[PLAN.md din NocturaApp/noctura](https://github.com/NocturaApp/noctura/blob/main/PLAN.md);
aici e doar ce ține de Android.

## Ce vrem

- **Aceeași aplicație, pe telefon.** Aceleași culori (cerneală și coral), poster mare
  sus și rânduri dedesubt. Unde un telefon cere altceva decât un ecran mare (bara de
  jos, ecranul titlului, playerul pe orizontală), urmăm Netflix pe telefon.
- **Același comportament.** Add-on-urile Stremio, biblioteca și motorul de torrent sunt
  crate-urile Rust ale aplicației de desktop, nu rescrise în Kotlin.
- **Profiluri ca la Netflix.** Telefonul se leagă de Noctura Server cu un cod de o
  singură dată; după aceea vede toate profilurile, cu PIN unde există. Fără conturi
  pe profil.
- Android întâi; iOS vine după, cu același miez.

## Cum e făcută

| Parte | Alegere | De ce |
| --- | --- | --- |
| Ecrane | Kotlin + Jetpack Compose | Nativ, rapid, liste lungi de postere fără efort. |
| Miez | Rust (`core/`), prin UniFFI | Aceleași crate-uri ca desktopul și serverul. |
| Crate-uri comune | git, din NocturaApp/noctura | Ca la noctura-server: o schimbare acolo ajunge aici. |
| Postere | Coil | Cache pe disc și în memorie, făcut pentru Compose. |
| Player | libmpv pentru Android | Redă DTS, ASS și MKV ca pe desktop; ExoPlayer nu. |
| Certificate | cele ale telefonului (`core/src/certs.rs`) | Verificatorul de sistem al lui reqwest cere JNI pe Android. |

Funcțiile Rust sunt sincrone și Kotlin le cheamă pe `Dispatchers.IO`: miezul are
runtime-ul lui tokio (`core/src/net.rs`), deci nu avem nevoie de funcții `async`
prin UniFFI.

## Etape

**Faza 1: Acasă.** Proiectul Gradle, miezul Rust pe arm64 și x86_64, tema de pe
desktop și ecranul Acasă cu rândurile Cinemeta. *Făcut.*

**Faza 2: titlul și căutarea.** Ecranul titlului (fundal, siglă, descriere, episoade
pe sezoane), căutarea la Cinemeta și bara de jos cu Acasă și Căutare. Descărcările și
Profilul intră în bară odată cu fazele lor, ca bara să nu aibă butoane goale. *Făcut.*

**Faza 3: redarea.** Motorul de torrent din `noctura-torrent` pornit în aplicație,
serverul HTTP local și libmpv pe tot ecranul. Filmul merge doar pe orizontală:
playerul se întoarce în landscape când pornește, oricum ar ține omul telefonul,
și lasă ecranul liber să se rotească iar când iese. Aici verificăm librqbit pe Android:
socket-uri, memoria, consumul de baterie, oprirea când aplicația trece în fundal.
Sursele vin de la add-on-urile alese de om în fila Setări (Noctura nu vine cu
surse, ca pe desktop); primele trei torrente fac o cursă și câștigă cel care
aduce primul începutul filmului. Alegerea manuală a sursei și subtitrările vin
după ce pornirea merge bine pe telefoane reale. *Merge pe emulator (Torrentio, film
pornit în ~5 secunde); bateria și oprirea în fundal rămân de verificat pe un
telefon real. libmpv e la 0.5.1: 1.x cere Android SDK 36+ și un AGP mai nou. Apoi, ca
pe desktop: „Altă sursă” (pe pagina titlului și în player, cu pastile de calitate),
panoul „Sunet și subtitrări” (pistele din film și subtitrările de la add-on-uri,
descărcate abia când sunt alese), „Episodul următor” (și singur, la final) și Setările
de redare: calitatea căutată întâi, limba, mărimea și fundalul subtitrărilor.*

**Faza 4: Noctura Server.** Legarea cu cod, profilurile și PIN-ul, progresul și „Continuă
vizionarea” sincronizate cu desktopul. Serverul are un singur jurnal de sincronizare
(`/api/sync`, tip/cheie/conținut, câștigă cel mai nou); telefonul îl ține în
`sync.json` în aceeași formă (`core/src/store.rs`). *Făcut: legare, „Cine se uită?”,
PIN, profil nou, progres salvat la ieșire și „Redă” de unde ai rămas. Încercat pe
emulator cu un server de test după API-ul real, nu încă cu Noctura Server adevărat.
Apoi: rândul „Continuă vizionarea” pe Acasă (progresul e scris în forma desktopului,
deci un film început pe calculator continuă pe telefon), pozele de profil (aceleași 24
de avataruri ca pe desktop) și pagina „Istoric de vizionare” din Profil. Apoi „Lista
mea”: butonul + de pe pagina titlului, rândul de pe Acasă și pagina din Profil, scrise
în forma desktopului (`core/src/my_list.rs`), deci lista e aceeași pe telefon și pe
calculator. Titlurile din Internet Archive puse în listă pe calculator nu apar pe
telefon, care nu le poate porni încă.*

**Faza 5: finisare.** Traduceri (aceleași limbi ca pe desktop), pictograma, APK semnat
publicat cu fiecare versiune, poate F-Droid. *Făcute: pictograma (și cea monocromă
pentru Android 13), designul apropiat de desktop și de Netflix pe telefon (poster mare
ca un card, bara de sus care se umple la derulare, imagini care pulsează până se
încarcă), workflow-ul care publică APK-ul semnat la fiecare tag (`docs/RELEASE.md`:
cheia o face omul, o singură dată) și traducerile: aceleași 14 limbi ca pe desktop, în
`res/values*/strings.xml` (engleza e cea implicită). Unde desktopul are deja textul,
traducerea e luată de acolo, ca termenii să fie aceiași. Miezul Rust trimite coduri
scurte în loc de mesaje (`CoreText.kt` le traduce), iar limba se poate alege doar
pentru Noctura din setările telefonului (Android 13+). Apoi, ce lipsea față de
desktop: pe Acasă rândurile „Cele mai apreciate” și cele pe genuri (fiecare titlu o
singură dată), paginile Filme și Seriale cu genuri, 👍/👎 pe titlu (scrise în gusturile
profilului, deci schimbă și recomandările de pe calculator), „Mai multe ca acesta”, iar
în Setări Stocarea (cât ocupă filmele, golirea lor) și Confidențialitatea (adresa IP).
Înainte de film, dacă telefonul nu are un VPN pornit, un ecran spune ce se vede din
afară și lasă omul să se întoarcă, să pornească oricum sau să nu mai fie întrebat
(comutatorul e și în Confidențialitate). Torrentul pornește abia după alegere. Un
workflow construiește APK-ul de test la fiecare push.*

## Întrebări deschise

- Rândurile de pe Acasă amestecă pe desktop mai multe surse și gusturile omului
  (`home_mix.rs`, `home_order.rs`). Logica stă în `crates/app`, legată de GPUI; o mutăm
  într-un crate comun când telefonul are nevoie de ea, în loc s-o copiem.
- Unde stau filmele descărcate: în memoria aplicației sau pe cardul SD.
- Un proxy SOCKS5 sau un fișier WireGuard pus în Setări, ca doar torrentele să treacă
  prin VPN-ul omului, ca „Prin VPN” și „Prin proxy SOCKS5” de pe desktop.
