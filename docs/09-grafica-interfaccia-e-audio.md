# Grafica, interfaccia e audio

*Scritto il 23 dicembre 2026.*

## 1. Direzione artistica

**Deciso dal maintainer il 23 dicembre 2026: il bunker è blu e l'Agente Zero è rosso**, cappello e impermeabile compresi, con contorno blu e più tonalità. L'agente è sempre la figura più evidente sullo schermo.

| Elemento | Colore | Stato |
| --- | --- | --- |
| Pareti, piattaforme, mobili, robot | Toni di blu, con dettagli chiari | Deciso il blu del bunker; i toni sono quelli della tavola 02 |
| Agente Zero | Rosso, con contorno blu e più tonalità | Deciso; i toni sono da provare |
| Agente X | Blu, più chiaro e acceso del bunker, con contorno rosso | Deciso il blu; tono e contorno sono proposte ([chi è](06-ambientazione-e-missione.md#7-i-due-agenti)) |
| Luce dei robot, schermi, ascensori | Giallo ambra | Proposta |
| Dossier, schermate iniziali e di vittoria | Rosso, come nel documento base | Da confermare |

### Colori dei due agenti

**Deciso dal maintainer il 23 dicembre 2026:** Zero resta rosso, ha un contorno blu e usa variazioni di colore invece di un'unica tinta piatta. **Proposta** per i toni:

| Parte | Zero | Agente X |
| --- | --- | --- |
| Colore principale | Rosso vivo | Blu elettrico chiaro |
| Ombre e pieghe | Rosso scuro, amaranto | Blu medio |
| Parti in luce | Rosso aranciato | Azzurro |
| Contorno | Azzurro acceso | Rosso |

- I toni sono **tre per agente**, a campiture piatte e senza sfumature: più ricchi di oggi, ma leggibili e leggeri da disegnare.
- Il contorno di Zero è un **azzurro molto più chiaro del bunker**: un blu scuro sparirebbe contro le pareti.
- I contorni sono incrociati, rosso con blu e blu con rosso: i due agenti sembrano uno il riflesso dell'altro.

La [bozza qui sotto](#2-grafica-mista) usa questi colori per entrambi gli agenti. Toni e aspetto dell'Agente X restano una proposta.

**Cosa prevedeva il documento base.** Lo stile *Minimale Rossa / Cold War Dossier*: campiture piatte, rosso cremisi, scarlatto e amaranto scuro, bordi netti, contrasti bianco/crema e giallo-ambra. I rossi dell'ambiente sono superati dalla scelta del blu. Restano validi campiture piatte, bordi netti, contrasti e tema dossier.

**Resta anche l'ambientazione:** tecnologia retro-futuristica anni '60-'80, con bobine *reel-to-reel*, terminali CRT, cifratori a valvole, schedari, casseforti e robot cingolati. Il cono visivo dei robot era rosso.

## 2. Grafica mista

**Deciso dal maintainer il 23 dicembre 2026.**

| Cosa | Come si disegna |
| --- | --- |
| Piattaforme, luci, coni visivi, scritte, mappa | Codice, con `Canvas` |
| Mobili, robot, Agente Zero | Disegni vettoriali originali, importati come risorse vettoriali Android |

La tavola di prova 02 mostra sette pose dell'agente (fermo, corsa 1, corsa 2, salto, capriola, ricerca, accovacciato), il robot e sei mobili. I colori del bunker vengono da lì. La bozza aggiornata mostra Zero con il contorno, l'Agente X in due pose e gli stessi oggetti:

![Bozza grafica: i due agenti, il robot e i mobili](immagini/bozza-grafica.png)

*Bozza grafica, non una schermata del gioco.*

**Deciso il 23 dicembre 2026:** il dossier usa anche immagini statiche dell'epoca, solo aperte. Il trattamento a due colori per unirle ai disegni è proposto in [Fatti e immagini](16-fatti-e-immagini.md#3-come-unire-foto-e-grafica-del-gioco).

**Scelta aperta:** il cappello. L'icona ha un cappello a tesa larga, il mock un berretto. Consigliata la tesa larga, più riconoscibile e coerente con l'icona.

### In ascensore e in attesa

**Idea del maintainer, realizzata il 24 dicembre 2026.** In ascensore si vede l'agente nella cabina, con in mano un pad che controlla di continuo; la mappa da toccare è lo schermo del pad. Sotto i 640 punti di larghezza resta solo la mappa.

Nelle stanze, dopo 4 secondi senza muoversi, Zero batte il piede e X si sistema il vestito. Quando restano meno di 2 minuti si innervosiscono: aspettano solo 1,5 secondi e i gesti sono tre volte più rapidi. Le nuove pose sono disegni originali dell'assistente, come le altre ([crediti](../CREDITI.md)).

## 3. Icona

Cartina di Cuba con il logo dell'Agente Zero in rosso, su sfondo scuro a griglia. Nessuna bandiera o sigla governativa come soggetto principale. La bozza del maintainer segue già questa idea.

**Proposta:** nella versione finale togliere la scritta "ZERO" sotto il logo, perché alle dimensioni di un telefono si legge poco.

**In uso dal 23 dicembre 2026:** l'icona del maintainer, inquadrata sul mirino, l'agente e le scritte, così nessun ritaglio dei telefoni li taglia. La cornice è tolta e l'isola esce in parte dai bordi. La versione a un colore, per le icone a tema, non ha l'isola.

## 4. Mock e bozza dell'icona

Il documento base lascia uno spazio per il mockup di Sector 07 e per la bozza dell'icona. Esistono entrambi, ma i colori del mock sono superati e per ora le due immagini originali restano fuori dal repository: il mock ricalca la pianta di una stanza del gioco originale ([Licenze e marchi](03-licenze-e-marchi.md#4-cosa-si-può-riprendere)). Si aggiungeranno le versioni definitive.

## 5. Comandi touch

**Deciso il 23 dicembre 2026:** ci si muove con il tocco sulla metà sinistra dello schermo, o con un joystick virtuale se lo si sceglie. I dettagli sono nel [prototipo](20-prototipo.md#2-comandi) e superano i tasti `<` e `>` qui sotto.

Schermo in orizzontale. Dal documento base:

- **barra superiore compatta**: settore, timer, cifrari, stato dei gadget;
- **controlli semitrasparenti in basso**: `<` e `>` a sinistra, `SEARCH` e `JUMP` a destra, più uno slot gadget contestuale;
- pulsanti agli angoli inferiori con deadzone, feedback aptico leggero e gamepad opzionale.

Il funzionamento di ogni pulsante, con la scelta dello strumento e le frecce per i montacarichi, è proposto in [Abilità e poteri](14-abilita-e-strumenti.md#5-comandi).

**Da risolvere:** con questi pulsanti non c'è modo di accovacciarsi, fare la capriola separata dal salto o scendere nei condotti. Consigliato: capriola dentro il salto e le altre due azioni dopo l'MVP.

**Proposta per gli schermi:** l'area di gioco è 16:9. Sui telefoni più larghi, come i 20:9, i controlli stanno nelle fasce laterali e non coprono la stanza. **Dal 24 dicembre 2026 non la coprono su nessuno schermo**: dove le fasce mancano, la stanza si sposta a sinistra e si rimpicciolisce di circa un decimo.

## 6. Schermata di caricamento C64

- **Effetto:** bande orizzontali animate in stile *raster bars* del Commodore 64 durante l'avvio del settore, con una telemetria minimale (*LOADER BUS*, verifica moduli, generazione seed).
- **Vincolo:** l'animazione segue operazioni reali (lettura dei JSON, generazione della mappa, preparazione di audio e cache) e resta rapida, senza attese finte.
- **Accessibilità (proposta):** niente lampeggi rapidi, e un'opzione per ridurre l'animazione.

## 7. Audio

Audio sintetico originale o con [licenza aperta](03-licenze-e-marchi.md#musiche-e-suoni). Niente voci e nessun riferimento alle frasi del vecchio gioco. **Dal 24 dicembre 2026** ci sono 33 effetti e quattro musiche, tutti originali: il documento è [Suoni e musica](26-suoni-e-musica.md).

## 8. Lingue

**Deciso:** inglese, spagnolo, francese, tedesco e italiano, già nel [prototipo](20-prototipo.md#4-schermo-e-lingue). L'app segue la lingua del telefono e usa l'inglese per tutte le altre.
