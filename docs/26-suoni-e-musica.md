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

Quattro brani originali, che si ripetono senza stacco.

| Brano | Quando | Carattere |
| --- | --- | --- |
| Tema | Schermata iniziale | Spionaggio anni '60: basso che cammina, chitarra con tremolo, minore |
| Stanze | Durante il gioco | Tesa e rada, quasi un ambiente: basso, ronzio dei macchinari, poche note. Si ascolta a lungo e non deve stancare |
| Ascensore | In ascensore e nel cifrario | Musica da ascensore, un po' caraibica e fuori luogo: il tempo è fermo e si respira |
| Fretta | Nelle stanze, sotto i 2 minuti | Le stesse idee delle stanze, più veloci. Comincia quando gli agenti [si innervosiscono](09-grafica-interfaccia-e-audio.md#in-ascensore-e-in-attesa) |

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

**Formato: WAV**, l'unico che Java legge da solo, a 22.050 campioni al secondo e un canale. Pesa più di Ogg, ma i file sono unici per i due sistemi e il gioco resta di pochi megabyte. Se il peso diventasse un problema si può passare a Ogg solo su Android.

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

**Fatto il 24 dicembre 2026:** 35 effetti e 4 brani, su Android e PC. I raggi si sentono solo se il robot è circa allo stesso piano dell'agente: sparano di continuo e gli altri sarebbero un disturbo.

| Controllo | Risultato |
| --- | --- |
| Test su effetti, musiche, file e mixer del PC | 16 nuovi, verdi |
| Partite simulate con comandi a caso, in tutti i livelli e con i due agenti | Nessun suono ripetuto a raffica |
| Punto in cui i brani ricominciano | Nessuno scatto, misurato sui file |
| Uscita audio del PC | Provata su Linux con una scheda audio finta, che ha ricevuto i suoni |
| Schermate con i due interruttori | Viste simulate, su schermi 20:9 e 16:9 e sul PC |
| Android | Compila, il lint non segnala niente e i file sono nell'APK. **Mai avviato su un telefono** |
| Windows | **Mai avviato** |
| Ascolto | **Da fare**: nessuno ha ancora sentito questi suoni |

**Come si cambia un suono:** si modifica la sua riga in `strumenti/audio/genera.py`, si lancia `python3 strumenti/audio/genera.py` e si ricompila. Il primo numero di ogni riga è il volume, da 0 a 1.
