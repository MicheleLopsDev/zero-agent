# Zero Agent

Gioco action-puzzle originale per **Android, PC e browser**, gratuito e open source: un agente segreto, un bunker pieno di robot e un cifrario da ricomporre prima che scada il tempo. È ambientato nell'aprile 1961, nei giorni prima dello sbarco della Baia dei Porci.

*An original, free and open source action-puzzle game for Android, PC and browser, set in April 1961, days before the Bay of Pigs landing. Inspired by the mechanics of 1980s room-based classics.*

> **Stato del progetto:** c'è un [primo prototipo giocabile](docs/20-prototipo.md), con tutti e quattro i livelli, robot che inseguono, terminali da sbloccare e cifrario. Le stanze si raggiungono dall'ascensore, in posti diversi a ogni partita. Gira su Android, su PC e nel browser: **si scarica [dalle release](https://github.com/MicheleLopsDev/zero-agent/releases)**. La [storia](docs/27-storia-nel-gioco.md) c'è, ma non è in questo ramo per non rovinare la sorpresa. A che punto siamo: [Stato del progetto](docs/00-stato.md).

![Bozza grafica: l'Agente Zero in rosso con contorno azzurro, l'Agente X in blu con contorno rosso, il robot e i mobili del bunker blu](docs/immagini/bozza-grafica.png)

*Bozza grafica: Zero, la rivale Agente X, il robot e i mobili. Non è una schermata del gioco.*

![Il gioco in movimento: Zero spegne un robot, X scatta sopra una trappola elettrica, un robot insegue Zero](docs/immagini/schermate/gioco.gif)

| | |
| --- | --- |
| ![La schermata iniziale, con la cornice rossa attorno a Zero](docs/immagini/schermate/08-scelta-zero.png) | ![Zero spegne un robot con la pistola a impulsi](docs/immagini/schermate/01-pistola-emp.png) |
| ![L'Agente X richiude un terminale](docs/immagini/schermate/03-agente-rivale.png) | ![X scatta sopra un robot e una trappola elettrica](docs/immagini/schermate/04-trappola-elettrica.png) |
| ![Il cifrario, con gli anelli da ruotare](docs/immagini/schermate/06-cifrario.png) | ![I comandi sul telefono](docs/immagini/schermate/07-android.png) |

*Il gioco nella versione 1.0.0-rc13, con i testi in inglese e senza la storia. [Tutte le schermate](docs/immagini/schermate/).*

## Il gioco

Sei l'*Operatore Zero*, agente del KGB. Devi entrare in un archivio sotterraneo a Langley, trovare i 12 frammenti di un cifrario e trasmettere a L'Avana i piani d'invasione. Il tempo è poco: gli errori ne tolgono, ciò che trovi nei mobili ne dà.

- **Osserva e scegli il momento:** ogni stanza è una schermata fissa, con robot di pattuglia da studiare ed evitare.
- **Nessuna violenza:** la pistola a impulsi spegne le macchine e non ha effetto sulle persone.
- **Robot che inseguono:** se ti vedono accelerano. Si scappa, si spegne o ci si appende a un bordo.
- **Ogni partita è diversa:** le piante delle stanze sono fisse, il percorso e i contenuti cambiano.
- **Tre tasti:** salta, cerca, potere. La pistola a impulsi va a batteria; gli altri poteri si trovano e si usano una volta sola.
- **Un cifrario da ruotare:** i frammenti sono anelli di quattro dischi, da girare finché le linee combaciano.
- **Quattro livelli:** si gioca con Zero o con l'Agente X, ognuno con i suoi livelli da aprire. Si muovono e giocano in modo diverso.
- **Una rivale:** l'Agente X, che corre a richiudere i terminali che sblocchi.
- **Storia vera alle spalle:** testi e immagini d'epoca. Il resto si scopre giocando.

Il gioco completo avrà circa 22 stanze, più quella finale. Alcune regole sono ancora [da decidere](docs/01-decisioni.md#scelte-aperte).

## Mission

Riportare su telefono la tensione dei giochi a stanze degli anni '80, come *Impossible Mission* (C64, 1984), con un'opera del tutto originale, comandi touch tolleranti e codice aperto, semplice da leggere.

## Stack e architettura

| Cosa | Scelta |
| --- | --- |
| Linguaggio | Kotlin 2.5.0 |
| Build | Gradle 9.8.1 con Kotlin DSL e version catalog, Android Gradle Plugin 9.4.1 |
| Interfaccia e disegno | Compose Multiplatform 1.13.0 con `Canvas`: su Android è Jetpack Compose |
| Dati | kotlinx.serialization e Jetpack DataStore |
| Android | target API 37; minimo proposto Android 8.0 (API 26); sempre in orizzontale |
| Lingue | Inglese, spagnolo, francese, tedesco, italiano |

Versioni verificate il 23 dicembre 2026. Il progetto ha sei moduli:

| Modulo | Ruolo |
| --- | --- |
| `:core` | Regole del gioco in Kotlin puro, senza Android: si provano con test veloci |
| `:data` | Stanze in JSON, salvataggi, record e impostazioni |
| `:ui` | Tutto ciò che si vede, comune a tutte le versioni: disegno, comandi, testi |
| `:app` | Versione Android: avvio, icona, manifest |
| `:desktop` | Versione PC: finestra, tastiera, pacchetto |
| `:web` | Versione browser: pagina, tastiera, audio, zip |

L'obiettivo è tenere insieme codice semplice e 60 fotogrammi al secondo stabili. Dettagli in [Architettura](docs/10-architettura.md).

## Fasi

| Fase | Cosa |
| --- | --- |
| 0 | Analisi e documenti (fatta) |
| 1-4 | **Prototipo giocabile:** movimento, robot, ricerca, ascensore con mappa, Agente X |
| 5-6 | Livello 1 completo: pistola EMP, robot che inseguono, cifrario, salvataggio, storia |
| 7 | Livelli 2, 3 e 4, con il secondo agente |
| 8 | Pubblicazione su itch.io, per PC, Android e browser; poi Google Play |

Il piano completo è in [MVP e piano](docs/11-mvp-e-piano.md).

## Documentazione

| N. | Documento | Contenuto |
| --- | --- | --- |
| 00 | [Stato del progetto](docs/00-stato.md) | A che punto siamo e prossimi passi |
| 01 | [Decisioni](docs/01-decisioni.md) | Scelte prese e scelte aperte |
| 02 | [Stile del codice](docs/02-stile-del-codice.md) | Come si scrive il codice |
| 03 | [Licenze e marchi](docs/03-licenze-e-marchi.md) | Cosa è libero, cosa no, regole di Google Play |
| 04 | [Il vecchio gioco e il nuovo](docs/04-vecchio-e-nuovo-gioco.md) | Analisi di Impossible Mission e confronto |
| 05 | [Studio di fattibilità](docs/05-studio-di-fattibilita.md) | Si può fare, con quali rischi |
| 06 | [Ambientazione e missione](docs/06-ambientazione-e-missione.md) | Contesto storico e agenti |
| 07 | [Gameplay, abilità e gadget](docs/07-gameplay-e-gadget.md) | Regole del gioco |
| 08 | [Stanze, mappa e robot](docs/08-stanze-mappa-e-robot.md) | Bunker, terminali, percorso casuale |
| 09 | [Grafica, interfaccia e audio](docs/09-grafica-interfaccia-e-audio.md) | Stile, colori, icona, comandi |
| 10 | [Architettura](docs/10-architettura.md) | Moduli, versioni, dati, verifica |
| 11 | [MVP e piano](docs/11-mvp-e-piano.md) | Prima versione giocabile e fasi |
| 12 | [Pubblicazione sul Play Store](docs/12-pubblicazione-play-store.md) | Requisiti, prove, privacy, firma e scheda |
| 13 | [Stanze dell'MVP](docs/13-stanze-dell-mvp.md) | Le piante delle prime sei stanze |
| 14 | [Abilità e poteri](docs/14-abilita-e-strumenti.md) | Movimenti, poteri, comandi, batteria |
| 15 | [Livelli e progressione](docs/15-livelli-e-progressione.md) | Livelli, scelta dell'agente, difficoltà, salvataggi |
| 16 | [Fatti e immagini](docs/16-fatti-e-immagini.md) | Vero e inventato, immagini d'epoca |
| 17 | [Il cifrario](docs/17-cifrario.md) | Il rompicapo dei 12 frammenti |
| 18 | [Bilanciamento](docs/18-bilanciamento.md) | Tempi, penalità, contenuto dei mobili |
| 19 | [Sessione 1](docs/19-sessione-1-scheletro.md) | Scheletro del progetto e prima stanza |
| 20 | [Prototipo](docs/20-prototipo.md) | Cosa si gioca adesso, comandi, cosa manca |
| 21 | [Versione PC e itch.io](docs/21-versione-pc-e-itch.md) | Come fare la versione PC, pacchetti, requisiti di itch.io |
| 22 | [Stanze del livello 2](docs/22-stanze-del-livello-2.md) | Piante, robot sentinella, Scanner, passaggio dal primo livello |
| 23 | [Stanze del livello 3](docs/23-stanze-del-livello-3.md) | Piante, robot con il raggio, Esca, difficoltà |
| 24 | [Stanze del livello 4](docs/24-stanze-del-livello-4.md) | Piante dell'ultimo livello, Passe-partout |
| 25 | [Decisioni da rivedere](docs/25-decisioni-da-rivedere.md) | Scelte prese in autonomia, da confermare con il maintainer |
| 26 | [Suoni e musica](docs/26-suoni-e-musica.md) | Brani, effetti e come sono fatti |
| 27 | [La storia nel gioco](docs/27-storia-nel-gioco.md) | Come si legge e perché i testi non sono qui |
| 28 | [Elettricità](docs/28-elettricita.md) | Robot elettrificati e trappole elettriche |
| 29 | [Percorso finale](docs/29-percorso-finale.md) | Come si chiude il livello 4 |
| 30 | [Uscita](docs/30-uscita.md) | Versione definitiva e di prova, chiave di firma, che cosa manca |
| 31 | [Robot, pedane e batteria](docs/31-robot-e-pedane.md) | Le correzioni dopo la prima prova |
| 32 | [Correzioni dopo la rc5](docs/32-correzioni-dopo-la-rc5.md) | Aggrapparsi con tutti e due gli agenti, tempi più stretti |
| 33 | [Correzioni dopo la rc6](docs/33-correzioni-dopo-la-rc6.md) | Livelli e record separati per agente, crediti |
| 34 | [Schermata iniziale](docs/34-schermata-iniziale.md) | Scelta dell'agente, livelli e dossier che si aprono giocando |
| 35 | [Versione browser](docs/35-versione-browser.md) | Prova fatta, peso, modifiche al progetto e passi per itch.io |
| 36 | [Intro all'avvio](docs/36-intro-all-avvio.md) | Scene animate prima del menu: durata, quando compare, come si salta |
| | [Crediti](CREDITI.md) | Origine e licenza di immagini, musiche, suoni e caratteri |

## Compilare

Serve Android Studio Quail 4 (2026.1.4) o [più recente](https://developer.android.com/build/releases/about-agp). Si apre la cartella del progetto e si sceglie una configurazione dal menu in alto:

| Configurazione | Cosa fa | Da terminale, su Windows |
| --- | --- | --- |
| **app** | Installa e avvia sul telefono; la crea Android Studio | |
| **installa** | Installa la versione per lo sviluppo, senza avviarla | `.\gradlew.bat :app:installDebug` |
| **installa release** | Installa la versione release, senza debug: serve per misurare la fluidità | `.\gradlew.bat :app:installRelease` |
| **gioca su PC** | Avvia la versione PC di prova | `.\gradlew.bat :desktop:run -Pprova` |
| **zip PC** | Crea lo zip definitivo per PC, in `desktop/build/zip` | `.\gradlew.bat :desktop:zipForPlayers` |
| **zip PC prova** | Come sopra, con nome e salvataggi separati | `.\gradlew.bat :desktop:zipForPlayers -Pprova` |
| **gioca nel browser** | Avvia un piccolo server e apre il gioco nel browser | `.\gradlew.bat :web:wasmJsBrowserProductionRun` |
| **zip browser** | Crea lo zip per itch.io, in `web/build/zip` | `.\gradlew.bat :web:zipForPlayers` |
| **zip browser Windows** | Crea lo zip che si avvia con un doppio clic su *Gioca nel browser*, in `web/build/zip` | `.\gradlew.bat :web:zipForWindows` |
| **test** | Tutti i test, sul PC | `.\gradlew.bat :core:jvmTest :data:jvmTest :ui:jvmTest` |
| **lint** | Controllo automatico del codice | `.\gradlew.bat :app:lintDebug` |
| **apk** | APK per lo sviluppo, in `app/build/outputs/apk/debug` | `.\gradlew.bat :app:assembleDebug` |
| **apk prova** | APK veloce con nome e salvataggi separati, in `app/build/outputs/apk/prova` | `.\gradlew.bat :app:assembleProva` |
| **apk release** | APK definitivo, in `app/build/outputs/apk/release` | `.\gradlew.bat :app:assembleRelease` |
| **build completo** | Compila tutto, con test e lint | `.\gradlew.bat build` |
| **pulisci** | Cancella i file generati | `.\gradlew.bat clean` |

La versione release è firmata con la chiave definitiva solo se c'è `keystore.properties`; altrimenti usa quella di debug, che va bene per provare ma non per pubblicare. I passaggi sono in [Uscita](docs/30-uscita.md#3-la-chiave-di-firma).

## Contribuire

Le proposte sono benvenute tramite *issue*. Prima di proporre codice, leggi [Decisioni](docs/01-decisioni.md) e [Stile del codice](docs/02-stile-del-codice.md). Disegni, suoni e stanze devono essere originali o con una [licenza aperta ammessa](docs/03-licenze-e-marchi.md#6-solo-materiale-aperto).

## Licenza e marchi

Il progetto è distribuito con licenza **GPL-3.0-or-later**: vedi [LICENSE](LICENSE) e [Licenze e marchi](docs/03-licenze-e-marchi.md).

*Impossible Mission* è un marchio dei rispettivi titolari. Zero Agent è un progetto amatoriale indipendente, non affiliato né approvato da loro, e non contiene codice, grafica, suoni, testi o piante del gioco originale. La storia è un'opera di fantasia ispirata a fatti reali.
