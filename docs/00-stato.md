# Stato del progetto

**Ultimo aggiornamento:** 23 dicembre 2026
**Fase attuale:** [prototipo giocabile](20-prototipo.md) scritto, da provare sul telefono.

Questo documento dice a che punto è il progetto e si aggiorna a ogni passo. I dettagli stanno nei documenti elencati nell'[indice](README.md).

## In breve

Zero Agent è un gioco action-puzzle originale per Android, ispirato alle meccaniche di Impossible Mission (Epyx, 1984) e ambientato nell'aprile 1961, prima dello sbarco della Baia dei Porci. Lo [studio di fattibilità](05-studio-di-fattibilita.md) conclude che si può fare. Le regole principali sono decise e c'è un primo prototipo da giocare.

## Fatto

| Data | Cosa | Documento |
| --- | --- | --- |
| 2026-12-23 | Agente X nelle stanze: richiude i terminali, che ora fermano i robot | [Prototipo](20-prototipo.md) |
| 2026-12-23 | Movimento con il tocco o joystick, ascensore con mappa e stanze in posizione casuale, tempo che cambia, agente animato | [Prototipo](20-prototipo.md) |
| 2026-12-23 | Prototipo giocabile: 7 stanze, agente, robot, montacarichi, ricerca, tempo, cinque lingue. Da provare sul telefono | [Prototipo](20-prototipo.md) |
| 2026-12-23 | Documentazione numerata, studio di fattibilità, README e licenza GPLv3 | [Indice](README.md) |
| 2026-12-23 | Analisi di Impossible Mission e confronto con Zero Agent | [Il vecchio gioco e il nuovo](04-vecchio-e-nuovo-gioco.md) |
| 2026-12-23 | Colori decisi: bunker blu, agente rosso con contorno blu, rivale in blu. Bozza con i due agenti, il robot e i mobili, visibile nel README | [Grafica](09-grafica-interfaccia-e-audio.md) |
| 2026-12-23 | Blocco 1-1: scheletro Gradle, tre moduli, app vuota. Da provare | [Sessione 1](19-sessione-1-scheletro.md#blocco-1-1-fatto-da-provare-in-android-studio) |
| 2026-12-23 | Documento della sessione 1, con una compilazione di prova delle versioni | [Sessione 1](19-sessione-1-scheletro.md) |
| 2026-12-23 | Tempi, penalità e contenuto dei mobili, con una simulazione delle partite | [Bilanciamento](18-bilanciamento.md) |
| 2026-12-23 | Regole del cifrario, con verifica della soluzione unica | [Il cifrario](17-cifrario.md) |
| 2026-12-23 | Regole su fatti storici e immagini d'epoca candidate | [Fatti e immagini](16-fatti-e-immagini.md) |
| 2026-12-23 | Regola sul materiale aperto e registro dei crediti | [Licenze](03-licenze-e-marchi.md#6-solo-materiale-aperto) |
| 2026-12-23 | Due modalità e progressione | [Modalità e progressione](15-modalita-e-progressione.md) |
| 2026-12-23 | Movimenti, strumenti, energia e combinazioni | [Abilità e strumenti](14-abilita-e-strumenti.md) |
| 2026-12-23 | Piante delle sei stanze dell'MVP e della stanza finale, controllate in automatico | [Stanze dell'MVP](13-stanze-dell-mvp.md) |
| 2026-12-23 | Decise mappa, sconfitta, durata e strumenti | [Decisioni](01-decisioni.md) |
| 2026-12-23 | Stanze decise: piante fisse, contenuti e percorso casuali | [Stanze](08-stanze-mappa-e-robot.md) |
| 2026-12-23 | Requisiti per pubblicare sul Play Store, obiettivo confermato | [Pubblicazione](12-pubblicazione-play-store.md) |
| 2026-12-23 | Documento base del maintainer nel repository | [Documento base](../doc/Zero%20Agent%20-%20Documento%20di%20Analisi%20e%20Fattibilità.md) |

## In corso

- Prova del prototipo sul telefono e revisione di codice e documenti, da parte del maintainer.

## Prossimi passi

1. Il maintainer guarda le [piante delle stanze](13-stanze-dell-mvp.md), gli [strumenti](14-abilita-e-strumenti.md), la [seconda modalità](15-modalita-e-progressione.md), il [cifrario](17-cifrario.md) e il [bilanciamento](18-bilanciamento.md) e dice cosa cambiare.
2. Il maintainer [gioca il prototipo](20-prototipo.md#7-cosa-guardare-giocando) e dice cosa non va in salto, comandi, fluidità e robot.
3. Versione PC: si divide il codice tra telefono e PC, come descritto in [Versione PC e itch.io](21-versione-pc-e-itch.md#8-quando-farlo).

Le [scelte ancora aperte](01-decisioni.md#scelte-aperte) non bloccano questi passi.

Più avanti, all'inizio della fase 6: registrazione dell'account sviluppatore ([Pubblicazione](12-pubblicazione-play-store.md#11-ordine-consigliato)).
