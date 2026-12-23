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
| Stanze | 6 con piante fisse, più la stanza finale | Circa 22 più quella finale, 12 estratte per partita ([dettagli](08-stanze-mappa-e-robot.md#quante-stanze)) |
| Partita | Percorso e contenuti casuali; un seed fisso e validato per sviluppo e test | Più stanze, quindi più varietà |
| Cifrario | 12 frammenti in 4 parti | Eventuali livelli di difficoltà |
| Robot | Pattuglia | Sentinella, inseguitore, raggio |
| Strumenti | EMP e Scanner | Decoy, Override, schermo ottico |
| Modalità | Solo la prima; si salva già il numero di vittorie | [Seconda modalità](15-modalita-e-progressione.md) in 4 missioni |
| Storia | 4 schermate iniziali e 2 finali | Piani speciali, duello con l'Agente X e vero finale |
| Lingue | Italiano | Inglese, prima della versione pubblica |

## 3. Il piano, passo passo

Ogni fase parte da un documento e finisce con una prova del maintainer.

| Fase | Cosa | Si vede |
| --- | --- | --- |
| 0 | Analisi, decisioni, documenti di stanze e cifrario | Questi documenti completi |
| 1 | Scheletro del progetto, moduli, una stanza con piattaforme | La stanza vuota sul telefono |
| 2 | Agente: corsa, salto, bordi, comandi touch | **Si prova se il salto diverte e si misura la fluidità** |
| 3 | Robot, cattura, tempo, ricerca nei mobili | Una stanza giocabile |
| 4 | Ascensori, 6 stanze, percorso casuale, mappa, controllo di risolvibilità | Si gira un bunker diverso a ogni partita |
| 5 | Cifrario, EMP, Scanner, salvataggio | **Una partita intera** |
| 6 | Schermate iniziali, finali, caricamento, audio, grafica definitiva | L'MVP completo; intanto registrazione al Play Store e ricerca dei volontari |
| 7 | Altre 16 stanze, robot e strumenti, seconda modalità, duello con l'Agente X | Il gioco completo |
| 8 | Versioni di prova su GitHub, prova chiusa, Google Play | Il gioco pubblicato ([requisiti](12-pubblicazione-play-store.md)) |

La fase 2 usa grafica provvisoria: se il salto non convince o gli [obiettivi di fluidità](10-architettura.md#5-fluidità) non sono raggiunti, si corregge prima di andare avanti.

## 4. Prossimi passi di analisi

Il documento base indica due strade: le regole del **generatore e della validazione delle stanze**, oppure la **matrice di bilanciamento e slot dei gadget**.

**Consigliata la prima**, perché da essa dipendono robot, cifrario e strumenti. In ordine:

1. ~~scegliere tra piante fisse e stanze generate~~: deciso, [piante fisse e percorso casuale](08-stanze-mappa-e-robot.md#1-stanze-fisse-contenuti-casuali);
2. [Stanze dell'MVP](13-stanze-dell-mvp.md), scritto: le piante, i robot, i mobili e la griglia del bunker;
3. [Abilità e strumenti](14-abilita-e-strumenti.md), scritto: movimenti, strumenti, energia e combinazioni;
4. [Modalità e progressione](15-modalita-e-progressione.md), scritto: seconda modalità, difficoltà, salvataggi e vero finale;
5. [Trama e dossier](16-trama-e-dossier.md), scritto: testi, fatti storici e immagini d'epoca;
6. [Il cifrario](17-cifrario.md), scritto: come si trovano e si uniscono i frammenti;
7. `18-bilanciamento.md`: tempi, penalità e contenuto dei mobili;
8. il documento della sessione 1.
