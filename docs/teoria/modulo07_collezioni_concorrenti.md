# Modulo 7: Collezioni Concorrenti e Classi Atomic

## Indice
1. [Perché Collezioni Concorrenti?](#perché-collezioni-concorrenti)
2. [ConcurrentHashMap](#concurrenthashmap)
3. [CopyOnWriteArrayList](#copyonwritearraylist)
4. [BlockingQueue](#blockingqueue)
5. [Classi Atomic](#classi-atomic)
6. [LongAdder e Accumulatori](#longadder-e-accumulatori)
7. [Analogie dalla Vita Reale](#analogie-dalla-vita-reale)
8. [Scelta della Struttura Corretta](#scelta-della-struttura-corretta)
9. [FAQ e Misconceptions](#faq-e-misconceptions)
10. [Checklist di Comprensione](#checklist-di-comprensione)

---

## Perché Collezioni Concorrenti?

Le collezioni standard (ArrayList, HashMap, etc.) NON sono thread-safe!

```
┌─────────────────────────────────────────────────────────────────────┐
│         PROBLEMA: COLLEZIONI STANDARD NON THREAD-SAFE               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   HashMap sotto concorrenza:                                       │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Thread 1                    Thread 2                      │  │
│   │   map.put("a", 1)             map.put("b", 2)               │  │
│   │        │                           │                        │  │
│   │        └───────────┬───────────────┘                        │  │
│   │                    │                                        │  │
│   │                    ▼                                        │  │
│   │              💥 RACE CONDITION!                             │  │
│   │              - ConcurrentModificationException              │  │
│   │              - Dati corrotti                                │  │
│   │              - Loop infiniti (Java 7 e precedenti)          │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   SOLUZIONI POSSIBILI:                                             │
│                                                                     │
│   1. SINCRONIZZAZIONE MANUALE:                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   synchronized(map) {                                       │  │
│   │       map.put("a", 1);                                      │  │
│   │   }                                                         │  │
│   │                                                             │  │
│   │   ❌ Problema: lock globale, bassa concorrenza              │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   2. WRAPPER SINCRONIZZATI:                                        │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   Map<K,V> syncMap = Collections.synchronizedMap(new HashMap<>);│
│   │                                                             │  │
│   │   ❌ Problema: ancora lock globale, iterazione non sicura   │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   3. COLLEZIONI CONCORRENTI (CONSIGLIATO):                         │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   ConcurrentHashMap<K,V> map = new ConcurrentHashMap<>();   │  │
│   │                                                             │  │
│   │   ✓ Lock granulari / lock-free                              │  │
│   │   ✓ Alta concorrenza                                        │  │
│   │   ✓ Iterazione sicura                                       │  │
│   │   ✓ Operazioni atomiche built-in                            │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## ConcurrentHashMap

```
┌─────────────────────────────────────────────────────────────────────┐
│                     CONCURRENTHASHMAP                               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   STRUTTURA INTERNA (Java 8+):                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   ┌─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┐        │  │
│   │   │  0  │  1  │  2  │  3  │  4  │  5  │  6  │  7  │ Bucket │  │
│   │   └──┬──┴──┬──┴──┬──┴─────┴──┬──┴─────┴──┬──┴─────┘        │  │
│   │      │     │     │           │           │                  │  │
│   │      ▼     ▼     ▼           ▼           ▼                  │  │
│   │     [A]   [B]   [C]         [D]         [E]                │  │
│   │      │           │                       │                  │  │
│   │      ▼           ▼                       ▼                  │  │
│   │     [F]         [G]                     [H]                │  │
│   │                                                             │  │
│   │   Lock solo sul bucket modificato, non tutta la mappa!      │  │
│   │   Altri bucket accessibili in parallelo                     │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   CONFRONTO PERFORMANCE:                                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   synchronizedMap        ConcurrentHashMap                  │  │
│   │   ┌───────────┐          ┌───────────┐                     │  │
│   │   │  LOCK     │          │ Lock │    │    │                │  │
│   │   │  GLOBALE  │          │  B0  │ B1 │ B2 │                │  │
│   │   │           │          │      │    │    │                │  │
│   │   │  T1 ▓▓▓▓▓▓│          │ T1 ▓▓│T2▓▓│T3▓▓│                │  │
│   │   │  T2 ░░░░░░│          │      │    │    │                │  │
│   │   │  T3 ░░░░░░│          │      │    │    │                │  │
│   │   └───────────┘          └───────────┘                     │  │
│   │   ▓=lavora ░=aspetta     Tutti lavorano in parallelo!      │  │
│   │                                                             │  │
│   │   synchronizedMap: ~500ms    ConcurrentHashMap: ~50ms      │  │
│   │                              (10x più veloce!)              │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Operazioni Atomiche

```
┌─────────────────────────────────────────────────────────────────────┐
│                  OPERAZIONI ATOMICHE                                │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   putIfAbsent: Inserisce solo se la chiave non esiste              │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   V old = map.putIfAbsent(key, value);                      │  │
│   │                                                             │  │
│   │   // Equivalente atomico di:                                │  │
│   │   // if (!map.containsKey(key))                             │  │
│   │   //     map.put(key, value);                               │  │
│   │                                                             │  │
│   │   Ritorna null se inserito, valore esistente altrimenti     │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   computeIfAbsent: Calcola valore solo se assente                  │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   V value = map.computeIfAbsent(key, k -> expensiveCalc(k));│  │
│   │                                                             │  │
│   │   // La funzione viene chiamata SOLO se la chiave           │  │
│   │   // non esiste. Perfetto per lazy initialization!          │  │
│   │                                                             │  │
│   │   // Esempio: cache                                         │  │
│   │   User user = cache.computeIfAbsent(userId,                 │  │
│   │       id -> userService.fetchFromDB(id));                   │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   compute: Calcola nuovo valore (atomico)                          │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   map.compute(key, (k, oldValue) -> {                       │  │
│   │       return oldValue == null ? 1 : oldValue + 1;           │  │
│   │   });                                                       │  │
│   │                                                             │  │
│   │   // Incremento atomico! Niente race condition             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   merge: Combina valore esistente con nuovo                        │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │   map.merge(key, 1, Integer::sum);                          │  │
│   │                                                             │  │
│   │   // Se key non esiste: mette 1                             │  │
│   │   // Se key esiste: somma il valore esistente + 1           │  │
│   │                                                             │  │
│   │   // Perfetto per contatori!                                │  │
│   │   wordCount.merge(word, 1, Integer::sum);                   │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   CONFRONTO PATTERN:                                               │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   ❌ NON THREAD-SAFE:                                       │  │
│   │   if (!map.containsKey(key)) {    // Check                  │  │
│   │       map.put(key, value);        // Act                    │  │
│   │   }                               // Gap tra check e act!   │  │
│   │                                                             │  │
│   │   ✓ THREAD-SAFE:                                            │  │
│   │   map.putIfAbsent(key, value);    // Atomico!              │  │
│   │   map.computeIfAbsent(key, k -> createValue());             │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## CopyOnWriteArrayList

```
┌─────────────────────────────────────────────────────────────────────┐
│                    COPYONWRITEARRAYLIST                             │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   PRINCIPIO: Ogni scrittura crea una NUOVA copia dell'array        │
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   STATO INIZIALE:                                           │  │
│   │   array ───▶ [A, B, C]                                     │  │
│   │                                                             │  │
│   │   OPERAZIONE add("D"):                                      │  │
│   │   1. Crea copia: [A, B, C, D]                              │  │
│   │   2. Sostituisce riferimento                                │  │
│   │                                                             │  │
│   │   array ───▶ [A, B, C, D]    (nuovo array)                 │  │
│   │              [A, B, C]        (vecchio, ancora usabile      │  │
│   │                                da iteratori esistenti)      │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   CARATTERISTICHE:                                                 │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   LETTURE:                        SCRITTURE:                │  │
│   │   ✓ Sempre veloci                 ❌ Costose (copia array)  │  │
│   │   ✓ Non bloccano                  ❌ O(n) per ogni add     │  │
│   │   ✓ Nessun lock                   ❌ Usa molta memoria      │  │
│   │                                                             │  │
│   │   ITERAZIONE:                                               │  │
│   │   ✓ MAI ConcurrentModificationException                    │  │
│   │   ✓ Vedi snapshot al momento della creazione               │  │
│   │   ✓ Modifiche durante iterazione → su nuova copia          │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   QUANDO USARE:                                                    │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   ✓ PERFETTO PER:                                          │  │
│   │   - Liste di listener/observer (aggiunti raramente)        │  │
│   │   - Configurazioni che cambiano poco                        │  │
│   │   - Letture frequentissime, scritture rare                 │  │
│   │                                                             │  │
│   │   ❌ EVITARE PER:                                           │  │
│   │   - Liste che cambiano spesso                               │  │
│   │   - Grandi quantità di dati                                 │  │
│   │   - Operazioni di modifica frequenti                        │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   ESEMPIO: LISTA DI LISTENER                                       │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   CopyOnWriteArrayList<EventListener> listeners =           │  │
│   │       new CopyOnWriteArrayList<>();                         │  │
│   │                                                             │  │
│   │   // Aggiunta listener (raro)                               │  │
│   │   listeners.add(newListener);  // O(n) ma raro             │  │
│   │                                                             │  │
│   │   // Notifica (frequente)                                   │  │
│   │   for (EventListener l : listeners) {  // Snapshot sicuro  │  │
│   │       l.onEvent(event);  // Può aggiungere altri listener! │  │
│   │   }                                                         │  │
│   │   // Nessun ConcurrentModificationException!               │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## BlockingQueue

```
┌─────────────────────────────────────────────────────────────────────┐
│                       BLOCKINGQUEUE                                 │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   Code thread-safe con operazioni BLOCCANTI                        │
│                                                                     │
│   OPERAZIONI:                                                      │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │              BLOCCA         NON BLOCCA      TIMEOUT          │  │
│   │   ──────────────────────────────────────────────────────────│  │
│   │   INSERISCE    put(e)       offer(e)       offer(e,t,u)     │  │
│   │   RIMUOVE      take()       poll()         poll(t,u)        │  │
│   │   ESAMINA      -            peek()         -                 │  │
│   │                                                             │  │
│   │   put/take: aspettano indefinitamente                       │  │
│   │   offer/poll: ritornano false/null se non possono           │  │
│   │   con timeout: aspettano al massimo t unità                 │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   TIPI PRINCIPALI:                                                 │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   ArrayBlockingQueue                                        │  │
│   │   ┌─────────────────────────────────────────────────────┐  │  │
│   │   │  - Capacità FISSA (deve essere specificata)        │  │  │
│   │   │  - Array interno, FIFO                             │  │  │
│   │   │  - new ArrayBlockingQueue<>(100)                   │  │  │
│   │   │                                                     │  │  │
│   │   │   [_][_][_][_][_]  capacità=5                      │  │  │
│   │   │    ↑           ↑                                   │  │  │
│   │   │   head       tail                                  │  │  │
│   │   └─────────────────────────────────────────────────────┘  │  │
│   │                                                             │  │
│   │   LinkedBlockingQueue                                       │  │
│   │   ┌─────────────────────────────────────────────────────┐  │  │
│   │   │  - Capacità opzionale (default: Integer.MAX_VALUE) │  │  │
│   │   │  - Lista collegata, FIFO                           │  │  │
│   │   │  - Throughput generalmente maggiore                │  │  │
│   │   │                                                     │  │  │
│   │   │   [A]──▶[B]──▶[C]──▶[D]                           │  │  │
│   │   └─────────────────────────────────────────────────────┘  │  │
│   │                                                             │  │
│   │   PriorityBlockingQueue                                     │  │
│   │   ┌─────────────────────────────────────────────────────┐  │  │
│   │   │  - Elementi ordinati per priorità                  │  │  │
│   │   │  - Non FIFO! Esce prima l'elemento con priorità max│  │  │
│   │   │  - Capacità illimitata                             │  │  │
│   │   │                                                     │  │  │
│   │   │   Heap: prende sempre il "più urgente"             │  │  │
│   │   └─────────────────────────────────────────────────────┘  │  │
│   │                                                             │  │
│   │   SynchronousQueue                                          │  │
│   │   ┌─────────────────────────────────────────────────────┐  │  │
│   │   │  - Capacità ZERO!                                  │  │  │
│   │   │  - Handoff diretto produttore → consumatore        │  │  │
│   │   │  - put() blocca finché qualcuno non fa take()     │  │  │
│   │   │                                                     │  │  │
│   │   │   Producer ════════════▶ Consumer                  │  │  │
│   │   │            (diretto, no buffer)                    │  │  │
│   │   └─────────────────────────────────────────────────────┘  │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Quando Usare Quale

```
┌─────────────────────────────────────────────────────────────────────┐
│               SCELTA DELLA BLOCKINGQUEUE                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ┌────────────────────────┬────────────────────────────────────┐  │
│   │ Requisito              │ Queue da usare                     │  │
│   ├────────────────────────┼────────────────────────────────────┤  │
│   │ Buffer limitato        │ ArrayBlockingQueue(n)              │  │
│   │ Buffer "infinito"      │ LinkedBlockingQueue()              │  │
│   │ Priorità               │ PriorityBlockingQueue              │  │
│   │ Handoff diretto        │ SynchronousQueue                   │  │
│   │ Delay prima di consumo │ DelayQueue                         │  │
│   │ Multi-produttore       │ LinkedTransferQueue                │  │
│   └────────────────────────┴────────────────────────────────────┘  │
│                                                                     │
│   ATTENZIONE: LinkedBlockingQueue "illimitata"                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   // PERICOLOSO: può esaurire la memoria!                   │  │
│   │   new LinkedBlockingQueue<>()  // Max = Integer.MAX_VALUE   │  │
│   │                                                             │  │
│   │   // MEGLIO: specifica sempre un limite                     │  │
│   │   new LinkedBlockingQueue<>(1000)                           │  │
│   │                                                             │  │
│   │   Se produttore > consumatore → coda cresce → OutOfMemory!  │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Classi Atomic

```
┌─────────────────────────────────────────────────────────────────────┐
│                      CLASSI ATOMIC                                  │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   Operazioni LOCK-FREE usando istruzioni CPU speciali (CAS)        │
│                                                                     │
│   COMPARE AND SWAP (CAS):                                          │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   compareAndSet(expectedValue, newValue)                    │  │
│   │                                                             │  │
│   │   1. Leggi valore corrente                                  │  │
│   │   2. Se corrente == expected:                               │  │
│   │      - Scrivi newValue                                      │  │
│   │      - Ritorna true                                         │  │
│   │   3. Altrimenti:                                            │  │
│   │      - Non fare nulla                                       │  │
│   │      - Ritorna false                                        │  │
│   │                                                             │  │
│   │   Tutto ATOMICO a livello hardware!                         │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   TIPI PRINCIPALI:                                                 │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   SCALARI:                                                  │  │
│   │   - AtomicInteger, AtomicLong, AtomicBoolean               │  │
│   │   - AtomicReference<V>                                      │  │
│   │                                                             │  │
│   │   ARRAY:                                                    │  │
│   │   - AtomicIntegerArray, AtomicLongArray                    │  │
│   │   - AtomicReferenceArray<V>                                │  │
│   │                                                             │  │
│   │   UPDATER (per campi esistenti):                           │  │
│   │   - AtomicIntegerFieldUpdater                              │  │
│   │   - AtomicLongFieldUpdater                                 │  │
│   │   - AtomicReferenceFieldUpdater                            │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   OPERAZIONI AtomicInteger:                                        │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   AtomicInteger counter = new AtomicInteger(0);             │  │
│   │                                                             │  │
│   │   counter.get()              // Leggi                       │  │
│   │   counter.set(10)            // Scrivi                      │  │
│   │                                                             │  │
│   │   counter.incrementAndGet()  // ++counter (ritorna nuovo)   │  │
│   │   counter.getAndIncrement()  // counter++ (ritorna vecchio) │  │
│   │                                                             │  │
│   │   counter.addAndGet(5)       // += 5 (ritorna nuovo)        │  │
│   │   counter.getAndAdd(5)       // += 5 (ritorna vecchio)      │  │
│   │                                                             │  │
│   │   counter.compareAndSet(expected, newVal)  // CAS           │  │
│   │                                                             │  │
│   │   counter.updateAndGet(x -> x * 2)  // Trasformazione      │  │
│   │   counter.accumulateAndGet(5, Integer::sum)  // Combina    │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   CONFRONTO: int vs AtomicInteger                                  │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   int count = 0;               AtomicInteger count =        │  │
│   │   // 10 thread fanno:          //   new AtomicInteger(0);   │  │
│   │   count++;                     // 10 thread fanno:          │  │
│   │                                count.incrementAndGet();     │  │
│   │                                                             │  │
│   │   Risultato: ~8,500,000        Risultato: 10,000,000       │  │
│   │   (race condition!)            (sempre corretto!)           │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Pattern: CAS Loop

```
┌─────────────────────────────────────────────────────────────────────┐
│                      PATTERN CAS LOOP                               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   Quando serve una trasformazione custom:                          │
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   // Incrementa solo se sotto un limite                     │  │
│   │   public boolean tryIncrement(AtomicInteger counter, int max) {│
│   │       while (true) {                                        │  │
│   │           int current = counter.get();                      │  │
│   │           if (current >= max) {                             │  │
│   │               return false;  // Limite raggiunto           │  │
│   │           }                                                 │  │
│   │           if (counter.compareAndSet(current, current + 1)) {│  │
│   │               return true;   // Successo!                   │  │
│   │           }                                                 │  │
│   │           // CAS fallito = qualcuno ha modificato          │  │
│   │           // Riprova con il nuovo valore                   │  │
│   │       }                                                     │  │
│   │   }                                                         │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   In Java 8+ usa updateAndGet:                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   // Il loop CAS è fatto internamente!                      │  │
│   │   int result = counter.updateAndGet(curr ->                 │  │
│   │       curr >= max ? curr : curr + 1);                       │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## LongAdder e Accumulatori

```
┌─────────────────────────────────────────────────────────────────────┐
│                  LONGADDER E ACCUMULATORI                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   Problema con AtomicLong sotto ALTA CONTESA:                      │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   AtomicLong counter = ...;                                 │  │
│   │                                                             │  │
│   │   Thread 1: incrementAndGet()  ←─┐                         │  │
│   │   Thread 2: incrementAndGet()  ←─┤ Tutti competono         │  │
│   │   Thread 3: incrementAndGet()  ←─┤ sullo stesso             │  │
│   │   Thread 4: incrementAndGet()  ←─┘ valore!                 │  │
│   │                                                             │  │
│   │   Alto numero di CAS falliti → retry → contesa!            │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   LongAdder: Partiziona il contatore!                              │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   LongAdder adder = new LongAdder();                        │  │
│   │                                                             │  │
│   │   ┌──────┐  ┌──────┐  ┌──────┐  ┌──────┐                   │  │
│   │   │Cell 0│  │Cell 1│  │Cell 2│  │Cell 3│                   │  │
│   │   │  +5  │  │  +3  │  │  +7  │  │  +2  │                   │  │
│   │   └──────┘  └──────┘  └──────┘  └──────┘                   │  │
│   │      ↑         ↑         ↑         ↑                        │  │
│   │      T1        T2        T3        T4                       │  │
│   │                                                             │  │
│   │   Ogni thread aggiorna la propria cella (meno contesa!)     │  │
│   │                                                             │  │
│   │   sum() = 5 + 3 + 7 + 2 = 17                               │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   CONFRONTO PERFORMANCE:                                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   10 thread, 1M incrementi ciascuno:                        │  │
│   │                                                             │  │
│   │   AtomicLong:  500ms                                       │  │
│   │   LongAdder:    50ms   ← 10x più veloce!                   │  │
│   │                                                             │  │
│   │   La differenza aumenta con più thread/contesa             │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   QUANDO USARE:                                                    │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   AtomicLong:                                               │  │
│   │   - Pochi thread                                            │  │
│   │   - Serve valore esatto in ogni momento                    │  │
│   │   - get() frequenti                                         │  │
│   │                                                             │  │
│   │   LongAdder:                                                │  │
│   │   - Molti thread (> 4)                                      │  │
│   │   - Alta contesa                                            │  │
│   │   - sum() solo alla fine (statistiche, metriche)           │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   LongAccumulator: Operazioni custom                               │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   // Trova il massimo in modo concorrente                   │  │
│   │   LongAccumulator maxFinder = new LongAccumulator(          │  │
│   │       Long::max,           // Funzione di accumulo         │  │
│   │       Long.MIN_VALUE       // Valore iniziale              │  │
│   │   );                                                        │  │
│   │                                                             │  │
│   │   // Da più thread:                                         │  │
│   │   maxFinder.accumulate(value);                              │  │
│   │                                                             │  │
│   │   // Alla fine:                                             │  │
│   │   long max = maxFinder.get();                               │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Analogie dalla Vita Reale

### Analogia 1: ConcurrentHashMap = Supermercato con Casse Multiple

```
┌─────────────────────────────────────────────────────────────────────┐
│       CONCURRENTHASHMAP = SUPERMERCATO CON CASSE                    │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   synchronizedMap = SUPERMERCATO CON UNA SOLA CASSA                │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   🧑 🧑 🧑 🧑 🧑 ═══════▶ [CASSA] ═══▶ ✓                    │  │
│   │                                                             │  │
│   │   Tutti in fila per l'unica cassa!                         │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   ConcurrentHashMap = SUPERMERCATO CON MOLTE CASSE                 │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   🧑 ═══▶ [CASSA 1] ═══▶ ✓                                 │  │
│   │   🧑 ═══▶ [CASSA 2] ═══▶ ✓                                 │  │
│   │   🧑 ═══▶ [CASSA 3] ═══▶ ✓                                 │  │
│   │   🧑 ═══▶ [CASSA 4] ═══▶ ✓                                 │  │
│   │                                                             │  │
│   │   Ogni bucket è una cassa separata!                         │  │
│   │   Serviti in parallelo!                                     │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Analogia 2: CopyOnWriteArrayList = Bacheca con Foto

```
┌─────────────────────────────────────────────────────────────────────┐
│        COPYONWRITEARRAYLIST = BACHECA CON FOTO                      │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   BACHECA ORIGINALE:     📷 📷 📷                           │  │
│   │                                                             │  │
│   │   Qualcuno vuole aggiungere una foto:                      │  │
│   │                                                             │  │
│   │   1. Crea una NUOVA bacheca      📷 📷 📷 📷               │  │
│   │   2. Appende la nuova bacheca                               │  │
│   │   3. Chi stava guardando la vecchia continua a vederla     │  │
│   │                                                             │  │
│   │   Vecchia bacheca: 📷 📷 📷     ← Visitatori esistenti     │  │
│   │   Nuova bacheca:   📷 📷 📷 📷  ← Nuovi visitatori         │  │
│   │                                                             │  │
│   │   Nessuno viene interrotto mentre guarda!                  │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Analogia 3: LongAdder = Contatori Distribuiti

```
┌─────────────────────────────────────────────────────────────────────┐
│          LONGADDER = CONTAPERSONE IN STADI                          │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   AtomicLong = UN SOLO TORNELLO per tutto lo stadio                │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   🧑🧑🧑🧑🧑🧑🧑🧑 ═══▶ [TORNELLO] ═══▶ counter++           │  │
│   │                                                             │  │
│   │   Coda lunghissima! Tutti aspettano!                       │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   LongAdder = UN TORNELLO PER OGNI INGRESSO                        │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Ingresso Nord:  🧑🧑 ═══▶ [TORNELLO 1] ═══▶ count1++     │  │
│   │   Ingresso Sud:   🧑🧑 ═══▶ [TORNELLO 2] ═══▶ count2++     │  │
│   │   Ingresso Est:   🧑🧑 ═══▶ [TORNELLO 3] ═══▶ count3++     │  │
│   │   Ingresso Ovest: 🧑🧑 ═══▶ [TORNELLO 4] ═══▶ count4++     │  │
│   │                                                             │  │
│   │   Totale = sum() = count1 + count2 + count3 + count4       │  │
│   │                                                             │  │
│   │   Nessuna coda! Tutti entrano veloci!                      │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Scelta della Struttura Corretta

```
┌─────────────────────────────────────────────────────────────────────┐
│               GUIDA ALLA SCELTA                                     │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   MAPPE:                                                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Letture e scritture frequenti      → ConcurrentHashMap    │  │
│   │   Serve ordinamento per chiave       → ConcurrentSkipListMap│  │
│   │   Poche scritture, molte letture     → ConcurrentHashMap    │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   LISTE:                                                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Molte letture, rare scritture      → CopyOnWriteArrayList │  │
│   │   Scritture frequenti                → Collections.sync...  │  │
│   │                                       (o considera altra     │  │
│   │                                        struttura dati)       │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   CODE:                                                            │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Produttore-consumatore, bounded    → ArrayBlockingQueue   │  │
│   │   Produttore-consumatore, unbounded  → LinkedBlockingQueue  │  │
│   │   Con priorità                       → PriorityBlockingQueue│  │
│   │   Handoff diretto                    → SynchronousQueue     │  │
│   │   Non bloccante                      → ConcurrentLinkedQueue│  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   CONTATORI:                                                       │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Pochi thread, get() frequenti      → AtomicLong           │  │
│   │   Molti thread, sum() alla fine      → LongAdder            │  │
│   │   Operazione custom                  → LongAccumulator      │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## FAQ e Misconceptions

### ❌ Misconception 1: "ConcurrentHashMap.get() + put() è atomico"

```
┌─────────────────────────────────────────────────────────────────────┐
│   SBAGLIATO: get() e put() separati NON sono atomici insieme!      │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   // ❌ NON thread-safe!                                           │
│   if (!map.containsKey(key)) {                                     │
│       map.put(key, value);  // Tra containsKey e put              │
│   }                         // un altro thread può inserire!       │
│                                                                     │
│   // ✓ Thread-safe                                                 │
│   map.putIfAbsent(key, value);                                     │
│   map.computeIfAbsent(key, k -> createValue());                    │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ❌ Misconception 2: "LinkedBlockingQueue senza limite va bene"

```
┌─────────────────────────────────────────────────────────────────────┐
│   ATTENZIONE: può causare OutOfMemoryError!                        │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   // ❌ Pericoloso                                                  │
│   new LinkedBlockingQueue<>()  // limite = Integer.MAX_VALUE      │
│                                                                     │
│   Se produttore è più veloce del consumatore:                      │
│   → coda cresce indefinitamente                                    │
│   → memoria esaurita                                               │
│   → crash!                                                         │
│                                                                     │
│   // ✓ Sicuro                                                      │
│   new LinkedBlockingQueue<>(1000)  // limite esplicito            │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ❌ Misconception 3: "AtomicInteger è sempre meglio di int + synchronized"

```
┌─────────────────────────────────────────────────────────────────────┐
│   NON sempre! Dipende dal caso d'uso                               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   AtomicInteger meglio per:                                        │
│   - Operazioni semplici (increment, get, set)                      │
│   - Un singolo valore atomico                                      │
│                                                                     │
│   synchronized meglio per:                                         │
│   - Operazioni su più variabili insieme                            │
│   - Logica complessa che deve essere atomica                       │
│                                                                     │
│   // ❌ Due atomic non sono atomici INSIEME                        │
│   if (x.get() > 0 && y.get() > 0) {  // Race condition!           │
│       x.decrementAndGet();                                         │
│       y.decrementAndGet();                                         │
│   }                                                                │
│                                                                     │
│   // ✓ synchronized per operazioni correlate                       │
│   synchronized(lock) {                                             │
│       if (x > 0 && y > 0) {                                        │
│           x--; y--;                                                │
│       }                                                            │
│   }                                                                │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ✓ Best Practices

```
┌─────────────────────────────────────────────────────────────────────┐
│                     BEST PRACTICES                                  │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   1. USA LE OPERAZIONI ATOMICHE DI ConcurrentHashMap               │
│      compute(), merge(), putIfAbsent() invece di check-then-act   │
│                                                                     │
│   2. LIMITA SEMPRE LE CODE                                         │
│      Specifica capacità massima per evitare memory leak           │
│                                                                     │
│   3. USA LongAdder PER CONTATORI AD ALTA CONTESA                   │
│      Molto più veloce di AtomicLong con molti thread               │
│                                                                     │
│   4. PREFERISCI CopyOnWrite SOLO PER LETTURE DOMINANTI            │
│      Altrimenti troppo costoso in memoria e CPU                   │
│                                                                     │
│   5. NON USARE size() SU CONCURRENTHASHMAP IN MODO CRITICO        │
│      È una stima, può cambiare subito dopo                        │
│                                                                     │
│   6. ITERAZIONE SU ConcurrentHashMap È WEAKLY CONSISTENT          │
│      Può vedere modifiche fatte dopo l'inizio dell'iterazione     │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Checklist di Comprensione

Prima di considerare il corso completato, verifica di saper rispondere:

### ConcurrentHashMap
- [ ] Perché è più veloce di synchronizedMap?
- [ ] Quando usare compute() vs putIfAbsent()?
- [ ] Cosa significa "weakly consistent iteration"?

### CopyOnWriteArrayList
- [ ] Come funziona internamente?
- [ ] Quando è appropriato usarla?
- [ ] Perché l'iterazione è sicura?

### BlockingQueue
- [ ] Differenza tra put() e offer()?
- [ ] Quando usare ArrayBlockingQueue vs LinkedBlockingQueue?
- [ ] Cos'è una SynchronousQueue?

### Atomic
- [ ] Cos'è l'operazione CAS?
- [ ] Quando usare AtomicLong vs LongAdder?
- [ ] Come implementare operazioni custom con updateAndGet()?

### Scelta
- [ ] Quale struttura per un cache thread-safe?
- [ ] Quale struttura per una lista di listener?
- [ ] Quale struttura per un contatore ad alta contesa?

---

## Navigazione

| Precedente | Indice |
|------------|--------|
| [Modulo 6: Problemi Classici](modulo06_problemi_classici.md) | [README](../../README.md) |

---

## 🎉 Congratulazioni!

Hai completato il corso sulla Concorrenza e Parallelismo in Java!

Ora dovresti avere una solida comprensione di:
- Thread e loro ciclo di vita
- Sincronizzazione e lock
- ExecutorService e pool di thread
- Fork/Join per parallelismo
- CompletableFuture per programmazione asincrona
- I classici problemi della concorrenza
- Collezioni e classi atomic thread-safe

**Prossimi passi consigliati:**
1. Completa tutti gli esercizi nei moduli
2. Prova a implementare le varianti suggerite
3. Applica questi concetti in progetti reali
4. Esplora strumenti come JMH per benchmark di concorrenza
