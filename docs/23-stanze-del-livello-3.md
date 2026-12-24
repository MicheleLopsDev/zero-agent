# Stanze del livello 3

*Scritto il 23 dicembre 2026.* Le piante del terzo livello, il robot con il raggio, l'Esca e che cosa diventa più difficile. Tutto è **già nel prototipo**; stanze, nomi e numeri sono una **proposta** da provare giocando.

*Qui non ci sono anticipazioni: la trama completa si scopre giocando.*

## In breve

- Cinque stanze nuove con **25 mobili** e **12 terminali**, più la sala finale.
- Le piante sono **originali**: non ricalcano stanze di Impossible Mission.
- **Una novità per tipo:** un robot che spara un raggio a tempo, l'Esca tra i bonus, una stanza divisa in tre.
- Meno tempo, meno batteria all'inizio e robot un po' più veloci.
- Le stesse stanze valgono per Zero e per il secondo agente.

## 1. Che cosa cambia rispetto al livello 2

| | Livello 2 | Livello 3 |
| --- | --- | --- |
| Stanze, senza la finale | 5 | 5 |
| Terminali per stanza | 2, 2, 2, 3, 3 | 2, 2, 2, 3, 3 |
| Robot | 10 di ronda e 5 sentinelle | 10 di ronda, 5 sentinelle e 5 con il raggio |
| [Trappole elettriche](28-elettricita.md) | 5 | 5, più 2 nascoste |
| Tempo iniziale | 9 minuti | 8 minuti |
| Tacche di batteria all'inizio | 4 | 3 |
| Velocità dei robot in ronda | 2,5 caselle al secondo | 2,7 |
| Velocità dei robot che inseguono | 4,5 caselle al secondo | 4,8 |

L'agente corre a 6 caselle al secondo: scappare resta sempre possibile.

## 2. Il robot con il raggio

Nella pianta è `L`. Gli altri simboli sono quelli delle [stanze dell'MVP](13-stanze-dell-mvp.md#1-come-si-legge-una-pianta) e del [livello 2](22-stanze-del-livello-2.md#2-la-sentinella).

| Domanda | Regola |
| --- | --- |
| Come si riconosce | Ha un'antenna con una sfera, e nessun cono di luce |
| Che cosa fa | Cammina per 3 secondi, si ferma e carica per 1 secondo, spara per 0,15 secondi e riparte. **Sempre con gli stessi tempi** |
| Come avvisa | Mentre carica la sfera lampeggia in rosso e una linea sottile mostra dove colpirà |
| Fin dove arriva | 6 caselle davanti a sé, mai oltre la sua piattaforma |
| Insegue? | No, non guarda nessuno |
| Come si evita | Alle spalle, da lontano, da un altro piano o **saltando** al momento giusto: la scarica passa a 0,3 caselle dal pavimento, quindi si evita anche nei corridoi bassi |
| Come si spegne | Con la pistola EMP, lo Scudo o un terminale, come gli altri robot |
| Quanto costa | Come il contatto: 1 minuto |

**Deciso dal maintainer il 24 dicembre 2026:** il modo in cui il secondo agente evita i robot vale anche per il raggio.

## 3. L'Esca

È un bonus da usare con `POWER`: il tasto diventa **LURE**. Nel livello 3 ce ne sono due.

- Vola in avanti **fino a 5 caselle**, o fino al primo muro, e cade sulla prima piattaforma che trova sotto.
- Per **6 secondi** tutti i robot di quella piattaforma la raggiungono e ci restano accanto: smettono di guardare, di inseguire e di sparare. Toccarli costa come sempre.
- I robot delle altre piattaforme e quelli spenti non la sentono.
- **Non si perde nel vuoto:** cade nel punto più lontano che ha un pavimento sotto; se non ce n'è nessuno, un avviso lo dice e resta in mano.

## 4. Cosa c'è nei mobili

| Contenuto | Livello 2 | Livello 3 |
| --- | --- | --- |
| Tempo, sempre 2 per stanza | 10 | 10 |
| Batterie | 4 | 4 |
| Mappa | 1 | 1 |
| Scudo | 1 | 1 |
| Disturbo radio | 1 | 1 |
| Rampino | 1 | 1 |
| Scanner | 2 | 1 |
| Esca | 0 | 2 |
| [Potenziamenti](14-abilita-e-strumenti.md#potenziamenti) | 2 | 2 |
| Allarmi | 3 | 2 |

## 5. Le stanze

### 1. Sala macchine

**Difficoltà:** media · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Quattro piani pieni di aperture. Il robot con il raggio sorveglia il montacarichi di destra, in una corsia corta: la scarica si evita aspettando fuori dal suo tratto.

```
################################
#..............................#
#..............................#
#..............................D
#M...R.........M............T..D
#=======ee...======.....=======#
#..............................#
#....................==........#
#...........M........==........#
#....===EE=====.....======ee=..#
#..............................#
#................==............#
#.....T..S.......==.....L....M.#
#==ee=======....==========EE===#
#..............................#
D............==................#
D............==....ZR...M......#
#==EE==========================#
```

### 2. Cisterna

**Difficoltà:** media · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Si entra a metà altezza, da due balconi sul vuoto. In fondo una passerella lunga, con un robot di ronda e uno con il raggio: i pezzetti ai lati fanno da gradini per risalire.

```
################################
#..............................#
#..............................#
#..............................#
#....T.M...................R..M#
#=ee=====..............========#
#...............M..............#
#............=======ee.........#
#..............................#
D.........==...................D
D.........==...S...............D
#=EE=.....==========EE.....====#
#..............................#
#......==..............==......#
#..............................#
#....=....................=....#
#........R..M..T..ZZL..M.......#
#...========================...#
```

### 3. Centralino

**Difficoltà:** media · **Mobili:** 5 · **Terminali:** 2 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Tre corsie sfalsate. In quella di mezzo il raggio si ferma contro il blocco: dietro si è al riparo.

```
################################
#..............................#
#..............................#
#..............................#
#..M....R...........ZZS...T....#
#============....===========ee=#
#..............................#
D.............==...............#
D.....T...L...==..M............#
#=ee=================....===ee=#
#..............................#
#.....................==.......#
#.........M..z.R......==.......#
#=ee==....========ee========EE=#
#..............................#
#......==......................D
#......==..M............M......D
#=EE==============EE===========#
```

### 4. Hangar

**Difficoltà:** difficile · **Mobili:** 5 · **Terminali:** 3 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Un ponte in alto con due robot, uno dei quali con il raggio, e un'isola al centro tra due blocchi. Sotto, i lati sono nel vuoto.

```
################################
#..............................#
#..............................#
#..............................#
#.........T...R.ZZL.M..........#
#.......==============ee.......#
#..............................#
#....==........................D
#....==..M...............M.....D
#==EE======..........=EE===ee==#
#..............................#
#...........==....==...........#
#...........==T...==...........#
#.........============.........#
#..............................#
D......==..............==......#
D..........M.R.T..S..M.........#
#==ee=...==============...=EE==#
```

### 5. Caveau

**Difficoltà:** difficile · **Mobili:** 5 · **Terminali:** 3 · **Robot di ronda:** 2 · **Sentinelle:** 1 · **Raggi:** 1

Due muri la dividono in tre settori. A quello centrale si arriva dal piano più alto o dal più basso; ai lati salgono i due montacarichi, con quattro fermate ciascuno.

```
################################
#..............................#
#..............................#
#..............................D
#.....M..RZ...........L.M......D
#=ee==========....==========EE=#
#........##..........##........#
#........##....=.....##........#
#.....M..##.M..=.....##.T......#
#=ee=====##======....##=====ee=#
#........##..........##........#
#........##.......=..##........#
#....T...##...T...=..##..M.....#
#=ee=====##...=======##=====ee=#
#........##..........##........#
D...........=..................#
D...........=...Rz..S..........#
#=EE========================ee=#
```

### 6. Posto di comando

**Difficoltà:** finale · **Mobili:** 0 · **Terminali:** 0 · **Robot di ronda:** 1 · **Sentinelle:** 1 · **Raggi:** 1

Si apre con il cifrario completo. Un robot in basso, uno con il raggio a metà strada e una sentinella accanto alla console. I due blocchi proteggono gli ingressi.

```
################################
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............X...S...........#
#........==ee==========........#
#..............................#
#..............................#
#......................L.......#
#....======EE......========....#
#..............................#
D.==........................==.D
D.==............R...........==.D
#==============================#
```

## 6. Il cifrario

È [più difficile](17-cifrario.md#7-nei-livelli-successivi) che nei primi due livelli: 12 posizioni e 5 linee per anello. Le righe scoperte sono **inventate**.

## 7. Tutti i livelli aperti, per ora

Durante le prove la schermata iniziale lascia scegliere **qualsiasi livello**, senza aver vinto i precedenti. È **provvisorio**: prima di pubblicare il gioco si mette a `false` `ARE_ALL_LEVELS_OPEN` in `GameViewModel.kt`, e si torna alla regola del [livello 2](22-stanze-del-livello-2.md#6-passare-da-un-livello-allaltro).

## 8. Cosa è stato controllato

Gli stessi controlli automatici del [livello 2](22-stanze-del-livello-2.md#7-cosa-è-stato-controllato), su tutte le stanze e con i due agenti: tutto si raggiunge anche con il solo salto normale, non si resta mai bloccati, e chi sta fermo all'ingresso per un minuto non viene catturato, nemmeno dal raggio. In più:

1. il raggio prende chi gli sta davanti e non chi è dietro, lontano o in salto;
2. un salto al momento giusto evita tutta la scarica, anche sotto un soffitto alto 3 caselle;
3. l'Esca ferma un inseguimento e non finisce mai nel vuoto.

**Sul telefono del maintainer**, il 24 dicembre 2026: tutte le 5 stanze si vedono bene, *Centralino* e *Hangar* completate; raggio, cattura, salto e lancio dell'Esca funzionano; 0,08% dei fotogrammi in ritardo su 19.076, nessun errore. Nei corridoi bassi il raggio non si riusciva a saltare: ora è più basso e più breve. Riprovato: si salta e si vede bene, e non colpisce chi è invisibile. Che l'Esca attiri i robot lo dicono solo i test.

**Non controllato:** cifrario e sala finale, il livello con il secondo agente, se è divertente e se 8 minuti bastano.

## 9. Da provare

- Il raggio si capisce al primo incontro? Un secondo di avviso è abbastanza?
- Con quattro robot per stanza c'è ancora spazio per ragionare?
- L'Esca si lancia dove ci si aspetta, e i robot la raggiungono?
- Nel *Caveau* si trova la strada per il settore centrale?
