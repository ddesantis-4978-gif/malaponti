# Modulo 6: Problemi Classici della Concorrenza

## Indice
1. [Introduzione ai Problemi Classici](#introduzione-ai-problemi-classici)
2. [Produttore-Consumatore](#produttore-consumatore)
3. [I Filosofi a Cena](#i-filosofi-a-cena)
4. [Lettori-Scrittori](#lettori-scrittori)
5. [Il Barbiere Addormentato](#il-barbiere-addormentato)
6. [Pattern di Soluzione Comuni](#pattern-di-soluzione-comuni)
7. [FAQ e Misconceptions](#faq-e-misconceptions)
8. [Checklist di Comprensione](#checklist-di-comprensione)

---

## Introduzione ai Problemi Classici

I problemi classici della concorrenza sono scenari-tipo che illustrano le sfide
fondamentali della programmazione multithread. Capirli ti prepara ad affrontare
situazioni simili nel mondo reale.

```
┌─────────────────────────────────────────────────────────────────────┐
│                    I 4 PROBLEMI CLASSICI                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ┌─────────────────┐    ┌─────────────────┐                       │
│   │   PRODUTTORE    │    │    FILOSOFI     │                       │
│   │   CONSUMATORE   │    │    A CENA       │                       │
│   │                 │    │                 │                       │
│   │  🏭 ──▶ 📦 ──▶ 🛒│    │    🍝 🥢 🤔     │                       │
│   │                 │    │                 │                       │
│   │  Buffer limitato│    │  Risorse        │                       │
│   │  Sincronizzare  │    │  condivise      │                       │
│   │  prod/cons      │    │  Deadlock!      │                       │
│   └─────────────────┘    └─────────────────┘                       │
│                                                                     │
│   ┌─────────────────┐    ┌─────────────────┐                       │
│   │    LETTORI      │    │    BARBIERE     │                       │
│   │    SCRITTORI    │    │  ADDORMENTATO   │                       │
│   │                 │    │                 │                       │
│   │  📖 📖 📖 vs ✏️  │    │    💈 😴 💇     │                       │
│   │                 │    │                 │                       │
│   │  Letture        │    │  Wait/Notify    │                       │
│   │  concorrenti,   │    │  Clienti in     │                       │
│   │  scritture      │    │  coda           │                       │
│   │  esclusive      │    │                 │                       │
│   └─────────────────┘    └─────────────────┘                       │
│                                                                     │
│   Ogni problema insegna tecniche diverse:                          │
│   - Sincronizzazione                                               │
│   - Prevenzione deadlock                                           │
│   - Gestione risorse                                               │
│   - Comunicazione tra thread                                       │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Produttore-Consumatore

### Il Problema

```
┌─────────────────────────────────────────────────────────────────────┐
│               PRODUTTORE - CONSUMATORE                              │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   SCENARIO:                                                        │
│   - Uno o più Produttori generano dati                             │
│   - Uno o più Consumatori elaborano dati                           │
│   - Un Buffer condiviso di capacità LIMITATA                       │
│                                                                     │
│   ┌──────────┐        ┌─────────────┐        ┌──────────┐          │
│   │PRODUTTORE│───────▶│   BUFFER    │───────▶│CONSUMATORE│          │
│   │   🏭     │        │  [_][_][_]  │        │    🛒     │          │
│   └──────────┘        │  max = 3    │        └──────────┘          │
│                       └─────────────┘                              │
│                                                                     │
│   PROBLEMI DA GESTIRE:                                             │
│                                                                     │
│   1. Buffer PIENO: il produttore deve aspettare                    │
│      ┌─────────────────────────────────┐                           │
│      │  [A][B][C]  ← PIENO!           │                           │
│      │      │                          │                           │
│      │      └── Produttore blocca     │                           │
│      └─────────────────────────────────┘                           │
│                                                                     │
│   2. Buffer VUOTO: il consumatore deve aspettare                   │
│      ┌─────────────────────────────────┐                           │
│      │  [_][_][_]  ← VUOTO!           │                           │
│      │      │                          │                           │
│      │      └── Consumatore blocca    │                           │
│      └─────────────────────────────────┘                           │
│                                                                     │
│   3. Accesso CONCORRENTE: race condition!                          │
│      Due thread che modificano il buffer insieme                   │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Soluzione 1: wait/notify

```
┌─────────────────────────────────────────────────────────────────────┐
│              SOLUZIONE CON wait() / notify()                        │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   PRODUTTORE:                          CONSUMATORE:                │
│   ┌─────────────────────────┐         ┌─────────────────────────┐  │
│   │ synchronized(buffer) {  │         │ synchronized(buffer) {  │  │
│   │   while (buffer.isFull())│         │   while (buffer.isEmpty())│ │
│   │     buffer.wait();      │         │     buffer.wait();      │  │
│   │                         │         │                         │  │
│   │   buffer.add(item);     │         │   item = buffer.remove();│ │
│   │   buffer.notifyAll();   │         │   buffer.notifyAll();   │  │
│   │ }                       │         │ }                       │  │
│   └─────────────────────────┘         └─────────────────────────┘  │
│                                                                     │
│   FLUSSO:                                                          │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Produttore              Buffer              Consumatore   │  │
│   │       │                    [_]                     │        │  │
│   │       │                                            │        │  │
│   │       │──── add(A) ───────▶[A]                     │        │  │
│   │       │                     │                      │        │  │
│   │       │                     │◀──── remove() ───────│        │  │
│   │       │                    [_]                     │        │  │
│   │       │                                    got A ──│        │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   ATTENZIONE al "spurious wakeup":                                 │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   SBAGLIATO ❌              CORRETTO ✓                      │  │
│   │   if (buffer.isFull())      while (buffer.isFull())         │  │
│   │     wait();                   wait();                       │  │
│   │                                                             │  │
│   │   Perché while? Il thread può svegliarsi                    │  │
│   │   anche se la condizione non è vera!                        │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Soluzione 2: BlockingQueue (CONSIGLIATA)

```
┌─────────────────────────────────────────────────────────────────────┐
│              SOLUZIONE CON BlockingQueue                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   BlockingQueue gestisce AUTOMATICAMENTE:                          │
│   - Sincronizzazione                                               │
│   - Blocco quando piena/vuota                                      │
│   - Thread safety                                                  │
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   BlockingQueue<Item> queue = new ArrayBlockingQueue<>(10); │  │
│   │                                                             │  │
│   │   // Produttore                   // Consumatore            │  │
│   │   queue.put(item);                Item i = queue.take();    │  │
│   │   // Blocca se piena              // Blocca se vuota        │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   TIPI DI BlockingQueue:                                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   ArrayBlockingQueue    Capacità fissa, FIFO                │  │
│   │   ├── new ArrayBlockingQueue<>(100)                         │  │
│   │                                                             │  │
│   │   LinkedBlockingQueue   Capacità opzionale, FIFO            │  │
│   │   ├── new LinkedBlockingQueue<>()       // unbounded        │  │
│   │   ├── new LinkedBlockingQueue<>(100)    // bounded          │  │
│   │                                                             │  │
│   │   PriorityBlockingQueue Con priorità (no FIFO)              │  │
│   │   ├── new PriorityBlockingQueue<>()                         │  │
│   │                                                             │  │
│   │   SynchronousQueue      Capacità 0! Handoff diretto         │  │
│   │   ├── put() blocca finché qualcuno non chiama take()       │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   OPERAZIONI:                                                      │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   BLOCCA             NON BLOCCA           CON TIMEOUT       │  │
│   │   put(e)             offer(e)→bool        offer(e,t,unit)   │  │
│   │   take()             poll()→E|null        poll(t,unit)      │  │
│   │                                                             │  │
│   │   put/take: aspettano indefinitamente                       │  │
│   │   offer/poll: ritornano subito (null/false)                │  │
│   │   con timeout: aspettano al massimo t                       │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Analogia: Il Nastro Trasportatore

```
┌─────────────────────────────────────────────────────────────────────┐
│        ANALOGIA: FABBRICA CON NASTRO TRASPORTATORE                  │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ┌──────────────────────────────────────────────────────────────┐ │
│   │                                                              │ │
│   │   🏭                    NASTRO                       🛒      │ │
│   │ FABBRICA         ═══════════════════           MAGAZZINO    │ │
│   │                  │📦│📦│📦│📦│📦│                           │ │
│   │   produce        ─────────────────▶           consuma       │ │
│   │   scatole                                     scatole       │ │
│   │                                                              │ │
│   └──────────────────────────────────────────────────────────────┘ │
│                                                                     │
│   NASTRO PIENO:                                                    │
│   La fabbrica deve FERMARSI finché il magazzino                   │
│   non toglie qualche scatola                                       │
│                                                                     │
│   NASTRO VUOTO:                                                    │
│   Il magazzino deve ASPETTARE finché la fabbrica                  │
│   non mette nuove scatole                                          │
│                                                                     │
│   Il nastro = BlockingQueue                                        │
│   La fabbrica = Produttore                                         │
│   Il magazzino = Consumatore                                       │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## I Filosofi a Cena

### Il Problema

```
┌─────────────────────────────────────────────────────────────────────┐
│                   I FILOSOFI A CENA                                 │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   5 filosofi seduti a un tavolo rotondo.                           │
│   5 bacchette (una tra ogni coppia di filosofi).                   │
│   Per mangiare servono 2 bacchette.                                │
│                                                                     │
│                         [F0]                                       │
│                       🤔  │                                        │
│                      /    │    \                                   │
│                   🥢      │      🥢                                │
│                  /        │        \                               │
│               [F4]────────┼────────[F1]                            │
│                🤔    🥢   │   🥢    🤔                             │
│                 \         │         /                              │
│                  \      🍝       /                                 │
│                   🥢     │     🥢                                  │
│                    \     │     /                                   │
│                    [F3]──┴──[F2]                                   │
│                      🤔  🥢  🤔                                    │
│                                                                     │
│   CICLO DI VITA DEL FILOSOFO:                                      │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   while (true) {                                            │  │
│   │       pensa();              // 🤔                           │  │
│   │       prendi_bacchetta_sx(); // 🥢←                         │  │
│   │       prendi_bacchetta_dx(); // 🥢←                         │  │
│   │       mangia();             // 🍝                           │  │
│   │       posa_bacchetta_dx();  // →🥢                          │  │
│   │       posa_bacchetta_sx();  // →🥢                          │  │
│   │   }                                                         │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   IL PROBLEMA: DEADLOCK!                                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Se tutti i filosofi prendono la bacchetta sinistra        │  │
│   │   contemporaneamente...                                      │  │
│   │                                                             │  │
│   │   F0 ha 🥢sx, aspetta 🥢dx (che ha F1)                      │  │
│   │   F1 ha 🥢sx, aspetta 🥢dx (che ha F2)                      │  │
│   │   F2 ha 🥢sx, aspetta 🥢dx (che ha F3)                      │  │
│   │   F3 ha 🥢sx, aspetta 🥢dx (che ha F4)                      │  │
│   │   F4 ha 🥢sx, aspetta 🥢dx (che ha F0)                      │  │
│   │                                                             │  │
│   │   CICLO! Nessuno può procedere = DEADLOCK                   │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Condizioni per il Deadlock

```
┌─────────────────────────────────────────────────────────────────────┐
│              4 CONDIZIONI DEL DEADLOCK                              │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   Per avere deadlock TUTTE E 4 devono essere vere:                 │
│                                                                     │
│   1. MUTUA ESCLUSIONE                                              │
│      Una risorsa può essere usata da un solo thread alla volta     │
│      → Una bacchetta può essere tenuta da un solo filosofo         │
│                                                                     │
│   2. HOLD AND WAIT                                                 │
│      Un thread tiene risorse mentre aspetta altre                  │
│      → Filosofo tiene sx mentre aspetta dx                         │
│                                                                     │
│   3. NO PREEMPTION                                                 │
│      Le risorse non possono essere tolte forzatamente              │
│      → Non puoi strappare la bacchetta dalle mani di un filosofo   │
│                                                                     │
│   4. ATTESA CIRCOLARE                                              │
│      Esiste un ciclo di attese                                     │
│      → F0 aspetta F1 aspetta F2 aspetta... F0                      │
│                                                                     │
│   SOLUZIONI = Elimina almeno UNA condizione                        │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Soluzioni

```
┌─────────────────────────────────────────────────────────────────────┐
│                    SOLUZIONI AL DEADLOCK                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   SOLUZIONE 1: Ordinamento delle Risorse                           │
│   (Elimina attesa circolare)                                       │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Numera le bacchette: 0, 1, 2, 3, 4                        │  │
│   │   Regola: prendi sempre quella con numero MINORE prima      │  │
│   │                                                             │  │
│   │   F0: prende 0, poi 4  (min(0,4)=0)                        │  │
│   │   F1: prende 0, poi 1  (min(0,1)=0)                        │  │
│   │   F2: prende 1, poi 2                                       │  │
│   │   F3: prende 2, poi 3                                       │  │
│   │   F4: prende 3, poi 4                                       │  │
│   │                                                             │  │
│   │   F0 e F1 competono per bacchetta 0                         │  │
│   │   → Solo UNO la ottiene → l'altro aspetta                   │  │
│   │   → Chi aspetta NON tiene nessuna risorsa                   │  │
│   │   → NO hold-and-wait → NO deadlock!                         │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   SOLUZIONE 2: Prendi Entrambe o Nessuna                           │
│   (Elimina hold-and-wait)                                          │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Usa un lock globale per prendere entrambe atomicamente:   │  │
│   │                                                             │  │
│   │   synchronized(tavolo) {                                    │  │
│   │       while (!entrambeDisponibili(sx, dx))                  │  │
│   │           tavolo.wait();                                    │  │
│   │       prendi(sx);                                           │  │
│   │       prendi(dx);                                           │  │
│   │   }                                                         │  │
│   │                                                             │  │
│   │   SVANTAGGIO: Riduce la concorrenza                         │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   SOLUZIONE 3: tryLock con Timeout                                 │
│   (Elimina hold-and-wait via retry)                                │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   while (true) {                                            │  │
│   │       if (sx.tryLock()) {                                   │  │
│   │           try {                                             │  │
│   │               if (dx.tryLock(100, MILLISECONDS)) {          │  │
│   │                   try {                                     │  │
│   │                       mangia();                             │  │
│   │                       return;  // Successo!                 │  │
│   │                   } finally { dx.unlock(); }                │  │
│   │               }                                             │  │
│   │           } finally { sx.unlock(); }                        │  │
│   │       }                                                     │  │
│   │       // Riprova dopo un po'                                │  │
│   │       Thread.sleep(random());                               │  │
│   │   }                                                         │  │
│   │                                                             │  │
│   │   Se non ottieni entrambe, lascia tutto e riprova           │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   SOLUZIONE 4: Semaforo per Limitare i Commensali                  │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Semaphore posti = new Semaphore(4);  // Max 4 su 5        │  │
│   │                                                             │  │
│   │   posti.acquire();  // Entro al tavolo                      │  │
│   │   try {                                                     │  │
│   │       prendi_sx();                                          │  │
│   │       prendi_dx();                                          │  │
│   │       mangia();                                             │  │
│   │       posa_dx();                                            │  │
│   │       posa_sx();                                            │  │
│   │   } finally {                                               │  │
│   │       posti.release();  // Esco                             │  │
│   │   }                                                         │  │
│   │                                                             │  │
│   │   Con max 4 filosofi, almeno uno mangia sempre!             │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Lettori-Scrittori

### Il Problema

```
┌─────────────────────────────────────────────────────────────────────┐
│                    LETTORI - SCRITTORI                              │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   SCENARIO:                                                        │
│   - Molti Lettori vogliono leggere una risorsa                     │
│   - Pochi Scrittori vogliono modificarla                           │
│   - Le letture sono SICURE in parallelo                            │
│   - Le scritture DEVONO essere esclusive                           │
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   LETTURA CONCORRENTE OK:          SCRITTURA ESCLUSIVA:    │  │
│   │                                                             │  │
│   │   📖──┐                            ✏️ ────┐                 │  │
│   │   📖──┼───▶ [RISORSA]                    │                 │  │
│   │   📖──┘       ✓                    ────────┼───▶ [RISORSA]  │  │
│   │                                           │       ✓        │  │
│   │   Più lettori                      Solo UNO                │  │
│   │   contemporaneamente               alla volta              │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   REGOLE:                                                          │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   1. Più lettori possono leggere contemporaneamente         │  │
│   │   2. Solo uno scrittore alla volta                          │  │
│   │   3. Se c'è uno scrittore, nessun lettore                   │  │
│   │   4. Se ci sono lettori, nessuno scrittore                  │  │
│   │                                                             │  │
│   │   STATI POSSIBILI:                                          │  │
│   │   ┌───────────────────┬───────────────────────────────────┐│  │
│   │   │      Stato        │         Chi può entrare           ││  │
│   │   ├───────────────────┼───────────────────────────────────┤│  │
│   │   │ Nessuno           │ Lettori ✓  Scrittori ✓            ││  │
│   │   │ Solo Lettori      │ Lettori ✓  Scrittori ✗            ││  │
│   │   │ Solo 1 Scrittore  │ Lettori ✗  Scrittori ✗            ││  │
│   │   └───────────────────┴───────────────────────────────────┘│  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   PROBLEMA: STARVATION                                             │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Se arrivano sempre nuovi lettori, lo scrittore            │  │
│   │   potrebbe aspettare per sempre!                            │  │
│   │                                                             │  │
│   │   Tempo: ─────────────────────────────────────────▶         │  │
│   │                                                             │  │
│   │   L1 ════════════╗                                         │  │
│   │   L2     ════════════════╗                                 │  │
│   │   L3          ════════════════════╗                        │  │
│   │   W1      ✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗✗ aspetta...           │  │
│   │   L4               ═══════════════════════╗                │  │
│   │                                                             │  │
│   │   Lo scrittore W1 aspetta TROPPO!                          │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Soluzione con ReadWriteLock

```
┌─────────────────────────────────────────────────────────────────────┐
│              SOLUZIONE CON ReadWriteLock                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   Java fornisce ReadWriteLock per questo pattern:                  │
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   ReadWriteLock rwLock = new ReentrantReadWriteLock();      │  │
│   │   Lock readLock = rwLock.readLock();                        │  │
│   │   Lock writeLock = rwLock.writeLock();                      │  │
│   │                                                             │  │
│   │   // LETTORE                      // SCRITTORE              │  │
│   │   readLock.lock();                writeLock.lock();         │  │
│   │   try {                           try {                     │  │
│   │       return leggi();                 scrivi();             │  │
│   │   } finally {                     } finally {               │  │
│   │       readLock.unlock();              writeLock.unlock();   │  │
│   │   }                               }                         │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   COMPORTAMENTO:                                                   │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   readLock.lock():                                         │  │
│   │   - Concesso se: nessuno scrittore                         │  │
│   │   - Blocca se: c'è uno scrittore                           │  │
│   │   - Più readLock possono essere attivi                     │  │
│   │                                                             │  │
│   │   writeLock.lock():                                        │  │
│   │   - Concesso se: nessun lettore E nessun scrittore         │  │
│   │   - Blocca se: ci sono lettori O scrittori                 │  │
│   │   - Solo UN writeLock alla volta                           │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   ReentrantReadWriteLock con fairness=true:                        │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   // Previene starvation degli scrittori                    │  │
│   │   new ReentrantReadWriteLock(true);  // fair=true          │  │
│   │                                                             │  │
│   │   Con fairness:                                             │  │
│   │   - I thread vengono serviti in ordine di arrivo           │  │
│   │   - Lo scrittore non aspetta per sempre                    │  │
│   │   - Trade-off: throughput leggermente inferiore             │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Analogia: La Biblioteca

```
┌─────────────────────────────────────────────────────────────────────┐
│           ANALOGIA: BIBLIOTECA CON SALA CONSULTAZIONE               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ┌────────────────────────────────────────────────────────────┐   │
│   │                      SALA CONSULTAZIONE                    │   │
│   │                                                            │   │
│   │   📖  📖  📖                                               │   │
│   │  ────────────────                                          │   │
│   │   Lettori possono                                          │   │
│   │   consultare insieme                                       │   │
│   │                                                            │   │
│   │   ┌────────────────────────────────────────────────────┐  │   │
│   │   │              📚 LIBRO RARO 📚                      │  │   │
│   │   │                                                    │  │   │
│   │   │   Quando il RESTAURATORE (scrittore) lavora:      │  │   │
│   │   │   ✏️  "Sala CHIUSA per restauro"                   │  │   │
│   │   │       Nessuno può entrare!                         │  │   │
│   │   │                                                    │  │   │
│   │   │   Quando i LETTORI consultano:                     │  │   │
│   │   │   📖 📖 📖  Il restauratore aspetta fuori         │  │   │
│   │   │                                                    │  │   │
│   │   └────────────────────────────────────────────────────┘  │   │
│   │                                                            │   │
│   └────────────────────────────────────────────────────────────┘   │
│                                                                     │
│   readLock = "Permesso di consultazione"                           │
│   writeLock = "Sala riservata per restauro"                        │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Il Barbiere Addormentato

### Il Problema

```
┌─────────────────────────────────────────────────────────────────────┐
│                  IL BARBIERE ADDORMENTATO                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   SCENARIO:                                                        │
│   - 1 barbiere, 1 sedia da barbiere, N sedie d'attesa             │
│   - Se non ci sono clienti, il barbiere dorme                      │
│   - Se arriva un cliente:                                          │
│     - Se il barbiere dorme → lo sveglia                            │
│     - Se il barbiere è occupato e c'è posto → aspetta             │
│     - Se non c'è posto → se ne va                                  │
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   ┌──────────────────────────────────────────────────┐     │  │
│   │   │              NEGOZIO DEL BARBIERE                │     │  │
│   │   │                                                  │     │  │
│   │   │   ┌─────────┐        ┌─────────────────────┐    │     │  │
│   │   │   │ SEDIA   │        │   SALA D'ATTESA     │    │     │  │
│   │   │   │BARBIERE │        │  [🪑][🪑][🪑]       │    │     │  │
│   │   │   │         │        │   N sedie           │    │     │  │
│   │   │   │  💈💇   │        │                     │    │     │  │
│   │   │   │         │        └─────────────────────┘    │     │  │
│   │   │   └─────────┘                                   │     │  │
│   │   │                                                  │     │  │
│   │   │   😴 Se nessun cliente → Barbiere dorme          │     │  │
│   │   │                                                  │     │  │
│   │   └──────────────────────────────────────────────────┘     │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   PROBLEMI DA GESTIRE:                                             │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   1. RACE CONDITION sul "sveglia":                          │  │
│   │      Barbiere va a dormire MENTRE cliente arriva           │  │
│   │      → Cliente pensa che barbiere è occupato               │  │
│   │      → Barbiere dorme, cliente aspetta = DEADLOCK          │  │
│   │                                                             │  │
│   │   2. Sincronizzare l'accesso alle sedie d'attesa           │  │
│   │                                                             │  │
│   │   3. Segnalare correttamente fine taglio                   │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Soluzione con Semafori

```
┌─────────────────────────────────────────────────────────────────────┐
│              SOLUZIONE CON SEMAFORI                                 │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   SEMAFORI USATI:                                                  │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Semaphore clientiInAttesa = new Semaphore(0);            │  │
│   │   // Conta quanti clienti aspettano                        │  │
│   │                                                             │  │
│   │   Semaphore barbiereDisponibile = new Semaphore(0);        │  │
│   │   // 1 = barbiere pronto, 0 = barbiere occupato            │  │
│   │                                                             │  │
│   │   Semaphore mutex = new Semaphore(1);                      │  │
│   │   // Protegge accesso al conteggio sedie                   │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   BARBIERE:                                                        │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   while (true) {                                            │  │
│   │       clientiInAttesa.acquire();  // Aspetta cliente        │  │
│   │       barbiereDisponibile.release();  // "Avanti il prossimo!"│ │
│   │       tagliaCapelli();                                      │  │
│   │   }                                                         │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   CLIENTE:                                                         │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   mutex.acquire();                                          │  │
│   │   if (sediePiene) {                                         │  │
│   │       mutex.release();                                      │  │
│   │       vattene();  // Non c'è posto                          │  │
│   │       return;                                               │  │
│   │   }                                                         │  │
│   │   // C'è posto: segnala presenza                            │  │
│   │   clientiInAttesa.release();  // "Sono arrivato!"           │  │
│   │   mutex.release();                                          │  │
│   │                                                             │  │
│   │   barbiereDisponibile.acquire();  // Aspetta il turno       │  │
│   │   siediti_e_fatti_tagliare();                               │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   DIAGRAMMA TEMPORALE:                                             │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Barbiere          │          Cliente 1                    │  │
│   │      │              │              │                        │  │
│   │      │ acquire()    │              │                        │  │
│   │      │ (blocca)     │              │ release()              │  │
│   │      │◀─────────────┼──────────────│ "sono qui"             │  │
│   │      │              │              │                        │  │
│   │      │ release()    │              │ acquire()              │  │
│   │      │──────────────┼─────────────▶│ "ok, vieni"            │  │
│   │      │              │              │                        │  │
│   │      │ TAGLIA       │              │ TAGLIO                 │  │
│   │      │              │              │                        │  │
│   │      │ acquire()    │              │                        │  │
│   │      │ (blocca)     │              │                        │  │
│   │      ▼              │              ▼                        │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Soluzione con BlockingQueue (più semplice)

```
┌─────────────────────────────────────────────────────────────────────┐
│              SOLUZIONE CON BlockingQueue                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   // La coda rappresenta la sala d'attesa                   │  │
│   │   BlockingQueue<Cliente> salaAttesa =                       │  │
│   │       new ArrayBlockingQueue<>(N_SEDIE);                    │  │
│   │                                                             │  │
│   │   // BARBIERE                                               │  │
│   │   while (negozioAperto) {                                   │  │
│   │       Cliente c = salaAttesa.take();  // Aspetta cliente    │  │
│   │       tagliaCapelli(c);                                     │  │
│   │   }                                                         │  │
│   │                                                             │  │
│   │   // CLIENTE                                                │  │
│   │   if (salaAttesa.offer(me)) {   // Prova ad entrare         │  │
│   │       aspettaTaglio();          // C'è posto!               │  │
│   │   } else {                                                  │  │
│   │       vattene();                // Pieno, me ne vado        │  │
│   │   }                                                         │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   VANTAGGI:                                                        │
│   - Molto più semplice da capire                                   │
│   - Meno bug possibili                                             │
│   - BlockingQueue gestisce tutta la sincronizzazione               │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Pattern di Soluzione Comuni

```
┌─────────────────────────────────────────────────────────────────────┐
│                PATTERN COMUNI DI SOLUZIONE                          │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   1. ORDINAMENTO DELLE RISORSE                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   Acquisisci sempre le risorse nello stesso ordine          │  │
│   │   → Previene deadlock                                        │  │
│   │   Usato in: Filosofi a cena                                  │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   2. ACQUISIZIONE ATOMICA (All-or-Nothing)                         │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   Prendi tutte le risorse insieme o nessuna                 │  │
│   │   → Previene hold-and-wait                                   │  │
│   │   Usato in: Filosofi, transazioni                           │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   3. TIMEOUT E RETRY                                               │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   Non aspettare per sempre, riprova dopo un po'             │  │
│   │   → Previene starvation                                      │  │
│   │   Usato in: Filosofi (tryLock), reti                        │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   4. BUFFER LIMITATO (BlockingQueue)                               │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   Usa una coda con capacità massima                         │  │
│   │   → Backpressure automatica                                  │  │
│   │   Usato in: Produttore-Consumatore                          │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   5. READ/WRITE LOCK                                               │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   Permetti letture parallele, scritture esclusive           │  │
│   │   → Migliore throughput per letture frequenti               │  │
│   │   Usato in: Lettori-Scrittori, cache                        │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   6. LIMITAZIONE DELLA CONCORRENZA (Semaforo)                      │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   Limita quanti thread accedono contemporaneamente          │  │
│   │   → Previene deadlock, controlla risorse                     │  │
│   │   Usato in: Filosofi (N-1), connection pools                │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## FAQ e Misconceptions

### ❌ Misconception 1: "synchronized è sempre sufficiente"

```
┌─────────────────────────────────────────────────────────────────────┐
│   synchronized può creare problemi di fairness e performance!      │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   Per Lettori-Scrittori:                                           │
│   - synchronized blocca TUTTI (anche i lettori tra loro!)         │
│   - ReadWriteLock permette letture parallele                       │
│                                                                     │
│   Per situazioni complesse:                                        │
│   - Lock espliciti offrono tryLock, timeout, fairness              │
│   - Semaphore permette multiple acquire                            │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ❌ Misconception 2: "Deadlock = sempre un errore di programmazione"

```
┌─────────────────────────────────────────────────────────────────────┐
│   Anche codice corretto può avere deadlock sotto certe condizioni! │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   Il problema dei Filosofi mostra che anche seguendo              │
│   le regole "normali", il deadlock è possibile.                    │
│                                                                     │
│   La soluzione non è "correggere un bug" ma                        │
│   progettare il sistema per EVITARE le condizioni di deadlock     │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ❌ Misconception 3: "Se non c'è deadlock, tutto ok"

```
┌─────────────────────────────────────────────────────────────────────┐
│   Ci sono altri problemi oltre al deadlock!                        │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   STARVATION: Un thread non ottiene mai la risorsa                 │
│   → Soluzione: fairness, aging, priority boosting                  │
│                                                                     │
│   LIVELOCK: Thread attivi ma non fanno progresso                   │
│   → Come due persone in un corridoio che si spostano insieme       │
│   → Soluzione: random backoff, priorità                            │
│                                                                     │
│   RACE CONDITION: Risultato dipende dall'ordine di esecuzione      │
│   → Soluzione: sincronizzazione appropriata                        │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ✓ Best Practices

```
┌─────────────────────────────────────────────────────────────────────┐
│                     BEST PRACTICES                                  │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   1. USA LE CLASSI JAVA QUANDO POSSIBILE                           │
│      BlockingQueue > wait/notify manuale                           │
│      ReadWriteLock > sincronizzazione manuale                      │
│                                                                     │
│   2. PREFERISCI SOLUZIONI SEMPLICI                                 │
│      Se BlockingQueue funziona, non usare semafori                 │
│                                                                     │
│   3. SEMPRE finally PER RILASCIARE LOCK                            │
│      lock.lock(); try { ... } finally { lock.unlock(); }          │
│                                                                     │
│   4. DOCUMENTA L'ORDINE DI ACQUISIZIONE LOCK                       │
│      Se hai più lock, scrivi l'ordine corretto                     │
│                                                                     │
│   5. USA TIMEOUT QUANDO POSSIBILE                                  │
│      tryLock(timeout) è più sicuro di lock()                       │
│                                                                     │
│   6. TESTA SOTTO STRESS                                            │
│      I problemi di concorrenza appaiono solo sotto carico          │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Checklist di Comprensione

Prima di procedere al modulo successivo, verifica di saper rispondere:

### Produttore-Consumatore
- [ ] Quali sono i problemi da gestire?
- [ ] Perché si usa while invece di if con wait()?
- [ ] Qual è il vantaggio di BlockingQueue?

### Filosofi a Cena
- [ ] Quali sono le 4 condizioni del deadlock?
- [ ] Come l'ordinamento delle risorse previene il deadlock?
- [ ] Come funziona la soluzione con tryLock?

### Lettori-Scrittori
- [ ] Perché le letture possono essere parallele?
- [ ] Cos'è la starvation e come prevenirla?
- [ ] Quando usare ReadWriteLock?

### Barbiere Addormentato
- [ ] Qual è la race condition principale?
- [ ] Come i semafori sincronizzano barbiere e cliente?
- [ ] Perché BlockingQueue semplifica la soluzione?

### Pattern Generali
- [ ] Quando usare timeout e retry?
- [ ] Cos'è il livelock?
- [ ] Quali strumenti Java preferire per ogni problema?

---

## Navigazione

| Precedente | Indice | Successivo |
|------------|--------|------------|
| [Modulo 5: CompletableFuture](modulo05_completable_future.md) | [README](../../README.md) | [Modulo 7: Collezioni Concorrenti](modulo07_collezioni_concorrenti.md) |
