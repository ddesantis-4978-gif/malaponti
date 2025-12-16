# Modulo 3: ExecutorService e Thread Pools

## Indice
1. [Perché Usare ExecutorService?](#perché-usare-executorservice)
2. [Tipi di Thread Pool](#tipi-di-thread-pool)
3. [Callable e Future](#callable-e-future)
4. [Lifecycle dell'Executor](#lifecycle-dellexecutor)
5. [ScheduledExecutorService](#scheduledexecutorservice)
6. [Analogie con la Vita Reale](#analogie-con-la-vita-reale)
7. [FAQ e Misconceptions](#faq-e-misconceptions)
8. [Checklist di Comprensione](#checklist-di-comprensione)

---

## Perché Usare ExecutorService?

Creare thread manualmente ha diversi problemi:

```
CREAZIONE MANUALE DI THREAD:
┌─────────────────────────────────────────────────────────────┐
│  ❌ Overhead alto (~1ms per creazione, ~1MB stack)         │
│  ❌ Nessun controllo sul numero di thread                  │
│  ❌ Nessun riutilizzo dei thread                           │
│  ❌ Gestione complessa del lifecycle                       │
│  ❌ Difficile ottenere risultati dai task                  │
└─────────────────────────────────────────────────────────────┘

EXECUTOR SERVICE:
┌─────────────────────────────────────────────────────────────┐
│  ✅ Pool di thread riutilizzabili                          │
│  ✅ Controllo sulla dimensione del pool                    │
│  ✅ Gestione automatica delle code di task                 │
│  ✅ Future per ottenere risultati                          │
│  ✅ Shutdown controllato                                   │
└─────────────────────────────────────────────────────────────┘
```

### Architettura dell'Executor Framework

```
┌─────────────────────────────────────────────────────────────────┐
│                         TU (codice)                             │
│                             │                                   │
│                             ▼                                   │
│                    ┌─────────────────┐                          │
│                    │ ExecutorService │                          │
│                    │   submit(task)  │                          │
│                    └────────┬────────┘                          │
│                             │                                   │
│                             ▼                                   │
│                    ┌─────────────────┐                          │
│                    │   WORK QUEUE    │                          │
│                    │ [T1][T2][T3]... │                          │
│                    └────────┬────────┘                          │
│                             │                                   │
│           ┌─────────────────┼─────────────────┐                 │
│           ▼                 ▼                 ▼                 │
│     ┌──────────┐     ┌──────────┐     ┌──────────┐             │
│     │ Worker 1 │     │ Worker 2 │     │ Worker 3 │             │
│     │ (Thread) │     │ (Thread) │     │ (Thread) │             │
│     └──────────┘     └──────────┘     └──────────┘             │
│                                                                 │
│  Workers prendono task dalla coda e li eseguono                │
└─────────────────────────────────────────────────────────────────┘
```

---

## Tipi di Thread Pool

### Factory Methods di Executors

```java
// 1. Fixed Thread Pool
ExecutorService fixed = Executors.newFixedThreadPool(4);

// 2. Cached Thread Pool
ExecutorService cached = Executors.newCachedThreadPool();

// 3. Single Thread Executor
ExecutorService single = Executors.newSingleThreadExecutor();

// 4. Scheduled Thread Pool
ScheduledExecutorService scheduled = Executors.newScheduledThreadPool(2);
```

### Confronto Visuale

```
╔══════════════════════════════════════════════════════════════════╗
║                     FIXED THREAD POOL (4)                        ║
╠══════════════════════════════════════════════════════════════════╣
║  Workers:  [W1] [W2] [W3] [W4]                                   ║
║                                                                  ║
║  Coda:     [T5][T6][T7][T8]...  ← task in attesa                ║
║                                                                  ║
║  ✓ Numero fisso di thread                                       ║
║  ✓ Buono per carichi prevedibili                                ║
║  ✗ Coda illimitata può causare OutOfMemoryError                 ║
╚══════════════════════════════════════════════════════════════════╝

╔══════════════════════════════════════════════════════════════════╗
║                      CACHED THREAD POOL                          ║
╠══════════════════════════════════════════════════════════════════╣
║  Workers:  [W1] [W2] ... [Wn]  ← creati on-demand               ║
║                                                                  ║
║  Coda:     (nessuna - SynchronousQueue)                         ║
║                                                                  ║
║  ✓ Scala automaticamente                                        ║
║  ✓ Thread inattivi terminati dopo 60s                           ║
║  ✗ Può creare troppi thread                                     ║
╚══════════════════════════════════════════════════════════════════╝

╔══════════════════════════════════════════════════════════════════╗
║                    SINGLE THREAD EXECUTOR                        ║
╠══════════════════════════════════════════════════════════════════╣
║  Worker:   [W1]                                                  ║
║                                                                  ║
║  Coda:     [T2][T3][T4]...  ← eseguiti in ordine                ║
║                                                                  ║
║  ✓ Garantisce ordine FIFO                                       ║
║  ✓ Nessuna concorrenza sui task                                 ║
║  ✗ Un solo task alla volta                                      ║
╚══════════════════════════════════════════════════════════════════╝
```

### Quando Usare Quale?

```
┌────────────────────────────────────────────────────────────────┐
│  TIPO DI TASK              │  POOL CONSIGLIATO                 │
├────────────────────────────┼───────────────────────────────────┤
│  CPU-bound (calcoli)       │  FixedThreadPool(numCPU)          │
│  I/O-bound (rete, file)    │  FixedThreadPool(numCPU * 2+)     │
│                            │  o CachedThreadPool               │
│  Task rapidi e frequenti   │  CachedThreadPool                 │
│  Task sequenziali          │  SingleThreadExecutor             │
│  Task schedulati           │  ScheduledThreadPool              │
└────────────────────────────┴───────────────────────────────────┘
```

### ThreadPoolExecutor Custom

```java
ExecutorService custom = new ThreadPoolExecutor(
    4,                      // corePoolSize: thread sempre attivi
    10,                     // maxPoolSize: massimo thread
    60L, TimeUnit.SECONDS,  // keepAlive per thread extra
    new ArrayBlockingQueue<>(100),  // coda limitata
    new ThreadPoolExecutor.CallerRunsPolicy()  // policy se pieno
);
```

```
FLUSSO DI UN TASK NEL ThreadPoolExecutor:
┌─────────────────────────────────────────────────────────────────┐
│                                                                 │
│  submit(task)                                                   │
│       │                                                         │
│       ▼                                                         │
│  ┌─────────────────────┐                                        │
│  │ Thread disponibili  │── SÌ ──► Esegui subito                │
│  │   < corePoolSize?   │                                        │
│  └──────────┬──────────┘                                        │
│             │ NO                                                │
│             ▼                                                   │
│  ┌─────────────────────┐                                        │
│  │   Coda ha spazio?   │── SÌ ──► Aggiungi alla coda           │
│  └──────────┬──────────┘                                        │
│             │ NO                                                │
│             ▼                                                   │
│  ┌─────────────────────┐                                        │
│  │  Thread attivi      │── SÌ ──► Crea nuovo thread            │
│  │   < maxPoolSize?    │                                        │
│  └──────────┬──────────┘                                        │
│             │ NO                                                │
│             ▼                                                   │
│      RejectedExecutionHandler                                   │
│      (abort/discard/caller-runs)                                │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Callable e Future

### Runnable vs Callable

```
┌────────────────────────────────────────────────────────────────┐
│  RUNNABLE                      │  CALLABLE                     │
├────────────────────────────────┼────────────────────────────────┤
│  void run()                    │  V call() throws Exception    │
│  Nessun risultato              │  Restituisce un valore        │
│  Nessuna eccezione checked     │  Può lanciare eccezioni       │
│  execute() o submit()          │  Solo submit()                │
└────────────────────────────────┴────────────────────────────────┘
```

### Future: Il "Segnaposto" del Risultato

```java
Future<Integer> future = executor.submit(() -> {
    Thread.sleep(1000);
    return 42;
});

// Il codice continua, non blocca!
System.out.println("Task sottomesso");

// Quando serve il risultato:
Integer result = future.get();  // Blocca qui fino a completamento
```

```
TIMELINE:
─────────────────────────────────────────────────────────────────►
     │                                              │
  submit()                                       get()
     │                                              │
     ▼                                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ Main:     ════════════════════════════════╦═════════════════►   │
│                                           ║ (bloccato)          │
│ Worker:        ════════════════════════════╝                    │
│                      │                    │                     │
│                   calcola              completa                 │
└─────────────────────────────────────────────────────────────────┘
```

### Metodi di Future

```java
future.get();                    // Blocca indefinitamente
future.get(5, TimeUnit.SECONDS); // Blocca con timeout
future.isDone();                 // Controlla se completato
future.isCancelled();            // Controlla se cancellato
future.cancel(true);             // Tenta di cancellare
```

### invokeAll vs invokeAny

```
invokeAll: Aspetta TUTTI i task
┌─────────────────────────────────────────────────────────────────┐
│  Task 1: ════════════╗                                          │
│  Task 2: ════════════════════╗                                  │
│  Task 3: ════════╗           ║                                  │
│                  ║           ║                                  │
│                  ║           ╚═══════► tutti completati,        │
│                  ║                      ritorna lista Future    │
└─────────────────────────────────────────────────────────────────┘

invokeAny: Aspetta il PRIMO che completa
┌─────────────────────────────────────────────────────────────────┐
│  Task 1: ════════════════════                                   │
│  Task 2: ════════╗                                              │
│  Task 3: ════════════════                                       │
│                  ║                                              │
│                  ╚═══════► primo completato!                    │
│                            ritorna il suo risultato             │
│                            (altri task cancellati)              │
└─────────────────────────────────────────────────────────────────┘
```

---

## Lifecycle dell'ExecutorService

### Diagramma degli Stati

```
                    ┌────────────┐
                    │  RUNNING   │
                    └─────┬──────┘
                          │
                   shutdown()
                          │
                          ▼
                    ┌────────────┐
                    │ SHUTDOWN   │ ← Non accetta nuovi task
                    │            │   Completa quelli in coda
                    └─────┬──────┘
                          │
              tutti i task completati
                          │
                          ▼
                    ┌────────────┐
                    │ TERMINATED │
                    └────────────┘

    In qualsiasi momento:

    shutdownNow() ──────────────► STOP
                                    │
                                    ▼
                              TERMINATED
                              (task in coda ritornati)
```

### Pattern di Shutdown Corretto

```java
executor.shutdown();  // 1. Non accettare nuovi task

try {
    // 2. Aspetta completamento (con timeout)
    if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {

        // 3. Forza chiusura se timeout
        List<Runnable> pending = executor.shutdownNow();
        System.out.println("Task non eseguiti: " + pending.size());

        // 4. Aspetta ancora un po'
        if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
            System.err.println("Executor non terminato!");
        }
    }
} catch (InterruptedException e) {
    executor.shutdownNow();
    Thread.currentThread().interrupt();
}
```

### ⚠️ ERRORE COMUNE: Dimenticare shutdown()

```java
void metodo() {
    ExecutorService exec = Executors.newFixedThreadPool(4);
    exec.submit(() -> System.out.println("Task"));
    // PROBLEMA: niente shutdown()!
}
// I thread del pool sono NON-DAEMON
// Il programma NON TERMINA MAI!
```

---

## ScheduledExecutorService

### Tipi di Scheduling

```java
ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

// 1. Esegui UNA volta dopo delay
scheduler.schedule(task, 5, TimeUnit.SECONDS);

// 2. Esegui periodicamente (rate fisso)
scheduler.scheduleAtFixedRate(task, 0, 1, TimeUnit.SECONDS);

// 3. Esegui periodicamente (delay fisso tra esecuzioni)
scheduler.scheduleWithFixedDelay(task, 0, 1, TimeUnit.SECONDS);
```

### scheduleAtFixedRate vs scheduleWithFixedDelay

```
scheduleAtFixedRate (periodo 1000ms, task dura 300ms):
┌─────────────────────────────────────────────────────────────────┐
│  0ms      1000ms     2000ms     3000ms                          │
│   │         │          │          │                             │
│   ▼         ▼          ▼          ▼                             │
│  [===]     [===]      [===]      [===]                          │
│  300ms     300ms      300ms      300ms                          │
│                                                                 │
│  Periodo FISSO tra gli START                                    │
└─────────────────────────────────────────────────────────────────┘

scheduleWithFixedDelay (delay 1000ms, task dura 300ms):
┌─────────────────────────────────────────────────────────────────┐
│  0ms         1300ms        2600ms        3900ms                 │
│   │            │             │             │                    │
│   ▼            ▼             ▼             ▼                    │
│  [===]        [===]         [===]         [===]                 │
│  300ms        300ms         300ms         300ms                 │
│      │<-1000ms->│                                               │
│                                                                 │
│  Delay FISSO tra FINE e prossimo START                          │
└─────────────────────────────────────────────────────────────────┘
```

---

## Analogie con la Vita Reale

### Analogia 1: La Pizzeria

```
╔══════════════════════════════════════════════════════════════════╗
║                     🍕 PIZZERIA                                  ║
╠══════════════════════════════════════════════════════════════════╣
║                                                                  ║
║   ExecutorService = La pizzeria                                  ║
║   Thread Pool = I pizzaioli                                      ║
║   Work Queue = Ordini in attesa                                  ║
║   Task = Un ordine di pizza                                      ║
║   Future = Lo scontrino con numero ordine                        ║
║                                                                  ║
║   ┌─────────────────────────────────────────────────────────┐   ║
║   │  ORDINI IN ATTESA        PIZZAIOLI                      │   ║
║   │  [🎫][🎫][🎫][🎫]        👨‍🍳 👨‍🍳 👨‍🍳                     │   ║
║   └─────────────────────────────────────────────────────────┘   ║
║                                                                  ║
║   submit(ordine) = Fai un ordine, ricevi scontrino              ║
║   future.get() = Aspetta che la pizza sia pronta                ║
║   shutdown() = "Chiudiamo, finisco questi ordini e basta"       ║
║   shutdownNow() = "Emergenza! Tutti a casa!"                    ║
║                                                                  ║
╚══════════════════════════════════════════════════════════════════╝
```

### Analogia 2: Il Call Center

```
╔══════════════════════════════════════════════════════════════════╗
║                     📞 CALL CENTER                               ║
╠══════════════════════════════════════════════════════════════════╣
║                                                                  ║
║   FixedThreadPool(10) = 10 operatori                            ║
║   "Tutti gli operatori sono occupati, attendere in linea..."    ║
║   → Task in coda!                                                ║
║                                                                  ║
║   CachedThreadPool = "Assumiamo quando serve"                   ║
║   → Nuovo operatore per ogni chiamata (se necessario)           ║
║                                                                  ║
║   SingleThreadExecutor = Solo 1 operatore                       ║
║   → Tutte le chiamate gestite in ordine                         ║
║                                                                  ║
╚══════════════════════════════════════════════════════════════════╝
```

### Analogia 3: L'Ufficio Pubblico

```
╔══════════════════════════════════════════════════════════════════╗
║                     🏛️ UFFICIO PUBBLICO                         ║
╠══════════════════════════════════════════════════════════════════╣
║                                                                  ║
║   submit(pratica) = Presenti la pratica                         ║
║                     Ti danno un NUMERO (Future)                  ║
║                                                                  ║
║   future.isDone() = Guardi il display "Pratica pronta?"        ║
║                                                                  ║
║   future.get() = Aspetti allo sportello finché non chiamano    ║
║                  il tuo numero                                   ║
║                                                                  ║
║   future.get(30, MINUTES) = "Se non è pronta in 30 min,        ║
║                              torno domani"                       ║
║                                                                  ║
║   invokeAny = "Vado all'ufficio più veloce"                    ║
║   invokeAll = "Devo completare TUTTE le pratiche"              ║
║                                                                  ║
╚══════════════════════════════════════════════════════════════════╝
```

---

## FAQ e Misconceptions

### ❓ "Quanti thread nel pool?"

Dipende dal tipo di task:

```
CPU-BOUND (calcoli intensivi):
  threads = numero di CPU
  Più thread = più context switching = più lento!

I/O-BOUND (rete, file, database):
  threads = numero di CPU × 2  (o più)
  I thread passano molto tempo in attesa, quindi più è meglio

FORMULA DI LITTLE:
  threads = CPU × (1 + tempo_attesa / tempo_calcolo)
```

### ❓ "Perché non usare sempre CachedThreadPool?"

Può creare TROPPI thread:

```java
// PERICOLO con CachedThreadPool
for (int i = 0; i < 1_000_000; i++) {
    cached.submit(task);  // Potrebbe creare 1 milione di thread!
}
// OutOfMemoryError!

// SICURO con FixedThreadPool
ExecutorService fixed = Executors.newFixedThreadPool(100);
for (int i = 0; i < 1_000_000; i++) {
    fixed.submit(task);  // Al massimo 100 thread, altri in coda
}
```

### ❓ "Cosa succede se un task lancia eccezione?"

L'eccezione è "silenziosa" con `execute()`:

```java
executor.execute(() -> {
    throw new RuntimeException("Boom!");
});
// Nessuna eccezione visibile! Il thread muore silenziosamente.

// SOLUZIONE: usa submit() e controlla il Future
Future<?> f = executor.submit(() -> {
    throw new RuntimeException("Boom!");
});
f.get();  // ExecutionException con causa RuntimeException
```

### ❓ "Future.get() può bloccare per sempre?"

SÌ! Usa sempre timeout:

```java
// RISCHIOSO
result = future.get();  // Potrebbe bloccare per sempre!

// SICURO
result = future.get(30, TimeUnit.SECONDS);
```

### ❓ "Posso riconfigurare un pool dopo la creazione?"

Con `ThreadPoolExecutor` sì:

```java
ThreadPoolExecutor pool = (ThreadPoolExecutor)
    Executors.newFixedThreadPool(4);

pool.setCorePoolSize(8);
pool.setMaximumPoolSize(16);
```

---

## Checklist di Comprensione

- [ ] Perché usare ExecutorService invece di creare thread manualmente?
- [ ] Qual è la differenza tra i vari tipi di pool?
- [ ] Come si ottiene un risultato da un task asincrono?
- [ ] Qual è il pattern corretto di shutdown?
- [ ] Quando usare `scheduleAtFixedRate` vs `scheduleWithFixedDelay`?
- [ ] Cosa succede se la coda dei task si riempie?
- [ ] Come gestire le eccezioni nei task?

---

➡️ **Prossimo**: [Modulo 4 - Fork/Join Framework](modulo04_fork_join.md)
