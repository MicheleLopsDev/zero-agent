# Decisioni da rivedere

*Scritto il 24 dicembre 2026.* Il maintainer ha chiesto di proseguire fino alla fine e di giudicare dopo. Questo è l'elenco completo di quelle prese dall'assistente. **Sono tutte modificabili**: quasi sempre basta un numero in `Tuning.kt` o una riga in `rooms.json`.

*Qui non ci sono anticipazioni sulla storia.*

## In breve

Quelle che contano di più, da giudicare giocando la [versione di prova](30-uscita.md#1-le-due-versioni):

1. **Tempi più stretti in tutti i livelli:** 6 minuti nel primo, 6 e mezzo negli altri, 45 secondi per bonus.
2. **5 minuti in più dopo tre sconfitte di fila**, facoltativi.
3. **Agente con il pad in ascensore**, solo dove lo schermo è abbastanza largo.
4. **Piante e nomi delle stanze** dei livelli 2, 3 e 4.
5. **Percorso finale in 2 minuti.**

Quello che invece deve **fare** il maintainer dopo l'uscita è nel [documento 30](30-uscita.md#4-dopo-la-100).

## 1. Bilanciamento

| Scelta | Perché | Alternativa |
| --- | --- | --- |
| Livello 1: 6 minuti e bonus da 45 secondi, non 9 e 75 | Il maintainer l'ha trovato davvero troppo facile. [Misure](32-correzioni-dopo-la-rc5.md#5-il-tempo) | 5 minuti, più teso |
| Livelli 2, 3 e 4: 6 minuti e mezzo, stessi bonus | Con i tempi di prima sarebbero diventati più facili del primo | Lasciarli a 9, 8 e 7 |
| Agente X con lo stesso tempo di Zero | Impiega quanto lui e non ha la pistola EMP | Meno tempo solo per lei |
| 5 minuti in più dopo 3 sconfitte di fila; il conto si azzera vincendo | Il giocatore alla prima partita vince molto poco dal livello 2 in poi | Cattura da 60 a 45 secondi, per tutti |
| I 5 minuti di aiuto non danno punti per il record | Altrimenti perdere tre volte converrebbe | Contarli, o non salvare il record |
| Spostati 6 mobili e un terminale nei livelli 3 e 4 | Erano quasi sempre sotto gli occhi di un robot | |
| Lasciati 5 mobili difficili nel livello 1 | Si aprono, ma servono due passaggi | Spostarli, o rallentare quei robot |

Numeri e metodo: [Bilanciamento](18-bilanciamento.md#10-le-misure-sulle-stanze-vere).

## 2. Ascensore e animazioni

| Scelta | Perché | Alternativa |
| --- | --- | --- |
| L'agente è nella cabina, a sinistra, con il pad; la mappa grande è lo schermo del pad | È l'idea del maintainer, e le stanze restano grandi da toccare | Pad più piccolo tra le mani |
| Sotto i 640 punti di larghezza si vede solo la mappa | Sugli schermi piccoli i nomi delle stanze non ci starebbero | Agente più piccolo |
| Gli avvisi scendono in basso quando l'agente è sul piano più alto | Gli coprivano la testa | Avvisi più piccoli |
| Fermo da 4 secondi: Zero batte il piede, X si sistema il vestito | Abbastanza da non disturbare chi sta solo pensando | Un altro tempo |
| Sotto i 2 minuti: attesa dopo 1,5 secondi e gesti tre volte più rapidi, anche in ascensore | Più nervosi quando il tempo stringe | Una soglia diversa |

## 3. Livelli 3 e 4

| Scelta | Dettagli |
| --- | --- |
| Piante, nomi delle stanze e righe inventate del cifrario | [Livello 3](23-stanze-del-livello-3.md), [Livello 4](24-stanze-del-livello-4.md) |
| Raggio: 3 secondi di cammino, 1 di carica, 0,15 di sparo, 6 caselle, si salta | Fa perdere tempo ma si può leggere e prevedere |
| Livello 3: 3 tacche, robot più veloci del 7% | [Difficoltà](15-livelli-e-progressione.md#3-come-cresce-la-difficoltà) |
| Livello 4: 3 tacche, robot più veloci dell'11% | [Difficoltà](15-livelli-e-progressione.md#3-come-cresce-la-difficoltà) |
| L'Esca non cade mai nel vuoto | Perderla così sarebbe solo una beffa |
| Il Passe-partout usato nel posto sbagliato resta in mano | Stesso motivo |
| Il rivale aspetta almeno 5 secondi dopo uno sblocco | Prima poteva comparire nello stesso istante, e il Passe-partout sembrava sprecato |
| Quanti bonus e allarmi in ogni livello | Tabelle nei documenti dei due livelli |
| Cifrario con 12 posizioni e 5 linee | Già proposto nel documento del [cifrario](17-cifrario.md#7-nei-livelli-successivi); nei livelli 1 e 2 restano 8 e 3 |

### Percorso finale

Regole e piante: [documento 29](29-percorso-finale.md).

| Scelta | Perché | Alternativa |
| --- | --- | --- |
| 2 minuti in tutto | Il giocatore automatico, senza errori, ne usa circa 54 secondi con Zero e 48 con X | 90 secondi, molto teso |
| Una trappola ogni 2,5, poi 2, poi 1,6 secondi; al massimo due insieme | Diventa più difficile stanza dopo stanza | Sempre una sola |
| Avviso di 0,8 secondi | Il tempo di vedere e saltare | 1 secondo, più facile |
| Punti di ripresa che ricaricano la batteria | Nessuno resta bloccato senza poteri | Ripartire sempre dall'inizio della stanza |
| 2 secondi di protezione dopo ogni ripresa | Nella prima stanza di Zero chi restava fermo veniva preso più volte di fila | Nessuna protezione, più severo |
| Una scossa costa 10 secondi, non 15 | Nel percorso ogni errore costa uguale | 15, come nel resto del gioco |
| Trappole elettriche sempre visibili | Con il tempo così stretto una nascosta sarebbe solo sfortuna | Nasconderne una nella terza stanza |
| Il raggio dal muro colpisce anche chi è invisibile | Non mira nessuno: esce dal muro | Farlo ignorare, come quello dei robot |

### Elettricità

| Scelta | Perché | Alternativa |
| --- | --- | --- |
| [Trappole](28-elettricita.md) dal livello 2, nascoste dal 3, robot elettrificati solo nel 4 | Una novità alla volta | Tutto dal livello 3 |
| Le nascoste hanno una scintilla al secondo e restano visibili dopo la scossa | Si possono scoprire, non sono una punizione a caso | Nessun indizio, solo lo Scanner |
| Il robot elettrificato scarica a 2,5 caselle, poi resta scarico 2 secondi | C'è un trucco da imparare | Scarica più lunga o più frequente |
| Il terminale ferma i robot elettrificati, non le trappole | Le trappole non si spengono mai | |
| La scossa colpisce anche X invisibile sopra una piastra | L'invisibilità protegge solo dai robot | |
| Il robot si carica a 3 caselle ma colpisce a 2,5 | Chi lo sfiora fa in tempo ad allontanarsi | Stessa distanza, più severo |
| Tempi dei livelli invariati dopo le trappole | Nella [stima](28-elettricita.md#8-che-cosa-è-stato-controllato) chi segue la spia perde al massimo un punto su cento | Meno trappole, se risulta troppo difficile |

### Robot e pedane

Le regole sono del maintainer, questi dettagli dell'assistente: [documento 31](31-robot-e-pedane.md).

| Scelta | Perché | Alternativa |
| --- | --- | --- |
| **Dal bordo del pozzo la pedana si chiama con CERCA**, senza Telecomando | Con le pedane larghe, senza questa regola si restava bloccati in 17 stanze | Pedane larghe 2, o piante da rifare |
| Doppia capriola e scatto a mezza tacca | Costavano già uguale, una tacca: così restano pari e Zero salta più spesso | Mezza solo a Zero |
| Pedane larghe 3 caselle | Una in più: c'è posto per andare avanti e indietro | 4, ma toglie molto pavimento |
| Ricerca di 5 secondi, fino a 3 caselle, per tutti e due gli agenti | Una tacca di invisibilità dura altrettanto | Più breve con Zero |
| I robot si fermano a 3 caselle dalle porte dell'ascensore | Nessuna cattura appena entrati | 2 caselle |
| Una sentinella portata su un altro piano fa la ronda | Il suo posto non c'è più | Resta ferma dove scende |

## 4. Suoni e musica

Si giudicano ascoltando: ogni volume è un numero in `strumenti/audio/genera.py` ([come funziona](26-suoni-e-musica.md)).

| Scelta | Perché | Alternativa |
| --- | --- | --- |
| Tutto sintetizzato da zero, niente da raccolte esterne | Nessun dubbio sui diritti e uno stile solo | Effetti CC0, più realistici |
| Per Zero «Oci ciornie», per X «Wayfaring Stranger» | Melodie famose, di pubblico dominio e facili da intrecciare: stesso tono e stesso tempo | Per X «When Johnny Comes Marching Home» (1863), più marziale |
| Da un livello all'altro il tema diventa più veloce, più alto e con più tamburi | La tensione cresce, ma la melodia resta riconoscibile | Melodie diverse in ogni livello |
| In ascensore una musica leggera e caraibica | Il tempo è fermo e si respira | Continuare la musica delle stanze |
| La musica cambia sotto i 2 minuti | È quando gli agenti si innervosiscono | Una soglia diversa, o nessun cambio |
| In pausa silenzio | Chi mette in pausa di solito vuole parlare o ascoltare altro | Musica più bassa |
| Musica ed effetti accesi alla prima partita, con due interruttori | Senza, molti non saprebbero che ci sono | Aggiungere due cursori per il volume |
| Con la musica accesa si ferma quella delle altre app; spenta, no | È il comportamento normale di Android | Non fermarla mai |
| Musiche in Ogg, con la piccola libreria JOrbis sul PC | 13 brani pesano meno della metà dei primi 4 | WAV, senza libreria ma con oltre 25 MB |

## 5. Storia

Le scelte sulla trama non sono qui, per non anticipare nulla.

| Scelta | Perché | Alternativa |
| --- | --- | --- |
| Testi e immagini della storia in una [cartella locale](27-storia-nel-gioco.md#3-la-cartella), fuori dal repository | **Deciso dal maintainer:** privati fino all'uscita, poi pubblicati insieme al gioco | |
| Introduzione solo la prima volta che si gioca con ognuno dei due agenti; poi si rilegge dal *Dossier* | Chi riprova non deve saltarla ogni volta | Mostrarla sempre |
| Un tocco scopre le righe cancellate, il successivo va avanti | Si usa un solo gesto | Scoprirle da sole, con il tempo |
| Pagina divisa in due: immagine a sinistra, testo a destra | Si legge bene anche sugli schermi piccoli | Immagine a tutto schermo con il testo sopra |
| Avviso *opera di fantasia* una volta sola, nella prima pagina dell'introduzione | **Deciso dal maintainer** | |
| Vignette a tutto schermo, un fumetto per tocco e al massimo due insieme | I volti si vedono bene anche sul telefono | Più vignette nella stessa schermata, più piccole |
| Il biglietto sta nel primo mobile aperto dalla seconda stanza in poi, insieme al resto | Si trova sempre, e c'è ancora il tempo di seguire il consiglio | Un mobile a caso: si può non trovarlo mai |
| Fumetti nelle stanze senza fermare il gioco, ognuno una volta sola per livello | Non spezzano il ritmo | Fermare il gioco finché non si leggono |
| Ritratto e scheda dell'agente nella schermata iniziale | **Deciso dal maintainer** | |
| Foto d'epoca in due colori, blu e crema | Si accordano con il bunker | Bianco e nero |

## 6. Schermo e comandi

| Scelta | Perché | Alternativa |
| --- | --- | --- |
| Dove i tasti coprirebbero la stanza, la stanza si sposta a sinistra e si rimpicciolisce di circa un decimo | Si vede sempre tutta | Tasti più piccoli o sopra la stanza |
| Sentinella: torretta su una ruota, con un occhio solo | Si riconosce subito da chi fa la ronda | Lo stesso robot con un altro colore |
| Gamepad: A salta, X cerca, Y potere, Start pausa | Sono i tasti più comuni | Tasti da scegliere nelle opzioni |
| Sul PC il gamepad si legge con Jamepad | Resta il Java 21 e riconosce i modelli da sola | input4j, più recente ma con Java 22 |
| R dalla pausa per una nuova partita, Esc per tornare a quella in corso | Prima serviva il mouse | |
| La finestra ricorda la misura, non la posizione | Potrebbe finire fuori da uno schermo che non c'è più | Ricordarle tutte e due |

## 7. Versione definitiva

Come si crea e che cosa manca: [documento 30](30-uscita.md).

| Scelta | Perché | Alternativa |
| --- | --- | --- |
| Zero e X si scelgono da subito | **Deciso dal maintainer**: è un gioco veloce | |
| Schermata iniziale con i due agenti in grande, cornice rossa o blu | **Deciso dal maintainer** | |
| Ogni agente ha i suoi livelli da aprire: X parte dal livello 1 | Così la seconda partita è completa | Livelli in comune |
| La versione di prova si sblocca giocando, come la definitiva | **Deciso dal maintainer** | |
| La prima volta con un agente si apre *Come si gioca* | Le istruzioni non sono più nella schermata iniziale | Solo il pulsante |
| Due versioni separate: definitiva e di prova | Le prove non toccano le partite vere | Una sola, con un codice segreto |
| Si installano una accanto all'altra, con salvataggi separati | Provare non rovina la partita vera | |
| Numero di versione 1.0.0 | Dopo quattordici candidate, la versione definitiva chiesta dal maintainer | Deciso il 25 dicembre 2026 |
| I file della storia escono insieme al gioco, in un [archivio a parte](27-storia-nel-gioco.md#5-come-si-pubblica) | **Deciso dal maintainer** | |

## 8. Domande ancora senza risposta

1. I 6 minuti iniziali del livello 1 vanno bene?
2. Con X, lo scatto parte ancora per sbaglio? Ora serve tenere SALTA per almeno 0,2 secondi: prima, sotto i soffitti bassi, bastava un tocco.
3. Il cifrario è troppo facile nei primi livelli, o troppo difficile negli ultimi?
4. Suoni e musiche: quali danno fastidio, quali non si sentono?
5. Nel percorso finale 2 minuti sono pochi o troppi?
