# Stanze, mappa e robot

*Scritto il 23 dicembre 2026.*

## 1. Stanze fisse o generate

Il documento base prevede la **generazione procedurale o casuale** della mappa e della posizione di mobili e frammenti. Si può intendere in due modi.

| | A. Piante decise prima, contenuti casuali | B. Stanze generate dal codice |
| --- | --- | --- |
| Varietà | Buona: cambiano mappa, robot e contenuti | Massima |
| Qualità | Ogni stanza è un puzzle pensato | Rischio di stanze anonime |
| Risolvibilità | Facile da garantire | Serve un controllo complesso |
| Lavoro | Disegnare le stanze | Scrivere e bilanciare il generatore |

**Consigliata: A.** È anche il modo in cui funzionava il gioco del 1984 ([analisi](04-vecchio-e-nuovo-gioco.md#13-cosa-cambiava-a-ogni-partita)).

| Elemento | Fisso | Casuale a ogni partita |
| --- | --- | --- |
| Pianta, piattaforme e mobili | Sì | No |
| Numero e partenza dei robot | Sì | No |
| Posizione della stanza nel bunker | No | Sì |
| Comportamento dei robot | No | Sì, da una lista ammessa per quella stanza |
| Contenuto dei mobili | No | Sì |

Numero di stanze proposto: **6 nell'MVP**, poi 16-20.

## 2. Come è fatta una stanza

Il bunker è formato da stanze a schermata fissa collegate da ascensori. Le piante non richiedono di saper disegnare: sono griglie di caratteri in un file di testo.

```
#....................#
#..M......T.......M..#
#=======....=========#
#.........R..........#
#..M.............M...#
#=========A==========#
```

`#` parete, `=` piattaforma, `M` mobile, `T` terminale, `R` robot, `A` ascensore, `.` spazio vuoto. L'esempio serve solo a mostrare il formato.

**Proposta:** aggiungere le **piattaforme mobili** e il loro ripristino da un terminale. Nel vecchio gioco erano metà del puzzle di ogni stanza e nel documento base mancano.

## 3. Console mappa

Il documento base prevede una **console inferiore fissa**, ispirata allo schermo diviso di Impossible Mission:

- **colonna sinistra:** controlli dell'ascensore e selettore griglia/mappa;
- **centro:** mappa a griglia delle stanze, con *fog of war* iniziale e bordi in stile dossier;
- **colonna destra:** tasti rapidi, gadget e slot degli upgrade.

Il problema: anche i controlli touch stanno in basso, e su un telefono in orizzontale l'altezza è poca.

**Proposta:** la console compare solo in corridoi e ascensori e quando si usa un terminale mappa. Dentro la stanza restano la barra superiore e i controlli. Contenuto e disposizione della console non cambiano.

## 4. Terminali mappa

Violare un terminale mappa illumina i riquadri della griglia e rivela:

- le posizioni dei terminali USA (invisibilità parziale e pistola EMP);
- i frammenti mancanti del cifrario;
- l'accesso al livello finale con l'Agente X.

La griglia è uno stato immutabile in `:core`, `roomGrid`, letto direttamente dal disegno in `:app`. Stati previsti: *unvisited*, *visited*, *hasMapIntel*, *hasUpgradeTerminal*, *hasFinalAccess*. Una stanza può averne più di uno, per esempio visitata e con un terminale.

## 5. Robot

Robot cingolati con cono visivo, rosso nel documento base e giallo ambra nella [proposta attuale](09-grafica-interfaccia-e-audio.md#1-direzione-artistica). **Proposta:** un solo modello con quattro comportamenti.

| Comportamento | Cosa fa | Quando |
| --- | --- | --- |
| Pattuglia | Va avanti e indietro sulla sua piattaforma | MVP |
| Sentinella | Sta ferma e si gira a intervalli | Dopo l'MVP |
| Inseguitore | Se vede l'agente, accelera verso di lui | Dopo l'MVP |
| Raggio | Emette una scarica a intervalli regolari | Dopo l'MVP |

Da definire: cosa succede quando il cono visivo tocca l'agente. **Proposta:** nell'MVP il cono avvisa soltanto e il robot si ferma un istante; la cattura avviene al contatto.

## 6. Controllo di risolvibilità

Per ogni partita generata, dallo stesso seed nasce sempre la stessa partita. Prima di iniziare si verifica che:

1. ogni stanza sia raggiungibile dagli ascensori;
2. ogni mobile con un frammento sia raggiungibile dall'ingresso della stanza;
3. nessun frammento richieda uno strumento non ancora ottenibile;
4. i frammenti siano esattamente quelli del cifrario;
5. la stanza finale si apra solo a cifrario completo.

Con le piante fisse, il punto 2 si controlla una volta sola, in un test. Con la generazione completa va calcolato a ogni partita sul grafo di piattaforme e ascensori.
