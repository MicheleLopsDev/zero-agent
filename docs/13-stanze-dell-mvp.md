# Stanze dell'MVP

*Scritto il 23 dicembre 2026.* Le piante delle sei stanze della prima versione giocabile, più la stanza finale. Applica le scelte di [Stanze, mappa e robot](08-stanze-mappa-e-robot.md). Tutto il documento è una **proposta** da provare sul telefono.

## In breve

- Sei stanze con **30 mobili** e **15 robot**, più la sala trasmissioni.
- Le piante sono **originali**: non ricalcano stanze di Impossible Mission.
- Un controllo automatico ha provato tutte le mosse possibili: da entrambi gli ingressi si raggiungono ogni mobile e ogni terminale, e non si resta mai bloccati.
- Il controllo **non** dice se una stanza è divertente o se i robot lasciano il tempo di passare: questo si scopre solo giocando.

## 1. Come si legge una pianta

Ogni stanza è una griglia di **32 colonne per 18 righe**, cioè 16:9.

| Simbolo | Significato |
| --- | --- |
| `#` | Parete o soffitto |
| `=` | Piattaforma, gradino o pavimento |
| `E` | Montacarichi, nella posizione di partenza; è largo due caselle |
| `e` | Altra fermata dello stesso montacarichi, nella stessa colonna |
| `M` | Mobile da cercare |
| `T` | Terminale |
| `R` | Partenza di un robot; pattuglia tutta la sua piattaforma, senza salire sui montacarichi |
| `D` | Ingresso, verso il pozzo dell'ascensore |
| `X` | Console di trasmissione |
| `.` | Spazio vuoto; nell'ultima riga è il vuoto in cui si cade |

I **montacarichi** sono le piattaforme mobili dentro le stanze. Gli **ascensori** collegano invece le stanze tra loro.

## 2. Misure e regole usate

| Regola | Valore di partenza |
| --- | --- |
| Agente | Alto 2 caselle, largo 1 |
| Robot | Alto e largo 1 casella: si può saltare |
| Salto in alto | Fino a 2 caselle, con l'aggancio al bordo |
| Salto in lungo | Fino a 3 caselle di vuoto |
| Caduta su una piattaforma | Senza danni, da qualsiasi altezza |
| Caduta nel vuoto | Come una cattura: ingresso della stanza e 1 minuto in meno |
| Montacarichi | Si muove solo con l'agente sopra, con su e giù |
| Ritorno alla posizione di partenza | Quando si entra nella stanza, dopo una cattura e dal terminale |

**Comandi.** Sul montacarichi servono su e giù, che non sono tra i pulsanti del documento base. Si fa scorrendo il pollice, o con il joystick ([comandi](20-prototipo.md#2-comandi)).

**In arrivo un secondo terminale** in quattro stanze, perché ora per finirle bisogna [sbloccarli tutti](08-stanze-mappa-e-robot.md#8-lagente-rivale-nelle-stanze). Le piante qui sotto sono quelle attuali.

**Angoli bassi.** Mobili e terminali non stanno mai nei due angoli inferiori, dove sui telefoni 16:9 ci sono i pulsanti. Fanno eccezione i due terminali aggiunti in basso a *Centrale elettrica* e *Deposito microfilm*: si entra e si esce da una porta sola, e senza di loro si poteva restare bloccati in basso, con il montacarichi lontano. Se i tasti li coprono, si possono spostare.

## 3. Le stanze

### 1. Protocollo

**Difficoltà:** facile · **Mobili:** 5 · **Robot:** 2

La stanza per imparare. I due gradini laterali portano alla passerella bassa, poi il montacarichi centrale serve tutti i piani. Il pavimento è intero: non si può cadere nel vuoto.

```
################################
#..............................#
#..............................#
#..............................#
#........M............M........#
#.......=======ee=======.......#
#..............................#
#..............................#
#..M.....R..................M..#
#==============ee==============#
#..............................#
#..............................#
#.......M.............R........#
#.....=========EE=========.....#
#..............................#
D.==........................==.D
D.==................T.......==.D
#==============================#
```

### 2. Archivio verticale

**Difficoltà:** media · **Mobili:** 5 · **Robot:** 2

Due montacarichi e un vuoto in basso a sinistra. Le ali laterali sono sicure, il ponte in alto è sorvegliato. Dal fondo si risale anche a piedi, con i gradini a destra.

```
################################
#..............................#
#..............................#
#..............................#
#..M........M....R..........M..#
#======ee==============ee======#
#..............................#
D..............................D
D..............................D
#======ee..............ee======#
#..............................#
#....................==........#
#..M.......T...................#
#======EE=========.............#
#..............................#
#...................==.........#
#............MR.....==.........#
#...........===========EE======#
```

### 3. Telescriventi

**Difficoltà:** media · **Mobili:** 5 · **Robot:** 2

Isole sospese sul vuoto: conta il salto. Un solo montacarichi, vicino alla porta destra. Il mobile più in alto si raggiunge facendo tutto il giro da sinistra.

```
################################
#..............................#
#..............................#
#..............................D
#........R...M.................D
#.....=========..........ee====#
#..............................#
#==............................#
#.....M..R.......T.............#
#...=========..======..........#
#............................M.#
D......................==EE====#
D..................M...........#
#======.........======.........#
#..........M...................#
#........=====.................#
#..............................#
#..............................#
```

### 4. Centrale elettrica

**Difficoltà:** difficile · **Mobili:** 5 · **Robot:** 3

Tre robot e due montacarichi in punti lontani. Il pozzo di destra si può anche saltare, se il montacarichi è altrove.

```
################################
#..............................#
#..............................#
D..............................#
D............M..R............M.#
#========EE.========.......====#
#..............................#
#......................===.....#
#....M........T................#
#..======ee==========ee........#
#..............................#
#..............................#
#............M...R..........M..#
#..........==========ee========#
#..............................#
#..............................D
#...........R............T.....D
#...=================EE========#
```

### 5. Sala cartografica

**Difficoltà:** media · **Mobili:** 5 · **Robot:** 3

Quasi simmetrica: due robot sulle passerelle centrali e uno in alto. In alto il montacarichi si ferma tra due vuoti e bisogna saltare da entrambi i lati.

```
################################
#..............................#
#..............................#
#..............................#
#...M....R.................M...#
#..==========..ee..==========..#
#..............................#
#..............................#
#.......M.R..........R.M.......#
D......========EE========......#
D..............................#
#===........................===#
#........T............M........#
#.....======........======.....#
#..............................#
#.............====.............D
#..............................D
#============......============#
```

### 6. Deposito microfilm

**Difficoltà:** difficile · **Mobili:** 5 · **Robot:** 3

Tre montacarichi, ognuno con fermate diverse: bisogna capire quale porta dove. È la stanza più vicina a un vero rompicapo.

```
################################
#..............................#
#..............................#
#..............................#
#.M.........R.....M..........M.#
#=====ee=============...ee=====#
#..............................#
#..............................D
#.........M.........R..........D
#.......=======ee=======EE=====#
#..............................#
#..............................#
#..M......T....................#
#=====ee=======EE=====.........#
#..............................#
D..............................#
D..............R...........T...#
#=====EE================ee=====#
```

### 7. Sala trasmissioni

**Difficoltà:** finale · **Mobili:** 0 · **Robot:** 1

Si apre solo con il cifrario completo. Un robot pattuglia il centro; dalla console `X` si trasmette e si vince.

```
################################
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............................#
#..............X...............#
#...........========...........#
#..............................#
D.......===..........===.......D
D.......===....R.....===.......D
#==============================#
```

## 4. Cosa cambia a ogni partita

La pianta resta uguale. Cambiano:

- **la posizione nel bunker** e gli ascensori, con le regole del [percorso casuale](08-stanze-mappa-e-robot.md#2-percorso-casuale). Nell'MVP il bunker ha 4 piani e un pozzo solo: 7 caselle occupate e una di roccia;
- **l'ingresso usato**, a destra o a sinistra, secondo il lato dell'ascensore. Si esce dalla stessa porta;
- **il contenuto dei mobili**: i 12 frammenti si distribuiscono sui 30 mobili, da 1 a 3 per stanza. Così nessuna stanza è inutile e nessuna li ha quasi tutti. Gli altri mobili contengono [batterie](14-abilita-e-strumenti.md#2-energia), lasciapassare, allarmi o niente, nelle quantità indicate in [Bilanciamento](18-bilanciamento.md#3-cosa-cè-nei-mobili);
- **i terminali mappa**: ogni terminale riporta a posto i montacarichi; la prima volta dà anche un contenuto a caso: 1 su 6 lo Scanner, 2 la mappa, 3 una batteria ([dettagli](14-abilita-e-strumenti.md#3-come-si-trovano-gli-strumenti)).

I robot dell'MVP fanno tutti la pattuglia: posizione e percorso sono fissi, cambia solo la direzione iniziale.

## 5. Cosa è stato controllato

Per ogni stanza, partendo da ciascuno dei due ingressi e con i montacarichi in ogni posizione raggiungibile:

1. tutti i mobili, il terminale e la console si raggiungono;
2. si può sempre tornare a un'uscita, senza dover cadere nel vuoto;
3. dall'ingresso si raggiunge anche quello opposto;
4. ogni robot ha almeno 7 caselle di percorso e sopra di lui c'è spazio per saltarlo;
5. negli angoli bassi non ci sono mobili.

Tutte e sette passano. È stato usato uno script di prova, che non fa parte del progetto; quando ci sarà il codice, gli stessi controlli diventano test automatici in `:core`.

Il tempo per cercare vicino ai robot è controllato a parte, con velocità di partenza ancora da provare ([Abilità e strumenti](14-abilita-e-strumenti.md#7-nessuno-strumento-è-obbligatorio)).

**Non controllato:** difficoltà reale, precisione del salto con il touch.

## 6. Da provare nella fase 3 e 4

- La stanza 1 si completa al primo tentativo senza spiegazioni?
- Nella stanza 3 i salti sono giusti con il touch, o i vuoti vanno ridotti a 2 caselle?
- Le stanze 4 e 6 sono difficili o solo lente?
- Dopo una caduta è chiaro perché si è persa la posizione?

Se una stanza non funziona, si corregge la sua griglia: il codice non cambia.
