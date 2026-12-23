# Zero Agent

Gioco action-puzzle originale con elementi roguelite, per **Android**, gratuito e open source, ambientato nell'aprile 1961, nei giorni prima dello sbarco della Baia dei Porci. Le meccaniche si ispirano ai classici a stanze degli anni '80 come *Impossible Mission* (C64, 1984).

*An original, free and open source action-puzzle game for Android, set in April 1961, days before the Bay of Pigs landing. Inspired by the mechanics of 1980s room-based classics.*

> **Stato del progetto:** fase di analisi, non c'è ancora codice né una versione da scaricare.
> A che punto siamo: [Stato del progetto](docs/00-stato.md). La documentazione completa è nella cartella [`docs/`](docs/README.md).

![Bozza grafica: l'agente rosso in sette pose, il robot e i mobili del bunker blu](docs/immagini/bozza-grafica.png)

*Bozza grafica dei personaggi e degli oggetti: non è una schermata del gioco.*

---

## Mission

Riportare su telefono la tensione dei vecchi giochi a stanze, dove si vince **osservando e scegliendo il momento giusto**, con un'opera del tutto originale:

- **non violenta**: si evita, si distrae e si inganna, non si spara;
- **con una storia vera alle spalle**: vincere porta all'esito storico, perdere a un finale ucronico;
- **adatta al telefono**: comandi touch tolleranti e azione fluida;
- **libera**: gratuita, con codice aperto e semplice da leggere.

## Il gioco

Sei l'*Operatore Zero*, agente del KGB convocato in segreto da Nikita Chruščëv. Devi infiltrarti in un archivio sotterraneo a Langley, cercare nei mobili e nei terminali i frammenti di un cifrario, evitare i robot di pattuglia e trasmettere a L'Avana i piani d'invasione prima che scada il tempo.

- Stanze a schermata fissa collegate da ascensori.
- Percorso nel bunker e contenuti delle stanze che cambiano a ogni partita.
- Due modalità: la seconda si sblocca vincendo, è più difficile e porta al vero finale.
- Strumenti da trovare a ogni partita, tutti non violenti, come un impulso che blocca i robot per qualche secondo.
- Grafica minimale in stile dossier della Guerra Fredda: bunker blu, agente rosso con contorno blu.

Regole e contenuti sono in parte ancora da decidere: vedi le [scelte aperte](docs/01-decisioni.md#scelte-aperte).

## Stack

| Cosa | Scelta |
| --- | --- |
| Linguaggio | Kotlin 2.5.0 |
| Build | Gradle 9.8.1 con Kotlin DSL e version catalog, Android Gradle Plugin 9.4.1 |
| Interfaccia e disegno | Jetpack Compose con `Canvas` (BOM 2026.12.00) |
| Dati | kotlinx.serialization e Jetpack DataStore |
| Android | target API 37; minimo proposto Android 8.0 (API 26) |

Sono le ultime versioni stabili compatibili tra loro al 23 dicembre 2026. Dettagli in [Architettura](docs/10-architettura.md).

## Architettura prevista

| Modulo | Ruolo |
| --- | --- |
| `:core` | Regole del gioco in Kotlin puro: stato, ciclo a passo fisso, fisica, robot, gadget, mappa, controllo di risolvibilità |
| `:data` | Stanze e contenuti in JSON, salvataggi, record, impostazioni |
| `:app` | App Android: disegno, comandi touch, audio, schermate |

`:core` non dipende da Android, quindi le regole si provano con test veloci, senza telefono né emulatore. L'obiettivo è tenere insieme codice semplice e 60 fotogrammi al secondo stabili: vedi [Fluidità](docs/10-architettura.md#5-fluidità).

## Fasi

| Fase | Cosa |
| --- | --- |
| 0 | **Analisi e documenti** (in corso) |
| 1-3 | Una stanza giocabile: movimento, robot, ricerca |
| 4-6 | MVP: sei stanze, mappa, cifrario, due gadget, storia |
| 7 | Gioco completo: altre stanze, robot, strumenti, seconda modalità e duello finale |
| 8 | Versioni di prova su GitHub e pubblicazione su Google Play |

Il piano completo è in [MVP e piano](docs/11-mvp-e-piano.md).

## Documentazione

| Documento | Contenuto |
| --- | --- |
| [Stato del progetto](docs/00-stato.md) | A che punto siamo e prossimi passi |
| [Decisioni](docs/01-decisioni.md) | Scelte prese e scelte aperte |
| [Stile del codice](docs/02-stile-del-codice.md) | Come si scrive il codice |
| [Licenze e marchi](docs/03-licenze-e-marchi.md) | Cosa è libero, cosa no, regole di Google Play |
| [Il vecchio gioco e il nuovo](docs/04-vecchio-e-nuovo-gioco.md) | Analisi di Impossible Mission e confronto |
| [Studio di fattibilità](docs/05-studio-di-fattibilita.md) | Si può fare, con quali rischi |
| [Trama e finali](docs/06-trama-e-finali.md) | Contesto storico, schermate, finali |
| [Gameplay, abilità e gadget](docs/07-gameplay-e-gadget.md) | Regole e strumenti |
| [Stanze, mappa e robot](docs/08-stanze-mappa-e-robot.md) | Bunker, terminali, contenuti e percorso casuali |
| [Stanze dell'MVP](docs/13-stanze-dell-mvp.md) | Le piante delle prime sei stanze |
| [Abilità e strumenti](docs/14-abilita-e-strumenti.md) | Movimenti, i cinque strumenti, combinazioni |
| [Modalità e progressione](docs/15-modalita-e-progressione.md) | Seconda modalità, difficoltà, vero finale |
| [Trama e dossier](docs/16-trama-e-dossier.md) | Testi, fatti storici, immagini d'epoca |
| [Il cifrario](docs/17-cifrario.md) | Il rompicapo dei 12 frammenti |
| [Crediti](CREDITI.md) | Origine e licenza di immagini, musiche, suoni e caratteri |
| [Grafica, interfaccia e audio](docs/09-grafica-interfaccia-e-audio.md) | Stile, icona, comandi |
| [Architettura](docs/10-architettura.md) | Moduli, versioni, dati, verifica |
| [MVP e piano](docs/11-mvp-e-piano.md) | Prima versione giocabile e fasi |
| [Pubblicazione sul Play Store](docs/12-pubblicazione-play-store.md) | Requisiti, prove, privacy, firma e scheda |

## Contribuire

Le proposte sono benvenute tramite *issue*. Prima di proporre codice, leggi [Decisioni](docs/01-decisioni.md) e [Stile del codice](docs/02-stile-del-codice.md). Disegni, suoni e stanze devono essere originali o con una [licenza aperta ammessa](docs/03-licenze-e-marchi.md#6-solo-materiale-aperto).

## Licenza

**GPL-3.0-or-later**. Vedi [LICENSE](LICENSE) e [Licenze e marchi](docs/03-licenze-e-marchi.md).

## Marchi e fonti d'ispirazione

*Impossible Mission* è un marchio dei rispettivi titolari. Zero Agent è un progetto amatoriale indipendente, non affiliato né approvato da loro, e non contiene codice, grafica, suoni, testi o piante del gioco originale. La storia è un'opera di fantasia ispirata a fatti reali.
