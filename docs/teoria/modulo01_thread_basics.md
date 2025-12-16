# Modulo 1: Thread Basics

## Indice
1. [Cos'è un Thread?](#cosè-un-thread)
2. [Come Java Gestisce i Thread](#come-java-gestisce-i-thread)
3. [Cos'è Runnable?](#cosè-runnable)
4. [Thread vs Processo](#thread-vs-processo)
5. [Creare Thread in Java](#creare-thread-in-java)
6. [Ciclo di Vita del Thread](#ciclo-di-vita-del-thread)
7. [Coordinazione con join()](#coordinazione-con-join)
8. [Analogie con la Vita Reale](#analogie-con-la-vita-reale)
9. [FAQ e Misconceptions](#faq-e-misconceptions)
10. [Checklist di Comprensione](#checklist-di-comprensione)

---

## Cos'è un Thread?

Un **thread** è la più piccola unità di esecuzione schedulabile dal sistema operativo. Puoi pensarlo come un "flusso di esecuzione" all'interno di un programma.

In parole semplici: **un thread è un lavoratore che esegue istruzioni**. Ogni programma Java ha almeno un thread (il "main thread") che parte quando lanci l'applicazione.

```
╔═══════════════════════════════════════════════════════════╗
║                      PROCESSO                              ║
║  ┌─────────────────────────────────────────────────────┐  ║
║  │                    HEAP (condiviso)                  │  ║
║  │    Oggetti, Array, Variabili di istanza             │  ║
║  └─────────────────────────────────────────────────────┘  ║
║                                                           ║
║  ┌─────────┐    ┌─────────┐    ┌─────────┐              ║
║  │ Thread 1│    │ Thread 2│    │ Thread 3│              ║
║  │ ┌─────┐ │    │ ┌─────┐ │    │ ┌─────┐ │              ║
║  │ │Stack│ │    │ │Stack│ │    │ │Stack│ │              ║
║  │ └─────┘ │    │ └─────┘ │    │ └─────┘ │              ║
║  │   PC    │    │   PC    │    │   PC    │              ║
║  └─────────┘    └─────────┘    └─────────┘              ║
╚═══════════════════════════════════════════════════════════╝

PC = Program Counter (puntatore all'istruzione corrente)
```

### Cosa ha ogni Thread:
- **Stack proprio**: variabili locali, chiamate a metodi
- **Program Counter proprio**: dove si trova nell'esecuzione
- **Stato proprio**: NEW, RUNNABLE, BLOCKED, etc.

### Cosa condividono i Thread:
- **Heap**: tutti gli oggetti
- **Codice**: le classi del programma
- **Risorse**: file aperti, connessioni

---

## Come Java Gestisce i Thread

### Il Modello di Threading di Java

Java utilizza **thread nativi** (dal Java 1.2 in poi), il che significa che ogni thread Java corrisponde a un thread del sistema operativo.

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           LA TUA APPLICAZIONE JAVA                       │
│                                                                          │
│    new Thread(() -> {...}).start()                                       │
│                    │                                                     │
│                    ▼                                                     │
├─────────────────────────────────────────────────────────────────────────┤
│                              JVM (Java Virtual Machine)                  │
│                                                                          │
│    ┌──────────────────────────────────────────────────────────────┐     │
│    │  Thread Scheduler della JVM                                   │     │
│    │  • Richiede al SO di creare un thread nativo                 │     │
│    │  • Gestisce la mappatura Thread Java ↔ Thread nativo         │     │
│    │  • NON decide quando eseguire (lo fa il SO)                  │     │
│    └──────────────────────────────────────────────────────────────┘     │
│                    │                                                     │
│                    ▼                                                     │
├─────────────────────────────────────────────────────────────────────────┤
│                         SISTEMA OPERATIVO                                │
│                                                                          │
│    ┌──────────────────────────────────────────────────────────────┐     │
│    │  Scheduler del SO (Linux, Windows, macOS)                    │     │
│    │  • Decide QUALE thread eseguire                              │     │
│    │  • Decide QUANDO fare context switch                         │     │
│    │  • Assegna thread alle CPU disponibili                       │     │
│    └──────────────────────────────────────────────────────────────┘     │
│                    │                                                     │
│                    ▼                                                     │
├─────────────────────────────────────────────────────────────────────────┤
│                              HARDWARE (CPU)                              │
│                                                                          │
│         Core 1              Core 2              Core 3              ...  │
│       ┌────────┐          ┌────────┐          ┌────────┐                │
│       │Thread A│          │Thread B│          │Thread C│                │
│       └────────┘          └────────┘          └────────┘                │
└─────────────────────────────────────────────────────────────────────────┘
```

### Cosa Succede Quando Chiami start()

```java
Thread t = new Thread(() -> System.out.println("Ciao!"));
t.start();  // Cosa succede qui dentro?
```

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     SEQUENZA DI EVENTI: t.start()                        │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  1. JAVA: Verifica che il thread sia in stato NEW                        │
│           (se già avviato → IllegalThreadStateException)                 │
│                    │                                                     │
│                    ▼                                                     │
│  2. JVM: Chiama il metodo nativo start0()                                │
│           (codice C/C++ dentro la JVM)                                   │
│                    │                                                     │
│                    ▼                                                     │
│  3. JVM NATIVA: Richiede al SO di creare un nuovo thread                 │
│           Linux: pthread_create()                                        │
│           Windows: CreateThread()                                        │
│                    │                                                     │
│                    ▼                                                     │
│  4. SO: Alloca risorse per il nuovo thread:                              │
│           • Stack (~1MB di memoria)                                      │
│           • Struttura dati per gestire il thread                         │
│           • Aggiunge il thread alla coda di scheduling                   │
│                    │                                                     │
│                    ▼                                                     │
│  5. SO: Quando lo scheduler lo decide, assegna il thread a una CPU       │
│                    │                                                     │
│                    ▼                                                     │
│  6. CPU: Inizia a eseguire il metodo run() del thread                    │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### Il Time Slicing (Condivisione del Tempo)

Con più thread che CPU, il sistema operativo usa il **time slicing**: ogni thread riceve una "fetta" di tempo CPU, poi viene sospeso per far spazio agli altri.

```
                          TEMPO →
    ┌────────────────────────────────────────────────────────────┐
    │                     CPU con 1 CORE                          │
    ├────────────────────────────────────────────────────────────┤
    │                                                             │
    │  Thread 1: ████░░░░████░░░░████░░░░                        │
    │  Thread 2: ░░░░████░░░░████░░░░████                        │
    │                                                             │
    │            │←──→│                                           │
    │          Time Slice                                         │
    │          (~10-100ms)                                        │
    │                                                             │
    │  ████ = in esecuzione    ░░░░ = in attesa                  │
    └────────────────────────────────────────────────────────────┘

    ┌────────────────────────────────────────────────────────────┐
    │                     CPU con 2 CORE                          │
    ├────────────────────────────────────────────────────────────┤
    │                                                             │
    │  Core 1 → Thread 1: ████████████████████████               │
    │  Core 2 → Thread 2: ████████████████████████               │
    │                                                             │
    │  Con 2 thread e 2 core → parallelismo REALE!               │
    └────────────────────────────────────────────────────────────┘
```

### Perché Non Puoi Prevedere l'Ordine di Esecuzione

Lo **scheduler del sistema operativo** decide quando ogni thread viene eseguito. Questo dipende da:
- Carico del sistema
- Priorità dei processi
- Numero di CPU disponibili
- Algoritmo di scheduling del SO

```java
// Questo codice può stampare in QUALSIASI ordine!
Thread t1 = new Thread(() -> System.out.println("A"));
Thread t2 = new Thread(() -> System.out.println("B"));
Thread t3 = new Thread(() -> System.out.println("C"));

t1.start();
t2.start();
t3.start();

// Output possibili: ABC, ACB, BAC, BCA, CAB, CBA (tutti validi!)
```

### Costo di Creazione di un Thread

Creare un thread non è gratis:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    COSTO DI new Thread().start()                         │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  • MEMORIA: ~1 MB per lo stack (configurabile con -Xss)                 │
│                                                                          │
│  • TEMPO: ~0.1-1 ms per creazione                                       │
│                                                                          │
│  • OVERHEAD SO: strutture dati kernel, context switching                │
│                                                                          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  Per questo motivo, in applicazioni reali si usano:                     │
│                                                                          │
│  → Thread Pool (riutilizzo dei thread) - vedi Modulo 3                  │
│  → Virtual Threads (Java 21+) - molto più leggeri                       │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## Cos'è Runnable?

### Definizione

`Runnable` è un'**interfaccia funzionale** di Java che rappresenta un **compito da eseguire**. Non è un thread, ma **le istruzioni che un thread deve eseguire**.

```java
// Definizione dell'interfaccia Runnable (nel package java.lang)
@FunctionalInterface
public interface Runnable {
    void run();  // Un solo metodo: il codice da eseguire
}
```

### L'Analogia: Ricetta vs Cuoco

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         RUNNABLE vs THREAD                               │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│   RUNNABLE = LA RICETTA                    THREAD = IL CUOCO            │
│   ┌─────────────────────┐                  ┌─────────────────────┐      │
│   │ 📋 Ricetta Torta    │                  │ 👨‍🍳 Cuoco Mario     │      │
│   │                     │                  │                     │      │
│   │ 1. Mescola farina   │   ───────►      │ Esegue le istruzioni│      │
│   │ 2. Aggiungi uova    │   (il cuoco     │ della ricetta       │      │
│   │ 3. Cuoci a 180°     │    segue la     │                     │      │
│   │                     │    ricetta)     │                     │      │
│   └─────────────────────┘                  └─────────────────────┘      │
│                                                                          │
│   • La ricetta non cucina da sola         • Il cuoco esegue             │
│   • È solo un insieme di istruzioni       • È chi fa il lavoro          │
│   • Può essere data a qualsiasi cuoco     • Può eseguire qualsiasi      │
│                                             ricetta                      │
│                                                                          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│   IN JAVA:                                                               │
│                                                                          │
│   Runnable ricetta = () -> {              Thread cuoco = new Thread(    │
│       System.out.println("Mescola");            ricetta  // ← la ricetta│
│       System.out.println("Cuoci");        );                             │
│   };                                      cuoco.start(); // inizia!     │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### Perché Separare Runnable da Thread?

La separazione tra **cosa fare** (Runnable) e **chi lo fa** (Thread) è un principio fondamentale:

```
┌─────────────────────────────────────────────────────────────────────────┐
│              SEPARAZIONE DELLE RESPONSABILITÀ                            │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│   SENZA SEPARAZIONE (extends Thread):                                    │
│   ┌─────────────────────────────────┐                                   │
│   │ class MioThread extends Thread  │                                   │
│   │                                 │  ← La classe È un thread          │
│   │   void run() { ... }            │  ← E contiene anche il codice     │
│   │                                 │                                   │
│   └─────────────────────────────────┘                                   │
│   Problemi:                                                              │
│   ✗ Non puoi estendere altre classi (Java: singola ereditarietà)        │
│   ✗ Accoppiamento forte tra task e esecutore                            │
│   ✗ Non riutilizzabile con thread pool                                  │
│                                                                          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│   CON SEPARAZIONE (implements Runnable):                                 │
│   ┌──────────────────────┐    ┌──────────────────────┐                  │
│   │ class MioTask        │    │ Thread               │                  │
│   │ implements Runnable  │    │                      │                  │
│   │                      │───►│ new Thread(mioTask)  │                  │
│   │   void run() {...}   │    │                      │                  │
│   └──────────────────────┘    └──────────────────────┘                  │
│                                        │                                 │
│   Lo stesso task può essere eseguito:  ▼                                │
│   ┌──────────────────────────────────────────────────────────┐          │
│   │ • Da un Thread diretto: new Thread(task).start()         │          │
│   │ • Da un ThreadPool: executor.submit(task)                │          │
│   │ • Da un ForkJoinPool: pool.execute(task)                 │          │
│   │ • Manualmente: task.run() (nello stesso thread)          │          │
│   └──────────────────────────────────────────────────────────┘          │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### I Tre Modi per Creare un Runnable

```java
// 1. CLASSE DEDICATA (utile per task complessi con stato)
class DownloadTask implements Runnable {
    private String url;

    public DownloadTask(String url) {
        this.url = url;
    }

    @Override
    public void run() {
        System.out.println("Scaricando: " + url);
        // ... logica di download
    }
}
Runnable task1 = new DownloadTask("http://esempio.com/file.zip");

// 2. CLASSE ANONIMA (utile per task usa-e-getta)
Runnable task2 = new Runnable() {
    @Override
    public void run() {
        System.out.println("Task anonimo in esecuzione");
    }
};

// 3. LAMBDA (il più conciso, preferito in Java moderno)
Runnable task3 = () -> System.out.println("Task lambda in esecuzione");

// Lambda multi-linea
Runnable task4 = () -> {
    System.out.println("Inizio task");
    // ... altre istruzioni
    System.out.println("Fine task");
};
```

### Runnable NON Restituisce Valori

`Runnable` ha un metodo `void run()` - non può restituire risultati.

```java
Runnable task = () -> {
    int risultato = 42;  // Calcolato ma...
    // ...come lo restituisco? Non posso!
};
```

Per restituire valori, usa **Callable<T>** (vedi Modulo 3):

```java
Callable<Integer> task = () -> {
    return 42;  // Ora posso restituire!
};
Future<Integer> futuro = executor.submit(task);
int risultato = futuro.get();  // Ottiene 42
```

### Schema Riassuntivo

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    QUANDO USARE COSA                                     │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  ┌─────────────────────────────────────────────────────────────┐        │
│  │                       RUNNABLE                               │        │
│  │  • Task senza valore di ritorno                             │        │
│  │  • "Fai questo lavoro"                                      │        │
│  │  • Esempio: stampare, salvare file, inviare email           │        │
│  └─────────────────────────────────────────────────────────────┘        │
│                              │                                           │
│                              ▼                                           │
│  ┌─────────────────────────────────────────────────────────────┐        │
│  │                        THREAD                                │        │
│  │  • Esecutore del Runnable                                   │        │
│  │  • "Sono io che faccio il lavoro"                           │        │
│  │  • Risorsa del sistema operativo                            │        │
│  └─────────────────────────────────────────────────────────────┘        │
│                              │                                           │
│                              ▼                                           │
│  ┌─────────────────────────────────────────────────────────────┐        │
│  │                       CALLABLE                               │        │
│  │  • Task CON valore di ritorno (vedi Modulo 3)               │        │
│  │  • "Fai questo lavoro e dammi il risultato"                 │        │
│  │  • Esempio: calcolare, scaricare dati, query database       │        │
│  └─────────────────────────────────────────────────────────────┘        │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## Thread vs Processo

```
┌─────────────────────────────────────────────────────────────────┐
│                         PROCESSO                                 │
│  • Spazio di memoria isolato                                    │
│  • Overhead alto per creazione (~10ms, ~1MB)                    │
│  • Comunicazione costosa (IPC)                                  │
│  • Crash isolato                                                │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                          THREAD                                  │
│  • Memoria condivisa                                            │
│  • Overhead basso per creazione (~1ms, ~1MB stack)              │
│  • Comunicazione diretta (variabili condivise)                  │
│  • Crash può propagarsi                                         │
└─────────────────────────────────────────────────────────────────┘
```

### Analogia: Ristorante

| Concetto | Nel Ristorante | In Java |
|----------|----------------|---------|
| Processo | L'intero ristorante | La JVM |
| Thread | Un cameriere | Un Thread |
| Heap | La cucina (condivisa) | Memoria condivisa |
| Stack | Il blocco note del cameriere | Variabili locali |
| Risorsa condivisa | I tavoli | Oggetti condivisi |

---

## Creare Thread in Java

### Metodo 1: Estendere Thread

```java
class MioThread extends Thread {
    @Override
    public void run() {
        // Codice eseguito nel nuovo thread
        System.out.println("Ciao dal thread!");
    }
}

// Utilizzo:
MioThread t = new MioThread();
t.start();  // NON t.run()!
```

### Metodo 2: Implementare Runnable (PREFERITO)

```java
class MioTask implements Runnable {
    @Override
    public void run() {
        System.out.println("Ciao dal task!");
    }
}

// Utilizzo:
Thread t = new Thread(new MioTask());
t.start();

// Oppure con lambda:
Thread t = new Thread(() -> System.out.println("Ciao!"));
t.start();
```

### Perché Runnable è Meglio?

```
┌────────────────────────────────────────────────────────────┐
│                    EXTENDS THREAD                           │
├────────────────────────────────────────────────────────────┤
│  ✗ Java non supporta ereditarietà multipla                │
│  ✗ La classe È un thread (meno flessibile)                │
│  ✗ Non puoi riutilizzare con ExecutorService              │
└────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────┐
│                  IMPLEMENTS RUNNABLE                        │
├────────────────────────────────────────────────────────────┤
│  ✓ Puoi estendere altre classi                            │
│  ✓ La classe HA un comportamento (più flessibile)         │
│  ✓ Riutilizzabile con ExecutorService                     │
│  ✓ Sintassi lambda concisa                                │
└────────────────────────────────────────────────────────────┘
```

### ⚠️ ERRORE COMUNE: Chiamare run() invece di start()

```java
Thread t = new Thread(() -> System.out.println("Thread: " + Thread.currentThread().getName()));

t.run();    // SBAGLIATO! Esegue nel thread CORRENTE (main)
t.start();  // CORRETTO! Crea nuovo thread e poi chiama run()
```

```
t.run() - SBAGLIATO:
┌──────────────────────────────────────┐
│ main thread                          │
│ ──────────────────────────────────── │
│         │                            │
│         ▼                            │
│    [run() eseguito qui]              │
│         │                            │
│         ▼                            │
│    [continua main]                   │
└──────────────────────────────────────┘

t.start() - CORRETTO:
┌──────────────────────────────────────┐
│ main thread          │ nuovo thread │
│ ─────────────────────│────────────  │
│         │            │              │
│    [start()]────────►│              │
│         │            │ [run()]      │
│         │            │    │         │
│         ▼            │    ▼         │
│    [continua main]   │ [termina]    │
└──────────────────────────────────────┘
```

---

## Ciclo di Vita del Thread

```
                         ┌─────────────────────────────────────┐
                         │                                     │
                         ▼                                     │
┌─────┐  start()  ┌──────────┐                                │
│ NEW │──────────►│ RUNNABLE │◄─────────────────────────┐     │
└─────┘           └────┬─────┘                          │     │
                       │                                │     │
         ┌─────────────┼─────────────┬─────────────┐   │     │
         │             │             │             │   │     │
         ▼             ▼             ▼             │   │     │
   ┌─────────┐  ┌──────────┐  ┌─────────────┐     │   │     │
   │ BLOCKED │  │ WAITING  │  │TIMED_WAITING│     │   │     │
   └────┬────┘  └────┬─────┘  └──────┬──────┘     │   │     │
        │            │               │            │   │     │
        │   lock     │  notify/      │ timeout/   │   │     │
        │ acquired   │  interrupt    │ notify     │   │     │
        │            │               │            │   │     │
        └────────────┴───────────────┴────────────┘   │     │
                                                      │     │
                       run() ends                     │     │
                  ┌────────────────────────────────────┘     │
                  │                                          │
                  ▼                                          │
            ┌────────────┐                                   │
            │ TERMINATED │                                   │
            └────────────┘                                   │
```

### Dettaglio degli Stati

| Stato | Descrizione | Come ci si arriva | Come si esce |
|-------|-------------|-------------------|--------------|
| **NEW** | Thread creato ma non avviato | `new Thread()` | `start()` |
| **RUNNABLE** | In esecuzione o pronto | `start()`, lock acquisito, notify | Blocco, attesa, terminazione |
| **BLOCKED** | In attesa di un lock | Tentativo di entrare in `synchronized` | Lock acquisito |
| **WAITING** | In attesa indefinita | `wait()`, `join()`, `park()` | `notify()`, thread termina |
| **TIMED_WAITING** | In attesa con timeout | `sleep(ms)`, `wait(ms)`, `join(ms)` | Timeout scade, notify |
| **TERMINATED** | Thread terminato | `run()` completa o eccezione | Mai (stato finale) |

### Codice per Osservare gli Stati

```java
Thread t = new Thread(() -> {
    try {
        Thread.sleep(1000);  // TIMED_WAITING
    } catch (InterruptedException e) {}
});

System.out.println(t.getState());  // NEW
t.start();
System.out.println(t.getState());  // RUNNABLE (probabilmente)
Thread.sleep(100);
System.out.println(t.getState());  // TIMED_WAITING
t.join();
System.out.println(t.getState());  // TERMINATED
```

---

## Coordinazione con join()

`join()` permette a un thread di aspettare la terminazione di un altro.

```
SENZA join():
┌────────────────────────────────────────────────────────────┐
│ main:    ════════════════════════════════════►            │
│ thread1:     ════════════════►                            │
│                               │                           │
│                               ▼                           │
│                          (termina)                        │
│                                                           │
│ main continua senza sapere se thread1 ha finito!          │
└────────────────────────────────────────────────────────────┘

CON join():
┌────────────────────────────────────────────────────────────┐
│ main:    ════════╦══════════════════════════════►         │
│                  ║ (bloccato)                             │
│ thread1:     ════╩═══════════►│                           │
│                               │                           │
│                               ▼                           │
│                          (termina)                        │
│                               │                           │
│ main:                         ╠══════════════════►        │
│                               │                           │
│ main riprende DOPO che thread1 è terminato!               │
└────────────────────────────────────────────────────────────┘
```

### Pattern: Fork-Join Manuale

```java
// FORK: avvia task in parallelo
Thread t1 = new Thread(() -> calcolaParte1());
Thread t2 = new Thread(() -> calcolaParte2());
t1.start();
t2.start();

// JOIN: aspetta che tutti completino
t1.join();
t2.join();

// Ora possiamo combinare i risultati
```

### join() con Timeout

```java
t.join(5000);  // Aspetta massimo 5 secondi

if (t.isAlive()) {
    System.out.println("Thread ancora in esecuzione dopo 5s!");
    // Decidi cosa fare: interrompere? continuare?
}
```

---

## Analogie con la Vita Reale

### Analogia 1: La Cucina del Ristorante

```
┌─────────────────────────────────────────────────────────────┐
│                     🍳 CUCINA (Heap)                        │
│                                                             │
│   👨‍🍳 Chef 1        👨‍🍳 Chef 2        👨‍🍳 Chef 3            │
│   (Thread 1)       (Thread 2)       (Thread 3)             │
│      │                │                │                   │
│      │                │                │                   │
│      ▼                ▼                ▼                   │
│   ┌──────┐        ┌──────┐        ┌──────┐                │
│   │Piatto│        │Piatto│        │Piatto│                │
│   │  A   │        │  B   │        │  C   │                │
│   └──────┘        └──────┘        └──────┘                │
│                                                            │
│   🍴 UTENSILI CONDIVISI (risorse)                          │
│   - Se due chef vogliono lo stesso coltello → CONFLITTO!  │
│   - Devono coordinarsi (sincronizzazione)                 │
└─────────────────────────────────────────────────────────────┘
```

### Analogia 2: L'Ufficio Postale

| Concetto | All'Ufficio Postale | In Java |
|----------|---------------------|---------|
| Thread | Impiegato allo sportello | `Thread` |
| Runnable | Le istruzioni su come servire | `Runnable.run()` |
| start() | L'impiegato inizia a lavorare | `thread.start()` |
| join() | Aspettare che un impiegato finisca un compito | `thread.join()` |
| sleep() | Pausa caffè | `Thread.sleep()` |
| Risorsa condivisa | La stampante dell'ufficio | Oggetto condiviso |

### Analogia 3: Il Traffico

```
ESECUZIONE SEQUENZIALE (single thread):
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
   🚗 → → → → 🚗 → → → → 🚗 → → → →
   (una macchina alla volta sulla strada)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

ESECUZIONE PARALLELA (multi thread):
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
   🚗 → → → → → → →     (corsia 1)
   🚗 → → → → → → →     (corsia 2)
   🚗 → → → → → → →     (corsia 3)
   (più macchine contemporaneamente)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

INCROCIO = RISORSA CONDIVISA:
         │
    ─────┼─────  ← Se due auto arrivano insieme
         │          → serve sincronizzazione (semaforo!)
```

---

## FAQ e Misconceptions

### ❓ "Più thread = sempre più veloce?"

**NO!** Dipende da:
- **Numero di CPU**: Con 4 core, oltre 4 thread CPU-bound non aiuta
- **Tipo di lavoro**: I/O-bound beneficia di più thread, CPU-bound no
- **Overhead**: Creare/gestire thread ha un costo

```
CPU con 4 core:

Thread CPU-bound (calcoli):
  4 thread  → ████████████ (velocità ottimale)
  8 thread  → ████████████ (stessa velocità, più overhead!)
  100 thread → █████████   (più lento per context switching!)

Thread I/O-bound (rete, disco):
  4 thread  → ████
  20 thread → ████████████████████ (molto meglio!)
```

### ❓ "Posso riavviare un thread terminato?"

**NO!** Una volta TERMINATED, il thread non può essere riavviato.

```java
Thread t = new Thread(() -> System.out.println("Hello"));
t.start();
t.join();

t.start();  // ❌ IllegalThreadStateException!

// Soluzione: crea un nuovo Thread
Thread t2 = new Thread(() -> System.out.println("Hello again"));
t2.start();
```

### ❓ "Thread.sleep() rilascia i lock?"

**NO!** `sleep()` non rilascia nessun lock.

```java
synchronized(lock) {
    Thread.sleep(1000);  // Il lock è ANCORA detenuto!
    // Altri thread che vogliono 'lock' sono bloccati
}
```

Per rilasciare il lock mentre si aspetta, usa `wait()`:
```java
synchronized(lock) {
    lock.wait(1000);  // Rilascia il lock durante l'attesa
}
```

### ❓ "Cosa succede se run() lancia un'eccezione?"

Il thread termina silenziosamente (a meno che non imposti un handler).

```java
// Impostare un handler per eccezioni non catturate
thread.setUncaughtExceptionHandler((t, e) -> {
    System.err.println("Thread " + t.getName() + " è crashato: " + e.getMessage());
});
```

### ❓ "Thread daemon vs non-daemon?"

```
NON-DAEMON (default):
  La JVM aspetta che tutti terminino prima di chiudersi

DAEMON:
  La JVM può terminare anche se ci sono daemon attivi
  Utili per task di background (garbage collector, logger)

thread.setDaemon(true);  // PRIMA di start()!
```

---

## Checklist di Comprensione

Prima di passare al Modulo 2, assicurati di saper rispondere a:

- [ ] Qual è la differenza tra `start()` e `run()`?
- [ ] Perché `Runnable` è preferibile a estendere `Thread`?
- [ ] Quali sono i 6 stati di un Thread?
- [ ] Cosa fa `join()` e quando si usa?
- [ ] Cosa succede se due thread accedono alla stessa variabile? (spoiler: Modulo 2!)
- [ ] Thread.sleep() rilascia i lock?
- [ ] Come si gestisce un'eccezione in un thread?

---

## Esercizi Consigliati

1. **Base**: Crea un thread che stampa i numeri da 1 a 10
2. **Intermedio**: Crea 3 thread che stampano numeri, osserva l'interleaving
3. **Avanzato**: Implementa un countdown con più thread che devono sincronizzarsi

---

➡️ **Prossimo**: [Modulo 2 - Sincronizzazione](modulo02_sincronizzazione.md)
