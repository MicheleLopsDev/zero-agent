# Prototipo giocabile

*Scritto il 23 dicembre 2026.* Il maintainer ha chiesto di arrivare a un prototipo da giocare, senza fermarsi a ogni blocco. Unisce i blocchi 1-3 e 1-4 della [sessione 1](19-sessione-1-scheletro.md) e le parti delle fasi 2, 3 e 4 del [piano](11-mvp-e-piano.md#3-il-piano-passo-passo) che servono per giocare.

![Il prototipo: l'agente rosso cerca in uno schedario della stanza Protocollo](immagini/prototipo.png)

*Schermata simulata al computer, non presa da un telefono.*

## 1. La partita

1. Si parte dalla prima stanza, *Protocollo*, con 25 minuti.
2. Le 7 stanze sono **in fila**, da sinistra a destra. Dalle porte si passa a quella accanto.
3. Nei mobili delle prime 6 stanze ci sono 12 frammenti, da 1 a 3 per stanza, in posti diversi a ogni partita.
4. Toccare un robot o cadere nel vuoto costa un minuto e riporta all'ingresso della stanza. Le ricerche già fatte restano.
5. Con tutti i frammenti si apre la porta della sala trasmissioni. Lì si usa la console e si vince.
6. Si perde solo a tempo scaduto.

## 2. Comandi

| Comando | Cosa fa |
| --- | --- |
| Frecce a sinistra dello schermo | Correre |
| **SALTA** | Saltare: un tocco breve fa un salto basso, uno lungo un salto alto |
| **CERCA**, tenuto premuto da fermi | Cercare in un mobile, usare un terminale o la console |
| Frecce su e giù, solo sul montacarichi | Salire e scendere |
| Pausa, in alto a destra, o il tasto Indietro | Fermare la partita |
| Lucchetto, sotto la pausa | Spostare i tasti |

**Spostare i tasti.** Toccando il lucchetto si apre, il gioco si ferma e compaiono tutti i tasti, anche quelli del montacarichi. Si trascinano dove si vuole, senza poter uscire dallo schermo. *Posizioni iniziali* li rimette a posto. Un altro tocco sul lucchetto li blocca e lascia il gioco in pausa, per riprendere con calma. Le posizioni restano salvate anche chiudendo l'app.

I terminali riportano i montacarichi alla posizione iniziale. Il cono di luce del robot diventa rosso quando vede l'agente: per ora è solo un avviso.

## 3. Cosa manca

| Manca | Arriva in |
| --- | --- |
| Percorso casuale, mappa, corridoi e ascensori | Fase 4 |
| Cifrario da ruotare: qui basta trovare i frammenti | Fase 5 |
| EMP, Scanner e batterie | Fase 5 |
| Salvataggio: se Android chiude l'app, la partita si perde | Fase 5 |
| Suoni, storia, grafica definitiva | Fase 6 |
| **Movimento con il tocco**, con le frecce facoltative: idea del maintainer, rimandata | Da decidere dopo le prove del prototipo |

## 4. Schermo e lingue

- **Sempre in orizzontale**, in entrambi i versi. Da Android 16 il sistema ignora questa richiesta sugli schermi grandi, [tranne per i giochi](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored): per questo il manifest dichiara `appCategory="game"`. Se la finestra è comunque verticale, la stanza resta intera, con i comandi sotto.
- **Cinque lingue**: inglese, spagnolo, francese, tedesco e italiano, nomi delle stanze compresi. L'app segue la lingua del telefono; per tutte le altre usa l'inglese. Dalle impostazioni di Android 13 o successivo si può scegliere una lingua solo per il gioco.
- **Nessun testo nel codice**: sono tutti in `app/src/main/res/values*/strings.xml`. Le traduzioni sono dell'assistente e vanno rilette da chi parla la lingua.

## 5. Il codice

| Modulo | Classi | Cosa fanno |
| --- | --- | --- |
| `:core` | `Cell`, `RoomPlan`, `RoomPlanParser`, `RoomFormatException` | Leggono la pianta di una stanza |
| `:core` | `RoomMap`, `Room` | La stanza pronta per giocare: piani, robot, montacarichi, mobili, porte |
| `:core` | `Agent`, `AgentMovement`, `Box`, `Lift`, `Robot`, `RoomSimulation` | Movimento e contatti, un passo alla volta |
| `:core` | `Game`, `GameState`, `GameInput`, `Fragments` | La partita: ricerca, cattura, tempo, passaggio tra le stanze |
| `:core` | `Tuning` | **Tutti i numeri del bilanciamento** |
| `:data` | `RoomLibrary`, `rooms.json` | Le 7 stanze |
| `:app` | `GameLoop`, `GameViewModel` | Passi fissi, 60 al secondo, e partita conservata quando la schermata si ricrea |
| `:app` | `TouchControls`, `GameButtons`, `ButtonLayout`, `ButtonStore` | Comandi touch, tasti, loro posizioni e salvataggio con DataStore |
| `:app` | `Hud`, `GameTexts` | Barra in alto, messaggi |
| `:app` | `RoomViewport`, `BunkerPainter`, `ActorPainter`, `Sprites`, `BunkerColors` | Disegno |
| `:app` | `GameScreen`, `MainActivity` | Mettono insieme il tutto |

Per provare un salto più alto o un robot più lento si cambia un numero in `core/src/main/kotlin/io/github/michelelopsdev/zeroagent/core/Tuning.kt`.

## 6. Verifiche

- **41 test verdi**, lint senza segnalazioni.
- Un test usa la fisica vera e controlla che, da entrambi gli ingressi di ogni stanza, si raggiungano tutti i mobili, i terminali e le due porte, senza punti in cui restare bloccati. **I robot non sono considerati.**
- Restare fermi all'ingresso per un minuto non porta mai a una cattura, in nessuna stanza.
- Schermate simulate: le 7 stanze, inizio, pausa, vittoria e sconfitta, su schermi 20:9, 16:9, tablet e finestra verticale, in cinque lingue.

- **Sul telefono del maintainer** (motorola razr 60 ultra, Android 17), prima dello spostamento dei tasti: si avvia in circa 0,2 secondi, nessun errore, partita conservata uscendo e rientrando. In due prove da un minuto a 60 Hz, il 2,2% e il 3,1% dei fotogrammi era in ritardo, con punte di 70-77 millesimi. La causa trovata: lo sfondo si ridisegnava a ogni secondo del cronometro. Ora si ridisegna solo quando cambiano la stanza o le porte. Rimisurato per un minuto: nessun fotogramma in ritardo su 3647, il più lento di 11 millesimi. Passando alla seconda stanza due fotogrammi hanno superato i 100 millesimi, probabilmente per lo sfondo nuovo; le altre stanze non sono ancora misurate.

**Da giudicare giocando:** prontezza dei comandi, comodità dei tasti, difficoltà dei robot.

Difetto noto: sugli schermi 16:9 non ci sono fasce laterali, quindi i tasti, trasparenti, coprono un pezzo della stanza. Si possono spostare.

## 7. Cosa guardare giocando

- **Salto**: altezza e distanza sono giuste? Si atterra dove ci si aspetta?
- **Comandi**: rispondono subito? I pulsanti sono dove cadono i pollici?
- **Fluidità**: ci sono scatti? Si misura con la configurazione **installa release**.
- **Robot**: troppo facili, troppo difficili, troppo veloci?
- **Tempo**: 25 minuti sono pochi o troppi?
- **Stanze**: ce n'è una confusa o noiosa?
