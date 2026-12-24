# Abilità e poteri

*Scritto il 23 dicembre 2026.* Cosa sa fare l'Agente Zero, con quali comandi e con quali limiti. Approfondisce [Gameplay, abilità e gadget](07-gameplay-e-gadget.md), dove resta l'elenco completo del documento base.

**Aggiornato il 23 dicembre 2026:** correre e usare il montacarichi si fa con il tocco o con il joystick, [come nel prototipo](20-prototipo.md#2-comandi). Dove questo documento parla di `<`, `>` e frecce vale quella scelta. Gli "strumenti" di prima sono diventati poteri personali e bonus.

## In breve

- Zero Agent è un **action-puzzle con elementi roguelite**: percorso e contenuti cambiano a ogni tentativo, ma non c'è la morte definitiva. Si perde solo a tempo scaduto.
- **Tre tasti:** `JUMP` salta, `SEARCH` cerca e aziona, `POWER` usa un potere.
- I poteri sono di due tipi: quello **personale**, sempre disponibile finché c'è batteria, e i **bonus**, uguali per i due agenti, da trovare e usare una volta sola.
- **Nessuna stanza richiede un bonus.** Fa guadagnare tempo o sicurezza.
- Questo documento descrive Zero. Dall'inizio si può scegliere anche un [secondo agente](15-livelli-e-progressione.md#2-i-due-agenti), con doti diverse.

| Cosa | Stato |
| --- | --- |
| Zero ha una **pistola EMP** e una **doppia capriola** che lo porta più in alto | Deciso |
| Saltando ci si aggrappa ai bordi, si può restare sospesi e arrampicarsi. Vale per tutti e due gli agenti | Deciso |
| Tre tasti: salto, cerca/aziona, potere | Deciso |
| Esistono bonus comuni ai due agenti, usati con il terzo tasto | Deciso |
| Se ne tiene uno solo alla volta | Deciso |
| Quali sono, quanto durano, come si passa dall'uno all'altro | Proposta |
| Una sola batteria | Deciso |
| Valori ed effetti descritti qui | Proposta, da provare giocando |

## 1. Movimenti

Sempre disponibili, senza energia né tempi di attesa.

| Movimento | A cosa serve | Comando | Valori di partenza | Limiti |
| --- | --- | --- | --- | --- |
| Corsa | Spostarsi e scappare dai robot | `<` o `>` tenuto premuto | 6 caselle al secondo; un robot in pattuglia ne fa 2,5 | Nessuna corsa lenta: una sola velocità |
| Salto con capriola | Superare vuoti e robot | `JUMP` | 2 caselle in alto, 3 di vuoto, circa 0,7 secondi | La direzione si può correggere poco in volo |
| Bordo quasi preso | Salvare un salto quasi giusto | Automatico | Entro mezza casella dai piedi | Già nel prototipo. Vale per tutti e due gli agenti |
| **Doppia capriola, solo Zero** | Salire più in alto | Un secondo tocco su `JUMP`, in volo | 1 casella in più: 3,2 invece di 2,2 | Una sola per salto; usa mezza tacca di batteria |
| **Aggrapparsi, tutti e due** | Salire di un piano senza montacarichi, sfuggire a un robot | Automatico: saltando verso un bordo. **Su** per salire, **giù** per lasciarsi cadere, `JUMP` per saltare via | Dopo la doppia capriola arriva a un bordo alto 4 caselle, cioè un piano; 0,8 secondi per salire | Non si può cercare né sparare |
| Caduta | Scendere in fretta | Si cammina oltre il bordo | Nessun danno, da qualsiasi altezza | Nel vuoto si perde 1 minuto |
| Ricerca | Aprire un mobile | `SEARCH` tenuto premuto | 3 secondi | Fermi ed esposti; se ci si interrompe, il progresso resta |
| Uso di un terminale | Montacarichi a posto, più un contenuto la prima volta | `SEARCH` | 2 secondi | Come la ricerca |
| Montacarichi | Cambiare piano nella stanza | Frecce su e giù | 4 caselle al secondo | In viaggio si cammina e si salta. Se sotto c'è l'agente aspetta, non schiaccia mai |

**Doppia capriola.** Un tocco fa il salto di oggi, con un giro. Un secondo tocco in volo fa un altro giro e aggiunge una casella d'altezza. È una proposta: così i due gesti insieme, salto doppio e aggancio, valgono **un piano**, e nessuno dei due rende inutile l'altro. Il disegno sarà originale.

**Quando si preme.** Il secondo tocco aggiunge sempre la stessa altezza, in qualsiasi momento della salita. Alla fine di una caduta il tocco vale invece per saltare di nuovo appena atterrati.

**Anche i bordi dei vuoti si afferrano,** compreso il piano più basso, ma non è mai automatico: serve un salto, o uno scatto, arrivato vicino al bordo, e bisogna tenere la direzione verso di esso. Chi cammina nel vuoto cade.

**Restare sospesi.** Nessun limite di durata: il tempo della partita corre già. Da sospesi non si è visti e i robot del piano sotto non arrivano a toccare. Dopo essersi lasciati cadere non ci si riaggancia finché non si tocca terra. Mentre si risale i robot sul bordo possono prendere.

**Che cosa cambia nelle 6 stanze di adesso.** Conti fatti sulle piante. Con il codice, un test prova tutti i movimenti in ogni stanza: i bordi si afferrano davvero e non si resta mai bloccati. Un altro controlla che tutto si raggiunga anche con il solo salto normale.

| Con questo movimento | Nuove strade |
| --- | --- |
| Solo doppia capriola | Nessuna: non ci sono gradini da 3 caselle, né vuoti di 4 o 5 sullo stesso piano |
| Doppia capriola e aggancio a un bordo alto un piano | 32 bordi in tutto, da 3 a 8 per stanza |

Le piante non vanno modificate. I robot si saltano già oggi, quindi per loro non cambia nulla. I montacarichi conteranno un po' meno: è la [scelta aperta 23](01-decisioni.md#scelte-aperte).

La posizione accovacciata e la discesa nei condotti restano dopo l'MVP ([scelta aperta 9](01-decisioni.md#scelte-aperte)).

## 2. Energia

**Deciso il 23 dicembre 2026:** una sola **batteria** per i poteri personali, divisa in tacche. I valori sono di partenza.

| Regola | Valore di partenza |
| --- | --- |
| Capienza | 6 tacche |
| All'inizio della partita | 4 tacche |
| Batteria trovata in un mobile | 2 tacche subito, e ricarica più veloce per tutta la partita |
| Ricarica con il passare del tempo | 1 tacca ogni 20 secondi; con 2 batterie trovate ogni 10, con 6 ogni 5. In ascensore è ferma, come il tempo |
| Dopo una cattura | Resta quella che c'era |
| Batteria piena | Quella trovata si prende lo stesso: accelera la ricarica |

La batteria alimenta **solo i poteri personali**, doppia capriola compresa; i bonus non ne consumano. È un numero solo da guardare. **Ricarica nel tempo e costo della doppia capriola sono decisi** dal maintainer il 23 dicembre 2026; i secondi sono una proposta. Aspettare costa comunque tempo.

## 3. Come si trovano i bonus

**Uno solo alla volta è deciso**, il resto è una proposta:

- stanno nei [mobili](18-bilanciamento.md#3-cosa-cè-nei-mobili), a caso;
- se ne tiene **uno solo alla volta**;
- trovandone un altro con le mani piene, quello nuovo **resta nel mobile**, aperto e ben visibile: lasciando `SEARCH` e premendolo di nuovo per un secondo, i due si scambiano. Nessuna finestra di domanda e il gioco non si ferma;
- dopo una cattura resta; finito il livello si perde;
- ogni livello aggiunge un tipo nuovo, che da lì in poi si può trovare sempre. È lo "strumento nuovo per livello" della [progressione](15-livelli-e-progressione.md).

### Potenziamenti

**Chiesti dal maintainer il 23 dicembre 2026.** Stanno nei mobili come i bonus, ma funzionano da soli da quando si trovano **fino alla fine del livello**, non occupano il posto del bonus e valgono per tutti e due gli agenti. Ce n'è uno per tipo in ogni livello.

| Potenziamento | Che cosa cambia | Valori di partenza |
| --- | --- | --- |
| **Decodificatore** | I terminali si sbloccano più in fretta, anche quelli richiusi dal rivale | Metà del tempo: 1 secondo invece di 2, 2 invece di 4 |
| **Telecomando** | I montacarichi si chiamano da lontano: `SEARCH`, dove non c'è niente da cercare, fa arrivare al proprio piano il più vicino che ci si ferma | Una pressione, una chiamata |

Dal bordo del pozzo la pedana [si chiama sempre](31-robot-e-pedane.md#chiamare-una-pedana), anche senza telecomando. Il telecomando funziona da qualsiasi punto del piano, anche davanti a un mobile già vuoto e con un robot sulla pedana. Non sposta il montacarichi verso altri piani: per quello ci si sale. Se l'agente è sotto, il montacarichi aspetta come sempre.

Trovando un bonus o un potenziamento, una frase dice a cosa serve. Fermare il tempo con un'immagine la prima volta è un'idea per dopo.

## 4. I poteri

| Potere | Dal livello | In una frase | Costo | Durata |
| --- | --- | --- | --- | --- |
| **Pistola EMP**, personale | 1 | Spegne un robot da lontano | Tutta la batteria, almeno 1 tacca | 2,5 s per ogni tacca: da 2,5 a 15 |
| **Scudo** | 1 | Annulla una cattura | Il bonus | Scatta da solo |
| **Rampino** | 1 | Annulla una caduta nel vuoto | Il bonus | Scatta da solo |
| **Disturbo radio** | 1 | Tiene lontano il rivale | Il bonus | 60 s |
| **Scanner** | 2 | Mostra che cosa c'è nei mobili della stanza | Il bonus | Finché si resta nella stanza |
| **Esca** | 3 | Attira i robot dove vuoi tu | Il bonus | 6 s |
| **Passe-partout** | 4 | Sblocca subito un terminale | Il bonus | Immediato |

### 4.1 Pistola EMP

- **Serve a:** fermare un robot che [insegue](08-stanze-mappa-e-robot.md#6-robot) e cercare in un punto sorvegliato.
- **Effetto:** l'impulso parte in orizzontale nella direzione in cui guarda Zero, fino a 8 caselle, e si ferma al primo robot o muro. Il robot si spegne e si può attraversare, per 2,5 secondi a tacca: 10 con le 4 iniziali, 15 a batteria piena. Un raggio colpito si spegne allo stesso modo.
- **Limiti:** ogni colpo svuota la batteria, anche se va a vuoto, e finché non si ricarica non si fa nemmeno la doppia capriola. Così è un colpo da tenere per il momento giusto. **Deciso** dal maintainer il 23 dicembre 2026, da confermare giocando; i secondi sono una proposta. Non si spara da sospesi. Il robot lampeggia nell'ultimo secondo.
- **Nessuna violenza:** agisce solo sulle macchine e non ha effetto sulle persone.
- **Cosa cambia:** prima l'EMP era un impulso che spegneva tutta la stanza. Fermare tutti i robot insieme resta compito del **terminale**.

### 4.2 Scudo

- **Effetto:** è automatico. Finché lo si ha in mano, l'agente ha un contorno chiaro. Il primo robot o raggio che lo tocca si spegne per 4 secondi invece di catturarlo, e lo Scudo è consumato.
- **Limiti:** non salva dalle cadute nel vuoto: per quelle c'è il Rampino.

### 4.3 Rampino

**Deciso dal maintainer:** un bonus per le cadute, comune ai due agenti. Il resto è una proposta.

- **Effetto:** è automatico. Se si cade nel vuoto, riporta sull'ultima piattaforma toccata e il minuto non si perde. Poi è consumato.
- **Sicurezza:** al ritorno l'agente lampeggia per un secondo e non può essere catturato, nel caso lì passi un robot.
- **Limiti:** serve solo nel vuoto. Cadere su una piattaforma non fa mai danni.
- **Dove si trova:** solo nelle stanze che hanno un vuoto. Nel livello 1 sono quattro: *Archivio verticale*, *Telescriventi*, *Centrale elettrica* e *Sala cartografica*.

### 4.4 Disturbo radio

- **Effetto:** ritarda di 60 secondi l'arrivo del [rivale](08-stanze-mappa-e-robot.md#8-lagente-rivale-nelle-stanze) in quella stanza. Se è già dentro, se ne va.
- **Esempio:** si usa quando resta un solo terminale da sbloccare, dall'altra parte della stanza.

### 4.5 Scanner

- **Già nel prototipo**, dal [livello 2](22-stanze-del-livello-2.md#3-lo-scanner).
- **Effetto:** sopra ogni mobile compare l'icona di ciò che contiene, allarmi compresi.
- **Differenza dalla mappa:** la mappa dice **dove** ci sono bonus, in tutto il livello; lo Scanner dice **quali**, in una stanza.

### 4.6 Esca

- **Già nel prototipo**, dal [livello 3](23-stanze-del-livello-3.md#3-lesca).
- **Effetto:** si lancia in avanti fino a 5 caselle e cade sulla prima piattaforma. Per 6 secondi i robot di quella piattaforma la raggiungono e ci restano accanto, anche se stavano inseguendo.
- **Limiti:** i robot delle altre piattaforme non la sentono. Non si perde nel vuoto: cade nel punto più lontano che ha un pavimento sotto.

### 4.7 Passe-partout

- **Già nel prototipo**, dal [livello 4](24-stanze-del-livello-4.md#2-il-passe-partout).
- **Effetto:** davanti a un terminale, lo sblocca senza attesa, anche se il rivale lo aveva richiuso.
- **Limiti:** solo entro la distanza in cui si potrebbe usare `SEARCH`. Altrove il tasto non fa nulla e il bonus non si consuma.

**Tolto l'Override** del documento base, che girava un robot: faceva quasi le stesse cose di pistola ed Esca.

## 5. Comandi

| Azione | Telefono | Tastiera | Gamepad, in seguito |
| --- | --- | --- | --- |
| Muoversi, montacarichi, bordi | Tocco a sinistra o joystick | Frecce o WASD | Croce o levetta |
| `JUMP`, salto | Tasto in basso a destra | Spazio | A |
| `SEARCH`, cerca e aziona | Sopra al salto | E o Invio | X |
| `POWER`, potere | A sinistra del salto | Q o Maiusc | Y |
| Cambiare potere | `POWER` tenuto premuto | Q o Maiusc tenuti premuti | Y tenuto premuto |

**Come funziona `POWER`:**

- con un bonus da attivare in mano, un tocco usa **il bonus**, quando si alza il dito; altrimenti usa subito il potere personale;
- **Scudo e Rampino scattano da soli**: premere un tasto mentre si cade o si viene presi sarebbe troppo difficile, soprattutto con il tocco. Con uno di questi in mano `POWER` usa sempre il potere personale, e la loro icona resta accanto al tasto;
- tenuto premuto mezzo secondo passa dall'uno all'altro, senza usare nulla;
- mostra l'icona del potere pronto e, per quello personale, le tacche di batteria. Se non si può usare è spento.

**Un punto da provare:** per distinguere il tocco dalla pressione lunga, con un bonus da attivare in mano il potere parte quando si **alza** il dito. Senza, la pistola spara subito. È un ritardo di circa un decimo di secondo, che in fuga si può sentire. Se dà fastidio, il potere parte subito e per cambiare si usa un piccolo tasto accanto.

**Spostare i tasti:** il lucchetto vale anche per `POWER`, che si trascina come gli altri. Chi ha già spostato i suoi tasti li ritrova dove sono, e `POWER` compare nella posizione iniziale.

## 6. Combinazioni

Un potere alla volta, ma gli effetti si sommano. Con un solo bonus in mano le coppie sono sempre **personale più bonus**.

| Coppia, per Zero | Cosa permette |
| --- | --- |
| EMP + Scudo | Si spegne il primo robot e si passa accanto al secondo |
| EMP + Rampino | Si tenta un salto difficile senza rischiare il minuto, a robot spento |
| EMP + Disturbo radio | Il tempo per finire i terminali senza fretta, spegnendo chi sorveglia |
| EMP + Scanner | Si vede quale mobile vale la pena e si spegne il robot che lo sorveglia |
| EMP + Esca | Si radunano i robot in un angolo; quello che resta si spegne |
| EMP + Passe-partout | Si spegne il robot e si sblocca il terminale in un attimo |

## 7. Nessun bonus è obbligatorio

Regole per disegnare ogni stanza:

1. ogni mobile, terminale e uscita si raggiunge con i soli movimenti;
2. dove passa un robot c'è spazio per saltarlo;
3. ogni mobile sulla piattaforma di un robot si può cercare senza essere visti, anche in due volte: il progresso resta;
4. un raggio lascia sempre un intervallo per passare;
5. nessun terminale sta dietro un bonus.

**Controllo sulle [stanze dell'MVP](13-stanze-dell-mvp.md), senza poteri:**

| Verifica | Esito |
| --- | --- |
| Mobili, terminali e uscite raggiungibili da entrambi gli ingressi | Sì, in tutte e 7 le stanze |
| Spazio per saltare ogni robot | Sì, per tutti e 16, compreso quello della sala finale |
| Tempo libero vicino ai mobili sorvegliati, con robot a 2,5 caselle al secondo | Da 3,6 a 7,6 secondi, contro i 3 di una ricerca |

Per rispettare la regola 3 è stato spostato un mobile in *Archivio verticale*, che lasciava solo 2,8 secondi.

**Con l'inseguimento i conti cambiano.** I tempi della tabella valgono per il contatto. Per non essere **visti**, con uno sguardo di 5 caselle, il tempo libero più lungo va da 2,5 a 6,5 secondi. Cinque mobili sorvegliati su undici restano a 2,5, sotto i 3 di una ricerca: uno in *Archivio verticale*, uno in *Telescriventi*, uno in *Centrale elettrica*, due in *Sala cartografica*. Restano completabili, perché la ricerca si riprende da dove era arrivata, ma chiedono due passaggi, un potere o il terminale.

Il calcolo conta un robot alla volta. La difficoltà reale si scopre solo giocando.

## 8. Quando arriva cosa

| Versione | Movimenti | Poteri |
| --- | --- | --- |
| Prototipo, oggi | Tutti quelli del punto 1 | Tasto `POWER`, pistola EMP con la batteria, Scudo, Rampino, Disturbo radio |
| Fase 7 | Secondo agente | Scanner, Esca, Passe-partout |

Se nelle prove un bonus non cambia il modo di affrontare le stanze, si toglie ([regola 5](04-vecchio-e-nuovo-gioco.md#15-seguiti-e-riedizioni-gli-errori-da-non-ripetere)).

## 9. Da provare

- La corsa a 6 caselle al secondo è controllabile con il touch?
- Tre secondi di ricerca creano tensione o noia?
- La pistola che svuota la batteria viene usata, o la si tiene da parte per sempre?
- Un bordo a 4 caselle rende inutili i montacarichi?
- Il potere che parte alzando il dito è abbastanza pronto?
- Un solo bonus in mano è una scelta interessante o una seccatura?
- Quattro comandi per il pollice destro, contando la pressione lunga, sono troppi?
- Con quante tacche si finisce in media una partita?
