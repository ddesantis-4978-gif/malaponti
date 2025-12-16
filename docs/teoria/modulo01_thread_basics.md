# Modulo 1: Thread Basics

## Indice
1. [Cos'è un Thread?](#cosè-un-thread)
2. [Thread vs Processo](#thread-vs-processo)
3. [Creare Thread in Java](#creare-thread-in-java)
4. [Ciclo di Vita del Thread](#ciclo-di-vita-del-thread)
5. [Coordinazione con join()](#coordinazione-con-join)
6. [Analogie con la Vita Reale](#analogie-con-la-vita-reale)
7. [FAQ e Misconceptions](#faq-e-misconceptions)
8. [Checklist di Comprensione](#checklist-di-comprensione)

---

## Cos'è un Thread?

Un **thread** è la più piccola unità di esecuzione schedulabile dal sistema operativo. Puoi pensarlo come un "flusso di esecuzione" all'interno di un programma.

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
