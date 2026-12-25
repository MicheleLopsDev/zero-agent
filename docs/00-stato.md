# Stato del progetto

**Ultimo aggiornamento:** 24 dicembre 2026
**Fase attuale:** [versione candidata all'uscita](30-uscita.md), per Android e Windows, con tutti e [quattro i livelli](15-livelli-e-progressione.md). Il maintainer deve giudicarla; niente è pubblicato.

Questo documento dice a che punto è il progetto e si aggiorna a ogni passo. I dettagli stanno nei documenti elencati nell'[indice](README.md).

## In breve

Zero Agent è un gioco action-puzzle originale per Android, PC e browser, ispirato alle meccaniche di Impossible Mission (Epyx, 1984) e ambientato nell'aprile 1961, prima dello sbarco della Baia dei Porci. Lo [studio di fattibilità](05-studio-di-fattibilita.md) conclude che si può fare. Il gioco è completo: la 1.0.0 è la prima versione definitiva.

## Fatto

| Data | Cosa | Documento |
| --- | --- | --- |
| 2026-12-25 | **Versione definitiva 1.0.0** per Windows e browser, di prova per Android, con l'intro all'avvio e le correzioni per iPhone. L'APK con la firma definitiva è rimandato. Poi il progetto va in pausa | [Uscita](30-uscita.md) |
| 2026-12-25 | Intro animata all'avvio, circa 20 secondi, da saltare con un tocco o un tasto. Solo nel gioco con la storia | [Intro all'avvio](36-intro-all-avvio.md) |
| 2026-12-25 | Versione candidata 1.0.0-rc14: il gioco nel browser funziona anche su iPhone con iOS 27.2 e il menu arriva prima, con la percentuale di caricamento | [Versione browser](35-versione-browser.md) |
| 2026-12-25 | Versione candidata 1.0.0-rc13: la prima [su GitHub](https://github.com/MicheleLopsDev/zero-agent/releases), per Android, Windows e browser. È una pre-release, versione di prova | [Uscita](30-uscita.md#5-le-release-su-github) |
| 2026-12-25 | Versione candidata 1.0.0-rc12: nel browser la tastiera risponde anche dopo un clic, su PC niente errore all'avvio per i gamepad, M e N non coprono più il riquadro dell'Agente X. Non pubblicata | [Versione browser](35-versione-browser.md) |
| 2026-12-25 | Versione candidata 1.0.0-rc11: si aggiunge la versione per il browser, P mette in pausa come Esc. Non pubblicata | [Versione browser](35-versione-browser.md) |
| 2026-12-25 | Versione candidata 1.0.0-rc10: cornice dell'agente intera, scritta più chiara sui livelli bloccati. Non pubblicata | [Schermata iniziale](34-schermata-iniziale.md) |
| 2026-12-25 | Versione candidata 1.0.0-rc9: schermata iniziale nuova, i due agenti da subito, livelli e dossier che si aprono giocando. Non pubblicata | [Schermata iniziale](34-schermata-iniziale.md) |
| 2026-12-25 | Versione candidata 1.0.0-rc8: toccando X le istruzioni restano leggibili. Non pubblicata | [Correzioni dopo la rc6](33-correzioni-dopo-la-rc6.md) |
| 2026-12-24 | Versione candidata 1.0.0-rc7: X grigia finché non si finisce il gioco con Zero, testi della pausa più compatti. Non pubblicata | [Correzioni dopo la rc6](33-correzioni-dopo-la-rc6.md) |
| 2026-12-24 | Versione candidata 1.0.0-rc6: anche X si aggrappa e si sceglie dall'inizio, chi cammina nel vuoto cade, tempi più stretti. Non pubblicata | [Correzioni dopo la rc5](32-correzioni-dopo-la-rc5.md) |
| 2026-12-24 | Correzioni dopo la prima prova: robot su tutto il pavimento e sulle pedane, che sono più larghe; ricerca dopo averti perso; mezza tacca per capriola e scatto | [Robot, pedane e batteria](31-robot-e-pedane.md) |
| 2026-12-24 | Versione candidata 1.0.0-rc1: quella definitiva, con i livelli da sbloccare, separata da quella di prova. Non pubblicata | [Uscita](30-uscita.md) |
| 2026-12-24 | Trappole elettriche, anche nascoste, dal livello 2 e robot elettrificati nel livello 4. I robot si illuminano prima di sparare | [Elettricità](28-elettricita.md) |
| 2026-12-24 | Percorso finale del livello 4: tre stanze diverse per ogni agente, trappole accese dal rivale, cronometro a parte. Da provare | [Il percorso finale](29-percorso-finale.md) |
| 2026-12-24 | Schermate della storia: introduzione, capitoli e dossier da rileggere. I testi non sono nel repository | [La storia nel gioco](27-storia-nel-gioco.md) |
| 2026-12-24 | Un tema musicale per ogni agente, con una variazione per livello, e la musica dei crediti | [Suoni e musica](26-suoni-e-musica.md#3-le-musiche) |
| 2026-12-24 | Suoni e musica originali, su Android e PC. Da ascoltare sul telefono | [Suoni e musica](26-suoni-e-musica.md) |
| 2026-12-24 | Gamepad su Android e PC, finestra ricordata, cifrario più difficile nei livelli 3 e 4, sentinelle con un disegno loro, tasti che non coprono la stanza | [Versione PC](21-versione-pc-e-itch.md#4-comandi-sul-pc), [Cifrario](17-cifrario.md#7-nei-livelli-successivi) |
| 2026-12-24 | Record per agente e per livello | [Prototipo](20-prototipo.md#1-la-partita) |
| 2026-12-24 | Agente con il pad in ascensore e animazioni d'attesa, più nervose con poco tempo | [Grafica](09-grafica-interfaccia-e-audio.md#in-ascensore-e-in-attesa) |
| 2026-12-24 | Bilanciamento misurato sulle stanze vere, livello 4 a 7 minuti, aiuto dopo tre sconfitte | [Bilanciamento](18-bilanciamento.md#10-le-misure-sulle-stanze-vere) |
| 2026-12-24 | Livello 4 giocabile: 6 stanze e Passe-partout. Ci sono tutte le 22 stanze previste | [Stanze del livello 4](24-stanze-del-livello-4.md) |
| 2026-12-23 | Livello 3 giocabile: 5 stanze, robot con il raggio ed Esca. Tutti i livelli aperti durante le prove | [Stanze del livello 3](23-stanze-del-livello-3.md) |
| 2026-12-23 | Livello 2 giocabile: 5 stanze, sentinelle e Scanner | [Stanze del livello 2](22-stanze-del-livello-2.md) |
| 2026-12-23 | Due potenziamenti nei mobili: terminali più veloci e montacarichi da lontano | [Potenziamenti](14-abilita-e-strumenti.md#potenziamenti) |
| 2026-12-23 | La batteria si ricarica da sola; la doppia capriola la usa | [Abilità e poteri](14-abilita-e-strumenti.md#2-energia) |
| 2026-12-23 | Sui montacarichi in movimento si cammina e si salta | [Prototipo](20-prototipo.md#2-comandi) |
| 2026-12-23 | Cifrario da ruotare in ascensore, che apre la sala trasmissioni; partita salvata da sola e ripresa dal punto esatto | [Prototipo](20-prototipo.md) |
| 2026-12-23 | Secondo agente giocabile, in prova nelle 6 stanze del livello 1 | [Prototipo](20-prototipo.md#il-secondo-agente) |
| 2026-12-23 | Due terminali per stanza che danno i frammenti, Agente X a tempo, bonus nei mobili con spia e mappa, Scudo, Rampino, Disturbo radio | [Prototipo](20-prototipo.md) |
| 2026-12-23 | Pistola EMP con batteria, robot che inseguono, doppia capriola e arrampicata sui bordi | [Prototipo](20-prototipo.md) |
| 2026-12-23 | Versione PC: gioco comune in `:ui`, finestra e tastiera in `:desktop`, zip pronto da scompattare. Provata su Linux e su Windows | [Versione PC](21-versione-pc-e-itch.md) |
| 2026-12-23 | Struttura in 4 livelli, scelta dell'agente, pistola EMP, arrampicata, robot che inseguono: solo documenti | [Livelli e progressione](15-livelli-e-progressione.md) |
| 2026-12-23 | Agente X nelle stanze: richiude i terminali, che ora fermano i robot | [Prototipo](20-prototipo.md) |
| 2026-12-23 | Movimento con il tocco o joystick, ascensore con mappa e stanze in posizione casuale, tempo che cambia, agente animato | [Prototipo](20-prototipo.md) |
| 2026-12-23 | Prototipo giocabile: 7 stanze, agente, robot, montacarichi, ricerca, tempo, cinque lingue. Da provare sul telefono | [Prototipo](20-prototipo.md) |
| 2026-12-23 | Documentazione numerata, studio di fattibilità, README e licenza GPLv3 | [Indice](README.md) |
| 2026-12-23 | Analisi di Impossible Mission e confronto con Zero Agent | [Il vecchio gioco e il nuovo](04-vecchio-e-nuovo-gioco.md) |
| 2026-12-23 | Colori decisi: bunker blu, agente rosso con contorno blu, rivale in blu. Bozza con i due agenti, il robot e i mobili, visibile nel README | [Grafica](09-grafica-interfaccia-e-audio.md) |
| 2026-12-23 | Blocco 1-1: scheletro Gradle, tre moduli, app vuota. Da provare | [Sessione 1](19-sessione-1-scheletro.md#blocco-1-1-fatto-da-provare-in-android-studio) |
| 2026-12-23 | Documento della sessione 1, con una compilazione di prova delle versioni | [Sessione 1](19-sessione-1-scheletro.md) |
| 2026-12-23 | Tempi, penalità e contenuto dei mobili, con una simulazione delle partite | [Bilanciamento](18-bilanciamento.md) |
| 2026-12-23 | Regole del cifrario, con verifica della soluzione unica | [Il cifrario](17-cifrario.md) |
| 2026-12-23 | Regole su fatti storici e immagini d'epoca candidate | [Fatti e immagini](16-fatti-e-immagini.md) |
| 2026-12-23 | Regola sul materiale aperto e registro dei crediti | [Licenze](03-licenze-e-marchi.md#6-solo-materiale-aperto) |
| 2026-12-23 | Due modalità e progressione, poi sostituite dai 4 livelli | [Livelli e progressione](15-livelli-e-progressione.md) |
| 2026-12-23 | Movimenti, strumenti, energia e combinazioni | [Abilità e poteri](14-abilita-e-strumenti.md) |
| 2026-12-23 | Piante delle sei stanze dell'MVP e della stanza finale, controllate in automatico | [Stanze dell'MVP](13-stanze-dell-mvp.md) |
| 2026-12-23 | Decise mappa, sconfitta, durata e strumenti | [Decisioni](01-decisioni.md) |
| 2026-12-23 | Stanze decise: piante fisse, contenuti e percorso casuali | [Stanze](08-stanze-mappa-e-robot.md) |
| 2026-12-23 | Requisiti per pubblicare sul Play Store, obiettivo confermato | [Pubblicazione](12-pubblicazione-play-store.md) |
| 2026-12-23 | Documento base del maintainer nel repository | [Documento base](../doc/Zero%20Agent%20-%20Documento%20di%20Analisi%20e%20Fattibilità.md) |

## In corso

- Revisione con il maintainer delle [scelte prese in autonomia](25-decisioni-da-rivedere.md).

## Prossimi passi

Il progetto è in pausa dopo la 1.0.0, **decisione del maintainer del 25 dicembre 2026**. Alla ripresa:

1. Correzioni dopo le segnalazioni di chi gioca.
2. Prova con un gamepad vero.
3. Unione del ramo `storia` a `main`, se il maintainer lo decide.
4. APK definitivo, con una chiave di firma nuova.
5. Google Play: per ora no, decisione del maintainer.

Le [scelte ancora aperte](01-decisioni.md#scelte-aperte) non bloccano questi passi.

Più avanti, all'inizio della fase 6: registrazione dell'account sviluppatore ([Pubblicazione](12-pubblicazione-play-store.md#11-ordine-consigliato)).
