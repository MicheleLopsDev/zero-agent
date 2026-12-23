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

Numero di stanze proposto: **6 nell'MVP**, più la stanza finale, poi 16-20.

## 2. Percorso casuale

**Deciso:** a ogni partita cambia la strada da fare nel bunker. **Proposta** per realizzarlo in modo semplice:

1. il bunker è una griglia di piani e colonne, e tra le colonne corrono i **pozzi degli ascensori**;
2. le stanze, compresa quella finale, si mescolano e si assegnano alle caselle;
3. ogni pozzo serve solo alcuni piani, scelti a caso, ma ogni casella con una stanza si affaccia su un pozzo che ferma al suo piano;
4. due pozzi vicini hanno sempre almeno un piano in comune, con un corridoio che li unisce;
5. la partenza è in un ascensore, mai dentro una stanza.

Le regole 3 e 4 rendono ogni stanza raggiungibile **per costruzione**: non servono tentativi a vuoto né un generatore complesso.

Una stanza può quindi capitare a destra o a sinistra di un pozzo. **Proposta:** ogni pianta prevede un ingresso per lato e si usa quello rivolto verso l'ascensore.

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

- le posizioni dei terminali USA (invisibilità parziale e pistola EMP);
- i frammenti mancanti del cifrario;
- l'accesso al livello finale con l'Agente X.

La griglia è uno stato immutabile in `:core`, `roomGrid`, letto direttamente dal disegno in `:app`. Stati previsti: *unvisited*, *visited*, *hasMapIntel*, *hasUpgradeTerminal*, *hasFinalAccess*. Una stanza può averne più di uno, per esempio visitata e con un terminale.

## 6. Robot

Robot cingolati con cono visivo, rosso nel documento base e giallo ambra nella [proposta attuale](09-grafica-interfaccia-e-audio.md#1-direzione-artistica). **Proposta:** un solo modello con quattro comportamenti.

| Comportamento | Cosa fa | Quando |
| --- | --- | --- |
| Pattuglia | Va avanti e indietro sulla sua piattaforma | MVP |
| Sentinella | Sta ferma e si gira a intervalli | Dopo l'MVP |
| Inseguitore | Se vede l'agente, accelera verso di lui | Dopo l'MVP |
| Raggio | Emette una scarica a intervalli regolari | Dopo l'MVP |

Da definire: cosa succede quando il cono visivo tocca l'agente. **Proposta:** nell'MVP il cono avvisa soltanto e il robot si ferma un istante; la cattura avviene al contatto.

## 7. Controllo di risolvibilità

Percorso e contenuti nascono da un numero, il *seed*: dallo stesso seed nasce sempre la stessa partita. Prima di iniziare si verifica che:

1. ogni stanza, compresa quella finale, sia raggiungibile dalla partenza con ascensori e corridoi;
2. ogni mobile con un frammento sia raggiungibile dall'ingresso della stanza;
3. nessun frammento richieda uno strumento non ancora ottenibile;
4. i frammenti siano esattamente quelli del cifrario;
5. la stanza finale si apra solo a cifrario completo.

Con le piante fisse, il punto 2 si controlla una volta sola, in un test, partendo da ciascuno dei due ingressi. Il punto 1 è una semplice visita della griglia, eseguita a ogni nuova partita. Un test automatico prova anche molti seed diversi; se un controllo fallisce durante il gioco, si passa al seed successivo.
