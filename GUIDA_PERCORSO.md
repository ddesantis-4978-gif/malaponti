# Guida al Percorso di Apprendimento

## Esercizi in Ordine di Complessità - Piano 4 Settimane

Questa guida ti accompagna attraverso tutti i 25 esercizi in 4 settimane intensive.

---

## Legenda Difficoltà

| Livello | Simbolo | Descrizione |
|---------|---------|-------------|
| Base | ⭐ | Concetti fondamentali, primo approccio |
| Intermedio | ⭐⭐ | Richiede comprensione dei concetti base |
| Avanzato | ⭐⭐⭐ | Combina più concetti, richiede ragionamento |
| Esperto | ⭐⭐⭐⭐ | Problemi complessi, soluzioni non banali |

---

## SETTIMANA 1: Fondamenti e Sincronizzazione (8 esercizi)

*Obiettivo: Capire cos'è un thread e perché servono i meccanismi di sincronizzazione*

### Giorno 1-2: Creare e Gestire Thread

| # | Esercizio | File | Livello |
|---|-----------|------|---------|
| 1 | Creazione Thread | `modulo01/Esercizio01_CreazioneThread.java` | ⭐ |
| 2 | Runnable | `modulo01/Esercizio02_Runnable.java` | ⭐ |
| 3 | Ciclo di Vita | `modulo01/Esercizio03_ThreadLifecycle.java` | ⭐⭐ |
| 4 | Join e Coordinazione | `modulo01/Esercizio04_JoinECoordinazione.java` | ⭐⭐ |

```
Cosa impari:
├── Creare thread (extends Thread, implements Runnable)
├── Stati: NEW → RUNNABLE → WAITING → TERMINATED
├── Metodi: start(), run(), sleep(), join(), isAlive()
└── Lambda expressions per Runnable
```

### Giorno 3-4: Problemi di Concorrenza

| # | Esercizio | File | Livello |
|---|-----------|------|---------|
| 5 | Race Condition | `modulo02/Esercizio01_RaceCondition.java` | ⭐⭐ |
| 6 | Synchronized | `modulo02/Esercizio02_Synchronized.java` | ⭐⭐ |
| 7 | Lock Espliciti | `modulo02/Esercizio03_Lock.java` | ⭐⭐⭐ |
| 8 | Deadlock | `modulo02/Esercizio04_Deadlock.java` | ⭐⭐⭐ |

```
Cosa impari:
├── Perché i dati condivisi sono pericolosi
├── synchronized (metodi e blocchi)
├── ReentrantLock, lock(), unlock()
└── Identificare e prevenire deadlock
```

---

## SETTIMANA 2: Executor e Collezioni (6 esercizi)

*Obiettivo: Gestione professionale dei thread e strutture dati thread-safe*

### Giorno 1-2: Executor Framework

| # | Esercizio | File | Livello |
|---|-----------|------|---------|
| 9 | ExecutorService | `modulo03/Esercizio01_ExecutorService.java` | ⭐⭐ |
| 10 | Thread Pool | `modulo03/Esercizio02_ThreadPool.java` | ⭐⭐ |
| 11 | Callable e Future | `modulo03/Esercizio03_CallableFuture.java` | ⭐⭐⭐ |
| 12 | ScheduledExecutor | `modulo03/Esercizio04_ScheduledExecutor.java` | ⭐⭐⭐ |

```
Cosa impari:
├── Perché usare pool invece di creare thread
├── Fixed, Cached, Single Thread Pool
├── Callable (restituisce valore) vs Runnable
├── Future.get(), schedule(), scheduleAtFixedRate()
└── shutdown() e awaitTermination()
```

### Giorno 3-4: Collezioni Concorrenti

| # | Esercizio | File | Livello |
|---|-----------|------|---------|
| 13 | Concurrent Collections | `modulo07/Esercizio01_ConcurrentCollections.java` | ⭐⭐⭐ |
| 14 | Atomic Variables | `modulo07/Esercizio02_Atomic.java` | ⭐⭐⭐ |

```
Cosa impari:
├── ConcurrentHashMap vs HashMap
├── CopyOnWriteArrayList
├── BlockingQueue (per produttore-consumatore)
├── AtomicInteger, AtomicLong, AtomicReference
└── Compare-And-Swap (CAS)
```

---

## SETTIMANA 3: Parallelismo Avanzato (7 esercizi)

*Obiettivo: Divide et impera e programmazione asincrona*

### Giorno 1-2: Fork/Join Framework

| # | Esercizio | File | Livello |
|---|-----------|------|---------|
| 15 | Fork/Join Base | `modulo04/Esercizio01_ForkJoinBasics.java` | ⭐⭐⭐ |
| 16 | RecursiveTask Avanzato | `modulo04/Esercizio02_RecursiveTaskAvanzato.java` | ⭐⭐⭐⭐ |
| 17 | Parallel Arrays | `modulo04/Esercizio03_ParallelArrays.java` | ⭐⭐⭐ |

```
Cosa impari:
├── ForkJoinPool e work stealing
├── RecursiveTask (con risultato) e RecursiveAction
├── fork() e join()
├── Soglia di suddivisione ottimale
└── Arrays.parallelSort(), parallelPrefix()
```

### Giorno 3-4: CompletableFuture

| # | Esercizio | File | Livello |
|---|-----------|------|---------|
| 18 | CompletableFuture Base | `modulo05/Esercizio01_CompletableFutureBasics.java` | ⭐⭐⭐ |
| 19 | Composizione | `modulo05/Esercizio02_Composizione.java` | ⭐⭐⭐ |
| 20 | Combinazione | `modulo05/Esercizio03_Combinazione.java` | ⭐⭐⭐⭐ |
| 21 | Error Handling | `modulo05/Esercizio04_ErrorHandling.java` | ⭐⭐⭐⭐ |

```
Cosa impari:
├── supplyAsync(), runAsync()
├── thenApply(), thenAccept(), thenRun()
├── thenCompose() vs thenCombine()
├── allOf(), anyOf()
└── exceptionally(), handle(), whenComplete()
```

---

## SETTIMANA 4: Problemi Classici (4 esercizi)

*Obiettivo: Applicare tutto ciò che hai imparato a problemi reali*

### Giorno 1-4: I Grandi Classici della Concorrenza

| # | Esercizio | File | Livello |
|---|-----------|------|---------|
| 22 | Produttore-Consumatore | `modulo06/Esercizio01_ProduttoreConsumatore.java` | ⭐⭐⭐ |
| 23 | Filosofi a Cena | `modulo06/Esercizio02_FilosofiCena.java` | ⭐⭐⭐⭐ |
| 24 | Reader-Writer | `modulo06/Esercizio03_ReaderWriter.java` | ⭐⭐⭐⭐ |
| 25 | Barbiere Addormentato | `modulo06/Esercizio04_Barbiere.java` | ⭐⭐⭐⭐ |

```
Cosa impari:
├── Pattern Producer-Consumer con BlockingQueue
├── Problema di Dijkstra: evitare deadlock con risorse condivise
├── ReadWriteLock: lettori multipli, scrittore esclusivo
├── Semafori e gestione code con capacità limitata
└── Coordinazione complessa tra thread multipli
```

---

## Riepilogo Visuale

```
╔═══════════════════════════════════════════════════════════════════════════════╗
║                           PERCORSO 4 SETTIMANE                                 ║
╠═══════════════════════════════════════════════════════════════════════════════╣
║                                                                                ║
║  SETTIMANA 1: Fondamenti + Sincronizzazione (8 esercizi)                      ║
║  ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ ║
║  [1]⭐ → [2]⭐ → [3]⭐⭐ → [4]⭐⭐ → [5]⭐⭐ → [6]⭐⭐ → [7]⭐⭐⭐ → [8]⭐⭐⭐    ║
║  Thread  Runnable Lifecycle Join    Race    Sync    Lock     Deadlock         ║
║                                                                                ║
║  SETTIMANA 2: Executor + Collezioni (6 esercizi)                              ║
║  ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ ║
║  [9]⭐⭐ → [10]⭐⭐ → [11]⭐⭐⭐ → [12]⭐⭐⭐ → [13]⭐⭐⭐ → [14]⭐⭐⭐           ║
║  Executor  Pool     Callable   Scheduled  Concurrent  Atomic                  ║
║                                                                                ║
║  SETTIMANA 3: Fork/Join + CompletableFuture (7 esercizi)                      ║
║  ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ ║
║  [15]⭐⭐⭐ → [16]⭐⭐⭐⭐ → [17]⭐⭐⭐ → [18]⭐⭐⭐ → [19]⭐⭐⭐ → [20]⭐⭐⭐⭐ → [21]⭐⭐⭐⭐ ║
║  ForkJoin   Recursive   Arrays    CF Base   Compose  Combine   Errors         ║
║                                                                                ║
║  SETTIMANA 4: Problemi Classici (4 esercizi)                                  ║
║  ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ ║
║  [22]⭐⭐⭐ → [23]⭐⭐⭐⭐ → [24]⭐⭐⭐⭐ → [25]⭐⭐⭐⭐                            ║
║  ProdCons    Filosofi     Reader-Writer  Barbiere                             ║
║                                                                                ║
╚═══════════════════════════════════════════════════════════════════════════════╝
```

---

## Checklist di Completamento

```
SETTIMANA 1 - Fondamenti e Sincronizzazione
[ ] 1.  Creazione Thread
[ ] 2.  Runnable
[ ] 3.  Thread Lifecycle
[ ] 4.  Join e Coordinazione
[ ] 5.  Race Condition
[ ] 6.  Synchronized
[ ] 7.  Lock
[ ] 8.  Deadlock

SETTIMANA 2 - Executor e Collezioni
[ ] 9.  ExecutorService
[ ] 10. Thread Pool
[ ] 11. Callable e Future
[ ] 12. ScheduledExecutor
[ ] 13. Concurrent Collections
[ ] 14. Atomic Variables

SETTIMANA 3 - Parallelismo Avanzato
[ ] 15. Fork/Join Base
[ ] 16. RecursiveTask Avanzato
[ ] 17. Parallel Arrays
[ ] 18. CompletableFuture Base
[ ] 19. Composizione
[ ] 20. Combinazione
[ ] 21. Error Handling

SETTIMANA 4 - Problemi Classici
[ ] 22. Produttore-Consumatore
[ ] 23. Filosofi a Cena
[ ] 24. Reader-Writer
[ ] 25. Barbiere Addormentato
```

---

## Tempo Stimato per Settimana

| Settimana | Esercizi | Ore Stimate | Focus |
|-----------|----------|-------------|-------|
| 1 | 8 | 6-8 ore | Basi solide |
| 2 | 6 | 5-6 ore | Strumenti professionali |
| 3 | 7 | 7-8 ore | Tecniche avanzate |
| 4 | 4 | 5-6 ore | Applicazione pratica |
| **Totale** | **25** | **23-28 ore** | |

---

## Consigli per lo Studio

1. **Non saltare esercizi** - Ogni esercizio costruisce sul precedente
2. **2 esercizi al giorno** - Meglio poco ma costante
3. **Esegui più volte** - L'output dei thread può variare (è normale!)
4. **Sperimenta** - Modifica il codice e osserva cosa succede
5. **Leggi la teoria** - I file in `docs/teoria/` spiegano i concetti

---

Buon percorso di apprendimento!
