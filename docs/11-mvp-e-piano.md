# MVP e piano

*Scritto il 23 dicembre 2026.*

## 1. MVP del documento base

- 1 seed validato;
- ascensore tra i piani;
- 1 tipo di robot pattugliatore;
- ricerca a tempo;
- puzzle base;
- schermata di caricamento a barre C64;
- console mappa inferiore sincronizzata;
- 2 gadget iniziali: EMP e Scanner.

## 2. Precisazioni proposte

| Tema | Nell'MVP | Dopo |
| --- | --- | --- |
| Stanze | Le 6 del livello 1, con piante fisse, più la stanza finale | 22 in 4 livelli, più quella finale ([dettagli](08-stanze-mappa-e-robot.md#quante-stanze)) |
| Durata | Da 20 a 25 minuti, con il tempo che cambia giocando ([perché](18-bilanciamento.md#1-quanto-dura-una-partita)) | Lo stesso, per ogni livello |
| Partita | Percorso e contenuti casuali; un seed fisso e validato per sviluppo e test | Più stanze, quindi più varietà |
| Cifrario | 12 frammenti in 4 parti | Eventuali livelli di difficoltà |
| Robot | Ronda e inseguimento | Sentinella, raggio |
| Poteri | Pistola EMP, Scudo, Rampino, Disturbo radio. Zero si arrampica sui bordi | Scanner, Esca, Passe-partout |
| Livelli | Il primo, con Zero; si salva già il numero di livelli finiti | Altri tre, con [scelta dell'agente](15-livelli-e-progressione.md) |
| Storia | 4 schermate iniziali, vittoria e sconfitta | Una pagina di dossier per livello |
| Lingue | Inglese, spagnolo, francese, tedesco e italiano | Rilettura delle traduzioni, prima della versione pubblica |

## 3. Il piano, passo passo

Ogni fase parte da un documento e finisce con una prova del maintainer.

| Fase | Cosa | Si vede |
| --- | --- | --- |
| 0 | Analisi, decisioni, documenti di stanze e cifrario | Questi documenti completi |
| 1 | Scheletro del progetto, moduli, una stanza con piattaforme | La stanza vuota sul telefono |
| 2 | Agente: corsa, salto, bordi, comandi touch | **Si prova se il salto diverte e si misura la fluidità** |
| 3 | Robot, cattura, tempo, ricerca nei mobili | Una stanza giocabile |
| 4 | Ascensori, 6 stanze, percorso casuale, mappa, controllo di risolvibilità | Si gira un bunker diverso a ogni partita |
| 5 | **Versione PC (fatta)**; pistola EMP, inseguimento e arrampicata; cifrario; salvataggio | **Un livello intero** |
| 6 | Schermate iniziali, finali, caricamento, audio, grafica definitiva | L'MVP completo; intanto registrazione al Play Store e ricerca dei volontari |
| 7 | Livelli 2, 3 e 4: 16 stanze, secondo agente, robot e strumenti | Il gioco completo |
| 8 | **Prima itch.io**, con le versioni PC e Android; poi prova chiusa e Google Play | Il gioco pubblicato ([requisiti](12-pubblicazione-play-store.md)) |

**A che punto siamo:** il [prototipo](20-prototipo.md) copre le fasi da 1 a 4: ascensore, posizioni casuali e mappa compresi. La prova del maintainer dice se si può andare avanti.

La fase 2 usa grafica provvisoria: se il salto non convince o gli [obiettivi di fluidità](10-architettura.md#5-fluidità) non sono raggiunti, si corregge prima di andare avanti.

## 4. Prossimi passi di analisi

**Aggiunto il 23 dicembre 2026:** [Versione PC e itch.io](21-versione-pc-e-itch.md), scritto.

Il documento base indica due strade: le regole del **generatore e della validazione delle stanze**, oppure la **matrice di bilanciamento e slot dei gadget**.

**Consigliata la prima**, perché da essa dipendono robot, cifrario e strumenti. In ordine:

1. ~~scegliere tra piante fisse e stanze generate~~: deciso, [piante fisse e percorso casuale](08-stanze-mappa-e-robot.md#1-stanze-fisse-contenuti-casuali);
2. [Stanze dell'MVP](13-stanze-dell-mvp.md), scritto: le piante, i robot, i mobili e la griglia del bunker;
3. [Abilità e poteri](14-abilita-e-strumenti.md), scritto: movimenti, strumenti, energia e combinazioni;
4. [Livelli e progressione](15-livelli-e-progressione.md), scritto: livelli, agenti, difficoltà e salvataggi;
5. [Fatti e immagini](16-fatti-e-immagini.md), scritto: fatti storici e immagini d'epoca;
6. [Il cifrario](17-cifrario.md), scritto: come si trovano e si uniscono i frammenti;
7. [Bilanciamento](18-bilanciamento.md), scritto: tempi, penalità e contenuto dei mobili;
8. [Sessione 1](19-sessione-1-scheletro.md), scritto: scheletro del progetto e prima stanza.

## 5. L'analisi è completa?

**Sì, per iniziare l'MVP.** Regole, stanze, strumenti, cifrario, tempi, storia e architettura sono scritti. Prima del codice servivano solo:

| Cosa | Chi | Note |
| --- | --- | --- |
| Lettura del documento della [sessione 1](19-sessione-1-scheletro.md) | Maintainer | File, classi, test e blocchi di lavoro |
| Due conferme tecniche: disegno con `Canvas`, Android minimo 8.0 | Maintainer | [Scelte aperte](01-decisioni.md#scelte-aperte) 12 e 11; senza risposta si seguono quelle consigliate |
| ~~Richiesta esplicita di iniziare il codice~~ | Maintainer | Arrivata il 23 dicembre 2026 |

Il resto serve più avanti e non blocca l'inizio:

| Cosa | Entro la fase |
| --- | --- |
| Conferma di DataStore per i salvataggi, scelta aperta 10 | 5 |
| Durata dell'MVP, confermata o corretta giocando | 5 |
| Disegni definitivi, suoni e musiche con licenza aperta | 6 |
| Scelta e verifica delle foto d'epoca | 6 |
| Account sviluppatore e 12 volontari | 6 |
| Piante delle altre 16 stanze | 7 |

Resta un dubbio che nessun documento può togliere: **se il salto è piacevole con il touch**. Per questo la fase 2 viene prima di tutto il resto.
