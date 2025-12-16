package it.itis.concurrency.modulo01_thread_basics;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 * MODULO 1 - ESERCIZIO 4: Join e Coordinazione Thread
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Esercizio01, Esercizio02, Esercizio03                │
 * │ • Conoscere: start(), Thread.sleep(), stati del thread                  │
 * │ • Conoscere: synchronized, wait(), notify()                             │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  METODO 1: Da terminale                                                   ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  javac -d target src/main/java/it/itis/concurrency/modulo01_thread_basics/Esercizio04_JoinECoordinazione.java
 * ║  java -cp target it.itis.concurrency.modulo01_thread_basics.Esercizio04_JoinECoordinazione
 * ║                                                                           ║
 * ║  METODO 2: Con Maven                                                      ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo01_thread_basics.Esercizio04_JoinECoordinazione"
 * ║                                                                           ║
 * ║  METODO 3: Da IDE - Clicca ▶ accanto al metodo main                      ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  STEP 1: Leggi la teoria su join() e i pattern Fork-Join                 ║
 * ║                                                                           ║
 * ║  STEP 2: Completa SommaParallela (4A)                                     ║
 * ║          → Avvia 2 thread, usa join() per aspettarli, somma risultati    ║
 * ║                                                                           ║
 * ║  STEP 3: Completa Pipeline (4B)                                           ║
 * ║          → Esegui 3 operazioni in sequenza: *2, +10, ^2                   ║
 * ║          → Ogni thread deve aspettare il precedente con join()           ║
 * ║                                                                           ║
 * ║  STEP 4: Completa JoinConTimeout (4C)                                     ║
 * ║          → Usa join(timeout) per non aspettare indefinitamente           ║
 * ║                                                                           ║
 * ║  STEP 5: Completa BarrieraManuale (4D)                                    ║
 * ║          → Tutti i thread aspettano finché tutti non sono arrivati       ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  ✓ Esercizio 4A CORRETTO se:                                              ║
 * ║    - Somma calcolata = 500500 (somma 1-1000)                              ║
 * ║    - Output: "Corretto: true"                                             ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 4B CORRETTO se:                                              ║
 * ║    - Risultato pipeline = 400                                             ║
 * ║    - Calcolo: 5 * 2 = 10, poi 10 + 10 = 20, poi 20² = 400                ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 4C CORRETTO se:                                              ║
 * ║    - "Completati in tempo: 2 su 3"                                        ║
 * ║    - Task-0 e Task-1 completano, Task-2 va in timeout                    ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 4D CORRETTO se:                                              ║
 * ║    - Tutti i worker aspettano alla barriera                               ║
 * ║    - Tutti proseguono INSIEME dopo che l'ultimo arriva                   ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Comprendere come coordinare l'esecuzione di più thread usando join().
 *
 * TEORIA:
 * Il metodo join() permette a un thread di aspettare la terminazione di un altro.
 *
 * ```java
 * Thread t = new Thread(task);
 * t.start();
 * t.join();  // Il thread corrente si blocca finché 't' non termina
 * // Qui siamo sicuri che 't' è terminato
 * ```
 *
 * VARIANTI:
 * - join()             : Aspetta indefinitamente
 * - join(long millis)  : Aspetta al massimo 'millis' millisecondi
 * - join(long millis, int nanos) : Precisione fino ai nanosecondi
 *
 * PATTERN COMUNI:
 *
 * 1. Fork-Join manuale (divide et impera):
 *    ```java
 *    Thread t1 = new Thread(task1);
 *    Thread t2 = new Thread(task2);
 *    t1.start(); t2.start();  // Fork
 *    t1.join(); t2.join();    // Join
 *    // Combina risultati
 *    ```
 *
 * 2. Barriera semplice:
 *    ```java
 *    for (Thread t : threads) t.start();
 *    for (Thread t : threads) t.join();  // Aspetta tutti
 *    ```
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 4A: Somma Parallela ===                              │
 * │ Somma calcolata: 500500                                                 │
 * │ Somma attesa: 500500                                                    │
 * │ Corretto: true                                                          │
 * │                                                                         │
 * │ === Test Esercizio 4B: Pipeline ===                                     │
 * │ Risultato pipeline: 400 (atteso: 400)                                   │
 * │ (Calcolo: 5 * 2 = 10, poi 10 + 10 = 20, poi 20² = 400)                 │
 * │                                                                         │
 * │ === Test Esercizio 4C: Join con Timeout ===                             │
 * │ [Task-0] Completato!                                                    │
 * │ [Task-1] Completato!                                                    │
 * │ Completati in tempo: 2 su 3                                             │
 * │ (Task-2 non completa in 500ms perché dura 1000ms)                       │
 * │                                                                         │
 * │ === Test Esercizio 4D: Barriera Manuale ===                             │
 * │ [Worker-0] Ho finito il mio lavoro                                      │
 * │ [Worker-0] Arrivato alla barriera (1/3)                                 │
 * │ [Worker-1] Ho finito il mio lavoro                                      │
 * │ [Worker-1] Arrivato alla barriera (2/3)                                 │
 * │ [Worker-2] Ho finito il mio lavoro                                      │
 * │ [Worker-2] Arrivato alla barriera (3/3)                                 │
 * │ [Worker-2] Superata la barriera!                                        │
 * │ [Worker-0] Superata la barriera!                                        │
 * │ [Worker-1] Superata la barriera!                                        │
 * │ ... (tutti proseguono INSIEME dopo la barriera)                         │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * @author Studente
 */
public class Esercizio04_JoinECoordinazione {

    /**
     * ESERCIZIO 4A: Somma Parallela con Join
     *
     * Dividi un array in due parti e calcola la somma in parallelo.
     * Usa join() per aspettare entrambi i thread e poi combina i risultati.
     */
    public static class SommaParallela {

        /**
         * Calcola la somma degli elementi dell'array usando due thread.
         *
         * @param numeri Array da sommare
         * @return Somma totale
         * @throws InterruptedException Se l'attesa viene interrotta
         */
        public static long calcolaSomma(int[] numeri) throws InterruptedException {
            if (numeri == null || numeri.length == 0) {
                return 0;
            }

            int meta = numeri.length / 2;

            // Thread per la prima metà
            SommatoreThread sommatore1 = new SommatoreThread(numeri, 0, meta);
            // Thread per la seconda metà
            SommatoreThread sommatore2 = new SommatoreThread(numeri, meta, numeri.length);

            // TODO: Implementa la coordinazione
            // 1. Avvia entrambi i thread con start()
            // 2. Aspetta che entrambi terminino con join()
            // 3. Restituisci la somma dei due risultati parziali

            // --- SCRIVI IL TUO CODICE QUI ---


            return 0;  // Sostituisci con il valore corretto
            // --- FINE CODICE ---
        }

        /** Thread helper che somma una porzione dell'array */
        public static class SommatoreThread extends Thread {
            private final int[] numeri;
            private final int inizio;
            private final int fine;
            private long risultato = 0;

            public SommatoreThread(int[] numeri, int inizio, int fine) {
                this.numeri = numeri;
                this.inizio = inizio;
                this.fine = fine;
            }

            @Override
            public void run() {
                for (int i = inizio; i < fine; i++) {
                    risultato += numeri[i];
                }
            }

            public long getRisultato() {
                return risultato;
            }
        }
    }


    /**
     * ESERCIZIO 4B: Pipeline di Thread
     *
     * Crea una pipeline dove ogni thread deve aspettare il precedente.
     * Thread 1 -> Thread 2 -> Thread 3 (in sequenza)
     *
     * Ogni thread trasforma un valore e lo passa al successivo.
     */
    public static class Pipeline {

        private int valoreCorrente;

        public Pipeline(int valoreIniziale) {
            this.valoreCorrente = valoreIniziale;
        }

        /**
         * Esegue la pipeline: valore -> *2 -> +10 -> ^2
         *
         * @return Risultato finale
         * @throws InterruptedException Se interrotto
         */
        public int esegui() throws InterruptedException {
            // TODO: Implementa la pipeline di 3 thread
            // Thread 1: moltiplica valoreCorrente per 2
            // Thread 2: aggiunge 10 a valoreCorrente
            // Thread 3: eleva valoreCorrente al quadrato
            //
            // IMPORTANTE: Ogni thread deve partire DOPO che il precedente ha finito!
            // Usa join() per garantire l'ordine.

            // --- SCRIVI IL TUO CODICE QUI ---

            Thread t1 = new Thread(() -> {
                // Moltiplica per 2
            }, "Pipeline-Moltiplicatore");

            Thread t2 = new Thread(() -> {
                // Aggiungi 10
            }, "Pipeline-Sommatore");

            Thread t3 = new Thread(() -> {
                // Eleva al quadrato
            }, "Pipeline-Potenza");

            // Avvia e coordina i thread in sequenza


            return valoreCorrente;
            // --- FINE CODICE ---
        }

        public int getValoreCorrente() {
            return valoreCorrente;
        }
    }


    /**
     * ESERCIZIO 4C: Join con Timeout
     *
     * A volte non vogliamo aspettare indefinitamente.
     * Implementa un sistema che aspetta i thread ma con un timeout massimo.
     */
    public static class JoinConTimeout {

        /**
         * Esegue task in parallelo con timeout globale.
         *
         * @param tasks Lista di Runnable da eseguire
         * @param timeoutMs Timeout massimo in millisecondi per l'intero batch
         * @return Lista dei thread che hanno completato in tempo
         */
        public static List<Thread> eseguiConTimeout(List<Runnable> tasks, long timeoutMs)
                throws InterruptedException {

            List<Thread> threads = new ArrayList<>();
            List<Thread> completati = new ArrayList<>();

            // Crea e avvia tutti i thread
            for (int i = 0; i < tasks.size(); i++) {
                Thread t = new Thread(tasks.get(i), "Task-" + i);
                threads.add(t);
                t.start();
            }

            // TODO: Aspetta ogni thread con join(timeout)
            // 1. Calcola il tempo di scadenza (System.currentTimeMillis() + timeoutMs)
            // 2. Per ogni thread:
            //    a. Calcola il tempo rimanente
            //    b. Se tempo rimanente <= 0, interrompi l'attesa
            //    c. Altrimenti, chiama join(tempoRimanente)
            //    d. Se il thread è terminato (isAlive() == false), aggiungilo a 'completati'
            // 3. Restituisci la lista dei completati

            // --- SCRIVI IL TUO CODICE QUI ---


            return completati;
            // --- FINE CODICE ---
        }

        /**
         * Interrompe i thread che non hanno completato.
         *
         * @param threads Lista di tutti i thread
         * @param completati Thread che hanno completato
         */
        public static void interrompiNonCompletati(List<Thread> threads, List<Thread> completati) {
            // TODO: Per ogni thread non in 'completati', chiama interrupt()

            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 4D: Barriera Manuale
     *
     * Implementa una semplice barriera: tutti i thread devono raggiungere
     * un punto prima che qualcuno possa proseguire.
     *
     * Nota: Java fornisce CyclicBarrier per questo, ma qui lo implementiamo
     * manualmente per capire il concetto.
     */
    public static class BarrieraManuale {

        private final int numeroThread;
        private int arrivati = 0;
        private final Object lock = new Object();

        public BarrieraManuale(int numeroThread) {
            this.numeroThread = numeroThread;
        }

        /**
         * Chiamato da ogni thread per aspettare alla barriera.
         * Il thread si blocca finché tutti non sono arrivati.
         */
        public void aspetta() throws InterruptedException {
            synchronized (lock) {
                arrivati++;
                System.out.println("[" + Thread.currentThread().getName() +
                        "] Arrivato alla barriera (" + arrivati + "/" + numeroThread + ")");

                // TODO: Implementa la logica della barriera
                // Se arrivati < numeroThread:
                //   - Aspetta con lock.wait()
                // Altrimenti (siamo l'ultimo):
                //   - Sveglia tutti con lock.notifyAll()

                // --- SCRIVI IL TUO CODICE QUI ---


                // --- FINE CODICE ---

                System.out.println("[" + Thread.currentThread().getName() + "] Superata la barriera!");
            }
        }

        public int getArrivati() {
            return arrivati;
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Test Esercizio 4A: Somma Parallela ===");
        int[] numeri = new int[1000];
        for (int i = 0; i < numeri.length; i++) {
            numeri[i] = i + 1;
        }
        long somma = SommaParallela.calcolaSomma(numeri);
        long atteso = (long) numeri.length * (numeri.length + 1) / 2;
        System.out.println("Somma calcolata: " + somma);
        System.out.println("Somma attesa: " + atteso);
        System.out.println("Corretto: " + (somma == atteso));

        System.out.println("\n=== Test Esercizio 4B: Pipeline ===");
        // Valore iniziale: 5
        // Passo 1: 5 * 2 = 10
        // Passo 2: 10 + 10 = 20
        // Passo 3: 20 * 20 = 400
        Pipeline pipeline = new Pipeline(5);
        int risultato = pipeline.esegui();
        System.out.println("Risultato pipeline: " + risultato + " (atteso: 400)");

        System.out.println("\n=== Test Esercizio 4C: Join con Timeout ===");
        List<Runnable> tasks = new ArrayList<>();

        // Task veloce (100ms)
        tasks.add(() -> {
            try {
                Thread.sleep(100);
                System.out.println("[Task-0] Completato!");
            } catch (InterruptedException e) {
                System.out.println("[Task-0] Interrotto!");
            }
        });

        // Task medio (300ms)
        tasks.add(() -> {
            try {
                Thread.sleep(300);
                System.out.println("[Task-1] Completato!");
            } catch (InterruptedException e) {
                System.out.println("[Task-1] Interrotto!");
            }
        });

        // Task lento (1000ms)
        tasks.add(() -> {
            try {
                Thread.sleep(1000);
                System.out.println("[Task-2] Completato!");
            } catch (InterruptedException e) {
                System.out.println("[Task-2] Interrotto!");
            }
        });

        List<Thread> completati = JoinConTimeout.eseguiConTimeout(tasks, 500);
        System.out.println("Completati in tempo: " + completati.size() + " su " + tasks.size());

        System.out.println("\n=== Test Esercizio 4D: Barriera Manuale ===");
        BarrieraManuale barriera = new BarrieraManuale(3);

        for (int i = 0; i < 3; i++) {
            final int id = i;
            new Thread(() -> {
                try {
                    // Simula lavoro variabile
                    Thread.sleep((id + 1) * 200);
                    System.out.println("[Worker-" + id + "] Ho finito il mio lavoro");
                    barriera.aspetta();
                    System.out.println("[Worker-" + id + "] Continuo dopo la barriera");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Worker-" + i).start();
        }

        // Aspetta che tutti finiscano
        Thread.sleep(2000);

        System.out.println("\n=== Tutti i test completati ===");
    }
}
