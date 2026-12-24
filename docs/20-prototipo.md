# Prototipo giocabile

*Scritto il 23 dicembre 2026.* Il maintainer ha chiesto di arrivare a un prototipo da giocare, senza fermarsi a ogni blocco. Unisce i blocchi 1-3 e 1-4 della [sessione 1](19-sessione-1-scheletro.md) e le parti delle fasi 2, 3 e 4 del [piano](11-mvp-e-piano.md#3-il-piano-passo-passo) che servono per giocare.

![Il prototipo: l'agente rosso cerca in uno schedario della stanza Protocollo](immagini/prototipo.png)

*Schermata simulata al computer, non presa da un telefono.*

## 1. La partita

Qui le regole con i numeri del livello 1. Vincendolo si passa al **[livello 2](22-stanze-del-livello-2.md)**: 5 stanze nuove, robot sentinella e Scanner. Poi al **[livello 3](23-stanze-del-livello-3.md)**: altre 5, robot con il raggio ed Esca. L'ultimo è il **[livello 4](24-stanze-del-livello-4.md)**: 6 stanze e il Passe-partout. Durante le prove i livelli sono tutti aperti da subito.

1. Si parte in **ascensore**, con **9 minuti** e la mappa del bunker. Si tocca una stanza per andarci. In ascensore il cronometro è fermo.
2. Le 7 stanze sono ai due lati del pozzo, su 4 piani, **in posti diversi a ogni partita**. Si entra e si esce dalla porta verso l'ascensore.
3. Ogni stanza ha **2 terminali**. Quando sono sbloccati tutti e due insieme la stanza è completata e dà **un frammento per terminale**, che non si perdono più. La spia è rossa se il terminale è chiuso, bianca se è sbloccato.
4. Un terminale rimette anche a posto i montacarichi e ferma i robot per 20 secondi.
5. **L'Agente X** arriva dopo 90 secondi passati in una stanza, con un avviso 10 secondi prima, e richiude l'ultimo terminale sbloccato. Mai nella prima stanza, né in quelle completate ([regole](08-stanze-mappa-e-robot.md#8-lagente-rivale-nelle-stanze)).
6. **Nei mobili ci sono bonus.** In ogni stanza due danno 75 secondi, e uno di questi ha una **spia accesa**. Gli altri: batterie, mappa, Scudo, Rampino, Disturbo radio, 3 allarmi e due **potenziamenti** che durano fino alla fine: terminali sbloccati in metà tempo e montacarichi chiamati da lontano ([elenco](18-bilanciamento.md#3-cosa-cè-nei-mobili)).
7. **Un biglietto scritto a mano per livello**, nel primo mobile aperto dalla seconda stanza in poi, con un consiglio vero su un'altra stanza: una spia accesa in più sul tempo oppure le trappole nascoste, che da quel momento si vedono. Mentre si legge il gioco è in pausa, e dalla pausa si rilegge.
8. Toccare un robot o cadere nel vuoto costa un minuto e riporta all'ingresso della stanza. Ciò che si è fatto resta.
9. In ascensore si risolve il [**cifrario**](17-cifrario.md): ogni frammento è un anello da ruotare finché le linee continuano. Con i 12 anelli a posto si apre la sala finale: lì si usa la console e si vince il livello. Nel livello 4 c'è invece il [percorso finale](29-percorso-finale.md). Si perde solo a tempo scaduto; dopo tre sconfitte di fila si può ripartire con 5 minuti in più.

10. **I robot inseguono chi vedono**, restando sul loro piano: luce rossa, mezzo secondo di avviso, poi partono ([regole](08-stanze-mappa-e-robot.md#quando-un-robot-ti-vede)).
11. **La pistola EMP** spegne il primo robot davanti, fino a 8 caselle. Un colpo **svuota la batteria**: il robot resta spento 2,5 secondi per ogni tacca che c'era, quindi 10 con le 4 iniziali. Si parte con 4 tacche di batteria su 6. **La batteria si ricarica da sola**, una tacca ogni 20 secondi, e più in fretta per ognuna delle 6 batterie trovate nei mobili ([regole](14-abilita-e-strumenti.md#2-energia)).
12. **Doppia capriola e bordi:** con due tocchi su SALTA si arriva a un bordo alto un piano, ci si resta appesi e si sale. Usa una tacca ([movimenti](14-abilita-e-strumenti.md#1-movimenti)).

![L'agente in cabina con il pad e la mappa dell'ascensore: le stanze ai due lati del pozzo, con i terminali sbloccati e i bonus rimasti in ognuna](immagini/ascensore.png)

*Schermata simulata, nel livello 4 e con la mappa già trovata: senza, il numero dei bonus non si vede.*

![L'Agente X richiude il terminale della stanza Protocollo, mentre i robot sono fermi](immagini/agente-x.png)

*Schermata simulata: l'Agente X al terminale, con la porta di servizio da cui è entrata.*

![Il cifrario: un disco con tre anelli e, accanto, le righe dei piani già scoperte](immagini/cifrario.png)

*Schermata simulata: 8 frammenti trovati, due dischi risolti e il terzo in corso.*

**Punteggio e record.** 100 punti per frammento e uno per ogni secondo rimasto. Il record è separato per agente e per livello, e si vede nella schermata iniziale e alla vittoria. I 5 minuti di aiuto non danno punti.

**La partita si salva da sola** e, riaprendo il gioco, riprende dalla pausa nel punto esatto in cui era.

### Il secondo agente, in prova

Nella schermata iniziale, e a fine partita, si sceglie tra **Agente Zero** e **Agente X**. Nella versione definitiva l'Agente X si sblocca dopo aver finito i quattro livelli; in quella [di prova](30-uscita.md#1-le-due-versioni) c'è da subito. Per cambiare agente a metà partita: pausa, poi *Nuova partita*.

- Stanze, tempo, batteria e bonus sono gli stessi. A richiudere i terminali viene l'altro agente.
- X non ha pistola, doppia capriola né arrampicata. Cosa sa fare lo dice la schermata iniziale.

## 2. Comandi

| Comando | Cosa fa |
| --- | --- |
| **Pollice sulla metà sinistra** dello schermo, scorrendo di lato | Correre. Basta poco per cambiare verso, perché il punto di partenza segue il dito |
| Lo stesso, in su o in giù, sul montacarichi | Salire e scendere. Mentre il montacarichi si muove si può camminare, saltare e scendere al volo: lui arriva comunque alla fermata |
| In su o in giù, appesi a un bordo | Arrampicarsi o lasciarsi cadere |
| **SALTA** | Saltare. L'altezza è sempre la stessa, anche tenendo premuto |
| **SALTA** di nuovo, in aria | Doppia capriola, una casella più in alto, con una tacca di batteria. Appesi a un bordo, stacca dalla parete |
| **EMP** | Sparare davanti a sé. Svuota la batteria anche se va a vuoto |
| **RADIO**, **SCAN**, **LURE** o **KEY**, al posto di EMP con il Disturbo radio, lo Scanner, l'Esca o il Passe-partout in mano | Un tocco lo usa; tenuto premuto mezzo secondo si torna alla pistola |
| **SPARISCI**, al posto di EMP con l'Agente X | Il suo potere, spiegato nella schermata iniziale |
| **CERCA**, tenuto premuto da fermi | Cercare in un mobile, usare un terminale o la console. Per un'altra ricerca bisogna lasciarlo e premerlo di nuovo. Dove non c'è niente da cercare chiama il montacarichi: dal bordo del suo pozzo, o da tutto il piano con il Telecomando |
| Pausa, in alto a destra, o il tasto Indietro | Fermare la partita |
| Nota e altoparlante, in alto a destra nella schermata iniziale e in pausa | Accendere e spegnere la [musica e gli effetti](26-suoni-e-musica.md) |
| Lucchetto, in alto a sinistra | Scegliere tocco o joystick e spostare i tasti |

**Sul PC** si gioca con la tastiera: vedi [Versione PC](21-versione-pc-e-itch.md#4-comandi-sul-pc).

**Con un gamepad**, su Android e sul PC, si gioca subito, senza configurare niente: vedi gli stessi comandi. Le scritte cambiano da sole secondo l'ultima cosa usata; toccando lo schermo tornano i tasti.

**Tocco o joystick.** Il tocco è quello iniziale. Il joystick è lo stick virtuale di Pagan Rebirth, dello stesso autore: ha un posto fisso, che si può spostare. Si cambia toccando *Movimento* con il lucchetto aperto.

**Dove stanno.** Sui telefoni lunghi i tre tasti sono in colonna di fianco alla stanza e non la coprono, da qualunque lato sia la fotocamera. Dove di fianco non c'è posto, la stanza si sposta a sinistra e si rimpicciolisce un po'.

**Spostare i tasti.** Toccando il lucchetto, in alto a sinistra, si apre, il gioco si ferma e compaiono i tasti. Si trascinano dove si vuole, senza poter uscire dallo schermo. *Posizioni iniziali* li rimette a posto. Un altro tocco sul lucchetto li blocca e lascia il gioco in pausa, per riprendere con calma. Le scelte restano salvate anche chiudendo l'app.

I terminali riportano anche i montacarichi alla posizione iniziale. Il cono di luce del robot diventa rosso quando vede l'agente: poi insegue, e se lo perde [lo cerca](31-robot-e-pedane.md).

## 3. Cosa manca

| Manca | Arriva in |
| --- | --- |
| Grafica definitiva | Fase 6 |

La [storia](27-storia-nel-gioco.md) c'è, ma i suoi testi non sono nel repository: chi compila il gioco da qui gioca senza.

## 4. Schermo e lingue

- **Sempre in orizzontale**, in entrambi i versi. Da Android 16 il sistema ignora questa richiesta sugli schermi grandi, [tranne per i giochi](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored): per questo il manifest dichiara `appCategory="game"`. Se la finestra è comunque verticale, la stanza resta intera, con i comandi sotto.
- **Cinque lingue**: inglese, spagnolo, francese, tedesco e italiano, nomi delle stanze compresi. L'app segue la lingua del telefono; per tutte le altre usa l'inglese. Dalle impostazioni di Android 13 o successivo si può scegliere una lingua solo per il gioco.
- **Nessun testo nel codice**: sono tutti in `ui/src/commonMain/composeResources/values*/strings.xml`. Le traduzioni sono dell'assistente e vanno rilette da chi parla la lingua.

## 5. Il codice

| Modulo | Classi | Cosa fanno |
| --- | --- | --- |
| `:core` | `Cell`, `RoomPlan`, `RoomPlanParser`, `RoomFormatException` | Leggono la pianta di una stanza |
| `:core` | `RoomMap`, `Room` | La stanza pronta per giocare: piani, robot, montacarichi, mobili, porte |
| `:core` | `Agent`, `AgentMovement`, `Box`, `Lift`, `Robot`, `RoomSimulation` | Movimento e contatti, un passo alla volta |
| `:core` | `Game`, `GameState`, `GameInput`, `Content` | La partita: ricerca, contenuto dei mobili, cattura, tempo |
| `:core` | `Elevator`, `RoomPlace` | Posizione delle stanze e cabina |
| `:core` | `Rival`, `RivalVisits` | Il rivale, cioè l'agente con cui non si gioca: dall'arrivo all'uscita, e quando compare |
| `:core` | `Climbing`, `Shot`, `Power` | Bordi, pistola EMP, tasto POWER con Scudo, Rampino, Disturbo radio, Scanner ed Esca |
| `:core` | `Terminals` | Lo sblocco dei terminali e il Passe-partout |
| `:core` | `Lure` | Il lancio dell'Esca e quali robot attira |
| `:core` | `RobotFloor` | Dove può camminare un robot, pedane comprese |
| `:core` | `LiftMovement` | I montacarichi in viaggio, con o senza l'agente sopra, e chiamati da lontano |
| `:core` | `Dash` | Il movimento in aria dell'Agente X |
| `:core` | `Cipher`, `NewGame` | Il cifrario e l'inizio di una partita |
| `:core` | `Contents`, `Searching` | Cosa c'è nei mobili e cosa succede aprendoli |
| `:core`, `:ui` | `Note`, `NoteScreen` | Il biglietto del livello: che consiglio dà e come si legge |
| `:core` | `Tuning` | **Tutti i numeri del bilanciamento** |
| `:data` | `RoomLibrary`, `rooms.json` | Le stanze, livello per livello |
| `:data` | `GameJson` | La partita da salvare, in JSON |
| `:ui` | `GameLoop`, `GameViewModel` | Passi fissi, 60 al secondo, e partita conservata quando la schermata si ricrea |
| `:ui` | `TouchControls`, `MoveTouch`, `ControlLayout`, `ControlViews`, `ControlStore` | Tocco, joystick e tasti: lettura, posizioni, disegno e salvataggio con DataStore |
| `:ui` | `ElevatorScreen` | La cabina e la mappa dell'ascensore |
| `:ui` | `StoryScreen`, `ComicScreen`, `CardScreen`, `TalkPlayer` | La [storia](27-storia-nel-gioco.md): pagine, vignette, schede e fumetti nelle stanze |
| `:ui` | `Waiting` | Le animazioni dell'agente fermo e con il pad |
| `:ui` | `CipherScreen`, `CipherDisk` | Il cifrario |
| `:ui` | `GameStore` | Salvataggio della partita e dei livelli finiti con DataStore |
| `:ui` | `Hud`, `GameTexts` | Barra in alto, messaggi |
| `:ui` | `RoomViewport`, `BunkerPainter`, `ActorPainter`, `Sprites`, `BunkerColors` | Disegno |
| `:ui` | `Sound`, `GameSounds`, `GameAudio`, `AudioSwitches` | Suoni e musiche: quali sono, quando servono, scelte del giocatore |
| `:ui` | `AudioPlayer`, `AndroidAudioPlayer`, `DesktopAudioPlayer`, `AudioMixer` | Come si suona su Android e sul PC |
| `:ui` | `KeyControls` | Tastiera, per il PC |
| `:ui` | `GameScreen` | Mette insieme il tutto |
| `:app` | `MainActivity` | Avvio su Android |
| `:ui` | `Gamepad` | Traduce i tasti del gamepad in quelli della tastiera |
| `:app`, `:desktop` | `PadReader` | Legge il gamepad collegato |
| `:desktop` | `Main`, `WindowStore` | Finestra del PC, con la misura ricordata |

Per provare un salto più alto o un robot più lento si cambia un numero in `core/src/main/kotlin/io/github/michelelopsdev/zeroagent/core/Tuning.kt`.

## 6. Verifiche

- **230 test verdi**, lint senza segnalazioni.
- Un test usa la fisica vera e controlla che, entrando da ognuno dei due lati di ogni stanza e potendo uscire solo da lì, si raggiungano tutti i mobili e i terminali, senza punti in cui restare bloccati. Ha trovato due stanze in cui era possibile: ora hanno un [terminale in più](13-stanze-dell-mvp.md). Il controllo è ripetuto per i due agenti: con ognuno senza usare la batteria, con Zero e la doppia capriola, con X e i suoi movimenti in aria. **I robot non sono considerati.**
- Una partita salvata e riletta è identica e continua allo stesso modo: provato con entrambi gli agenti in 300 momenti casuali.
- Restare fermi all'ingresso per un minuto non porta mai a una cattura, in nessuna stanza.
- Schermate simulate: ascensore, tocco, joystick, opzioni, le 7 stanze, inizio, pausa, vittoria e sconfitta, su schermi 20:9, 16:9, tablet e finestra verticale, in cinque lingue.

- **Sul telefono del maintainer, il 23 dicembre 2026, prima dei potenziamenti e del livello 2:** batteria che si ricarica, EMP che la svuota, salto e corsa sui montacarichi, cifrario, partita ripresa dopo aver chiuso l'app e Agente X funzionano. Nessun fotogramma in ritardo su 2.288.
- **Potenziamenti e livello 2, sullo stesso telefono:** visitate tutte le stanze tranne la finale, che è sigillata; completate quattro stanze su cinque; Scanner, Decodificatore, Telecomando, sentinelle e ripresa della partita funzionano. 27 fotogrammi in ritardo su 53.102, nessun errore. Non provati: la Torre radio fino in fondo, il cifrario e la sala finale del livello 2. La schermata iniziale non ci stava tutta: ora scorre solo il testo e le scelte si vedono sempre.
- **Livello 3, sullo stesso telefono:** due stanze completate e un difetto corretto ([dettagli](23-stanze-del-livello-3.md#8-cosa-è-stato-controllato)).
- **Livello 4, sullo stesso telefono:** viste tutte e sei le stanze, completate Caldaie, Poligono e Archivio segreto. Passe-partout ed Esca funzionano; 0,08% di fotogrammi in ritardo, nessun errore. Corretti due difetti grafici: l'icona del bonus offerto era coperta dalla barra della ricerca, e gli avvisi coprivano l'agente sul piano più alto. Non provati: cifrario e sala finale, il livello con X.

- **Un giocatore automatico ha vinto tutti e quattro i livelli, con Zero e con X**, il 24 dicembre 2026: usa la schermata vera, i tasti, la fisica e i robot, risolve i cifrari e trasmette dalla sala finale. Nessuna cattura, tra 1514 e 1654 punti, record salvati. Conosce le mappe: dimostra che ogni livello si può finire, non quanto è difficile.
- **Versione per PC provata su Windows**, stesso giorno: si apre in 2,4 secondi, ricorda misura e schermo intero, audio senza errori, 60 fotogrammi al secondo, livello 3 e cinque stanze del livello 4 con X. Resta **un fotogramma lento, circa 130 millesimi, solo al primo ingresso in una stanza dopo l'avvio**: negli ingressi successivi il peggiore è di 32 millesimi, di solito meno di 20. Corretti dopo questa prova: nomi lunghi tagliati in ascensore, icone dei suoni sopra altri tasti, tasti del cifrario schiacciati sugli schermi piccoli, Esc che dalla schermata iniziale tornava alla pausa invece che al gioco. Non provati: un gamepad vero e il ritorno alla finestra con F11.
- **Sotto i due minuti** i gesti d'attesa diventano più frequenti, controllato con entrambi gli agenti.

- **Una partita intera vinta su Windows**, con comandi mandati da uno script che conosce le mappe: 12 frammenti, circa 5 minuti usati e 10 rimasti. Non dice quanto è difficile per una persona. Bordi, terminali doppi, Agente X, scambio dei bonus e Rampino funzionano. Circa il 24% di un solo core, 305 MB, almeno 49 fotogrammi al secondo (limite del metodo di misura). Non visti: lo Scudo nel momento in cui salva, il Disturbo radio che ritarda l'Agente X.
- **Agente X provato su Windows** a mano: scelta con frecce e mouse, movimenti, invisibilità, arrivo di Zero come rivale e *Nuova partita* funzionano. Non provata una partita intera con X.
- **Pistola, inseguimento e ricerca provati su Windows** a mano: il robot si spegne per 5 secondi e si attraversa, quello che vede parte dopo mezzo secondo, correndo si scappa.
- **Sul telefono del maintainer, con pistola e inseguimento:** entrando in ognuna delle 6 stanze un solo fotogramma è in ritardo, tra 81 e 113 millesimi. L'introduzione era più lunga dello schermo: è stata accorciata, e le altre spiegazioni sono nella pausa.
- **Sul telefono del maintainer** (motorola razr 60 ultra, Android 17), con ascensore e tocco, prima dell'Agente X: tutte le 6 stanze si aprono; tocco, joystick, ricerca, montacarichi, terminale, allarme, cattura e tempo fermo in ascensore funzionano; nessun errore. In una stanza, 0 fotogrammi in ritardo su 3771 in un minuto. Entrando in una stanza un paio di fotogrammi sono lenti, fino a 113 millesimi. Non provati: correre e saltare con due dita, il lasciapassare, la fine della partita.
- **Agente X, sullo stesso telefono:** arriva, richiude il terminale, rinuncia se le si resta davanti; i robot si fermano e ripartono. Nessun fotogramma in ritardo. Dopo questa prova la porta di servizio è stata allontanata da quella dell'ascensore e X si ferma un passo prima del terminale: due correzioni provate solo con i test.
- **Con la prima versione del prototipo**, sullo stesso telefono: si avvia in circa 0,2 secondi, nessun errore, partita conservata uscendo e rientrando. In due prove da un minuto a 60 Hz, il 2,2% e il 3,1% dei fotogrammi era in ritardo, con punte di 70-77 millesimi. La causa trovata: lo sfondo si ridisegnava a ogni secondo del cronometro. Ora si ridisegna solo quando cambiano la stanza o le porte. Rimisurato per un minuto: nessun fotogramma in ritardo su 3647, il più lento di 11 millesimi. Passando alla seconda stanza due fotogrammi hanno superato i 100 millesimi, probabilmente per lo sfondo nuovo; le altre stanze non sono ancora misurate.

**Da giudicare giocando:** prontezza dei comandi, comodità dei tasti, difficoltà dei robot.

I tre tasti non coprono la stanza su nessuno schermo. Il joystick, per chi lo sceglie, sugli schermi 16:9 ne copre l'angolo in basso a sinistra.

## 7. Cosa guardare giocando

- **Salto**: altezza e distanza sono giuste? Si atterra dove ci si aspetta?
- **Comandi**: meglio il tocco o il joystick? Rispondono subito?
- **Ascensore**: la mappa si capisce al primo sguardo?
- **Fluidità**: ci sono scatti? Si misura con la configurazione **installa release**.
- **Agente X**: 90 secondi sono pochi o troppi? Dà tensione o dà fastidio?
- **Inseguimento**: si fa in tempo a scappare o a sparare? La ricarica è giusta, lenta o troppo generosa?
- **Bordi**: ci si aggrappa quando si vuole, o anche quando non si vorrebbe?
- **Robot**: troppo facili, troppo difficili, troppo veloci?
- **Tempo**: 9 minuti più quelli nei mobili bastano? La spia aiuta a decidere dove cercare?
- **Bonus**: tenerne uno solo è una scelta interessante o una seccatura?
- **Agente X**: si sente diverso da Zero? È più difficile, ma non frustrante?
- **Cifrario**: si capisce senza spiegazioni? È troppo facile?
- **Stanze**: ce n'è una confusa o noiosa?
