# Esercitazione Concorrenza e Parallelismo in Java

Corso completo di esercitazioni su concorrenza e parallelismo in Java, strutturato in 7 moduli progressivi con scaffolding ricco per l'apprendimento guidato.

## Contenuti

### Modulo 1: Thread Basics
Fondamenti sulla creazione e gestione dei thread.

- **Esercizio 1**: Creazione di Thread (estendere `Thread`)
- **Esercizio 2**: Interfaccia `Runnable` e lambda
- **Esercizio 3**: Ciclo di vita del Thread (stati)
- **Esercizio 4**: `join()` e coordinazione

### Modulo 2: Sincronizzazione
Gestione dell'accesso concorrente alle risorse condivise.

- **Esercizio 1**: Race Condition (identificazione e analisi)
- **Esercizio 2**: `synchronized` (metodi e blocchi)
- **Esercizio 3**: Lock espliciti (`ReentrantLock`, `ReadWriteLock`, `Condition`)
- **Esercizio 4**: Deadlock (rilevamento e prevenzione)

### Modulo 3: ExecutorService e Thread Pools
Gestione efficiente dei thread con gli Executor.

- **Esercizio 1**: `ExecutorService` basics
- **Esercizio 2**: `ThreadPoolExecutor` avanzato
- **Esercizio 3**: `Callable`, `Future` e `invokeAll`/`invokeAny`
- **Esercizio 4**: `ScheduledExecutorService`

### Modulo 4: Fork/Join Framework
Computazioni divide-et-impera parallelizzate.

- **Esercizio 1**: `RecursiveTask` e `RecursiveAction`
- **Esercizio 2**: Algoritmi avanzati (MergeSort, Fibonacci)
- **Esercizio 3**: `Arrays.parallelSort`, `parallelPrefix`, `parallelSetAll`

### Modulo 5: CompletableFuture
Programmazione asincrona moderna e reattiva.

- **Esercizio 1**: Creazione e completamento
- **Esercizio 2**: Composizione (`thenApply`, `thenCompose`)
- **Esercizio 3**: Combinazione (`thenCombine`, `allOf`, `anyOf`)
- **Esercizio 4**: Gestione errori (`exceptionally`, `handle`)

### Modulo 6: Problemi Classici
Implementazione dei problemi fondamentali della concorrenza.

- **Esercizio 1**: Produttore-Consumatore
- **Esercizio 2**: Filosofi a Cena (con soluzioni anti-deadlock)
- **Esercizio 3**: Lettori-Scrittori
- **Esercizio 4**: Barbiere Addormentato

### Modulo 7: Collezioni Concorrenti
Strutture dati thread-safe ad alte prestazioni.

- **Esercizio 1**: `ConcurrentHashMap`, `CopyOnWriteArrayList`, code concorrenti
- **Esercizio 2**: Classi Atomic (`AtomicInteger`, `LongAdder`, `AtomicReference`)

## Struttura del Progetto

```
esercitazione-concorrenza-java/
├── pom.xml
├── README.md
├── src/
│   ├── main/java/it/itis/concurrency/
│   │   ├── modulo01_thread_basics/
│   │   │   ├── Esercizio01_CreazioneThread.java
│   │   │   ├── Esercizio02_Runnable.java
│   │   │   ├── Esercizio03_ThreadLifecycle.java
│   │   │   └── Esercizio04_JoinECoordinazione.java
│   │   ├── modulo02_sincronizzazione/
│   │   │   ├── Esercizio01_RaceCondition.java
│   │   │   ├── Esercizio02_Synchronized.java
│   │   │   ├── Esercizio03_Lock.java
│   │   │   └── Esercizio04_Deadlock.java
│   │   ├── modulo03_executor/
│   │   │   ├── Esercizio01_ExecutorService.java
│   │   │   ├── Esercizio02_ThreadPool.java
│   │   │   ├── Esercizio03_CallableFuture.java
│   │   │   └── Esercizio04_ScheduledExecutor.java
│   │   ├── modulo04_fork_join/
│   │   │   ├── Esercizio01_ForkJoinBasics.java
│   │   │   ├── Esercizio02_RecursiveTaskAvanzato.java
│   │   │   └── Esercizio03_ParallelArrays.java
│   │   ├── modulo05_completable_future/
│   │   │   ├── Esercizio01_CompletableFutureBasics.java
│   │   │   ├── Esercizio02_Composizione.java
│   │   │   ├── Esercizio03_Combinazione.java
│   │   │   └── Esercizio04_ErrorHandling.java
│   │   ├── modulo06_problemi_classici/
│   │   │   ├── Esercizio01_ProduttoreConsumatore.java
│   │   │   ├── Esercizio02_FilosofiCena.java
│   │   │   ├── Esercizio03_ReaderWriter.java
│   │   │   └── Esercizio04_Barbiere.java
│   │   └── modulo07_collezioni_concorrenti/
│   │       ├── Esercizio01_ConcurrentCollections.java
│   │       └── Esercizio02_Atomic.java
│   └── test/java/it/itis/concurrency/
│       └── (test per ogni modulo)
└── docs/
    ├── teoria/
    └── soluzioni/
```

## Requisiti

- **Java 17+** (usa features come record, var, text blocks)
- **Maven 3.8+**

## Setup

```bash
# Clone
git clone https://github.com/cmeducardano/esercitazione-concorrenza-java.git
cd esercitazione-concorrenza-java

# Build
mvn compile

# Esegui un esercizio
mvn exec:java -Dexec.mainClass="it.itis.concurrency.modulo01_thread_basics.Esercizio01_CreazioneThread"
```

## Come Usare gli Esercizi

Ogni file di esercizio contiene:

1. **Teoria**: Spiegazione dettagliata dei concetti
2. **TODO**: Sezioni da completare (cercate `// --- SCRIVI IL TUO CODICE QUI ---`)
3. **Esempi**: Codice funzionante per riferimento
4. **main()**: Metodo per testare le soluzioni

### Workflow Consigliato

1. Leggi la teoria all'inizio di ogni file
2. Studia gli esempi forniti
3. Completa le sezioni TODO
4. Esegui il main() per verificare
5. Sperimenta con variazioni

## Progressione Consigliata

| Settimana | Modulo | Argomenti |
|-----------|--------|-----------|
| 1 | Modulo 1-2 | Thread, Runnable, synchronized, race condition |
| 2 | Modulo 2-3 | Lock, deadlock, ExecutorService |
| 3 | Modulo 4-5 | Fork/Join, CompletableFuture |
| 4 | Modulo 6-7 | Problemi classici, collezioni concorrenti |

## Concetti Chiave per Argomento

### Thread Safety
- Immutabilità
- Confinamento
- Sincronizzazione
- Oggetti thread-safe

### Problemi Comuni
- Race condition
- Deadlock
- Livelock
- Starvation

### Best Practices
- Preferire collezioni concorrenti a sincronizzazione manuale
- Usare `ExecutorService` invece di creare thread manualmente
- Preferire `CompletableFuture` per operazioni asincrone
- Minimizzare la sezione critica

## Risorse Aggiuntive

### Libri
- "Java Concurrency in Practice" - Brian Goetz
- "Concurrent Programming in Java" - Doug Lea

### Documentazione
- [Java Concurrency Tutorial](https://docs.oracle.com/javase/tutorial/essential/concurrency/)
- [java.util.concurrent Javadoc](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/package-summary.html)

## Licenza

MIT License

---

Buono studio e buon coding! 🚀
