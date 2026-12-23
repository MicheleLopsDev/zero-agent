# Sessione 1: scheletro e prima stanza

*Scritto il 23 dicembre 2026.* Prima sessione di sviluppo: è la fase 1 del [piano](11-mvp-e-piano.md#3-il-piano-passo-passo). **Il maintainer ha dato il via al codice il 23 dicembre 2026.**

Qui sotto ci sono la lista di file e classi e il piano in blocchi brevi. **Le scrive tutte l'assistente**, per scelta del maintainer, che rivede il codice e fa le sue correzioni. Prima di ogni blocco l'assistente riparte dal codice corretto dal maintainer.

> **Aggiornamento, stesso giorno.** I blocchi 1-3 e 1-4 sono confluiti nel [prototipo giocabile](20-prototipo.md), dove si trova l'elenco aggiornato delle classi. Qui resta il progetto iniziale: il visore di stanze con il tocco per passare alla successiva non è stato scritto, perché le stanze si visitano giocando.

## 1. Cosa deve succedere

1. Il progetto si apre in Android Studio e si compila.
2. L'app si installa sul telefono e parte a schermo intero, in orizzontale.
3. Si vede la prima stanza, *Protocollo*, con pareti, piattaforme, montacarichi, mobili e terminale, disegnati con forme semplici nei colori del bunker.
4. Un tocco passa alla stanza successiva, per guardare sul telefono tutte e 7 le [piante](13-stanze-dell-mvp.md). È uno strumento provvisorio: sparisce nella fase 2.

**Non in questa sessione:** agente, movimento, comandi, robot in movimento, suoni, salvataggi, grafica definitiva, menu.

## 2. Scheletro del progetto

### Moduli

| Modulo | Tipo | In questa sessione |
| --- | --- | --- |
| `:core` | Kotlin JVM, senza Android | La pianta di una stanza e la sua lettura |
| `:data` | Kotlin JVM, senza Android | Il file delle stanze |
| `:app` | Applicazione Android, Compose | La schermata che disegna la stanza |

Pacchetto e identificativo dell'app: `io.github.michelelopsdev.zeroagent`, con `.core` e `.data` per gli altri due moduli. L'identificativo **non si può più cambiare** dopo la pubblicazione sul Play Store.

`:data` resta senza Android anche quando arriveranno i salvataggi: DataStore ha una versione per la JVM e il percorso dei file lo passerà `:app`. Così anche i salvataggi si potranno provare senza emulatore.

### File di build

| File | Contenuto |
| --- | --- |
| `settings.gradle.kts` | `rootProject.name = "zero-agent"`, i tre moduli, i repository, `foojay-resolver-convention` per scaricare il JDK se manca |
| `build.gradle.kts` | I plugin dichiarati una sola volta |
| `gradle/libs.versions.toml` | Le versioni del punto 3, ognuna con una riga sul perché |
| `gradle.properties` | Come negli altri progetti (`-Xmx2048m`, UTF-8, cache), più la *configuration cache* |
| `gradlew`, `gradlew.bat`, `gradle/wrapper/` | Wrapper di Gradle |
| `.gitignore` | Da completare: oggi esclude solo `doc/temp/`. Si aggiungono build, Android Studio, `local.properties` e chiavi di firma |
| `.gitattributes` | Fine riga giusti per il wrapper, su Windows e su Linux |
| `.run/` | Le [configurazioni per Android Studio](../README.md#compilare): test, lint, APK, installazione, build completo e pulizia; **app** la crea Android Studio all'apertura del progetto |

## 3. Versioni

Ricontrollate il 23 dicembre 2026: sono le più recenti compatibili tra loro, come scritto in [Architettura](10-architettura.md#3-versioni).

| Componente | Versione | Nota |
| --- | --- | --- |
| Kotlin | 2.5.0 | Anche per i plugin Compose Compiler e serialization |
| Android Gradle Plugin | 9.4.1 | La più recente [supportata da Kotlin 2.5.0](https://kotlinlang.org/docs/gradle-configure-project.html) |
| Gradle | 9.8.1 | Come sopra |
| JDK | 21 | Come negli altri progetti |
| Compose BOM | 2026.12.00 | Serve solo `foundation`: niente Material in questa sessione |
| Activity Compose | 1.13.1 | |
| kotlinx.serialization | 1.13.0 | Legge il file delle stanze |
| compileSdk / targetSdk / minSdk | 37.1 / 37 / 26 | Il minimo 26 è la [scelta aperta 11](01-decisioni.md#scelte-aperte) |

**Prova fatta.** Un progetto minimo con questi tre moduli e queste versioni, creato fuori dal repository e non conservato, si compila: test di `:core` e `:data` verdi, APK di debug e di release generati. Quindi la combinazione funziona. **Non è stata provata su un telefono.**

Nei progetti Rebirth il maintainer ha preferito versioni già collaudate. Qui si parte da zero e si usano le più recenti, come chiesto per i progetti Android.

DataStore, coroutines e Lifecycle non servono ancora: si aggiungono quando servono.

## 4. Classi

| # | Classe | Modulo | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `Cell` | `:core` | Le caselle possibili, ognuna con il suo simbolo: vuoto, parete, piattaforma, montacarichi, fermata, mobile, terminale, robot, ingresso, console | Facile |
| 2 | `RoomPlan` | `:core` | Una stanza immutabile: identificativo, 32x18 caselle. `cellAt(column, row)` e `RoomPlan.parse(...)` | Facile |
| 3 | `RoomFormatException` | `:core` | Errore per una pianta sbagliata; il messaggio dice stanza, riga e colonna | Facile |
| 4 | `RoomLibrary` | `:data` | Legge `rooms.json` e restituisce le stanze nell'ordine del file | Facile |
| 5 | `RoomViewport` | `:app` | Calcola dove e quanto grande disegnare la stanza su uno schermo qualsiasi | Facile |
| 6 | `RoomColors` | `:app` | I colori della [bozza grafica](09-grafica-interfaccia-e-audio.md#2-grafica-mista), in un solo posto | Facile |
| 7 | `RoomScreen` | `:app` | Disegna una stanza con `Canvas` | Media |
| 8 | `MainActivity` | `:app` | Schermo intero, orizzontale, carica le stanze e mostra `RoomScreen` | Facile |

Niente framework e niente `ViewModel`: per ora c'è un solo dato che cambia, il numero della stanza mostrata.

## 5. Come funziona

### La pianta

```
class RoomPlan
    val id: String
    fun cellAt(column: Int, row: Int): Cell

    companion object
        const val COLUMNS = 32
        const val ROWS = 18
        fun parse(id: String, rows: List<String>): RoomPlan   // lancia RoomFormatException
```

`parse` controlla solo la **forma**:

1. 18 righe da 32 caratteri;
2. solo simboli conosciuti;
3. un ingresso `D` su ogni lato;
4. ogni montacarichi è largo due caselle e ha una sola posizione di partenza `E` nella sua colonna.

Se la stanza si può **completare** lo dirà il controllo di risolvibilità, che ha bisogno delle regole del salto e arriva nella fase 4.

### Il disegno

- La casella è un quadrato con un lato in **pixel interi**, il più grande che entra nello schermo. Così non restano righe sottili tra una piattaforma e l'altra.
- La stanza è centrata. Su un telefono 2400x1080 una casella è di 60 pixel, la stanza di 1920x1080 e ai lati restano due fasce di 240 pixel, che ospiteranno i comandi.
- Le fasce hanno il colore di fondo del bunker, mai nero vuoto.
- La stanza è ferma e si ridisegna solo quando cambia: nessuna cache per ora. Quella prevista in [Fluidità](10-architettura.md#5-fluidità) arriva nella fase 2, quando qualcosa si muove.

### Lo schermo

- `sensorLandscape`: orizzontale, in entrambi i versi.
- Barre di sistema nascoste; ricompaiono scorrendo dal bordo.
- `appCategory="game"` nel manifest. Sui tablet Android ignora l'orientamento scelto dall'app, [tranne per i giochi](https://developer.android.com/about/versions/16/behavior-changes-16). Android Studio segnala comunque un avviso sull'orientamento fisso: si silenzia con una riga che spiega il motivo.

## 6. Risorse

| Risorsa | Dove | Contenuto |
| --- | --- | --- |
| `rooms.json` | `:data`, risorse del modulo | Le 7 stanze copiate da [Stanze dell'MVP](13-stanze-dell-mvp.md#3-le-stanze) |
| Nome dell'app | `:app`, `strings.xml` | *Zero Agent* |
| Icona | `:app` | Provvisoria: una Z rossa su fondo blu, disegno vettoriale originale |

```
{
  "version": 1,
  "rooms": [
    { "id": "protocollo", "rows": ["################################", "..."] }
  ]
}
```

I nomi delle stanze stanno nei testi tradotti dell'app, non qui. Da quando esiste `rooms.json`, è lui la versione che vale: una pianta si corregge lì. Il documento 13 resta la spiegazione e si aggiorna insieme al file.

## 7. Test

| Test | Modulo |
| --- | --- |
| Una pianta corretta si legge e `cellAt` restituisce le caselle giuste negli angoli e al centro | `:core` |
| Una riga corta, una riga in più, un simbolo sconosciuto lanciano `RoomFormatException` con riga e colonna | `:core` |
| Una pianta senza ingresso a destra o a sinistra è rifiutata | `:core` |
| Un montacarichi largo una casella, o con due posizioni di partenza, è rifiutato | `:core` |
| `rooms.json` contiene 7 stanze, con identificativi diversi, e tutte si leggono | `:data` |
| Le 6 stanze di gioco hanno in tutto 30 mobili, 6 terminali e 15 robot | `:data` |
| La sala trasmissioni ha una console, le altre nessuna | `:data` |
| `RoomViewport` su 1920x1080, 2400x1080 e su un tablet 4:3: caselle intere, stanza centrata, mai fuori dallo schermo | `:app` |

Tutti girano sul PC, senza telefono né emulatore. Il disegno si controlla a occhio.

## 8. Casi limite

- **Schermo molto largo o quasi quadrato** (pieghevoli, tablet): cambiano solo le fasce vuote, ai lati o sopra e sotto.
- **Foro della fotocamera**: la stanza resta nella zona libera; se serve, la casella si riduce di qualche pixel.
- **Finestra divisa**: la stanza si rimpicciolisce e resta intera.
- **Telefono girato di 180 gradi**: resta la stessa stanza.
- **App chiusa dal sistema e riaperta**: torna alla stanza che si stava guardando.
- **`rooms.json` sbagliato**: è un errore di sviluppo, quindi l'app si ferma subito con un messaggio chiaro. I test lo scoprono prima.

## 9. Blocchi

| Blocco | Cosa | Punto di controllo |
| --- | --- | --- |
| 1-1 | File di build, wrapper, `.gitignore`, tre moduli con il minimo indispensabile | Il progetto si apre in Android Studio, `.\gradlew.bat build` passa e l'app vuota parte sul telefono. **Scritto, da provare** (vedi sotto) |
| 1-2 | `Cell`, `RoomPlan`, `RoomFormatException` e i loro test | Test di `:core` verdi. **Fatto** (vedi sotto) |
| 1-3 | `RoomLibrary`, `rooms.json` e i loro test | Test di `:data` verdi. **Fatto** |
| 1-4 | `RoomViewport`, `RoomColors`, `RoomScreen`, `MainActivity`, icona provvisoria | **Il maintainer vede le 7 stanze sul suo telefono.** Confluito nel [prototipo](20-prototipo.md), da provare |

Alla fine di ogni blocco l'assistente si ferma, manda un resoconto breve e aspetta il via. La sessione è finita solo dopo la prova sul telefono.

## 10. Cosa guardare sul telefono

- Si distinguono subito piattaforme, montacarichi, mobili e terminali?
- Le caselle sono abbastanza grandi?
- Le due fasce laterali bastano per i pollici?
- Qualche stanza sembra troppo piena o troppo vuota?

Le risposte servono prima della sessione 2, su corsa, salto e comandi: cambiare una pianta adesso costa poco.

## 11. Scelte seguite

Android 8.0 come minimo e disegno con Compose `Canvas`: sono le [scelte aperte](01-decisioni.md#scelte-aperte) 11 e 12, per cui valgono quelle consigliate. Si possono ancora cambiare.

## Blocco 1-1: fatto, da provare in Android Studio

- **File di build**: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, wrapper di Gradle 9.8.1 preso da Pagan Rebirth, `.gitignore` e `.gitattributes`.
- **Moduli**: `:core` e `:data` hanno solo il file di build, perché le prime classi arrivano nei blocchi 1-2 e 1-3. Nel catalogo ci sono solo le librerie già usate.
- **App**: `MainActivity` a schermo intero e in orizzontale, con il nome del gioco al centro sul blu del bunker. La scritta è provvisoria.
- **Compilazione**: `gradlew build` passa con JDK 21. Non ci sono ancora test.
- **Da provare**: apertura in Android Studio e avvio sul telefono. L'assistente non ha un telefono né un emulatore.

## Blocco 1-2: fatto

- **File**: `Cell.kt`, `RoomPlan.kt`, `RoomFormatException.kt` e, in più rispetto alla lista, `RoomPlanParser.kt`: tiene i controlli fuori da `RoomPlan`, che così resta di poche righe.
- **Errori**: il messaggio dice stanza, riga e colonna contate da 1, come in un editor. Per esempio: *Stanza Prova, riga 5, colonna 10: simbolo sconosciuto '?'*.
- **Test**: `RoomPlanTest`, 8 su 8.
