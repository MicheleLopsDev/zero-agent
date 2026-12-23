# Il cifrario

*Scritto il 23 dicembre 2026.* Come si trovano i 12 frammenti e come si uniscono per aprire la sala trasmissioni.

## In breve

| Cosa | Stato |
| --- | --- |
| 12 frammenti, in ogni livello | Deciso |
| 4 dischi con 3 anelli ciascuno, da ruotare finché le linee combaciano | Deciso |
| Valori, aiuti e regole descritti qui | Proposta, da provare giocando |

Il rompicapo è originale: non riprende le schede perforate di Impossible Mission. Evita anche il suo difetto principale, cioè un puzzle finale complesso, poco spiegato e con pezzi che combaciano in modo ingannevole.

## 1. L'idea

Il cifrario è fatto di **4 dischi**, come quelli delle vecchie macchine cifranti. Ogni disco ha una cornice fissa e **3 anelli**. Ogni anello è un frammento.

Sugli anelli sono incise delle linee che si interrompono ai bordi. Il giocatore ruota gli anelli finché le linee proseguono senza interruzioni dalla cornice al centro. A quel punto il disco si accende e rivela una riga dei piani.

| Disco | Riga rivelata nel livello 1 |
| --- | --- |
| **Luogo** | *Baia dei Porci, costa sud di Cuba* |
| **Data** | *17 aprile 1961* |
| **Forze** | *Circa 1.400 uomini* |
| **Unità** | *Brigata 2506* |

Sono i [fatti storici](06-ambientazione-e-missione.md#2-quando-si-svolge-la-missione) già verificati. Nei [livelli successivi](15-livelli-e-progressione.md) i quattro dischi rivelano invece righe del dossier di quel livello.

## 2. Come si trovano i frammenti

1. I 12 frammenti si ottengono finendo le stanze, cioè [sbloccandone tutti i terminali](08-stanze-mappa-e-robot.md#8-lagente-rivale-nelle-stanze). Nel livello 1 sono 2 per stanza (proposta).
2. Un frammento trovato va **da solo al suo posto**: disco e anello giusti. Non si può sbagliare abbinamento.
3. La barra in alto mostra quanti ne sono stati trovati, per esempio `7/12`.
4. Un frammento trovato non si perde mai, nemmeno dopo una cattura.
5. I [terminali mappa](08-stanze-mappa-e-robot.md#5-terminali-mappa) indicano in quali stanze ne mancano, lo Scanner quali mobili sono pieni.

## 3. Come si uniscono

- **Dove:** dalla console, quindi solo in corridoi e ascensori. Qui non ci sono robot.
- **Tempo:** continua a scorrere. Decidere quando fermarsi a risolvere fa parte della strategia.
- **Comando:** si trascina un anello con il dito, o si tocca per farlo avanzare di uno scatto. Gli anelli hanno **8 posizioni**.
- **Ordine:** dall'esterno verso l'interno. Il primo anello si allinea alla cornice, il secondo al primo, il terzo al secondo.
- **Conferma:** quando un anello è giusto si blocca con uno scatto, un suono e una breve vibrazione.
- **Dischi incompleti:** si possono già allineare gli anelli trovati, se quello più esterno è a posto. Un anello troppo interno aspetta il suo turno.
- **Errori:** nessuna penalità. Si perde solo il tempo usato.

Con tutti e 4 i dischi accesi si apre la sala trasmissioni, e la console ne mostra la posizione. Non ci sono codici da ricordare o da scrivere.

## 4. Una sola soluzione, sempre

Ogni bordo tra due anelli ha 8 punti e **3 linee** lo attraversano. Con 3 linee su 8 punti nessuna rotazione riporta il disegno su se stesso, quindi c'è una sola posizione giusta.

| Verifica fatta con uno script di prova | Risultato |
| --- | --- |
| Tutti i disegni possibili con 3 linee su 8 punti | 56, nessuno ambiguo |
| 2.000 dischi casuali completi, provando tutte le 512 combinazioni di rotazione | Sempre una sola soluzione |
| Tutti i disegni possibili con 5 linee su 12 punti, per la versione difficile | 792, nessuno ambiguo |

Disegni e rotazioni iniziali nascono dal *seed* della partita. Alla partenza nessun anello è già nella posizione giusta. Quando ci sarà il codice, questi controlli diventano test automatici in `:core`.

## 5. Imparare e chiedere aiuto

**Prima volta.** Quando si apre la console con il primo frammento utile compare una sola frase: *Ruota l'anello finché le linee continuano.* L'anello mostra una freccia, che sparisce al primo tocco.

**Suggerimento.** Un pulsante allinea da solo un anello già trovato e costa **1 minuto**, come una cattura. Così nessuno resta bloccato alla fine della partita, il problema che nel 1984 fece arrendere molti giocatori.

**Leggibilità:**

- le linee sono spesse e si distinguono per forma, non solo per colore: vanno bene anche per chi non distingue i colori;
- ogni disco occupa quasi tutta l'altezza dello schermo e si passa dall'uno all'altro con due frecce;
- la zona da toccare di ogni anello è larga almeno 48 dp.

## 6. Quanto dura

Stima da verificare: 30-45 secondi per disco, quindi **2-3 minuti in tutto** su un livello di 20. Il cifrario è una pausa di ragionamento tra le stanze, non un secondo gioco.

## 7. Nei livelli successivi

| | Livelli 1 e 2 | Livelli 3 e 4 |
| --- | --- | --- |
| Posizioni di ogni anello | 8 | 12 |
| Linee su ogni bordo | 3 | 5 |
| Costo del suggerimento | 1 minuto | 1 minuto |

Cambiano solo due numeri: regole e schermata restano le stesse.

## 8. Cosa si salva

Bastano pochi dati nella [partita in corso](15-livelli-e-progressione.md#7-cosa-si-salva): il *seed*, i frammenti trovati e la posizione attuale di ogni anello. I disegni si ricreano dal *seed*.

## 9. Alternative considerate

| Soluzione | Pro | Contro |
| --- | --- | --- |
| **Dischi da ruotare** (scelta) | Originale, adatta al touch, una sola soluzione, coerente con lo spionaggio | Una schermata in più da costruire |
| Unione automatica | Nessun lavoro in più, ritmo sempre veloce | Il cifrario diventa una semplice raccolta di oggetti |
| Tessere da spostare | Familiare | Più lente da risolvere e più scomode su uno schermo piccolo |

**Deciso dal maintainer il 23 dicembre 2026:** dischi da ruotare.

## 10. Da provare

- Si capisce cosa fare senza leggere istruzioni?
- Il tempo che scorre rende il rompicapo teso o fastidioso?
- Quante volte si usa il suggerimento in una partita?
- Otto posizioni sono troppo facili?
