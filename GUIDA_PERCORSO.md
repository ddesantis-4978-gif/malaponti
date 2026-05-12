# Guida al Percorso di Apprendimento

## Esercizi in Ordine di Complessità

Questa guida ti accompagna attraverso tutti gli esercizi, dal più semplice al più complesso. Segui l'ordine indicato per costruire le competenze in modo graduale.

---

## Legenda Difficoltà

| Livello | Simbolo | Descrizione |
|---------|---------|-------------|
| Base | ⭐ | Concetti fondamentali, primo approccio |
| Intermedio | ⭐⭐ | Richiede comprensione dei concetti base |
| Avanzato | ⭐⭐⭐ | Combina più concetti, richiede ragionamento |
| Esperto | ⭐⭐⭐⭐ | Problemi complessi, soluzioni non banali |

---

## Fase 1: Fondamenti dei Thread (Settimana 1)

Imparerai: *Cos'è un thread, come crearlo, come funziona*

### 1. Creazione Thread ⭐
**File**: `modulo01_thread_basics/Esercizio01_CreazioneThread.java`

```
Cosa impari:
├── Estendere la classe Thread
├── Sovrascrivere il metodo run()
└── Avviare un thread con start()

Prerequisiti: Nessuno (è il punto di partenza)
```

---

### 2. Runnable ⭐
**File**: `modulo01_thread_basics/Esercizio02_Runnable.java`

```
Cosa impari:
├── Interfaccia Runnable
├── Differenza tra Thread e Runnable
└── Espressioni lambda per Runnable

Prerequisiti: Esercizio 1
```

---

### 3. Ciclo di Vita Thread ⭐⭐
**File**: `modulo01_thread_basics/Esercizio03_ThreadLifecycle.java`

```
Cosa impari:
├── Stati del thread: NEW, RUNNABLE, BLOCKED, WAITING, TERMINATED
├── Metodi: sleep(), isAlive(), getState()
└── Transizioni tra stati

Prerequisiti: Esercizi 1-2
```

---

### 4. Join e Coordinazione ⭐⭐
**File**: `modulo01_thread_basics/Esercizio04_JoinECoordinazione.java`

```
Cosa impari:
├── Metodo join() per attendere un thread
├── Coordinare più thread
└── Ordine di esecuzione

Prerequisiti: Esercizi 1-3
```

---

## Fase 2: Problemi di Concorrenza (Settimana 2)

Imparerai: *Perché servono i meccanismi di sincronizzazione*

### 5. Race Condition ⭐⭐
**File**: `modulo02_sincronizzazione/Esercizio01_RaceCondition.java`

```
Cosa impari:
├── Cos'è una race condition
├── Perché i dati condivisi sono pericolosi
└── Identificare il problema (non risolverlo)

Prerequisiti: Fase 1 completa
```

---

### 6. Synchronized ⭐⭐
**File**: `modulo02_sincronizzazione/Esercizio02_Synchronized.java`

```
Cosa impari:
├── Keyword synchronized
├── Blocchi sincronizzati
├── Metodi sincronizzati
└── Monitor e lock intrinseco

Prerequisiti: Esercizio 5
```

---

### 7. Lock Espliciti ⭐⭐⭐
**File**: `modulo02_sincronizzazione/Esercizio03_Lock.java`

```
Cosa impari:
├── ReentrantLock
├── lock() e unlock()
├── try-finally per sicurezza
└── Differenze con synchronized

Prerequisiti: Esercizio 6
```

---

### 8. Deadlock ⭐⭐⭐
**File**: `modulo02_sincronizzazione/Esercizio04_Deadlock.java`

```
Cosa impari:
├── Cos'è un deadlock
├── Condizioni per il deadlock
├── Come identificarlo
└── Strategie di prevenzione

Prerequisiti: Esercizi 6-7
```

---

## Fase 3: Executor Framework (Settimana 3)

Imparerai: *Gestione professionale dei thread*

### 9. ExecutorService Base ⭐⭐
**File**: `modulo03_executor/Esercizio01_ExecutorService.java`

```
Cosa impari:
├── Perché non creare thread manualmente
├── ExecutorService e Executors
├── submit() e shutdown()
└── Vantaggi del pooling

Prerequisiti: Fase 1-2 complete
```

---

### 10. Thread Pool ⭐⭐
**File**: `modulo03_executor/Esercizio02_ThreadPool.java`

```
Cosa impari:
├── FixedThreadPool
├── CachedThreadPool
├── SingleThreadExecutor
└── Scegliere il pool giusto

Prerequisiti: Esercizio 9
```

---

### 11. Callable e Future ⭐⭐⭐
**File**: `modulo03_executor/Esercizio03_CallableFuture.java`

```
Cosa impari:
├── Differenza Runnable vs Callable
├── Restituire valori dai thread
├── Future e get()
└── Gestione eccezioni

Prerequisiti: Esercizio 10
```

---

### 12. ScheduledExecutor ⭐⭐⭐
**File**: `modulo03_executor/Esercizio04_ScheduledExecutor.java`

```
Cosa impari:
├── Esecuzione ritardata
├── Esecuzione periodica
├── schedule(), scheduleAtFixedRate()
└── Casi d'uso reali

Prerequisiti: Esercizi 9-11
```

---

## Fase 4: Fork/Join (Settimana 4)

Imparerai: *Divide et impera parallelo*

### 13. Fork/Join Base ⭐⭐⭐
**File**: `modulo04_fork_join/Esercizio01_ForkJoinBasics.java`

```
Cosa impari:
├── ForkJoinPool
├── RecursiveTask e RecursiveAction
├── fork() e join()
└── Quando usare Fork/Join

Prerequisiti: Fase 3 completa
```

---

### 14. RecursiveTask Avanzato ⭐⭐⭐⭐
**File**: `modulo04_fork_join/Esercizio02_RecursiveTaskAvanzato.java`

```
Cosa impari:
├── Soglia di suddivisione
├── Work stealing
├── Ottimizzazione performance
└── MergeSort parallelo

Prerequisiti: Esercizio 13
```

---

### 15. Parallel Arrays ⭐⭐⭐
**File**: `modulo04_fork_join/Esercizio03_ParallelArrays.java`

```
Cosa impari:
├── Arrays.parallelSort()
├── parallelPrefix()
├── parallelSetAll()
└── Quando il parallelismo conviene

Prerequisiti: Esercizio 13
```

---

## Fase 5: CompletableFuture (Settimana 5)

Imparerai: *Programmazione asincrona moderna*

### 16. CompletableFuture Base ⭐⭐⭐
**File**: `modulo05_completable_future/Esercizio01_CompletableFutureBasics.java`

```
Cosa impari:
├── Creare CompletableFuture
├── supplyAsync() e runAsync()
├── thenApply(), thenAccept()
└── Differenze con Future

Prerequisiti: Esercizio 11 (Callable/Future)
```

---

### 17. Composizione ⭐⭐⭐
**File**: `modulo05_completable_future/Esercizio02_Composizione.java`

```
Cosa impari:
├── thenCompose() - catena sequenziale
├── thenApply() vs thenCompose()
├── Pipeline asincroni
└── Evitare callback hell

Prerequisiti: Esercizio 16
```

---

### 18. Combinazione ⭐⭐⭐⭐
**File**: `modulo05_completable_future/Esercizio03_Combinazione.java`

```
Cosa impari:
├── thenCombine() - unire due future
├── allOf() - attendere tutti
├── anyOf() - attendere il primo
└── Parallelismo con aggregazione

Prerequisiti: Esercizi 16-17
```

---

### 19. Error Handling ⭐⭐⭐⭐
**File**: `modulo05_completable_future/Esercizio04_ErrorHandling.java`

```
Cosa impari:
├── exceptionally()
├── handle()
├── whenComplete()
└── Propagazione errori in pipeline

Prerequisiti: Esercizi 16-18
```

---

## Fase 6: Problemi Classici (Settimana 6)

Imparerai: *Risolvere problemi reali di concorrenza*

### 20. Produttore-Consumatore ⭐⭐⭐
**File**: `modulo06_problemi_classici/Esercizio01_ProduttoreConsumatore.java`

```
Cosa impari:
├── Pattern Producer-Consumer
├── BlockingQueue
├── wait() e notify()
└── Coordinazione tra thread

Prerequisiti: Fasi 1-2 complete
```

---

### 21. Filosofi a Cena ⭐⭐⭐⭐
**File**: `modulo06_problemi_classici/Esercizio02_FilosofiCena.java`

```
Cosa impari:
├── Il problema classico di Dijkstra
├── Deadlock in pratica
├── Strategie di risoluzione
└── Resource ordering

Prerequisiti: Esercizio 8 (Deadlock) + Esercizio 20
```

---

### 22. Reader-Writer ⭐⭐⭐⭐
**File**: `modulo06_problemi_classici/Esercizio03_ReaderWriter.java`

```
Cosa impari:
├── Lettori multipli, scrittore singolo
├── ReadWriteLock
├── Fairness
└── Ottimizzazione accesso dati

Prerequisiti: Esercizio 7 (Lock) + Esercizio 20
```

---

### 23. Barbiere Addormentato ⭐⭐⭐⭐
**File**: `modulo06_problemi_classici/Esercizio04_Barbiere.java`

```
Cosa impari:
├── Semafori
├── Gestione coda con capacità limitata
├── Coordinazione complessa
└── Condizioni multiple

Prerequisiti: Esercizi 20-22
```

---

## Fase 7: Collezioni Concorrenti (Settimana 7)

Imparerai: *Strutture dati thread-safe*

### 24. Concurrent Collections ⭐⭐⭐
**File**: `modulo07_collezioni_concorrenti/Esercizio01_ConcurrentCollections.java`

```
Cosa impari:
├── ConcurrentHashMap
├── CopyOnWriteArrayList
├── BlockingQueue varieties
└── Quando usare cosa

Prerequisiti: Fase 2 completa
```

---

### 25. Atomic Variables ⭐⭐⭐
**File**: `modulo07_collezioni_concorrenti/Esercizio02_Atomic.java`

```
Cosa impari:
├── AtomicInteger, AtomicLong
├── AtomicReference
├── Compare-and-Swap (CAS)
└── Lock-free programming intro

Prerequisiti: Esercizio 5 (Race Condition)
```

---

## Riepilogo Percorso

```
SETTIMANA 1: Fondamenti
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[1]⭐ → [2]⭐ → [3]⭐⭐ → [4]⭐⭐
Creazione  Runnable  Lifecycle   Join


SETTIMANA 2: Sincronizzazione
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[5]⭐⭐ → [6]⭐⭐ → [7]⭐⭐⭐ → [8]⭐⭐⭐
Race       Synch     Lock        Deadlock


SETTIMANA 3: Executor
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[9]⭐⭐ → [10]⭐⭐ → [11]⭐⭐⭐ → [12]⭐⭐⭐
Executor   Pool      Callable     Scheduled


SETTIMANA 4: Fork/Join
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[13]⭐⭐⭐ → [14]⭐⭐⭐⭐ → [15]⭐⭐⭐
ForkJoin     Recursive     Arrays


SETTIMANA 5: CompletableFuture
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[16]⭐⭐⭐ → [17]⭐⭐⭐ → [18]⭐⭐⭐⭐ → [19]⭐⭐⭐⭐
Basics       Compose     Combine       Errors


SETTIMANA 6: Problemi Classici
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[20]⭐⭐⭐ → [21]⭐⭐⭐⭐ → [22]⭐⭐⭐⭐ → [23]⭐⭐⭐⭐
ProdCons     Filosofi     RW Lock       Barbiere


SETTIMANA 7: Collections
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[24]⭐⭐⭐ → [25]⭐⭐⭐
Concurrent   Atomic
```

---

## Checklist di Completamento

Usa questa checklist per tenere traccia dei tuoi progressi:

```
FASE 1 - Fondamenti
[ ] Esercizio 1  - Creazione Thread
[ ] Esercizio 2  - Runnable
[ ] Esercizio 3  - Thread Lifecycle
[ ] Esercizio 4  - Join e Coordinazione

FASE 2 - Sincronizzazione
[ ] Esercizio 5  - Race Condition
[ ] Esercizio 6  - Synchronized
[ ] Esercizio 7  - Lock
[ ] Esercizio 8  - Deadlock

FASE 3 - Executor
[ ] Esercizio 9  - ExecutorService
[ ] Esercizio 10 - Thread Pool
[ ] Esercizio 11 - Callable e Future
[ ] Esercizio 12 - ScheduledExecutor

FASE 4 - Fork/Join
[ ] Esercizio 13 - Fork/Join Base
[ ] Esercizio 14 - RecursiveTask Avanzato
[ ] Esercizio 15 - Parallel Arrays

FASE 5 - CompletableFuture
[ ] Esercizio 16 - CompletableFuture Base
[ ] Esercizio 17 - Composizione
[ ] Esercizio 18 - Combinazione
[ ] Esercizio 19 - Error Handling

FASE 6 - Problemi Classici
[ ] Esercizio 20 - Produttore-Consumatore
[ ] Esercizio 21 - Filosofi a Cena
[ ] Esercizio 22 - Reader-Writer
[ ] Esercizio 23 - Barbiere

FASE 7 - Collections
[ ] Esercizio 24 - Concurrent Collections
[ ] Esercizio 25 - Atomic Variables
```

---

## Consigli per lo Studio

1. **Non saltare esercizi** - Ogni esercizio costruisce sul precedente
2. **Fai errori** - È il modo migliore per capire i problemi di concorrenza
3. **Esegui più volte** - L'output può variare (è normale!)
4. **Leggi la teoria** - I file in `docs/teoria/` spiegano i concetti
5. **Sperimenta** - Modifica il codice e osserva cosa succede

---

Buon percorso di apprendimento!
