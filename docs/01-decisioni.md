# Decisioni

Ogni scelta con data e motivo, le più recenti in cima. Una scelta superata resta, segnata come superata.

## Scelte prese

| Data | Scelta | Motivo |
| --- | --- | --- |
| 2026-12-23 | **Stanze con pianta decisa prima e contenuti casuali** ([08](08-stanze-mappa-e-robot.md#1-stanze-fisse-contenuti-casuali)) | Scelta del maintainer; ogni stanza resta un puzzle pensato. Scartate le stanze generate dal codice |
| 2026-12-23 | **Percorso casuale a ogni partita**: cambiano la posizione delle stanze nel bunker e gli ascensori che le collegano ([08](08-stanze-mappa-e-robot.md#2-percorso-casuale)) | Scelta del maintainer; la partita deve restare sempre completabile |
| 2026-12-23 | **Il gioco si pubblica sul Play Store** ([12](12-pubblicazione-play-store.md)) | Obiettivo confermato dal maintainer |
| 2026-12-23 | **Si copiano le meccaniche di Impossible Mission, ma niente di protetto da copyright** ([03](03-licenze-e-marchi.md#3-impossible-mission-cosa-è-tutelato)) | Regola del maintainer |
| 2026-12-23 | **Codice semplice e pulito, ma il gioco deve essere fluido**, perché è un action | Requisito del maintainer; gli obiettivi misurabili proposti sono in [Architettura](10-architettura.md#5-fluidità) |
| 2026-12-23 | **Agente tutto rosso**, cappello e impermeabile compresi | Scelta del maintainer tra le due varianti della tavola 02; l'altra era il solo contorno rosso |
| 2026-12-23 | **Bunker in blu** | Scelta del maintainer: è un bunker; l'agente rosso si stacca bene dallo sfondo |
| 2026-12-23 | **Per ora solo documenti**, passo passo come negli altri progetti, con un'analisi del vecchio gioco e del nuovo | Richiesta del maintainer |
| 2026-12-23 | **Licenza GPL-3.0-or-later** | Il maintainer ha chiesto la GPLv3; la forma "or-later" è quella dei progetti Rebirth |
| 2026-12-23 | **Documenti numerati in `docs/`**, con lo schema di Pagan Rebirth | Richiesta del maintainer: stesso modo di lavorare in tutti i progetti |
| 2026-12-23 | **Grafica mista**: il codice disegna piattaforme, luci e scritte; mobili, robot e agente sono disegni vettoriali originali | Scelta del maintainer |
| Documento base | **Gioco originale** ispirato alle meccaniche di Impossible Mission, non un porting | Pulito per Android e senza file commerciali; scartati i porting valutati ([05](05-studio-di-fattibilita.md#1-contesto-e-obiettivo)) |
| Documento base | Titolo **Zero Agent**; scartato "Secret Agent" | Esiste un gioco Apogee del 1992 con quel nome ([03](03-licenze-e-marchi.md#2-il-titolo)) |
| Documento base | Gioco **completamente non violento** | Identità del gioco |
| Documento base | Ambientazione: **crisi della Baia dei Porci, aprile 1961**, con un finale storico e uno ucronico | Idea centrale del progetto |
| Documento base | Stile **Minimale Rossa / Cold War Dossier**. *Superata nei colori il 2026-12-23: il bunker è blu.* Restano campiture piatte, bordi netti e tema dossier | Direzione artistica del documento base |
| Documento base | **Kotlin, Gradle Kotlin DSL, Jetpack Compose** con `Canvas`; moduli `:core`, `:data`, `:app` | Logica testabile senza Android |
| Documento base | Pubblicazione **gratuita su Google Play** | Obiettivo del progetto |

## Scelte aperte

Le scelte dalla 2 alla 5 servono prima di disegnare le stanze. Le altre possono aspettare. La numero 1, sulle stanze, è già stata presa: i numeri restano gli stessi per non confondere i riferimenti.

| N. | Domanda | Opzioni | Consigliata |
| --- | --- | --- | --- |
| 2 | Dove si vede la console mappa | Fissa in basso, come nel documento base; solo in corridoi e ascensori, e ai terminali mappa | **Solo in corridoi, ascensori e terminali** ([08](08-stanze-mappa-e-robot.md#4-console-mappa)) |
| 3 | Quando si perde | A tempo scaduto o con l'agente neutralizzato, come nel documento base; solo a tempo scaduto | **Solo a tempo scaduto**, e ogni cattura toglie tempo ([07](07-gameplay-e-gadget.md#2-tempo-catture-e-sconfitta)) |
| 4 | Quanto è grande il cifrario e quanto dura una partita | 36 frammenti e 6 ore, come nel mock; 12 frammenti e circa 40 minuti | **12 frammenti e circa 40 minuti** ([07](07-gameplay-e-gadget.md#3-il-cifrario)) |
| 5 | Quanti strumenti tenere | Le 16 voci del documento base; un gruppo ridotto di 5 | **5 strumenti**, con i doppioni uniti ([07](07-gameplay-e-gadget.md#6-doppioni-e-riduzione)) |
| 6 | Cappello dell'agente | Tesa larga, come nell'icona; berretto, come nel mock | **Tesa larga** ([09](09-grafica-interfaccia-e-audio.md#2-grafica-mista)) |
| 7 | Quando si svolge la missione | Data non precisata; notte tra il 13 e il 14 aprile 1961 | **13-14 aprile** ([06](06-trama-e-finali.md#2-quando-si-svolge-la-missione)) |
| 8 | Come si spiega l'archivio di Langley | Sede già attiva; archivio segreto sotto un edificio finito ma ancora vuoto | **Edificio ancora vuoto** ([06](06-trama-e-finali.md#3-langley-nellaprile-1961)) |
| 9 | Come si fanno accovacciata, capriola e discesa | Pulsanti in più; gesti sui pulsanti esistenti; rimandarle | **Capriola nel salto, le altre dopo l'MVP** ([09](09-grafica-interfaccia-e-audio.md#5-comandi-touch)) |
| 10 | Dove si salvano partita, record e impostazioni | DataStore con JSON; `Properties`, come nei progetti Rebirth | **DataStore** ([10](10-architettura.md#6-dati-e-salvataggi)) |
| 11 | Versione minima di Android | 24, il minimo ammesso da Compose; 26, come Pagan Rebirth | **26** ([10](10-architettura.md#3-versioni)) |
| 12 | Con cosa si disegna il gioco | Compose `Canvas`; `SurfaceView` con un thread dedicato; libGDX | **Compose `Canvas`**, con una misura sul telefono nella fase 2 ([10](10-architettura.md#4-con-cosa-si-disegna)) |
| 13 | Colore di luce dei robot, schermi e ascensori | Giallo ambra; rosso, come nel documento base | **Giallo ambra**, così il rosso è solo dell'agente ([09](09-grafica-interfaccia-e-audio.md#1-direzione-artistica)) |
| 14 | Colori di dossier, schermate iniziali e finale di vittoria | Rossi, come nel documento base; blu come il bunker | **Rossi**: distinguono la storia dal gioco ([09](09-grafica-interfaccia-e-audio.md#1-direzione-artistica)) |
| 15 | Quale chiave firma l'app sul Play Store | Generata da Google; propria, uguale a quella degli APK su GitHub | **Generata da Google** ([12](12-pubblicazione-play-store.md#5-firma-dellapp)) |
