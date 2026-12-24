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
| Prima partita al livello 1 | L'[introduzione](06-ambientazione-e-missione.md#4-le-quattro-schermate-iniziali) |
| Livello vinto | Un capitolo, prima della schermata con i punti |
| Tempo scaduto nel [percorso finale](29-percorso-finale.md) | Un capitolo diverso, prima di ritentare |
| Schermata iniziale, *Dossier* | Tutti i capitoli già scoperti |

Mentre si legge il tempo di gioco è fermo.

## 2. Una pagina

L'immagine è a sinistra, il testo a destra; se non ci sta, scorre.

| Comando | Telefono | Tastiera | Gamepad |
| --- | --- | --- | --- |
| Avanti; se ci sono righe cancellate, prima si scoprono | Un tocco | Invio | A |
| Aprire *I fatti*, la storia vera, quando c'è | Pulsante | F | Y |
| Saltare tutto | Pulsante, o Indietro | Esc | B |

I tre tipi di pagina hanno etichette diverse, così [vero e inventato](16-fatti-e-immagini.md#1-vero-e-inventato-sempre-separati) non si confondono: `SCENE` nessuna, `DOCUMENT` *Documento immaginario* con l'avviso che è un'opera di fantasia, `HISTORY` *Storia*.

## 3. La cartella

`private/story/`, nella cartella principale del progetto:

| File | Contenuto |
| --- | --- |
| `en.json`, `it.json`, `es.json`, `fr.json`, `de.json` | Una lista di capitoli: l'introduzione, uno per livello, quello del percorso finale perso |
| `nome.webp` | Le immagini, 1280x720 |

I campi di una pagina:

| Campo | Cosa contiene |
| --- | --- |
| `kind` | `SCENE`, `DOCUMENT` o `HISTORY` |
| `title`, `text` | Il testo; ciò che sta tra `[[` e `]]` nasce cancellato |
| `image` | Nome dell'immagine, senza estensione |
| `agent` | `ZERO` o `X`, se la pagina è solo per uno dei due |
| `credit` | Per le foto: cosa mostrano, autore, archivio |
| `facts` | La pagina con la storia vera |

Se una lingua manca si usa l'inglese. Un test controlla che tutte le lingue abbiano le stesse pagine e che nessuna immagine manchi.

## 4. Il codice

| File | Cosa fa |
| --- | --- |
| `StoryLibrary` in `:data` | Legge capitoli e immagini |
| `StoryReader` in `:ui` | A che pagina si è, righe scoperte, *I fatti* |
| `StoryScreen` in `:ui` | Disegna la pagina |

## 5. Come si pubblica

**Deciso dal maintainer il 24 dicembre 2026:** la storia resta privata fino all'uscita. I suoi file si pubblicano insieme al gioco, in un archivio a parte, così chi riceve il gioco può avere tutto il sorgente.
