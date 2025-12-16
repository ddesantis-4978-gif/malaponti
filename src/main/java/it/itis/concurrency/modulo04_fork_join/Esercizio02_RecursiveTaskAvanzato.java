package it.itis.concurrency.modulo04_fork_join;

import java.util.concurrent.*;
import java.util.*;

/**
 * ============================================================================
 * MODULO 4 - ESERCIZIO 2: RecursiveTask Avanzato
 * ============================================================================
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║  ESECUZIONE: Da IDE (▶) o mvn exec:java -Dexec.mainClass="...Esercizio02_RecursiveTaskAvanzato"
 * ║  STEPS: 1) Implementa MergeSort parallelo  2) Implementa ricerca parallela
 * ║  VERIFICA: ✓ Array ordinato correttamente  ✓ Elemento trovato in parallelo
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Applicare Fork/Join a problemi più complessi.
 *
 * TEORIA:
 * Fork/Join è ideale per algoritmi "divide et impera":
 * - MergeSort
 * - QuickSort
 * - Ricerca binaria parallela
 * - Algoritmi su alberi
 * - Elaborazione immagini
 *
 * BEST PRACTICES:
 * 1. La soglia (threshold) deve essere abbastanza grande
 *    - Troppo piccola: overhead di creazione task
 *    - Troppo grande: scarso parallelismo
 *
 * 2. Pattern fork-compute-join:
 *    ```java
 *    left.fork();           // Avvia in parallelo
 *    R rightResult = right.compute();  // Calcola nel thread corrente
 *    R leftResult = left.join();       // Aspetta il fork
 *    ```
 *    Questo è più efficiente di fork su entrambi!
 *
 * 3. Evita fork su task troppo piccoli (usa compute() diretto)
 *
 * @author Studente
 */
public class Esercizio02_RecursiveTaskAvanzato {

    /**
     * ESERCIZIO 2A: MergeSort Parallelo
     *
     * Implementa MergeSort usando Fork/Join.
     */
    public static class MergeSortTask extends RecursiveAction {

        private static final int SOGLIA = 1024;

        private final int[] array;
        private final int inizio;
        private final int fine;
        private final int[] temp;

        public MergeSortTask(int[] array) {
            this(array, 0, array.length, new int[array.length]);
        }

        private MergeSortTask(int[] array, int inizio, int fine, int[] temp) {
            this.array = array;
            this.inizio = inizio;
            this.fine = fine;
            this.temp = temp;
        }

        @Override
        protected void compute() {
            int lunghezza = fine - inizio;

            if (lunghezza <= SOGLIA) {
                // Caso base: usa insertion sort per array piccoli
                insertionSort(array, inizio, fine);
            } else {
                // TODO: Dividi, fork, merge
                // --- SCRIVI IL TUO CODICE QUI ---
                int meta = inizio + lunghezza / 2;

                MergeSortTask left = new MergeSortTask(array, inizio, meta, temp);
                MergeSortTask right = new MergeSortTask(array, meta, fine, temp);

                // Fork entrambi (o usa pattern fork-compute)
                invokeAll(left, right);

                // Merge i due array ordinati
                merge(array, inizio, meta, fine, temp);
                // --- FINE CODICE ---
            }
        }

        private void insertionSort(int[] arr, int start, int end) {
            for (int i = start + 1; i < end; i++) {
                int key = arr[i];
                int j = i - 1;
                while (j >= start && arr[j] > key) {
                    arr[j + 1] = arr[j];
                    j--;
                }
                arr[j + 1] = key;
            }
        }

        private void merge(int[] arr, int start, int mid, int end, int[] temp) {
            // Copia in temp
            System.arraycopy(arr, start, temp, start, end - start);

            int i = start;      // Indice per la prima metà
            int j = mid;        // Indice per la seconda metà
            int k = start;      // Indice per l'array risultato

            while (i < mid && j < end) {
                if (temp[i] <= temp[j]) {
                    arr[k++] = temp[i++];
                } else {
                    arr[k++] = temp[j++];
                }
            }

            // Copia elementi rimanenti
            while (i < mid) {
                arr[k++] = temp[i++];
            }
            // Non serve copiare da j: sono già al posto giusto
        }
    }


    /**
     * ESERCIZIO 2B: Conta Occorrenze in Parallelo
     *
     * Conta quante volte un valore appare in un array.
     */
    public static class ContaOccorrenzeTask extends RecursiveTask<Integer> {

        private static final int SOGLIA = 5000;

        private final int[] array;
        private final int inizio;
        private final int fine;
        private final int valore;

        public ContaOccorrenzeTask(int[] array, int valore) {
            this(array, 0, array.length, valore);
        }

        private ContaOccorrenzeTask(int[] array, int inizio, int fine, int valore) {
            this.array = array;
            this.inizio = inizio;
            this.fine = fine;
            this.valore = valore;
        }

        @Override
        protected Integer compute() {
            // TODO: Implementa il conteggio con fork/join
            // --- SCRIVI IL TUO CODICE QUI ---
            int lunghezza = fine - inizio;

            if (lunghezza <= SOGLIA) {
                int count = 0;
                for (int i = inizio; i < fine; i++) {
                    if (array[i] == valore) {
                        count++;
                    }
                }
                return count;
            } else {
                int meta = inizio + lunghezza / 2;

                ContaOccorrenzeTask left = new ContaOccorrenzeTask(array, inizio, meta, valore);
                ContaOccorrenzeTask right = new ContaOccorrenzeTask(array, meta, fine, valore);

                left.fork();
                int rightCount = right.compute();
                int leftCount = left.join();

                return leftCount + rightCount;
            }
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 2C: Filtra Array in Parallelo
     *
     * Filtra elementi che soddisfano una condizione.
     * Più complesso perché la dimensione del risultato non è nota a priori.
     */
    public static class FiltraArrayTask extends RecursiveTask<List<Integer>> {

        private static final int SOGLIA = 2000;

        private final int[] array;
        private final int inizio;
        private final int fine;
        private final java.util.function.IntPredicate filtro;

        public FiltraArrayTask(int[] array, java.util.function.IntPredicate filtro) {
            this(array, 0, array.length, filtro);
        }

        private FiltraArrayTask(int[] array, int inizio, int fine,
                               java.util.function.IntPredicate filtro) {
            this.array = array;
            this.inizio = inizio;
            this.fine = fine;
            this.filtro = filtro;
        }

        @Override
        protected List<Integer> compute() {
            // TODO: Implementa il filtro con fork/join
            // --- SCRIVI IL TUO CODICE QUI ---
            int lunghezza = fine - inizio;

            if (lunghezza <= SOGLIA) {
                List<Integer> risultato = new ArrayList<>();
                for (int i = inizio; i < fine; i++) {
                    if (filtro.test(array[i])) {
                        risultato.add(array[i]);
                    }
                }
                return risultato;
            } else {
                int meta = inizio + lunghezza / 2;

                FiltraArrayTask left = new FiltraArrayTask(array, inizio, meta, filtro);
                FiltraArrayTask right = new FiltraArrayTask(array, meta, fine, filtro);

                left.fork();
                List<Integer> rightResult = right.compute();
                List<Integer> leftResult = left.join();

                // Combina i risultati
                List<Integer> combined = new ArrayList<>(leftResult.size() + rightResult.size());
                combined.addAll(leftResult);
                combined.addAll(rightResult);
                return combined;
            }
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 2D: Fibonacci Parallelo (con memoization)
     *
     * Calcolo Fibonacci naïf è inefficiente, ma dimostra il pattern.
     * Con soglia appropriata e memoization diventa utilizzabile.
     */
    public static class FibonacciTask extends RecursiveTask<Long> {

        private static final int SOGLIA = 20;  // Sotto questa soglia, calcola iterativamente
        private static final ConcurrentHashMap<Integer, Long> cache = new ConcurrentHashMap<>();

        private final int n;

        public FibonacciTask(int n) {
            this.n = n;
        }

        @Override
        protected Long compute() {
            // Controlla cache
            Long cached = cache.get(n);
            if (cached != null) {
                return cached;
            }

            // TODO: Implementa Fibonacci con fork/join
            // --- SCRIVI IL TUO CODICE QUI ---
            long result;

            if (n <= 1) {
                result = n;
            } else if (n < SOGLIA) {
                // Sotto la soglia: calcola iterativamente
                result = fibIterativo(n);
            } else {
                // Fork/Join per valori grandi
                FibonacciTask f1 = new FibonacciTask(n - 1);
                FibonacciTask f2 = new FibonacciTask(n - 2);

                f1.fork();
                long result2 = f2.compute();
                long result1 = f1.join();

                result = result1 + result2;
            }

            cache.put(n, result);
            return result;
            // --- FINE CODICE ---
        }

        private long fibIterativo(int n) {
            if (n <= 1) return n;
            long prev = 0, curr = 1;
            for (int i = 2; i <= n; i++) {
                long next = prev + curr;
                prev = curr;
                curr = next;
            }
            return curr;
        }

        public static void clearCache() {
            cache.clear();
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) {
        ForkJoinPool pool = ForkJoinPool.commonPool();

        System.out.println("=== Test Esercizio 2A: MergeSort Parallelo ===");

        int[] arrayDaOrdinare = new int[100000];
        for (int i = 0; i < arrayDaOrdinare.length; i++) {
            arrayDaOrdinare[i] = (int) (Math.random() * 1000000);
        }

        // Copia per confronto
        int[] copia = arrayDaOrdinare.clone();

        long start = System.currentTimeMillis();
        pool.invoke(new MergeSortTask(arrayDaOrdinare));
        long tempoFJ = System.currentTimeMillis() - start;

        start = System.currentTimeMillis();
        Arrays.sort(copia);
        long tempoStd = System.currentTimeMillis() - start;

        // Verifica
        boolean ordinatoCorrettamente = Arrays.equals(arrayDaOrdinare, copia);
        System.out.println("Ordinato correttamente: " + ordinatoCorrettamente);
        System.out.println("Tempo Fork/Join: " + tempoFJ + " ms");
        System.out.println("Tempo Arrays.sort: " + tempoStd + " ms");

        System.out.println("\n=== Test Esercizio 2B: Conta Occorrenze ===");

        int[] arrayConta = new int[1000000];
        int valoreTarget = 42;
        int conteggioReale = 0;
        for (int i = 0; i < arrayConta.length; i++) {
            arrayConta[i] = (int) (Math.random() * 100);
            if (arrayConta[i] == valoreTarget) conteggioReale++;
        }

        int conteggio = pool.invoke(new ContaOccorrenzeTask(arrayConta, valoreTarget));
        System.out.println("Occorrenze di " + valoreTarget + ": " + conteggio);
        System.out.println("Verifica: " + conteggioReale);
        System.out.println("Corretto: " + (conteggio == conteggioReale));

        System.out.println("\n=== Test Esercizio 2C: Filtra Array ===");

        int[] arrayFiltra = new int[100000];
        for (int i = 0; i < arrayFiltra.length; i++) {
            arrayFiltra[i] = i;
        }

        // Filtra numeri pari divisibili per 10
        List<Integer> filtrati = pool.invoke(
                new FiltraArrayTask(arrayFiltra, n -> n % 2 == 0 && n % 10 == 0));

        System.out.println("Numeri pari divisibili per 10: " + filtrati.size());
        System.out.println("Primi 10: " + filtrati.subList(0, Math.min(10, filtrati.size())));

        System.out.println("\n=== Test Esercizio 2D: Fibonacci Parallelo ===");

        FibonacciTask.clearCache();

        int[] testFib = {10, 20, 30, 40, 45};
        for (int n : testFib) {
            start = System.currentTimeMillis();
            long fib = pool.invoke(new FibonacciTask(n));
            long tempo = System.currentTimeMillis() - start;
            System.out.println("Fib(" + n + ") = " + fib + " (" + tempo + " ms)");
        }

        System.out.println("\n=== Tutti i test completati ===");
    }
}
