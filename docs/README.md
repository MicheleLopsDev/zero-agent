# Documentazione di Zero Agent

Per sapere a che punto siamo: **[Stato del progetto](00-stato.md)**.

Ogni aspetto del progetto ha il suo documento. Leggere nell'ordine:

1. [Decisioni](01-decisioni.md): scelte prese e scelte aperte.
2. [Stile del codice](02-stile-del-codice.md): codice semplice, poche astrazioni, pochi commenti.
3. [Licenze e marchi](03-licenze-e-marchi.md): cosa è libero, cosa no, regole per Google Play.
4. [Il vecchio gioco e il nuovo](04-vecchio-e-nuovo-gioco.md): come funzionava Impossible Mission, cosa si riprende e cosa cambia.
5. [Studio di fattibilità](05-studio-di-fattibilita.md): si può fare, con quali rischi e a quali condizioni.
6. [Ambientazione e missione](06-ambientazione-e-missione.md): contesto storico verificato, schermate iniziali, i due agenti.
7. [Gameplay, abilità e gadget](07-gameplay-e-gadget.md): regole, movimenti, strumenti.
8. [Stanze, mappa e robot](08-stanze-mappa-e-robot.md): bunker, contenuti e percorso casuali, terminali, controllo di risolvibilità.
9. [Grafica, interfaccia e audio](09-grafica-interfaccia-e-audio.md): stile, icona, comandi, caricamento.
10. [Architettura](10-architettura.md): moduli, versioni, ciclo di gioco, dati, verifica.
11. [MVP e piano](11-mvp-e-piano.md): cosa entra nella prima versione giocabile e in che ordine.
12. [Pubblicazione sul Play Store](12-pubblicazione-play-store.md): requisiti di Google, prove obbligatorie, privacy, firma, scheda e cosa deve fare il maintainer.
13. [Stanze dell'MVP](13-stanze-dell-mvp.md): le piante delle sei stanze e della stanza finale, con i controlli fatti.
14. [Abilità e poteri](14-abilita-e-strumenti.md): movimenti, poteri, energia, comandi e combinazioni.
15. [Livelli e progressione](15-livelli-e-progressione.md): i 4 livelli, i due agenti, difficoltà e salvataggi.
16. [Fatti e immagini](16-fatti-e-immagini.md): vero e inventato, immagini d'epoca e uso della sigla CIA.
17. [Il cifrario](17-cifrario.md): come si trovano e si uniscono i 12 frammenti.
18. [Bilanciamento](18-bilanciamento.md): tempi, penalità, contenuto dei mobili e durata delle partite.
19. [Sessione 1](19-sessione-1-scheletro.md): scheletro del progetto e prima stanza sul telefono, prima del codice.
20. [Prototipo](20-prototipo.md): cosa si può giocare adesso, comandi, cosa manca e cosa provare.
21. [Versione PC e itch.io](21-versione-pc-e-itch.md): alternative, prova fatta, pacchetti e requisiti per pubblicare.
22. [Stanze del livello 2](22-stanze-del-livello-2.md): piante, sentinelle, Scanner e passaggio dal primo livello.
23. [Stanze del livello 3](23-stanze-del-livello-3.md): piante, robot con il raggio, Esca e difficoltà.
24. [Stanze del livello 4](24-stanze-del-livello-4.md): piante e Passe-partout.
25. [Decisioni da rivedere](25-decisioni-da-rivedere.md): scelte prese in autonomia, da confermare.
26. [Suoni e musica](26-suoni-e-musica.md): brani, effetti, da dove vengono e come si suonano.
27. [La storia nel gioco](27-storia-nel-gioco.md): quando si legge, come è fatta una pagina e perché i testi non sono qui.
28. [Robot elettrificati e trappole elettriche](28-elettricita.md): regole, posizioni, scossa e bilanciamento.
29. [Il percorso finale](29-percorso-finale.md): come si chiude il livello 4, con le piante dei due agenti.
30. [Versione candidata all'uscita](30-uscita.md): versione definitiva e di prova, chiave di firma, che cosa manca per pubblicare.
31. [Robot, pedane e batteria](31-robot-e-pedane.md): le correzioni dopo la prima prova della versione candidata.
32. [Correzioni dopo la rc5](32-correzioni-dopo-la-rc5.md): aggrapparsi con tutti e due gli agenti, tempi più stretti.
33. [Correzioni dopo la rc6](33-correzioni-dopo-la-rc6.md): livelli e record separati per agente, crediti.
34. [Schermata iniziale](34-schermata-iniziale.md): scelta dell'agente, livelli e dossier che si aprono giocando.
35. [Versione browser](35-versione-browser.md): prova fatta, peso, che cosa cambia nel progetto e passi per itch.io.
36. [Intro all'avvio](36-intro-all-avvio.md): scene animate prima del menu, durata, quando compare e come si salta.

## Da dove vengono i contenuti

La base è il [Documento di Analisi e Fattibilità](../doc/Zero%20Agent%20-%20Documento%20di%20Analisi%20e%20Fattibilità.md) del maintainer, da cui sono stati tolti i riferimenti alla trama. Tutto il resto è riportato qui:

| Sezione del documento base | Dove si trova ora |
| --- | --- |
| 1. Contesto e obiettivo | [05](05-studio-di-fattibilita.md) |
| 2. Analisi legale e Google Play | [03](03-licenze-e-marchi.md) |
| 3. Trama e schermate fisse | [06](06-ambientazione-e-missione.md) |
| 4. Gameplay, abilità, upgrade | [07](07-gameplay-e-gadget.md) |
| 5. Terminali mappa e console inferiore | [08](08-stanze-mappa-e-robot.md) |
| 6. Ambientazione, stile, icona, interfaccia | [09](09-grafica-interfaccia-e-audio.md) |
| 7. Schermata di caricamento C64 | [09](09-grafica-interfaccia-e-audio.md) |
| 8. Nuovi gadget | [07](07-gameplay-e-gadget.md) |
| 9. Fattibilità tecnica | [05](05-studio-di-fattibilita.md) |
| 10. Architettura a moduli | [10](10-architettura.md) |
| 11. MVP e prossimi passi | [11](11-mvp-e-piano.md) |

Nei documenti, **"Documento base"** indica ciò che ha scritto il maintainer. **"Proposta"** indica un'idea dell'assistente non ancora approvata.

## Flusso di lavoro

Lo stesso dei progetti Rebirth:

- **Niente anticipazioni:** trama completa e finali non si scrivono né nei documenti né nei messaggi dei commit.
- Prima i documenti di analisi, poi il codice. Il codice parte solo quando il maintainer lo chiede.
- Un documento separato per ogni aspetto del progetto, numerato (`NN-nome.md`).
- [Stato del progetto](00-stato.md) aggiornato a ogni passo.
- [Decisioni](01-decisioni.md): ogni scelta con data e motivo, le più recenti in cima. Una scelta superata resta, segnata come superata.
- Quando ci sono più modi di fare una cosa importante, l'assistente propone poche opzioni con quella consigliata; sceglie il maintainer.
- Prima di ogni sessione di sviluppo si scrive un documento di sessione con classi, risorse, casi limite e test.
- Le sessioni si dividono in blocchi brevi, ognuno con un obiettivo e un punto di controllo.
- Documenti e codice vanno direttamente sul ramo `main`, senza pull request: il maintainer lavora da solo. Prima di pubblicare l'assistente riprende le modifiche del maintainer, e pubblica solo codice che si compila e con i test superati.
- Il ramo `experimental` è lo spazio per le prove e per le modifiche personali del maintainer. L'assistente ci lavora, o ne riporta qualcosa su `main`, solo se il maintainer lo chiede.
- Pubblicazioni e release solo con l'ok scritto del maintainer.
- Un passo è "fatto" solo dopo la prova sul telefono del maintainer.
