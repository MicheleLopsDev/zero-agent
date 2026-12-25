# Versione PC e itch.io

*Scritto il 23 dicembre 2026.* Il gioco esce prima su itch.io, per PC e per Android. Questo documento dice come è fatta la versione PC e che cosa serve per pubblicare.

**Aggiornato lo stesso giorno:** la versione PC è scritta. [Che cosa c'è](#9-che-cosa-cè-adesso).

## Risposta breve

- **Consigliato: Compose Multiplatform.** È lo stesso Compose che il gioco usa già, portato sul PC da JetBrains. Un solo codice, un solo linguaggio.
- **La prova è riuscita.** Fuori dal progetto ho compilato per PC le regole, le stanze e 8 file di `:app` **senza cambiarne una riga**: la stanza si disegna uguale al telefono.
- **Quando:** conviene dividere il codice presto, dopo la versione con l'Agente X e prima del cifrario. Ogni schermata nuova scritta prima è una schermata da spostare dopo.
- **itch.io non chiede quasi nulla.** Gli ostacoli sono due avvisi: quello di Windows sulle app non firmate e, dal 2027, quello di Android sulle app di sviluppatori non verificati.

## 1. Le alternative

| Strada | Codice riusato | A favore | Contro |
| --- | --- | --- | --- |
| **Compose Multiplatform, app per PC** (consigliata) | Quasi tutto | Stesso linguaggio, stesse librerie, un solo disegno del gioco | Il pacchetto contiene Java: circa 60 MB |
| Compose Multiplatform nel browser | Quasi tutto, ma anche `:core` e `:data` vanno adattati | Su itch.io si gioca senza scaricare nulla | Fluidità da misurare, primo caricamento lungo. Si può aggiungere in seguito |
| libGDX | Solo `:core` e `:data` | Nato per i giochi, gamepad compreso | Schermate, testi e disegno da riscrivere, anche su Android |
| Un'app PC separata | Solo `:core` e `:data` | Nessun cambiamento a quella Android | Ogni modifica va fatta due volte |

## 2. La prova fatta

Progetto temporaneo, buttato dopo la prova, con Compose Multiplatform 1.13.0 e Kotlin 2.5.0:

- `:core` e `:data` funzionano così come sono: sono già Kotlin senza Android;
- senza modifiche anche `ActorPainter`, `BunkerColors`, `BunkerPainter`, `ControlLayout`, `GameLoop`, `MoveTouch`, `RoomViewport` e `TouchControls`;
- caricamento dei disegni e comandi da tastiera riscritti in poche righe;
- il gioco pronto, con Java incluso, occupa 125 MB, 60 MB in un file zip.

**Non provato allora:** Windows vero, fluidità, menu, testi, ascensore, salvataggio delle scelte. La prova girava su un computer Linux senza scheda grafica, quindi i suoi tempi non dicono nulla sulla fluidità.

## 3. Come cambia il progetto

| Modulo | Oggi | Dopo |
| --- | --- | --- |
| `:core`, `:data` | Regole e stanze | Uguali |
| `:ui`, nuovo | | Tutto il gioco che si vede: disegno, ascensore, comandi, testi, immagini |
| `:app` | Tutta l'app Android | Solo `MainActivity`, icona e manifest |
| `:desktop`, nuovo | | Solo la finestra, la tastiera e il pacchetto per Windows |

Che cosa va adattato spostando i file in `:ui`:

| Cosa | Oggi | Dopo |
| --- | --- | --- |
| Testi nelle cinque lingue e immagini | Risorse Android | Risorse di Compose Multiplatform: gli stessi file, in un'altra cartella |
| `Sprites` | Carica le immagini con Android | Le carica dalle risorse comuni. Da verificare che i bordi restino lisci |
| `GameViewModel`, `ControlStore` | Usano classi Android | DataStore esiste anche per il PC: cambia solo dove si trova il file |
| Tasto Indietro, pausa all'uscita | Android | Esc e perdita di fuoco della finestra |

Nessuna regola del gioco cambia, e i test esistenti restano.

## 4. Comandi sul PC

Senza schermata di configurazione. I nomi dei tasti del gamepad sono quelli Xbox; su un gamepad PlayStation valgono quelli nella stessa posizione.

| Azione | Tastiera | Gamepad |
| --- | --- | --- |
| Correre, montacarichi, bordi | Frecce o WASD | Croce o levetta sinistra |
| Saltare | Spazio | A |
| Doppia capriola | Spazio, un'altra volta in aria | A |
| Potere dell'agente o bonus | Q o Maiusc; tenuto premuto cambia | Y |
| Cercare | E o Invio, tenuto premuto | X |
| Pausa | Esc | Start |
| Confermare e andare avanti | Invio | A |
| Dalla pausa, nuova partita | R | Y |
| Tornare alla partita in corso | Esc | B |
| Cifrario: aprire, chiudere | C, Esc o mouse | Y, B |
| Cifrario: girare, suggerimento | Frecce sinistra e destra o mouse; H | Croce, X |
| Cinque minuti in più, dopo tre sconfitte | T | Y |
| Musica ed effetti | M e N | |
| Schermo intero | F11 | |
| Scegliere agente e livello | Mouse, oppure frecce | Croce |
| Scheda, dossier, istruzioni, crediti | I, F, H, C | X, Y, Start, View |
| Scegliere la stanza in ascensore | Mouse, oppure frecce e Invio | Croce e A |

**Gamepad, dal 24 dicembre 2026.** `Gamepad`, in `:ui`, traduce ogni tasto in quello della tastiera che in quel momento fa la stessa cosa: le regole restano scritte una volta sola. Su Android basta il sistema. Sul PC lo legge [Jamepad](https://github.com/libgdx/Jamepad), con licenza Apache 2.0, che contiene SDL e conosce già centinaia di modelli.

| Libreria per il PC | Pro | Contro |
| --- | --- | --- |
| **Jamepad 2.30** (scelta) | Funziona con il Java 21 del progetto, riconosce i modelli da sola | Ultima versione del marzo 2024 |
| input4j 1.5 | Aggiornata di recente | Richiede Java 22, quindi un altro Java per la versione PC |

Se la libreria non parte, il gioco continua con la tastiera. **Non ancora provato con un gamepad vero.**

## 5. Pacchetti

| Sistema | Formato | Note |
| --- | --- | --- |
| **Windows** | Cartella pronta, in uno zip | Si scompatta e si avvia: nessuna installazione. In alternativa [`.msi` o `.exe`](https://kotlinlang.org/docs/multiplatform/compose-native-distribution.html) |
| Linux | Cartella in uno zip, `.deb` | Facoltativo |
| Mac | `.dmg` | Da lasciare fuori: senza firma e controllo di Apple le versioni recenti di macOS non aprono l'app |

- Ogni pacchetto si crea **sul suo sistema**: quello per Windows sul PC del maintainer o con GitHub Actions, che ha computer Windows, Linux e Mac.
- Compose Multiplatform per PC richiede Windows 10 o successivo, a 64 bit.
- Chi gioca non deve installare Java: è dentro il pacchetto.

## 6. Pubblicare su itch.io

- **Formati:** per il PC uno zip, per Android l'APK. Da browser il limite è [1 GB per file](https://itch.io/t/1925786/what-is-the-maximum-file-size-you-can-put-in-itchio): il gioco ne usa meno di un decimo.
- **Caricamento automatico:** facoltativo, con [butler](https://itch.io/docs/butler/pushing). Il nome del canale, per esempio `windows` o `android`, dice a itch.io per quale sistema è il file.
- **Serve:** un account itch.io del maintainer, una descrizione, una copertina e alcune schermate.
- **La GPLv3 va bene.** Nella pagina si mette il link al codice.
- **Sull'APK:** la chiave di firma deve essere definitiva dal primo giorno. Se cambia, chi ha già il gioco deve disinstallarlo per aggiornarlo. La chiave di prova usata oggi non va bene.

### L'avviso di Windows

Un programma non firmato mostra *"PC protetto da Windows"* e parte solo scegliendo di eseguirlo comunque ([Microsoft](https://learn.microsoft.com/windows/apps/package-and-deploy/smartscreen-reputation)). Con il blocco intelligente delle app di Windows 11 può anche non partire.

| Soluzione | Costo | Per questo progetto |
| --- | --- | --- |
| Nessuna firma, spiegazione sulla pagina | Zero | **Consigliata per iniziare**: su itch.io è comune |
| [SignPath Foundation](https://signpath.org/terms), firma per progetti open source | Zero | Da chiedere **dopo la prima uscita**: vuole un progetto già pubblicato, con una certa reputazione e compilato in automatico |
| Servizio di firma di Microsoft | 9,99 dollari al mese | [Non disponibile](https://learn.microsoft.com/windows/apps/package-and-deploy/code-signing-options) per i privati fuori da USA e Canada |
| Certificato acquistato | 150-300 dollari l'anno | Sproporzionato. Inoltre l'avviso resta finché il programma non è diffuso |

### La verifica degli sviluppatori Android

Google sta introducendo una verifica dell'identità anche per le app **distribuite fuori dal Play Store**:

| Quando | Dove |
| --- | --- |
| Dal 30 settembre 2026 | Brasile, Indonesia, Singapore e Thailandia, per gli [store aderenti](https://developer.android.com/developer-verification) |
| Da gennaio 2027 | [Diffusione mondiale](https://developer.android.com/blog/posts/android-developer-verification-2027), a partire da sette store |
| Nei mesi successivi del 2027 | Tutti i paesi e **tutte le fonti di installazione**, quindi anche gli APK di itch.io. Le date per paese non sono pubblicate |

Riguarda i telefoni con i servizi Google. Le strade:

| Strada | Costo | Effetto |
| --- | --- | --- |
| Nessuna registrazione | Zero | Il gioco si installa ancora, ma chi gioca deve attivare un [percorso avanzato](https://developer.android.com/developer-verification/guides/faq) con un giorno di attesa |
| Account a distribuzione limitata | Zero, senza documento d'identità | Al massimo 50 telefoni autorizzati: va bene per i tester, non per itch.io |
| Account completo fuori dal Play Store | 25 dollari, con verifica dell'identità | Installazione normale |
| **Account Google Play Console** | 25 dollari una volta | Vale [anche per le app distribuite altrove](https://developer.android.com/developer-verification/guides/faq) |

**Consiglio:** aprire direttamente l'account Google Play quando il gioco è vicino alla prima uscita Android. Serve comunque dopo, e con una sola spesa copre anche itch.io. Per la versione PC non serve nulla di tutto questo.

## 7. Semplicità e fluidità

- **Semplicità:** due moduli in più, ma piccoli. In cambio ogni modifica al gioco vale per entrambe le versioni.
- **Rischio principale:** Compose Multiplatform segue le versioni di Jetpack Compose con qualche settimana di ritardo. Oggi sono allineate alla 1.13; in futuro si aggiorneranno insieme, aspettando la più lenta.
- **Fluidità:** su un PC con scheda grafica non mi aspetto problemi, perché in una stanza si muovono pochi elementi. Va misurata su Windows prima di darla per buona, come sul telefono.
- **Fluidità su Android:** l'app usa le stesse librerie di prima, ma dopo lo spostamento va rimisurata sul telefono.

## 8. Quando farlo

| | Subito dopo l'Agente X (consigliato) | Alla fine dell'MVP |
| --- | --- | --- |
| File da spostare | 17 | Anche cifrario, strumenti, storia e menu |
| Si gioca sul PC | Da subito: prove più rapide, senza telefono | Solo alla fine |
| Rischio | Rallenta di un passo il cifrario | Problemi scoperti tardi |

**Proposta di lavoro**, in tre passi, ognuno provato prima di passare al successivo:

1. spostare in `:ui` ciò che è comune, con l'app Android identica a prima;
2. aggiungere `:desktop` con finestra, tastiera e mouse, e provarlo su Windows;
3. creare lo zip per Windows; gamepad, Linux e browser solo dopo.

Fino ad allora, nel codice nuovo si evitano librerie solo Android dove non servono.

## 9. Che cosa c'è adesso

![La versione PC: la mappa dell'ascensore, con la stanza scelta da tastiera evidenziata](immagini/versione-pc.png)

*Schermata vera della versione PC, su Linux.*

| Modulo | Che cosa contiene |
| --- | --- |
| `:ui` | Tutto il gioco che si vede, uguale per Android e PC. Le differenze sono due funzioni, in `Platform` |
| `:app` | `MainActivity`, icona, manifest |
| `:desktop` | `Main.kt`: finestra, icona, tastiera, F11 |

- **Provare:** configurazione **gioca su PC**, oppure `.\gradlew.bat :desktop:run`.
- **Creare lo zip:** configurazione **zip PC**, oppure `.\gradlew.bat :desktop:zipForPlayers`. Il file esce in `desktop/build/zip`, per il sistema su cui si compila. Contiene anche licenza e crediti.
- **Testi e icone crescono con la finestra**, come se fosse sempre lo schermo di un telefono.
- **Se la finestra perde il fuoco** il gioco va in pausa.
- **Provato su Linux**, con lo zip: introduzione, ascensore con le frecce, corsa, salto, terminale, pausa, schermo intero.
- **Provato su Windows**, sul PC del maintainer: ascensore, corsa, salto, terminale, pausa, schermo intero e pausa alla perdita del fuoco funzionano. Zip di 57 MB, 115 MB da scompattato. In una stanza usa circa il 20% di un solo core e 286 MB di memoria. La prima apertura ha richiesto 18,5 secondi, la seconda 1,8: la causa non è verificata. Non misurati i fotogrammi al secondo; non provato l'avviso di Windows sui file scaricati.
- **Terza prova su Windows:** ricerca nei mobili, discesa con S, pistola EMP e inseguimento funzionano.
- **Seconda prova su Windows:** l'icona della finestra ora resta al suo posto dopo lo schermo intero, tre volte su tre. Funzionano A, D e W nelle stanze, il clic su una stanza in ascensore e quello che riprende dalla pausa.
- **I disegni si caricano una volta sola**, all'avvio e fuori dal thread della schermata; prima si rileggevano a ogni ingresso in una stanza. Vale anche per Android.
- **Una differenza su Android:** se la prima lingua del telefono non è tra le cinque del gioco, i testi sono in inglese anche quando la seconda lingua lo sarebbe.

- **La finestra ricorda** misura, ingrandimento e schermo intero. Non la posizione, perché lo schermo potrebbe essere cambiato.

**Manca:** la versione Linux. Quella per il browser ha il suo documento: [35](35-versione-browser.md).
