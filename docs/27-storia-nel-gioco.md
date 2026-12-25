# La storia nel gioco

*Scritto il 24 dicembre 2026.* Come il gioco mostra la storia e perché i suoi testi non sono in questo repository.

*Qui non ci sono anticipazioni: che cosa racconta si scopre giocando.*

## In breve

- Il codice che mostra la storia è pubblico. **Testi e immagini no**: stanno in una cartella locale, esclusa da git.
- Senza quella cartella il gioco si compila e funziona lo stesso: mancano solo le schermate della storia.
- La storia è in cinque lingue, come il resto del gioco.

## 1. Quando si legge

| Momento | Cosa compare |
| --- | --- |
| Avvio del gioco | L'[intro](36-intro-all-avvio.md): scene che vanno avanti da sole, poi il titolo |
| Prima partita con ognuno dei due agenti | La sua [introduzione](06-ambientazione-e-missione.md#4-le-quattro-schermate-iniziali), poi *Come si gioca* |
| Livello vinto | Una parte di dossier e una di storia, prima della schermata con i punti |
| Tempo scaduto nel [percorso finale](29-percorso-finale.md) | Un capitolo diverso, prima di ritentare |
| Schermata iniziale, *Dossier* | Diviso in quattro livelli, separati per agente: ognuno [si apre finendo il suo](34-schermata-iniziale.md#3-il-dossier) |
| Schermata iniziale, *Scheda* | La scheda dell'agente scelto; con la tastiera I, con il gamepad X |
| Schermata iniziale, *Crediti* | Chi ha fatto il gioco, fatti veri e fonti, licenze |
| Schermata iniziale, pausa, livello vinto | L'obiettivo del livello o il suo risultato |
| Nel primo mobile aperto dalla seconda stanza in poi | Un biglietto scritto a mano: una riga personale e un [consiglio](20-prototipo.md) |
| Nelle stanze, quando compare il rivale | Un [fumetto](#2-una-pagina) sopra la testa di chi parla |

Mentre si legge il tempo di gioco è fermo. I fumetti nelle stanze invece non fermano niente: durano quanto serve per leggerli, compaiono una volta sola per livello e spariscono se si esce.

## 2. Una pagina

L'immagine è a sinistra, il testo a destra; se non ci sta, scorre. Le vignette, `COMIC`, sono a tutto schermo e a ogni tocco compare un fumetto.

| Comando | Telefono | Tastiera | Gamepad |
| --- | --- | --- | --- |
| Avanti; se ci sono righe cancellate, prima si scoprono | Un tocco | Invio | A |
| Aprire *I fatti*, la storia vera, quando c'è | Pulsante | F | Y |
| Saltare tutto | Pulsante, o Indietro | Esc | B |

Solo le pagine con la storia vera, `HISTORY`, hanno un'etichetta, *Storia*: così [vero e inventato](16-fatti-e-immagini.md#1-vero-e-inventato-sempre-separati) non si confondono. L'avviso che è un'opera di fantasia, le fonti e i crediti delle foto non sono nelle pagine: stanno nei [crediti](#6-i-crediti).

## 3. La cartella

`private/story/`, nella cartella principale del progetto:

| File | Contenuto |
| --- | --- |
| `en.json`, `it.json`, `es.json`, `fr.json`, `de.json` | Capitoli (l'introduzione, uno per livello, quello del percorso finale perso), schede, obiettivi e battute |
| `nome.webp` | Le immagini: 1280x720, quelle delle schede 900x1200 |

Ogni file contiene `opening` (le scene dell'[intro](36-intro-all-avvio.md)), `chapters` (i capitoli), `cards` (le schede), `goals` (gli obiettivi), `meetings` (le battute nelle stanze), `runTalks` (quelle del percorso finale), `notes` (le righe personali dei biglietti) e `credits` (le parti dei crediti sulla storia). La struttura esatta è in `Story.kt`.

I campi di una pagina:

| Campo | Cosa contiene |
| --- | --- |
| `kind` | `SCENE`, `DOCUMENT`, `HISTORY` o `COMIC` |
| `title`, `text` | Il testo; ciò che sta tra `[[` e `]]` nasce cancellato |
| `image` | Nome dell'immagine, senza estensione |
| `agent` | `ZERO` o `X`, se la pagina è solo per uno dei due |
| `note` | Una riga scritta a mano dall'agente X in fondo a un documento |
| `facts` | La pagina con la storia vera |
| `lines` | I fumetti di una vignetta: chi parla e che cosa dice |
| `effect` | Il movimento di una vignetta: `SHAKE` trema, `FLASH` lampeggia, `ZOOM` si avvicina |
| `music` | `SILENCE`, `CALM` o `TENSE` |

Se una lingua manca si usa l'inglese. Un test controlla che tutte le lingue abbiano le stesse pagine e che nessuna immagine manchi.

## 4. Il codice

| File | Cosa fa |
| --- | --- |
| `Story`, `StoryLibrary` in `:data` | Che cosa contiene la storia e come si legge |
| `StoryReader` in `:ui` | A che pagina si è, righe scoperte, *I fatti* |
| `OpeningScreen` in `:ui` | L'intro all'avvio |
| `StoryScreen`, `ComicScreen` in `:ui` | Disegnano la pagina o la vignetta |
| `TalkPlayer`, `TalkBubble` in `:ui` | I fumetti nelle stanze: quando e dove |
| `CardScreen` in `:ui` | Il ritratto e la scheda |
| `DossierScreen` in `:ui` | Il dossier diviso per livelli |
| `CreditsScreen` in `:ui` | I crediti |

## 5. Come si pubblica

**Deciso dal maintainer il 24 dicembre 2026:** la storia resta privata fino all'uscita. I suoi file si pubblicano insieme al gioco, in un archivio a parte, così chi riceve il gioco può avere tutto il sorgente.

## 6. I crediti

Voce *Crediti* della schermata iniziale; con la tastiera C, con il gamepad View. **Deciso dal maintainer**: i dossier raccontano, i crediti dicono che cosa è vero e da dove viene.

| Parte | Dove sono i testi |
| --- | --- |
| Il gioco, vero e inventato, musiche e suoni, caratteri e software | Nei testi del gioco: ci sono sempre |
| I fatti veri dei dossier con le fonti, le foto d'epoca | In `credits`, con la storia: senza la cartella non compaiono e niente è anticipato |

- **Scorrono da soli**, con la loro musica; trascinandoli si fermano. Un tocco li chiude.
- **Nessuna licenza chiede il credito accanto all'immagine.** Le foto degli Archivi nazionali USA sono senza restrizioni d'uso e i caratteri hanno la Open Font License: basta indicarli in un punto solo del gioco.
