# Il vecchio gioco e il nuovo

*Scritto il 23 dicembre 2026.* Come funzionava Impossible Mission, cosa ne riprende Zero Agent e cosa cambia. Il punto 1 riporta le fonti; confronto e raccomandazioni sono dell'assistente.

## In breve

Conviene riprendere quattro cose: stanze disegnate prima, contenuti casuali, tempo al posto delle vite e schermo pulito dentro le stanze. Vanno invece cambiati il puzzle finale, la durata e la precisione richiesta nei salti. Storia, grafica, nomi e piante delle stanze sono completamente nuovi.

## 1. Impossible Mission (1984)

Gioco per Commodore 64 creato da Dennis Caswell e pubblicato da Epyx. Un agente disarmato ha sei ore per fermare uno scienziato che minaccia un attacco nucleare.

### 1.1 Il ciclo di gioco

1. Si scende in ascensore e si sceglie una stanza.
2. Si studia la stanza: piattaforme, robot, mobili.
3. Si raggiungono i mobili saltando ed evitando i robot, e si cercano.
4. Si raccolgono pezzi del puzzle e bonus.
5. Nei corridoi si combinano i pezzi con il computer tascabile.
6. Con la password completa si entra nella stanza finale.

### 1.2 Le regole

| Meccanica | Regola | Fonte |
| --- | --- | --- |
| Tempo | Sei ore di gioco | C64-Wiki, Wikipedia |
| Vite | Nessuna: ogni morte toglie 10 minuti | C64-Wiki, Wikipedia |
| Cause di morte | Contatto con un robot, raggio elettrico, caduta nel vuoto | IGN |
| Stanze | 32 | C64-Wiki |
| Ricerca | Una barra si svuota, poi appare il risultato: pezzo, bonus monouso o niente | IGN |
| Robot | Un solo modello, con abilità diverse: sparare, girarsi, vedere il giocatore, inseguirlo, velocità diverse | C64-Wiki, IGN |
| Sfera nera | Nemico volante, presente in 6 stanze | C64-Wiki |
| Bonus | Ai terminali si bloccano i robot per un tempo limitato o si riportano a posto le piattaforme | C64-Wiki, IGN |
| Stanze musicali | Due stanze: si ripete una sequenza di note in ordine di altezza e si vince un bonus | C64-Wiki |
| Puzzle | 36 pezzi, 4 per ognuna delle 9 lettere della password; vanno ruotati, specchiati e colorati allo stesso modo | C64-Wiki, Wikipedia |
| Aiuto | Il modem aiuta a orientare i pezzi e costa 2 minuti a chiamata | C64-Wiki |
| Comandi | Joystick e un solo pulsante: destra e sinistra per camminare, su per cercare, su e giù per ascensori e piattaforme, pulsante per saltare | C64-Wiki |
| Interfaccia | Il computer tascabile si apre solo in corridoi e ascensori; nelle stanze lo schermo è libero | C64-Wiki, IGN |

### 1.3 Cosa cambiava a ogni partita

- **Cambiavano** la disposizione delle stanze nella base, il comportamento dei robot e i pezzi del puzzle.
- **Restavano uguali** il numero e la posizione iniziale dei robot.
- Wikipedia parla di "room layouts" casuali ispirati a *Rogue*. Probabilmente intende la disposizione nella base, non la pianta interna; le fonti non lo chiariscono del tutto.

### 1.4 Perché funzionava, e dove no

- **Funzionava**: secondo IGN il level design è curatissimo e ogni stanza è un puzzle che si risolve studiandola. Poche azioni, sempre le stesse, bastano a creare molta varietà.
- **Non funzionava**: molti non finirono il gioco, perché il puzzle finale era complesso e spiegato poco. I pezzi potevano combaciare in modo ingannevole e costringere a ricominciare.

### 1.5 Seguiti e riedizioni: gli errori da non ripetere

L'articolo di IGN esalta l'originale e boccia un solo seguito, quello del 1994. Sulla riedizione del 2007 è invece positivo, mentre altre testate sono più critiche.

| Gioco | IGN | Altre fonti |
| --- | --- | --- |
| Impossible Mission 2 (1988) | "Un bel gioco", ma "meno elegante" | Non consultate |
| Impossible Mission 2025 (Amiga, 1994) | "Dimenticato & dimenticabile": tre protagonisti e tante novità, "ma il gioco non è granché" | [Un blog di appassionati](https://impossiblemission3.blogspot.com/p/impossible-mission-2025-microprose-1994.html) critica comandi, salti, inerzia, nemici troppo veloci e aree enormi a scorrimento |
| Impossible Mission (PSP, DS, Wii, 2007) | "Decisamente un buon tributo" | [Everyeye](https://www.everyeye.it/articoli/recensione-impossible-mission-5756.html): personaggi tutti uguali e animazioni povere. [GameSpot](https://www.gamespot.com/reviews/impossible-mission-review/1900-6185797/), 6,5 al DS: robot confusi con gli sfondi e nessun tutorial |

I motivi precisi sul gioco del 1994 vengono da un solo blog: IGN non li spiega.

**Regole per Zero Agent**, dedotte dall'assistente da queste critiche:

1. **Prima i comandi:** corsa, salto e ricerca precisi e piacevoli prima di aggiungere altro.
2. **Stanze a schermata fissa**, senza aree a scorrimento.
3. **Un solo protagonista.**
4. **Robot e mobili sempre leggibili** sullo sfondo; nessun arredo decorativo deve sembrare un mobile da cercare.
5. **Poche novità, tutte utili:** uno strumento che non cambia il modo di affrontare una stanza si toglie.
6. **Animazione dell'agente curata.**
7. **Tutorial del cifrario e salvataggio** già nella prima versione.

## 2. Zero Agent

L'*Operatore Zero*, agente del KGB, entra in un archivio americano nei giorni prima dello sbarco della Baia dei Porci. Deve ricomporre un cifrario con i piani d'invasione prima che scada il tempo. Il gioco è completamente non violento.

## 3. Confronto

| Aspetto | Impossible Mission | Zero Agent, documento base | Proposta |
| --- | --- | --- | --- |
| Storia | Scienziato pazzo | Guerra Fredda, aprile 1961, finale storico o ucronico | Come il documento base |
| Protagonista | Agente disarmato | Operatore Zero, non violento | Come il documento base |
| Stanze | 32, piante preparate | Generazione procedurale di mappa, mobili e frammenti | Piante preparate, contenuti e percorso casuali (deciso); 6 nell'MVP, poi circa 22 |
| Tempo | 6 ore | Limite globale, durata non indicata | Circa 40 minuti, con salvataggio automatico |
| Cattura | Meno 10 minuti | "Agente neutralizzato" porta alla sconfitta | Si riparte dall'ingresso e si perde circa 1 minuto |
| Puzzle | 36 pezzi da ruotare e colorare | Cifrario a frammenti, regole non definite | 12 frammenti, 3 per ognuna di 4 parti, senza combinazioni ingannevoli |
| Robot | Un modello, abilità casuali | Robot cingolati con cono visivo | Un modello, 4 comportamenti |
| Strumenti | 2 bonus | 16 voci tra abilità, upgrade e gadget | 5 strumenti |
| Mappa | Solo in corridoi e ascensori | Console fissa in basso | Solo in corridoi, ascensori e terminali mappa |
| Finale | Stanza con password | Duello con l'Agente X | Trasmissione nell'MVP, duello dopo |
| Grafica | Pixel del C64 | Minimale rossa | Vettoriale originale, bunker blu e agente rosso (deciso) |
| Comandi | Joystick e un pulsante | Touch: `<`, `>`, `SEARCH`, `JUMP`, gadget | Come il documento base, con salto più tollerante |

## 4. Cosa riprendere

- **Tempo al posto delle vite.** Crea tensione senza bloccare il giocatore.
- **Un solo modello di robot, più comportamenti.** Poca grafica, molta varietà.
- **Ricerca con barra.** Il giocatore resta esposto mentre cerca: il rischio nasce da qui. Se si interrompe, l'avanzamento dovrebbe restare.
- **Due bonus di base:** blocco dei robot e ripristino delle piattaforme.
- **Schermo pulito nelle stanze.** Risolve anche il conflitto tra console mappa e controlli touch, previsti entrambi in basso.

## 5. Cosa cambiare

- **Puzzle più semplice e spiegato**, con un breve tutorial. Un cifrario originale, non le schede perforate del vecchio gioco.
- **Partite più corte**, adatte al telefono.
- **Salto più tollerante**: con il touch la precisione cala. L'aggancio automatico ai bordi, già previsto, è la scelta giusta.
- **Meno strumenti**: l'originale si reggeva su corsa, salto, ricerca e due bonus.

## 6. Cosa mancava nel documento base

| Punto mancante | Proposta di partenza | Dettagli |
| --- | --- | --- |
| Cosa succede quando un robot tocca l'agente | Si riparte dall'ingresso della stanza e si perde tempo | [07](07-gameplay-e-gadget.md#2-tempo-catture-e-sconfitta) |
| Durata della partita e penalità | 40 minuti, 1 minuto per cattura | [07](07-gameplay-e-gadget.md#2-tempo-catture-e-sconfitta) |
| Cadute nel vuoto | Stessa penalità della cattura | [07](07-gameplay-e-gadget.md#2-tempo-catture-e-sconfitta) |
| Regole del cifrario | 12 frammenti in 4 parti | [07](07-gameplay-e-gadget.md#3-il-cifrario) |
| Piattaforme mobili e loro ripristino | Inserirle: sono metà del puzzle di ogni stanza | [08](08-stanze-mappa-e-robot.md#3-come-è-fatta-una-stanza) |
| Comportamenti dei robot | Pattuglia, sentinella ferma, inseguitore, robot con raggio | [08](08-stanze-mappa-e-robot.md#6-robot) |
| Salvataggio della partita in corso | Automatico a ogni uscita da una stanza | [10](10-architettura.md#6-dati-e-salvataggi) |
| Punteggio | Tempo rimasto più frammenti trovati | [07](07-gameplay-e-gadget.md#2-tempo-catture-e-sconfitta) |

I numeri sono ipotesi da provare giocando, non valori presi dalle fonti.

## Fonti

- [IGN Retro: Impossible Mission](https://it.ign.com/ign-retro/171576/opinion/ign-retro-impossible-mission), Stefano Castelli, 18 luglio 2020
- [C64-Wiki: Impossible Mission](https://c64-wiki.com/wiki/Impossible_Mission)
- [Wikipedia: Impossible Mission](https://en.wikipedia.org/wiki/Impossible_Mission)
- Video di riferimento del documento base: [Impossible Mission on the Commodore 64](http://www.youtube.com/watch?v=0djUqhg_MQM), Polaventris
