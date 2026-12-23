# Abilità e strumenti

*Scritto il 23 dicembre 2026.* Cosa sa fare l'Agente Zero, con quali comandi e con quali limiti. Approfondisce [Gameplay, abilità e gadget](07-gameplay-e-gadget.md), dove resta l'elenco completo del documento base.

**Aggiornato il 23 dicembre 2026:** correre e usare il montacarichi si fa con il tocco o con il joystick, [come nel prototipo](20-prototipo.md#2-comandi). Dove questo documento parla di `<`, `>` e frecce vale quella scelta.

## In breve

- Zero Agent è un **action-puzzle con elementi roguelite**: percorso e contenuti cambiano a ogni tentativo, ma non c'è la morte definitiva. Si perde solo a tempo scaduto.
- I **movimenti** ci sono sempre. Gli **strumenti** sono uno personale, che Zero ha da subito, e tre da trovare, uno per [livello](15-livelli-e-progressione.md).
- **Nessuna stanza richiede uno strumento da trovare.** Uno strumento fa guadagnare tempo o sicurezza.
- Questo documento descrive Zero. Dal livello 2 si può scegliere un [secondo agente](15-livelli-e-progressione.md#2-i-due-agenti), con doti diverse.

| Cosa | Stato |
| --- | --- |
| Zero ha una **pistola EMP** e una **doppia capriola** che lo porta più in alto | Deciso |
| Saltando si aggrappa ai bordi, può restare sospeso e arrampicarsi. Solo lui può farlo | Deciso |
| Scanner, Decoy e Override si trovano nei livelli 2, 3 e 4, e poi restano | Deciso |
| Lo Schermo ottico non si trova più: è una dotazione del secondo agente | Deciso |
| Una sola batteria per tutti gli strumenti | Deciso |
| Valori, comandi, effetti e combinazioni descritti qui | Proposta, da provare giocando |

## 1. Movimenti

Sempre disponibili, senza energia né tempi di attesa.

| Movimento | A cosa serve | Comando | Valori di partenza | Limiti |
| --- | --- | --- | --- | --- |
| Corsa | Spostarsi e scappare dai robot | `<` o `>` tenuto premuto | 6 caselle al secondo; un robot in pattuglia ne fa 2,5 | Nessuna corsa lenta: una sola velocità |
| Salto con capriola | Superare vuoti e robot | `JUMP` | 2 caselle in alto, 3 di vuoto, circa 0,7 secondi | La direzione si può correggere poco in volo |
| Bordo quasi preso | Salvare un salto quasi giusto | Automatico | Entro mezza casella dai piedi | Già nel prototipo. Vale per tutti e due gli agenti |
| **Doppia capriola, solo Zero** | Salire più in alto | Un secondo tocco su `JUMP`, in volo | 1 casella in più: 3,2 invece di 2,2 | Una sola per salto; niente batteria |
| **Aggrapparsi, solo Zero** | Salire di un piano senza montacarichi, sfuggire a un robot | Automatico: saltando verso un bordo. **Su** per salire, **giù** per lasciarsi cadere, `JUMP` per saltare via | Dopo la doppia capriola arriva a un bordo alto 4 caselle, cioè un piano; 0,8 secondi per salire | Non si può cercare né sparare |
| Caduta | Scendere in fretta | Si cammina oltre il bordo | Nessun danno, da qualsiasi altezza | Nel vuoto si perde 1 minuto |
| Ricerca | Aprire un mobile | `SEARCH` tenuto premuto | 3 secondi | Fermi ed esposti; se ci si interrompe, il progresso resta |
| Uso di un terminale | Montacarichi a posto, più un contenuto la prima volta | `SEARCH` | 2 secondi | Come la ricerca |
| Montacarichi | Cambiare piano nella stanza | Frecce su e giù | 4 caselle al secondo | Le frecce compaiono solo quando ci si è sopra |

**Doppia capriola.** Un tocco fa il salto di oggi, con un giro. Un secondo tocco in volo fa un altro giro e aggiunge una casella d'altezza. È una proposta: così i due gesti insieme, salto doppio e aggancio, valgono **un piano**, e nessuno dei due rende inutile l'altro. Il disegno sarà originale.

**Restare sospesi.** Nessun limite di durata: il tempo della partita corre già. Da sospeso Zero non è visto e i robot, che restano sul loro piano, non lo toccano. Dopo essersi lasciato cadere non si riaggancia allo stesso bordo finché non tocca terra.

**Che cosa cambia nelle 6 stanze di adesso.** Conti fatti sulle piante, da confermare con il test automatico quando ci sarà il codice:

| Con questo movimento | Nuove strade |
| --- | --- |
| Solo doppia capriola | Nessuna: non ci sono gradini da 3 caselle, né vuoti di 4 o 5 sullo stesso piano |
| Doppia capriola e aggancio a un bordo alto un piano | 32 bordi in tutto, da 3 a 8 per stanza |

Le piante non vanno modificate. I robot si saltano già oggi, quindi per loro non cambia nulla. I montacarichi conteranno un po' meno: è la [scelta aperta 23](01-decisioni.md#scelte-aperte).

La posizione accovacciata e la discesa nei condotti restano dopo l'MVP ([scelta aperta 9](01-decisioni.md#scelte-aperte)).

## 2. Energia

**Deciso il 23 dicembre 2026:** una sola **batteria** per tutti gli strumenti, divisa in tacche. I valori sono di partenza.

| Regola | Valore di partenza |
| --- | --- |
| Capienza | 6 tacche |
| All'inizio della partita | 4 tacche |
| Batteria trovata in un mobile | 2 tacche |
| Ricarica con il passare del tempo | Nessuna: aspettare fermi non deve convenire |
| Dopo una cattura | Resta quella che c'era |
| Batteria piena | La batteria trovata resta nel mobile, segnata sulla mappa |

Perché una sola: è un numero solo da guardare, e usare l'EMP adesso significa avere meno Decoy dopo. La scelta diventa parte del rompicapo.

Scartate le cariche separate per ogni strumento, che danno 5 numeri da seguire, e la ricarica a tempo, che spinge ad aspettare.

## 3. Come si trovano gli strumenti

**Deciso:** la pistola EMP c'è dall'inizio. Gli altri tre strumenti si trovano uno per livello, in un terminale: **Scanner** nel 2, **Decoy** nel 3, **Override** nel 4. Poi restano ([progressione](15-livelli-e-progressione.md#6-quando-si-perde)).

**Proposta** per i contenuti. Ogni terminale rimette sempre a posto i montacarichi e ferma i robot, e [sbloccandoli tutti](08-stanze-mappa-e-robot.md#8-lagente-rivale-nelle-stanze) si ottiene un pezzo del cifrario. La prima volta che si usa dà anche una di queste cose:

| Contenuto | Livello 1, 12 terminali | Livelli 2-4, 3 per stanza |
| --- | --- | --- |
| Strumento | Nessuno | 1 |
| Mappa | 2 | 2 |
| Batteria, 2 tacche | 4 | 2 |
| Solo montacarichi e robot | 6 | Gli altri |

Ogni strumento trovato si presenta con una sola frase e un'immagine, mentre il tempo è fermo.

## 4. Gli strumenti

| Strumento | In una frase | Costo | Durata | Agisce su |
| --- | --- | --- | --- | --- |
| **Pistola EMP**, personale | Spegne un robot da lontano | 1 | 5 s | Il primo robot davanti, sullo stesso piano |
| **Scanner** | Dice dove vale la pena andare | 1 | 8 s | Mobili e robot della stanza |
| **Decoy** | Sposta i robot dove vuoi tu | 1 | 6 s | I robot di una piattaforma |
| **Override** | Rende innocuo un robot o richiama un montacarichi | 1 | 10 s | Un solo bersaglio |

Non c'è tempo di ricarica: il limite è la batteria. Lo stesso strumento non si può riattivare finché il suo effetto è in corso; con la pistola si può invece spegnere un secondo robot.

### 4.1 Pistola EMP

- **Serve a:** fermare un robot che [insegue](08-stanze-mappa-e-robot.md#6-robot) e cercare in un punto sorvegliato.
- **Effetto:** l'impulso parte in orizzontale nella direzione in cui guarda Zero, fino a 8 caselle, e si ferma al primo robot o muro. Il robot si spegne per 5 secondi e si può attraversare. Un raggio colpito si spegne allo stesso modo.
- **Limiti:** ogni colpo costa una tacca, anche se va a vuoto. Non si spara da sospesi. Il robot lampeggia nell'ultimo secondo.
- **Nessuna violenza:** agisce solo sulle macchine e non ha effetto sulle persone.
- **Cosa cambia:** prima l'EMP era un impulso che spegneva tutta la stanza e costava 2 tacche. Fermare tutti i robot insieme resta compito del **terminale**.

### 4.2 Scanner

- **Serve a:** risparmiare tempo prima di muoversi.
- **Effetto:** per 8 secondi si vedono quali mobili contengono qualcosa, senza dire cosa, il percorso di ogni robot e il momento del prossimo raggio.
- **Limiti:** non ferma nulla e vale solo per la stanza in cui ci si trova.
- **Esempio:** in *Deposito microfilm* evita di prendere tre montacarichi per arrivare a un mobile vuoto.

I mobili già cercati restano segnati sempre, anche senza Scanner.

### 4.3 Decoy

- **Serve a:** liberare un tratto di piattaforma.
- **Effetto:** si lancia in avanti fino a 5 caselle e cade sulla prima piattaforma che incontra. Per 6 secondi i robot di quella piattaforma lo raggiungono e ci restano accanto.
- **Limiti:** i robot delle altre piattaforme non lo sentono. Se finisce nel vuoto è perso.
- **Esempio:** in *Centrale elettrica*, nel lungo corridoio in basso, si lancia da una parte e si passa dall'altra.

### 4.4 Override

- **Serve a:** togliere di mezzo un robot preciso, o recuperare un montacarichi lontano.
- **Effetto sul robot:** si usa alle sue spalle, entro 4 caselle. Il robot si gira, riparte dalla parte opposta e per 10 secondi non cattura.
- **Effetto sul montacarichi:** se accanto non c'è un robot adatto, richiama al proprio piano il montacarichi più vicino, se ha una fermata lì.
- **Limiti:** un bersaglio alla volta; il bersaglio si illumina prima dell'uso, così non ci sono sorprese.
- **Esempio:** in *Archivio verticale* richiama il montacarichi rimasto in alto, invece di fare il giro dai gradini.

Se il robot riparte verso l'agente non è un problema: durante l'effetto è innocuo.



## 5. Comandi

| Pulsante | Dove | Cosa fa |
| --- | --- | --- |
| `<` `>` | In basso a sinistra | Corsa |
| `JUMP` | In basso a destra | Salto |
| `SEARCH` | In basso a destra | Mobili e terminali; è spento quando non c'è nulla da usare |
| Strumento | In basso a destra | **Tocco:** usa lo strumento scelto. **Pressione lunga:** apre la scelta tra quelli trovati, con il tempo fermo |
| Su e giù | Con il tocco o il joystick | Montacarichi; da sospesi, salire o lasciarsi cadere |

- Il pulsante dello strumento mostra la sua icona e le tacche di batteria. Se non bastano, è spento e non parte.
- Con un solo strumento la pressione lunga non fa nulla: la scelta compare quando se ne trova un secondo.
- Se si tiene premuto il pulsante, lo strumento non parte: scatta solo quando si alza il dito dopo un tocco breve.
- Con il gamepad: croce per muoversi, quattro tasti per salto, ricerca, strumento e strumento successivo.

## 6. Combinazioni

Si usa uno strumento alla volta, ma gli effetti si sommano. Per Zero le coppie sono 6.

| Coppia | Cosa permette | Costo |
| --- | --- | --- |
| EMP + Scanner | Prima si vede quale mobile è pieno, poi si spegne il robot che lo sorveglia | 2 |
| EMP + Decoy | Si radunano i robot in un angolo; quello che resta si spegne | 2 |
| EMP + Override | Con due robot sulla stessa piattaforma, uno si spegne e l'altro si rende innocuo | 2 |
| Scanner + Decoy | Si vede il percorso dei robot e si lancia il Decoy nel punto migliore | 2 |
| Scanner + Override | Si sceglie il robot che sorveglia l'unico mobile pieno e lo si rende innocuo | 2 |
| Decoy + Override | Si attira il robot di spalle, poi si usa l'Override | 2 |

Il secondo agente ne ha altrettante, con il proprio strumento personale. Poiché gli strumenti arrivano in ordine fisso, ogni livello può avere stanze pensate per quelli già disponibili.

## 7. Nessuno strumento è obbligatorio

Regole per disegnare ogni stanza:

1. ogni mobile, terminale e uscita si raggiunge con i soli movimenti;
2. dove passa un robot c'è spazio per saltarlo;
3. ogni mobile sulla piattaforma di un robot si può cercare senza essere visti, anche in due volte: il progresso resta;
4. un raggio lascia sempre un intervallo per passare;
5. nessun frammento sta dietro uno strumento.

**Controllo sulle [stanze dell'MVP](13-stanze-dell-mvp.md), senza strumenti:**

| Verifica | Esito |
| --- | --- |
| Mobili, terminali e uscite raggiungibili da entrambi gli ingressi | Sì, in tutte e 7 le stanze |
| Spazio per saltare ogni robot | Sì, per tutti e 16, compreso quello della sala finale |
| Tempo libero vicino ai mobili sorvegliati, con robot a 2,5 caselle al secondo | Da 3,6 a 7,6 secondi, contro i 3 di una ricerca |

Per rispettare la regola 3 è stato spostato un mobile in *Archivio verticale*, che lasciava solo 2,8 secondi.

**Con l'inseguimento i conti cambiano.** I tempi della tabella valgono per il contatto. Per non essere **visti**, con uno sguardo di 5 caselle, il tempo libero più lungo va da 2,5 a 6,5 secondi. Cinque mobili sorvegliati su undici restano a 2,5, sotto i 3 di una ricerca: uno in *Archivio verticale*, uno in *Telescriventi*, uno in *Centrale elettrica*, due in *Sala cartografica*. Restano completabili, perché la ricerca si riprende da dove era arrivata, ma chiedono due passaggi, la pistola o il terminale.

Il calcolo conta un robot alla volta. La difficoltà reale si scopre solo giocando.

## 8. Quando arriva cosa

| Versione | Movimenti | Strumenti |
| --- | --- | --- |
| Fase 2 | Corsa, salto, aggancio | Nessuno |
| Fase 5, MVP | Tutti quelli del punto 1, arrampicata compresa | Pistola EMP, insieme all'inseguimento dei robot |
| Fase 7 | Secondo agente | Scanner, Decoy, Override |

Se nelle prove uno strumento non cambia il modo di affrontare le stanze, si toglie ([regola 5](04-vecchio-e-nuovo-gioco.md#15-seguiti-e-riedizioni-gli-errori-da-non-ripetere)).

## 9. Da provare

- La corsa a 6 caselle al secondo è controllabile con il touch?
- Tre secondi di ricerca creano tensione o noia?
- La pistola a una tacca viene usata sempre, o si tiene da parte?
- Un bordo a 4 caselle rende inutili i montacarichi?
- La pressione lunga per cambiare strumento è comoda durante la fuga?
- Con quante tacche si finisce in media una partita?
