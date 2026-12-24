# Gameplay, abilità e gadget

*Scritto il 23 dicembre 2026.*

## 1. Filosofia

Zero Agent è un **action-puzzle con elementi roguelite**: percorso, contenuti e strumenti cambiano a ogni partita, senza morte definitiva. Il gioco è **completamente non violento**. L'Agente Zero incontra robot di pattuglia e una [rivale americana](06-ambientazione-e-missione.md#7-i-due-agenti), l'**Agente X**.

Il ciclo di gioco: scegliere una stanza, studiarla, raggiungere mobili e terminali evitando i robot, cercare, uscire, ricomporre il cifrario.

## 2. Tempo, catture e sconfitta

Il documento base prevede un limite di tempo globale e la sconfitta a tempo scaduto o con l'agente neutralizzato, senza dire quando questo accade.

**Deciso il 23 dicembre 2026:** si perde solo a tempo scaduto. Il gioco è diviso in [4 livelli](15-livelli-e-progressione.md) da circa 20 minuti. I valori precisi sono di partenza, da provare giocando:

| Regola | Valore di partenza |
| --- | --- |
| Durata di un livello | 20 minuti, che trovando oggetti arrivano al massimo a 25 |
| Contatto con un robot o un raggio | Si riparte dall'ingresso della stanza e si perde 1 minuto |
| Caduta nel vuoto | Come sopra |
| Sconfitta | Solo a tempo scaduto |
| Frammenti e ricerche già fatte | Restano dopo una cattura |
| Punteggio | Tempo rimasto più frammenti trovati |

Tutti i valori, con i calcoli, sono in [Bilanciamento](18-bilanciamento.md).

## 3. Il cifrario

Il documento base parla di frammenti da combinare, ma non ne definisce le regole. Il mock mostra 36 cifrari e più di 5 ore, come nel gioco del 1984.

**Deciso il 23 dicembre 2026:** 12 frammenti. **Proposta:** 3 per ognuna delle 4 parti del cifrario. Ogni frammento appartiene a una sola parte, quindi non esistono combinazioni ingannevoli. Come si trovano e si uniscono è in [Il cifrario](17-cifrario.md).

## 4. Abilità del documento base

**Movimento e infiltrazione**

| Abilità | Cosa fa |
| --- | --- |
| Accovacciata / Basso profilo (*Low Profile*) | Riduce l'esposizione dietro mobili e ripari |
| Aggrapparsi al bordo (*Ledge Grab*) | Recupero automatico o assistito sui bordi, per ridurre la frustrazione del touch |
| Capriola con slancio (*Evade Roll*) | Schiva rapida di raggi e archi, con un breve tempo di ricarica |
| Discesa controllata nei condotti (*Vent Drop*) | Accesso rapido ai piani inferiori, alle spalle delle pattuglie |

**Tattica e spionaggio**

| Abilità | Cosa fa |
| --- | --- |
| Distrattore audio | Devia per un po' l'orientamento dei robot |
| Sintonizzazione / Ritmo (*Sync Scan*) | Da fermi, mostra i tempi di sensori e campi |
| Memoria di settore (*Blueprint Peek*) | Schema rapido dei mobili già ispezionati e delle uscite |
| Riprogrammazione temporanea (*Override*) | Inverte o blocca per un momento una pattuglia, alle spalle |

## 5. Upgrade e gadget del documento base

**Upgrade sbloccabili dai terminali USA**

| Upgrade | Dove si sblocca | Cosa fa |
| --- | --- | --- |
| Invisibilità parziale statica | Terminali di ricerca avanzata | L'agente è traslucido e non rilevabile finché resta completamente fermo; si disattiva al movimento o alla ricerca; consuma batteria |
| Pistola a impulso EMP | Terminali di sicurezza o armamento sperimentale | Non violenta: blocca per un po' laser, telecamere e meccanismi, senza effetti fisici sull'Agente X |

**Nuovi gadget**

1. Impulso EMP tascabile (*snooze* evoluto)
2. Scanner termico / radar di settore
3. Decoy acustico / ologramma
4. Grimaldello criptografico (*Override*)
5. Rampino / stabilizzatore di caduta
6. Schermo ottico (mascheramento breve)

## 6. Doppioni e riduzione

In tutto sono 16 voci: 4 movimenti, 4 abilità tattiche, 2 upgrade e 6 gadget. Molte fanno quasi la stessa cosa.

**Deciso il 23 dicembre 2026:** 5 strumenti, più i movimenti di base.

| Strumento | Unisce | Quando |
| --- | --- | --- |
| **EMP** | Pistola EMP, impulso EMP tascabile | MVP |
| **Scanner** | Scanner termico, *Sync Scan*, *Blueprint Peek* | Livello 2 |
| **Esca** (*Decoy*) | Distrattore audio, decoy acustico / ologramma | Livello 3 |
| **Passe-partout** | Grimaldello criptografico | Livello 4 |
| **Schermo ottico** | Invisibilità statica, schermo ottico | Dotazione personale del secondo agente |

I movimenti sono ancora una proposta:

| Movimento | Proposta |
| --- | --- |
| Capriola | È il salto dell'agente, senza un pulsante in più |
| Aggrapparsi al bordo | **Deciso:** tutti e due gli agenti, saltando; si può restare sospeso e arrampicarsi |
| Accovacciata, discesa nei condotti | Dopo l'MVP |
| Rampino / stabilizzatore di caduta | È un [bonus](14-abilita-e-strumenti.md#4-i-poteri) che salva da una caduta nel vuoto. Non serve a spostarsi, quindi le stanze non cambiano |

**Deciso il 23 dicembre 2026:** Zero ha da subito la **pistola EMP**, che spegne i robot e non ha effetto sulle persone. Scanner, Esca e Passe-partout sono diventati **bonus comuni**, insieme a Scudo, Rampino e Disturbo radio: si trovano e si usano una volta, con il terzo tasto o da soli. Effetti, energia, comandi e combinazioni sono in [Abilità e poteri](14-abilita-e-strumenti.md).
