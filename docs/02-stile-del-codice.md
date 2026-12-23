# Stile del codice

Il maintainer chiede due cose insieme: **codice semplice e pulito** e **un gioco che gira bene**, perché è un action. Le regole sono quelle dei progetti Rebirth, adattate a un gioco Android scritto da zero.

## 1. Principi

- **Si fa sempre la cosa più semplice**, a meno di vantaggi evidenti di una soluzione più complessa.
- **Leggibile prima che furbo**: una soluzione semplice e un po' più lunga è meglio di una compatta e difficile da capire.
- **Poche astrazioni**: niente interfacce, classi base o livelli intermedi finché non c'è un secondo caso reale.
- **Niente boilerplate**: prima la libreria standard e Jetpack, poi una libreria collaudata; codice a mano solo se serve davvero.
- **Versioni nel version catalog** (`gradle/libs.versions.toml`), ognuna con una riga sul perché.
- **Nessun framework di dependency injection**: gli oggetti si creano e si passano a mano.
- **Funzioni brevi con nomi che dicono cosa fanno**; nomi per esteso, senza abbreviazioni.
- **File piccoli**: quando un file cresce troppo, si propone un refactor prima di aggiungere altro.
- **`:core` non conosce Android**: niente Compose, niente file system, niente orologio di sistema.

## 2. Regole per il ciclo di gioco

- **Prima semplice, poi misurato.** Si ottimizza solo dove una misura sul telefono dice che serve, e il motivo si scrive in un commento.
- Nel disegno non si creano oggetti a ogni fotogramma: immagini, percorsi, pennelli e testi si preparano una volta.
- Nella logica sono ammessi pochi oggetti piccoli e immutabili, perché rendono il codice più chiaro. Si cambia solo se le misure mostrano scatti.
- La logica avanza a passi di tempo fissi e non dipende dalla velocità dello schermo.
- Il caso usa sempre un generatore con seed, passato come parametro: stesso seed, stessa partita.

## 3. Commenti

Pochi, solo dove servono. Un commento spiega un **perché** oppure segnala un caso limite.

| Da evitare | Da preferire |
| --- | --- |
| Sposta il robot | Nessun commento: il nome `moveRobot` basta |
| Aggiunge 4 pixel | Tolleranza sul bordo: con il touch il salto preciso è troppo difficile |

## 4. Test

- Nomi leggibili che descrivono il comportamento, un comportamento per test.
- `:core` si prova sulla JVM, senza emulatore.
- Ogni stanza del gioco passa il controllo di risolvibilità in un test automatico.

## 5. Revisione

1. Un principiante capirebbe cosa fa leggendo i nomi?
2. C'è un'astrazione che si può togliere?
3. C'è un test per ogni caso limite?
4. Il disegno crea oggetti a ogni fotogramma?
5. Se c'è un'ottimizzazione, c'è la misura che la giustifica?
