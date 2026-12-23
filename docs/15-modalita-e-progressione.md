# Modalità e progressione

*Scritto il 23 dicembre 2026.* Le due modalità del gioco, cosa resta tra una partita e l'altra e come si arriva al vero finale.

## In breve

| Cosa | Stato |
| --- | --- |
| Ci sono due modalità; la seconda si sblocca dopo la prima partita | Deciso |
| Nella seconda la difficoltà aumenta e gli strumenti trovati restano | Deciso |
| Ogni volta che si finisce si sblocca una parte dei piani speciali USA, fino al vero finale | Deciso |
| "Finire" significa **vincere**, anche per sbloccare la seconda modalità | Interpretazione dell'assistente |
| Nomi, numero di parti, valori, trama e finale descritti qui | Proposta |

La seconda modalità **non è nell'MVP**: arriva nella fase 7. L'MVP deve solo salvare i dati in modo da poterla aggiungere ([punto 7](#7-cosa-si-salva)).

## 1. Le due modalità

I nomi sono provvisori.

| | Prima: *Operazione Zero* | Seconda: *Dossier Speciale* |
| --- | --- | --- |
| Disponibile | Da subito | Dopo la prima vittoria |
| Obiettivo | Trasmettere i piani dello sbarco | Ricostruire un piano segreto in 4 missioni |
| Strumenti | EMP, più quelli trovati nella partita | EMP, più tutti quelli già trovati nella modalità |
| Alla fine della partita | Gli strumenti si perdono | Gli strumenti restano |
| Difficoltà | Sempre uguale | Cresce a ogni missione |
| Si perde | A tempo scaduto | A tempo scaduto, ma i progressi restano |
| Finale | Vittoria storica o sconfitta ucronica | Il vero finale |

Il ciclo di gioco è lo stesso: 12 stanze estratte, 12 frammenti, stanza finale. Cambiano solo i numeri, le stanze estratte e i robot, quindi non serve un secondo gioco da programmare.

## 2. La progressione

**Proposta: 4 parti dei piani, quindi 4 missioni da vincere.** Con partite di 40 minuti fanno circa 3 ore, più la prima modalità e i tentativi falliti.

| Missione | Strumento nuovo da trovare | Alla vittoria |
| --- | --- | --- |
| 1 | Uno, a caso | Prima parte del piano |
| 2 | Uno, a caso tra i rimasti | Seconda parte |
| 3 | Uno, a caso tra i rimasti | Terza parte |
| 4 | L'ultimo | Duello con l'Agente X, quarta parte e vero finale |

- Si comincia con il solo EMP: gli strumenti trovati nella prima modalità non passano nella seconda.
- **Un solo strumento nuovo per missione.** Se ne potessero trovare quattro insieme, la crescita finirebbe subito.
- Se si vince senza averlo trovato, nella missione successiva ce ne sono due.
- Lo strumento resta **dal momento in cui si trova**, anche se poi si perde.
- Dopo il vero finale si può rigiocare la missione 4 per il record o ricominciare il dossier da capo.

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

La riga della batteria vale se si sceglie la [batteria unica](14-abilita-e-strumenti.md#2-energia); con un altro sistema si riducono le cariche o si allunga la ricarica.

## 4. Difficile, mai impossibile

La difficoltà **non tocca** piante, montacarichi e salti: ogni stanza resta completabile come nella prima modalità, anche senza strumenti. Valgono inoltre questi limiti:

1. **Robot mai oltre 3 caselle al secondo.** Nelle stanze dell'MVP il mobile sorvegliato più scomodo resta libero 3,6 secondi con robot a 2,5, 3,2 secondi a 2,8 e 3 secondi esatti a 3. Una ricerca ne richiede 3.
2. **Comportamenti ammessi stanza per stanza.** Inseguitore e raggio si usano solo dove il controllo conferma che si può passare.
3. **Il tempo si misura.** Prima di fissare i valori si registrano partite vere. Il limite di ogni missione deve lasciare almeno un quarto di tempo in più rispetto a una partita vinta media.
4. **Il controllo di completabilità** è lo stesso della prima modalità ([regole](08-stanze-mappa-e-robot.md#7-controllo-di-risolvibilità)) e vale per ogni missione.

Se un giocatore perde la stessa missione 3 volte, può accettare **5 minuti in più**. È un aiuto facoltativo e la parte del piano si sblocca lo stesso.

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
| Parti del piano già sbloccate | Restano |
| Missione in corso | Si ripete, con un bunker nuovo |
| Frammenti e batteria | Si perdono |

Una sconfitta fa quindi perdere la partita, mai il percorso. La schermata è breve, *PARTE NON RECUPERATA*, e propone subito un altro tentativo. Il finale con l'invasione di Cuba resta solo nella prima modalità.

## 7. Cosa si salva

Tre blocchi piccoli e separati, nello stesso DataStore ([Architettura](10-architettura.md#6-dati-e-salvataggi)):

| Blocco | Contenuto | Nell'MVP |
| --- | --- | --- |
| **Partita in corso** | Versione, modalità, missione, seed, tempo, posizione, frammenti, strumenti, energia, mobili e terminali usati | Sì, con modalità sempre uguale alla prima |
| **Progressi** | Versione, numero di vittorie, strumenti conservati, parti del piano | Sì, ma si usa solo il numero di vittorie |
| **Record e impostazioni** | Miglior punteggio per modalità, volume, comandi | Sì |

Regole:

- **La seconda modalità è sbloccata se c'è almeno una vittoria.** Non serve un dato apposta, e chi ha già vinto con una versione precedente la trova aperta.
- Le parti del piano sono un numero da 0 a 4: indica anche la missione da giocare.
- I dati mancanti hanno un valore predefinito, così un salvataggio dell'MVP si legge anche dopo.
- A fine partita, progressi e chiusura della partita si scrivono **insieme**: se l'app si chiude in quel momento, non si perde e non si conta due volte la vittoria.
- C'è **una sola partita in corso**. Iniziarne un'altra chiede conferma.

## 8. La trama

### I fatti reali

| Data | Fatto | Fonte |
| --- | --- | --- |
| 30 novembre 1961 | Il presidente Kennedy autorizza un progetto segreto per rovesciare il governo cubano: è l'operazione *Mongoose* | [Dipartimento di Stato, documento 278](https://history.state.gov/historicaldocuments/frus1961-63v10/d278) |
| 13 marzo 1962 | I capi militari presentano al ministro della Difesa una serie di pretesti per giustificare un intervento: è *Northwoods* | [National Security Archive](https://nsarchive2.gwu.edu/news/20010430) |
| 1962 | Mongoose prevede anche propaganda, radio e aiuti ai gruppi di opposizione, e punta all'ottobre 1962 | [Dipartimento di Stato](https://history.state.gov/milestones/1961-1968/bay-of-pigs); [programma del 20 febbraio 1962](https://history.state.gov/historicaldocuments/frus1961-63v10-12mSupp/d279) |
| Ottobre 1962 | L'intervento non avviene e Mongoose viene sospesa con la crisi dei missili | [Dipartimento di Stato](https://history.state.gov/milestones/1961-1968/bay-of-pigs) |

### Nel gioco

**Proposta.** I piani speciali sono un documento **immaginario**, il *Piano Meridiana*, ispirato a questi fatti. Dopo lo sbarco fallito, Zero torna quattro volte nell'archivio, che nel frattempo è stato rafforzato.

| Missione | Quando | Parte del piano | Cosa scopre |
| --- | --- | --- | --- |
| 1 | Dicembre 1961 | **L'ordine** | Lo sbarco non era la fine: esiste un secondo piano |
| 2 | Marzo 1962 | **Il pretesto** | L'incidente da inventare per giustificare l'intervento |
| 3 | Agosto 1962 | **La voce** | Una radio che finge di trasmettere dall'isola, per preparare il terreno |
| 4 | Inizio ottobre 1962 | **La data** | Il giorno previsto, custodito dall'Agente X |

Ogni parte è una pagina di dossier con righe cancellate in nero. A ogni vittoria le cancellature di quella pagina spariscono. Il dossier si rilegge dal menu. Testi, fatti storici e immagini sono in [Trama e dossier](16-trama-e-dossier.md).

Dal settembre 1961 l'edificio di Langley non è più vuoto: l'archivio sotterraneo resta sconosciuto a chi lavora sopra, quindi si continuano a incontrare solo robot.

### Attenzioni

- Nessuna persona reale compare nel piano, e nomi e dettagli sono inventati.
- Il pretesto resta generico: niente attentati né vittime, per rispettare il tono non violento.
- Una riga all'avvio, nel dossier e nella scheda dello store dice che il Piano Meridiana è immaginario.

## 9. Il vero finale

**Proposta:** nella missione 4, completato il cifrario, la stanza finale non è vuota. L'**Agente X**, la [rivale americana di Zero](06-trama-e-finali.md#7-i-due-agenti), cerca di cancellare l'ultima pagina, e parte il [duello](07-gameplay-e-gadget.md#7-scontro-finale-con-lagente-x) d'astuzia, senza violenza. È l'unico duello del gioco: nella prima modalità la partita finisce sempre con la trasmissione.

- **Se si vince**, il Piano Meridiana arriva a Mosca completo e l'intervento non avviene mai. È di nuovo l'esito storico: nella realtà l'intervento previsto per l'ottobre 1962 non ci fu.
- **L'ultima schermata** mostra l'Agente Zero di spalle che esce dal bunker, con una data: *OTTOBRE 1962*. Segue un [epilogo](16-trama-e-dossier.md#3-i-finali) con una foto vera, all'inizio della crisi dei missili.
- **Se il tempo scade durante il duello**, vale la regola del [punto 6](#6-quando-si-perde): si ripete la missione.

Il duello avrà un documento dedicato prima della fase 7.

## 10. Da provare

- Quattro missioni sono poche, giuste o ripetitive?
- Un solo strumento nuovo per missione dà abbastanza soddisfazione?
- La missione 4 è vinta da chi ha già vinto le prime tre, in pochi tentativi?
- Con cinque strumenti la batteria basta a tenere viva la scelta?
