# Studio di fattibilità

*Scritto il 23 dicembre 2026.*

## Risposta breve

**Sì, Zero Agent si può fare**, tutto in Kotlin, con Jetpack Compose e senza motori di gioco esterni. Le tecnologie necessarie sono stabili e il gioco è 2D, a schermate fisse, con pochi elementi in movimento.

I rischi maggiori non sono tecnici:

1. **Troppe funzioni**: 16 strumenti, un duello finale e una generazione completa delle stanze allungano molto il lavoro. Va tenuto piccolo l'MVP.
2. **Qualità delle stanze**: il divertimento dipende dal loro disegno e dalle prove sul telefono.
3. **Comandi touch**: il salto preciso con il dito va provato presto.

**Semplicità e fluidità possono stare insieme.** In una schermata ci sono poche decine di elementi, quasi tutti fermi. Compose `Canvas` dovrebbe bastare, ma va dimostrato con una misura sul telefono nella fase 2, prima di costruirci sopra il resto. Obiettivi e alternative sono in [Architettura](10-architettura.md#4-con-cosa-si-disegna).

## 1. Contesto e obiettivo

- **Obiettivo:** un gioco action-puzzle per Android in Kotlin (Gradle DSL, Jetpack Compose), gratuito su Google Play, senza rischi di copyright o marchi.
- **Origine dell'idea:** prima sono stati valutati porting o riscritture di giochi open source, per esempio Rigel Engine (Duke Nukem II), OpenJazz (Jazz Jackrabbit), Abuse, C-Dogs SDL, FLARE e Destination Sol. La scelta finale è un **progetto originale ispirato alle meccaniche di Impossible Mission** (C64, Epyx 1984): pulito tecnicamente per Android e senza file commerciali esterni.
- **Titolo:** Zero Agent ([Licenze e marchi](03-licenze-e-marchi.md#2-il-titolo)).

## 2. Valutazione per area

| Area | Fattibilità | Rischi principali | Come si riducono |
| --- | --- | --- | --- |
| **Motore e interfaccia** (Kotlin, Gradle DSL, Compose Canvas) | Alta | Cali di FPS se si ricalcolano percorsi ed effetti complessi a ogni fotogramma | Logica a passo fisso fuori dal thread dell'interfaccia; livelli statici in cache su griglia logica 16:9 scalata. Dettagli e una variante più semplice in [Architettura](10-architettura.md#5-fluidità) |
| **Generazione procedurale delle mappe** | Medio-alta | Stanze irraggiungibili o frammenti bloccati (*soft-lock*) | Generatore a vincoli, controllo del grafo di raggiungibilità (ascensori e piattaforme), seed riproducibile |
| **Schermata di caricamento C64** | Alta | Attesa finta se troppo lunga | Animazione legata alle operazioni reali di avvio e alla generazione del seed |
| **Controlli touch in orizzontale** | Alta | Dita che coprono terminali o robot ai bordi | Pulsanti agli angoli inferiori con deadzone, feedback aptico leggero, gamepad opzionale |
| **Conformità a Google Play** | Alta | Rimozione per nomi o asset simili, o sigle sensibili | Nome *Zero Agent*, nessun asset C64 né marchio reale, grafica e audio originali |

Aree aggiunte dopo l'analisi del vecchio gioco:

| Area | Fattibilità | Rischi principali | Come si riducono |
| --- | --- | --- | --- |
| **Grafica** | Alta | Animazioni dell'agente poco fluide | Pochi disegni vettoriali per movimento, provati presto sul telefono |
| **Disegno delle stanze** | Media | Stanze noiose, ingiuste o troppo simili all'originale | Piante originali, controllo automatico, prove del maintainer |
| **Audio** | Alta | Trovare suoni coerenti | Effetti sintetici originali o CC0 |
| **Duello con l'Agente X** | Media | Un secondo personaggio con un comportamento credibile | Fuori dall'MVP, con un documento dedicato |

## 3. Quanto pesano le scelte aperte

| Scelta | Effetto sul lavoro |
| --- | --- |
| Piante decise prima invece che generate | La fattibilità passa da medio-alta ad **alta**: il controllo deve solo verificare i collegamenti e che ogni frammento si possa prendere |
| Console mappa fuori dalle stanze | Toglie il conflitto con i controlli touch e lascia più spazio alla stanza |
| 5 strumenti invece di 16 | Meno pulsanti, regole, disegni e prove di bilanciamento |
| Compose `Canvas` invece di un motore esterno | Meno codice e una sola tecnologia; resta il rischio di fluidità, da misurare nella fase 2 |
| Duello finale dopo l'MVP | Il gioco si prova prima, con un finale più semplice |

## 4. Costi

- **Librerie e strumenti:** gratuiti.
- **Google Play:** serve un account sviluppatore, 25 dollari una volta sola ([requisiti](12-pubblicazione-play-store.md#2-account-sviluppatore)). La registrazione si fa più avanti.
- **Prova con volontari:** obbligatoria per un account personale nuovo, con almeno 12 tester per 14 giorni consecutivi.
- **Tempi di sviluppo:** non stimati qui. Il lavoro è diviso in sessioni nel [piano](11-mvp-e-piano.md); una stima affidabile si può fare dopo le prime due, sul ritmo reale.

## 5. Conclusione

Il progetto è fattibile a queste condizioni:

1. chiudere le scelte su stanze, mappa, sconfitta, cifrario e strumenti prima di disegnare le stanze: fatto il 23 dicembre 2026 ([Decisioni](01-decisioni.md));
2. tenere l'MVP a 6 stanze, un cifrario semplice e 2 gadget;
3. provare salto, comandi e fluidità sul telefono vero alla prima sessione utile, prima di investire nella grafica.
