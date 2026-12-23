# Prototipo giocabile

*Scritto il 23 dicembre 2026.* Il maintainer ha chiesto di arrivare a un prototipo da giocare, senza fermarsi a ogni blocco. Unisce i blocchi 1-3 e 1-4 della [sessione 1](19-sessione-1-scheletro.md) e le parti delle fasi 2, 3 e 4 del [piano](11-mvp-e-piano.md#3-il-piano-passo-passo) che servono per giocare.

![Il prototipo: l'agente rosso cerca in uno schedario della stanza Protocollo](immagini/prototipo.png)

*Schermata simulata al computer, non presa da un telefono.*

## 1. La partita

1. Si parte in **ascensore**, con 20 minuti e la mappa del bunker. Si tocca una stanza per andarci.
2. Le 7 stanze sono ai due lati del pozzo, su 4 piani, **in posti diversi a ogni partita**. Si entra e si esce dalla porta verso l'ascensore.
3. Nei mobili delle prime 6 stanze ci sono 12 frammenti, da 1 a 3 per stanza, in posti diversi a ogni partita.
4. Toccare un robot o cadere nel vuoto costa un minuto e riporta all'ingresso della stanza. Le ricerche già fatte restano.
5. Con tutti i frammenti si apre la porta della sala trasmissioni. Lì si usa la console e si vince.
6. Si perde solo a tempo scaduto.

7. **Il tempo cambia.** Nei mobili ci sono anche 6 lasciapassare falsi, un minuto in più l'uno, e 4 allarmi, 30 secondi in meno. Contando tutto, una partita non dura mai più di 25 minuti. In ascensore il cronometro è fermo.
8. **Un terminale ferma i robot** per 20 secondi. Dalla terza stanza, però, può arrivare l'**Agente X** a richiuderlo ([regole](08-stanze-mappa-e-robot.md#8-lagente-rivale-nelle-stanze)).
9. **I robot inseguono chi vedono**, restando sul loro piano: luce rossa, mezzo secondo di avviso, poi partono ([regole](08-stanze-mappa-e-robot.md#quando-un-robot-ti-vede)).
10. **La pistola EMP** spegne per 5 secondi il primo robot davanti, fino a 8 caselle. Si parte con 4 tacche di batteria su 6; 6 mobili ne danno 2 l'uno.
11. **Doppia capriola e bordi:** con due tocchi su SALTA si arriva a un bordo alto un piano, ci si resta appesi e si sale ([movimenti](14-abilita-e-strumenti.md#1-movimenti)).

![La mappa dell'ascensore: le stanze ai due lati del pozzo, con i mobili cercati in ognuna](immagini/ascensore.png)

*Schermata simulata, con tutte le stanze già visitate. All'inizio sono punti di domanda.*

![L'Agente X richiude il terminale della stanza Protocollo, mentre i robot sono fermi](immagini/agente-x.png)

*Schermata simulata: l'Agente X al terminale, con la porta di servizio da cui è entrata.*

## 2. Comandi

| Comando | Cosa fa |
| --- | --- |
| **Pollice sulla metà sinistra** dello schermo, scorrendo di lato | Correre. Basta poco per cambiare verso, perché il punto di partenza segue il dito |
| Lo stesso, in su o in giù, sul montacarichi | Salire e scendere |
| In su o in giù, appesi a un bordo | Arrampicarsi o lasciarsi cadere |
| **SALTA** | Saltare. L'altezza è sempre la stessa, anche tenendo premuto |
| **SALTA** di nuovo, in aria | Doppia capriola, una casella più in alto. Appesi a un bordo, stacca dalla parete |
| **EMP** | Sparare davanti a sé. Usa una tacca anche se va a vuoto |
| **CERCA**, tenuto premuto da fermi | Cercare in un mobile, usare un terminale o la console |
| Pausa, in alto a destra, o il tasto Indietro | Fermare la partita |
| Lucchetto, sotto la pausa | Scegliere tocco o joystick e spostare i tasti |

**Sul PC** si gioca con la tastiera: vedi [Versione PC](21-versione-pc-e-itch.md#4-comandi-sul-pc).

**Tocco o joystick.** Il tocco è quello iniziale. Il joystick è lo stick virtuale di Pagan Rebirth, dello stesso autore: ha un posto fisso, che si può spostare. Si cambia toccando *Movimento* con il lucchetto aperto.

**Spostare i tasti.** Toccando il lucchetto si apre, il gioco si ferma e compaiono i tasti. Si trascinano dove si vuole, senza poter uscire dallo schermo. *Posizioni iniziali* li rimette a posto. Un altro tocco sul lucchetto li blocca e lascia il gioco in pausa, per riprendere con calma. Le scelte restano salvate anche chiudendo l'app.

I terminali riportano anche i montacarichi alla posizione iniziale. Il cono di luce del robot diventa rosso quando vede l'agente: per ora è solo un avviso.

## 3. Cosa manca

| Manca | Arriva in |
| --- | --- |
| Nuove regole di terminali, rivale e mobili, con gli altri [bonus](14-abilita-e-strumenti.md#4-i-poteri) | Fase 5 |
| Cifrario da ruotare: qui basta trovare i frammenti | Fase 5 |
| Salvataggio: se Android chiude l'app, la partita si perde | Fase 5 |
| Suoni, storia, grafica definitiva | Fase 6 |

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
| `:core` | `Rival` | L'Agente X, dall'arrivo all'uscita |
| `:core` | `Tuning` | **Tutti i numeri del bilanciamento** |
| `:data` | `RoomLibrary`, `rooms.json` | Le 7 stanze |
| `:ui` | `GameLoop`, `GameViewModel` | Passi fissi, 60 al secondo, e partita conservata quando la schermata si ricrea |
| `:ui` | `TouchControls`, `MoveTouch`, `ControlLayout`, `ControlViews`, `ControlStore` | Tocco, joystick e tasti: lettura, posizioni, disegno e salvataggio con DataStore |
| `:ui` | `ElevatorScreen` | La mappa dell'ascensore |
| `:ui` | `Hud`, `GameTexts` | Barra in alto, messaggi |
| `:ui` | `RoomViewport`, `BunkerPainter`, `ActorPainter`, `Sprites`, `BunkerColors` | Disegno |
| `:ui` | `KeyControls` | Tastiera, per il PC |
| `:ui` | `GameScreen` | Mette insieme il tutto |
| `:app` | `MainActivity` | Avvio su Android |
| `:desktop` | `Main` | Finestra del PC |

Per provare un salto più alto o un robot più lento si cambia un numero in `core/src/main/kotlin/io/github/michelelopsdev/zeroagent/core/Tuning.kt`.

## 6. Verifiche

- **83 test verdi**, lint senza segnalazioni.
- Un test usa la fisica vera e controlla che, entrando da ognuno dei due lati di ogni stanza e potendo uscire solo da lì, si raggiungano tutti i mobili e i terminali, senza punti in cui restare bloccati. Ha trovato due stanze in cui era possibile: ora hanno un [terminale in più](13-stanze-dell-mvp.md). **I robot non sono considerati.**
- Restare fermi all'ingresso per un minuto non porta mai a una cattura, in nessuna stanza.
- Schermate simulate: ascensore, tocco, joystick, opzioni, le 7 stanze, inizio, pausa, vittoria e sconfitta, su schermi 20:9, 16:9, tablet e finestra verticale, in cinque lingue.

- **Sul telefono del maintainer** (motorola razr 60 ultra, Android 17), con ascensore e tocco, prima dell'Agente X: tutte le 6 stanze si aprono; tocco, joystick, ricerca, montacarichi, terminale, allarme, cattura e tempo fermo in ascensore funzionano; nessun errore. In una stanza, 0 fotogrammi in ritardo su 3771 in un minuto. Entrando in una stanza un paio di fotogrammi sono lenti, fino a 113 millesimi. Non provati: correre e saltare con due dita, il lasciapassare, la fine della partita.
- **Agente X, sullo stesso telefono:** arriva, richiude il terminale, rinuncia se le si resta davanti; i robot si fermano e ripartono. Nessun fotogramma in ritardo. Dopo questa prova la porta di servizio è stata allontanata da quella dell'ascensore e X si ferma un passo prima del terminale: due correzioni provate solo con i test.
- **Con la prima versione del prototipo**, sullo stesso telefono: si avvia in circa 0,2 secondi, nessun errore, partita conservata uscendo e rientrando. In due prove da un minuto a 60 Hz, il 2,2% e il 3,1% dei fotogrammi era in ritardo, con punte di 70-77 millesimi. La causa trovata: lo sfondo si ridisegnava a ogni secondo del cronometro. Ora si ridisegna solo quando cambiano la stanza o le porte. Rimisurato per un minuto: nessun fotogramma in ritardo su 3647, il più lento di 11 millesimi. Passando alla seconda stanza due fotogrammi hanno superato i 100 millesimi, probabilmente per lo sfondo nuovo; le altre stanze non sono ancora misurate.

**Da giudicare giocando:** prontezza dei comandi, comodità dei tasti, difficoltà dei robot.

Difetto noto: sugli schermi 16:9 non ci sono fasce laterali, quindi i tasti, trasparenti, coprono un pezzo della stanza. Si possono spostare.

## 7. Cosa guardare giocando

- **Salto**: altezza e distanza sono giuste? Si atterra dove ci si aspetta?
- **Comandi**: meglio il tocco o il joystick? Rispondono subito?
- **Ascensore**: la mappa si capisce al primo sguardo?
- **Fluidità**: ci sono scatti? Si misura con la configurazione **installa release**.
- **Agente X**: dà tensione o dà fastidio? Compare troppo spesso?
- **Inseguimento**: si fa in tempo a scappare o a sparare? 4 tacche bastano?
- **Bordi**: ci si aggrappa quando si vuole, o anche quando non si vorrebbe?
- **Robot**: troppo facili, troppo difficili, troppo veloci?
- **Tempo**: 20 minuti sono pochi o troppi? Lasciapassare e allarmi si sentono?
- **Stanze**: ce n'è una confusa o noiosa?
