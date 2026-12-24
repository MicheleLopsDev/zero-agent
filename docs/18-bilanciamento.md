# Bilanciamento

*Scritto il 23 dicembre 2026.* Tempi, penalità e contenuto dei mobili, raccolti in un posto solo. Tutti i valori sono **di partenza**: si correggono giocando sul telefono.

## In breve

- Ogni [livello](15-livelli-e-progressione.md) dura circa **20 minuti**, al massimo 25.
- Ciò che pesa di più sul tempo non è cercare né correre, ma **farsi catturare**.
- I mobili contengono **bonus**, soprattutto tempo. Si propone di partire da **9 minuti** e di trovarne altri 15: senza cercare di solito non si finisce.
- **Stesso tempo per i due agenti**: con il secondo è più difficile, ed è voluto.

| Cosa | Stato |
| --- | --- |
| Circa 20 minuti a livello, 12 frammenti, sconfitta solo a tempo scaduto | Deciso, numeri da provare |
| I mobili danno bonus; il tempo extra è necessario per finire | Deciso |
| Il tempo si allunga e si accorcia giocando, con una durata massima; fermo in ascensore | Deciso |
| Zero più facile, secondo agente più difficile | Deciso |
| I robot che ti vedono inseguono, più veloci che in ronda | Deciso |
| Tutti gli altri valori | Proposta, da provare giocando |

## 1. Quanto dura una partita

*Calcoli fatti prima della divisione in livelli: "MVP" è il livello 1. Le righe "gioco completo" descrivono una partita unica da 12 stanze, non più prevista, e restano solo per confronto.*

### Il minimo possibile

Uno script ha cercato, in ogni stanza dell'MVP, il percorso più breve che tocca tutti i mobili e il terminale e torna a un'uscita. Usa le [velocità di partenza](14-abilita-e-strumenti.md#1-movimenti) e **ignora i robot**. I due valori dipendono dall'ingresso usato.

| Stanza | Percorso | Ricerche e terminale | Totale |
| --- | --- | --- | --- |
| Protocollo | 19-21 s | 17 s | 36-38 s |
| Archivio verticale | 19-20 s | 17 s | 36-37 s |
| Telescriventi | 14 s | 17 s | 31 s |
| Centrale elettrica | 15-19 s | 17 s | 32-36 s |
| Sala cartografica | 16-18 s | 17 s | 33-35 s |
| Deposito microfilm | 17-18 s | 17 s | 34-35 s |

Sei stanze in circa **3 minuti e mezzo**: è il limite teorico, che nessuno raggiungerà.

### Una stima realistica

Una persona osserva, aspetta i robot, sbaglia e torna indietro. Ho simulato 20.000 partite per ognuno di tre giocatori immaginari. **Le prime quattro righe sono ipotesi, non misure.**

| | Esperto | Medio | Alla prima partita |
| --- | --- | --- | --- |
| Tempo di movimento rispetto al minimo | 2,5 volte | 4 volte | 6 volte |
| Catture per stanza esplorata per intero | 0,3 | 1 | 2 |
| Tempo per il cifrario | 1,5 min | 2,5 min | 4 min, più un suggerimento |
| Passaggio da una stanza all'altra | 10 s | 15 s | 25 s |
| **Durata media, MVP** | 10-11 min | 19-21 min | 35-40 min |
| **Durata media, gioco completo** | 13-19 min | 26-39 min | 48-71 min |

Il primo numero vale per chi usa la mappa per saltare le stanze senza frammenti, il secondo per chi le esplora tutte. Una cattura costa il minuto di penalità più il tratto da rifare, stimato nel 40% del percorso.

### Quante partite si vincono

| Limite di tempo | Medio | Alla prima partita |
| --- | --- | --- |
| MVP, 20 minuti | 36-63% | 0% |
| **MVP, 25 minuti** | **85-94%** | **0-4%** |
| MVP, 30 minuti | 98-100% | 4-20% |
| MVP, 40 minuti | 100% | 53-79% |
| **Gioco completo, 40 minuti** | **62-98%** | **0-23%** |

Cosa se ne ricava:

1. **Nel gioco completo i 40 minuti funzionano**, e la mappa vale molto: usarla bene può far risparmiare più di 10 minuti.
2. **Nell'MVP 40 minuti tolgono la tensione.** Con 25 chi ha imparato vince quasi sempre, ma non può distrarsi.
3. **La prima partita di solito si perde.** Va bene per un gioco da rigiocare, purché la sconfitta non scoraggi: vedi il [punto 6](#6-aiuti-per-chi-è-in-difficoltà).

Questi calcoli sono precedenti al tempo variabile e all'ascensore a cronometro fermo. Danno ancora l'ordine di grandezza: chi trova più lasciapassare che allarmi si avvicina ai 25 minuti.

## 2. Tempi e penalità

| Regola | Valore |
| --- | --- |
| Tempo all'inizio, livello 1 | 20 minuti nel prototipo; proposti 9 con i [nuovi bonus](#3-cosa-cè-nei-mobili) |
| **Durata massima, livello 1** | 25 minuti, contando il tempo già giocato e quello rimasto |
| Tempo trovato in un mobile | 1 minuto nel prototipo; proposti 75 secondi. Mai oltre la durata massima |
| Allarme, scattato aprendo un mobile | 30 secondi in meno |
| Durata dei livelli 2-4 | 20 minuti, massimo [da 25 a 23](15-livelli-e-progressione.md#3-come-cresce-la-difficoltà) |
| Cattura o caduta nel vuoto | 1 minuto |
| Suggerimento del cifrario | 1 minuto |
| Ricerca in un mobile | 3 secondi |
| Uso di un terminale | 2 secondi |
| Arrivo del rivale | Dopo 90 secondi nella stessa stanza; ritorno dopo 30 |
| Avvisi | A 5 minuti e a 1 minuto: suono e cronometro lampeggiante |

**Il tempo scorre** nelle stanze e mentre si risolve il cifrario.

**Il tempo è fermo** in ascensore, davanti alla mappa. È fermo anche in pausa, nelle schermate di storia, quando si sceglie uno strumento e quando compare una spiegazione.

**Casi limite:**

- se una penalità porta il tempo a zero, la partita è persa;
- il suggerimento non si può comprare con meno di 1 minuto rimasto;
- appena parte la trasmissione il tempo si ferma: non si può perdere durante il finale.

## 3. Cosa c'è nei mobili

**Deciso dal maintainer il 23 dicembre 2026:** i mobili danno **bonus**, non pezzi del cifrario. Il tempo extra deve servire davvero per finire. Danno anche mappa e carica per i poteri. L'elenco è aperto.

**Già nel prototipo**, 30 mobili. Le quantità sono una proposta, da provare giocando. Qui il livello 1; per il secondo vedi [Stanze del livello 2](22-stanze-del-livello-2.md#4-cosa-cè-nei-mobili), per il terzo [Stanze del livello 3](23-stanze-del-livello-3.md#4-cosa-cè-nei-mobili) e per il quarto [Stanze del livello 4](24-stanze-del-livello-4.md#3-cosa-cè-nei-mobili).

| Contenuto | Quanti | Effetto |
| --- | --- | --- |
| **Tempo** | 12, **sempre 2 per stanza** | 75 secondi in più |
| Batteria | 6, al massimo 2 per stanza | 2 tacche, e ricarica più veloce |
| Mappa | 2, ma ne basta una: trovata la prima, l'altra sparisce | Mostra in ascensore e nelle stanze i mobili che contengono ancora un bonus |
| [Bonus](14-abilita-e-strumenti.md#4-i-poteri) da usare con `POWER` | 5: 2 Scudi, 2 Disturbi radio, 1 Rampino | Uno alla volta, una volta sola. Il Rampino solo in una stanza con un vuoto |
| Allarme | 3 | 30 secondi in meno |
| [Potenziamento](14-abilita-e-strumenti.md#potenziamenti) | 2: Decodificatore e Telecomando | Vale fino alla fine del livello |

### Quanto tempo dare all'inizio

Ho simulato 20.000 partite per ogni caso, con i tre giocatori immaginari del punto 1, due terminali per stanza, il rivale e il cifrario. **Sono ipotesi, non misure.**

| Partite vinte dal giocatore medio | Solo terminali | Tutti i mobili, alla cieca | Solo i mobili con il tempo |
| --- | --- | --- | --- |
| Avvio 12 minuti, bonus da 60 s | 81% | 25% | 99% |
| Avvio 10 minuti, bonus da 60 s | 47% | 9% | 98% |
| **Avvio 9 minuti, bonus da 75 s** | **26%** | **25%** | **99%** |
| Avvio 8 minuti, bonus da 75 s | 10% | 16% | 99% |

**Nel prototipo: 9 minuti all'inizio e 2 bonus da 75 secondi garantiti in ogni stanza.** Trovandoli tutti si hanno 24 minuti; una partita vinta ne dura circa 16. Senza cercare, chi è medio perde tre volte su quattro.

Che cosa se ne ricava:

1. **Cercare alla cieca non conviene mai molto.** Aprire un mobile costa al giocatore medio circa 25 secondi, tra strada, ricerca e catture. Se non si sa dov'è il tempo, cercare ne consuma quanto ne dà.
2. **Serve quindi un indizio.** Deciso: in ogni stanza **uno dei due mobili con il tempo ha una spia accesa**, sempre visibile. L'altro si trova con la mappa, con lo Scanner o per intuito.
3. **La garanzia è nella distribuzione**: 2 bonus di tempo in ogni stanza, per qualunque *seed*. Un test controlla che il totale non scenda mai sotto i 15 minuti.
4. **I bonus non sono nel conto.** Due Scudi usati bene evitano due catture, circa 3 minuti: il Rampino evita un minuto. Aiutano, ma non sostituiscono la ricerca del tempo.
5. **Un esperto vince comunque**, anche con i soli terminali: per lui la sfida sono il punteggio e i livelli successivi.
6. **La prima partita si perde quasi sempre**, più di prima. Vale l'aiuto dopo tre sconfitte del [punto 6](#6-aiuti-per-chi-è-in-difficoltà); se nelle prove scoraggia, si parte da 12 minuti.

**Come si distribuiscono**, dal *seed*: prima i 2 bonus di tempo di ogni stanza, poi le batterie, poi tutto il resto a caso nei mobili rimasti.

## 4. La batteria basta?

| Tacche disponibili | Livello 1 |
| --- | --- |
| All'inizio | 4 |
| Dai mobili | 12 |
| Ricarica da sola, in circa 15 minuti nelle stanze | da 45, senza batterie trovate, a circa 100 |

Un colpo di pistola svuota la batteria, e più era carica più il robot resta spento: con la ricarica la batteria non finisce più per sempre, ma si può restare a secco nel momento sbagliato. La capienza di 6 tacche impedisce di accumularle. **Da provare:** quanto si aspetta tra un colpo e l'altro.

## 5. Punteggio

| Voce | Punti |
| --- | --- |
| Ogni frammento trovato | 100 |
| Ogni secondo rimasto alla trasmissione | 1 |

Chi perde ottiene solo i punti dei frammenti, quindi al massimo 1.200. Chi vince parte da 1.200 e aggiunge il tempo. I record sono separati per livello e per agente.

## 6. Aiuti per chi è in difficoltà

- **Dopo una sconfitta** si vede quanto si era vicini, per esempio *10 frammenti su 12*, e si riparte con un tocco.
- **Dopo 3 sconfitte di fila** si possono accettare 5 minuti in più. Vale in [ogni livello](15-livelli-e-progressione.md#4-difficile-mai-impossibile).
- **La prima stanza** affacciata sul pozzo di partenza, nella prima partita in assoluto, è sempre *Protocollo*, la più facile.

## 7. Cosa cambiare se non funziona

Un solo valore alla volta, in quest'ordine:

| Se succede questo | Prima si prova | Poi |
| --- | --- | --- |
| Si perde troppo spesso | Cattura da 60 a 45 secondi | 5 minuti in più |
| Si vince senza tensione | 5 minuti in meno | Robot più veloci, [mai oltre 3 caselle al secondo](15-livelli-e-progressione.md#4-difficile-mai-impossibile) |
| Cercare annoia | Ricerca da 3 a 2,5 secondi | Meno mobili vuoti |
| La pistola resta inutilizzata | Ricarica da 20 a 15 secondi | Batteria piena a inizio livello |
| Si viene catturati sempre dopo essere stati visti | Inseguimento da 4,5 a 4 caselle al secondo | Mezzo secondo di avviso in più |
| La pistola risolve tutto | Ricarica da 20 a 30 secondi | EMP da 2,5 a 2 secondi per tacca |

**Un solo posto per i numeri.** I valori già in uso nel [prototipo](20-prototipo.md) stanno tutti in `Tuning.kt`, in `:core`: per correggere il bilanciamento si cambia un numero lì. Un file di dati separato servirà solo se arriveranno più livelli di difficoltà.

## 8. Come si misura

Dalla fase 5, a fine partita una schermata visibile **solo nelle versioni di prova** mostra: durata, catture per stanza, mobili aperti, tacche usate, tempo sul cifrario. Il tester può mandare uno screenshot. L'app non invia nulla, quindi non servono server né consensi.

Con **10 partite vere** si sostituiscono le ipotesi del punto 1 e si ricalcolano i limiti. Vale la regola già scritta: il limite deve lasciare almeno un quarto di tempo in più della durata media di una partita vinta.

## 9. Limiti di questa analisi

- I tre giocatori sono inventati: i risultati valgono come ordine di grandezza.
- I robot entrano solo nel numero di catture, non sono simulati uno per uno.
- Le 16 stanze nuove possono essere più lente delle 6 note.
- L'inseguimento e l'arrampicata non sono nei calcoli: il primo allunga la partita, la seconda la accorcia.
- L'effetto dei poteri non è calcolato.
