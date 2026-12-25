# Uscita

*Scritto il 24 dicembre 2026.* Come si creano e si pubblicano le versioni del gioco. Escono [su GitHub](https://github.com/MicheleLopsDev/zero-agent/releases); su itch.io i file li carica il maintainer.

*Qui non ci sono anticipazioni sulla storia.*

## In breve

- La versione è la **1.0.0**, la prima definitiva, dopo quattordici candidate.
- Ce ne sono due: la **definitiva**, da pubblicare, e quella di **prova**, lo stesso gioco con nome e salvataggi suoi.
- Si installano una accanto all'altra e hanno salvataggi separati.
- L'APK definitivo si firma con la **chiave del maintainer**, che resta sul suo PC.

## 1. Le due versioni

| | Definitiva | Di prova |
| --- | --- | --- |
| Nome su Android | Zero Agent | Zero Agent (prova) |
| Salvataggi su PC | `.zero-agent` | `.zero-agent-prova` |

Le regole sono identiche: i due agenti si scelgono da subito, livelli e dossier [si aprono giocando](34-schermata-iniziale.md). **Deciso dal maintainer il 25 dicembre 2026**; prima quella di prova era tutta aperta.

## 2. Come si creano

| File | Configurazione in Android Studio | Comando |
| --- | --- | --- |
| APK definitivo | **apk release** | `.\gradlew.bat :app:assembleRelease` |
| APK di prova | **apk prova** | `.\gradlew.bat :app:assembleProva` |
| Zip definitivo per Windows | **zip PC** | `.\gradlew.bat :desktop:zipForPlayers` |
| Zip di prova per Windows | **zip PC prova** | `.\gradlew.bat :desktop:zipForPlayers -Pprova` |

- **Con la storia:** prima di compilare serve la cartella [`private/story`](27-storia-nel-gioco.md#3-la-cartella). Senza, il gioco funziona ma non la racconta.
- **gioca su PC** avvia la versione di prova.
- Il numero di versione è in `gradle/libs.versions.toml`. A ogni versione Android pubblicata va aumentato anche `versionCode`, in `app/build.gradle.kts`: per la 1.0.0 è 15.

## 3. La chiave di firma

Android accetta un aggiornamento solo se è firmato con la stessa chiave della versione installata. La chiave quindi si crea **una volta sola**, prima di pubblicare, e non si perde.

**La crea il maintainer sul suo PC.** Nessun altro deve conoscerne la password.

1. Dal terminale di Android Studio, in una cartella **fuori dal progetto**:

   ```
   keytool -genkeypair -v -keystore zero-agent.jks -alias zeroagent -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=MicheleLopsDev"
   ```

   Chiede solo una password. Il nome dopo `CN=` resta scritto dentro la chiave e chiunque ha l'APK lo può leggere: per questo c'è solo quello pubblico dell'autore.

2. Nella cartella principale del progetto, un file `keystore.properties`:

   ```
   storeFile=C:/percorso/della/chiave/zero-agent.jks
   storePassword=...
   keyAlias=zeroagent
   keyPassword=...
   ```

3. **apk release**: Gradle trova il file e firma con la chiave definitiva.
4. **Due copie** della chiave e della password, in posti diversi dal PC.

Git ignora già `*.jks` e `keystore.properties`: non possono finire nel repository per sbaglio.

**Senza `keystore.properties`** l'APK definitivo si crea lo stesso, ma firmato con la chiave di debug: va bene per provarlo, **non per pubblicarlo**. Passando poi alla chiave vera bisogna disinstallarlo.

Per il Play Store la stessa chiave si può usare come [chiave di caricamento](12-pubblicazione-play-store.md). Su Windows il gioco [esce senza firma](21-versione-pc-e-itch.md#lavviso-di-windows).

## 4. Dopo la 1.0.0

| Chi | Che cosa |
| --- | --- |
| Maintainer | Conservare due copie della chiave e della password fuori dal PC |
| Maintainer | Caricare i file su itch.io |
| Maintainer | Cercare l'icona con una ricerca per immagini ([perché](03-licenze-e-marchi.md)) |
| Maintainer | Provare un gamepad vero, se ce n'è uno |

Chi riceve il gioco deve poter avere anche il sorgente, storia compresa: è nel tag della release, sul ramo `storia`.

## 5. Le release su GitHub

**Nella 1.0.0 l'APK è quello di prova**, `zero-agent-android-prova-1.0.0.apk`, decisione del maintainer del 25 dicembre 2026: si aggiorna sopra la rc14 e conserva le partite. Prima di pubblicare quello definitivo si rifà la chiave di firma, con il solo nome pubblico dell'autore.

**Deciso dal maintainer il 25 dicembre 2026:** le versioni si pubblicano [nelle release](https://github.com/MicheleLopsDev/zero-agent/releases), con tre file. Ogni pubblicazione aspetta il suo via.

| File | Per chi | Si crea con |
| --- | --- | --- |
| `zero-agent-android-<versione>.apk` | Android 8.0 o successivo | `:app:assembleRelease`, con la chiave definitiva |
| `zero-agent-pc-<versione>.zip` | Windows: si scompatta e si avvia `Zero Agent.exe` | `:desktop:zipForPlayers` |
| `zero-agent-browser-windows-<versione>.zip` | Browser, da un PC con Windows: si scompatta e si apre `Gioca nel browser.bat` | `:web:zipForWindows` |

- **Il tag sta sul ramo `storia`**, da cui si compilano i file: così il sorgente della release è completo, come chiede la GPL.
- **Note senza anticipazioni** sulla storia, con le impronte SHA-256 dei file.
- **Le candidate** rc13 e rc14 sono pre-release con la versione di prova: hanno nome e salvataggi separati, quindi la definitiva si installa accanto e non le aggiorna.
- **Per itch.io** lo zip del browser è un altro, `zero-agent-browser-<versione>.zip`, creato con `:web:zipForPlayers`: ha `index.html` in cima, come chiede il sito.
