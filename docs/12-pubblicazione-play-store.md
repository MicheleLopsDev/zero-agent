# Pubblicazione sul Play Store

*Scritto il 23 dicembre 2026. Requisiti presi dalle pagine ufficiali di Google; da ricontrollare prima della fase 8, perché cambiano spesso. Non è una consulenza legale.*

## Risposta breve

**Zero Agent si può pubblicare sul Play Store**, gratis e con licenza GPLv3. Il gioco non ha pubblicità, acquisti né raccolta di dati, quindi gran parte dei moduli è semplice.

**La cosa più urgente è controllare l'account sviluppatore.** Il maintainer ne ha uno creato prima del 13 novembre 2023, ma non ha mai pubblicato nulla. Google chiude gli account di questo tipo, quindi il suo potrebbe essere già chiuso o in chiusura.

- **Se è ancora attivo**, la prova chiusa con 12 tester non è obbligatoria.
- **Se è chiuso**, un nuovo account personale costa altri 25 dollari e richiede 12 tester per 14 giorni consecutivi.

## 1. Cosa deve fare il maintainer di persona

Queste cose richiedono la sua identità, la sua carta o una sua decisione.

| N. | Cosa | Quando |
| --- | --- | --- |
| 1 | **Aprire Play Console** e controllare se l'account è attivo, se è personale o di un'organizzazione, e se ci sono avvisi o scadenze. Controllare anche le email di Google, compreso lo spam | **Subito** |
| 2 | Se è attivo: verificare email e telefono in **Dettagli account > Dati di contatto** e completare la verifica dell'identità, se richiesta | Subito |
| 3 | Se è attivo: decidere come tenerlo aperto ([punto 2](#2-account-sviluppatore)) | Subito |
| 4 | Se è chiuso: decidere se aprirne uno nuovo e quando | Prima della prova chiusa |
| 5 | Scegliere il nome sviluppatore e l'email pubblica, e dichiarare se è un commerciante (*trader*) | Entro il 1° febbraio 2027 per un account esistente |
| 6 | Cercare "Zero Agent" su Google Play e nei registri dei marchi | Prima di disegnare l'icona definitiva |
| 7 | Trovare volontari per la prova; almeno 12, meglio qualcuno in più, se l'account è nuovo | Dalla fase 5 |
| 8 | Creare e conservare la chiave di caricamento, con una copia sicura | Prima del primo caricamento |
| 9 | Confermare età, questionari e testi della scheda | Fase 8 |
| 10 | Premere "pubblica" | Alla fine |

Documenti, testi, immagini e risposte ai questionari li prepara l'assistente.

## 2. Account sviluppatore

### Il rischio di chiusura

Google [chiude gli account inattivi](https://support.google.com/googleplay/android-developer/answer/11605267). Rientra tra questi chi ha creato l'account da più di un anno e **non ha mai inviato un'app in revisione**. È il caso del maintainer.

- Google avvisa via email, con promemoria 60, 30 e 7 giorni prima.
- La quota pagata non viene rimborsata.
- Chi viene chiuso [può aprire un nuovo account](https://support.google.com/googleplay/android-developer/answer/9899234?hl=en).

C'è un secondo motivo possibile di blocco: gli account creati prima di settembre 2023 dovevano [verificare l'identità](https://support.google.com/googleplay/android-developer/answer/14177239?hl=en) entro una scadenza assegnata a ciascuno. Data e stato si vedono nei dettagli dell'account.

### I casi possibili

| Caso | Cosa fare | Prova chiusa con 12 tester |
| --- | --- | --- |
| **A. Attivo, senza avvisi** | Verificare contatti e identità | Non obbligatoria |
| **B. Attivo, con avviso di chiusura** | Verificare i contatti e caricare un'app entro la data indicata | Non obbligatoria, se si salva |
| **C. Chiuso** | Aprire un nuovo account, quando il gioco è vicino alla prova | **Obbligatoria** per un account personale |

**Come tenere aperto l'account.** Google chiede due cose: contatti verificati e un'app creata con un file caricato. La pagina cita le prove interne come modo per caricare senza pubblicare, ma non dice con chiarezza se bastano. Nel caso B conviene chiederlo all'assistenza di Google prima della scadenza. Caricare qualcosa richiede comunque un'app da caricare: se la data è vicina, si può anticipare lo scheletro della fase 1, su richiesta del maintainer.

### Regole per ogni account

- **Account nuovo:** [25 dollari una sola volta](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en), 18 anni compiuti, documento e carta a proprio nome (non prepagata) e verifica di un telefono Android.
- **Cosa vedono tutti:** per un account personale sono pubblici [nome sviluppatore, nome legale, paese ed email](https://support.google.com/googleplay/android-developer/answer/13628312?hl=en). L'indirizzo completo si mostra a chi guadagna con le app; in alcune regioni possono comparire anche telefono o indirizzo.
- **Commerciante o no:** la [dichiarazione](https://support.google.com/googleplay/android-developer/answer/17594752?hl=en) è obbligatoria subito per gli account nuovi, ed entro il 1° febbraio 2027 per quelli esistenti. Un hobby personale gratuito di solito non è attività commerciale, ma Google lascia la valutazione al titolare. Un commerciante deve mostrare telefono e indirizzo.

## 3. Prove prima della pubblicazione

**In tutti i casi si fa una prova con volontari**, come vuole il maintainer. Serve a trovare problemi su telefoni diversi e a capire se il gioco è troppo difficile. Con un account ancora attivo numero di persone e durata sono liberi.

**Solo per gli account personali creati dopo il 13 novembre 2023** la prova ha regole precise ([Google](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)):

1. **Prova interna**, facoltativa: pochi tester fidati, disponibile quasi subito.
2. **Prova chiusa**, obbligatoria: almeno **12 tester iscritti per 14 giorni consecutivi**. Chi esce prima non conta.
3. **Richiesta di pubblicazione**: domande sulla prova, sul gioco e sulle correzioni fatte. La risposta arriva di solito entro 7 giorni.

In questo caso i tester devono giocare davvero: con poca attività Google può chiedere di prolungare la prova. Conviene sempre raccogliere i pareri in un modulo e annotare le correzioni.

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
4. finale ucronico presentato chiaramente come immaginario.

**Nomi e simboli.** Google vieta di [far credere a un legame con enti pubblici](https://support.google.com/googleplay/android-developer/answer/9888374), per esempio con stemmi nazionali. Nella scheda niente CIA, KGB, Langley, stemmi o bandiere in primo piano. Dentro il gioco si può nominare il contesto storico, senza riprodurre sigilli ufficiali.

## 8. Materiali per la scheda

| Materiale | Requisito | Note |
| --- | --- | --- |
| Titolo | [Massimo 30 caratteri](https://support.google.com/googleplay/android-developer/answer/9898842?hl=en), niente prezzi, classifiche o maiuscole inutili | "Zero Agent" ne usa 10 |
| Descrizioni | Chiare e vere, senza parole chiave ripetute | Italiano e inglese; niente "Impossible Mission" |
| Icona | [512×512 px](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en), PNG a 32 bit, massimo 1024 KB | Da rifare come disegno originale |
| Immagine in evidenza | 1024×500 px, JPEG o PNG senza trasparenza | Elementi importanti al centro |
| Schermate telefono | Da 2 a 8; per essere consigliati ai giocatori, almeno 3 in 16:9 da 1920×1080 | Schermate vere del gioco, non bozze |
| Schermate pieghevoli | Da 3 a 8, con almeno una 1:1, una 4:3 o 3:4 e una 16:10 o 10:16 | Google le [rende obbligatorie da aprile 2027](https://developer.android.com/blog/posts/google-play-adaptive-quality-standards) per le app nuove; da confermare per i giochi |
| Schermate tablet | Almeno 4, da 1080 px in su | |
| Video | Facoltativo, su YouTube | |

## 9. GPLv3 e Play Store

**Si può fare.** I motivi:

- **Il titolare del codice è il maintainer.** La GPL è una licenza che lui dà agli altri e [non limita lui](https://www.gnu.org/licenses/gpl-faq.html): può pubblicare il gioco dove vuole.
- **Le librerie previste** (Kotlin, Jetpack) hanno licenza Apache 2.0, compatibile con la GPLv3.
- **Il codice sorgente** di ogni versione pubblicata resta disponibile su GitHub, con il suo tag. La scheda e la schermata Informazioni lo indicano.

I punti a cui stare attenti:

| Caso | Cosa fare |
| --- | --- |
| Codice, disegni o suoni di altri sotto GPL | Il maintainer non ne è più l'unico titolare e deve rispettare la GPL anche lui. Prima di accettare contributi va scelta una regola. **Proposta:** chi contribuisce accetta per iscritto la pubblicazione sugli store |
| Librerie proprietarie, come i servizi di Google Play Games | Non aggiungerle: possono essere incompatibili con la GPLv3 |
| Copie del gioco | La GPL permette a chiunque di ripubblicarlo, anche a pagamento, rispettando la licenza. Nome e icona si possono tenere distinti dal codice |

## 10. Il nome "Zero Agent"

Controlli del 23 dicembre 2026:

| Dove | Risultato |
| --- | --- |
| Steam | Nei primi 50 risultati su 78 nessun titolo identico; i più vicini sono *Zero State Agent* e *Zero Agency* |
| Ricerca web | Nessun gioco identico; esistono *Agent Zero!* su App Store e *Agent Zero*, anche per Android |
| Google Play | **Non verificato**: il sito non è raggiungibile dall'ambiente di lavoro |
| Registri dei marchi (EUIPO, UIBM, USPTO) | **Non verificati** |

Il nome è utilizzabile per quanto visto finora, ma *Agent Zero* è vicino e può confondere nelle ricerche. Se il controllo su Google Play va male, restano *Zero Agent: Bunker 06* e *Zero Agent: Vault*.

## 11. Ordine consigliato

1. **Adesso:** controllo dell'account e del nome, punti 1-3 e 6 della tabella iniziale.
2. **Fase 5, partita intera giocabile:** prova interna con i primi volontari.
3. **Fase 6, MVP completo:** informativa, moduli, scheda e prova chiusa. Se l'account è nuovo, almeno 12 tester per 14 giorni.
4. **Fase 8:** correzioni, richiesta di pubblicazione, uscita.

La prova può partire già con l'MVP: non serve aspettare il gioco completo.
