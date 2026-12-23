# Licenze e marchi

*Scritto il 23 dicembre 2026. Questo documento non è una consulenza legale.*

## 1. Il progetto

Zero Agent è distribuito sotto **GPL-3.0-or-later**, come gli altri progetti del maintainer. Chi modifica e ridistribuisce il gioco rilascia il proprio codice con la stessa licenza. Ogni versione pubblicata ha il suo tag su GitHub con il sorgente corrispondente.

**Proposta:** la stessa licenza vale anche per disegni, stanze e testi originali del progetto, così c'è una regola sola.

## 2. Il titolo

- **Zero Agent** è il titolo scelto. Alternative univoche: *Zero Agent: Bunker 06* e *Zero Agent: Vault*.
- **"Secret Agent" è stato scartato**: esiste un noto platform-shooter DOS di Apogee Software (1992) con remake HD su Steam (2021), che potrebbe creare confusione o attivare filtri sui marchi.
- **Omonimie:** una ricerca web del 23 dicembre 2026 non ha trovato giochi chiamati esattamente "Zero Agent". Ci sono però nomi vicini: [Agent Zero!](https://apps.apple.com/us/app/agent-zero/id1534726235) su App Store, un [Agent Zero](https://tottadits.itch.io/agent-zero) su itch.io e [Zero Agency](https://store.steampowered.com/app/3079750) su Steam. Anche su Google Play non risulta nessuna app identica ([controlli](12-pubblicazione-play-store.md#10-il-nome-zero-agent)). Resta da fare il controllo nei registri dei marchi.

## 3. Impossible Mission: cosa è tutelato

> **Regola del progetto**, fissata dal maintainer il 23 dicembre 2026: si copiano le meccaniche, ma non le cose protette da copyright.

Codice originale, grafica, audio, testi, nomi (per esempio *Elvin Atombender*), la frase *"Stay a while... stay forever!"* e il marchio *Impossible Mission* non si usano.

**Chi ha i diritti oggi.** Il documento base indica System 3, dopo il fallimento di Epyx. Le fonti non concordano:

- System 3 ha pubblicato il rifacimento per PSP, Nintendo DS e Wii ([Wikipedia](https://en.wikipedia.org/wiki/Impossible_Mission)).
- [Epyx Games, LLC](https://epyxgames.com/history-2/) sostiene invece che System 3 avesse una licenza scaduta nel 2011 e di essere oggi titolare del catalogo Epyx. È una dichiarazione di parte.

Per Zero Agent non cambia nulla: non si usa niente di protetto, chiunque sia il titolare.

## 4. Cosa si può riprendere

Le meccaniche di gioco non sono protette come lo sono codice, grafica e testi:

- struttura del bunker con stanze a schermata fissa collegate da ascensori;
- disposizione casuale della mappa e del contenuto dei mobili;
- spostamento, salto e capriola; ricerca nei mobili e nei terminali con barra di progresso e timer; *snooze*, cioè disattivazione temporanea dei robot; combinazione di tessere e codici; limite di tempo globale.

**Le piante delle stanze devono essere originali.** La stanza del mock ricalca una schermata del gioco del 1984: se ne tiene lo stile, ma la pianta va rifatta.

## 5. Regole per Google Play

| Regola | Perché |
| --- | --- |
| Codice interamente scritto da zero in Kotlin | Nessuna dipendenza da codice altrui |
| Sprite, audio (sintetico o CC0) e piante delle stanze 100% originali | Nessuna contestazione su asset simili |
| Nessuna sigla governativa reale (come "CIA") in titolo, icona e scheda dello store; meglio nomi d'archivio come *Sector 07*, *Vault 09*, *Sub-Level Echo* | Evita blocchi automatici |
| Nessun riferimento diffamatorio e nessuna persona reale vivente; nomi in codice come *Operatore Zero* e dossier fittizi ispirati alla Guerra Fredda | Rispetto delle persone e delle regole dello store |
| Bandiere storiche di URSS e USA ammesse dentro il gioco (intro, mappe, dossier, finali), disegnate da zero in stile *Cold War Dossier* | Sono considerate di pubblico dominio |
| Bandiere mai come soggetto principale dell'icona o degli screenshot di copertina | Evita blocchi, limiti geografici o revisioni lente |

Requisiti verificati il 23 dicembre 2026; l'elenco completo è in [Pubblicazione sul Play Store](12-pubblicazione-play-store.md):

- **Livello API:** le app nuove devono avere come target almeno Android 16, API 36, dal [31 agosto 2026](https://support.google.com/googleplay/android-developer/answer/11926878).
- **Prova chiusa:** gli account personali creati dopo il 13 novembre 2023 devono fare una prova con [almeno 12 tester per 14 giorni consecutivi](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en) prima della pubblicazione.
- **Schermo orizzontale:** con target API 37, Android ignora il blocco dell'orientamento sugli schermi grandi, ma [i giochi sono esclusi](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored) se l'app si dichiara come gioco con `android:appCategory`.

## 6. Licenze degli asset

| Licenza dell'asset | Si può usare? | Condizioni |
| --- | --- | --- |
| Pubblico dominio, CC0 | Sì, scelta preferita | Nessuna; i crediti si mettono comunque |
| CC BY | Sì | Crediti obbligatori |
| CC BY-SA | Sì, con attenzione | Crediti, e le modifiche restano CC BY-SA |
| OFL (caratteri) | Sì | Il carattere resta OFL |
| MIT, BSD, Apache 2.0 (codice) | Sì | Nota di copyright e testo della licenza nell'app |
| CC BY-NC, CC BY-ND | No | Limiti incompatibili con lo scopo del progetto |
| Licenza non indicata | No | Senza licenza scritta non si può usare |

Ogni asset non creato per il progetto va elencato con autore, fonte e licenza. Gli asset generati con l'IA si dichiarano.

**Materiale solo di riferimento:** la cartella `doc/temp/` contiene schermate e pagine di terzi. Resta sul computer del maintainer ed è esclusa da git.
