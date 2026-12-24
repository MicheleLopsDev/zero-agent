# Robot elettrificati e trappole elettriche

*Scritto il 24 dicembre 2026.* Analisi di due pericoli nuovi chiesti dal maintainer: robot elettrificati che sparano piccoli raggi a corta distanza, e piccole trappole elettriche. **Solo analisi:** nel gioco non c'è ancora niente.

## In breve

- **Trappole** dal livello 2, sempre più numerose. **Sono sempre accese e niente le spegne:** si superano saltando o con lo scatto in aria.
- **Robot elettrificati** solo nel livello 4, al posto di alcuni robot di ronda: scaricano quando ti avvicini.
- **Alcune trappole sono nascoste**, dal livello 3: le tradisce una scintilla e le mostra lo Scanner.
- I robot **annunciano** ogni scarica.
- Una scossa costa **15 secondi**, non un minuto: si resta dove si è e si continua.
- L'invisibilità protegge dai robot elettrificati, **non dalle trappole**.

## 1. Che cosa è chiesto e che cosa è proposto

| Deciso dal maintainer, 24 dicembre 2026 | Proposta di Claude, da approvare |
| --- | --- |
| Robot elettrificati con piccoli raggi a corta distanza | Quando scaricano, quanto lontano, in quale livello |
| Piccole trappole elettriche, che non si possono disattivare: si saltano o si superano con lo scatto | Lunghezza, quante e dove |
| Alcune trappole sono nascoste | Da quale livello, e come si possono scoprire |
| Lo Scudo assorbe una scossa, lo Scanner mostra le trappole nascoste | I dettagli nel [punto 2](#2-le-trappole-elettriche) |
| L'invisibilità rende immuni ai robot ma non agli altri danni | Le trappole sono il primo di questi altri danni |

## 2. Le trappole elettriche

Una piastra sul pavimento, lunga una o due caselle, con archi elettrici bassi che la percorrono **senza mai fermarsi**.

- **Si supera saltando.** Gli archi arrivano a mezza casella da terra e un salto normale copre circa 4 caselle: basta per tutti e due gli agenti, senza usare la batteria. Doppia capriola e scatto in aria danno più margine.
- **Niente la spegne:** né la pistola EMP, né il terminale che ferma i robot, né il Disturbo radio.
- **Non ha bisogno di avvisi:** gli archi si vedono da lontano e ronza quando si è vicini.
- I robot e il rivale ci passano sopra senza danni. Quindi una trappola sulla via di fuga si salta correndo.

### Le trappole nascoste

Sembrano pavimento normale, ma danno la stessa scossa. Per non essere una punizione a caso si possono sempre scoprire:

- **Una piccola scintilla** ogni secondo, nello stesso punto: chi si ferma a guardare la vede.
- **Lo Scanner** le mostra tutte nella stanza in cui si usa, insieme al contenuto dei mobili.
- **Dopo la prima scossa** quella trappola resta visibile fino alla fine del livello.
- Mai due nascoste nella stessa stanza e mai la prima trappola di un livello.

### I bonus

| Bonus | Effetto sulle trappole |
| --- | --- |
| Scudo | Assorbe una scossa e si consuma. La trappola resta accesa |
| Scanner | Mostra quelle nascoste |
| Tutti gli altri | Nessuno |

## 3. Il robot elettrificato

| Domanda | Regola |
| --- | --- |
| Come si riconosce | Due bobine sulle spalle, con piccole scintille |
| Come si muove | Va avanti e indietro come i robot di ronda. **Non insegue** |
| Quando scarica | Quando qualcuno è davanti a lui, entro 3 caselle e sullo stesso piano |
| Come avvisa | Si ferma e per 0,6 secondi le bobine si illuminano: correndo si fa in tempo ad allontanarsi |
| La scarica | Un arco di **2,5 caselle** davanti a sé, per 0,2 secondi. Passa basso, quindi si può anche saltare |
| Dopo | Resta scarico per 2 secondi: è il momento per scavalcarlo |
| Se lo si tocca | Come ogni altro robot: cattura, 1 minuto |
| Come si spegne | Pistola EMP, Scudo o terminale. L'Esca lo attira |

**Il trucco da scoprire:** avvicinarsi per farlo scaricare, fare un passo indietro e passare mentre è scarico.

### In che cosa è diverso dagli altri

| Robot | Ti vede? | Insegue? | Quanto è pericoloso |
| --- | --- | --- | --- |
| Ronda | Sì | Sì | Da lontano, finché non lo semini |
| Sentinella | Sì | Sì | Sorveglia un punto |
| Con il raggio | No | No | A ritmo fisso, fino a 6 caselle |
| **Elettrificato** | **Solo da vicino** | **No** | **Entro 2,5 caselle, solo se ti avvicini** |

## 4. Quanto costa una scossa

| Possibilità | Effetto | Giudizio |
| --- | --- | --- |
| **A. 15 secondi** | Mezzo secondo bloccati, poi 1,5 secondi al sicuro da tutto. Si resta nel punto in cui si era | **Consigliata.** Un errore piccolo costa poco e il ritmo non si spezza |
| B. Come una cattura | 1 minuto e si riparte dall'ingresso | Regola unica, ma dura: nel livello 4 si hanno solo 7 minuti |
| C. Batteria scarica | Si perde tutta la carica, nessun tempo | Originale, ma chi ha già la batteria vuota non rischia nulla |

Con la A la regola si ricorda in una riga: **la scossa costa 15 secondi, il contatto con un robot costa un minuto.** I secondi al sicuro bastano per scendere dalla piastra.

Il robot con il raggio del [livello 3](23-stanze-del-livello-3.md#2-il-robot-con-il-raggio) non cambia: costa sempre 1 minuto.

## 5. Zero e il secondo agente

| | Zero | Secondo agente |
| --- | --- | --- |
| Trappole | Le salta | Le salta o le supera con lo scatto. **L'invisibilità non protegge** |
| Robot elettrificato | Lo spegne con l'EMP o lo fa scaricare | Da invisibile non viene visto, quindi non scarica |

## 6. Quante e dove

| | Livello 1 | Livello 2 | Livello 3 | Livello 4 |
| --- | --- | --- | --- | --- |
| Trappole visibili | 0 | 5, una per stanza | 5 | 6 |
| Trappole nascoste | 0 | 0 | 2 | 3 |
| Robot elettrificati | 0 | 0 | 0 | 4, al posto di altrettanti robot di ronda |

Il numero totale dei robot non cambia. Le sale finali restano come sono.

**Dove una trappola non può stare:**

- entro 3 caselle da un ingresso;
- davanti a un mobile o a un terminale, dove si deve stare fermi;
- dove ci si ferma ad aspettare un montacarichi, o dove si scende;
- nel punto in cui si atterra con un salto obbligato, o si cade da un piano più alto;
- sotto un soffitto troppo basso per saltarla.

### I simboli nelle piante

`Z` è una casella di trappola, `z` una nascosta, `F` un robot elettrificato. Un esempio, il secondo piano della *Sala calcolatori*, con una trappola tra il montacarichi e il mobile:

```
#.........ZZ..M..R.............#
#...=EE=================ee==...#
```

Le posizioni di tutte le altre si scelgono insieme al codice, perché ognuna va controllata con la fisica vera.

## 7. Aspetto e suoni

- **Un colore solo per l'elettricità, il viola chiaro**, che nel bunker non usa nessun altro. L'ambra resta alle cose da usare e il rosso agli allarmi.
- Il pericolo si capisce anche **senza colori**: le piastre hanno sempre archi a zig-zag, le bobine del robot si gonfiano di scintille prima della scarica.
- Niente lampi a tutto schermo e niente sfarfallio rapido, per chi ne è disturbato.
- Tre suoni nuovi, creati come [gli altri](26-suoni-e-musica.md): ronzio, scarica, scossa.

## 8. Stanze e bilanciamento da ricontrollare

| Controllo | Che cosa deve risultare |
| --- | --- |
| Completabilità | Ogni trappola si supera con il solo salto normale, con i due agenti |
| Posizioni | Le regole del [punto 6](#6-quante-e-dove) valgono per ogni pianta |
| Avviso | Nessuna scarica di un robot senza il suo avviso |
| Ingresso | Chi sta fermo all'ingresso per un minuto non prende scosse |
| Trappole nascoste | La scintilla si vede sempre prima di arrivarci: mai entro 6 caselle dall'ingresso |
| Invisibilità | Protegge dal robot elettrificato, non dalle trappole |
| Partite intere | Il giocatore automatico vince ancora tutti i livelli |
| [Simulazione](18-bilanciamento.md#10-le-misure-sulle-stanze-vere) | Il giocatore medio che segue la spia deve restare vicino al 90% nei livelli 3 e 4 |

Se i livelli diventano troppo difficili si tolgono trappole, prima di toccare il tempo.

## 9. Che cosa cambia nel codice

| Parte | Modifica |
| --- | --- |
| `:core`, `Cell` | I simboli `Z`, `z` e `F` |
| `:core`, `Trap.kt`, nuovo | Le trappole di una stanza, sempre accese, e quali nascoste sono state scoperte |
| `:core`, `Robot.kt` | Il nuovo tipo di robot. Il file è già lungo: propongo di dividerlo, un file per ogni comportamento |
| `:core`, `Game` | La scossa: tempo perso, blocco e secondi al sicuro |
| `:core`, `Tuning` | Tutti i numeri di questo documento |
| `:data` | Le piante dei livelli 2, 3 e 4 |
| `:ui` | Piastra, bobine, archi, avviso *Scossa* nelle cinque lingue, tre suoni |

La partita salvata cambia formato: quella in corso si perde una volta, i livelli finiti e i record restano.

**Ordine di lavoro:** prima le trappole nel livello 2, giocabili subito; poi il robot elettrificato e i livelli 3 e 4; infine controlli e bilanciamento.

## 10. Da decidere

| Domanda | Consigliato | Alternative |
| --- | --- | --- |
| Quanto costa una scossa? | 15 secondi, restando sul posto | Come una cattura, oppure batteria scarica |
| Quando scarica il robot elettrificato? | Quando ti avvicini | A ritmo fisso, come il robot con il raggio |
| Da quale livello? | Trappole dal 2, nascoste dal 3, robot dal 4 | Tutti e due dal 3 |
