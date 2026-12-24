# Robot, pedane e batteria

*Scritto il 24 dicembre 2026, dopo la prima prova della versione candidata.* Le correzioni chieste dal maintainer e come funzionano adesso. È già tutto nel gioco. Dove questo documento e uno precedente non coincidono, vale questo.

*Pedana* e *montacarichi* sono la stessa cosa.

## In breve

- **Zero e X pagano uguale:** la doppia capriola e lo scatto usano mezza tacca di batteria.
- **I robot cercano:** se ti perdono di vista vanno dove ti hanno visto, girano lì intorno per 5 secondi e poi tornano in ronda.
- **I robot usano tutto il pavimento**, pedane comprese, e si possono portare su un altro piano.
- **Le pedane sono larghe 3 caselle**, non più 2.
- **Dal bordo del pozzo la pedana si chiama con CERCA.** L'ho aggiunto io: senza, in molte stanze si restava bloccati.

## 1. Batteria

| Movimento | Prima | Adesso |
| --- | --- | --- |
| Doppia capriola di Zero | 1 tacca | Mezza tacca |
| Scatto in aria di X | 1 tacca | Mezza tacca |

Nel codice i due costavano **già uguale**, una tacca. Zero però usa la capriola più spesso, anche per salire ai bordi, e il colpo EMP gli svuota tutta la batteria: per questo sembrava pagare di più. Ho abbassato tutti e due, così restano uguali e Zero può saltare il doppio delle volte.

Serve sempre almeno una tacca accesa. Il numero è `AIR_MOVE_ENERGY`, in `Tuning.kt`.

## 2. Quando un robot ti perde di vista

Vale per chi insegue, cioè robot di ronda e sentinelle, e con tutti e due gli agenti.

1. Corre fino all'ultimo punto in cui ti ha visto.
2. Va avanti e indietro lì intorno, fino a 3 caselle per lato, per 5 secondi. La luce resta rossa.
3. Se ti rivede ricomincia: mezzo secondo di avviso, poi insegue.
4. Altrimenti torna in ronda, o al suo posto se è una sentinella.

**Per X invisibile** il momento buono è quando il robot è passato oltre e le dà le spalle: si riparte dall'altra parte. Un test controlla che ci si riesca **con una sola tacca**.

Prima una sentinella poteva tornare ferma proprio sopra di lei. Ora, se il suo posto è lì, X ha comunque tutta la ricerca per andarsene.

## 3. Il pavimento dei robot

| Situazione | Che cosa fa il robot |
| --- | --- |
| La pedana è ferma al suo piano | Ci passa sopra e continua dall'altra parte |
| La pedana è a un altro piano | Si ferma al bordo e torna indietro: non cade mai |
| È sulla pedana quando parte | Viaggia con lei, andando avanti e indietro |
| La pedana arriva a un altro piano | Scende e fa la ronda lì |
| Ci sei tu sulla pedana ferma al suo piano | Ti vede: **non è più un posto sicuro** |
| Una sentinella finisce su un altro piano | Fa la ronda, perché il suo posto non c'è più |
| Un terminale rimette a posto le pedane | Chi è sopra torna con la sua pedana |
| Esci dalla stanza e rientri | Tutto torna come all'inizio |

**Come si cattura un robot.** Si aspetta che salga e si fa partire la pedana: da sopra, saltando via durante il viaggio, oppure da lontano con il Telecomando. Zero può anche spegnerlo con l'EMP e viaggiare con lui.

**Davanti alle porte dell'ascensore** i robot si fermano a 3 caselle. Con tutto il pavimento a disposizione, altrimenti, si poteva essere presi appena entrati.

Raggi e scariche seguono la stessa regola: arrivano fin dove arriva il pavimento del robot.

## 4. Le pedane larghe

Tutte le 22 stanze di ricerca e le sale finali sono cambiate: ogni pozzo ha una casella in più, presa dal pavimento accanto. Per fare posto ho spostato anche qualche oggetto:

| Stanza | Che cosa si è spostato |
| --- | --- |
| Torre radio | Due mobili in alto, e un bordo in meno per lato al piano di mezzo |
| Magazzino | Due terminali e il pozzo in basso a destra |
| Sala radar | Un mobile |
| Cisterna | Un mobile e un terminale |
| Centralino, Caveau | Un terminale ciascuna, due nel Caveau |
| Sala di controllo | Una casella di piattaforma in meno, a sinistra |

Le piante aggiornate sono nei documenti dei livelli: [1](13-stanze-dell-mvp.md), [2](22-stanze-del-livello-2.md), [3](23-stanze-del-livello-3.md), [4](24-stanze-del-livello-4.md). Il percorso finale non ha pedane e non cambia.

### Chiamare una pedana

Un vuoto di 3 caselle sotto un soffitto basso non si salta. Con le pedane larghe, se la pedana era altrove, in 17 stanze si poteva restare chiusi in un angolo.

- **Dal bordo**, cioè dalle due caselle accanto al pozzo, `CERCA` chiama la pedana. Sempre, senza trovare niente.
- **Con il Telecomando** si chiama da qualsiasi punto del piano, anche con un robot sopra. Resta il suo vantaggio.

I bonus non sono cambiati: la loro verifica si fa dopo, insieme.

## 5. Che cosa è stato controllato

| Controllo | Risultato |
| --- | --- |
| Completabilità | Ogni stanza si finisce con i due agenti, anche senza batteria, e **non si resta mai bloccati** |
| Partite con i robot veri | Un giocatore automatico, che sa prevedere i robot, ha finito **88 stanze su 88**: tutte e 22, con Zero e con X, due volte. Nessuna cattura, nessuna scossa |
| Ingresso | Chi resta fermo all'ingresso per un minuto non viene preso, in nessuna stanza |
| X invisibile | Con una sola tacca riesce ad allontanarsi |
| Robot e pedane | Attraversano, si fermano al bordo, viaggiano, scendono a un altro piano |

**Bilanciamento, stima.** Quanto ogni mobile e terminale è sotto gli occhi di un robot, in media, prima e dopo:

| | Livello 1 | Livello 2 | Livello 3 | Livello 4 |
| --- | --- | --- | --- | --- |
| Tempo sorvegliato | 14% → 14% | 16% → 15% | 19% → 20% | 16% → 16% |
| Partite vinte dal giocatore medio, con Zero | 100% → 100% | 98% → 99% | 91% → 93% | 90% → 92% |

I robot vanno più lontano, ma restano meno tempo in ogni punto: la difficoltà non cambia e i tempi dei livelli restano uguali. La stima non conta le scosse, e non considera che adesso i robot cercano per 5 secondi e raggiungono altri piani con le pedane.

**Sul telefono del maintainer**, il 24 dicembre 2026: robot che attraversano le pedane e scendono al piano di sotto, CERCA dal bordo, ricerca intorno a X invisibile, mezza tacca per la doppia capriola e trappola nascosta funzionano. Al livello 4, 12 fotogrammi in ritardo su 9.245. La prova ha trovato un difetto: sotto un soffitto basso lo scatto di X partiva anche con un tocco breve. Ora serve tenere SALTA per almeno 0,2 secondi, ma questa correzione è provata solo con i test.

**Non controllato:** quanto è divertente.

## 6. Da giudicare giocando

- La ricerca di 5 secondi mette tensione o annoia?
- Portare via un robot con la pedana riesce, o è troppo difficile?
- Con i robot su tutto il pavimento, qualche stanza è diventata troppo affollata?
- Mezza tacca è il costo giusto?
