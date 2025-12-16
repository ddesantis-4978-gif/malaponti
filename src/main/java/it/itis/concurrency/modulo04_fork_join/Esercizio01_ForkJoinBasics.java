package it.itis.concurrency.modulo04_fork_join;

import java.util.concurrent.*;
import java.util.Arrays;

/**
 * ============================================================================
 * MODULO 4 - ESERCIZIO 1: Fork/Join Framework Basics
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Moduli 1, 2, 3 (Thread, Sync, Executor)              │
 * │ • Conoscere: ExecutorService, Callable, Future                          │
 * │ • Conoscere: ricorsione e algoritmi divide-et-impera                    │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                    COME ESEGUIRE / COSA FARE / VERIFICARE                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  ESECUZIONE: Da IDE (clicca ▶) o Maven:                                  ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo04_fork_join.Esercizio01_ForkJoinBasics"
 * ║                                                                           ║
 * ║  STEPS:                                                                   ║
 * ║  1. Leggi teoria su RecursiveTask vs RecursiveAction                     ║
 * ║  2. Completa SommaArrayTask (1A) - fork()/join() per somma parallela     ║
 * ║  3. Completa TrasformaArrayAction (1B) - senza valore di ritorno         ║
 * ║  4. Sperimenta con soglie diverse (1C) - trova quella ottimale           ║
 * ║                                                                           ║
 * ║  VERIFICA:                                                                ║
 * ║  ✓ 1A: Somma parallela = somma sequenziale, speedup > 1x                 ║
 * ║  ✓ 1B: Array trasformato correttamente (ogni elem * 2)                   ║
 * ║  ✓ 1C: Soglia ~1000-5000 solitamente ottimale per array grandi           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 1A: RecursiveTask - Somma Array ===                  │
 * │ Somma sequenziale: 500500 (tempo: 5ms)                                  │
 * │ Somma parallela:   500500 (tempo: 2ms)                                  │
 * │ Speedup: 2.5x con 4 core                                                │
 * │                                                                         │
 * │ === Test Esercizio 1B: RecursiveAction - Trasforma Array ===            │
 * │ Array originale: [1, 2, 3, 4, 5, ...]                                   │
 * │ Array trasformato: [2, 4, 6, 8, 10, ...] (ogni elemento * 2)            │
 * │                                                                         │
 * │ === Test Esercizio 1C: Soglia Ottimale ===                              │
 * │ Soglia 100: tempo 15ms                                                  │
 * │ Soglia 1000: tempo 8ms   <-- ottimale per questo caso                  │
 * │ Soglia 10000: tempo 12ms                                                │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Comprendere il Fork/Join Framework per computazioni divide-et-impera.
 *
 * TEORIA:
 * Il Fork/Join Framework (Java 7+) è progettato per task che possono essere
 * suddivisi ricorsivamente in sottotask più piccoli.
 *
 * COMPONENTI:
 *
 * 1. ForkJoinPool: Pool specializzato con work-stealing
 *    - Ogni worker ha una deque di task
 *    - Worker inattivi "rubano" task da altri worker
 *    - Molto efficiente per task sbilanciati
 *
 * 2. ForkJoinTask: Classe base per task fork/join
 *    - RecursiveAction: task senza risultato (void)
 *    - RecursiveTask<V>: task con risultato
 *
 * PATTERN TIPICO:
 * ```java
 * class MioTask extends RecursiveTask<Risultato> {
 *     protected Risultato compute() {
 *         if (abbastanzaPiccolo) {
 *             return calcolaDiretto();
 *         } else {
 *             MioTask left = new MioTask(metaSinistra);
 *             MioTask right = new MioTask(metaDestra);
 *             left.fork();     // Avvia in parallelo
 *             Risultato rightResult = right.compute(); // Calcola qui
 *             Risultato leftResult = left.join();      // Aspetta l'altro
 *             return combina(leftResult, rightResult);
 *         }
 *     }
 * }
 * ```
 *
 * WORK-STEALING:
 * Quando un thread finisce i suoi task, "ruba" dalla coda di un altro thread.
 * Questo bilancia automaticamente il carico!
 *
 * @author Studente
 */
public class Esercizio01_ForkJoinBasics {

    /**
     * ESERCIZIO 1A: RecursiveAction - Incremento Array
     *
     * Incrementa tutti gli elementi di un array in parallelo.
     * RecursiveAction perché non restituisce un valore.
     */
    public static class IncrementaArrayTask extends RecursiveAction {

        private static final int SOGLIA = 1000;  // Sotto questa soglia, calcola direttamente

        private final int[] array;
        private final int inizio;
        private final int fine;
        private final int incremento;

        public IncrementaArrayTask(int[] array, int inizio, int fine, int incremento) {
            this.array = array;
            this.inizio = inizio;
            this.fine = fine;
            this.incremento = incremento;
        }

        @Override
        protected void compute() {
            int lunghezza = fine - inizio;

            // TODO: Implementa la logica fork/join
            // Se lunghezza <= SOGLIA: calcola direttamente
            // Altrimenti: dividi in due subtask e forkali

            // --- SCRIVI IL TUO CODICE QUI ---
            if (lunghezza <= SOGLIA) {
                // Caso base: incrementa direttamente
                for (int i = inizio; i < fine; i++) {
                    array[i] += incremento;
                }
            } else {
                // Dividi e conquista
                int meta = inizio + lunghezza / 2;

                IncrementaArrayTask left = new IncrementaArrayTask(array, inizio, meta, incremento);
                IncrementaArrayTask right = new IncrementaArrayTask(array, meta, fine, incremento);

                // Fork entrambi i task
                invokeAll(left, right);
            }
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 1B: RecursiveTask - Somma Array
     *
     * Calcola la somma di un array in parallelo.
     * RecursiveTask perché restituisce un valore.
     */
    public static class SommaArrayTask extends RecursiveTask<Long> {

        private static final int SOGLIA = 1000;

        private final int[] array;
        private final int inizio;
        private final int fine;

        public SommaArrayTask(int[] array, int inizio, int fine) {
            this.array = array;
            this.inizio = inizio;
            this.fine = fine;
        }

        public SommaArrayTask(int[] array) {
            this(array, 0, array.length);
        }

        @Override
        protected Long compute() {
            int lunghezza = fine - inizio;

            // TODO: Implementa la logica fork/join con risultato
            // --- SCRIVI IL TUO CODICE QUI ---
            if (lunghezza <= SOGLIA) {
                // Caso base: somma direttamente
                long somma = 0;
                for (int i = inizio; i < fine; i++) {
                    somma += array[i];
                }
                return somma;
            } else {
                // Dividi e conquista
                int meta = inizio + lunghezza / 2;

                SommaArrayTask left = new SommaArrayTask(array, inizio, meta);
                SommaArrayTask right = new SommaArrayTask(array, meta, fine);

                // Pattern ottimale: fork uno, compute l'altro
                left.fork();
                long rightResult = right.compute();  // Esegui direttamente
                long leftResult = left.join();       // Aspetta il fork

                return leftResult + rightResult;
            }
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 1C: Trova Massimo in Parallelo
     *
     * Trova il valore massimo in un array usando fork/join.
     */
    public static class TrovaMaxTask extends RecursiveTask<Integer> {

        private static final int SOGLIA = 1000;

        private final int[] array;
        private final int inizio;
        private final int fine;

        public TrovaMaxTask(int[] array, int inizio, int fine) {
            this.array = array;
            this.inizio = inizio;
            this.fine = fine;
        }

        public TrovaMaxTask(int[] array) {
            this(array, 0, array.length);
        }

        @Override
        protected Integer compute() {
            // TODO: Implementa la ricerca del massimo con fork/join
            // --- SCRIVI IL TUO CODICE QUI ---
            int lunghezza = fine - inizio;

            if (lunghezza <= SOGLIA) {
                int max = Integer.MIN_VALUE;
                for (int i = inizio; i < fine; i++) {
                    if (array[i] > max) {
                        max = array[i];
                    }
                }
                return max;
            } else {
                int meta = inizio + lunghezza / 2;

                TrovaMaxTask left = new TrovaMaxTask(array, inizio, meta);
                TrovaMaxTask right = new TrovaMaxTask(array, meta, fine);

                left.fork();
                int rightMax = right.compute();
                int leftMax = left.join();

                return Math.max(leftMax, rightMax);
            }
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 1D: Confronto Performance
     *
     * Confronta le performance di:
     * - Calcolo sequenziale
     * - Fork/Join
     * - Parallel Stream (Java 8+)
     */
    public static class ConfrontoPerformance {

        public static long sommaSequenziale(int[] array) {
            long somma = 0;
            for (int n : array) {
                somma += n;
            }
            return somma;
        }

        public static long sommaForkJoin(int[] array) {
            ForkJoinPool pool = ForkJoinPool.commonPool();
            return pool.invoke(new SommaArrayTask(array));
        }

        public static long sommaParallelStream(int[] array) {
            return Arrays.stream(array).parallel().mapToLong(i -> i).sum();
        }

        public static void eseguiBenchmark(int dimensione) {
            System.out.println("=== Benchmark con array di " + dimensione + " elementi ===");

            // Prepara array
            int[] array = new int[dimensione];
            for (int i = 0; i < dimensione; i++) {
                array[i] = i + 1;
            }

            // Warmup
            for (int i = 0; i < 5; i++) {
                sommaSequenziale(array);
                sommaForkJoin(array);
                sommaParallelStream(array);
            }

            // Benchmark
            int ripetizioni = 10;

            // Sequenziale
            long startSeq = System.nanoTime();
            for (int i = 0; i < ripetizioni; i++) {
                sommaSequenziale(array);
            }
            long tempoSeq = (System.nanoTime() - startSeq) / ripetizioni / 1_000_000;

            // Fork/Join
            long startFJ = System.nanoTime();
            for (int i = 0; i < ripetizioni; i++) {
                sommaForkJoin(array);
            }
            long tempoFJ = (System.nanoTime() - startFJ) / ripetizioni / 1_000_000;

            // Parallel Stream
            long startPS = System.nanoTime();
            for (int i = 0; i < ripetizioni; i++) {
                sommaParallelStream(array);
            }
            long tempoPS = (System.nanoTime() - startPS) / ripetizioni / 1_000_000;

            System.out.println("Sequenziale:     " + tempoSeq + " ms");
            System.out.println("Fork/Join:       " + tempoFJ + " ms");
            System.out.println("Parallel Stream: " + tempoPS + " ms");
            System.out.println("Core CPU: " + Runtime.getRuntime().availableProcessors());
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) {
        System.out.println("=== Test Esercizio 1A: IncrementaArrayTask ===");

        int[] array1 = new int[10000];
        Arrays.fill(array1, 5);

        ForkJoinPool pool = ForkJoinPool.commonPool();
        pool.invoke(new IncrementaArrayTask(array1, 0, array1.length, 3));

        // Verifica
        boolean tuttiCorretti = true;
        for (int n : array1) {
            if (n != 8) {
                tuttiCorretti = false;
                break;
            }
        }
        System.out.println("Tutti elementi = 8? " + tuttiCorretti);

        System.out.println("\n=== Test Esercizio 1B: SommaArrayTask ===");

        int[] array2 = new int[100000];
        for (int i = 0; i < array2.length; i++) {
            array2[i] = i + 1;
        }

        long somma = pool.invoke(new SommaArrayTask(array2));
        long attesa = (long) array2.length * (array2.length + 1) / 2;
        System.out.println("Somma calcolata: " + somma);
        System.out.println("Somma attesa: " + attesa);
        System.out.println("Corretto: " + (somma == attesa));

        System.out.println("\n=== Test Esercizio 1C: TrovaMaxTask ===");

        int[] array3 = new int[50000];
        for (int i = 0; i < array3.length; i++) {
            array3[i] = (int) (Math.random() * 1000000);
        }
        array3[12345] = Integer.MAX_VALUE;  // Mettiamo il max in una posizione nota

        int max = pool.invoke(new TrovaMaxTask(array3));
        System.out.println("Max trovato: " + max);
        System.out.println("Corretto: " + (max == Integer.MAX_VALUE));

        System.out.println("\n=== Test Esercizio 1D: Confronto Performance ===");
        ConfrontoPerformance.eseguiBenchmark(10_000_000);

        System.out.println("\n=== Tutti i test completati ===");
    }
}
