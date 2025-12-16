# Modulo 2: Sincronizzazione

## Indice
1. [Perché Sincronizzare?](#perché-sincronizzare)
2. [Race Condition](#race-condition)
3. [synchronized](#synchronized)
4. [Lock Espliciti](#lock-espliciti)
5. [Deadlock](#deadlock)
6. [Analogie con la Vita Reale](#analogie-con-la-vita-reale)
7. [FAQ e Misconceptions](#faq-e-misconceptions)
8. [Checklist di Comprensione](#checklist-di-comprensione)

---

## Perché Sincronizzare?

Quando più thread accedono agli stessi dati, possono verificarsi **comportamenti imprevedibili**.

```
SCENARIO: Due thread incrementano un contatore

        contatore = 0

Thread A                    Thread B
────────                    ────────
leggi contatore (0)
                            leggi contatore (0)
incrementa (0+1=1)
                            incrementa (0+1=1)
scrivi contatore (1)
                            scrivi contatore (1)

        contatore = 1  ← SBAGLIATO! Dovrebbe essere 2!
```

Il problema: `contatore++` sembra atomico ma in realtà sono **3 operazioni**:
1. LEGGI il valore dalla memoria
2. INCREMENTA il valore
3. SCRIVI il nuovo valore in memoria

---

## Race Condition

Una **race condition** si verifica quando il risultato dipende dall'ordine di esecuzione dei thread.

### Visualizzazione: La Corsa Critica

```
                    ┌─────────────────────────────────────────┐
                    │           MEMORIA CONDIVISA             │
                    │              counter = 5                │
                    └─────────────────────────────────────────┘
                                      ▲
                           ┌──────────┴──────────┐
                           │                     │
                    ┌──────┴──────┐       ┌──────┴──────┐
                    │  Thread A   │       │  Thread B   │
                    │             │       │             │
                    │ 1. Legge 5  │       │ 1. Legge 5  │
                    │ 2. Calcola 6│       │ 2. Calcola 6│
                    │ 3. Scrive 6 │       │ 3. Scrive 6 │
                    └─────────────┘       └─────────────┘

                    RISULTATO: counter = 6 (doveva essere 7!)
```

### Tipi di Race Condition

#### 1. Check-Then-Act

```java
// PERICOLOSO!
if (mappa.containsKey(key)) {      // CHECK
    return mappa.get(key);          // ACT - la chiave potrebbe non esserci più!
}
```

```
Thread A                         Thread B
────────────────────────────────────────────────────
containsKey("x") → true
                                 remove("x")
get("x") → null ← BUG!
```

#### 2. Read-Modify-Write

```java
// PERICOLOSO!
counter++;  // Legge, modifica, scrive - NON atomico!
```

#### 3. Pubblicazione Non Sicura

```java
// PERICOLOSO!
class Holder {
    int value;
    Holder(int v) { this.value = v; }
}

// Thread A
holder = new Holder(42);

// Thread B potrebbe vedere:
// - holder == null
// - holder.value == 0 (non ancora inizializzato!)
// - holder.value == 42 (corretto)
```

---

## synchronized

La parola chiave `synchronized` garantisce **mutua esclusione**: solo un thread alla volta può eseguire codice sincronizzato sullo stesso oggetto.

### Come Funziona: Il Concetto di Monitor

```
┌─────────────────────────────────────────────────────────────┐
│                      OGGETTO JAVA                           │
│  ┌─────────────────────────────────────────────────────┐   │
│  │                    MONITOR                           │   │
│  │  ┌─────────┐                                        │   │
│  │  │  LOCK   │  ← Solo 1 thread può possederlo        │   │
│  │  └─────────┘                                        │   │
│  │                                                     │   │
│  │  ┌─────────────────────────────────────────────┐   │   │
│  │  │           WAIT SET (coda)                    │   │   │
│  │  │  Thread in attesa di acquisire il lock      │   │   │
│  │  └─────────────────────────────────────────────┘   │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### Tre Modi di Usare synchronized

#### 1. Metodo di Istanza

```java
public synchronized void metodo() {
    // Il lock è su 'this'
}

// Equivalente a:
public void metodo() {
    synchronized(this) {
        // ...
    }
}
```

#### 2. Metodo Statico

```java
public static synchronized void metodoStatico() {
    // Il lock è su NomeClasse.class
}

// Equivalente a:
public static void metodoStatico() {
    synchronized(NomeClasse.class) {
        // ...
    }
}
```

#### 3. Blocco Synchronized

```java
public void metodo() {
    // codice non sincronizzato

    synchronized(lockObject) {
        // sezione critica
    }

    // altro codice non sincronizzato
}
```

### Visualizzazione del Lock

```
SENZA synchronized:
┌──────────────────────────────────────────────────────────┐
│ Thread A: ───────[leggi]──[modifica]──[scrivi]────────►  │
│ Thread B: ─────[leggi]──[modifica]──[scrivi]──────────►  │
│                    ↑                                     │
│              INTERLEAVING! Race condition!               │
└──────────────────────────────────────────────────────────┘

CON synchronized:
┌──────────────────────────────────────────────────────────┐
│ Thread A: ───────┃ [leggi][modifica][scrivi] ┃──────────►│
│ Thread B: ───────╳─────────────────────────────┃ [l][m][s] ┃►│
│                  │                             │          │
│           B bloccato                     B ottiene lock   │
│           (BLOCKED)                                       │
└──────────────────────────────────────────────────────────┘
```

### Proprietà di synchronized

1. **Mutua Esclusione**: Un solo thread alla volta
2. **Visibilità**: I cambiamenti sono visibili agli altri thread
3. **Reentrant**: Lo stesso thread può riacquisire lo stesso lock

```java
// Reentrant: funziona senza deadlock!
synchronized void metodo1() {
    metodo2();  // Stesso lock, stesso thread → OK
}

synchronized void metodo2() {
    // ...
}
```

---

## Lock Espliciti

`java.util.concurrent.locks` offre più controllo rispetto a `synchronized`.

### ReentrantLock

```java
Lock lock = new ReentrantLock();

lock.lock();
try {
    // sezione critica
} finally {
    lock.unlock();  // SEMPRE nel finally!
}
```

### Vantaggi di Lock Espliciti

```
┌────────────────────────────────────────────────────────────┐
│  SYNCHRONIZED                  │  LOCK ESPLICITO           │
├────────────────────────────────┼───────────────────────────┤
│  ✗ Blocca sempre              │  ✓ tryLock() non blocca   │
│  ✗ Nessun timeout             │  ✓ tryLock(timeout)       │
│  ✗ Non interrompibile         │  ✓ lockInterruptibly()    │
│  ✗ Sempre non-fair            │  ✓ Opzione fairness       │
│  ✓ Sintassi semplice          │  ✗ Più verboso            │
│  ✓ Rilascio automatico        │  ✗ Devi chiamare unlock() │
└────────────────────────────────┴───────────────────────────┘
```

### tryLock(): Tentativo Non Bloccante

```java
if (lock.tryLock()) {
    try {
        // Ho il lock, lavoro
    } finally {
        lock.unlock();
    }
} else {
    // Lock non disponibile, faccio altro
}
```

### ReadWriteLock

Ottimizzazione quando le letture sono più frequenti delle scritture.

```
┌─────────────────────────────────────────────────────────────┐
│                    ReadWriteLock                            │
├─────────────────────────────────────────────────────────────┤
│  READ LOCK:                                                 │
│    • Multipli lettori contemporaneamente ✓                  │
│    • Bloccato se c'è uno scrittore                         │
│                                                             │
│  WRITE LOCK:                                                │
│    • Un solo scrittore alla volta                          │
│    • Bloccato se ci sono lettori o altri scrittori         │
└─────────────────────────────────────────────────────────────┘

Lettori:  ████  ████  ████     (paralleli)
                         │
                         ▼
Scrittore:              ████   (esclusivo)
                              │
                              ▼
Lettori:                     ████  ████  (paralleli)
```

---

## Deadlock

Un **deadlock** si verifica quando due o più thread si bloccano a vicenda, ognuno in attesa di una risorsa detenuta dall'altro.

### Visualizzazione del Deadlock

```
        Thread A                    Thread B
        ────────                    ────────

        acquisisce Lock1            acquisisce Lock2
             │                           │
             ▼                           ▼
        ┌────────┐                 ┌────────┐
        │ Lock1  │                 │ Lock2  │
        │(owned) │                 │(owned) │
        └────────┘                 └────────┘
             │                           │
             │   vuole Lock2             │   vuole Lock1
             │         │                 │         │
             ▼         ▼                 ▼         ▼
        ╔═══════════════════════════════════════════╗
        ║            DEADLOCK!                      ║
        ║   A aspetta B, B aspetta A               ║
        ║   Nessuno può procedere                  ║
        ╚═══════════════════════════════════════════╝
```

### Le 4 Condizioni del Deadlock (Coffman)

Tutte e 4 devono essere vere per avere deadlock:

```
┌────────────────────────────────────────────────────────────┐
│ 1. MUTUA ESCLUSIONE                                        │
│    Le risorse non sono condivisibili                       │
├────────────────────────────────────────────────────────────┤
│ 2. HOLD AND WAIT                                           │
│    Un thread detiene risorse mentre ne aspetta altre       │
├────────────────────────────────────────────────────────────┤
│ 3. NO PREEMPTION                                           │
│    Le risorse non possono essere tolte forzatamente        │
├────────────────────────────────────────────────────────────┤
│ 4. CIRCULAR WAIT                                           │
│    Esiste una catena circolare di attese                   │
└────────────────────────────────────────────────────────────┘
```

### Strategie di Prevenzione

#### 1. Ordinamento dei Lock (Rompe Circular Wait)

```java
// SBAGLIATO - può causare deadlock
void trasferisci(Conto da, Conto a) {
    synchronized(da) {
        synchronized(a) {
            // trasferimento
        }
    }
}

// CORRETTO - ordina per ID
void trasferisci(Conto da, Conto a) {
    Conto primo = da.id < a.id ? da : a;
    Conto secondo = da.id < a.id ? a : da;

    synchronized(primo) {
        synchronized(secondo) {
            // trasferimento
        }
    }
}
```

#### 2. tryLock con Timeout (Rompe No Preemption)

```java
while (true) {
    if (lock1.tryLock(100, TimeUnit.MILLISECONDS)) {
        try {
            if (lock2.tryLock(100, TimeUnit.MILLISECONDS)) {
                try {
                    // Lavoro
                    return;
                } finally {
                    lock2.unlock();
                }
            }
        } finally {
            lock1.unlock();
        }
    }
    // Pausa e riprova
    Thread.sleep(random.nextInt(100));
}
```

#### 3. Lock Singolo (Rompe Hold and Wait)

```java
// Usa un solo lock per risorse correlate
private final Object transferLock = new Object();

void trasferisci(Conto da, Conto a) {
    synchronized(transferLock) {  // Un solo lock
        da.preleva(importo);
        a.deposita(importo);
    }
}
```

---

## Analogie con la Vita Reale

### Analogia 1: Il Bagno dell'Ufficio

```
╔══════════════════════════════════════════════════════════╗
║                    🚻 BAGNO (risorsa)                    ║
║                                                          ║
║   SERRATURA = synchronized                               ║
║   ─────────────────────────────────────                  ║
║   Persona A entra, chiude a chiave (acquisisce lock)     ║
║   Persona B arriva, trova chiuso (BLOCKED)               ║
║   Persona A esce, apre (rilascia lock)                  ║
║   Persona B entra (acquisisce lock)                      ║
╚══════════════════════════════════════════════════════════╝
```

### Analogia 2: Il Ponte Stretto

```
RACE CONDITION = Due macchine sul ponte stretto
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        🚗→              ←🚙
         \    CRASH!    /
          ═══════════════

SYNCHRONIZED = Semaforo al ponte
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
   🚗→  🟢            🔴  🚙
         ═══════════════
   (uno alla volta, niente crash)
```

### Analogia 3: Deadlock al Ristorante

```
╔════════════════════════════════════════════════════════════╗
║  🍝 CENA A DUE (Deadlock dei Filosofi semplificato)        ║
║                                                            ║
║     Mario                              Luigi               ║
║       👨                                 👨                ║
║        │                                 │                 ║
║   Ha la forchetta              Ha il coltello              ║
║   Vuole il coltello            Vuole la forchetta          ║
║        │                                 │                 ║
║        └──────────┬──────────────────────┘                 ║
║                   │                                        ║
║             NESSUNO MANGIA!                                ║
║               (DEADLOCK)                                   ║
╚════════════════════════════════════════════════════════════╝
```

---

## FAQ e Misconceptions

### ❓ "synchronized è sempre lento?"

**Dipende!** Le JVM moderne ottimizzano molto:
- **Biased locking**: Se un solo thread usa il lock, quasi zero overhead
- **Lock elision**: Se il JIT capisce che non serve, elimina il lock
- **Lock coarsening**: Unisce lock vicini

### ❓ "Devo sincronizzare anche le letture?"

**SÌ!** Senza sincronizzazione:
- Potresti leggere valori parzialmente scritti
- Potresti non vedere gli aggiornamenti (caching CPU)

```java
// SBAGLIATO
class Counter {
    int value;
    synchronized void increment() { value++; }
    int get() { return value; }  // NON sincronizzato!
}

// CORRETTO
class Counter {
    int value;
    synchronized void increment() { value++; }
    synchronized int get() { return value; }
}
```

### ❓ "volatile sostituisce synchronized?"

**NO!** `volatile` garantisce solo visibilità, non atomicità.

```java
volatile int counter = 0;

// Thread A
counter++;  // NON ATOMICO anche con volatile!

// Thread B
counter++;  // RACE CONDITION!
```

### ❓ "Posso sincronizzare su null?"

**NO!** Lancia `NullPointerException`.

```java
Object lock = null;
synchronized(lock) {  // ❌ NullPointerException!
    // ...
}
```

### ❓ "Meglio sincronizzare su this o su un oggetto dedicato?"

**Oggetto dedicato** è più sicuro:

```java
// RISCHIOSO: altri potrebbero sincronizzare su 'this'
public synchronized void metodo() { }

// MIGLIORE: lock privato, controllo totale
private final Object lock = new Object();
public void metodo() {
    synchronized(lock) { }
}
```

---

## Checklist di Comprensione

Prima di passare al Modulo 3, assicurati di saper rispondere a:

- [ ] Cos'è una race condition e come si verifica?
- [ ] Qual è la differenza tra `synchronized` e `Lock`?
- [ ] Quali sono le 4 condizioni del deadlock?
- [ ] Come si previene un deadlock?
- [ ] Perché `volatile` non sostituisce `synchronized`?
- [ ] Cosa significa che un lock è "reentrant"?
- [ ] Quando usare `ReadWriteLock`?

---

## Esercizi Consigliati

1. **Base**: Crea un contatore thread-safe con synchronized
2. **Intermedio**: Implementa trasferimento tra conti senza deadlock
3. **Avanzato**: Crea un deadlock intenzionale e poi risolvilo

---

➡️ **Prossimo**: [Modulo 3 - ExecutorService](modulo03_executor.md)
