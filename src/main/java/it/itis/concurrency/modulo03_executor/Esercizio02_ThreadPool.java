package it.itis.concurrency.modulo03_executor;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================================
 * MODULO 3 - ESERCIZIO 2: ThreadPoolExecutor Avanzato
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Esercizio01_ExecutorService                          │
 * │ • Conoscere: ExecutorService, submit(), shutdown()                      │
 * │ • Conoscere: differenza tra i tipi di pool base                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  Da terminale: javac + java oppure Maven oppure IDE (clicca ▶ su main)   ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo03_executor.Esercizio02_ThreadPool"
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  STEP 1: Leggi la teoria sui parametri di ThreadPoolExecutor             ║
 * ║  STEP 2: Completa CustomThreadFactory (2A) - nomi thread personalizzati  ║
 * ║  STEP 3: Completa Pool Configurato (2B) - core/max/queue                 ║
 * ║  STEP 4: Completa RejectionPolicy (2C) - gestisci task rifiutati        ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  ✓ 2A: Vedi "[MyPool-Worker-X]" invece di nomi default                   ║
 * ║  ✓ 2B: Pool accetta task fino a coreSize + queueSize + (max-core)        ║
 * ║  ✓ 2C: RejectedExecutionException o CallerRunsPolicy eseguono nel main   ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 2A: Custom ThreadFactory ===                         │
 * │ [MyPool-Worker-1] Task eseguito                                         │
 * │ [MyPool-Worker-2] Task eseguito  <-- nomi personalizzati!              │
 * │                                                                         │
 * │ === Test Esercizio 2B: Pool Configurato ===                             │
 * │ Core: 2, Max: 5, Queue: 10                                              │
 * │ Task accettati: 15 (2 in esecuzione + 10 in coda + 3 extra thread)     │
 * │ Task rifiutato! (RejectedExecutionException o policy alternativa)       │
 * │                                                                         │
 * │ === Test Esercizio 2C: RejectionPolicy ===                              │
 * │ CallerRunsPolicy: task eseguito nel thread main                         │
 * │ DiscardPolicy: task scartato silenziosamente                            │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Configurare ThreadPoolExecutor per casi d'uso specifici.
 *
 * TEORIA:
 * ThreadPoolExecutor è la classe base per tutti i pool.
 * I factory method di Executors creano ThreadPoolExecutor pre-configurati.
 *
 * PARAMETRI CHIAVE:
 *
 * 1. corePoolSize: Thread sempre attivi (anche se idle)
 * 2. maximumPoolSize: Thread massimi quando la coda è piena
 * 3. keepAliveTime: Tempo prima di terminare thread extra (> core)
 * 4. workQueue: Coda per task in attesa
 * 5. threadFactory: Come creare nuovi thread
 * 6. rejectedExecutionHandler: Cosa fare quando coda piena e max raggiunto
 *
 * TIPI DI CODA:
 * - LinkedBlockingQueue: illimitata (usata da FixedThreadPool)
 * - ArrayBlockingQueue: limitata
 * - SynchronousQueue: nessun buffer (usata da CachedThreadPool)
 * - PriorityBlockingQueue: ordinata per priorità
 *
 * REJECTION POLICIES:
 * - AbortPolicy: lancia RejectedExecutionException (default)
 * - CallerRunsPolicy: esegue nel thread chiamante
 * - DiscardPolicy: ignora silenziosamente
 * - DiscardOldestPolicy: scarta il task più vecchio in coda
 *
 * @author Studente
 */
public class Esercizio02_ThreadPool {

    /**
     * ESERCIZIO 2A: Custom ThreadFactory
     *
     * ThreadFactory permette di personalizzare la creazione dei thread:
     * - Nome personalizzato
     * - Priorità
     * - Daemon status
     * - Handler per eccezioni non catturate
     */
    public static class CustomThreadFactory implements ThreadFactory {

        private final String prefissoNome;
        private final AtomicInteger contatore = new AtomicInteger(1);
        private final boolean daemon;
        private final Thread.UncaughtExceptionHandler exceptionHandler;

        public CustomThreadFactory(String prefissoNome, boolean daemon) {
            this.prefissoNome = prefissoNome;
            this.daemon = daemon;
            this.exceptionHandler = (t, e) -> {
                System.err.println("[" + t.getName() + "] Eccezione non catturata: " + e.getMessage());
            };
        }

        @Override
        public Thread newThread(Runnable r) {
            // TODO: Crea un thread personalizzato
            // 1. Crea il thread con il Runnable fornito
            // 2. Imposta il nome usando prefissoNome e contatore
            // 3. Imposta daemon
            // 4. Imposta l'exception handler
            // 5. Restituisci il thread

            // --- SCRIVI IL TUO CODICE QUI ---
            Thread t = new Thread(r);
            t.setName(prefissoNome + "-" + contatore.getAndIncrement());
            t.setDaemon(daemon);
            t.setUncaughtExceptionHandler(exceptionHandler);
            return t;
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 2B: Pool per Task CPU-Bound
     *
     * Task CPU-bound: calcoli intensivi che usano la CPU al 100%
     * Regola: coreSize = numero di CPU
     * Non serve avere più thread delle CPU disponibili!
     */
    public static class PoolCpuBound {

        /**
         * TODO: Crea un pool ottimizzato per task CPU-bound.
         */
        public static ExecutorService creaPool() {
            int cpus = Runtime.getRuntime().availableProcessors();

            // --- SCRIVI IL TUO CODICE QUI ---
            // Crea un pool con:
            // - coreSize = numero CPU
            // - maxSize = numero CPU (non serve di più)
            // - Coda limitata (evita memory overflow)
            // - Custom thread factory

            return new ThreadPoolExecutor(
                    cpus,
                    cpus,
                    0L, TimeUnit.MILLISECONDS,
                    new LinkedBlockingQueue<>(1000),
                    new CustomThreadFactory("CPU-Worker", false)
            );
            // --- FINE CODICE ---
        }

        /**
         * Task CPU-bound di esempio: calcolo numeri primi.
         */
        public static Callable<Integer> contaPrimiIn(int da, int a) {
            return () -> {
                int count = 0;
                for (int n = da; n <= a; n++) {
                    if (isPrimo(n)) count++;
                }
                return count;
            };
        }

        private static boolean isPrimo(int n) {
            if (n < 2) return false;
            if (n == 2) return true;
            if (n % 2 == 0) return false;
            for (int i = 3; i * i <= n; i += 2) {
                if (n % i == 0) return false;
            }
            return true;
        }
    }


    /**
     * ESERCIZIO 2C: Pool per Task I/O-Bound
     *
     * Task I/O-bound: passano molto tempo in attesa (rete, disco, etc.)
     * Regola: più thread delle CPU perché spesso sono bloccati in attesa
     * Tipico: coreSize = 2 * CPU, o anche di più
     */
    public static class PoolIoBound {

        /**
         * TODO: Crea un pool ottimizzato per task I/O-bound.
         */
        public static ExecutorService creaPool() {
            int cpus = Runtime.getRuntime().availableProcessors();

            // --- SCRIVI IL TUO CODICE QUI ---
            // Crea un pool con:
            // - coreSize = 2 * CPU (o più)
            // - maxSize = 4 * CPU
            // - keepAlive breve (thread in più vengono terminati rapidamente)

            return new ThreadPoolExecutor(
                    cpus * 2,
                    cpus * 4,
                    60L, TimeUnit.SECONDS,
                    new LinkedBlockingQueue<>(500),
                    new CustomThreadFactory("IO-Worker", false)
            );
            // --- FINE CODICE ---
        }

        /**
         * Simula un task I/O-bound (es: chiamata HTTP).
         */
        public static Callable<String> simulaChiamataHttp(String url, long latenzaMs) {
            return () -> {
                Thread.sleep(latenzaMs);  // Simula latenza di rete
                return "Risposta da " + url;
            };
        }
    }


    /**
     * ESERCIZIO 2D: Rejection Policy Custom
     *
     * Implementa una policy personalizzata che logga i task rifiutati
     * e opzionalmente li salva per riprova successiva.
     */
    public static class LoggingRejectionPolicy implements RejectedExecutionHandler {

        private final AtomicInteger rifiutati = new AtomicInteger(0);
        private final BlockingQueue<Runnable> codaRecupero;

        public LoggingRejectionPolicy(BlockingQueue<Runnable> codaRecupero) {
            this.codaRecupero = codaRecupero;
        }

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
            // TODO: Implementa la policy
            // 1. Incrementa il contatore
            // 2. Logga il rifiuto
            // 3. Se la coda di recupero non è piena, aggiungi il task
            // 4. Altrimenti, esegui nel thread chiamante (fallback)

            // --- SCRIVI IL TUO CODICE QUI ---
            int count = rifiutati.incrementAndGet();
            System.err.println("[RIFIUTATO #" + count + "] Task rifiutato: " + r);

            // Tenta di salvare per recupero
            if (codaRecupero != null && codaRecupero.offer(r)) {
                System.out.println("Task salvato per riprova");
            } else {
                // Fallback: esegui nel chiamante
                if (!executor.isShutdown()) {
                    System.out.println("Esecuzione nel thread chiamante");
                    r.run();
                }
            }
            // --- FINE CODICE ---
        }

        public int getNumeroRifiutati() {
            return rifiutati.get();
        }
    }


    /**
     * ESERCIZIO 2E: Monitoraggio del Pool
     *
     * ThreadPoolExecutor espone statistiche utili per il monitoraggio.
     */
    public static class MonitorPool {

        /**
         * Stampa lo stato corrente del pool.
         */
        public static void stampaStato(ThreadPoolExecutor pool) {
            System.out.println("=== Stato Pool ===");
            System.out.println("Pool Size: " + pool.getPoolSize());
            System.out.println("Active Count: " + pool.getActiveCount());
            System.out.println("Queued Tasks: " + pool.getQueue().size());
            System.out.println("Completed Tasks: " + pool.getCompletedTaskCount());
            System.out.println("Total Tasks: " + pool.getTaskCount());
            System.out.println("Core Size: " + pool.getCorePoolSize());
            System.out.println("Max Size: " + pool.getMaximumPoolSize());
            System.out.println("Is Shutdown: " + pool.isShutdown());
            System.out.println("Is Terminated: " + pool.isTerminated());
        }

        /**
         * TODO: Crea un monitor che stampa lo stato periodicamente.
         *
         * @param pool Il pool da monitorare
         * @param intervalloMs Intervallo tra le stampe
         * @return ScheduledFuture per cancellare il monitoring
         */
        public static ScheduledFuture<?> avviaMonitoring(
                ThreadPoolExecutor pool,
                long intervalloMs) {

            ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

            // --- SCRIVI IL TUO CODICE QUI ---
            // Usa scheduleAtFixedRate per eseguire stampaStato periodicamente

            return scheduler.scheduleAtFixedRate(
                    () -> stampaStato(pool),
                    0,
                    intervalloMs,
                    TimeUnit.MILLISECONDS
            );
            // --- FINE CODICE ---
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test Esercizio 2A: Custom ThreadFactory ===");
        ExecutorService customPool = Executors.newFixedThreadPool(3,
                new CustomThreadFactory("MyApp-Worker", false));

        for (int i = 0; i < 5; i++) {
            customPool.execute(() -> {
                System.out.println("[" + Thread.currentThread().getName() + "] Task eseguito");
            });
        }
        customPool.shutdown();
        customPool.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\n=== Test Esercizio 2B: Pool CPU-Bound ===");
        ExecutorService cpuPool = PoolCpuBound.creaPool();

        long start = System.currentTimeMillis();
        var futures = new java.util.ArrayList<Future<Integer>>();

        // Dividi il lavoro in chunk
        int range = 100000;
        int chunks = Runtime.getRuntime().availableProcessors();
        int chunkSize = range / chunks;

        for (int i = 0; i < chunks; i++) {
            int da = i * chunkSize + 1;
            int a = (i == chunks - 1) ? range : (i + 1) * chunkSize;
            futures.add(cpuPool.submit(PoolCpuBound.contaPrimiIn(da, a)));
        }

        int totale = 0;
        for (var f : futures) {
            totale += f.get();
        }

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("Numeri primi fino a " + range + ": " + totale);
        System.out.println("Tempo: " + elapsed + "ms con " + chunks + " thread");

        cpuPool.shutdown();

        System.out.println("\n=== Test Esercizio 2C: Pool I/O-Bound ===");
        ExecutorService ioPool = PoolIoBound.creaPool();

        start = System.currentTimeMillis();
        var ioFutures = new java.util.ArrayList<Future<String>>();

        // Simula 20 chiamate HTTP parallele
        for (int i = 0; i < 20; i++) {
            ioFutures.add(ioPool.submit(
                    PoolIoBound.simulaChiamataHttp("http://api" + i + ".com", 200)));
        }

        for (var f : ioFutures) {
            f.get();  // Aspetta completamento
        }

        elapsed = System.currentTimeMillis() - start;
        System.out.println("20 chiamate HTTP simulate in " + elapsed + "ms");
        System.out.println("(Sequenzialmente sarebbero ~4000ms)");

        ioPool.shutdown();

        System.out.println("\n=== Test Esercizio 2D: Rejection Policy ===");
        BlockingQueue<Runnable> codaRecupero = new LinkedBlockingQueue<>();
        LoggingRejectionPolicy policy = new LoggingRejectionPolicy(codaRecupero);

        // Pool molto piccolo per forzare rifiuti
        ThreadPoolExecutor smallPool = new ThreadPoolExecutor(
                1, 1, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(2),  // Coda molto piccola
                policy
        );

        // Sottometti più task di quanti il pool possa gestire
        for (int i = 0; i < 10; i++) {
            final int id = i;
            try {
                smallPool.execute(() -> {
                    try {
                        Thread.sleep(100);
                        System.out.println("Task " + id + " completato");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            } catch (RejectedExecutionException e) {
                System.out.println("Task " + id + " rifiutato con eccezione");
            }
        }

        smallPool.shutdown();
        smallPool.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("Task rifiutati totali: " + policy.getNumeroRifiutati());

        System.out.println("\n=== Test Esercizio 2E: Monitoring ===");
        ThreadPoolExecutor monitoredPool = (ThreadPoolExecutor)
                Executors.newFixedThreadPool(2);

        // Avvia monitoring
        ScheduledFuture<?> monitor = MonitorPool.avviaMonitoring(monitoredPool, 500);

        // Sottometti task
        for (int i = 0; i < 10; i++) {
            monitoredPool.execute(() -> {
                try { Thread.sleep(300); } catch (InterruptedException e) {}
            });
        }

        Thread.sleep(2000);  // Lascia tempo per il monitoring
        monitor.cancel(true);
        monitoredPool.shutdown();
        monitoredPool.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\n=== Tutti i test completati ===");
    }
}
