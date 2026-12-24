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
| 3 | 5 | [Raggi ed Esca](23-stanze-del-livello-3.md) |
| 4 | 6 | [Passe-partout e combinazioni](24-stanze-del-livello-4.md) |

- **Nel livello si visitano tutte le sue stanze**: posizione e contenuti cambiano a ogni tentativo. È superata l'estrazione di 12 stanze per partita.
- **Nessuna stanza è impossibile senza uno strumento da trovare.**
- **Stesse stanze per i due agenti** (deciso). Dove serve ci sono due strade: bordi da scalare per Zero e un passaggio diverso per l'altro. Disegnarle doppie costerebbe quasi il doppio.
- **Il livello 1 non cambia**, perché si gioca solo con Zero.

Le piante ci sono tutte, una sala finale per ogni livello.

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

- le posizioni dei terminali USA (invisibilità parziale e pistola EMP nel documento base; ora tutti gli [strumenti da trovare](14-abilita-e-strumenti.md#3-come-si-trovano-i-bonus));
- i frammenti mancanti del cifrario;
- l'accesso alla sala trasmissioni.

La griglia è uno stato immutabile in `:core`, `roomGrid`, letto direttamente dal disegno in `:app`. Stati previsti: *unvisited*, *visited*, *hasMapIntel*, *hasUpgradeTerminal*, *hasFinalAccess*. Una stanza può averne più di uno, per esempio visitata e con un terminale.

## 6. Robot

Robot cingolati con cono visivo, rosso nel documento base e giallo ambra nella [proposta attuale](09-grafica-interfaccia-e-audio.md#1-direzione-artistica). **Proposta:** un solo modello con quattro comportamenti.

| Comportamento | Cosa fa | Quando |
| --- | --- | --- |
| Ronda | Va avanti e indietro su [tutto il pavimento](31-robot-e-pedane.md#3-il-pavimento-dei-robot), pedane comprese | Già nel prototipo |
| **Inseguimento** | Se vede l'agente lo insegue, più veloce che in ronda | Già nel prototipo |
| [Sentinella](22-stanze-del-livello-2.md#2-la-sentinella) | Sta ferma e si gira a intervalli | Livello 2, già nel prototipo |
| [Raggio](23-stanze-del-livello-3.md#2-il-robot-con-il-raggio) | Cammina, si ferma ed emette una scarica, a intervalli regolari. Non insegue | Livello 3, già nel prototipo |

### Quando un robot ti vede

**Deciso dal maintainer il 23 dicembre 2026:** i robot inseguono chi vedono, restando sul loro piano, e inseguendo vanno più veloci. Con Zero si spara o si scappa.

Regole **già nel prototipo**, con valori da provare giocando:

| Domanda | Regola |
| --- | --- |
| Quando ti vede | Se sei davanti a lui, entro 5 caselle, sul pavimento che può raggiungere, pedane ferme comprese. Da sospesi non si è visti |
| Come avvisa | Si ferma mezzo secondo e la luce diventa rossa. Poi parte |
| Quanto corre | 4,5 caselle al secondo: più della ronda, 2,5, meno dell'agente, 6 |
| Dove arriva | Fino alla fine del pavimento, pedane allineate comprese. Non cade mai |
| Quando smette | Arriva dove ti ha visto, ti [cerca lì intorno](31-robot-e-pedane.md#2-quando-un-robot-ti-perde-di-vista) per 5 secondi, poi torna in ronda |
| Quanto costa | **Essere visti non costa tempo.** Costa solo il contatto, 1 minuto come sempre |

**Nessuna doppia punizione.** L'allarme che toglie 30 secondi scatta aprendo certi mobili e non fa partire i robot. Entrando in una stanza, anche dopo una cattura, i robot sono tutti in ronda e non inseguono per 2 secondi.

È arrivato **insieme alla pistola EMP**: da solo avrebbe reso troppo difficili le stanze attuali ([conti](14-abilita-e-strumenti.md#7-nessun-bonus-è-obbligatorio)).

## 7. Controllo di risolvibilità

Percorso e contenuti nascono da un numero, il *seed*: dallo stesso seed nasce sempre la stessa partita. Prima di iniziare si verifica che:

1. ogni stanza, compresa quella finale, sia raggiungibile dalla partenza con ascensori e corridoi;
2. ogni terminale e ogni mobile sia raggiungibile dall'ingresso della stanza;
3. nessun terminale richieda un bonus;
4. le stanze del livello diano in tutto i 12 frammenti del cifrario, e i mobili **almeno i bonus di tempo garantiti**;
5. la stanza finale si apra solo a cifrario completo.

Con le piante fisse, i punti 2 e 3 si controllano una volta sola, in un test, partendo da ciascuno dei due ingressi e senza usare strumenti. **Dal livello 2 il controllo si ripete per ognuno dei due agenti**: ciascuno sa fare cose che l'altro non sa fare. Il punto 1 è una semplice visita della griglia, eseguita a ogni nuova partita. Un test automatico prova anche molti seed diversi; se un controllo fallisce durante il gioco, si passa al seed successivo.

## 8. L'agente rivale nelle stanze

**Deciso dal maintainer il 23 dicembre 2026:**

- il rivale è l'agente con cui non si sta giocando;
- arriva **dopo un certo tempo passato in una stanza** e richiude i terminali;
- per finire una stanza e ottenere un pezzo del cifrario bisogna **sbloccare tutti i terminali**.

Regole **già nel [prototipo](20-prototipo.md)**. Tempi e quantità sono una proposta, da provare giocando: stanno in `Tuning.kt`.

| Domanda | Regola |
| --- | --- |
| A cosa serve sbloccare un terminale | Rimette a posto i montacarichi e ferma i robot della stanza per 20 secondi. Da fermi non catturano; negli ultimi 3 secondi la loro luce lampeggia |
| Quando si finisce la stanza | Quando tutti i terminali sono sbloccati **nello stesso momento**. Il pezzo è preso e non si perde più; il rivale se ne va e non torna |
| Quando arriva il rivale | Dopo 90 secondi passati in quella stanza, contando tutte le visite, e mai prima di 5 secondi da uno sblocco. Mai nella prima stanza del livello 1 |
| Se nessun terminale è ancora sbloccato | Aspetta, e compare appena se ne sblocca uno |
| Come si annuncia | Un avviso 10 secondi prima; poi una porta di servizio che lampeggia in rosso per 2 secondi |
| Che cosa fa | Entra sullo stesso piano dell'ultimo terminale sbloccato, dal lato più lontano, corre a richiuderlo in 2 secondi ed esce da dove è venuto |
| Se ci riesce | I robot ripartono subito. Quel terminale si riapre in 4 secondi invece di 2. Il rivale può tornare dopo 30 secondi |
| Come si ferma | Restando davanti al terminale: aspetta 5 secondi e se ne va. Nessuna violenza |
| Se tocca il giocatore | Niente: si passano accanto, senza cattura né tempo perso |

**La stanza resta sempre completabile.** Il rivale non tocca mobili, pezzi presi, montacarichi o porte, e tra una visita e l'altra lascia 30 secondi.

**Perché aspetta il primo terminale.** Altrimenti basterebbe cercare con calma nei mobili e sbloccare i terminali uno dopo l'altro alla fine: il rivale non farebbe mai in tempo a disturbare. Così conviene davvero sbrigarsi prima dei 90 secondi.

**Perché una porta di servizio.** Farlo arrivare dall'ascensore richiederebbe un percorso di salti e montacarichi, diverso in ogni stanza. Così corre sempre in piano.

### Quanti terminali

Con un solo terminale "sbloccarli tutti" non è una sfida. **Proposta: 2 per stanza nel livello 1, 2 o 3 nel [livello 2](22-stanze-del-livello-2.md).**

| Stanza | Terminale aggiunto |
| --- | --- |
| Protocollo | Sul piano di mezzo, a destra, senza robot |
| Archivio verticale | Sul ponte in alto, con un robot |
| Telescriventi | In alto a sinistra, con un robot |
| Sala cartografica | In alto a destra, senza robot |
| Centrale elettrica, Deposito microfilm | Nessuno, ne avevano già 2 |

Muri e piattaforme non sono cambiati. I test controllano che ogni terminale si raggiunga anche con il solo salto normale, e che il rivale abbia spazio per correre.

### Quanti pezzi per stanza

**Deciso:** i pezzi del cifrario arrivano dai terminali, non dai mobili. Una stanza finita ne dà **uno per ogni terminale**, tutti insieme: le sei del livello 1, con 2 terminali, danno i 12 previsti e il cifrario non cambia. I mobili contengono [bonus](18-bilanciamento.md#3-cosa-cè-nei-mobili).
