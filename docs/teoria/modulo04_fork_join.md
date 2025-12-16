# Modulo 4: Fork/Join Framework

## Indice
1. [Cos'è il Fork/Join Framework](#cosè-il-forkjoin-framework)
2. [Il Paradigma Divide et Impera](#il-paradigma-divide-et-impera)
3. [Architettura del Framework](#architettura-del-framework)
4. [Work Stealing](#work-stealing)
5. [RecursiveTask vs RecursiveAction](#recursivetask-vs-recursiveaction)
6. [Soglia di Ricorsione](#soglia-di-ricorsione)
7. [Analogie dalla Vita Reale](#analogie-dalla-vita-reale)
8. [Pattern Comuni](#pattern-comuni)
9. [Arrays Paralleli](#arrays-paralleli)
10. [FAQ e Misconceptions](#faq-e-misconceptions)
11. [Checklist di Comprensione](#checklist-di-comprensione)

---

## Cos'è il Fork/Join Framework

Il Fork/Join Framework (Java 7+) è progettato per sfruttare processori multi-core
dividendo automaticamente il lavoro in sottotask che vengono eseguiti in parallelo.

```
┌─────────────────────────────────────────────────────────────────────┐
│                     FORK/JOIN IN SINTESI                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│    FORK = "Dividi il lavoro e assegnalo"                           │
│    JOIN = "Aspetta e combina i risultati"                          │
│                                                                     │
│            ┌──────────────┐                                        │
│            │ TASK GRANDE  │                                        │
│            └──────┬───────┘                                        │
│                   │ fork()                                         │
│           ┌───────┴───────┐                                        │
│           ▼               ▼                                        │
│    ┌──────────┐    ┌──────────┐                                    │
│    │ SubTask1 │    │ SubTask2 │                                    │
│    └────┬─────┘    └────┬─────┘                                    │
│         │               │                                          │
│         ▼               ▼                                          │
│    ┌──────────┐    ┌──────────┐                                    │
│    │Risultato1│    │Risultato2│                                    │
│    └────┬─────┘    └────┬─────┘                                    │
│         │               │ join()                                   │
│         └───────┬───────┘                                          │
│                 ▼                                                   │
│          ┌─────────────┐                                           │
│          │  RISULTATO  │                                           │
│          │   FINALE    │                                           │
│          └─────────────┘                                           │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Il Paradigma Divide et Impera

Il Fork/Join implementa il classico algoritmo "Divide et Impera":

```
┌─────────────────────────────────────────────────────────────────────┐
│                    DIVIDE ET IMPERA                                 │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   1. DIVIDE: Se il problema è troppo grande, dividilo              │
│   2. IMPERA: Risolvi i sottoproblemi (ricorsivamente)              │
│   3. COMBINA: Unisci i risultati parziali                          │
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │               SOMMA ARRAY [1,2,3,4,5,6,7,8]                 │  │
│   └─────────────────────────┬───────────────────────────────────┘  │
│                             │                                       │
│                    È piccolo? NO → DIVIDE                          │
│                             │                                       │
│            ┌────────────────┴────────────────┐                     │
│            ▼                                 ▼                      │
│   ┌─────────────────┐               ┌─────────────────┐            │
│   │  [1,2,3,4]      │               │  [5,6,7,8]      │            │
│   └────────┬────────┘               └────────┬────────┘            │
│            │                                 │                      │
│   È piccolo? NO → DIVIDE            È piccolo? NO → DIVIDE         │
│            │                                 │                      │
│      ┌─────┴─────┐                    ┌─────┴─────┐                │
│      ▼           ▼                    ▼           ▼                │
│   [1,2]       [3,4]                [5,6]       [7,8]               │
│      │           │                    │           │                │
│   È piccolo? SÌ                    È piccolo? SÌ                   │
│      │           │                    │           │                │
│      ▼           ▼                    ▼           ▼                │
│     =3          =7                   =11         =15               │
│      │           │                    │           │                │
│      └─────┬─────┘                    └─────┬─────┘                │
│            ▼                                 ▼                      │
│       3 + 7 = 10                       11 + 15 = 26                │
│            │                                 │                      │
│            └────────────────┬────────────────┘                     │
│                             ▼                                       │
│                      10 + 26 = 36                                  │
│                             │                                       │
│                             ▼                                       │
│                      RISULTATO: 36                                 │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Architettura del Framework

```
┌─────────────────────────────────────────────────────────────────────┐
│                  COMPONENTI FORK/JOIN                               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                    ForkJoinPool                             │  │
│   │  ┌─────────────────────────────────────────────────────┐   │  │
│   │  │  Pool di worker thread (di default = CPU cores)     │   │  │
│   │  │                                                     │   │  │
│   │  │   Worker 0    Worker 1    Worker 2    Worker 3      │   │  │
│   │  │   ┌─────┐     ┌─────┐     ┌─────┐     ┌─────┐      │   │  │
│   │  │   │Queue│     │Queue│     │Queue│     │Queue│      │   │  │
│   │  │   │ [ ] │     │ [ ] │     │ [ ] │     │ [ ] │      │   │  │
│   │  │   │ [ ] │     │ [ ] │     │ [ ] │     │ [ ] │      │   │  │
│   │  │   │ [ ] │     │ [ ] │     │ [ ] │     │ [ ] │      │   │  │
│   │  │   └─────┘     └─────┘     └─────┘     └─────┘      │   │  │
│   │  │      ↑           ↑           ↑           ↑         │   │  │
│   │  │      └───────────┴─────┬─────┴───────────┘         │   │  │
│   │  │                        │                           │   │  │
│   │  │              Work Stealing Queues                  │   │  │
│   │  │              (Deques - Double Ended)               │   │  │
│   │  └─────────────────────────────────────────────────────┘   │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   ┌────────────────────────────────────────┐                       │
│   │         Gerarchia ForkJoinTask         │                       │
│   │                                        │                       │
│   │           ForkJoinTask<V>              │                       │
│   │                  │                     │                       │
│   │        ┌─────────┴─────────┐          │                       │
│   │        ▼                   ▼          │                       │
│   │  RecursiveTask<V>   RecursiveAction   │                       │
│   │  (ritorna valore)   (void, no return) │                       │
│   └────────────────────────────────────────┘                       │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Creazione del Pool

```java
// Pool con numero di thread = processori disponibili (DEFAULT)
ForkJoinPool pool = ForkJoinPool.commonPool();

// Pool custom con 4 thread
ForkJoinPool customPool = new ForkJoinPool(4);

// Pool comune (singleton, condiviso in tutta la JVM)
// Usato automaticamente da parallelStream()
ForkJoinPool.commonPool();
```

---

## Work Stealing

Il "Work Stealing" è l'algoritmo che rende efficiente il Fork/Join:

```
┌─────────────────────────────────────────────────────────────────────┐
│                       WORK STEALING                                 │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   SITUAZIONE INIZIALE:                                             │
│                                                                     │
│   Worker 0           Worker 1           Worker 2           Worker 3│
│   ┌──────┐           ┌──────┐           ┌──────┐          ┌──────┐│
│   │Task A│           │Task E│           │      │          │      ││
│   │Task B│           │Task F│           │      │          │      ││
│   │Task C│           │      │           │      │          │      ││
│   │Task D│           │      │           │      │          │      ││
│   └──────┘           └──────┘           └──────┘          └──────┘│
│      ↑                  ↑                  ↑                  ↑    │
│    PIENA            PARZIALE             VUOTA              VUOTA  │
│                                                                     │
│   ─────────────────────────────────────────────────────────────────│
│                                                                     │
│   Worker 2 e 3 sono liberi → "RUBANO" lavoro da altri!            │
│                                                                     │
│   Worker 0           Worker 1           Worker 2           Worker 3│
│   ┌──────┐           ┌──────┐           ┌──────┐          ┌──────┐│
│   │Task A│           │Task E│           │Task D│ ←────────│Task C││
│   │Task B│           │      │           │      │  STOLEN  │      ││
│   │      │           │      │           │      │          │      ││
│   └──────┘           └──────┘           └──────┘          └──────┘│
│      ↑                                      ↑                  ↑   │
│   esegue A                              esegue D           esegue C│
│                                                                     │
│   ─────────────────────────────────────────────────────────────────│
│                                                                     │
│   DETTAGLIO DEQUE (Double-Ended Queue):                            │
│                                                                     │
│   ┌─────────────────────────────────────────┐                      │
│   │              DEQUE del Worker 0         │                      │
│   │                                         │                      │
│   │    BOTTOM                    TOP        │                      │
│   │       ↓                       ↓         │                      │
│   │    ┌─────┬─────┬─────┬─────┬─────┐    │                      │
│   │    │  A  │  B  │  C  │  D  │     │    │                      │
│   │    └─────┴─────┴─────┴─────┴─────┘    │                      │
│   │       ↑                       ↑         │                      │
│   │   Owner preleva          Altri rubano   │                      │
│   │   da BOTTOM              da TOP         │                      │
│   │   (LIFO per owner)       (FIFO steal)   │                      │
│   └─────────────────────────────────────────┘                      │
│                                                                     │
│   VANTAGGI:                                                        │
│   - Bilanciamento automatico del carico                            │
│   - Minima contesa (owner e thief lavorano su estremi opposti)    │
│   - Cache-friendly (owner lavora su dati recenti)                  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## RecursiveTask vs RecursiveAction

```
┌─────────────────────────────────────────────────────────────────────┐
│              RecursiveTask vs RecursiveAction                       │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ┌─────────────────────────────┐  ┌─────────────────────────────┐ │
│   │      RecursiveTask<V>       │  │      RecursiveAction        │ │
│   ├─────────────────────────────┤  ├─────────────────────────────┤ │
│   │                             │  │                             │ │
│   │  RITORNA un valore          │  │  NON ritorna nulla (void)   │ │
│   │                             │  │                             │ │
│   │  Usato per:                 │  │  Usato per:                 │ │
│   │  - Calcoli                  │  │  - Trasformazioni in-place  │ │
│   │  - Ricerche                 │  │  - Effetti collaterali      │ │
│   │  - Aggregazioni             │  │  - Processing batch         │ │
│   │                             │  │                             │ │
│   │  Esempio:                   │  │  Esempio:                   │ │
│   │  Somma elementi array       │  │  Incrementa elementi array  │ │
│   │  Conta occorrenze           │  │  Applica filtro immagine    │ │
│   │  Calcola Fibonacci          │  │  Ordina array               │ │
│   │                             │  │                             │ │
│   └─────────────────────────────┘  └─────────────────────────────┘ │
│                                                                     │
│   TEMPLATE RecursiveTask<V>:                                       │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  protected V compute() {                                    │  │
│   │      if (problema è piccolo) {                              │  │
│   │          return risolviDirettamente();                      │  │
│   │      }                                                      │  │
│   │                                                             │  │
│   │      // Divide                                              │  │
│   │      Task left = new Task(primaMeta);                       │  │
│   │      Task right = new Task(secondaMeta);                    │  │
│   │                                                             │  │
│   │      // Fork & Join                                         │  │
│   │      left.fork();           // Esegui in parallelo         │  │
│   │      V rightResult = right.compute();  // Esegui qui       │  │
│   │      V leftResult = left.join();       // Aspetta          │  │
│   │                                                             │  │
│   │      // Combina                                             │  │
│   │      return combina(leftResult, rightResult);               │  │
│   │  }                                                          │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   TEMPLATE RecursiveAction:                                        │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  protected void compute() {                                 │  │
│   │      if (problema è piccolo) {                              │  │
│   │          eseguiDirettamente();                              │  │
│   │          return;                                            │  │
│   │      }                                                      │  │
│   │                                                             │  │
│   │      // Divide e lancia entrambi                            │  │
│   │      invokeAll(                                             │  │
│   │          new Action(primaMeta),                             │  │
│   │          new Action(secondaMeta)                            │  │
│   │      );                                                     │  │
│   │  }                                                          │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Esempio Completo: Somma Array

```java
public class SumTask extends RecursiveTask<Long> {
    private static final int THRESHOLD = 10_000;
    private final long[] array;
    private final int start, end;

    public SumTask(long[] array, int start, int end) {
        this.array = array;
        this.start = start;
        this.end = end;
    }

    @Override
    protected Long compute() {
        int length = end - start;

        // Caso base: problema piccolo
        if (length <= THRESHOLD) {
            long sum = 0;
            for (int i = start; i < end; i++) {
                sum += array[i];
            }
            return sum;
        }

        // Divide
        int mid = start + length / 2;
        SumTask left = new SumTask(array, start, mid);
        SumTask right = new SumTask(array, mid, end);

        // Fork & Join
        left.fork();                    // Esegui left in parallelo
        long rightResult = right.compute();  // Esegui right qui
        long leftResult = left.join();       // Aspetta left

        // Combina
        return leftResult + rightResult;
    }
}

// Uso
ForkJoinPool pool = ForkJoinPool.commonPool();
long[] array = new long[1_000_000];
Long sum = pool.invoke(new SumTask(array, 0, array.length));
```

---

## Soglia di Ricorsione

La scelta della soglia (threshold) è CRITICA per le performance:

```
┌─────────────────────────────────────────────────────────────────────┐
│                    SCELTA DELLA SOGLIA                              │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   SOGLIA TROPPO PICCOLA:                                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   [Array 1M elementi, soglia = 10]                          │  │
│   │                                                             │  │
│   │   → 100.000 task creati!                                    │  │
│   │   → Overhead enorme per gestione task                       │  │
│   │   → Più lento del sequenziale!                              │  │
│   │                                                             │  │
│   │   Task    Task    Task    Task    Task    Task    ...       │  │
│   │   [10]    [10]    [10]    [10]    [10]    [10]              │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   SOGLIA TROPPO GRANDE:                                            │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   [Array 1M elementi, soglia = 500.000]                     │  │
│   │                                                             │  │
│   │   → Solo 2 task!                                            │  │
│   │   → Non sfrutta tutti i core                                │  │
│   │   → Poca parallelizzazione                                  │  │
│   │                                                             │  │
│   │      Task 1 [500K]          Task 2 [500K]                   │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   SOGLIA OTTIMALE:                                                 │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Regola empirica:                                          │  │
│   │   soglia = N / (parallelism * k)                            │  │
│   │                                                             │  │
│   │   dove:                                                     │  │
│   │   - N = dimensione totale                                   │  │
│   │   - parallelism = numero di thread (CPU cores)              │  │
│   │   - k = fattore (tipicamente 4-16)                          │  │
│   │                                                             │  │
│   │   Per array: 10.000 - 100.000 elementi è spesso ottimale   │  │
│   │                                                             │  │
│   │   CONSIGLIO: Fai benchmark per trovare il valore giusto!    │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   GRAFICO PERFORMANCE:                                             │
│                                                                     │
│   Tempo │                                                          │
│    ▲    │    *                                     *               │
│    │    │     *                                  *                  │
│    │    │       *                              *                    │
│    │    │         *                          *                      │
│    │    │           *      OTTIMO          *                        │
│    │    │             *      ▼           *                          │
│    │    │               * * * * * * * *                             │
│    │    │                                                           │
│    │    └──────────────────────────────────────────────► Soglia    │
│    │          10    100   1K   10K   100K  500K                    │
│    │                                                                │
│    │   ◄──Troppi task──►      ◄──Pochi task──►                    │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Analogie dalla Vita Reale

### Analogia 1: Il Ristorante con Pizzeria

```
┌─────────────────────────────────────────────────────────────────────┐
│              FORK/JOIN = PIZZERIA CON MOLTI PIZZAIOLI               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ORDINE: 100 pizze per una festa                                  │
│                                                                     │
│   APPROCCIO FORK/JOIN:                                             │
│                                                                     │
│   ┌──────────────────────────────────────────────────────────────┐ │
│   │                    CAPO PIZZAIOLO                            │ │
│   │                   (Main Thread)                               │ │
│   │                                                              │ │
│   │   "100 pizze sono troppe per me solo!"                       │ │
│   │            │                                                  │ │
│   │            ▼  FORK                                           │ │
│   │   ┌────────┴────────┐                                        │ │
│   │   ▼                 ▼                                        │ │
│   │ 50 pizze         50 pizze                                    │ │
│   │ Pizzaiolo A      Pizzaiolo B                                 │ │
│   │   │                 │                                        │ │
│   │   │  FORK           │  FORK                                  │ │
│   │   ▼                 ▼                                        │ │
│   │ ┌──┴──┐          ┌──┴──┐                                    │ │
│   │ 25   25          25   25                                     │ │
│   │  │    │           │    │                                     │ │
│   │  │    │           │    │                                     │ │
│   │ ┌┴┐  ┌┴┐        ┌┴┐  ┌┴┐    ← Soglia raggiunta!            │ │
│   │ │▓│  │▓│        │▓│  │▓│      (25 pizze = lavoro            │ │
│   │ │▓│  │▓│        │▓│  │▓│       gestibile per uno)           │ │
│   │ └─┘  └─┘        └─┘  └─┘                                     │ │
│   │  │    │           │    │                                     │ │
│   │  └─┬──┘           └─┬──┘                                     │ │
│   │    │                │     JOIN                               │ │
│   │    └───────┬────────┘                                        │ │
│   │            ▼                                                  │ │
│   │       100 PIZZE PRONTE! 🍕                                   │ │
│   └──────────────────────────────────────────────────────────────┘ │
│                                                                     │
│   WORK STEALING:                                                   │
│   Se il Pizzaiolo C finisce prima, va ad aiutare A!               │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Analogia 2: La Squadra di Pulizie

```
┌─────────────────────────────────────────────────────────────────────┐
│            RECURSIVEACTION = SQUADRA DI PULIZIE                     │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   COMPITO: Pulire un palazzo di 8 piani                            │
│                                                                     │
│   ┌─────────────────────────────────────────┐                      │
│   │    CAPOSQUADRA                          │                      │
│   │    "8 piani sono troppi, dividiamo!"    │                      │
│   │                │                        │                      │
│   │         ┌──────┴──────┐                │                      │
│   │         ▼             ▼                │                      │
│   │    Piani 1-4      Piani 5-8           │                      │
│   │    Squadra A      Squadra B           │                      │
│   │         │             │                │                      │
│   │    ┌────┴────┐   ┌────┴────┐          │                      │
│   │    ▼         ▼   ▼         ▼          │                      │
│   │  P1-2     P3-4   P5-6     P7-8        │                      │
│   │   │         │     │         │          │                      │
│   │  ┌┴┐       ┌┴┐   ┌┴┐       ┌┴┐        │                      │
│   │  P1 P2    P3 P4  P5 P6    P7 P8       │  ← Soglia: 1 piano   │
│   │  🧹 🧹    🧹 🧹  🧹 🧹    🧹 🧹       │     = lavoro diretto │
│   │                                        │                      │
│   └─────────────────────────────────────────┘                      │
│                                                                     │
│   RecursiveAction: Non ritorna risultati!                          │
│   I piani vengono semplicemente puliti (side effect).              │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Analogia 3: Il Censimento

```
┌─────────────────────────────────────────────────────────────────────┐
│             RECURSIVETASK = CENSIMENTO NAZIONALE                    │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   COMPITO: Conta la popolazione italiana                           │
│   RITORNA: Un numero (la somma)                                    │
│                                                                     │
│                    ┌─────────────┐                                 │
│                    │   ITALIA    │                                 │
│                    │   ? abitanti│                                 │
│                    └──────┬──────┘                                 │
│              ┌────────────┼────────────┐                           │
│              ▼            ▼            ▼                           │
│         ┌────────┐   ┌────────┐   ┌────────┐                      │
│         │  NORD  │   │ CENTRO │   │  SUD   │                      │
│         └───┬────┘   └───┬────┘   └───┬────┘                      │
│             │            │            │                            │
│        ┌────┼────┐       │       ┌────┼────┐                      │
│        ▼    ▼    ▼       ▼       ▼    ▼    ▼                      │
│      Piem Lomb Ven    Tosc Laz  Camp Sic Cal                      │
│       │    │    │       │   │    │    │   │                       │
│       ▼    ▼    ▼       ▼   ▼    ▼    ▼   ▼                       │
│      4.3  10.0  4.9    3.7  5.8  5.8  5.0  1.9  (milioni)         │
│       │    │    │       │   │    │    │   │                       │
│       └────┴────┼───────┴───┘    └────┴───┘                       │
│                 │                     │                            │
│              19.2M    +    9.5M   + 12.7M                          │
│                 └─────────┬───────────┘                            │
│                           ▼                                        │
│                     TOTALE: 41.4M                                  │
│                                                                     │
│   Ogni "regione" fork-a le sue province,                           │
│   poi join-a i risultati per sommarli!                             │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Pattern Comuni

### Pattern 1: Fork-Right, Compute-Left

```
┌─────────────────────────────────────────────────────────────────────┐
│              PATTERN: FORK-RIGHT, COMPUTE-LEFT                      │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   // Pattern OTTIMALE                                              │
│   left.fork();                  // Lancia left in parallelo        │
│   rightResult = right.compute(); // Esegui right nel thread corrente│
│   leftResult = left.join();     // Aspetta left                    │
│                                                                     │
│   PERCHÉ?                                                          │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Thread corrente                    Worker rubato          │  │
│   │   ┌─────────────────┐               ┌─────────────────┐    │  │
│   │   │ 1. fork(left)   │────────────────▶ esegue left    │    │  │
│   │   │ 2. compute(right)│               │                 │    │  │
│   │   │ 3. join(left)   │◀───────────────│ ritorna result │    │  │
│   │   └─────────────────┘               └─────────────────┘    │  │
│   │                                                             │  │
│   │   Risparmio: 1 fork rispetto a fork-fork-join-join         │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   // Pattern MENO efficiente                                       │
│   left.fork();                                                     │
│   right.fork();               // Fork inutile!                     │
│   rightResult = right.join(); // Il thread corrente aspetta       │
│   leftResult = left.join();                                        │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Pattern 2: InvokeAll

```java
// Per RecursiveAction: usa invokeAll
@Override
protected void compute() {
    if (size <= THRESHOLD) {
        processDirectly();
        return;
    }

    invokeAll(
        new MyAction(firstHalf),
        new MyAction(secondHalf)
    );
    // invokeAll fork-a tutti, poi join-a tutti
}
```

---

## Arrays Paralleli

Java 8+ offre metodi paralleli per array che usano il Fork/Join internamente:

```
┌─────────────────────────────────────────────────────────────────────┐
│                      ARRAYS PARALLELI                               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  Arrays.parallelSort(array)                                 │  │
│   │                                                             │  │
│   │  Input:  [9, 3, 7, 1, 5, 8, 2, 6, 4]                       │  │
│   │                                                             │  │
│   │  Internamente divide l'array:                               │  │
│   │  [9,3,7,1] [5,8,2,6,4]                                     │  │
│   │     ↓           ↓                                           │  │
│   │  [1,3,7,9] [2,4,5,6,8]   ← Ordinamento parallelo           │  │
│   │     ↓           ↓                                           │  │
│   │  [1,2,3,4,5,6,7,8,9]    ← Merge                            │  │
│   │                                                             │  │
│   │  Output: [1, 2, 3, 4, 5, 6, 7, 8, 9]                       │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  Arrays.parallelSetAll(array, i -> i * 2)                   │  │
│   │                                                             │  │
│   │  Inizializza elementi in parallelo:                         │  │
│   │  array[0] = 0*2 = 0                                        │  │
│   │  array[1] = 1*2 = 2   ← Eseguiti simultaneamente!          │  │
│   │  array[2] = 2*2 = 4                                        │  │
│   │  ...                                                        │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  Arrays.parallelPrefix(array, (a, b) -> a + b)              │  │
│   │                                                             │  │
│   │  Calcola somme cumulative in parallelo:                     │  │
│   │                                                             │  │
│   │  Input:  [1, 2, 3, 4, 5]                                   │  │
│   │                                                             │  │
│   │  Output: [1, 3, 6, 10, 15]                                 │  │
│   │           │  │  │   │   │                                   │  │
│   │           1  1+2 +3  +4  +5                                 │  │
│   │                                                             │  │
│   │  Utile per: running totals, moving averages, etc.          │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   QUANDO USARE:                                                    │
│   - parallelSort: array > 8192 elementi (heuristic JDK)           │
│   - parallelSetAll: inizializzazione costosa                       │
│   - parallelPrefix: operazioni associative su grandi array         │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## FAQ e Misconceptions

### ❌ Misconception 1: "Fork/Join è sempre più veloce"

```
┌─────────────────────────────────────────────────────────────────────┐
│   SBAGLIATO: Fork/Join non è sempre la scelta migliore!            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   Fork/Join ha OVERHEAD:                                           │
│   - Creazione task                                                 │
│   - Gestione code                                                  │
│   - Work stealing                                                  │
│   - Join/merge risultati                                           │
│                                                                     │
│   USA Fork/Join SOLO SE:                                           │
│   ✓ Il lavoro è computazionalmente pesante                        │
│   ✓ Può essere diviso in task indipendenti                        │
│   ✓ I dati sono grandi (> migliaia di elementi)                   │
│   ✓ La CPU è il bottleneck (non I/O)                              │
│                                                                     │
│   NON usare per:                                                   │
│   ✗ Operazioni I/O-bound (usa async/completable future)           │
│   ✗ Task piccoli (overhead > beneficio)                           │
│   ✗ Array < 10.000 elementi (di solito)                           │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ❌ Misconception 2: "Devo sempre fare fork() su entrambi i subtask"

```java
// SBAGLIATO ❌
left.fork();
right.fork();
rightResult = right.join();  // Thread corrente aspetta!
leftResult = left.join();

// CORRETTO ✓
left.fork();                    // Solo left in parallelo
rightResult = right.compute();  // Right eseguito qui
leftResult = left.join();       // Aspetta left
```

### ❌ Misconception 3: "ForkJoinPool.commonPool() è sempre sufficiente"

```
┌─────────────────────────────────────────────────────────────────────┐
│   Il common pool è condiviso da TUTTA la JVM!                      │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   Problemi potenziali:                                             │
│   - parallelStream() usa il common pool                            │
│   - CompletableFuture async usa il common pool                     │
│   - Le tue task Fork/Join usano il common pool                     │
│                                                                     │
│   Se una parte della tua app blocca il common pool,                │
│   TUTTO rallenta!                                                  │
│                                                                     │
│   Soluzione: Per task critiche, crea un pool dedicato:             │
│   ForkJoinPool dedicato = new ForkJoinPool(4);                     │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ✓ Best Practices

```
┌─────────────────────────────────────────────────────────────────────┐
│                     BEST PRACTICES                                  │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   1. SOGLIA APPROPRIATA                                            │
│      Benchmark per trovare il valore ottimale                      │
│                                                                     │
│   2. EVITA BLOCCHI NEI TASK                                        │
│      No I/O, no synchronized, no locks                             │
│                                                                     │
│   3. USA IL PATTERN fork-compute-join                              │
│      Non fork-fork-join-join                                       │
│                                                                     │
│   4. TASK BILANCIATI                                               │
│      Dividi in parti uguali quando possibile                       │
│                                                                     │
│   5. VERIFICA IL BENEFICIO                                         │
│      Confronta sempre con versione sequenziale                     │
│                                                                     │
│   6. ATTENZIONE ALLA MEMORIA                                       │
│      Ogni task crea oggetti, GC può diventare un problema          │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Checklist di Comprensione

Prima di procedere al modulo successivo, verifica di saper rispondere:

### Concetti Base
- [ ] Cos'è il paradigma "Divide et Impera"?
- [ ] Qual è la differenza tra fork() e join()?
- [ ] Quando il lavoro viene effettivamente eseguito in parallelo?

### RecursiveTask vs RecursiveAction
- [ ] Quando uso RecursiveTask?
- [ ] Quando uso RecursiveAction?
- [ ] Sai implementare compute() per entrambi?

### Soglia e Performance
- [ ] Perché la soglia è importante?
- [ ] Cosa succede con soglia troppo piccola?
- [ ] Cosa succede con soglia troppo grande?

### Work Stealing
- [ ] Cos'è il work stealing?
- [ ] Perché si usa una deque?
- [ ] Chi "ruba" da dove (top/bottom)?

### Pattern e Best Practice
- [ ] Conosci il pattern "fork-right, compute-left"?
- [ ] Quando usare invokeAll?
- [ ] Sai quando NON usare Fork/Join?

### Arrays Paralleli
- [ ] Cosa fa parallelSort?
- [ ] Cosa fa parallelPrefix?
- [ ] Quando conviene usarli?

---

## Navigazione

| Precedente | Indice | Successivo |
|------------|--------|------------|
| [Modulo 3: ExecutorService](modulo03_executor.md) | [README](../../README.md) | [Modulo 5: CompletableFuture](modulo05_completable_future.md) |
