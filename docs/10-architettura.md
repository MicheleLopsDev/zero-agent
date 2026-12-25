# Architettura

*Scritto il 23 dicembre 2026, prima del codice; aggiornato con la versione PC.*

## 1. Moduli

| Modulo | Tipo | Contenuto | Dipende da |
| --- | --- | --- | --- |
| `:core` | Kotlin puro, testabile senza Android | Stato deterministico, ciclo a passo fisso, fisica, macchina a stati dei robot, motore dei gadget, `roomGrid` immutabile, generatore e controllo di risolvibilità | Solo la libreria standard |
| `:data` | Configurazioni e persistenza | Schemi JSON versionati per stanze, mobili, terminali e tabelle di *loot* e frammenti; salvataggio locale di record, impostazioni e seed | `:core`, kotlinx.serialization, DataStore |
| `:ui` | Android e PC, Compose Multiplatform | Tutto ciò che si vede: disegno su `Canvas`, ascensore, comandi, testi, immagini | `:core`, `:data` |
| `:app` | Android | Avvio, icona e manifest | `:ui` |
| `:desktop` | PC | Finestra, tastiera e pacchetto per Windows | `:ui` |
| `:web` | Browser, Kotlin/Wasm | Pagina, audio, gamepad e zip per itch.io ([35](35-versione-browser.md)) | `:ui`, `:data` |

Pacchetto base proposto, come negli altri progetti: `io.github.michelelopsdev.zeroagent`.

`:core` e `:data` sono Kotlin puro, senza Compose, e si compilano per Java (Android e PC) e per il browser. In `:data` cambia solo la lettura dei file, in `Files`. In `:ui` il codice diverso tra Android, PC e browser sta in un solo file, `Platform`.

## 2. Tecnologie

| Serve per | Scelta | Perché |
| --- | --- | --- |
| Linguaggio e build | Kotlin, Gradle Kotlin DSL, version catalog | Come negli altri progetti |
| Interfaccia e disegno | Compose Multiplatform, `Canvas` | Lo stesso Compose su Android e PC ([perché](21-versione-pc-e-itch.md#1-le-alternative)); la via più semplice per un gioco 2D a schermata fissa, vedi il [punto 4](#4-con-cosa-si-disegna) |
| Dati | kotlinx.serialization (JSON) | Semplice e collaudata |
| Persistenza | Jetpack DataStore | Scritture sicure, poco codice |
| Effetti sonori | `SoundPool` di Android | Nessuna libreria in più |
| Test | `kotlin-test` | Già usata negli altri progetti |

Non servono dependency injection, database o libreria di navigazione: le schermate sono poche.

## 3. Versioni

Verificate il 23 dicembre 2026 su Google Maven, Maven Central e Gradle. Sono le ultime versioni stabili **compatibili tra loro**, ricontrollate con una compilazione di prova per la [sessione 1](19-sessione-1-scheletro.md#3-versioni).

| Componente | Versione | Note |
| --- | --- | --- |
| Kotlin | 2.5.0 | Con il plugin Compose Compiler alla stessa versione |
| Android Gradle Plugin | 9.4.1 | Esiste la 9.5.3, ma Kotlin 2.5.0 è [supportato fino alla 9.4.1](https://kotlinlang.org/docs/gradle-configure-project.html) |
| Gradle | 9.8.1 | Esiste la 9.9.4, ma Kotlin 2.5.0 è supportato fino alla 9.8.1 |
| JDK | 21 | Come negli altri progetti; il plugin Android chiede almeno 17 |
| Compose Multiplatform | 1.13.0 | Su Android usa Jetpack Compose 1.13; sostituisce il Compose BOM |
| Activity Compose | 1.13.1 | |
| Lifecycle, per Android e PC | 2.11.0 | Pubblicata da JetBrains, un passo dietro alla 2.11.1 solo Android |
| DataStore | 1.3.0 | |
| kotlinx.serialization | 1.13.0 | |
| kotlinx.coroutines | 1.11.0 | |
| compileSdk | 37.1 | Richiesto da Compose 1.13.1 |
| targetSdk | 37 | Google Play oggi chiede almeno 36 |
| minSdk | 26 (proposta) | Compose 1.13.1 parte da 24 |

Con il plugin Android 9 il supporto Kotlin è [già incluso](https://developer.android.com/build/migrate-to-built-in-kotlin): non serve più il plugin `org.jetbrains.kotlin.android`.

## 4. Con cosa si disegna

Il maintainer chiede codice semplice e un gioco fluido. Le strade sono tre.

| | A. Compose `Canvas` | B. `SurfaceView` con thread dedicato | C. libGDX |
| --- | --- | --- | --- |
| Semplicità | **Massima**: una sola tecnologia per gioco, menu e console | Media: bisogna gestire thread, superficie e ciclo di vita | Media: un secondo mondo accanto a Compose, con risorse e ciclo propri |
| Fluidità | Buona per poche decine di elementi, se si tengono in cache quelli fermi | Migliore: il disegno non dipende dal thread dell'interfaccia | La migliore: usa OpenGL e regge migliaia di elementi |
| Rischio | Il disegno condivide il thread con l'interfaccia | Errori di sincronizzazione | Libreria esterna (oggi 1.14.2), meno Jetpack |
| Disegni vettoriali | Diretti | Da convertire in immagini all'avvio | Da convertire in atlanti di immagini |

**Consigliata: A.** Il gioco ha una schermata fissa, un agente, pochi robot e mobili fermi: è un carico piccolo. È una valutazione, non ancora una misura, quindi c'è un punto di controllo:

1. nella fase 2 si misura una stanza più carica del previsto sul telefono del maintainer;
2. se gli obiettivi del punto 5 sono raggiunti, si resta su A;
3. se non lo sono nemmeno con le cache, si passa a B. Regole, stanze e robot stanno in `:core` e non cambiano: si riscrive solo il disegno.

## 5. Fluidità

**Obiettivi proposti**, misurati su telefono vero, con la versione release:

| Cosa | Obiettivo |
| --- | --- |
| Fotogrammi al secondo | 60 stabili |
| Fotogrammi in ritardo (oltre 16,7 ms) | Meno dell'1% in 5 minuti di gioco |
| Logica e disegno sul thread principale | Entro 8 ms nel 95% dei fotogrammi: metà del tempo resta libera |
| Risposta ai comandi | Al passo di logica successivo, entro 17 ms dalla ricezione del tocco |
| Cambio di stanza | Entro 300 ms |

Si misura con Macrobenchmark di Jetpack e con il profiler di Android Studio. Oltre al telefono del maintainer serve almeno un modello economico. L'emulatore non vale per la fluidità.

### Il ciclo di gioco

1. A ogni fotogramma Compose fornisce l'istante dello schermo (`withFrameNanos`).
2. `:core` avanza di uno o più **passi fissi** da 1/60 di secondo, fino a raggiungere quell'istante. Salto e robot si comportano così allo stesso modo su schermi a 60, 90 o 120 Hz.
3. Il disegno mostra l'ultimo stato, interpolando le posizioni se lo schermo è più veloce della logica.
4. Dopo una pausa lunga il tempo in eccesso si scarta, così il gioco non fa salti.

La guida di Android consiglia di [seguire il tempo dello schermo](https://developer.android.com/games/develop/gameloops) e di non fare lavori pesanti sul thread dell'interfaccia.

**Una differenza dal documento base.** Il documento prevede la logica fuori dal thread dell'interfaccia. **Proposta:** partire con logica e disegno nello stesso ciclo, perché la logica è leggera ed evita la sincronizzazione tra thread. Se le misure dicono altro, si sposta su un thread separato: `:core` è già indipendente. Lettura dei file, generazione della mappa e salvataggi stanno invece sempre fuori dal thread dell'interfaccia.

### Le regole che tengono fluido il gioco

- Sfondo e mobili fermi si disegnano **una volta** in un'immagine all'ingresso della stanza.
- Agente e robot si convertono da vettoriali a immagini al caricamento; durante il gioco si copiano soltanto.
- Lo stato che cambia a ogni fotogramma si legge **solo nella fase di disegno**, così Compose non ricompone le schermate.
- La griglia logica è 16:9 e si scala allo schermo.
- La partita dipende solo da seed e comandi, quindi si può ripetere identica in un test.
- Se l'app va in secondo piano, il gioco si mette in pausa e salva.

## 6. Dati e salvataggi

| Dato | Dove | Formato |
| --- | --- | --- |
| Stanze, mobili, terminali, tabelle dei contenuti | Dentro l'app | JSON versionato; la pianta è una griglia di caratteri nel JSON |
| Partita in corso | DataStore | JSON con numero di versione |
| Progressi: livelli finiti, agente scelto | DataStore | JSON con numero di versione; nell'MVP si usa solo il numero di livelli finiti ([dettagli](15-livelli-e-progressione.md#7-cosa-si-salva)) |
| Record, impostazioni, seed | DataStore | JSON |

**Fatto:** `GameStore` in `:ui` salva la partita da sola entrando e uscendo da una stanza e quando l'app va in secondo piano. Le classi dello stato in `:core` sono `@Serializable`, quindi un campo nuovo si salva senza altro codice; `GameJson` in `:data` le trasforma in testo, circa 3-10 KB. La versione è nel nome della chiave, `game_1`: si aumenta se cambia la pianta di una stanza, e i salvataggi vecchi si ignorano.

**Scelta aperta:** i progetti Rebirth usano `java.util.Properties` per le impostazioni. Qui si consiglia DataStore, perché funziona su Android e PC e lo stesso meccanismo salva anche la partita.

## 7. Come si verifica

- **Test su `:core`**: movimento, salto, robot, ricerca, gadget, tempo.
- **Test sulle stanze**: ogni pianta si legge senza errori e supera il controllo di risolvibilità.
- **Partite simulate**: molti seed generati in un test, tutti risolvibili.
- **Misura di fluidità**: gli obiettivi del punto 5, dalla fase 2 in poi e prima di ogni versione pubblicata.
- **Prova sul telefono**: comandi, fluidità e leggibilità, alla fine di ogni sessione.
