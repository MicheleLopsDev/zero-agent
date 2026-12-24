# Livelli e progressione

*Riscritto il 23 dicembre 2026.* Un'avventura sola in 4 livelli: cosa resta tra uno e l'altro, come cresce la difficoltà, cosa si salva. Sostituisce le due modalità previste prima.

*Qui non ci sono anticipazioni: la trama completa si scopre giocando.*

## In breve

| Cosa | Stato |
| --- | --- |
| 4 livelli, ognuno con le proprie stanze | Deciso |
| Il primo ha le 6 stanze del [prototipo](20-prototipo.md) e si gioca con Zero | Deciso |
| Dopo il primo si sceglie se continuare con Zero o con un secondo agente | Deciso |
| 22 stanze divise in 6, 5, 5 e 6, più quella finale | Deciso |
| Circa 20 minuti a livello | Deciso, numeri da provare |
| Un potere nuovo per livello, che poi si può trovare sempre | Deciso; quali sono è una proposta |
| Se si perde si ripete solo quel livello | Deciso |
| I due agenti hanno abilità diverse. Zero è il più facile | Deciso |
| Valori e dettagli descritti qui | Proposta |

L'**MVP è il livello 1**. Il [livello 2](22-stanze-del-livello-2.md), il [livello 3](23-stanze-del-livello-3.md) e il [livello 4](24-stanze-del-livello-4.md) sono già nel prototipo.

## 1. I livelli

| | Livello 1 | Livello 2 | Livello 3 | Livello 4 |
| --- | --- | --- | --- | --- |
| Agente | Zero | A scelta | Quello scelto | Quello scelto |
| Stanze nuove | 6, già disegnate | 5 | 5 | 6 |
| Bonus nuovo | Scudo, Rampino, Disturbo radio | Scanner | Esca | Passe-partout |
| Si chiude con | Cifrario e sala trasmissioni | Cifrario e sala finale | Cifrario e sala finale | Conclusione della storia |

- **Il ciclo è sempre lo stesso:** ascensore, stanze, 12 frammenti, cifrario, stanza finale. Cambiano stanze, robot e numeri.
- **Le stanze sono fisse per livello**; la loro posizione nel bunker e i contenuti cambiano a ogni tentativo. Non c'è più l'estrazione di 12 stanze su 22.
- **La scelta dell'agente si fa una volta sola**, alla fine del livello 1, e la schermata dice chiaramente la differenza: Zero *normale*, l'altro *esperto*.
- **Finita l'avventura** si può rigiocare un livello qualsiasi, per il record, o ripartire dal livello 2 con l'altro agente.

Durata totale: circa 80 minuti senza errori, da 2 a 3 ore con i tentativi falliti. È una stima.

## 2. I due agenti

| | Zero | Secondo agente |
| --- | --- | --- |
| Carattere | Affronta: spegne i robot, scappa, si arrampica | Evita: non affronta i robot |
| Difficoltà | Normale | Esperto |
| Tempo a disposizione | Uguale | Uguale |

- **Non sono equilibrati, ed è voluto.** Evitare e aspettare costa tempo.
- **Stesse stanze per entrambi**, con due percorsi dove serve. Il livello 1 è solo di Zero, quindi le stanze già disegnate non cambiano.
- **Il controllo automatico si fa due volte**, una per agente: nessuno dei due può fare tutto ciò che fa l'altro. Le 6 stanze del livello 1 si completano già con tutti e due, anche a batteria scarica.
- **In prova, provvisorio:** durante le prove il secondo agente si può scegliere già all'avvio del [prototipo](20-prototipo.md#il-secondo-agente-in-prova), nelle stanze del livello 1.
- Le abilità di Zero sono in [Abilità e poteri](14-abilita-e-strumenti.md). Quelle del secondo agente si scoprono giocando.

## 3. Come cresce la difficoltà

**Proposta**, con valori di partenza:

| | Livello 1 | Livello 2 | Livello 3 | Livello 4 |
| --- | --- | --- | --- | --- |
| Tempo iniziale, il resto si trova [nei mobili](18-bilanciamento.md#3-cosa-cè-nei-mobili) | 9 min | 9 min | 8 min | 7 min |
| Durata massima | 25 min | 25 min | 24 min | 23 min |
| Ronda dei robot, caselle al secondo | 2,5 | 2,5 | 2,7 | 2,8 |
| Inseguimento, caselle al secondo | 4,5 | 4,5 | 4,8 | 5 |
| Comportamenti nuovi | [Ronda e inseguimento](08-stanze-mappa-e-robot.md#6-robot) | Sentinella | Raggio | Tutti insieme |
| Tacche di batteria all'inizio | 4 | 4 | 3 | 3 |

L'agente corre a 6 caselle al secondo: scappare resta sempre possibile.

## 4. Difficile, mai impossibile

1. **Ronda mai oltre 3 caselle al secondo, inseguimento mai oltre 5.**
2. **Ogni stanza si completa senza bonus**, con le sole doti dell'agente che si usa.
3. **Il tempo si misura.** Il limite di un livello deve lasciare almeno un quarto di tempo in più rispetto a una partita vinta media.
4. **Il [controllo di completabilità](08-stanze-mappa-e-robot.md#7-controllo-di-risolvibilità)** vale per ogni livello e per ogni agente.

Dopo 3 sconfitte di fila si possono accettare **5 minuti in più**, già nel prototipo. È facoltativo e non cambia la storia.

## 5. Perché non diventa troppo facile

- **I bonus si usano una volta** e se ne tiene uno solo. La batteria riparte da 3 o 4 tacche a ogni livello.
- **Un solo tipo nuovo per livello**, sempre nello stesso ordine: ogni livello può insegnarlo e poi metterlo alla prova.
- **Le stanze sono più complesse** e i robot cambiano.

## 6. Quando si perde

| Cosa | Dopo una sconfitta |
| --- | --- |
| Livelli già finiti, agente scelto | Restano |
| Tipi di bonus già visti | Si possono ancora trovare |
| Livello in corso | Si ripete, con posizioni e contenuti nuovi |
| Frammenti, batteria e bonus in mano | Si perdono |

## 7. Cosa si salva

Tre blocchi piccoli e separati, nello stesso DataStore ([Architettura](10-architettura.md#6-dati-e-salvataggi)):

| Blocco | Contenuto | Nell'MVP |
| --- | --- | --- |
| **Livello in corso** | Tutto lo stato della partita, compresi stanza, robot e cifrario: si riprende dal punto esatto | **Fatto** |
| **Progressi** | Livelli finiti | **Fatto** |
| **Record e impostazioni** | Miglior punteggio per livello e agente, volume, comandi | Record e comandi fatti, il volume da fare |

- Si salva da solo entrando e uscendo da ogni stanza, dopo una cattura, quando l'app va in secondo piano e chiudendo la finestra del PC. Riaprendo il gioco si riparte dalla pausa. Una partita finita si cancella.
- I dati mancanti hanno un valore predefinito: un salvataggio dell'MVP si legge anche dopo.
- A fine livello, progressi e chiusura del livello si scrivono **insieme**: se l'app si chiude in quel momento, la vittoria non si perde e non si conta due volte.
- C'è **una sola avventura in corso**. Con *Nuova partita* si torna alla schermata iniziale, e quella in corso si perde solo quando si inizia l'altra.

## 8. La storia

- A ogni livello finito si legge una pagina di dossier con righe cancellate in nero, che si scoprono. Il dossier si rilegge dal menu.
- I contenuti sono inventati e ispirati a fatti veri. Come si tengono separati è in [Fatti e immagini](16-fatti-e-immagini.md#1-vero-e-inventato-sempre-separati).
- Nessuna persona reale compare nel dossier; niente attentati né vittime.
- Che cosa si scopre, e come finisce, lo racconta il gioco.

## 9. Da provare

- Venti minuti a livello sono giusti con 5 stanze invece di 6?
- Un solo bonus nuovo per livello dà abbastanza soddisfazione?
- Chi sceglie il secondo agente riesce a finire il livello 2 in pochi tentativi?
