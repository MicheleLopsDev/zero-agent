# Stanze del livello 2

*Scritto il 23 dicembre 2026.* Le piante del secondo livello, i robot sentinella, lo Scanner e il passaggio dal primo livello. Tutto è **già nel prototipo**; stanze, nomi e numeri sono una **proposta** da provare giocando.

*Qui non ci sono anticipazioni: la trama completa si scopre giocando.*

## In breve

- Cinque stanze nuove con **25 mobili** e **12 terminali**, più la sala finale.
- Le piante sono **originali**: non ricalcano stanze di Impossible Mission.
- **Una novità per tipo:** robot che stanno di guardia, lo Scanner tra i bonus, stanze con 3 terminali, una stanza divisa da un muro.
- Le stesse stanze valgono per Zero e per il secondo agente. Un test prova tutti i movimenti con ognuno dei due, con e senza batteria.
- Si apre vincendo il livello 1. Il progresso resta salvato.

## 1. Che cosa cambia rispetto al livello 1

| | Livello 1 | Livello 2 |
| --- | --- | --- |
| Stanze, senza la finale | 6 | 5 |
| Terminali per stanza | 2 | 2 nelle prime tre, 3 in *Officina* e *Magazzino* |
| Frammenti | 12 | 12 |
| Robot | 15 di ronda | 10 di ronda e 5 sentinelle |
| [Trappole elettriche](28-elettricita.md) | 0 | 5, una per stanza |
| Tempo iniziale | 9 minuti | 9 minuti |
| Mobili con il tempo | 12 | 10 |
| Rivale | Mai nella prima stanza | Anche nella prima stanza |

**Un frammento per terminale.** Prima ogni stanza ne dava 2. La regola nuova dà lo stesso risultato nel livello 1 e fa valere di più le stanze difficili. I frammenti si prendono sempre insieme, quando tutti i terminali della stanza sono sbloccati nello stesso momento.

## 2. La sentinella

Nella pianta è `S`. Gli altri simboli sono quelli delle [stanze dell'MVP](13-stanze-dell-mvp.md#1-come-si-legge-una-pianta).

| Domanda | Regola |
| --- | --- |
| Che cosa fa | Sta ferma al suo posto e si gira ogni 3 secondi |
| Se ti vede | Come gli altri robot: avvisa per mezzo secondo e insegue sul suo piano |
| Quando ti perde | Torna al suo posto e ricomincia la guardia |
| Come si passa | Alle spalle, saltandola, con il potere dell'agente o fermandola da un terminale |

Un robot di ronda prima o poi si allontana; la sentinella no. Per questo sta vicino a terminali e passaggi, mai proprio davanti all'ingresso.

## 3. Lo Scanner

È un bonus da usare con `POWER`, come il Disturbo radio: il tasto diventa **SCAN**. Mostra sopra ogni mobile della stanza l'icona di ciò che contiene, **allarmi compresi**, finché non si esce. Nel livello 2 ce ne sono due.

## 4. Cosa c'è nei mobili

| Contenuto | Livello 1, 30 mobili | Livello 2, 25 mobili |
| --- | --- | --- |
| Tempo, sempre 2 per stanza | 12 | 10 |
| Batterie | 6 | 4 |
| Mappa | 2 | 1 |
| Scudo | 2 | 1 |
| Disturbo radio | 2 | 1 |
| Rampino | 1 | 1 |
| Scanner | 0 | 2 |
| [Potenziamenti](14-abilita-e-strumenti.md#potenziamenti) | 2 | 2 |
| Allarmi | 3 | 3 |

I potenziamenti trovati nel livello 1 non passano al livello 2: si ritrovano.

## 5. Le stanze

### 1. Sala calcolatori

**Difficoltà:** media · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1

Quattro piani lunghi e una sentinella davanti a un terminale. Dal fondo si risale anche a piedi: il blocco sotto l'apertura fa da gradino.

```
################################
#..............................#
#..............................#
#..............................D
#........M...........S.ZZ...T..D
#====ee======...===============#
#..............................#
#..............................#
#.............M..R.............#
#...=EE=================ee==...#
#..............................#
#..............................#
#......M.........T..........M..#
#=ee=====.....==========ee=====#
#..............................#
D.........===..................#
D......M..===..R...............#
#=EE====================EE=====#
```

### 2. Galleria del vento

**Difficoltà:** media · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1

Isole vicine sul vuoto, da attraversare saltando. I tre blocchi evitano di restare in basso quando i montacarichi sono in alto.

```
################################
#..............................#
#..............................#
#..............................#
#.....M...R..T..ZZ..M..........#
#....===================ee=....#
#..............................#
#..............................D
#...M..........S.............T.D
#======ee....=======..==EE=====#
#..............................#
#.........==...................#
#....M....==...................#
#....==EE====.====.=ee=====....#
#..............................#
D.==........................==.#
D.==........M..R............==.#
#=======..==========EE=..======#
```

### 3. Torre radio

**Difficoltà:** media · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1

Una torre al centro e due montacarichi lunghi ai lati, che portano solo ai balconi in alto. Per la torre si passa dal mezzo.

```
################################
#..............................#
#..............................#
#..............................#
#...M.........M..S.T.......M...#
#=ee==.....ee========.....==ee=#
#..............................#
#..............................#
#........M......R..............#
#.......===EE========ee=.......#
#..............................#
#..............................#
#.....M...Z.R.............T....#
#...=============ee==EE=====...#
#..............................#
D..............................D
D..............................D
#=EE=====..======EE==..=====EE=#
```

### 4. Officina

**Difficoltà:** difficile · **Mobili:** 5 · **Terminali:** 3 · **Robot di ronda:** 2 · **Sentinelle:** 1

Si entra a metà altezza. In alto una sentinella e un robot di ronda dividono lo stesso ponte; in basso c'è il vuoto ai lati.

```
################################
#..............................#
#..............................#
#..............................#
#.........T..RZZ.S..M..........#
#.......================.......#
#M............................M#
#==ee=....................==ee=#
#..............................#
D..............................D
D.........................M....D
#==EE===ee=..........==ee===EE=#
#..............T...............#
#............======............#
#..............................#
#..............................#
#...........M..R...T...........#
#...====EE=============EE===...#
```

### 5. Magazzino

**Difficoltà:** difficile · **Mobili:** 5 · **Terminali:** 3 · **Robot di ronda:** 2 · **Sentinelle:** 1

Un muro la divide in due: si passa da una parte all'altra solo dal piano più alto o dal più basso. Sei montacarichi, ognuno con due fermate.

```
################################
#..............................#
#..............................#
#..............................D
#.......M...ZZR........M.......D
#==ee=======================EE=#
#..............##..............#
#..............##..............#
#......S...T...##.M............#
#==EE========ee##==EE=======ee=#
#..............##..............#
#..............##..............#
#.......M......##........T...M.#
#====ee======EE##==ee=====ee===#
#..............................#
D..............................#
D...........R...T..............#
#====EE===================EE===#
```

### 6. Sala di controllo

**Difficoltà:** finale · **Mobili:** 0 · **Terminali:** 0 · **Robot di ronda:** 1 · **Sentinelle:** 1

Si apre con il cifrario completo. Un robot in basso e una sentinella accanto alla console. I due blocchi proteggono gli ingressi.

```
################################
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............X..S............#
#.........=ee=========.........#
#..............................#
#..............................#
#..............................#
#...=======EE......=========...#
#..............................#
D.==..........====..........==.D
D.==..................R.....==.D
#==============================#
```

## 6. Passare da un livello all'altro

- Vinto il livello 1, la schermata dice *Livello 1 completato* e propone il livello 2. Lì si può anche cambiare agente.
- Se il tempo scade si ripete lo stesso livello, con posizioni e contenuti nuovi.
- Dopo la prima vittoria, nella schermata iniziale si sceglie il livello: con un tocco, o con su e giù sulla tastiera. Durante le prove [sono tutti aperti da subito](23-stanze-del-livello-3.md#7-tutti-i-livelli-aperti-per-ora).
- Finito il livello 2 si passa al [livello 3](23-stanze-del-livello-3.md).
- Vittoria e chiusura della partita si salvano insieme, quindi non si perdono.
- Le righe del cifrario sono diverse: quelle del livello 1 riguardano un fatto vero, quelle del livello 2 sono **inventate**.

## 7. Cosa è stato controllato

Con gli stessi test delle prime stanze, partendo da tutti e due gli ingressi:

1. ogni mobile, terminale e console si raggiunge, anche con il solo salto normale;
2. da ogni punto si può sempre tornare all'ascensore, dovunque siano i montacarichi;
3. vale per Zero e per il secondo agente, con le loro mosse e senza;
4. chi resta fermo all'ingresso per un minuto non viene mai catturato;
5. ogni robot ha almeno 7 caselle di piattaforma, e il rivale ha spazio per correre fino a ogni terminale.

**Non controllato:** se le stanze sono divertenti, se 9 minuti bastano e se le sentinelle lasciano abbastanza spazio.

## 8. Da provare

- Le sentinelle si riconoscono subito dagli altri robot? Dal 24 dicembre 2026 hanno un disegno loro: una torretta con un occhio solo.
- Con 3 terminali il rivale arriva troppo spesso?
- Nel *Magazzino* si capisce che il muro si aggira dall'alto o dal basso?
- Il livello è più difficile del primo, o solo diverso?
