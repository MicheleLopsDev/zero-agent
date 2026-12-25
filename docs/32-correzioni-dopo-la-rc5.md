# Le correzioni dopo la rc5

*Scritto il 24 dicembre 2026.* Il maintainer ha giocato la versione candidata e ha chiesto questi cambiamenti, tutti nella 1.0.0-rc6.

*Qui non ci sono anticipazioni sulla storia.*

## In breve

| Richiesta | Che cosa cambia |
| --- | --- |
| Accanto alle pedane a volte si cammina sul vuoto | Chi cammina cade. Era un difetto |
| Le braccia di X sembrano al contrario | Ridisegnata la posa da ferma |
| Anche X si deve appendere | Si aggrappa come Zero, dopo un salto o uno scatto |
| Ci si può salvare anche dal piano più basso, ma mai in automatico | Serve arrivare vicino al bordo e tenere la direzione |
| X giocabile dall'inizio | Si sceglie prima di ogni partita, livello 1 compreso |
| Il livello 1 è davvero troppo facile | 6 minuti invece di 9, bonus da 45 secondi invece di 75 |

## 1. Il vuoto accanto alla pedana

Un aiuto pensato per i salti quasi giusti rimetteva in piedi chi arrivava appena sotto un bordo. Sui buchi larghi **una casella**, come quelli accanto alle pedane di Sala cartografica e Centrale elettrica, scattava anche camminando: l'agente non faceva in tempo a cadere.

Ora l'aiuto vale **solo dopo un salto**. Chi cammina nel vuoto cade.

## 2. Aggrapparsi

Vale per tutti e due gli agenti, e per ogni bordo, compreso quello del piano più basso.

- Ci si aggrappa solo **dopo un salto o uno scatto**, quando si scende vicino al bordo.
- Bisogna **tenere la direzione** verso il bordo. Non è mai automatico.
- Chi cammina nel vuoto, o si è appena lasciato cadere, non si aggrappa.
- Non consuma batteria. Mentre si risale, un robot sul bordo può prendere.

**Restano diversi.** Zero, con la doppia capriola, arriva a un bordo alto un piano. X arriva solo a quelli più bassi, fino a circa 3 caselle: per lei l'aggrappo serve soprattutto a salvare uno scatto corto.

## 3. La posa di X

Da ferma il gomito si piegava in avanti e la mano finiva dietro la schiena. Ora il gomito è dietro e la mano davanti. Ci sono anche due pose nuove, appesa e in ginocchio appena salita.

## 4. X dall'inizio

> **Superato:** dalla rc7 ogni agente ha i suoi livelli ([33](33-correzioni-dopo-la-rc6.md)); X si sceglie ancora da subito ([34](34-schermata-iniziale.md)). Le misure qui sotto restano valide.

La scelta tra Zero e X è nella schermata iniziale anche nella versione definitiva. I livelli invece si aprono ancora uno alla volta, e quelli finiti valgono per tutti e due gli agenti.

**Il livello 1 non è più facile con lei.** La strada più breve per i terminali richiede 53 secondi con tutti e due. Un giocatore automatico, con i robot veri, impiega in media 76 secondi con X e 78 con Zero. Lei però non può spegnere i robot. Per questo tempi e robot restano uguali.

## 5. Il tempo

| | Livello 1 | Livello 2 | Livello 3 | Livello 4 |
| --- | --- | --- | --- | --- |
| Tempo iniziale, prima | 9 min | 9 min | 8 min | 7 min |
| **Tempo iniziale, ora** | **6 min** | **6 min e mezzo** | **6 min e mezzo** | **6 min e mezzo** |
| Bonus di tempo, prima e ora | 75 → 45 s | 75 → 45 s | 75 → 45 s | 75 → 45 s |

Il maintainer ha giudicato il livello 1. Gli altri sono stati stretti di conseguenza: con i tempi di prima sarebbero diventati più facili del primo. Partono da mezzo minuto in più perché hanno meno bonus o stanze più difficili.

**Stima**, con i giocatori immaginari del [bilanciamento](18-bilanciamento.md#10-le-misure-sulle-stanze-vere) e Zero. Ogni casella dice quante partite si vincono e quanto tempo avanza in quelle vinte.

| Chi gioca, aprendo anche il mobile con la spia | Livello 1 | Livello 2 | Livello 3 | Livello 4 |
| --- | --- | --- | --- | --- |
| Medio, prima | 100%, 8 min | 98%, 6 min e mezzo | 92%, 5 min | 91%, 5 min |
| **Medio, ora** | **77%, 3 min** | **72%, 2 min e mezzo** | **59%, 2 min** | **63%, 2 min** |
| Esperto, prima | 100%, 12 min | 100%, 11 min | 100%, 9 min e mezzo | 100%, 9 min e mezzo |
| **Esperto, ora** | **100%, 6 min** | **100%, 6 min** | **100%, 5 min e mezzo** | **100%, 6 min** |

- **Chi comincia perde quasi sempre**, più di prima: vince il 3% delle volte nel livello 1. Dopo tre sconfitte i 5 minuti in più lo portano al 45%.
- **A un esperto avanza ancora molto tempo.** Se per il maintainer il livello 1 resta facile, il passo successivo è partire da 5 minuti.
- Sono stime: poteri, inseguimenti e biglietti non sono nel conto.

## 6. Che cosa è stato controllato

| Controllo | Risultato |
| --- | --- |
| Completabilità | Ogni stanza si finisce con i due agenti, anche senza batteria, e non si resta mai bloccati |
| Percorso finale | Si finisce con i due agenti; con il solo salto normale ancora no |
| Partite con i robot veri | Il giocatore automatico ha finito 88 stanze su 88, senza catture né scosse |
| Vuoto stretto | Chi cammina cade, chi salta passa |

**Non controllato:** se i tempi nuovi sono giusti per una persona, e se aggrapparsi viene naturale con il tocco.
