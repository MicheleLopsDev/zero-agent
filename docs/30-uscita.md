# Versione candidata all'uscita

*Scritto il 24 dicembre 2026.* Come si creano le versioni del gioco e che cosa manca per pubblicarlo. Niente è ancora pubblicato: decide il maintainer, dopo aver giocato.

*Qui non ci sono anticipazioni sulla storia.*

## In breve

- La versione è la **1.0.0-rc7**, cioè la settima candidata.
- Ce ne sono due: la **definitiva**, da pubblicare, e quella di **prova**, con tutto aperto per poter giudicare.
- Si installano una accanto all'altra e hanno salvataggi separati.
- Manca la **chiave di firma definitiva**, che deve creare il maintainer.

## 1. Le due versioni

| | Definitiva | Di prova |
| --- | --- | --- |
| Livelli | Il primo; ogni livello finito apre il successivo | Tutti aperti |
| Agente X | Grigia, si sblocca finendo il gioco con Zero | Grigia, ma si può giocare |
| Dossier | Solo i capitoli già scoperti | Tutti |
| Nome su Android | Zero Agent | Zero Agent (prova) |
| Salvataggi su PC | `.zero-agent` | `.zero-agent-prova` |

Tutte le altre regole sono identiche.

## 2. Come si creano

| File | Configurazione in Android Studio | Comando |
| --- | --- | --- |
| APK definitivo | **apk release** | `.\gradlew.bat :app:assembleRelease` |
| APK di prova | **apk prova** | `.\gradlew.bat :app:assembleProva` |
| Zip definitivo per Windows | **zip PC** | `.\gradlew.bat :desktop:zipForPlayers` |
| Zip di prova per Windows | **zip PC prova** | `.\gradlew.bat :desktop:zipForPlayers -Pprova` |

- **Con la storia:** prima di compilare serve la cartella [`private/story`](27-storia-nel-gioco.md#3-la-cartella). Senza, il gioco funziona ma non la racconta.
- **gioca su PC** avvia la versione di prova.
- Il numero di versione è in `gradle/libs.versions.toml`. A ogni aggiornamento Android pubblicato va aumentato anche `versionCode`, in `app/build.gradle.kts`.

## 3. La chiave di firma

Android accetta un aggiornamento solo se è firmato con la stessa chiave della versione installata. La chiave quindi si crea **una volta sola**, prima di pubblicare, e non si perde.

**La crea il maintainer sul suo PC.** Nessun altro deve conoscerne la password.

1. Dal terminale di Android Studio, in una cartella **fuori dal progetto**:

   ```
   keytool -genkeypair -v -keystore zero-agent.jks -alias zeroagent -keyalg RSA -keysize 4096 -validity 10000
   ```

   Chiede una password e alcuni dati. Il nome può essere quello pubblico dell'autore: resta scritto dentro la chiave e chiunque ha l'APK lo può leggere.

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

## 4. Prima di pubblicare

| Chi | Che cosa |
| --- | --- |
| Maintainer | Giocare la versione di prova e rivedere le [decisioni](25-decisioni-da-rivedere.md) |
| Maintainer | Creare la chiave di firma |
| Maintainer | Cercare l'icona con una ricerca per immagini ([perché](03-licenze-e-marchi.md)) |
| Maintainer | Aprire l'account itch.io |
| Maintainer | Provare un gamepad vero, se ce n'è uno |
| Assistente, dopo il via | Versione `1.0.0`, pacchetti finali firmati, storia in un [archivio a parte](27-storia-nel-gioco.md#5-come-si-pubblica) insieme al gioco |

Chi riceve il gioco deve poter avere anche il sorgente, storia compresa: il giorno dell'uscita i due archivi si pubblicano insieme.
