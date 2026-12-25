# Versione browser per itch.io

*Scritto il 25 dicembre 2026.* Il maintainer vuole il gioco anche nel browser, per giocarlo direttamente dalla pagina di itch.io. Questo documento dice se si può fare, che cosa cambia nel progetto e in quali passi. I punti da 1 a 9 sono stati scritti prima del codice; [il punto 10](#10-che-cosa-cè-adesso) dice che cosa c'è adesso.

## Risposta breve

- **Si può, con lo stesso codice Kotlin.** In una copia a parte ho compilato per il browser tutto il gioco, non una stanza sola: regole, schermate e disegno sono quelli di Android e PC.
- **Cambia poco:** una riga nelle regole, la lettura dei file, e un modulo nuovo, `:web`, con circa 100 righe tra avvio, audio, gamepad e salvataggio.
- **Pesa 12,3 MB** in uno zip, storia compresa. itch.io ne accetta fino a 500.
- **Da verificare prima di pubblicare:** la fluidità nei livelli più carichi e su un telefono vero, e il comportamento su iPhone.

![Una stanza del livello 1 dentro Chromium](immagini/versione-browser.jpg)

*Schermata vera della prova, in Chromium.*

## 1. Le strade possibili

| Strada | Codice riusato | A favore | Contro |
| --- | --- | --- | --- |
| **Compose Multiplatform con Kotlin/Wasm** (consigliata) | Quasi tutto | Ogni modifica al gioco vale per tutte e tre le versioni | JetBrains la considera ancora [beta](https://kotlinlang.org/docs/multiplatform/supported-platforms.html). Servono browser recenti |
| Compose Multiplatform con Kotlin/JS | Quasi tutto | Browser più vecchi | Di solito più lento: per un action conta. Non provato |
| Riscrivere il disegno per il browser | Solo le regole | Pagina più leggera | Due giochi da mantenere |

## 2. La prova fatta

Versioni del progetto, senza cambiarle: Kotlin 2.5.0, Compose Multiplatform 1.13.0, DataStore 1.3.0. Chromium su un computer Linux senza scheda grafica.

| Che cosa | Risultato |
| --- | --- |
| Menu, ascensore, stanza, pausa | Funzionano, in italiano |
| Tastiera | Corsa, salto, pausa: funzionano dopo il primo clic sulla pagina |
| Tocco | Provato simulando un telefono: dal menu all'ascensore. Comandi nella stanza non provati |
| Musica ed effetti | I 51 file si caricano senza errori. Non ascoltati |
| Salvataggio | Ricaricando la pagina la partita riprende dalla pausa |
| Fotogrammi in una stanza | In media 49 al secondo, con la grafica calcolata dal solo processore. Con una scheda grafica mi aspetto di più, ma **va misurato** |
| Gamepad | Codice scritto, mai provato |
| Livelli 2-4, percorso finale, cifrario | Non provati nel browser |
| Firefox, Safari, telefoni veri | Non provati |

## 3. Peso e caricamento

| Parte | Compressa |
| --- | --- |
| Motore grafico di Compose | 3,0 MB |
| Gioco | 1,1 MB |
| Avvio (JavaScript) | 0,1 MB |
| Musiche | 2,5 MB |
| Immagini della storia | 4,0 MB |
| Tutto lo zip, con effetti, disegni e testi | 12,3 MB, 206 file |

I [limiti di itch.io](https://itch.io/docs/creators/html5) sono 500 MB in tutto, 200 MB per file e 1.000 file. itch.io comprime da solo i file più pesanti.

Nella prova si scarica tutto subito. **Consiglio** di aprire il menu appena sono pronti motore, gioco e disegni, circa 5 MB secondo una stima, e di caricare musiche e immagini della storia mentre si gioca. Fino a quel momento serve una schermata di attesa: senza, la pagina resta vuota.

## 4. Che cosa cambia nel progetto

| Modulo | Modifica |
| --- | --- |
| `:core` | Si compila anche per il browser. Una riga di `RoomMap` usa una funzione che esiste solo in Java |
| `:data` | Si compila anche per il browser. Stanze e storia oggi si leggono in un modo che esiste solo in Java: serve una lettura comune |
| `:ui` | Una versione in più di `Platform`, due funzioni |
| `:web`, nuovo | Pagina, avvio, tastiera, audio, gamepad, salvataggio, zip per itch.io |
| `:app`, `:desktop` | Nessuna |

- **Nessuna libreria nuova per audio e salvataggi.** L'audio e il gamepad li offre il browser; il salvataggio usa DataStore, che dalla 1.3.0 [scrive anche nella memoria del browser](https://developer.android.com/jetpack/androidx/releases/datastore).
- **Le regole restano una sola volta.** I test esistenti continuano a girare su Java.
- **Lo zip si crea su qualunque sistema**, anche con GitHub Actions, a differenza di quello per Windows.

## 5. Le differenze per chi gioca

| Differenza | Che cosa propongo |
| --- | --- |
| Il browser non fa partire l'audio senza un gesto | Basta il clic su *Run game* o il primo tasto |
| A schermo intero **Esc lo chiude**, e nel gioco è la pausa | Aggiungere **P** come tasto di pausa. Uscendo dallo schermo intero, mettere il gioco in pausa da solo |
| F11 è del browser | Togliere F11 dai testi di questa versione: c'è il pulsante di itch.io |
| I salvataggi stanno nel browser | Si perdono cancellando i dati del sito e non passano alle versioni PC e Android. Da scrivere nella pagina |
| Telefono in verticale | Un invito a ruotarlo: il browser non sempre permette di bloccare lo schermo in orizzontale |

## 6. Browser

- **Versioni minime** [richieste da Kotlin](https://kotlinlang.org/docs/wasm-faq.html): Chrome e gli altri browser Chromium 119, Firefox 120, Safari 18.2.
- **Musiche su iPhone e Mac:** il formato Ogg Vorbis si legge [da Safari 18.4](https://www.macg.co/macos/2026/02/apple-ajoute-le-support-de-logg-vorbis-en-douce-dans-macos-et-ios-avec-une-lecture-native-306585). Prima il gioco resta senza musica, ma con gli effetti.
- **Browser troppo vecchio:** un messaggio che invita a usare la versione PC o Android, invece di una pagina vuota.

## 7. Pubblicare su itch.io

- La stessa pagina può avere il gioco nel browser e, sotto, i file per Windows e Android.
- Si carica uno zip con `index.html` e si segna come giocabile nel browser. **Prima in bozza**, visibile solo al maintainer, per provarlo dentro la pagina vera.
- L'opzione per i telefoni si attiva solo dopo averlo provato su un telefono.
- **La storia:** come nell'APK, chi apre lo zip può leggerne i file. Quindi si carica solo quando esce il gioco completo; la bozza privata va bene.
- Il via alla pubblicazione resta del maintainer.

## 8. Rischi

| Rischio | Peso | Come si affronta |
| --- | --- | --- |
| Poca fluidità su PC modesti e telefoni | Medio | Misurare subito, prima delle rifiniture. Se sui telefoni non basta, lì si consiglia l'APK |
| Compose per il web è in beta | Medio | Versioni fissate; la versione browser non blocca mai le altre due |
| iPhone | Medio | Nessun iPhone per provare: non prometterlo nella pagina |
| Una versione in più da provare a ogni uscita | Basso | Regole e schermate sono le stesse: si provano solo avvio, audio, comandi e salvataggio |

## 9. Passi proposti

1. **Codice comune:** `:core`, `:data` e `:ui` si compilano anche per il browser. Android e PC restano identici, con tutti i test.
2. **Modulo `:web`:** quello della prova, riscritto in modo pulito, con schermata di attesa.
3. **Prova di fluidità** sul PC del maintainer. Obiettivo: 60 fotogrammi al secondo. Se manca, ci si ferma e se ne parla.
4. **Rifiniture** del punto 5 e caricamento graduale.
5. **Zip per itch.io** e prova in una bozza privata.

Il passo 1 sposta le cartelle di `:core` e `:data`: conviene farlo in un momento in cui nessun altro sta cambiando quei due moduli.

## 10. Che cosa c'è adesso

*25 dicembre 2026, dopo il via del maintainer.* Fatti i passi 1, 2 e 3 e quasi tutte le rifiniture.

**Fluidità:** sul PC del maintainer, con Edge, 60 fotogrammi al secondo senza salti, in finestra e ingrandito. La misura copre circa 8 secondi in una stanza e il resto in ascensore: **i livelli più carichi e i telefoni restano da provare**.

| Modulo `:web` | Che cosa fa |
| --- | --- |
| `index.html` | Attesa, messaggio per i browser troppo vecchi, simbolo che invita a girare il telefono |
| `Main` | Avvio, salvataggio, tastiera, passaggio tra tasti e tocco |
| `WebAudioPlayer`, `WebAudio` | Musica ed effetti |
| `PadReader` | Gamepad |

- **Provare:** configurazione **gioca nel browser**, oppure `.\gradlew.bat :web:wasmJsBrowserProductionRun`. Aprire `index.html` con un doppio clic non basta: serve un piccolo server, che il comando avvia da solo. Il comando resta acceso finché si gioca: è normale che non finisca. Con Stop si spegne il server e la pagina non risponde più. Gli avvisi di webpack sul peso dei file sono spenti in `web/webpack.config.d/avvisi.js`: sono consigli per i siti, non errori.
- **Creare lo zip:** configurazione **zip browser**, oppure `.\gradlew.bat :web:zipForPlayers`.
- **Creare lo zip col doppio clic:** configurazione **zip browser Windows**, oppure `.\gradlew.bat :web:zipForWindows`. Aggiunge i file di `web/windows`: *Gioca nel browser.bat* avvia un piccolo server in PowerShell, già presente in Windows, che risponde solo a questo PC.
- **Android e PC:** tutti i 236 test verdi, APK creato, versione PC compilata. Non riprovati a mano.
- **Provato in Chromium** con lo zip dentro una pagina di un altro sito, come fa itch.io: menu, prima stanza, pausa con P, musica che riprende dal punto giusto, tutti gli effetti caricati.

Differenze rispetto al piano:

- **Una libreria in più**, `kotlinx-browser` di JetBrains, licenza Apache 2.0: Compose la usa già, qui serve per scaricare i file con i tipi di Kotlin.
- **Le musiche si scaricano una alla volta**, quando servono, e così le immagini della storia. Il menu aspetta solo motore, gioco, testi e disegni.
- **P mette in pausa** come Esc, su tutte le versioni: è scritto nelle istruzioni, nelle cinque lingue.
- **La tastiera ascolta la pagina intera**, come la finestra su PC: funziona senza il primo clic e anche alternandola al mouse. Fino alla rc11 un clic su *Gioca* la lasciava muta: il pulsante, sparendo, si portava via il fuoco.
- **F11 resta nelle istruzioni:** nel browser fa la stessa cosa.
- **Uscendo dallo schermo intero il gioco non va in pausa da solo:** dentro la pagina di itch.io non può accorgersene.

### iPhone: pagina bianca con Safari 27.2

*25 dicembre 2026, segnalato sulla rc13 con un iPhone 13 e iOS 27.2.1.* Compariva l'invito ad aggiornare il browser, poi la pagina diventava bianca con la musica accesa. Succedeva in Safari, Chrome ed Edge, perché su iPhone usano tutti il motore di Safari.

- **Causa:** un [difetto di Safari 27.2](https://bugs.webkit.org/show_bug.cgi?id=329421). Nelle chiamate da JavaScript a Skiko, il motore grafico, 0 e 1 diventano numeri non validi: le misure si rompono e non si disegna niente. Rifacendo apposta lo stesso errore in Chrome si ottiene la stessa pagina bianca.
- **Correzione:** `web/webpack/skiko-safari.cjs` cambia la forma di quelle chiamate mentre si crea la pagina. Se un aggiornamento di Skiko cambia il testo da correggere, la compilazione si ferma e lo dice.
- **Avviso:** compare solo per un errore vero, e ne mostra il testo.
- **Confermato** sullo stesso iPhone: il menu si vede e il gioco parte.

### Caricamento e schermo intero sui telefoni

*25 dicembre 2026, dopo la prova sull'iPhone.*

- **Caricamento:** prima del menu arrivano circa 6 MB. I 46 disegni si scaricavano uno alla volta, e ognuno aspettava la risposta del sito: ora partono insieme. Con una rete 4G simulata (10 Mbit/s, 80 ms) il menu passa da 10,7 a 6,5 secondi, con un buon Wi-Fi da 4,9 a 2,6. Durante l'attesa si vede la percentuale.
- **Schermo intero su iPhone:** [Safari lo concede ai giochi solo su iPad](https://developer.mozilla.org/en-US/docs/Web/API/Element/requestFullscreen#browser_compatibility), quindi il tasto di itch.io lì non può funzionare. Il codice del gioco non può rimediare.
- **Rimedio:** nella pagina di itch.io, l'opzione [Mobile friendly](https://itch.io/docs/creators/html5). Sui telefoni il gioco si apre da solo in tutta la finestra del browser; la barra dell'indirizzo resta.
- **Tocchi:** Compose lascia al browser lo zoom con due dita e lo scorrimento verticale, e il gioco perdeva quei tocchi. `index.html` ora li tiene tutti per il gioco, anche nel riquadro di itch.io. Provato con due dita simulate in Chromium: prima la pagina si ingrandiva di 5 volte e i comandi venivano interrotti, ora no. Un dito fuori dal riquadro muove ancora la pagina di itch.io.
