# Pubblicazione sul Play Store

*Scritto il 23 dicembre 2026. Requisiti presi dalle pagine ufficiali di Google; da ricontrollare prima della fase 8, perché cambiano spesso. Non è una consulenza legale.*

**Deciso dal maintainer il 23 dicembre 2026: si pubblica prima su itch.io**, con una versione PC e una Android. Google Play resta l'obiettivo successivo, e questo documento riguarda solo Google Play.

## Risposta breve

**Zero Agent si può pubblicare sul Play Store**, gratis e con licenza GPLv3. Il gioco non ha pubblicità, acquisti né raccolta di dati, quindi gran parte dei moduli è semplice.

Il maintainer non ha ancora un account sviluppatore e si registrerà più avanti. Con un account personale nuovo il vincolo che pesa di più è la **prova chiusa**: almeno 12 tester per 14 giorni consecutivi. Tra la registrazione e l'uscita va quindi messo in conto **almeno un mese**.

## 1. Cosa deve fare il maintainer di persona

Queste cose richiedono la sua identità, la sua carta o una sua decisione.

| N. | Cosa | Quando |
| --- | --- | --- |
| 1 | Creare l'account sviluppatore: 18 anni compiuti, 25 dollari una sola volta, documento e carta a proprio nome | Inizio della fase 6 |
| 2 | Verificare l'identità e un telefono Android con l'app Play Console | Subito dopo |
| 3 | Scegliere il nome sviluppatore e un'email pubblica dedicata | Alla registrazione |
| 4 | Dichiarare se è un commerciante (*trader*) | Alla registrazione |
| 5 | Trovare i volontari: almeno 12, meglio 15 o più, perché chi esce prima non conta | Dalla fase 5 |
| 6 | Cercare "Zero Agent" nei registri dei marchi | Prima dell'icona definitiva |
| 7 | Creare e conservare la chiave di caricamento, con una copia sicura | Prima del primo caricamento |
| 8 | Confermare età, questionari e testi della scheda | Fase 8 |
| 9 | Premere "pubblica" | Alla fine |

Documenti, testi, immagini e risposte ai questionari li prepara l'assistente.

## 2. Account sviluppatore

- **[Registrazione](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en):** 25 dollari, una volta sola. Le carte prepagate non sono accettate. Se i dati non sono validi la quota non viene rimborsata.
- **Personale o organizzazione:** per un progetto amatoriale va bene l'account personale. Quello per organizzazioni richiede un numero D-U-N-S e documenti aziendali.
- **Non registrarsi troppo presto:** Google [chiude gli account](https://support.google.com/googleplay/android-developer/answer/11605267) creati da più di un anno che non hanno mai inviato un'app in revisione, senza rimborso. Conviene farlo quando l'MVP è vicino.
- **Cosa vedono tutti:** per un account personale sono pubblici [nome sviluppatore, nome legale, paese ed email](https://support.google.com/googleplay/android-developer/answer/13628312?hl=en). L'indirizzo completo si mostra a chi guadagna con le app; in alcune regioni possono comparire anche telefono o indirizzo.
- **Commerciante o no:** la [dichiarazione](https://support.google.com/googleplay/android-developer/answer/17594752?hl=en) è obbligatoria alla creazione dell'account. Un hobby personale gratuito di solito non è attività commerciale, ma Google lascia la valutazione al titolare. Un commerciante deve mostrare telefono e indirizzo.

## 3. Prove prima della pubblicazione

La prova con i volontari serve a trovare problemi su telefoni diversi e a capire se il gioco è troppo difficile. Per gli account personali nuovi [è anche obbligatoria](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en):

1. **Prova interna**, facoltativa: pochi tester fidati, disponibile quasi subito.
2. **Prova chiusa**, obbligatoria: almeno **12 tester iscritti per 14 giorni consecutivi**. Chi esce prima non conta.
3. **Richiesta di pubblicazione**: domande sulla prova, sul gioco e sulle correzioni fatte. La risposta arriva di solito entro 7 giorni.

I tester devono giocare davvero: con poca attività Google può chiedere di prolungare la prova. Conviene raccogliere i pareri in un modulo e annotare le correzioni, perché servono per la richiesta.

**Quanto tempo prevedere**

| Passo | Tempo |
| --- | --- |
| Registrazione e verifica dell'identità | Variabile: tenere almeno una settimana di margine |
| Prova chiusa | 14 giorni, di più se qualcuno esce |
| Richiesta di pubblicazione | Di solito fino a 7 giorni |

In tutto circa un mese, senza contare le correzioni.

## 4. Requisiti tecnici

| Requisito | Situazione |
| --- | --- |
| Livello API | Oggi si chiede almeno [API 36](https://support.google.com/googleplay/android-developer/answer/11926878). Il progetto prevede 37 |
| Formato | Android App Bundle (`.aab`), il formato standard del Play Store |
| Orientamento orizzontale | Con API 37 il blocco vale anche sugli schermi grandi [solo per i giochi](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored): va dichiarata la categoria gioco |
| Schermi grandi e pieghevoli | Il gioco deve adattarsi alle proporzioni diverse, con bande laterali o verticali |
| Permessi | Nessuno: niente Internet, posizione, contatti o archivio |

## 5. Firma dell'app

[Play App Signing](https://developer.android.com/guide/app-bundle/faq?hl=en) è richiesto per le app nuove. Le chiavi sono due:

- **chiave di firma dell'app:** la usa Google per firmare ciò che arriva ai giocatori;
- **chiave di caricamento:** resta al maintainer e firma i file inviati. Se si perde, [si può sostituire](https://support.google.com/googleplay/android-developer/answer/9842756?hl=en).

**Scelta aperta.** Gli APK su GitHub e quelli del Play Store si aggiornano a vicenda solo se hanno la stessa firma.

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Chiave generata da Google** | La più semplice; niente chiave critica da custodire | Chi installa da GitHub non può passare al Play Store senza reinstallare |
| B. Chiave propria, consegnata a Google | Stessa firma su GitHub e Play Store | Va custodita con cura; si può cambiare solo prima della prova aperta o della pubblicazione |

**Consigliata: A.** Le versioni di prova su GitHub possono usare un identificativo diverso, così convivono con quella ufficiale.

Le chiavi non vanno mai nel repository.

**APK fuori dal Play Store.** Google sta introducendo la [verifica degli sviluppatori](https://support.google.com/android-developer-console/answer/16561738) anche per le app installate da altre fonti, estesa a tutto il mondo nel 2027. Anche gli APK su GitHub andranno quindi registrati a nome di uno sviluppatore verificato, altrimenti installarli diventa più complicato.

## 6. Privacy e sicurezza dei dati

- **Informativa sulla privacy:** [obbligatoria per tutte le app](https://support.google.com/googleplay/android-developer/answer/10144311), anche se non raccolgono nulla. Serve un indirizzo web pubblico, non un PDF, e un link o il testo dentro l'app. Deve indicare l'app, un contatto e come sono trattati i dati. **Proposta:** una pagina nel sito GitHub Pages del progetto.
- **Modulo Sicurezza dei dati:** [obbligatorio](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en) già dalla prova chiusa. I dati che restano sul telefono non contano come raccolti, quindi si dichiara "nessun dato raccolto o condiviso".
- **Regola per il progetto:** nessuna libreria di statistiche, pubblicità o segnalazione errori. Aggiungerne una cambierebbe queste risposte.
- **Da verificare:** se il backup automatico di Android dei salvataggi va dichiarato. La pagina di Google non lo dice.

## 7. Classificazione, età e tema storico

- **Classificazione dei contenuti:** [obbligatoria](https://support.google.com/googleplay/android-developer/answer/9859655?hl=en), si ottiene con un questionario (in Europa dà la classificazione PEGI). Le risposte devono essere esatte, altrimenti l'app può essere rimossa.
- **Età:** se tra i destinatari ci sono minori di 13 anni si applicano anche le [regole per le famiglie](https://support.google.com/googleplay/android-developer/answer/9867159?hl=en-GB). **Proposta:** dichiarare dai 13 anni in su, adatto anche al tema storico.
- **Tema:** la [politica sugli eventi sensibili](https://support.google.com/googleplay/android-developer/answer/9878810) vieta di sfruttare conflitti e morti o di trattarli con insensibilità, ma ammette di norma contenuti educativi, documentari o artistici. Un gioco non violento su un fatto del 1961 ha un rischio basso.

Per tenerlo basso:

1. nessuna vittima, battuta o celebrazione dello sbarco nei testi;
2. tono da dossier, neutro verso entrambe le parti;
3. una riga all'avvio: opera di fantasia ispirata a fatti reali;
4. ciò che è inventato presentato chiaramente come immaginario.

**Nomi e simboli.** Google vieta di [far credere a un legame con enti pubblici](https://support.google.com/googleplay/android-developer/answer/9888374), per esempio con stemmi nazionali. Nella scheda niente CIA, KGB, Langley, stemmi o bandiere in primo piano. Dentro il gioco si può nominare il contesto storico, senza riprodurre sigilli ufficiali ([analisi delle regole](16-fatti-e-immagini.md#4-la-sigla-cia-e-i-temi-storici)).

## 8. Materiali per la scheda

| Materiale | Requisito | Note |
| --- | --- | --- |
| Titolo | [Massimo 30 caratteri](https://support.google.com/googleplay/android-developer/answer/9898842?hl=en), niente prezzi, classifiche o maiuscole inutili | "Zero Agent" ne usa 10 |
| Descrizioni | Chiare e vere, senza parole chiave ripetute | Italiano e inglese; niente "Impossible Mission" |
| Icona | [512×512 px](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en), PNG a 32 bit, massimo 1024 KB | Dall'icona in uso; è generata con Gemini e si può usare ([controllo](03-licenze-e-marchi.md#7-immagini-generate-con-lia)) |
| Immagine in evidenza | 1024×500 px, JPEG o PNG senza trasparenza | Elementi importanti al centro |
| Schermate telefono | Da 2 a 8; per essere consigliati ai giocatori, almeno 3 in 16:9 da 1920×1080 | Schermate vere del gioco, non bozze |
| Schermate pieghevoli | Da 3 a 8, con almeno una 1:1, una 4:3 o 3:4 e una 16:10 o 10:16 | Google le [rende obbligatorie da aprile 2027](https://developer.android.com/blog/posts/google-play-adaptive-quality-standards) per le app nuove; da confermare per i giochi |
| Schermate tablet | Almeno 4, da 1080 px in su | |
| Video | Facoltativo, su YouTube | |

## 9. GPLv3 e Play Store

**Si può fare.** I motivi:

- **Il titolare del codice è il maintainer.** La GPL è una licenza data agli altri e [non limita chi la concede](https://www.gnu.org/licenses/gpl-faq.html): il gioco si può pubblicare ovunque.
- **Le librerie previste** (Kotlin, Jetpack) hanno licenza Apache 2.0, compatibile con la GPLv3.
- **Il codice sorgente** di ogni versione pubblicata resta disponibile su GitHub, con il suo tag. La scheda e la schermata Informazioni lo indicano.

I punti a cui stare attenti:

| Caso | Cosa fare |
| --- | --- |
| Codice, disegni o suoni di altri sotto GPL | Il maintainer non ne è più l'unico titolare e deve a sua volta rispettare la GPL. Prima di accettare contributi va scelta una regola. **Proposta:** chi contribuisce accetta per iscritto la pubblicazione sugli store |
| Librerie proprietarie, come i servizi di Google Play Games | Non aggiungerle: possono essere incompatibili con la GPLv3 |
| Copie del gioco | La GPL permette a chiunque di ripubblicarlo, anche a pagamento, rispettando la licenza. Nome e icona si possono tenere distinti dal codice |

## 10. Il nome "Zero Agent"

Controlli del 23 dicembre 2026:

| Dove | Risultato |
| --- | --- |
| Steam | Nei primi 50 risultati su 78 nessun titolo identico; i più vicini sono *Zero State Agent* e *Zero Agency* |
| Ricerca web | Nessun gioco identico; esistono *Agent Zero!* su App Store e *Agent Zero*, anche per Android |
| Google Play, Italia e Stati Uniti | Nessuna app identica tra i risultati mostrati; le più vicine sono *Agent Zero by TalkToAI* e *Agent Zer0*, che sono app di IA e non giochi |
| App Store, Stati Uniti | Nessuna app identica nei primi 40 risultati; esiste *Agent Zero by AINCO* |
| Registri dei marchi (EUIPO, UIBM, USPTO) | **Non verificati** |

Il nome risulta libero negli store controllati, ma *Agent Zero* è vicino e può confondere nelle ricerche. Se dai registri dei marchi emerge un problema, restano *Zero Agent: Bunker 06* e *Zero Agent: Vault*.

## 11. Ordine consigliato

1. **Fase 5, partita intera giocabile:** si cercano i volontari e si fa provare il gioco con le versioni su GitHub.
2. **Inizio della fase 6:** registrazione dell'account, verifica dell'identità, controllo dei marchi.
3. **Fine della fase 6, MVP completo:** informativa, moduli, scheda, poi prova chiusa di 14 giorni con almeno 12 tester.
4. **Fase 8:** correzioni, richiesta di pubblicazione, uscita.

La prova può partire già con l'MVP: non serve aspettare il gioco completo.
