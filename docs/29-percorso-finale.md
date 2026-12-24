# Il percorso finale

*Scritto il 24 dicembre 2026.* Come si chiude il livello 4. Sostituisce la vecchia sala finale con console.

*Qui non ci sono anticipazioni: ci sono le regole, non che cosa succede dopo.*

## 1. Come si gioca

1. Risolto il cifrario del livello 4 si entra nella prima di **tre stanze di fila**. Non si torna indietro.
2. Il cronometro del livello si ferma e ne parte uno di **2 minuti**, uguale per tutti.
3. Batteria piena, nessun bonus: contano solo precisione, velocità e bravura.
4. Il rivale si vede sempre, in una cabina di vetro. Va a una leva e accende una trappola.
5. Un errore costa **10 secondi** e si riparte dall'ultimo punto di ripresa, protetti per **2 secondi** mentre l'agente lampeggia. La pedana non è un riparo: poi bisogna muoversi. Dopo una scossa invece si resta sul posto.
6. In fondo si tiene premuto CERCA sul terminale per **4,5 secondi**. Se ci si interrompe, il lavoro fatto resta.
7. A tempo scaduto si può ritentare il solo percorso, tutte le volte che si vuole.

## 2. Due percorsi

| | Zero | Agente X |
| --- | --- | --- |
| Idea | Verticale: si sale | Orizzontale: vuoti larghi |
| Serve | Doppia capriola e aggrappo ai bordi | Scatto in aria |
| Con il solo salto normale | Non si arriva in fondo | Non si arriva in fondo |

I poteri consumano batteria. Chi la finisce torna a un **punto di ripresa**, la pedana con il fulmine, e si ricarica: non si resta mai bloccati, si perde tempo.

## 3. Le trappole del rivale

| Trappola | Avviso, 0,8 secondi | Che cosa fa | Come si evita |
| --- | --- | --- | --- |
| **Robot** | Una luce rossa sopra la testa | Si sveglia per 5 secondi | Si salta; Zero lo spegne con l'EMP, X gli sfugge da invisibile |
| **Botola** | Il pavimento lampeggia di rosso | Tre caselle si aprono per 2 secondi | Si salta o si aspetta |
| **Raggio** | Una linea rossa sottile | Attraversa il piano per un attimo | Si salta. Colpisce anche X invisibile: non mira nessuno |

- Si accende sul piano del giocatore, tra 1,5 e 9 caselle davanti a lui. Il raggio può arrivare anche da dietro, sempre annunciato.
- L'ordine cambia a ogni tentativo: non si impara a memoria.

| Stanza | Una trappola ogni | Insieme, al massimo |
| --- | --- | --- |
| 1 | 2,5 secondi | 1 |
| 2 | 2 secondi | 2 |
| 3 | 1,6 secondi | 2 |

### I [pericoli elettrici](28-elettricita.md)

| Stanza | Trappole elettriche | Robot elettrificati |
| --- | --- | --- |
| 1 | 1 | nessuno |
| 2 | 2 | 1 |
| 3 | 2 | 1 |

- **Trappole:** sempre accese, lunghe una casella e sempre visibili. Si superano solo saltando o con lo scatto.
- **Robot:** prende il posto di uno dei robot, quindi dorme finché il rivale non lo sveglia. Poi si illumina prima di scaricare.
- **Una scossa costa 10 secondi**, come ogni errore del percorso, e non 15 come nelle altre stanze.

## 4. Le piante

Legenda, in più rispetto alle [altre stanze](13-stanze-dell-mvp.md): `V` cabina del rivale, `|` vetro, `o` botola, `<` e `>` bocca del raggio con la direzione, `P` punto di ripresa, `X` terminale finale. `Z` trappola elettrica, `F` robot elettrificato. I robot `R`, `S` e `F` partono spenti.

### 1. Corridoio blindato

**Zero**

```
################################
#..............................#
#..........|........|..........#
#..........|........|..........#
#..........|...V....|..........#
#..........==========..........#
#..............................#
#..............................D
#>......P.R.......=.........S..D
#......=====ooo=======ooo======#
#..............................#
#..............................#
#.....Z..S...=.......R.P......<#
#=ooo===========ooo======......#
#..............................#
D..............................#
DP.................R...........#
#======...====ooo====...=======#
```

**Agente X**

```
################################
#..............................#
#..........|........|..........#
#..........|........|..........#
#..........|...V....|..........#
#..........==========..........#
#..............................#
#..............................D
#>..........P.R.............S..D
#...........=====.....==ooo====#
#..............................#
#.......==.....................#
#.......==.....R........P.....<#
#......====ooo===.....====.....#
#..............................#
D...........................==.#
DP...........Z.......S......==.#
#=====.....====....====ooo=====#
```

### 2. Pozzo dei cavi

**Zero**

```
################################
#..............................#
#..............................#
#..............................D
#>.......P........F.........S..D
#.......=====ooo=====ooo=======#
#.........................|....#
#.........................|....#
#>...............Z..P.....|.V..#
#....=======....======....=====#
#..............................#
#..............................#
#.......................P......#
#......................====....#
#..............................#
D..............................#
DP..........Z...............S.<#
#=====.....====.....===ooo=====#
```

**Agente X**

```
################################
#..............................#
#..............................#
#..............................D
#>........P.F.......Z.......S..D
#........=====......===ooo=====#
#.........................|....#
#....==...................|.V..#
#.........................=====#
#.==...........................#
#.==..P............R.P........<#
#=======......=ooo=====........#
#..............................#
#........................==....#
#..............................#
D...........................==.#
DP..........Z........S......==.#
#====......===......====ooo====#
```

### 3. Sala operativa

**Zero**

```
################################
#...|..........................#
#...|..........................#
#...|..........................#
#.V.|.X.......S......R.P......<#
#=========ooo=====ooo====......#
#..............................#
#..............................#
#>......P.F.......=.......Z.S..#
#......=====ooo=======ooo======#
#..............................#
#..............................#
#..R.Z......=........S.P......<#
#=====ooo=======ooo======......#
#..............................#
D..............................D
DP...............R............<D
#==...======ooo=====...========#
```

**Agente X**

```
################################
#...|..........................#
#...|..........................#
#...|..........................#
#.V.|.X......S........R.P.....<#
#=======ooo====.....======.....#
#..............................#
#...........................==.#
#>.....P.F.......Z.......S..==.#
#.....=====.....===ooo=========#
#..............................#
#.==...........................#
#.==.................S..P.....<#
#======.....===ooo========.....#
#..............................#
D...........................==.D
DP........Z.......R.........==.D
#===.....====ooo====...========#
```

## 5. Che cosa è stato misurato

| | Zero | Agente X |
| --- | --- | --- |
| Tempo minimo, stanze vuote e senza terminale | 45,5 s | 36,8 s |
| Giocatore automatico, con le trappole e senza errori | circa 54 s | circa 48 s |
| Margine sui 2 minuti | circa 66 s, 6 errori | circa 72 s, 7 errori |

Il giocatore automatico prova molte strade e sceglie la migliore: una persona ci mette di più. Un altro, che corre senza guardare le trappole, perde sempre. **Non misurato:** quanto è difficile per una persona. Se è facile si scende verso 90 secondi: è un solo numero, `RUN_SECONDS`.

Controlli automatici, con i movimenti veri di entrambi gli agenti:

- si arriva in fondo con i poteri, e non senza;
- senza batteria si può sempre tornare a un punto di ripresa, o si cade;
- con le trappole accese si può vincere senza errori e con molto tempo di scarto;
- a parità di partita l'ordine delle trappole è lo stesso.

## 6. Il codice

| File | Cosa fa |
| --- | --- |
| `Trap` in `:core` | Le trappole: quali si possono accendere, quando avvisano, quando scattano |
| `FinalRun` in `:core` | Cronometro, punti di ripresa, rivale, passaggio tra le stanze |
| `Tuning` in `:core` | Tutti i numeri di questo documento |
| `rooms.json` in `:data` | `zeroRun` e `xRun`, le stanze dei due agenti |
| `RunPainter` in `:ui` | Cabina, leve, botole, raggi, pedane |

La chiave della partita salvata è cambiata: le partite a metà non si riprendono, record e livelli finiti restano.

## 7. Da provare

- Due minuti sono pochi o troppi?
- Gli avvisi da 0,8 secondi bastano per reagire?
- Si capisce che la pedana ricarica e che da lì si riparte?
