# Licenze e marchi

*Scritto il 23 dicembre 2026. Questo documento non è una consulenza legale.*

## 1. Il progetto

Zero Agent è distribuito sotto **GPL-3.0-or-later**, come gli altri progetti del maintainer. Chi modifica e ridistribuisce il gioco rilascia il proprio codice con la stessa licenza. Ogni versione pubblicata ha il suo tag su GitHub con il sorgente corrispondente.

**Proposta:** la stessa licenza vale anche per disegni, stanze e testi originali del progetto, così c'è una regola sola.

## 2. Il titolo

- **Zero Agent** è il titolo scelto. Alternative univoche: *Zero Agent: Bunker 06* e *Zero Agent: Vault*.
- **"Secret Agent" è stato scartato**: esiste un noto platform-shooter DOS di Apogee Software (1992) con remake HD su Steam (2021), che potrebbe creare confusione o attivare filtri sui marchi.
- **Omonimie:** una ricerca web del 23 dicembre 2026 non ha trovato giochi chiamati esattamente "Zero Agent". Ci sono però nomi vicini: [Agent Zero!](https://apps.apple.com/us/app/agent-zero/id1534726235) su App Store, un [Agent Zero](https://tottadits.itch.io/agent-zero) su itch.io e [Zero Agency](https://store.steampowered.com/app/3079750) su Steam. Anche su Google Play non risulta nessuna app identica ([controlli](12-pubblicazione-play-store.md#10-il-nome-zero-agent)). Resta da fare il controllo nei registri dei marchi.

## 3. Impossible Mission: cosa è tutelato

> **Regola del progetto**, fissata dal maintainer il 23 dicembre 2026: si copiano le meccaniche, ma non le cose protette da copyright.

Codice originale, grafica, audio, testi, nomi (per esempio *Elvin Atombender*), la frase *"Stay a while... stay forever!"* e il marchio *Impossible Mission* non si usano.

**Chi ha i diritti oggi.** Il documento base indica System 3, dopo il fallimento di Epyx. Le fonti non concordano:

- System 3 ha pubblicato il rifacimento per PSP, Nintendo DS e Wii ([Wikipedia](https://en.wikipedia.org/wiki/Impossible_Mission)).
- [Epyx Games, LLC](https://epyxgames.com/history-2/) sostiene invece che System 3 avesse una licenza scaduta nel 2011 e di essere oggi titolare del catalogo Epyx. È una dichiarazione di parte.

Per Zero Agent non cambia nulla: non si usa niente di protetto, chiunque sia il titolare.

## 4. Cosa si può riprendere

Le meccaniche di gioco non sono protette come lo sono codice, grafica e testi:

- struttura del bunker con stanze a schermata fissa collegate da ascensori;
- disposizione casuale della mappa e del contenuto dei mobili;
- spostamento, salto e capriola; ricerca nei mobili e nei terminali con barra di progresso e timer; *snooze*, cioè disattivazione temporanea dei robot; combinazione di tessere e codici; limite di tempo globale.

**Le piante delle stanze devono essere originali.** La stanza del mock ricalca una schermata del gioco del 1984: se ne tiene lo stile, ma la pianta va rifatta.

## 5. Regole per Google Play

| Regola | Perché |
| --- | --- |
| Codice interamente scritto da zero in Kotlin | Nessuna dipendenza da codice altrui |
| Sprite e piante delle stanze 100% originali; audio e immagini storiche originali o [aperti](#6-solo-materiale-aperto) | Nessuna contestazione su asset simili |
| Nessuna sigla governativa reale (come "CIA") in titolo, icona e scheda dello store; meglio nomi d'archivio come *Sector 07*, *Vault 09*, *Sub-Level Echo* | Evita blocchi automatici |
| Nessun riferimento diffamatorio e nessuna persona reale vivente; nomi in codice come *Operatore Zero* e dossier fittizi ispirati alla Guerra Fredda | Rispetto delle persone e delle regole dello store |
| Bandiere storiche di URSS e USA ammesse dentro il gioco (intro, mappe, dossier, finali), disegnate da zero in stile *Cold War Dossier* | Sono considerate di pubblico dominio |
| Bandiere mai come soggetto principale dell'icona o degli screenshot di copertina | Evita blocchi, limiti geografici o revisioni lente |

Requisiti verificati il 23 dicembre 2026; l'elenco completo è in [Pubblicazione sul Play Store](12-pubblicazione-play-store.md):

- **Livello API:** le app nuove devono avere come target almeno Android 16, API 36, dal [31 agosto 2026](https://support.google.com/googleplay/android-developer/answer/11926878).
- **Prova chiusa:** gli account personali creati dopo il 13 novembre 2023 devono fare una prova con [almeno 12 tester per 14 giorni consecutivi](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en) prima della pubblicazione.
- **Schermo orizzontale:** con target API 37, Android ignora il blocco dell'orientamento sugli schermi grandi, ma [i giochi sono esclusi](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored) se l'app si dichiara come gioco con `android:appCategory`.

## 6. Solo materiale aperto

**Deciso dal maintainer il 23 dicembre 2026:** immagini, musiche e suoni sono originali oppure con licenza aperta. Nessuna eccezione per materiale "gratuito" ma non libero.

### Licenze ammesse

| Licenza | Condizioni |
| --- | --- |
| Materiale originale del progetto | GPL-3.0-or-later |
| Pubblico dominio, CC0 | Scelta preferita. I crediti si mettono comunque |
| CC BY 4.0 | Crediti obbligatori. È [compatibile con la GPL](https://www.gnu.org/licenses/license-list.html) |
| CC BY-SA 4.0 | Con attenzione: crediti obbligatori, e le versioni modificate restano CC BY-SA. È compatibile con la GPLv3, ma non direttamente con la formula "o versioni successive": il file si tiene separato, con la sua licenza |
| OFL (caratteri) | Il carattere resta OFL |
| MIT, BSD, Apache 2.0 (codice) | Nota di copyright e testo della licenza nell'app |

Le versioni precedenti di CC BY e CC BY-SA si valutano caso per caso.

### Licenze escluse

| Licenza | Motivo |
| --- | --- |
| CC BY-NC e varianti (NC) | Vietano gli usi commerciali: non sono licenze libere |
| CC BY-ND e varianti (ND) | Vietano le modifiche, quindi anche ritagli e cambi di colore |
| Sampling+ | Vecchia licenza di Freesound, con limiti d'uso |
| "Royalty free", Pixabay, Unsplash e simili | Condizioni proprie del sito, non licenze aperte |
| Solo uso personale o educativo | Troppo limitate |
| Licenza non indicata o "copyright sconosciuto" | Senza un permesso scritto non si può usare |

### Musiche e suoni

**Una musica ha due diritti distinti**: quello sulla composizione e quello sulla [registrazione](https://musopen.org/faq/). Un brano di un autore morto da due secoli può avere una registrazione protetta. Servono libere tutte e due.

| Diritto | Regola generale |
| --- | --- |
| Composizione, Unione Europea | [70 anni dalla morte dell'autore](https://eur-lex.europa.eu/EN/legal-content/summary/copyright-and-related-rights-term-of-protection.html); con un testo, dalla morte dell'ultimo autore |
| Registrazione, Unione Europea | In genere 70 anni dalla pubblicazione |
| Registrazione, Stati Uniti | Quelle pubblicate dal 1957 al 14 febbraio 1972 sono protette [fino al 15 febbraio 2067](https://www.copyright.gov/music-modernization/pre1972-soundrecordings/index.html) |

Quindi **le registrazioni originali degli anni '60 di regola non si usano**, salvo licenza aperta esplicita. Per l'atmosfera d'epoca si creano suoni nuovi. Attenzione anche ad arrangiamenti, spartiti moderni e inni, che possono avere diritti propri.

| Fonte | Cosa offre | Come usarla |
| --- | --- | --- |
| **Suoni sintetici originali** | Bip, robot, montacarichi, disturbi radio | Prima scelta: nessun dubbio sui diritti e stile coerente |
| [Kenney](https://kenney.nl/support) | Effetti e brevi motivi | Tutto CC0. Il logo Kenney non si usa |
| [Freesound](https://freesound.org/help/faq) | Rumori reali | Filtrare CC0 o CC BY 4.0; escludere NC e Sampling+ |
| [OpenGameArt](https://opengameart.org/) | Musiche ed effetti per giochi | La licenza cambia da file a file: solo quelle ammesse qui sopra |
| [Musopen](https://musopen.org/faq/) | Musica classica | Controllare la licenza della singola registrazione |

### Regole per ogni file

1. La licenza si controlla **sulla pagina di origine**, non su una copia o su un motore di ricerca.
2. Ogni file si aggiunge insieme alla sua riga nel [registro dei crediti](../CREDITI.md).
3. Si salva una copia della pagina con la licenza, perché può cambiare.
4. Il materiale creato con l'IA si dichiara.
5. Se resta un dubbio, il file non si usa.

I crediti compaiono anche dentro l'app. Le immagini storiche candidate sono in [Fatti e immagini](16-fatti-e-immagini.md#2-immagini-candidate).

**Materiale solo di riferimento:** la cartella `doc/temp/` contiene schermate e pagine di terzi. Resta sul computer del maintainer ed è esclusa da git.

## 7. Immagini generate con l'IA

L'[icona dell'app](09-grafica-interfaccia-e-audio.md#3-icona) è stata generata dal maintainer con Gemini. Condizioni di Google controllate il 23 dicembre 2026.

**Esito: si può usare nell'app, sul Play Store e nel repository.** Nelle condizioni non c'è un divieto di uso pubblico o commerciale.

| Punto | Cosa dicono le fonti | Per Zero Agent |
| --- | --- | --- |
| Proprietà | Google [non rivendica la proprietà](https://policies.google.com/terms?hl=it) dei contenuti originali generati con i suoi servizi | Nessuna autorizzazione da chiedere a Google |
| Origine | È vietato [ingannare sull'origine](https://policies.google.com/terms/generative-ai/use-policy?hl=en-IE) dell'immagine. La regola [cambia il 5 gennaio 2027](https://policies.google.com/terms/generative-ai/use-policy/update?hl=en-IE) e non parla più solo di inganno voluto | I [crediti](../CREDITI.md) dicono che è fatta con l'IA |
| Diritti altrui | Chi usa l'immagine non deve violare i diritti di altri | A vista non ci sono loghi, sigle o personaggi noti. Una ricerca per immagini va fatta prima della pubblicazione |
| Addestramento di modelli | Chi usa i servizi di Google non può usare i contenuti generati per sviluppare modelli di IA | Riguarda il rapporto con Google: non è una condizione che il progetto aggiunge alla GPL |

**Il limite da conoscere.** Per l'[ufficio del copyright degli Stati Uniti](https://www.copyright.gov/newsnet/2025/1060.html) le sole istruzioni date a un'IA non bastano a rendere protetta un'immagine; lo possono essere le modifiche creative fatte da una persona. In altri Paesi le regole possono essere diverse. Quindi la GPL vale sull'icona solo per la parte su cui esistono diritti, e **potrebbe non essere possibile impedire ad altri di copiarla**. Per proteggere l'identità del gioco contano di più il nome e un eventuale marchio.

Queste condizioni valgono per l'app Gemini. Chi genera immagini con altri strumenti deve controllare le loro.
