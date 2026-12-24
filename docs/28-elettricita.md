# Robot elettrificati e trappole elettriche

*Scritto il 24 dicembre 2026.* Due pericoli nuovi chiesti dal maintainer: robot elettrificati che sparano piccoli raggi a corta distanza, e piccole trappole elettriche. Sono **già nel prototipo**.

## In breve

- **Trappole** dal livello 2, sempre più numerose. **Sono sempre accese e niente le spegne:** si superano saltando o con lo scatto in aria.
- **Robot elettrificati** solo nel livello 4, al posto di alcuni robot di ronda: scaricano quando ti avvicini.
- **Alcune trappole sono nascoste**, dal livello 3: le tradisce una scintilla e le mostra lo Scanner.
- I robot **si illuminano** prima di ogni scarica.
- Una scossa costa **15 secondi**, non un minuto: si resta dove si è e si continua.
- L'invisibilità protegge dai robot elettrificati, **non dalle trappole**.

## 1. Che cosa è deciso e che cosa è proposto

| Deciso dal maintainer, 24 dicembre 2026 | Proposta di Claude, da approvare |
| --- | --- |
| Robot elettrificati con piccoli raggi a corta distanza | Quanto lontano, in quale livello |
| Il robot elettrificato scarica quando ti avvicini | I tempi, nel [punto 3](#3-il-robot-elettrificato) |
| Prima di sparare il robot si illumina | Vale anche per il robot con il raggio del livello 3 |
| Una scossa costa 15 secondi e si resta sul posto | Mezzo secondo bloccati, poi un attimo al sicuro |
| Piccole trappole elettriche, che non si possono disattivare: si saltano o si superano con lo scatto | Lunghezza, quante e dove |
| Alcune trappole sono nascoste | Da quale livello, e come si possono scoprire |
| Lo Scudo assorbe una scossa, lo Scanner mostra le trappole nascoste | I dettagli nel [punto 2](#2-le-trappole-elettriche) |
| L'invisibilità rende immuni ai robot ma non agli altri danni | Le trappole sono il primo di questi altri danni |

## 2. Le trappole elettriche

Una piastra sul pavimento, lunga una o due caselle, con archi elettrici bassi che la percorrono **senza mai fermarsi**.

- **Si supera saltando.** Gli archi sono alti un terzo di casella: basta il salto normale, per tutti e due gli agenti, senza usare la batteria. Sotto i soffitti bassi il salto è più corto, quindi lì la piastra è lunga una casella sola. Doppia capriola e scatto in aria danno più margine.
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
| Come avvisa | Si ferma e per 0,6 secondi si illumina tutto, con un alone viola che cresce: correndo si fa in tempo ad allontanarsi |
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
| **A. 15 secondi** | Mezzo secondo bloccati, poi 1,5 secondi al sicuro da tutto. Si resta nel punto in cui si era | **Scelta dal maintainer.** Un errore piccolo costa poco e il ritmo non si spezza |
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
| Trappole visibili | 0 | 5, una per stanza | 5, una per stanza | 6, una per stanza |
| Trappole nascoste | 0 | 0 | 2 | 3 |
| Robot elettrificati | 0 | 0 | 0 | 4, al posto di altrettanti robot di ronda |

Il numero totale dei robot non cambia. Le sale finali restano come sono.

**Dove una trappola non può stare:**

- entro 3 caselle da un ingresso;
- davanti a un mobile o a un terminale, dove si deve stare fermi;
- dove ci si ferma ad aspettare un montacarichi, o dove si scende;
- nel punto in cui si atterra con un salto obbligato, o si cade da un piano più alto;
- sotto un soffitto basso, se è lunga due caselle.

### I simboli nelle piante

`Z` è una casella di trappola, `z` una nascosta, `F` un robot elettrificato. Un esempio, un piano del *Poligono*, con una trappola nascosta:

```
D.............R.z...M.....==...#
#====EE========================#
```

Le altre sono nelle piante dei livelli [2](22-stanze-del-livello-2.md#5-le-stanze), [3](23-stanze-del-livello-3.md#5-le-stanze) e [4](24-stanze-del-livello-4.md#4-le-stanze).

## 7. Aspetto e suoni

- **Un colore solo per l'elettricità, il viola chiaro**, che nel bunker non usa nessun altro. L'ambra resta alle cose da usare e il rosso agli allarmi.
- Il pericolo si capisce anche **senza colori**: le piastre hanno sempre archi a zig-zag, le bobine del robot si gonfiano di scintille prima della scarica.
- Niente lampi a tutto schermo e niente sfarfallio rapido, per chi ne è disturbato.
- Tre suoni nuovi, creati come [gli altri](26-suoni-e-musica.md): ronzio, scarica, scossa.

## 8. Che cosa è stato controllato

| Controllo | Risultato |
| --- | --- |
| Completabilità | Ogni stanza si completa **senza prendere mai la scossa**, con il solo salto normale e con i due agenti |
| Posizioni | Un test controlla distanza da ingressi, montacarichi, mobili e terminali |
| Avviso | Il robot si illumina sempre per 0,6 secondi prima di scaricare, e correndo si fa in tempo ad allontanarsi |
| Ingresso | Chi sta fermo all'ingresso per un minuto non prende scosse |
| Invisibilità | Protegge dal robot elettrificato, non dalle trappole |
| Partite intere | Il giocatore automatico completa tutte le stanze dei livelli 2, 3 e 4 con Zero e con X: 0 scosse, 0 catture |

**Bilanciamento, stima.** Ho aggiunto le scosse alla [simulazione](18-bilanciamento.md#10-le-misure-sulle-stanze-vere). Quante volte si sbaglia è un'ipotesi: il giocatore medio prende la scossa in un passaggio su dieci, e in uno su tre sulle nascoste.

| Partite vinte dal giocatore medio, con Zero | Livello 2 | Livello 3 | Livello 4 |
| --- | --- | --- | --- |
| Scosse prese in un livello, in media | 1 | 1,7 | 2,2 |
| Seguendo la spia, prima e dopo | 97% → 97% | 92% → 91% | 89% → 88% |
| Solo i terminali, prima e dopo | 76% → 72% | 57% → 48% | 31% → 20% |

Chi cerca un po' di tempo nei mobili quasi non se ne accorge. Il tempo iniziale resta com'è: se giocando risulta troppo difficile, si tolgono prima le trappole.

**Non controllato:** se sono divertenti, se la scintilla si nota, e come suonano.

## 9. Il codice

| Parte | Che cosa contiene |
| --- | --- |
| `:core`, `ElectricTrap.kt` | Le trappole e la scossa |
| `:core`, `SparkRobot.kt` | Il comportamento del robot elettrificato |
| `:core`, `Tuning.kt` | Tutti i numeri di questo documento |
| `:ui`, `ElectricPainter.kt` | Piastra, archi, scintilla, bobine e alone |
| `strumenti/audio/genera.py` | I tre suoni: ronzio, scarica, scossa |

La partita salvata cambia formato: quella in corso si perde una volta, i livelli finiti e i record restano.

## 10. Da giudicare giocando

- 15 secondi si sentono, o si passa sulle trappole senza pensarci?
- La scintilla delle nascoste si vede abbastanza, o troppo?
- Si capisce da soli che il robot elettrificato va fatto scaricare a vuoto?
- Trappole dal livello 2, nascoste dal 3 e robot dal 4: il ritmo è giusto?
