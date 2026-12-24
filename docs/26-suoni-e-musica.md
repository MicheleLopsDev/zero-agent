# Suoni e musica

*Scritto il 24 dicembre 2026, prima del codice; il punto 8 dice com'è andata.* Il maintainer ha chiesto di proseguire in autonomia: le scelte sono dell'assistente e si rivedono insieme ([elenco](25-decisioni-da-rivedere.md)).

## 1. Cosa serve

I suoni non sono un abbellimento: in un action dicono cosa succede **dove non si sta guardando**. In ordine di importanza:

1. **Pericolo:** un robot ti ha visto, un raggio si sta caricando, sta arrivando il rivale, il tempo sta finendo.
2. **Esito:** cosa c'era nel mobile, terminale sbloccato o richiuso, cattura, bonus usato.
3. **Corpo:** passi, salto, atterraggio, poteri. Rendono i comandi più pronti.
4. **Atmosfera:** la musica.

Restano validi i [limiti già scritti](09-grafica-interfaccia-e-audio.md#7-audio): niente voci e nessun riferimento ai suoni o alle frasi del vecchio gioco. Tutto quello che si sente si vede anche, quindi si può giocare senza audio.

## 2. Da dove vengono i suoni

| Strada | Pro | Contro |
| --- | --- | --- |
| **Sintetizzati da zero con un programma nostro** | Nessun dubbio sui diritti, stile unico, si ritoccano cambiando un numero | Timbri elettronici, non realistici |
| Raccolte CC0, come Kenney | Pronte | Stili diversi da uniformare, una riga di crediti per ogni file |
| Musiche CC BY di altri autori | Più ricche | Crediti obbligatori, difficili da adattare alle nostre situazioni |

**Scelta: sintesi originale**, già indicata come [prima scelta](03-licenze-e-marchi.md#musiche-e-suoni). Il programma `strumenti/audio/genera.py` crea tutti i file; sta nel repository perché, con la GPL, è il vero sorgente dei suoni. Per giocare o compilare non serve: i file pronti sono già nel progetto.

## 3. Le musiche

**Deciso dal maintainer il 24 dicembre 2026, di sera:** con Zero si sente un tema russo, con X uno americano, con una variazione per ogni livello. Nei crediti c'è una musica loro dedicata. I brani sono 13 e si ripetono senza stacco.

| Brano | Quando | Carattere |
| --- | --- | --- |
| Tema del titolo | Schermata iniziale | Spionaggio anni '60: basso che cammina, chitarra con tremolo. Originale |
| Ascensore | In ascensore e nel cifrario | Un po' caraibica e fuori luogo: il tempo è fermo e si respira. Originale |
| Zero, livelli 1-4 | Nelle stanze, con Zero | «Oci ciornie»: valzer con chitarra e balalaica |
| X, livelli 1-4 | Nelle stanze, con X | «Wayfaring Stranger» in chiave jazz noir: vibrafono e tromba con la sordina |
| Fretta, una per agente | Nelle stanze, sotto i 2 minuti | Lo stesso tema dell'agente, molto più veloce e con i tamburi. Comincia quando gli agenti [si innervosiscono](09-grafica-interfaccia-e-audio.md#in-ascensore-e-in-attesa) |
| Crediti | Schermata dei crediti | I due temi che si alternano, prima interi e poi mezzo per uno |

**La tensione cresce con il livello:**

| Livello | Battiti al minuto, Zero e X | Cosa cambia |
| --- | --- | --- |
| 1 | 100 e 92 | Basso lungo, accordi leggeri |
| 2 | 110 e 102 | Basso più mosso e piatto; cambia lo strumento che canta |
| 3 | 122 e 114 | Basso a ogni battito, grancassa, un tono più in alto |
| 4 | 134 e 126 | Basso continuo e tamburi, un tono e mezzo più in alto |

In ogni variazione il tema si sente intero una volta; al secondo giro ne tornano solo alcune frasi. Così chi resta a lungo in un livello non lo sente di continuo, e gli effetti hanno spazio.

### I diritti sui due temi

Le melodie sono di pubblico dominio; gli arrangiamenti sono nostri e suonati dal nostro programma. Nessuna registrazione e nessun arrangiamento di altri.

| Melodia | Perché si può usare |
| --- | --- |
| «Oci ciornie» | Viene dalla [«Valse Hommage» op. 21](https://imslp.org/wiki/Hommage-Valse,_Op.21_(Hermann,_Florian)) di Florian Hermann, pubblicata nel 1879. L'autore è [morto nel 1892](https://en.wikipedia.org/wiki/Florian_Hermann) |
| «Wayfaring Stranger» | Canto popolare americano di autore ignoto. La melodia è [stampata già nel 1882](https://cpdl.org/wiki/index.php/Wayfaring_Stranger_(Traditional)) e [Hymnary](https://hymnary.org/tune/wayfaring_stranger) la indica di pubblico dominio |

**Da evitare:** la versione di «Oci ciornie» di Adalgiso Ferraris (1910 e 1931) e le armonizzazioni moderne di tutte e due, che possono avere diritti propri.

- Ogni brano **riprende da dove era rimasto**: chi entra ed esce spesso dall'ascensore non sente sempre le stesse prime note.
- In pausa e a fine livello la musica tace. Vittoria e sconfitta hanno un breve motivo.
- Con il gioco in secondo piano non si sente niente.

## 4. Gli effetti

| Gruppo | Effetti |
| --- | --- |
| Movimento | Passo, salto, doppia capriola, scatto di X, atterraggio, presa di un bordo, montacarichi, porta, ascensore |
| Ricerca | Ticchettio mentre si cerca, trovato, niente, allarme |
| Terminali | Sbloccato, stanza completata, richiuso dal rivale |
| Pericoli | Robot che avvisa, raggio che si carica, raggio, ronzio e scarica elettrica, scossa, rivale in arrivo, cattura, caduta |
| Poteri | Pistola EMP, invisibilità, bonus usato, azione impossibile |
| Tempo | Avviso a 5 minuti e a 1 minuto, come previsto dal [bilanciamento](18-bilanciamento.md#2-tempi-e-penalità), e un battito negli ultimi 10 secondi |
| Cifrario | Scatto dell'anello, anello a posto, cifrario risolto |
| Fine | Vittoria, sconfitta |

I pericoli hanno i suoni più acuti e riconoscibili; i passi sono i più bassi di volume, perché si ripetono di continuo.

## 5. Le scelte del giocatore

Due interruttori separati, **Musica** ed **Effetti**, nella schermata iniziale, in pausa e a fine partita. Sul PC anche con i tasti `M` e `N`. Restano salvati. Il volume si regola con i tasti del telefono o con il mixer del PC: un cursore nel gioco si può aggiungere se serve.

Se si toglie la musica, su Android il gioco non interrompe quella che si sta ascoltando da un'altra app.

## 6. Come si suona, tecnicamente

| Strada | Pro | Contro |
| --- | --- | --- |
| **Ciò che c'è già nei due sistemi**: `SoundPool` e `MediaPlayer` su Android, `javax.sound` sul PC | Nessuna libreria in più, poco codice | Due classi piccole, una per sistema |
| Media3 ExoPlayer | È il lettore di Jetpack | Pensato per video e musica in streaming; solo Android |
| Una libreria audio per Compose Multiplatform | Una classe sola | Progetti giovani, un'altra dipendenza da seguire |

**Scelta: gli strumenti di sistema.**

**Formato:** 22.050 campioni al secondo, un canale. Gli effetti sono WAV, pronti da suonare. Le musiche sono **Ogg Vorbis**: 13 brani pesano 2,5 MB, mentre i primi 4 in WAV ne pesavano quasi 6. Android legge Ogg da solo; sul PC serve [JOrbis](https://mvnrepository.com/artifact/org.jcraft/jorbis), una libreria piccola con licenza LGPL. VorbisSPI, che richiedeva meno codice, è stata scartata: perdeva fino a un decimo di secondo alla fine dei brani e la ripetizione inciampava.

### Nel codice

- `:core` **non cambia**: non sa che esistono i suoni.
- In `:ui` una funzione confronta lo stato della partita prima e dopo un passo e dice quali effetti servono. È una funzione pura, quindi si prova con i test.
- Una seconda funzione dice quale musica serve in base alla schermata.
- `AudioPlayer` è l'interfaccia con due versioni, Android e PC. Se il PC non ha una scheda audio il gioco parte lo stesso, muto.
- I suoni si caricano in anticipo e non rallentano il ciclo di gioco.

## 7. Cosa controllare

- Ogni evento importante produce il suo effetto, una volta sola: test automatici.
- Ogni effetto e ogni brano ha il suo file, e nessun file distorce: test automatici.
- Il punto in cui un brano ricomincia non deve avere scatti: misura sul file.
- Volumi e gusto: **solo ascoltando**. Lo deve fare una persona, meglio con telefono e cuffie.

## 8. Esito

**Fatto il 24 dicembre 2026:** effetti e musiche, su Android e PC. I raggi si sentono solo se il robot è circa allo stesso piano dell'agente: sparano di continuo e gli altri sarebbero un disturbo.

| Controllo | Risultato |
| --- | --- |
| Test su effetti, musiche, file e mixer del PC | 16 nuovi, verdi |
| Partite simulate con comandi a caso, in tutti i livelli e con i due agenti | Nessun suono ripetuto a raffica |
| Punto in cui i brani ricominciano | Nessuno scatto, e durata esatta di ogni brano, misurati sui file |
| Musiche lette sul PC | Identiche a quelle lette da ffmpeg; caricarle tutte richiede meno di mezzo secondo |
| Uscita audio del PC | Provata su Linux con una scheda audio finta, che ha ricevuto i suoni |
| Schermate con i due interruttori | Viste simulate, su schermi 20:9 e 16:9 e sul PC |
| Android | Compila, il lint non segnala niente e i file sono nell'APK. **Mai avviato su un telefono** |
| Windows | **Mai avviato** |
| Ascolto | **Da fare**: volumi, arrangiamenti e gusto li giudica il maintainer |

**Come si cambia un suono:** si modifica la sua riga in `strumenti/audio/genera.py`, si lancia `python3 strumenti/audio/genera.py`, che richiede numpy e ffmpeg, e si ricompila. Per gli effetti il primo numero di ogni riga è il volume, da 0 a 1; per le musiche volume, velocità, tensione e strumenti sono in `songs()`.
