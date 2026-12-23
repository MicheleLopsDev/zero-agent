# **Zero Agent — Documento di Analisi, Concept e Fattibilità (Android / Kotlin)**

# **1\. Contesto e Obiettivo del Progetto**

* **Obiettivo:** Sviluppare un gioco action-puzzle per Android in Kotlin (Gradle DSL, Jetpack Compose) da pubblicare gratuitamente su Google Play senza rischi di copyright o trademark.  
* **Origine dell'idea:** Inizialmente valutati port/riscritture da GitHub con licenza open source (es. Rigel Engine / Duke Nukem II, OpenJazz / Jazz Jackrabbit, Abuse, C-Dogs SDL, FLARE, Destination Sol). La scelta finale si è consolidata su un **progetto originale ispirato alle meccaniche di Impossible Mission (C64, Epyx 1984\)**, molto pulito tecnicamente per Android e privo di dipendenze da file commerciali esterni.  
* **Titolo scelto:** **Zero Agent** (nome inedito, consigliata verifica rapida di omonimia su Google Play e Steam prima della pubblicazione; alternative univoche: *Zero Agent: Bunker 06* o *Zero Agent: Vault*).

# **2\. Analisi Legale e Conformità Google Play**

* **Situazione diritti di Impossible Mission:** Dopo il fallimento di Epyx, marchio e diritti commerciali sono passati a **System 3**. Codice originale, grafica, audio, testi, nomi (es. *Elvin Atombender*), la celebre frase *"Stay a while... stay forever\!"* e il marchio *Impossible Mission* sono tutelati.  
* **Perché "Secret Agent" è stato scartato:** Esiste un noto platform-shooter DOS di Apogee Software (1992) con remake HD su Steam (2021), che potrebbe attivare filtri di confusione o trademark sullo store.  
* **Cosa è liberamente riutilizzabile (meccaniche non protette):**  
* **Uso delle bandiere storiche (URSS e USA):** Le bandiere nazionali storiche del 1961 sono di pubblico dominio e possono essere usate dentro le schermate del gioco (intro, mappe, dossier, finali) in stile *Cold War Dossier* disegnato da zero. Evitare però di metterle come soggetto principale dell'icona dell'app o degli screenshot di copertina sullo store per prevenire blocchi automatici, restrizioni geografiche o rallentamenti in revisione.  
  * Struttura del bunker con stanze a schermata fissa collegate da ascensori.  
  * Generazione procedurale/randomica della mappa e del posizionamento di mobili e frammenti.  
  * Comandi e loop di gioco: spostamento, salto/capriola, ricerca nei mobili/terminali con barra di progresso e timer, *snooze*/disattivazione temporanea dei robot, combinazione di tessere/codici e limite di tempo globale.  
* **Regole da rispettare per la pubblicazione sicura su Google Play:**  
  * Codice interamente scritto da zero in Kotlin.  
  * Asset (sprite, audio sintetico/CC0, layout delle stanze) 100% originali.  
  * Evitare sigle governative reali (come "CIA") nel titolo, nell'icona e nello store listing per evitare blocchi automatici delle policy Google Play: preferire nomi in codice d'archivio (es. *Sector 07*, *Vault 09*, *Sub-Level Echo*).  
  * Evitare riferimenti diffamatori o a persone reali viventi: adottare nomi in codice/matricole (es. *Operatore Zero*) e dossier fittizi ispirati a scenari storici della Guerra Fredda.

# **3\. Trama, Schermate Fisse e Finali (Crisi della Baia dei Porci — Aprile 1961\)**

* **Contesto storico:** Ambientato nei giorni immediatamente precedenti lo sbarco della Baia dei Porci (17–20 aprile 1961). Un super agente segreto del KGB (*Operatore Zero*) viene convocato direttamente da **Nikita Chruščëv** per infiltrarsi nell'archivio sotterraneo di Langley e sottrarre i piani d'invasione prima che scada il tempo.  
* **4 schermate fisse iniziali (stile Dossier / C64, con testo a macchina da scrivere e tap per saltare):**  
  * **1\. Data & Contesto:** Mappa vettoriale minimale dei Caraibi/Cuba in rosso con cerchio pulsante sulla Baia dei Porci. Testo: *APRILE 1961 — MOSCA, CREMLINO. I servizi sovietici intercettano preparativi per un'invasione imminente contro Cuba.*  
  * **2\. La Chiamata:** Silhouette di scrivania, telefono rosso anni '60 e cartella *RISERVATO / ZERO*. Testo: *Chruščëv convoca in gran segreto il suo miglior operativo: l'Agente Zero. Nessuna copertura. Nessun supporto ufficiale.*  
  * **3\. L'Obiettivo:** Pianta schematica dell'archivio sotterraneo collegato da ascensori. Testo: *Missione: infiltrarsi nel bunker archivi e recuperare tutti i frammenti del piano d'invasione.*  
  * **4\. Il Timer:** Silhouette dell'Agente Zero davanti all'ascensore del Settore 01\. Testo: *Ricomponi il cifrario prima che scada il tempo. Il destino di Cuba dipende da te.*  
* **Finale Vittoria (cifrario completato in tempo):** Schermata fissa rossa con timbro *TRASMISSIONE RIUSCITA*. I piani arrivano a L'Avana in tempo utile e le forze cubane respingono lo sbarco (aderenza all'esito storico reale).  
* **Finale Sconfitta (tempo scaduto o agente neutralizzato):** Schermata fissa scura con timbro *SEGNALE PERSO — OPERAZIONE FALLITA*. Lo sbarco ha successo e Cuba viene invasa (esito ucronico).

# **4\. Gameplay Non Violento, Abilità, Upgrade e Scontro Finale**

* **Filosofia:** Gioco **completamente non violento**. L'Agente Zero incontra solo robot di pattuglia fino al duello finale contro l'**Agente X** americano.  
* **Abilità di movimento e infiltrazione:**  
  * **Accovacciata / Basso profilo (*Low Profile*):** riduce l'esposizione dietro mobili e ripari.  
  * **Aggrapparsi al bordo (*Ledge Grab*):** recupero automatico/assistito sui bordi delle piattaforme per ridurre la frustrazione touch.  
  * **Capriola con slancio (*Evade Roll*):** schiva rapida di raggi/archi con micro-cooldown.  
  * **Discesa controllata nei condotti (*Vent Drop*):** accesso rapido ai piani inferiori alle spalle delle pattuglie.  
* **Abilità tattiche / di spionaggio:**  
  * **Distrattore Audio:** devia temporaneamente l'orientamento dei robot.  
  * **Sintonizzazione / Ritmo (*Sync Scan*):** lettura del *timing* di sensori e campi quando si è fermi.  
  * **Memoria di Settore (*Blueprint Peek*):** overlay schematico rapido per distinguere mobili già ispezionati e uscite.  
  * **Riprogrammazione temporanea (*Override*):** inversione/blocco momentaneo di una pattuglia alle spalle.  
* **Upgrade sbloccabili dai terminali USA:**  
  * **Invisibilità Parziale Statica:** sbloccata tramite terminali USA di ricerca avanzata; rende l'Agente Zero traslucido e non rilevabile finché resta completamente fermo (si disattiva al movimento o alla ricerca; consuma energia/batteria).  
  * **Pistola ad Impulso EMP:** sbloccata tramite terminali USA di sicurezza/armamento sperimentale; arma rigorosamente non violenta che blocca temporaneamente laser, telecamere e meccanismi (senza effetti fisici diretti sull'Agente X).  
* **Scontro finale non violento con l'Agente X:** Duello d'astuzia e tempismo (*Race to Decrypt*) nella stessa stanza finale: l'Agente X cerca di ripristinare terminali o ostacolare la trasmissione; il giocatore lo rallenta e lo depista usando barriere, paratie, *decoy*, invisibilità statica e robot di sicurezza, senza sparare.

# **5\. Terminali Mappa e Console Inferiore Sincronizzata**

* **Riferimento layout e gameplay:** Ispirato alla struttura a schermo diviso di *Impossible Mission* (riferimento video: [Impossible Mission on the Commodore 64](http://www.youtube.com/watch?v=0djUqhg_MQM) di Polaventris, gameplay C64).  
* **Console inferiore fissa (HUD \+ Mappa):**  
  * **Colonna sinistra:** controlli ascensore e selettore griglia/mappa.  
  * **Centro:** mappa a griglia delle stanze con *fog of war* iniziale e bordi in stile *dossier*.  
  * **Colonna destra:** tasti rapidi/gadget e slot upgrade.  
* **Terminali mappa:** L'hackeraggio di un terminale mappa illumina/sblocca i riquadri nella griglia inferiore, rivelando le posizioni dei terminali USA (Invisibilità parziale e Pistola EMP), i frammenti mancanti del cifrario e l'accesso al livello finale con l'Agente X.  
* **Sincronizzazione:** La griglia della mappa è mantenuta come stato immutabile in `:core` (`roomGrid` con stati *unvisited*, *visited*, *hasMapIntel*, *hasUpgradeTerminal*, *hasFinalAccess*) e letta direttamente dal renderer in `:app`.

# **6\. Ambientazione, Stile Visivo, Icona e UI**

* **Direzione artistica finale:Minimale Rossa / Cold War Dossier** — campiture piatte, rosso cremisi, scarlatto, amaranto scuro, bordi netti, contrasti bianco/crema e giallo-ambra, con tecnologia retro-futuristica anni '60-'80 (bobine *reel-to-reel*, terminali CRT, cifratori a valvole, schedari, casseforti, robot cingolati con cono visivo rosso).  
* **Icona proposta:** Cartina di Cuba con impresso il logo dell'Agente Zero in rosso su sfondo scuro a griglia, senza bandiere o sigle governative come soggetto principale.  
* **HUD e controlli Android (landscape):** Barra superiore compatta (settore, timer, cifrari, stato gadget) e controlli touch semitrasparenti in basso (`< >` a sinistra, `SEARCH` e `JUMP` a destra, più slot gadget contestuale).  
* **Nota iconografica:***\[Inserire qui manualmente l'ultimo mockup finale stile minimale rosso di Sector 07 e la bozza dell'icona con la cartina di Cuba\]*

# **7\. Schermata di Caricamento C64 (Raster Bars)**

* **Effetto:** Bande cromatiche orizzontali animate stile *raster bars* del Commodore 64 in fase di avvio/inizializzazione del settore, affiancate da telemetria minimale (*LOADER BUS*, verifica moduli, generazione seed).  
* **Vincolo UX:** Collegare la schermata a operazioni reali (parsing JSON, generazione mappa, pre-warm audio/cache) mantenendola rapida, senza *fake loading* artificialmente lunghi.

# **8\. Nuovi Gadget per l'Operatore Zero**

* **Impulso EMP Tascabile (*Snooze* evoluto)**  
* **Scanner Termico / Radar di Settore**  
* **Decoy Acustico / Ologramma**  
* **Grimaldello Criptografico (Override)**  
* **Rampino / Stabilizzatore di Caduta**  
* **Schermo Ottico (Mascheramento breve)**

# **9\. Valutazione di Fattibilità Tecnica**

| Area | Fattibilità | Rischi principali | Mitigazione |
| :---- | :---- | :---- | :---- |
| **Motore & UI (`Kotlin` \+ `Gradle DSL` \+ `Compose Canvas`)** | Alta | Cali FPS se si ricalcolano path/effetti complessi ogni frame. | Logica a *fixed timestep* fuori dal thread UI; caching dei layer statici su griglia logica scalata (16:9). |
| **Generazione procedurale mappe** | Medio-alta | Stanze irraggiungibili o frammenti bloccati (*soft-lock*). | Generatore a vincoli con validazione del grafo di raggiungibilità (ascensori e piattaforme) e seed riproducibile. |
| **Loader a barre C64** | Alta | Sensazione di attesa finta se troppo lungo. | Legare l'animazione alle operazioni reali di boot e generazione del seed. |
| **Controlli touch in *landscape*** | Alta | Dita che coprono terminali o robot ai bordi. | Pulsanti ancorati agli angoli inferiori con deadzone, feedback aptico leggero e supporto opzionale gamepad. |
| **Conformità Play Store** | Alta | Rimozione per nomi/asset simili o sigle sensibili. | Nome *Zero Agent*, zero asset C64/Marchi reali, stile grafico e audio originali. |

# **10\. Architettura a Moduli (Pre-Codice)**

* **`:core` (Kotlin puro, testabile senza Android):** Stato deterministico, *fixed-timestep loop*, fisica, FSM robot, motore gadget, `roomGrid` immutabile, generatore procedurale e validatore di risolvibilità.  
* **`:data` (configurazioni e persistenza):** Schemi JSON versionati per stanze, mobili/terminali, tabelle *loot*/frammenti, salvataggio locale di record, impostazioni e seed.  
* **`:app` (Android / Jetpack Compose):** Boot screen con *raster bars* C64, renderer minimale rosso su `Compose Canvas`, console mappa inferiore sincronizzata, audio sintetico/CC0 e overlay controlli touch.

# **11\. MVP e Prossimi Passi**

* **MVP giocabile:** 1 seed validato, ascensore tra piani, 1 tipo di robot pattugliatore, ricerca a tempo, puzzle base, *loader* a barre C64, console mappa inferiore sincronizzata e 2 gadget iniziali (EMP \+ Scanner).  
* **Prossimi passi di analisi:** Definire le regole formali del **generatore procedurale e validazione delle stanze** oppure la **matrice di bilanciamento e slot dei gadget**.

