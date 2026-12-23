# Abilità e strumenti

*Scritto il 23 dicembre 2026.* Cosa sa fare l'Agente Zero, con quali comandi e con quali limiti. Approfondisce [Gameplay, abilità e gadget](07-gameplay-e-gadget.md), dove resta l'elenco completo del documento base.

**Aggiornato il 23 dicembre 2026:** correre e usare il montacarichi si fa con il tocco o con il joystick, [come nel prototipo](20-prototipo.md#2-comandi). Dove questo documento parla di `<`, `>` e frecce vale quella scelta.

## In breve

- Zero Agent è un **action-puzzle con elementi roguelite**: percorso, contenuti, stanze e strumenti cambiano a ogni partita, ma non c'è la morte definitiva. Si perde solo a tempo scaduto.
- I **movimenti** ci sono sempre. Gli **strumenti** sono 5: si parte con l'EMP e gli altri si trovano nei terminali.
- **Nessuna stanza richiede uno strumento.** Uno strumento fa guadagnare tempo o sicurezza.
- I pulsanti restano **cinque**, più due frecce che compaiono solo quando servono.

| Cosa | Stato |
| --- | --- |
| 5 strumenti: EMP, Scanner, Decoy, Override, Schermo ottico | Deciso |
| Si parte con l'EMP; gli altri si trovano nei terminali, in ordine casuale | Deciso |
| Nella prima modalità gli strumenti si perdono a fine partita; nella [seconda](15-modalita-e-progressione.md) restano | Deciso |
| Una sola batteria per tutti gli strumenti | Deciso |
| Valori, comandi, effetti e combinazioni descritti qui | Proposta, da provare giocando |

## 1. Movimenti

Sempre disponibili, senza energia né tempi di attesa.

| Movimento | A cosa serve | Comando | Valori di partenza | Limiti |
| --- | --- | --- | --- | --- |
| Corsa | Spostarsi e scappare dai robot | `<` o `>` tenuto premuto | 6 caselle al secondo; un robot in pattuglia ne fa 2,5 | Nessuna corsa lenta: una sola velocità |
| Salto con capriola | Superare vuoti e robot | `JUMP` | 2 caselle in alto, 3 di vuoto, circa 0,7 secondi | La direzione si può correggere poco in volo |
| Aggancio al bordo | Salvare un salto quasi giusto | Automatico | Entro mezza casella dal bordo | Solo su bordi con spazio libero sopra |
| Caduta | Scendere in fretta | Si cammina oltre il bordo | Nessun danno, da qualsiasi altezza | Nel vuoto si perde 1 minuto |
| Ricerca | Aprire un mobile | `SEARCH` tenuto premuto | 3 secondi | Fermi ed esposti; se ci si interrompe, il progresso resta |
| Uso di un terminale | Montacarichi a posto, più un contenuto la prima volta | `SEARCH` | 2 secondi | Come la ricerca |
| Montacarichi | Cambiare piano nella stanza | Frecce su e giù | 4 caselle al secondo | Le frecce compaiono solo quando ci si è sopra |

La posizione accovacciata e la discesa nei condotti restano dopo l'MVP ([scelta aperta 9](01-decisioni.md#scelte-aperte)).

## 2. Energia

**Deciso il 23 dicembre 2026:** una sola **batteria** per tutti gli strumenti, divisa in tacche. I valori sono di partenza.

| Regola | Valore di partenza |
| --- | --- |
| Capienza | 6 tacche |
| All'inizio della partita | 4 tacche |
| Batteria trovata in un mobile | 2 tacche |
| Ricarica con il passare del tempo | Nessuna: aspettare fermi non deve convenire |
| Dopo una cattura | Resta quella che c'era |
| Batteria piena | La batteria trovata resta nel mobile, segnata sulla mappa |

Perché una sola: è un numero solo da guardare, e usare l'EMP adesso significa avere meno Decoy dopo. La scelta diventa parte del rompicapo.

Scartate le cariche separate per ogni strumento, che danno 5 numeri da seguire, e la ricarica a tempo, che spinge ad aspettare.

## 3. Come si trovano gli strumenti

**Deciso:** l'EMP c'è dall'inizio. Gli altri strumenti sono nei terminali del bunker, in ordine casuale. Nella prima modalità si perdono a fine partita; nella [seconda](15-modalita-e-progressione.md#2-la-progressione) restano, e ogni missione ne contiene uno solo nuovo.

**Proposta** per i contenuti nella prima modalità. Ogni terminale rimette sempre a posto i montacarichi. La prima volta che si usa dà anche una di queste cose:

| Contenuto | MVP, 6 terminali | Gioco completo, 12 terminali |
| --- | --- | --- |
| Strumento | 1 (Scanner) | 4 |
| Mappa | 2 | 3 |
| Batteria, 2 tacche | 3 | 5 |

Una garanzia evita le partite sfortunate: **almeno uno strumento** si trova in una stanza affacciata sul pozzo di partenza.

Ogni strumento trovato si presenta con una sola frase e un'immagine, mentre il tempo è fermo.

## 4. I cinque strumenti

| Strumento | In una frase | Costo | Durata | Agisce su |
| --- | --- | --- | --- | --- |
| **EMP** | Ferma tutto per poco | 2 | 5 s | Tutti i robot della stanza |
| **Scanner** | Dice dove vale la pena andare | 1 | 8 s | Mobili e robot della stanza |
| **Decoy** | Sposta i robot dove vuoi tu | 1 | 6 s | I robot di una piattaforma |
| **Override** | Rende innocuo un robot o richiama un montacarichi | 1 | 10 s | Un solo bersaglio |
| **Schermo ottico** | Lascia passare i robot | 1 | Fino a 5 s | L'agente, solo da fermo |

Non c'è tempo di ricarica: il limite è la batteria. Lo stesso strumento non si può riattivare finché il suo effetto è in corso.

### 4.1 EMP

- **Serve a:** uscire dai guai e cercare in un punto sorvegliato.
- **Effetto:** robot e raggi si spengono per 5 secondi. Un robot spento si può attraversare senza essere catturati.
- **Limiti:** è il più caro. Non ferma i montacarichi e non ha effetti fisici sull'Agente X. I robot lampeggiano nell'ultimo secondo.
- **Esempio:** in *Protocollo* si ferma il robot in alto a sinistra, si cerca il mobile sulla sua piattaforma e si torna al montacarichi.

### 4.2 Scanner

- **Serve a:** risparmiare tempo prima di muoversi.
- **Effetto:** per 8 secondi si vedono quali mobili contengono qualcosa, senza dire cosa, il percorso di ogni robot e il momento del prossimo raggio.
- **Limiti:** non ferma nulla e vale solo per la stanza in cui ci si trova.
- **Esempio:** in *Deposito microfilm* evita di prendere tre montacarichi per arrivare a un mobile vuoto.

I mobili già cercati restano segnati sempre, anche senza Scanner.

### 4.3 Decoy

- **Serve a:** liberare un tratto di piattaforma.
- **Effetto:** si lancia in avanti fino a 5 caselle e cade sulla prima piattaforma che incontra. Per 6 secondi i robot di quella piattaforma lo raggiungono e ci restano accanto.
- **Limiti:** i robot delle altre piattaforme non lo sentono. Se finisce nel vuoto è perso.
- **Esempio:** in *Centrale elettrica*, nel lungo corridoio in basso, si lancia da una parte e si passa dall'altra.

### 4.4 Override

- **Serve a:** togliere di mezzo un robot preciso, o recuperare un montacarichi lontano.
- **Effetto sul robot:** si usa alle sue spalle, entro 4 caselle. Il robot si gira, riparte dalla parte opposta e per 10 secondi non cattura.
- **Effetto sul montacarichi:** se accanto non c'è un robot adatto, richiama al proprio piano il montacarichi più vicino, se ha una fermata lì.
- **Limiti:** un bersaglio alla volta; il bersaglio si illumina prima dell'uso, così non ci sono sorprese.
- **Esempio:** in *Archivio verticale* richiama il montacarichi rimasto in alto, invece di fare il giro dai gradini.

Se il robot riparte verso l'agente non è un problema: durante l'effetto è innocuo.

### 4.5 Schermo ottico

- **Serve a:** restare fermi mentre passa un robot, soprattutto dove non si può saltare o scappare.
- **Effetto:** l'agente diventa traslucido. I robot non lo vedono e gli passano davanti senza catturarlo.
- **Limiti:** finisce appena ci si muove, si salta o si cerca. Non ferma i raggi.
- **Esempio:** in *Sala cartografica*, dopo aver cercato in fondo alla piattaforma, si aspetta che il robot arrivi, si giri e se ne vada.

## 5. Comandi

| Pulsante | Dove | Cosa fa |
| --- | --- | --- |
| `<` `>` | In basso a sinistra | Corsa |
| `JUMP` | In basso a destra | Salto |
| `SEARCH` | In basso a destra | Mobili e terminali; è spento quando non c'è nulla da usare |
| Strumento | In basso a destra | **Tocco:** usa lo strumento scelto. **Pressione lunga:** apre la scelta tra quelli trovati, con il tempo fermo |
| Frecce su e giù | Accanto a `<` `>` | Solo sopra un montacarichi o in ascensore |

- Il pulsante dello strumento mostra la sua icona e le tacche di batteria. Se non bastano, è spento e non parte.
- Con un solo strumento la pressione lunga non fa nulla: la scelta compare quando se ne trova un secondo.
- Se si tiene premuto il pulsante, lo strumento non parte: scatta solo quando si alza il dito dopo un tocco breve.
- Con il gamepad: croce per muoversi, quattro tasti per salto, ricerca, strumento e strumento successivo.

## 6. Combinazioni

Si usa uno strumento alla volta, ma gli effetti si sommano. Le coppie possibili sono 10.

| Coppia | Cosa permette | Costo |
| --- | --- | --- |
| EMP + Scanner | Prima si vede quale mobile è pieno, poi si ferma tutto e si va dritti lì | 3 |
| EMP + Decoy | Si radunano i robot in un angolo; quando l'effetto finisce, l'EMP prolunga la via libera | 3 |
| EMP + Override | Si richiama il montacarichi, poi si attraversa la stanza ferma fino a raggiungerlo | 3 |
| EMP + Schermo ottico | Si cerca durante l'EMP e si aspetta il risveglio dei robot sotto lo schermo | 3 |
| Scanner + Decoy | Si vede il percorso dei robot e si lancia il Decoy nel punto migliore | 2 |
| Scanner + Override | Si sceglie il robot che sorveglia l'unico mobile pieno e lo si rende innocuo | 2 |
| Scanner + Schermo ottico | Si conosce il momento del raggio e si aspetta nel punto sicuro | 2 |
| Decoy + Override | Si attira il robot di spalle, poi si usa l'Override | 2 |
| Decoy + Schermo ottico | Si attira un robot oltre la propria posizione e lo si lascia passare | 2 |
| Override + Schermo ottico | Un robot reso innocuo, l'altro lasciato passare: utile con due robot sulla stessa piattaforma | 2 |

Le [stanze per le combinazioni](08-stanze-mappa-e-robot.md#quante-stanze) previste sono 9 e le coppie 10: si parte dalle 9 che danno le stanze migliori. *EMP + Scanner* si può provare già nelle stanze dell'MVP.

Poiché stanze e strumenti sono casuali, una stanza pensata per una coppia può capitare a chi non ce l'ha. Per questo vale la regola del prossimo punto.

## 7. Nessuno strumento è obbligatorio

Regole per disegnare ogni stanza:

1. ogni mobile, terminale e uscita si raggiunge con i soli movimenti;
2. dove passa un robot c'è spazio per saltarlo;
3. ogni mobile sulla piattaforma di un robot resta libero, tra un passaggio e l'altro, almeno per il tempo di una ricerca;
4. un raggio lascia sempre un intervallo per passare;
5. nessun frammento sta dietro uno strumento.

**Controllo sulle [stanze dell'MVP](13-stanze-dell-mvp.md), senza strumenti:**

| Verifica | Esito |
| --- | --- |
| Mobili, terminali e uscite raggiungibili da entrambi gli ingressi | Sì, in tutte e 7 le stanze |
| Spazio per saltare ogni robot | Sì, per tutti e 16, compreso quello della sala finale |
| Tempo libero vicino ai mobili sorvegliati, con robot a 2,5 caselle al secondo | Da 3,6 a 7,6 secondi, contro i 3 di una ricerca |

Per rispettare la regola 3 è stato spostato un mobile in *Archivio verticale*, che lasciava solo 2,8 secondi.

Il controllo vale per la **pattuglia**, l'unico robot dell'MVP, e conta un robot alla volta. Inseguitore e raggio vanno controllati quando si aggiungono, stanza per stanza. La difficoltà reale si scopre solo giocando.

## 8. Quando arriva cosa

| Versione | Movimenti | Strumenti |
| --- | --- | --- |
| Fase 2 | Corsa, salto, aggancio | Nessuno |
| Fase 5, MVP | Tutti quelli del punto 1 | EMP dall'inizio, Scanner in un terminale |
| Fase 7 | Eventuali aggiunte | Decoy, Override, Schermo ottico |

Se nelle prove uno strumento non cambia il modo di affrontare le stanze, si toglie ([regola 5](04-vecchio-e-nuovo-gioco.md#15-seguiti-e-riedizioni-gli-errori-da-non-ripetere)).

## 9. Da provare

- La corsa a 6 caselle al secondo è controllabile con il touch?
- Tre secondi di ricerca creano tensione o noia?
- L'EMP a 2 tacche viene usato, o si tiene sempre da parte?
- La pressione lunga per cambiare strumento è comoda durante la fuga?
- Con quante tacche si finisce in media una partita?
