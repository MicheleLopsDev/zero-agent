# Stanze del livello 4

*Scritto il 24 dicembre 2026.* Le piante dell'ultimo livello e il Passe-partout. Tutto è **già nel prototipo**; stanze, nomi e numeri sono una **proposta** da provare giocando.

*Qui non ci sono anticipazioni: la trama completa si scopre giocando.*

## In breve

- Sei stanze nuove con **30 mobili** e **12 terminali**, più la sala finale. Con queste le **22 stanze** previste ci sono tutte.
- Le piante sono **originali**: non ricalcano stanze di Impossible Mission.
- **Nessun robot nuovo:** in ogni stanza ci sono insieme ronda, sentinella e raggio.
- Un bonus nuovo, il Passe-partout.
- Le stesse stanze valgono per Zero e per il secondo agente.

## 1. Che cosa cambia rispetto al livello 3

| | Livello 3 | Livello 4 |
| --- | --- | --- |
| Stanze, senza la finale | 5 | 6 |
| Terminali per stanza | 2, 2, 2, 3, 3 | 2 |
| Robot | 10 di ronda, 5 sentinelle e 5 con il raggio | 12 di ronda, 6 sentinelle e 6 con il raggio |
| Tempo iniziale | 8 minuti | 7 minuti ([perché](18-bilanciamento.md#10-le-misure-sulle-stanze-vere)) |
| Tacche di batteria all'inizio | 3 | 3 |
| Velocità dei robot in ronda | 2,7 caselle al secondo | 2,8 |
| Velocità dei robot che inseguono | 4,8 caselle al secondo | 5 |

L'agente corre a 6 caselle al secondo: scappare resta sempre possibile.

## 2. Il Passe-partout

È un bonus da usare con `POWER`: il tasto diventa **KEY**. Nel livello 4 ce ne sono due.

- Davanti a un terminale bloccato lo sblocca **all'istante**, anche se il rivale lo aveva richiuso.
- Vale come uno sblocco normale: robot fermi per 20 secondi e montacarichi a posto.
- Lontano da un terminale, o davanti a uno già sbloccato, un avviso lo dice e il bonus **resta in mano**.
- Nella sala finale non serve: la console non è un terminale.

## 3. Cosa c'è nei mobili

| Contenuto | Livello 3, 25 mobili | Livello 4, 30 mobili |
| --- | --- | --- |
| Tempo, sempre 2 per stanza | 10 | 12 |
| Batterie | 4 | 5 |
| Mappa | 1 | 1 |
| Scudo | 1 | 2 |
| Disturbo radio | 1 | 1 |
| Rampino | 1 | 1 |
| Scanner | 1 | 1 |
| Esca | 2 | 1 |
| Passe-partout | 0 | 2 |
| [Potenziamenti](14-abilita-e-strumenti.md#potenziamenti) | 2 | 2 |
| Allarmi | 2 | 2 |

## 4. Le stanze

### 1. Sala radar

**Difficoltà:** media · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Quattro piani larghi con un vuoto ciascuno. Sotto ogni vuoto un blocco fa da gradino. Il raggio attraversa il secondo piano, davanti all'ingresso di destra.

```
################################
#..............................#
#..............................#
#..............................#
#..M.........T....R........M...#
#======...============...===ee=#
#..............................#
#.......==.....................D
#....M..==..........L..........D
#============...============EE=#
#..............................#
#.............==...............#
#.....M...R...==.........T.....#
#..=ee=============...=========#
#..............................#
D...................==.........#
D...........M.......==....S....#
#===EE=========================#
```

### 2. Caldaie

**Difficoltà:** media · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

In fondo il pavimento è a pezzi: si scende solo dove serve. In alto una sentinella e un robot con il raggio dividono la stessa passerella.

```
################################
#..............................#
#..............................#
#..............................#
#...........T.....S..L.M.......#
#....==ee==================....#
#..............................#
D..==......................==..#
D..==........M....R........==..#
#======EE=...==========...=====#
#..............................#
#..........=............=......#
#..M.R.....=............=...T..#
#..==========...====ee=======..#
#..............................#
#.............=..............=.D
#..........M..=............M.=.D
#======..======...==EE==..=====#
```

### 3. Mensa

**Difficoltà:** media · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Piani spezzati e sfalsati. A sinistra si entra a metà altezza, a destra dall'alto.

```
################################
#..............................#
#..............................#
#..............................D
#..M..L..........R.......T..M..D
#==========...=======ee========#
#..............................#
#...........=..................#
#......M....=..................#
#....==========...===EE====....#
#..............................#
D..=............=...........=..#
D..=....T.......=...........=M.#
#========...========...=ee=====#
#..............................#
#.........=..........=.........#
#.....R...=..M.S.....=.........#
#=======================EE=====#
```

### 4. Poligono

**Difficoltà:** difficile · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Corsie lunghe, fatte apposta per il raggio: quella di mezzo si attraversa in due tempi.

```
################################
#..............................#
#..............................#
#..............................#
#.....T.............R....M.....#
#..=======ee=================..#
#..............................#
#==..........................==#
#==..M..............M.L......==#
#=========EE==...==============#
#..............................#
#..............==..............D
#..M........S..==.....T........D
#====ee==================...===#
#..............................#
D.........................==...#
D.............R.....M.....==...#
#====EE========================#
```

### 5. Pozzo di ventilazione

**Difficoltà:** difficile · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Un grande vuoto al centro, con un'isola e due blocchi per saltare da una parte all'altra. In fondo non si passa.

```
################################
#..............................#
#..............................#
#..............................#
#...........L..T....S..M.......#
#.....==ee================.....#
#..............................#
D..==......................==..#
D..==.M...............M....==..#
#=======EE==........====ee=====#
#..............................#
#.............=..=.............#
#....R..M.....=..=.............#
#=========...======...==ee=====#
#..............................#
#..........=........=..........D
#.M...R....=........=........T.D
#===========........====EE=====#
```

### 6. Archivio segreto

**Difficoltà:** difficile · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Un muro la divide in due e si passa solo dal piano più alto, dove ci sono una sentinella e un robot di ronda. I due terminali sono in basso, uno per parte.

```
################################
#..............................#
#..............................#
#..............................D
#...........R.....M..S.........D
#=ee=...================...=ee=#
#..............##..............#
#.....=........##........=.....#
#.....=.M......##........=.....#
#=EE======...==##==...======ee=#
#..............##..............#
D..........=...##...=..........#
D..M......M=...##...=..........#
#=====...======##======...==ee=#
#..............##..............#
#.......=......##.......=......#
#...R..T=......##..L.T..=.M....#
#===========================EE=#
```

### 7. Sala operativa

**Difficoltà:** finale · **Mobili:** 0 · **Terminali:** 0 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Si apre con il cifrario completo. Due robot in basso, una sentinella e un robot con il raggio ai lati del montacarichi, vicino alla console.

```
################################
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..........S......L..X.........#
#.......=======ee=======.......#
#..............................#
#......=................=......#
#......=................=......#
#....======..==EE==..======....#
#..............................#
D.==........................==.D
D.==......R.........R.......==.D
#==============================#
```

## 5. La fine del livello

Per ora la vittoria mostra la stessa schermata degli altri livelli. La conclusione della storia arriva con la [storia](15-livelli-e-progressione.md#8-la-storia) e non si racconta in questi documenti. Il cifrario è [quello difficile](17-cifrario.md#7-nei-livelli-successivi) del livello 3.

## 6. Cosa è stato controllato

Gli stessi controlli automatici degli [altri livelli](22-stanze-del-livello-2.md#7-cosa-è-stato-controllato), su tutte le stanze e con i due agenti: tutto si raggiunge anche con il solo salto normale, non si resta mai bloccati, e chi sta fermo all'ingresso per un minuto non viene catturato. Quest'ultima prova ora usa la vera velocità dei robot di ogni livello. Un test controlla anche il Passe-partout.

**Sul telefono:** ancora da provare.

**Non controllato:** se il livello è divertente e se 7 minuti bastano.

## 7. Da provare

- È davvero il livello più difficile, o la quantità di robot dà solo fastidio?
- Nell'*Archivio segreto* si capisce che si passa solo dall'alto?
- Nel *Poligono* il raggio lascia abbastanza tempo?
- Conviene tenere il Passe-partout per il terminale più pericoloso, o lo si usa subito?
