# La schermata iniziale

*Scritto il 25 dicembre 2026.* Le richieste del maintainer dopo aver giocato la 1.0.0-rc8, tutte nella rc9; la rc10 corregge la cornice, tagliata in un angolo, e la scritta sui livelli bloccati.

*Qui non ci sono anticipazioni sulla storia.*

## In breve

| Richiesta | Che cosa cambia |
| --- | --- |
| La versione di prova come quella definitiva | Livelli e dossier si aprono giocando in tutte e due |
| Dare risalto alla scelta tra Zero e X | Due riquadri grandi; quello scelto ha la cornice del suo colore |
| I due agenti sbloccati da subito | Si può cominciare da chi si vuole |
| Dossier diviso per livelli | Quattro parti, ognuna si apre finendo il suo livello |

## 1. Che cosa si vede

1. **I due agenti**, fianco a fianco: disegno, livelli finiti e record. Chi è scelto ha una **cornice spessa, rossa per Zero e blu per X**; l'altro è attenuato.
2. **I suoi quattro livelli**, nello stesso colore. Quelli bloccati sono grigi: toccandoli si legge quale livello finire prima.
3. **I pulsanti:** *Gioca*, *Riprendi* se c'è una partita in corso, *Scheda*, *Dossier*, *Come si gioca*, *Crediti*.

Le istruzioni sono passate in *Come si gioca*, che si apre da solo la prima volta che si gioca con un agente. Prima un tocco ovunque iniziava la partita; ora serve *Gioca*.

## 2. Che cosa si apre giocando

- **Livelli, record e dossier sono separati per agente.**
- Finire un livello apre il successivo e la sua parte di dossier.
- Dopo il livello 4 si torna alla schermata iniziale. Dalle altre schermate di fine partita ci si arriva con *Menu*.
- I progressi delle versioni precedenti restano validi.

## 3. Il dossier

È diviso in **quattro parti, una per livello**. Finito un livello si vedono una parte di dossier e una di storia; poi si rileggono da qui. La prima parte contiene anche l'introduzione. Il pulsante è grigio finché non si finisce il livello 1.

Senza i file della storia il pulsante non compare.

## 4. Comandi

| Comando | Tastiera | Gamepad |
| --- | --- | --- |
| Scegliere l'agente | Sinistra, destra | Croce o levetta |
| Scegliere il livello | Su, giù | Croce o levetta |
| Giocare | Invio | A |
| Riprendere la partita | Esc | B |
| Scheda | I | X |
| Dossier | F | Y |
| Come si gioca | H | Start |
| Crediti | C | View |

Nel dossier: sinistra e destra scelgono la parte, Invio o A la apre, Esc o B chiude. A fine partita Esc o B torna al menu.

## 5. Il codice

| File | Cosa fa |
| --- | --- |
| `MenuScreen` in `:ui` | La schermata iniziale |
| `DossierScreen` in `:ui` | Il dossier diviso per livelli |
| `MenuPage` in `GameViewModel` | La pagina aperta: scheda, dossier, istruzioni o crediti |
