package it.itis.concurrency.modulo03_executor;

import java.util.concurrent.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 * MODULO 3 - ESERCIZIO 1: ExecutorService Basics
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Modulo 1 (Thread Basics) e Modulo 2 (Sincronizzazione)│
 * │ • Conoscere: Thread, Runnable, start(), join()                          │
 * │ • Questo è il primo esercizio del Modulo 3                              │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  Da terminale: javac + java oppure Maven oppure IDE (clicca ▶ su main)   ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo03_executor.Esercizio01_ExecutorService"
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  STEP 1: Leggi la teoria su ExecutorService vs Thread manuali             ║
 * ║  STEP 2: Completa FixedThreadPool (1A) - crea pool e invia task          ║
 * ║  STEP 3: Completa SingleThreadExecutor (1B) - task in ordine             ║
 * ║  STEP 4: Completa CachedThreadPool (1C) - pool dinamico                  ║
 * ║  STEP 5: IMPORTANTE: chiama sempre shutdown() alla fine!                 ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  ✓ 1A: Vedi "pool-1-thread-X" dove X è tra 1-3 (thread riutilizzati)     ║
 * ║  ✓ 1B: Tutti i task eseguiti da "pool-2-thread-1" (sempre lo stesso)     ║
 * ║  ✓ 1C: Thread creati dinamicamente in base al carico                     ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 1A: FixedThreadPool ===                              │
 * │ [pool-1-thread-1] Task 0 completato                                     │
 * │ [pool-1-thread-2] Task 1 completato                                     │
 * │ [pool-1-thread-3] Task 2 completato                                     │
 * │ [pool-1-thread-1] Task 3 completato  <-- thread RIUTILIZZATO!          │
 * │ ...                                                                     │
 * │ Tutti i 10 task completati con solo 3 thread!                           │
 * │                                                                         │
 * │ === Test Esercizio 1B: SingleThreadExecutor ===                         │
 * │ [pool-2-thread-1] Task 0                                                │
 * │ [pool-2-thread-1] Task 1  <-- sempre lo STESSO thread                  │
 * │ [pool-2-thread-1] Task 2                                                │
 * │ Ordine garantito: task eseguiti in sequenza!                            │
 * │                                                                         │
 * │ === Test Esercizio 1C: CachedThreadPool ===                             │
 * │ Thread creati dinamicamente in base al carico                           │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Comprendere ExecutorService e perché è preferibile a gestire Thread manualmente.
 *
 * TEORIA:
 * Creare Thread manualmente ha diversi problemi:
 * 1. Overhead: creare un thread è costoso (~1MB stack + tempo OS)
 * 2. Gestione: difficile controllare il numero di thread attivi
 * 3. Risorse: troppi thread degradano le performance
 *
 * EXECUTOR FRAMEWORK (java.util.concurrent):
 * - Separa la creazione dei task dalla loro esecuzione
 * - Gestisce un pool di thread riutilizzabili
 * - Fornisce controllo sul ciclo di vita
 *
 * GERARCHIA:
 * Executor (interfaccia base: void execute(Runnable))
 *   └── ExecutorService (aggiunge submit, shutdown, invokeAll, etc.)
 *       └── ScheduledExecutorService (aggiunge scheduling)
 *
 * FACTORY Executors:
 * - newFixedThreadPool(n): Pool di n thread fissi
 * - newCachedThreadPool(): Pool elastico (crea thread on-demand)
 * - newSingleThreadExecutor(): Un solo thread
 * - newScheduledThreadPool(n): Per task schedulati
 *
 * @author Studente
 */
public class Esercizio01_ExecutorService {

    /**
     * ESERCIZIO 1A: Primo ExecutorService
     *
     * Crea un FixedThreadPool e sottometti alcuni task.
     */
    public static class IntroduzioneExecutor {

        /**
         * TODO: Crea un executor con 3 thread ed esegui 10 task.
         * Ogni task deve stampare il proprio ID e il nome del thread che lo esegue.
         */
        public static void eseguiTaskSemplici() throws InterruptedException {
            // --- SCRIVI IL TUO CODICE QUI ---

            // 1. Crea l'executor
            ExecutorService executor = Executors.newFixedThreadPool(3);

            // 2. Sottometti 10 task
            for (int i = 0; i < 10; i++) {
                final int taskId = i;
                // TODO: Usa executor.execute() o executor.submit()
                // Stampa: "[Thread-X] Eseguo task #Y"

            }

            // 3. Shutdown dell'executor
            // TODO: Chiama shutdown() e aspetta la terminazione

            // --- FINE CODICE ---
        }

        /**
         * Confronta il tempo di esecuzione con thread manuali vs executor.
         */
        public static void confrontaPerformance(int numTask) throws InterruptedException {
            Runnable task = () -> {
                // Simula lavoro
                double sum = 0;
                for (int i = 0; i < 100000; i++) {
                    sum += Math.random();
                }
            };

            // Con thread manuali
            long startManuale = System.currentTimeMillis();
            Thread[] threads = new Thread[numTask];
            for (int i = 0; i < numTask; i++) {
                threads[i] = new Thread(task);
                threads[i].start();
            }
            for (Thread t : threads) {
                t.join();
            }
            long tempoManuale = System.currentTimeMillis() - startManuale;

            // Con executor
            long startExecutor = System.currentTimeMillis();
            ExecutorService executor = Executors.newFixedThreadPool(
                    Runtime.getRuntime().availableProcessors());
            for (int i = 0; i < numTask; i++) {
                executor.execute(task);
            }
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.MINUTES);
            long tempoExecutor = System.currentTimeMillis() - startExecutor;

            System.out.println("Thread manuali: " + tempoManuale + "ms");
            System.out.println("ExecutorService: " + tempoExecutor + "ms");
            System.out.println("Core disponibili: " + Runtime.getRuntime().availableProcessors());
        }
    }


    /**
     * ESERCIZIO 1B: Submit vs Execute
     *
     * execute(Runnable): "fire and forget" - non restituisce nulla
     * submit(Runnable): restituisce Future<?> per monitorare il task
     * submit(Callable<T>): restituisce Future<T> con risultato
     */
    public static class SubmitVsExecute {

        /**
         * TODO: Implementa un calcolatore di fattoriale usando Callable e Future.
         *
         * @param n Il numero di cui calcolare il fattoriale
         * @return Il fattoriale di n
         */
        public static long calcolaFattorialeAsync(int n) throws Exception {
            ExecutorService executor = Executors.newSingleThreadExecutor();

            // TODO: Crea un Callable che calcola il fattoriale
            Callable<Long> calcoloFattoriale = () -> {
                // --- SCRIVI IL TUO CODICE QUI ---
                long risultato = 1;
                // Calcola n!

                return risultato;
                // --- FINE CODICE ---
            };

            // TODO: Sottometti il Callable e ottieni il Future
            Future<Long> future = executor.submit(calcoloFattoriale);

            // TODO: Attendi e restituisci il risultato
            try {
                return future.get();  // Blocca finché il risultato non è pronto
            } finally {
                executor.shutdown();
            }
        }

        /**
         * TODO: Gestisci eccezioni in task asincroni.
         */
        public static void gestisciEccezioni() throws InterruptedException {
            ExecutorService executor = Executors.newSingleThreadExecutor();

            // Task che lancia eccezione
            Callable<String> taskProblematico = () -> {
                throw new RuntimeException("Errore nel task!");
            };

            Future<String> future = executor.submit(taskProblematico);

            // TODO: Prova a ottenere il risultato e gestisci l'eccezione
            try {
                // --- SCRIVI IL TUO CODICE QUI ---
                // future.get() lancerà ExecutionException

                // --- FINE CODICE ---
            } catch (ExecutionException e) {
                System.out.println("Eccezione catturata: " + e.getCause().getMessage());
            } finally {
                executor.shutdown();
            }
        }
    }


    /**
     * ESERCIZIO 1C: Tipi di Thread Pool
     *
     * Sperimenta con diversi tipi di pool e osserva il comportamento.
     */
    public static class TipiDiPool {

        /**
         * TODO: Implementa un test che mostra la differenza tra:
         * - FixedThreadPool: numero fisso di thread
         * - CachedThreadPool: crea thread on-demand
         * - SingleThreadExecutor: un solo thread, coda FIFO
         */
        public static void confrontaPool() throws InterruptedException {
            Runnable task = () -> {
                System.out.println("[" + Thread.currentThread().getName() + "] Start");
                try { Thread.sleep(500); } catch (InterruptedException e) {}
                System.out.println("[" + Thread.currentThread().getName() + "] End");
            };

            System.out.println("=== FixedThreadPool(2) ===");
            // TODO: Crea FixedThreadPool con 2 thread
            // Sottometti 5 task
            // Osserva: solo 2 task alla volta, altri in coda

            ExecutorService fixed = Executors.newFixedThreadPool(2);
            // --- COMPLETA ---


            System.out.println("\n=== CachedThreadPool ===");
            // TODO: Crea CachedThreadPool
            // Sottometti 5 task rapidamente
            // Osserva: crea thread per ogni task

            // --- COMPLETA ---


            System.out.println("\n=== SingleThreadExecutor ===");
            // TODO: Crea SingleThreadExecutor
            // Sottometti 3 task
            // Osserva: eseguiti uno alla volta

            // --- COMPLETA ---
        }

        /**
         * Crea un ThreadPool con configurazione custom.
         */
        public static ExecutorService creaPoolCustom(
                int coreSize,
                int maxSize,
                long keepAliveSeconds,
                int queueCapacity) {

            // ThreadPoolExecutor dà controllo totale
            return new ThreadPoolExecutor(
                    coreSize,                          // Thread minimi sempre attivi
                    maxSize,                           // Thread massimi
                    keepAliveSeconds, TimeUnit.SECONDS, // Tempo prima di terminare thread idle
                    new ArrayBlockingQueue<>(queueCapacity), // Coda dei task
                    new ThreadPoolExecutor.CallerRunsPolicy() // Policy quando coda piena
            );
        }
    }


    /**
     * ESERCIZIO 1D: Lifecycle dell'ExecutorService
     *
     * È FONDAMENTALE fare shutdown correttamente!
     */
    public static class LifecycleExecutor {

        /**
         * TODO: Implementa lo shutdown corretto di un ExecutorService.
         *
         * Pattern consigliato:
         * 1. shutdown(): non accetta nuovi task, completa quelli in coda
         * 2. awaitTermination(): aspetta completamento con timeout
         * 3. Se timeout scade, shutdownNow(): interrompe tutto
         */
        public static void shutdownCorretto(ExecutorService executor) {
            // --- SCRIVI IL TUO CODICE QUI ---

            // 1. Rifiuta nuovi task
            executor.shutdown();

            try {
                // 2. Aspetta fino a 30 secondi per completamento
                if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                    // 3. Forza chiusura se non completato
                    List<Runnable> nonEseguiti = executor.shutdownNow();
                    System.out.println("Task non eseguiti: " + nonEseguiti.size());

                    // 4. Aspetta ancora un po' per i task interrotti
                    if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                        System.err.println("Executor non terminato!");
                    }
                }
            } catch (InterruptedException e) {
                // 5. Se interrotti, forza chiusura
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }

            // --- FINE CODICE ---
        }

        /**
         * Dimostra cosa succede se NON fai shutdown.
         */
        public static void demoSenzaShutdown() {
            ExecutorService executor = Executors.newFixedThreadPool(2);
            executor.execute(() -> System.out.println("Task eseguito"));

            // PROBLEMA: I thread del pool sono non-daemon!
            // Se non fai shutdown, il programma non termina mai!

            System.out.println("Metodo terminato, ma i thread del pool sono ancora vivi!");
            System.out.println("Il programma NON terminerà senza shutdown()!");

            // Decommentare per permettere la terminazione:
            // executor.shutdown();
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test Esercizio 1A: Introduzione Executor ===");
        IntroduzioneExecutor.eseguiTaskSemplici();

        System.out.println("\n=== Confronto Performance ===");
        IntroduzioneExecutor.confrontaPerformance(100);

        System.out.println("\n=== Test Esercizio 1B: Submit vs Execute ===");
        long fattoriale = SubmitVsExecute.calcolaFattorialeAsync(10);
        System.out.println("10! = " + fattoriale + " (atteso: 3628800)");

        System.out.println("\n--- Gestione Eccezioni ---");
        SubmitVsExecute.gestisciEccezioni();

        System.out.println("\n=== Test Esercizio 1C: Tipi di Pool ===");
        TipiDiPool.confrontaPool();

        System.out.println("\n=== Test Esercizio 1D: Lifecycle ===");
        ExecutorService testExecutor = Executors.newFixedThreadPool(2);
        testExecutor.execute(() -> {
            try {
                Thread.sleep(1000);
                System.out.println("Task lungo completato");
            } catch (InterruptedException e) {
                System.out.println("Task lungo interrotto");
            }
        });

        System.out.println("Avvio shutdown...");
        LifecycleExecutor.shutdownCorretto(testExecutor);
        System.out.println("Shutdown completato");

        System.out.println("\n=== Tutti i test completati ===");
    }
}
