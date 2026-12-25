# Intro all'avvio

*Scritto il 25 dicembre 2026.* I punti da 1 a 4 vengono prima del codice, il 5 dopo. Il maintainer vuole un'intro appena parte il gioco e, tra le proposte, ha scelto quella **animata e breve**.

*Qui non ci sono anticipazioni: scene e frasi stanno con la [storia](27-storia-nel-gioco.md).*

## In breve

- Quattro scene e il titolo, **circa 20 secondi**, poi la [schermata iniziale](34-schermata-iniziale.md). Uguale su Android, Windows e browser.
- **Un tocco o un tasto qualsiasi la salta** tutta.
- Usa disegni e musica che ci sono già: il gioco non pesa di più.

## 1. Che cosa si vede

| Parte | Durata | Contenuto |
| --- | --- | --- |
| Quattro scene | 4 secondi l'una | Un disegno a tutto schermo che si avvicina piano e una frase sola |
| Titolo | 3,5 secondi | *Zero Agent* tra i due agenti |

Ogni parte compare e sparisce in dissolvenza. La musica è quella del titolo e continua nella schermata iniziale, senza ripartire.

## 2. Quando compare

**A ogni avvio, scelta provvisoria da confermare.** È la strada più semplice: non c'è niente da salvare e chi la conosce la salta con un tocco. L'alternativa è mostrarla solo la prima volta, con una voce nel menu per rivederla.

| Caso | Che cosa succede |
| --- | --- |
| C'è una partita salvata | Prima l'intro, poi la pausa da cui si riprende |
| Il telefono ricrea la schermata, per esempio al cambio di lingua | Se era già finita non riparte |
| Il gioco è compilato senza la storia | Niente intro: si apre subito la schermata iniziale |

L'[introduzione di ogni agente](27-storia-nel-gioco.md#1-quando-si-legge) resta dov'è: si legge la prima volta che si gioca con lui.

## 3. Nel browser

- L'intro parte quando il gioco è pronto, non durante il caricamento.
- I browser tengono spento l'audio fino al primo gesto sulla pagina. Se l'intro parte prima resta muta, e il tocco che la salta accende la musica della schermata iniziale. Una schermata *Tocca per iniziare* darebbe la musica a tutti, ma aggiungerebbe un passaggio: per ora non c'è.
- I disegni si scaricano insieme alla prima scena, circa 100 KB, e servono comunque più avanti.

## 4. Il codice

| File | Modifica |
| --- | --- |
| `Story` in `:data` | Un elenco in più, `opening`: disegno, frase e durata di ogni scena |
| `OpeningScreen` in `:ui`, nuovo | Mostra scene e titolo |
| `GameViewModel`, `GameScreen` | Quando si vede, come si salta, quale musica |
| `:app`, `:desktop`, `:web` | Nessuna |

## 5. Che cosa c'è adesso

Tutto quello che è scritto qui sopra. Dura 20 secondi misurati.

| Prova | Esito |
| --- | --- |
| Browser (Chromium), dallo zip per itch.io | Intro intera, saltata con un clic e con un tasto, senza errori |
| Tocco, tastiera e gamepad | Test automatici verdi, con e senza la storia |
| Android e PC | Compilati. **Da provare a mano** |
| Musica durante l'intro | **Da ascoltare** |
