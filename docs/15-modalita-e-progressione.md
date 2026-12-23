# Modalità e progressione

*Scritto il 23 dicembre 2026.* Le due modalità del gioco, cosa resta tra una partita e l'altra e come cresce la difficoltà.

*Qui non ci sono anticipazioni: la trama completa e i finali si scoprono giocando.*

## In breve

| Cosa | Stato |
| --- | --- |
| Ci sono due modalità; la seconda si sblocca dopo la prima partita | Deciso |
| Nella seconda la difficoltà aumenta e gli strumenti trovati restano | Deciso |
| Ogni volta che si finisce si scopre una parte della storia | Deciso |
| "Finire" significa **vincere**, anche per sbloccare la seconda modalità | Interpretazione dell'assistente |
| Nomi, numero di parti e valori descritti qui | Proposta |

La seconda modalità **non è nell'MVP**: arriva nella fase 7. L'MVP deve solo salvare i dati in modo da poterla aggiungere ([punto 7](#7-cosa-si-salva)).

## 1. Le due modalità

I nomi sono provvisori.

| | Prima: *Operazione Zero* | Seconda: *Dossier Speciale* |
| --- | --- | --- |
| Disponibile | Da subito | Dopo la prima vittoria |
| Obiettivo | Trasmettere i piani dello sbarco | Ricostruire un dossier in 4 missioni |
| Strumenti | EMP, più quelli trovati nella partita | EMP, più tutti quelli già trovati nella modalità |
| Alla fine della partita | Gli strumenti si perdono | Gli strumenti restano |
| Difficoltà | Sempre uguale | Cresce a ogni missione |
| Si perde | A tempo scaduto | A tempo scaduto, ma i progressi restano |

Il ciclo di gioco è lo stesso: 12 stanze estratte, 12 frammenti, stanza finale. Cambiano solo i numeri, le stanze estratte e i robot, quindi non serve un secondo gioco da programmare.

## 2. La progressione

**Proposta: 4 parti del dossier, quindi 4 missioni da vincere.** Con partite di 40 minuti fanno circa 3 ore, più la prima modalità e i tentativi falliti.

| Missione | Strumento nuovo da trovare | Alla vittoria |
| --- | --- | --- |
| 1 | Uno, a caso | Prima parte del dossier |
| 2 | Uno, a caso tra i rimasti | Seconda parte |
| 3 | Uno, a caso tra i rimasti | Terza parte |
| 4 | L'ultimo | Quarta parte e conclusione della storia |

- Si comincia con il solo EMP: gli strumenti trovati nella prima modalità non passano nella seconda.
- **Un solo strumento nuovo per missione.** Se ne potessero trovare quattro insieme, la crescita finirebbe subito.
- Se si vince senza averlo trovato, nella missione successiva ce ne sono due.
- Lo strumento resta **dal momento in cui si trova**, anche se poi si perde.
- Alla fine si può rigiocare la missione 4 per il record o ricominciare il dossier da capo.

## 3. Come cresce la difficoltà

**Proposta**, con valori di partenza:

| | Prima modalità | Missione 1 | Missione 2 | Missione 3 | Missione 4 |
| --- | --- | --- | --- | --- | --- |
| Tempo | 40 min | 40 min | 38 min | 36 min | 34 min |
| Velocità dei robot, caselle al secondo | 2,5 | 2,5 | 2,6 | 2,7 | 2,8 |
| Comportamenti dei robot | Pattuglia, sentinella | Pattuglia, sentinella | Più inseguitore | Più raggio | Tutti |
| Tacche di batteria all'inizio | 4 | 4 | 4 | 3 | 3 |
| Stanze: movimento / uno strumento / due strumenti | 3 / 7 / 2 | 2 / 6 / 4 | 1 / 6 / 5 | 1 / 5 / 6 | 0 / 4 / 8 |

Una cattura costa sempre 1 minuto: con meno tempo a disposizione pesa già di più.

La batteria è quella [unica per tutti gli strumenti](14-abilita-e-strumenti.md#2-energia).

## 4. Difficile, mai impossibile

La difficoltà **non tocca** piante, montacarichi e salti: ogni stanza resta completabile come nella prima modalità, anche senza strumenti. Valgono inoltre questi limiti:

1. **Robot mai oltre 3 caselle al secondo.** Nelle stanze dell'MVP il mobile sorvegliato più scomodo resta libero 3,6 secondi con robot a 2,5, 3,2 secondi a 2,8 e 3 secondi esatti a 3. Una ricerca ne richiede 3.
2. **Comportamenti ammessi stanza per stanza.** Inseguitore e raggio si usano solo dove il controllo conferma che si può passare.
3. **Il tempo si misura.** Prima di fissare i valori si registrano partite vere. Il limite di ogni missione deve lasciare almeno un quarto di tempo in più rispetto a una partita vinta media.
4. **Il controllo di completabilità** è lo stesso della prima modalità ([regole](08-stanze-mappa-e-robot.md#7-controllo-di-risolvibilità)) e vale per ogni missione.

Se un giocatore perde la stessa missione 3 volte, può accettare **5 minuti in più**. È un aiuto facoltativo e la parte del dossier si sblocca lo stesso.

## 5. Perché non diventa troppo facile

Con tutti e 5 gli strumenti il gioco potrebbe perdere tensione. Quattro contrappesi:

- **Gli strumenti restano, la batteria no.** Ogni missione riparte da 3 o 4 tacche: avere cinque strumenti dà più scelta, non più usi.
- **I terminali danno meno.** Con 12 terminali: 1 strumento, 3 mappe, 4 batterie e 4 che rimettono solo a posto i montacarichi.
- **Le stanze sono più complesse**, con più combinazioni.
- **I robot cambiano**, quindi le abitudini della prima modalità non bastano.

Se nelle prove non basta, c'è una misura di riserva: portare al massimo 3 strumenti per missione, scelti prima di partire.

## 6. Quando si perde

| Cosa | Dopo una sconfitta nella seconda modalità |
| --- | --- |
| Strumenti trovati | Restano |
| Parti del dossier già sbloccate | Restano |
| Missione in corso | Si ripete, con un bunker nuovo |
| Frammenti e batteria | Si perdono |

Una sconfitta fa quindi perdere la partita, mai il percorso. La schermata è breve, *PARTE NON RECUPERATA*, e propone subito un altro tentativo.

## 7. Cosa si salva

Tre blocchi piccoli e separati, nello stesso DataStore ([Architettura](10-architettura.md#6-dati-e-salvataggi)):

| Blocco | Contenuto | Nell'MVP |
| --- | --- | --- |
| **Partita in corso** | Versione, modalità, missione, seed, tempo, posizione, frammenti, strumenti, energia, mobili e terminali usati | Sì, con modalità sempre uguale alla prima |
| **Progressi** | Versione, numero di vittorie, strumenti conservati, parti del dossier | Sì, ma si usa solo il numero di vittorie |
| **Record e impostazioni** | Miglior punteggio per modalità, volume, comandi | Sì |

Regole:

- **La seconda modalità è sbloccata se c'è almeno una vittoria.** Non serve un dato apposta, e chi ha già vinto con una versione precedente la trova aperta.
- Le parti del dossier sono un numero da 0 a 4: indica anche la missione da giocare.
- I dati mancanti hanno un valore predefinito, così un salvataggio dell'MVP si legge anche dopo.
- A fine partita, progressi e chiusura della partita si scrivono **insieme**: se l'app si chiude in quel momento, non si perde e non si conta due volte la vittoria.
- C'è **una sola partita in corso**. Iniziarne un'altra chiede conferma.

## 8. La storia

- Ogni parte è una pagina di dossier con righe cancellate in nero. A ogni vittoria le cancellature di quella pagina spariscono. Il dossier si rilegge dal menu.
- I contenuti sono inventati e ispirati a fatti veri. Come si tengono separati è in [Fatti e immagini](16-fatti-e-immagini.md#1-vero-e-inventato-sempre-separati).
- Nessuna persona reale compare nel dossier; niente attentati né vittime.
- Che cosa si scopre, e come finisce, lo racconta il gioco.

## 9. Da provare

- Quattro missioni sono poche, giuste o ripetitive?
- Un solo strumento nuovo per missione dà abbastanza soddisfazione?
- La missione 4 è vinta da chi ha già vinto le prime tre, in pochi tentativi?
- Con cinque strumenti la batteria basta a tenere viva la scelta?
