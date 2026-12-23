# Stanze, mappa e robot

*Scritto il 23 dicembre 2026.*

## 1. Stanze fisse, contenuti casuali

Il documento base prevede la **generazione procedurale o casuale** della mappa e della posizione di mobili e frammenti. **Deciso dal maintainer il 23 dicembre 2026:** le piante delle stanze si disegnano prima; il contenuto e il percorso nel bunker cambiano a ogni partita. È anche il modo in cui funzionava il gioco del 1984 ([analisi](04-vecchio-e-nuovo-gioco.md#13-cosa-cambiava-a-ogni-partita)).

| Elemento | Fisso | Casuale a ogni partita |
| --- | --- | --- |
| Pianta, piattaforme e mobili | Sì | No |
| Numero e partenza dei robot | Sì | No |
| Posizione della stanza nel bunker | No | Sì |
| Ascensori e corridoi tra le stanze | No | Sì |
| Contenuto dei mobili | No | Sì |
| Comportamento dei robot | No | Sì, da una lista ammessa per quella stanza. Nell'MVP c'è solo la pattuglia |

Il confronto da cui nasce la scelta:

| | Piante decise prima (scelta) | Stanze generate dal codice (scartata) |
| --- | --- | --- |
| Varietà | Buona: cambiano percorso, robot e contenuti | Massima |
| Qualità | Ogni stanza è un puzzle pensato | Rischio di stanze anonime |
| Risolvibilità | Facile da garantire | Serve un controllo complesso |
| Lavoro | Disegnare le stanze | Scrivere e bilanciare il generatore |

### Quante stanze

**Deciso dal maintainer il 23 dicembre 2026:** il gioco completo avrà circa **22 stanze**, comprese le 6 dell'MVP. La stanza finale è in più.

**Deciso:** divise nei [4 livelli](15-livelli-e-progressione.md), ognuno con le proprie.

| Livello | Stanze | A cosa servono |
| --- | --- | --- |
| 1 | Le 6 dell'MVP | Imparare movimenti, robot, terminali e pistola EMP |
| 2 | 5 | Due percorsi, uno per agente; imparare lo Scanner |
| 3 | 5 | Raggi e Decoy |
| 4 | 6 | Override e combinazioni |

- **Nel livello si visitano tutte le sue stanze**: posizione e contenuti cambiano a ogni tentativo. È superata l'estrazione di 12 stanze per partita.
- **Nessuna stanza è impossibile senza uno strumento da trovare.**
- **Stesse stanze per i due agenti** (deciso). Dove serve ci sono due strade: bordi da scalare per Zero e un passaggio diverso per l'altro. Disegnarle doppie costerebbe quasi il doppio.
- **Il livello 1 non cambia**, perché si gioca solo con Zero.

Le 16 stanze che mancano si disegnano nella fase 7, quando salti e robot funzionano bene sul telefono.

## 2. Percorso casuale

**Deciso:** a ogni partita cambia la posizione delle stanze, e tutte si raggiungono dall'ascensore, dove si vede la mappa.

**Come funziona nel [prototipo](20-prototipo.md):** un solo pozzo, con una stanza per lato a ogni piano.

1. 7 stanze in 4 piani: una delle 8 caselle resta roccia piena.
2. Le stanze si mescolano a ogni partita, compresa quella finale.
3. In ascensore si tocca una stanza sulla mappa: la cabina ci va e si entra dalla porta rivolta verso il pozzo. Si esce solo da quella.
4. Le stanze mai viste sono un punto di domanda; le altre mostrano il nome e quanti mobili sono già stati cercati. La stanza finale si riconosce sempre, *Sigillata* finché mancano frammenti.

Ogni stanza è quindi raggiungibile **per costruzione**, senza controlli né corridoi.

**Proposta per il gioco completo**, da valutare solo se con 12 stanze un pozzo unico risulta povero:

1. il bunker è una griglia di piani e colonne, e tra le colonne corrono i **pozzi degli ascensori**;
2. le stanze della partita, compresa quella finale, si mescolano e si assegnano alle caselle;
3. ogni pozzo serve solo alcuni piani, scelti a caso, ma ogni casella con una stanza si affaccia su un pozzo che ferma al suo piano;
4. due pozzi vicini hanno sempre almeno un piano in comune, con un corridoio che li unisce;
5. la partenza è in un ascensore, mai dentro una stanza.

Anche così le regole 3 e 4 rendono ogni stanza raggiungibile per costruzione.

Una stanza può capitare a destra o a sinistra di un pozzo: per questo ogni pianta ha un ingresso per lato e si usa quello rivolto verso l'ascensore.

## 3. Come è fatta una stanza

Il bunker è formato da stanze a schermata fissa collegate da ascensori. Le piante non richiedono di saper disegnare: sono griglie di caratteri in un file di testo.

```
#....................#
#..M......T.......M..#
#=======....=========#
#.........R..........#
#..M.............M...#
#=========A==========#
```

`#` parete, `=` piattaforma, `M` mobile, `T` terminale, `R` robot, `A` ascensore, `.` spazio vuoto. L'esempio serve solo a mostrare il formato; le piante vere, con ingressi e montacarichi, sono in [Stanze dell'MVP](13-stanze-dell-mvp.md).

**Proposta:** aggiungere le **piattaforme mobili** e il loro ripristino da un terminale. Nel vecchio gioco erano metà del puzzle di ogni stanza e nel documento base mancano.

## 4. Console mappa

Il documento base prevede una **console inferiore fissa**, ispirata allo schermo diviso di Impossible Mission:

- **colonna sinistra:** controlli dell'ascensore e selettore griglia/mappa;
- **centro:** mappa a griglia delle stanze, con *fog of war* iniziale e bordi in stile dossier. Con il percorso casuale diventa utile a ogni partita;
- **colonna destra:** tasti rapidi, gadget e slot degli upgrade.

Il problema: anche i controlli touch stanno in basso, e su un telefono in orizzontale l'altezza è poca.

**Deciso il 23 dicembre 2026:** la console compare solo in corridoi e ascensori e quando si usa un terminale mappa. Dentro la stanza restano la barra superiore e i controlli. Contenuto e disposizione della console non cambiano.

## 5. Terminali mappa

Violare un terminale mappa illumina i riquadri della griglia e rivela:

- le posizioni dei terminali USA (invisibilità parziale e pistola EMP nel documento base; ora tutti gli [strumenti da trovare](14-abilita-e-strumenti.md#3-come-si-trovano-gli-strumenti));
- i frammenti mancanti del cifrario;
- l'accesso alla sala trasmissioni.

La griglia è uno stato immutabile in `:core`, `roomGrid`, letto direttamente dal disegno in `:app`. Stati previsti: *unvisited*, *visited*, *hasMapIntel*, *hasUpgradeTerminal*, *hasFinalAccess*. Una stanza può averne più di uno, per esempio visitata e con un terminale.

## 6. Robot

Robot cingolati con cono visivo, rosso nel documento base e giallo ambra nella [proposta attuale](09-grafica-interfaccia-e-audio.md#1-direzione-artistica). **Proposta:** un solo modello con quattro comportamenti.

| Comportamento | Cosa fa | Quando |
| --- | --- | --- |
| Ronda | Va avanti e indietro sulla sua piattaforma | Già nel prototipo |
| **Inseguimento** | Se vede l'agente lo insegue, più veloce che in ronda | MVP, insieme alla pistola EMP |
| Sentinella | Sta ferma e si gira a intervalli | Livello 2 |
| Raggio | Emette una scarica a intervalli regolari | Livello 3 |

### Quando un robot ti vede

**Deciso dal maintainer il 23 dicembre 2026:** i robot inseguono chi vedono, restando sul loro piano, e inseguendo vanno più veloci. Con Zero si spara o si scappa.

**Proposta** per le regole:

| Domanda | Regola |
| --- | --- |
| Quando ti vede | Se sei davanti a lui, entro 5 caselle, sul suo tratto di piattaforma. Da sospesi non si è visti |
| Come avvisa | Si ferma mezzo secondo e la luce diventa rossa. Poi parte |
| Quanto corre | 4,5 caselle al secondo: più della ronda, 2,5, meno dell'agente, 6 |
| Dove arriva | Fino alla fine della sua piattaforma, mai oltre |
| Quando smette | Dopo 1,5 secondi senza vederti. Poi torna in ronda da dove si trova |
| Quanto costa | **Essere visti non costa tempo.** Costa solo il contatto, 1 minuto come sempre |

**Nessuna doppia punizione.** L'allarme che toglie 30 secondi scatta aprendo certi mobili e non fa partire i robot. Rientrando dopo una cattura, i robot sono tutti in ronda e non inseguono per 2 secondi.

Si realizza **insieme alla pistola EMP**: da solo renderebbe troppo difficili le stanze attuali ([conti](14-abilita-e-strumenti.md#7-nessuno-strumento-è-obbligatorio)).

## 7. Controllo di risolvibilità

Percorso e contenuti nascono da un numero, il *seed*: dallo stesso seed nasce sempre la stessa partita. Prima di iniziare si verifica che:

1. ogni stanza, compresa quella finale, sia raggiungibile dalla partenza con ascensori e corridoi;
2. ogni mobile con un frammento sia raggiungibile dall'ingresso della stanza;
3. nessun frammento richieda uno strumento: ogni mobile si raggiunge anche senza;
4. i frammenti siano esattamente i 12 del cifrario e stiano **tutti nelle stanze del livello**;
5. la stanza finale si apra solo a cifrario completo.

Con le piante fisse, i punti 2 e 3 si controllano una volta sola, in un test, partendo da ciascuno dei due ingressi e senza usare strumenti. **Dal livello 2 il controllo si ripete per ognuno dei due agenti**: ciascuno sa fare cose che l'altro non sa fare. Il punto 1 è una semplice visita della griglia, eseguita a ogni nuova partita. Un test automatico prova anche molti seed diversi; se un controllo fallisce durante il gioco, si passa al seed successivo.

## 8. L'Agente X nelle stanze

**Deciso dal maintainer il 23 dicembre 2026:** in alcune stanze può comparire l'Agente X, che corre a richiudere i terminali sbloccati da Zero.

Le regole precise sono una **proposta** dell'assistente, già nel [prototipo](20-prototipo.md) per poterle provare. I numeri stanno in `Tuning.kt`.

| Domanda | Regola |
| --- | --- |
| A cosa serve sbloccare un terminale | Rimette a posto i montacarichi e ferma i robot della stanza per 20 secondi. Da fermi non catturano; negli ultimi 3 secondi la loro luce lampeggia |
| Quando compare X | Dalla terza stanza visitata, una volta su due quando si sblocca un terminale. Mai due volte di fila nella stessa stanza |
| Come si annuncia | Un avviso in alto e una porta di servizio che lampeggia in rosso per 2 secondi |
| Che cosa fa | Entra sullo stesso piano del terminale, dal lato più lontano, corre a richiuderlo in 2 secondi ed esce da dove è venuta |
| Se ci riesce | I robot ripartono subito. Il terminale si può sbloccare di nuovo, ma servono 4 secondi invece di 2 |
| Come si ferma | Restando davanti al terminale: X aspetta 5 secondi e se ne va. Nessuna violenza |
| Se tocca Zero | Niente: si passano accanto, senza cattura né tempo perso |

**La partita resta sempre completabile.** X non tocca mobili, frammenti, montacarichi o porte, e un terminale richiuso si può sempre riaprire.

**Perché una porta di servizio.** Farla arrivare dall'ascensore avrebbe richiesto un percorso fatto di salti e montacarichi, diverso in ogni stanza. Così corre sempre in piano e la regola vale per qualunque stanza nuova.
