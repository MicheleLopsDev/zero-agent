# Crediti

Registro di tutte le immagini, le musiche, i suoni e i caratteri usati in Zero Agent.

**Regola:** solo materiale originale o con [licenza aperta](docs/03-licenze-e-marchi.md#6-solo-materiale-aperto). Nessun file entra nel progetto senza la sua riga qui, scritta nello stesso momento in cui lo si aggiunge.

## Come si compila

| Colonna | Cosa scrivere |
| --- | --- |
| File | Percorso nel progetto |
| Titolo e autore | Come indicati nella pagina di origine |
| Origine | Link alla pagina dell'autore o dell'ente, non a una copia |
| Licenza | Nome e versione esatti, con link |
| Verificata il | Data del controllo sulla pagina di origine |
| Modifiche | Ritaglio, colori, conversione, oppure "nessuna" |

Per la musica servono **due licenze**: una per la composizione e una per la registrazione.

## Immagini

| File | Titolo e autore | Origine | Licenza | Verificata il | Modifiche |
| --- | --- | --- | --- | --- | --- |
| `ui/src/commonMain/composeResources/drawable/*` | Agente, robot, terminale e mobili, progetto Zero Agent; realizzati con l'aiuto dell'IA | Originale | GPL-3.0-or-later | 2026-12-23 | Nessuna |
| `app/src/main/res/mipmap-xxxhdpi/ic_launcher_*.webp` | Icona dell'app, fornita dal maintainer | `icona.jpeg` del maintainer, generata con l'IA **Gemini** di Google | GPL-3.0-or-later, per la parte su cui esistono diritti ([dettagli](docs/03-licenze-e-marchi.md#7-immagini-generate-con-lia)) | 2026-12-23, sulle condizioni di Google | Inquadratura sul mirino e sulle scritte, senza cornice; versione a un colore senza l'isola |
| `docs/immagini/prototipo.png` | Schermata simulata del prototipo, progetto Zero Agent | Originale | GPL-3.0-or-later | 2026-12-23 | Nessuna |
| `docs/immagini/bozza-grafica.png` | Bozza grafica, progetto Zero Agent; realizzata con l'aiuto dell'IA | Originale | GPL-3.0-or-later | 2026-12-23 | Nessuna |
| `docs/immagini/schermate/*` | Dodici schermate e una gif del gioco, versione 1.0.0-rc13, progetto Zero Agent | Originale, disegnate dal codice del gioco | GPL-3.0-or-later | 2026-12-25 | Nessuna |

## Musiche

| File | Composizione: autore e licenza | Registrazione: esecutore e licenza | Origine | Verificata il | Modifiche |
| --- | --- | --- | --- | --- | --- |
| `ui/src/commonMain/composeResources/files/audio/music_title.ogg`, `music_elevator.ogg` | Due brani originali, progetto Zero Agent; scritti con l'aiuto dell'IA; GPL-3.0-or-later | Sintesi al computer, nessun esecutore; GPL-3.0-or-later | Originale, creati da `strumenti/audio/genera.py` | 2026-12-24 | Nessuna |
| `ui/src/commonMain/composeResources/files/audio/music_zero_*.ogg` | «Oci ciornie» (Очи чёрные): melodia della «Valse Hommage» op. 21 di Florian Hermann (1822-1892), 1879, pubblico dominio. Arrangiamento originale del progetto, scritto con l'aiuto dell'IA; GPL-3.0-or-later | Sintesi al computer, nessun esecutore; GPL-3.0-or-later | [IMSLP](https://imslp.org/wiki/Hommage-Valse,_Op.21_(Hermann,_Florian)), [storia della melodia](https://en.wikipedia.org/wiki/Dark_Eyes_(Russian_song)); arrangiamento in `strumenti/audio/genera.py` | 2026-12-24 | In re minore, con variazioni di velocità, tono e strumenti |
| `ui/src/commonMain/composeResources/files/audio/music_x_*.ogg` | «Wayfaring Stranger»: canto popolare americano, autore ignoto, già stampato nel 1882, pubblico dominio. Arrangiamento originale del progetto, scritto con l'aiuto dell'IA; GPL-3.0-or-later | Sintesi al computer, nessun esecutore; GPL-3.0-or-later | [CPDL](https://cpdl.org/wiki/index.php/Wayfaring_Stranger_(Traditional)), [Hymnary](https://hymnary.org/tune/wayfaring_stranger); arrangiamento in `strumenti/audio/genera.py` | 2026-12-24 | In re minore, con variazioni di velocità, tono e strumenti |
| `ui/src/commonMain/composeResources/files/audio/music_credits.ogg` | Le due melodie qui sopra, alternate. Arrangiamento originale del progetto, scritto con l'aiuto dell'IA; GPL-3.0-or-later | Sintesi al computer, nessun esecutore; GPL-3.0-or-later | Come sopra | 2026-12-24 | Come sopra |

## Suoni

| File | Titolo e autore | Origine | Licenza | Verificata il | Modifiche |
| --- | --- | --- | --- | --- | --- |
| `ui/src/commonMain/composeResources/files/audio/*.wav` | Tutti gli effetti, progetto Zero Agent; realizzati con l'aiuto dell'IA | Originale, creati da `strumenti/audio/genera.py` | GPL-3.0-or-later | 2026-12-24 | Nessuna |

## Caratteri

| File | Nome e autore | Origine | Licenza | Verificata il | Modifiche |
| --- | --- | --- | --- | --- | --- |
| `ui/src/commonMain/composeResources/font/hand_x.ttf` | Caveat, The Caveat Project Authors | [google/fonts, ofl/caveat](https://github.com/google/fonts/tree/main/ofl/caveat) | [SIL Open Font License 1.1](licenze/OFL-Caveat.txt) | 2026-12-24 | Un solo peso, solo i caratteri latini |
| `ui/src/commonMain/composeResources/font/hand_zero.ttf` | Kalam, Indian Type Foundry | [google/fonts, ofl/kalam](https://github.com/google/fonts/tree/main/ofl/kalam) | [SIL Open Font License 1.1](licenze/OFL-Kalam.txt) | 2026-12-24 | Solo i caratteri latini |

## Software

Librerie incluse nel gioco. Le versioni sono in [libs.versions.toml](gradle/libs.versions.toml).

| Libreria | Origine | Licenza |
| --- | --- | --- |
| Kotlin, kotlinx.coroutines, kotlinx.serialization | [JetBrains](https://github.com/JetBrains/kotlin) | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) |
| Compose Multiplatform | [JetBrains](https://github.com/JetBrains/compose-multiplatform) | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) |
| Jetpack: Activity, DataStore, Lifecycle | [Android Open Source Project](https://github.com/androidx/androidx) | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) |
| kotlinx-browser, solo nel browser | [JetBrains](https://github.com/Kotlin/kotlinx-browser) | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) |
| Jamepad, solo su PC | [libGDX](https://github.com/libgdx/Jamepad) | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) |
| SDL, dentro Jamepad | [libsdl.org](https://www.libsdl.org) | [zlib](https://www.libsdl.org/license.php) |
| [JOrbis](https://github.com/ymnk/jorbis), JCraft, solo su PC: legge le musiche | [JCraft](https://github.com/ymnk/jorbis) | LGPL 2.1, compatibile con la GPL-3.0 del progetto |
