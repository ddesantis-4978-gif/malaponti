package it.itis.concurrency.modulo04_fork_join;

import java.util.Arrays;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ThreadLocalRandom;

/**
 * ============================================================================
 * MODULO 4 - ESERCIZIO 3: Arrays Parallel Operations (Java 8+)
 * ============================================================================
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║  ESECUZIONE: Da IDE (▶) o mvn exec:java -Dexec.mainClass="...Esercizio03_ParallelArrays"
 * ║  STEPS: 1) Usa parallelSort  2) Usa parallelPrefix  3) Usa parallelSetAll
 * ║  VERIFICA: ✓ Speedup rispetto a versione sequenziale su array grandi
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Utilizzare le operazioni parallele built-in di Java 8+ su array.
 *
 * TEORIA:
 * Java 8 ha aggiunto metodi paralleli alla classe Arrays che usano
 * internamente il Fork/Join framework:
 *
 * 1. Arrays.parallelSort(): Ordina in parallelo
 * 2. Arrays.parallelPrefix(): Calcola prefissi cumulativi
 * 3. Arrays.parallelSetAll(): Inizializza in parallelo
 * 4. Arrays.stream().parallel(): Stream paralleli
 *
 * Questi metodi sono ottimizzati e usano il ForkJoinPool.commonPool().
 *
 * QUANDO USARE OPERAZIONI PARALLELE:
 * - Array grandi (>10000 elementi tipicamente)
 * - Operazioni CPU-intensive per elemento
 * - NO per array piccoli (overhead > beneficio)
 * - NO per operazioni I/O bound
 *
 * @author Studente
 */
public class Esercizio03_ParallelArrays {

    /**
     * ESERCIZIO 3A: parallelSort
     *
     * Confronta Arrays.sort() vs Arrays.parallelSort()
     */
    public static class ParallelSortDemo {

        public static void confrontaSort(int dimensione) {
            System.out.println("=== Confronto Sort con " + dimensione + " elementi ===");

            // Prepara array
            int[] arraySeq = ThreadLocalRandom.current().ints(dimensione).toArray();
            int[] arrayPar = arraySeq.clone();

            // Sort sequenziale
            long start = System.currentTimeMillis();
            Arrays.sort(arraySeq);
            long tempoSeq = System.currentTimeMillis() - start;

            // Sort parallelo
            start = System.currentTimeMillis();
            Arrays.parallelSort(arrayPar);
            long tempoPar = System.currentTimeMillis() - start;

            System.out.println("Arrays.sort():         " + tempoSeq + " ms");
            System.out.println("Arrays.parallelSort(): " + tempoPar + " ms");
            System.out.println("Speedup: " + String.format("%.2f", (double) tempoSeq / tempoPar) + "x");

            // Verifica
            System.out.println("Risultati uguali: " + Arrays.equals(arraySeq, arrayPar));
        }

        /**
         * TODO: Ordina un array di oggetti custom in parallelo.
         */
        public static void ordinaOggettiCustom() {
            // Classe di esempio
            record Studente(String nome, int voto) implements Comparable<Studente> {
                @Override
                public int compareTo(Studente o) {
                    return Integer.compare(this.voto, o.voto);
                }
            }

            // Crea array di studenti
            Studente[] studenti = new Studente[100000];
            String[] nomi = {"Mario", "Luigi", "Anna", "Carla", "Paolo"};
            for (int i = 0; i < studenti.length; i++) {
                studenti[i] = new Studente(
                        nomi[i % nomi.length] + i,
                        ThreadLocalRandom.current().nextInt(18, 31)
                );
            }

            // TODO: Ordina per voto decrescente usando parallelSort con Comparator
            // --- SCRIVI IL TUO CODICE QUI ---
            Arrays.parallelSort(studenti, (a, b) -> Integer.compare(b.voto(), a.voto()));
            // --- FINE CODICE ---

            System.out.println("Primi 5 studenti:");
            for (int i = 0; i < 5; i++) {
                System.out.println("  " + studenti[i]);
            }
        }
    }


    /**
     * ESERCIZIO 3B: parallelSetAll
     *
     * Inizializza array in parallelo usando una funzione.
     */
    public static class ParallelSetAllDemo {

        /**
         * TODO: Inizializza un array con i quadrati degli indici.
         */
        public static long[] creaQuadrati(int dimensione) {
            long[] array = new long[dimensione];

            // TODO: Usa parallelSetAll per impostare array[i] = i * i
            // --- SCRIVI IL TUO CODICE QUI ---
            Arrays.parallelSetAll(array, i -> (long) i * i);
            // --- FINE CODICE ---

            return array;
        }

        /**
         * TODO: Crea una tabella di moltiplicazione in parallelo.
         */
        public static int[][] creaTabellaMultiplicazione(int dimensione) {
            int[][] tabella = new int[dimensione][dimensione];

            // TODO: Per ogni riga, usa parallelSetAll per riempire i valori
            // tabella[i][j] = (i+1) * (j+1)
            // --- SCRIVI IL TUO CODICE QUI ---
            Arrays.parallelSetAll(tabella, i -> {
                int[] riga = new int[dimensione];
                Arrays.parallelSetAll(riga, j -> (i + 1) * (j + 1));
                return riga;
            });
            // --- FINE CODICE ---

            return tabella;
        }

        /**
         * Inizializza con valori random (thread-safe con ThreadLocalRandom).
         */
        public static double[] creaRandomArray(int dimensione) {
            double[] array = new double[dimensione];

            // ThreadLocalRandom è thread-safe e più efficiente di Random
            Arrays.parallelSetAll(array, i -> ThreadLocalRandom.current().nextDouble());

            return array;
        }
    }


    /**
     * ESERCIZIO 3C: parallelPrefix
     *
     * Calcola valori cumulativi (prefix sum, prefix product, etc.)
     *
     * Esempio prefix sum:
     * Input:  [1, 2, 3, 4, 5]
     * Output: [1, 3, 6, 10, 15]
     *
     * parallelPrefix usa un algoritmo efficiente che può essere parallelizzato.
     */
    public static class ParallelPrefixDemo {

        /**
         * TODO: Calcola la somma cumulativa (prefix sum).
         */
        public static long[] prefixSum(long[] input) {
            long[] result = input.clone();

            // TODO: Usa parallelPrefix con Long::sum
            // --- SCRIVI IL TUO CODICE QUI ---
            Arrays.parallelPrefix(result, Long::sum);
            // --- FINE CODICE ---

            return result;
        }

        /**
         * TODO: Calcola il prodotto cumulativo.
         */
        public static long[] prefixProduct(long[] input) {
            long[] result = input.clone();

            // TODO: Usa parallelPrefix con moltiplicazione
            // --- SCRIVI IL TUO CODICE QUI ---
            Arrays.parallelPrefix(result, (a, b) -> a * b);
            // --- FINE CODICE ---

            return result;
        }

        /**
         * TODO: Calcola il massimo cumulativo.
         * Output[i] = max(input[0], input[1], ..., input[i])
         */
        public static int[] prefixMax(int[] input) {
            int[] result = input.clone();

            // --- SCRIVI IL TUO CODICE QUI ---
            Arrays.parallelPrefix(result, Math::max);
            // --- FINE CODICE ---

            return result;
        }

        /**
         * Applicazione pratica: calcola percentili.
         * Dato un array di frequenze, calcola le frequenze cumulative.
         */
        public static double[] calcolaPercentili(int[] frequenze) {
            long[] cumulative = new long[frequenze.length];
            for (int i = 0; i < frequenze.length; i++) {
                cumulative[i] = frequenze[i];
            }

            Arrays.parallelPrefix(cumulative, Long::sum);

            long totale = cumulative[cumulative.length - 1];
            double[] percentili = new double[frequenze.length];
            Arrays.parallelSetAll(percentili, i -> (double) cumulative[i] / totale * 100);

            return percentili;
        }
    }


    /**
     * ESERCIZIO 3D: Combinazione di Operazioni Parallele
     *
     * Risolvi problemi combinando le operazioni parallele.
     */
    public static class CombinazioneOperazioni {

        /**
         * TODO: Trova la mediana di un grande array.
         * Hint: ordina in parallelo, poi prendi l'elemento centrale.
         */
        public static double trovaMediana(int[] array) {
            // --- SCRIVI IL TUO CODICE QUI ---
            int[] sorted = array.clone();
            Arrays.parallelSort(sorted);

            int n = sorted.length;
            if (n % 2 == 0) {
                return (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0;
            } else {
                return sorted[n / 2];
            }
            // --- FINE CODICE ---
        }

        /**
         * TODO: Normalizza un array (tutti valori tra 0 e 1).
         * formula: normalized[i] = (array[i] - min) / (max - min)
         */
        public static double[] normalizza(double[] array) {
            // TODO: Trova min e max usando stream paralleli, poi normalizza
            // --- SCRIVI IL TUO CODICE QUI ---
            double min = Arrays.stream(array).parallel().min().orElse(0);
            double max = Arrays.stream(array).parallel().max().orElse(1);
            double range = max - min;

            double[] result = new double[array.length];
            Arrays.parallelSetAll(result, i -> (array[i] - min) / range);

            return result;
            // --- FINE CODICE ---
        }

        /**
         * TODO: Calcola media mobile (moving average) in parallelo.
         *
         * @param array Array di input
         * @param finestra Dimensione della finestra
         * @return Array con le medie mobili
         */
        public static double[] mediaMovile(double[] array, int finestra) {
            if (array.length < finestra) {
                return new double[0];
            }

            double[] risultato = new double[array.length - finestra + 1];

            // TODO: Calcola la media mobile in parallelo
            // Per ogni posizione i, calcola la media degli elementi [i, i+finestra)
            // --- SCRIVI IL TUO CODICE QUI ---
            Arrays.parallelSetAll(risultato, i -> {
                double somma = 0;
                for (int j = 0; j < finestra; j++) {
                    somma += array[i + j];
                }
                return somma / finestra;
            });
            // --- FINE CODICE ---

            return risultato;
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) {
        System.out.println("=== Test Esercizio 3A: parallelSort ===");
        ParallelSortDemo.confrontaSort(1_000_000);
        System.out.println();
        ParallelSortDemo.confrontaSort(10_000_000);

        System.out.println("\n--- Oggetti Custom ---");
        ParallelSortDemo.ordinaOggettiCustom();

        System.out.println("\n=== Test Esercizio 3B: parallelSetAll ===");
        long[] quadrati = ParallelSetAllDemo.creaQuadrati(10);
        System.out.println("Quadrati: " + Arrays.toString(quadrati));

        int[][] tabella = ParallelSetAllDemo.creaTabellaMultiplicazione(5);
        System.out.println("Tabella moltiplicazione 5x5:");
        for (int[] riga : tabella) {
            System.out.println("  " + Arrays.toString(riga));
        }

        System.out.println("\n=== Test Esercizio 3C: parallelPrefix ===");
        long[] input = {1, 2, 3, 4, 5};
        System.out.println("Input: " + Arrays.toString(input));
        System.out.println("Prefix Sum: " + Arrays.toString(ParallelPrefixDemo.prefixSum(input)));
        System.out.println("Prefix Product: " + Arrays.toString(ParallelPrefixDemo.prefixProduct(input)));

        int[] input2 = {3, 1, 4, 1, 5, 9, 2, 6};
        System.out.println("\nInput: " + Arrays.toString(input2));
        System.out.println("Prefix Max: " + Arrays.toString(ParallelPrefixDemo.prefixMax(input2)));

        System.out.println("\n--- Percentili ---");
        int[] frequenze = {10, 20, 30, 25, 15};  // Frequenze per 5 categorie
        double[] percentili = ParallelPrefixDemo.calcolaPercentili(frequenze);
        System.out.println("Frequenze: " + Arrays.toString(frequenze));
        System.out.print("Percentili: [");
        for (int i = 0; i < percentili.length; i++) {
            System.out.printf("%.1f%%", percentili[i]);
            if (i < percentili.length - 1) System.out.print(", ");
        }
        System.out.println("]");

        System.out.println("\n=== Test Esercizio 3D: Combinazione ===");
        int[] dati = ThreadLocalRandom.current().ints(1000, 0, 100).toArray();
        double mediana = CombinazioneOperazioni.trovaMediana(dati);
        System.out.println("Mediana di 1000 elementi random [0-100): " + mediana);

        double[] valori = ThreadLocalRandom.current().doubles(100, -100, 100).toArray();
        double[] normalizzati = CombinazioneOperazioni.normalizza(valori);
        System.out.println("Array normalizzato - min: " +
                Arrays.stream(normalizzati).min().orElse(0) +
                ", max: " + Arrays.stream(normalizzati).max().orElse(1));

        double[] serie = {1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0};
        double[] mm = CombinazioneOperazioni.mediaMovile(serie, 3);
        System.out.println("\nSerie: " + Arrays.toString(serie));
        System.out.println("Media Mobile (finestra 3): " + Arrays.toString(mm));

        System.out.println("\n=== Tutti i test completati ===");
    }
}
