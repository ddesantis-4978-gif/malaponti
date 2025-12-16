package it.itis.concurrency.modulo03_executor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================================
 * MODULO 3 - ESERCIZIO 4: ScheduledExecutorService
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Esercizio01, Esercizio02, Esercizio03                │
 * │ • Conoscere: ExecutorService, Callable, Future                          │
 * │ • Ultimo esercizio del Modulo 3 - prerequisito per Modulo 4             │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  Da terminale: javac + java oppure Maven oppure IDE (clicca ▶ su main)   ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo03_executor.Esercizio04_ScheduledExecutor"
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  STEP 1: Leggi la teoria sui metodi di ScheduledExecutorService          ║
 * ║  STEP 2: Completa schedule() (4A) - esecuzione dopo delay                ║
 * ║  STEP 3: Completa scheduleAtFixedRate (4B) - ogni N secondi              ║
 * ║  STEP 4: Completa scheduleWithFixedDelay (4C) - N sec dopo la fine       ║
 * ║  STEP 5: Nota la differenza tra FixedRate e FixedDelay!                  ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  ✓ 4A: Task eseguito circa 2 secondi dopo la schedulazione               ║
 * ║  ✓ 4B: Esecuzioni ogni 1 secondo (indipendente dalla durata task)        ║
 * ║  ✓ 4C: 1 secondo dopo la FINE del task precedente                        ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 4A: schedule() con Delay ===                         │
 * │ [14:30:00.000] Task schedulato per esecuzione tra 2 secondi             │
 * │ [14:30:02.005] Task eseguito!  <-- circa 2 secondi dopo                │
 * │                                                                         │
 * │ === Test Esercizio 4B: scheduleAtFixedRate ===                          │
 * │ [14:30:05.000] Esecuzione #1                                            │
 * │ [14:30:06.000] Esecuzione #2  <-- ogni 1 secondo                       │
 * │ [14:30:07.000] Esecuzione #3                                            │
 * │ ...                                                                     │
 * │                                                                         │
 * │ === Test Esercizio 4C: scheduleWithFixedDelay ===                       │
 * │ [14:30:10.000] Inizio task (dura 300ms)                                 │
 * │ [14:30:10.300] Fine task                                                │
 * │ [14:30:11.300] Inizio task  <-- 1 sec DOPO la fine del precedente      │
 * │ ...                                                                     │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Imparare a schedulare task per esecuzione ritardata o periodica.
 *
 * TEORIA:
 * ScheduledExecutorService estende ExecutorService con metodi per scheduling:
 *
 * 1. schedule(Runnable/Callable, delay, unit)
 *    Esegue UNA volta dopo il delay
 *
 * 2. scheduleAtFixedRate(Runnable, initialDelay, period, unit)
 *    Esegue periodicamente a intervalli FISSI
 *    (se un'esecuzione è lenta, la successiva parte comunque)
 *
 * 3. scheduleWithFixedDelay(Runnable, initialDelay, delay, unit)
 *    Esegue periodicamente con delay FISSO tra fine e inizio
 *    (attende sempre 'delay' dopo il completamento)
 *
 * DIFFERENZA scheduleAtFixedRate vs scheduleWithFixedDelay:
 *
 * scheduleAtFixedRate(task, 0, 1000, ms) con task che dura 300ms:
 *   |--task--|        |--task--|        |--task--|
 *   0        300      1000     1300     2000     2300  (ms)
 *   ^        ^        ^        ^        ^        ^
 *   avvio   fine     avvio    fine     avvio    fine
 *
 * scheduleWithFixedDelay(task, 0, 1000, ms) con task che dura 300ms:
 *   |--task--|              |--task--|              |--task--|
 *   0        300      1300  1600     2600     ...
 *            |<--1000ms-->|         |<--1000ms-->|
 *
 * @author Studente
 */
public class Esercizio04_ScheduledExecutor {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private static String now() {
        return LocalDateTime.now().format(TIME_FORMAT);
    }


    /**
     * ESERCIZIO 4A: Task Ritardato
     *
     * Esegui un task dopo un certo delay.
     */
    public static class TaskRitardato {

        /**
         * TODO: Esegui un task dopo il delay specificato.
         *
         * @return ScheduledFuture per controllare lo stato
         */
        public static ScheduledFuture<?> eseguiDopo(
                ScheduledExecutorService scheduler,
                Runnable task,
                long delayMs) {

            // --- SCRIVI IL TUO CODICE QUI ---
            return scheduler.schedule(task, delayMs, TimeUnit.MILLISECONDS);
            // --- FINE CODICE ---
        }

        /**
         * TODO: Esegui un Callable dopo il delay e ottieni il risultato.
         */
        public static <T> ScheduledFuture<T> calcolaDopo(
                ScheduledExecutorService scheduler,
                Callable<T> task,
                long delayMs) {

            // --- SCRIVI IL TUO CODICE QUI ---
            return scheduler.schedule(task, delayMs, TimeUnit.MILLISECONDS);
            // --- FINE CODICE ---
        }

        /**
         * Demo: timeout con scheduled task.
         * Se il task principale non completa in tempo, cancellalo.
         */
        public static <T> T eseguiConTimeout(
                ExecutorService executor,
                ScheduledExecutorService scheduler,
                Callable<T> task,
                long timeoutMs) throws Exception {

            Future<T> future = executor.submit(task);

            // Schedula la cancellazione
            ScheduledFuture<?> canceller = scheduler.schedule(() -> {
                if (!future.isDone()) {
                    System.out.println("[" + now() + "] Timeout! Cancello il task.");
                    future.cancel(true);
                }
            }, timeoutMs, TimeUnit.MILLISECONDS);

            try {
                T result = future.get();
                canceller.cancel(false);  // Non serve più
                return result;
            } catch (CancellationException e) {
                throw new TimeoutException("Task cancellato per timeout");
            }
        }
    }


    /**
     * ESERCIZIO 4B: Task Periodici
     *
     * Esegui task a intervalli regolari.
     */
    public static class TaskPeriodici {

        /**
         * TODO: Crea un heartbeat che stampa un messaggio ogni N ms.
         */
        public static ScheduledFuture<?> avviaHeartbeat(
                ScheduledExecutorService scheduler,
                String nome,
                long intervalloMs) {

            AtomicInteger contatore = new AtomicInteger(0);

            // --- SCRIVI IL TUO CODICE QUI ---
            return scheduler.scheduleAtFixedRate(() -> {
                int n = contatore.incrementAndGet();
                System.out.println("[" + now() + "] Heartbeat " + nome + " #" + n);
            }, 0, intervalloMs, TimeUnit.MILLISECONDS);
            // --- FINE CODICE ---
        }

        /**
         * TODO: Confronta scheduleAtFixedRate vs scheduleWithFixedDelay.
         */
        public static void confrontaScheduling(
                ScheduledExecutorService scheduler) throws InterruptedException {

            System.out.println("=== scheduleAtFixedRate (periodo 500ms, task dura 200ms) ===");

            // Task con scheduleAtFixedRate
            AtomicInteger counterRate = new AtomicInteger(0);
            ScheduledFuture<?> atRate = scheduler.scheduleAtFixedRate(() -> {
                int n = counterRate.incrementAndGet();
                System.out.println("[" + now() + "] FixedRate #" + n + " START");
                try { Thread.sleep(200); } catch (InterruptedException e) {}
                System.out.println("[" + now() + "] FixedRate #" + n + " END");
            }, 0, 500, TimeUnit.MILLISECONDS);

            Thread.sleep(2000);
            atRate.cancel(false);

            Thread.sleep(500);  // Pausa tra i test

            System.out.println("\n=== scheduleWithFixedDelay (delay 500ms, task dura 200ms) ===");

            // Task con scheduleWithFixedDelay
            AtomicInteger counterDelay = new AtomicInteger(0);
            ScheduledFuture<?> withDelay = scheduler.scheduleWithFixedDelay(() -> {
                int n = counterDelay.incrementAndGet();
                System.out.println("[" + now() + "] FixedDelay #" + n + " START");
                try { Thread.sleep(200); } catch (InterruptedException e) {}
                System.out.println("[" + now() + "] FixedDelay #" + n + " END");
            }, 0, 500, TimeUnit.MILLISECONDS);

            Thread.sleep(2500);
            withDelay.cancel(false);
        }
    }


    /**
     * ESERCIZIO 4C: Scheduler Avanzato
     *
     * Implementa pattern comuni con ScheduledExecutorService.
     */
    public static class SchedulerAvanzato {

        /**
         * TODO: Implementa un task con retry automatico.
         *
         * Se il task fallisce, riprovalo dopo un delay crescente (exponential backoff).
         *
         * @param maxTentativi Numero massimo di tentativi
         * @param baseDelayMs Delay base (raddoppia ad ogni retry)
         */
        public static <T> CompletableFuture<T> eseguiConRetry(
                ScheduledExecutorService scheduler,
                Callable<T> task,
                int maxTentativi,
                long baseDelayMs) {

            CompletableFuture<T> risultato = new CompletableFuture<>();

            // --- SCRIVI IL TUO CODICE QUI ---
            // Crea una classe interna o usa ricorsione per i retry

            class RetryTask implements Runnable {
                int tentativo = 1;
                long delayCorrente = baseDelayMs;

                @Override
                public void run() {
                    try {
                        T value = task.call();
                        risultato.complete(value);
                    } catch (Exception e) {
                        System.out.println("[" + now() + "] Tentativo " + tentativo +
                                " fallito: " + e.getMessage());

                        if (tentativo < maxTentativi) {
                            tentativo++;
                            System.out.println("[" + now() + "] Riprovo tra " + delayCorrente + "ms");
                            scheduler.schedule(this, delayCorrente, TimeUnit.MILLISECONDS);
                            delayCorrente *= 2;  // Exponential backoff
                        } else {
                            risultato.completeExceptionally(
                                    new RuntimeException("Fallito dopo " + maxTentativi + " tentativi", e));
                        }
                    }
                }
            }

            scheduler.schedule(new RetryTask(), 0, TimeUnit.MILLISECONDS);
            // --- FINE CODICE ---

            return risultato;
        }

        /**
         * TODO: Implementa un rate limiter.
         *
         * Esegue al massimo N task al secondo.
         */
        public static class RateLimiter {

            private final ScheduledExecutorService scheduler;
            private final int tasksPerSecondo;
            private final BlockingQueue<Runnable> coda = new LinkedBlockingQueue<>();

            public RateLimiter(ScheduledExecutorService scheduler, int tasksPerSecondo) {
                this.scheduler = scheduler;
                this.tasksPerSecondo = tasksPerSecondo;

                // Avvia il consumatore di task
                long intervalloMs = 1000 / tasksPerSecondo;
                scheduler.scheduleAtFixedRate(this::eseguiProssimo,
                        0, intervalloMs, TimeUnit.MILLISECONDS);
            }

            private void eseguiProssimo() {
                Runnable task = coda.poll();
                if (task != null) {
                    try {
                        task.run();
                    } catch (Exception e) {
                        System.err.println("Errore in task: " + e.getMessage());
                    }
                }
            }

            /**
             * Sottometti un task (verrà eseguito rispettando il rate limit).
             */
            public void submit(Runnable task) {
                coda.offer(task);
            }

            public int getTaskInCoda() {
                return coda.size();
            }
        }
    }


    /**
     * ESERCIZIO 4D: Applicazione Pratica - Job Scheduler
     *
     * Implementa un semplice job scheduler che può:
     * - Schedulare job una tantum
     * - Schedulare job periodici
     * - Cancellare job
     * - Listare job attivi
     */
    public static class SimpleJobScheduler {

        private final ScheduledExecutorService scheduler;
        private final ConcurrentHashMap<String, ScheduledFuture<?>> jobs = new ConcurrentHashMap<>();
        private final AtomicInteger jobIdCounter = new AtomicInteger(0);

        public SimpleJobScheduler(int threads) {
            this.scheduler = Executors.newScheduledThreadPool(threads);
        }

        /**
         * TODO: Schedula un job una tantum.
         */
        public String scheduleOnce(String nome, Runnable task, long delayMs) {
            String jobId = nome + "-" + jobIdCounter.incrementAndGet();

            // --- SCRIVI IL TUO CODICE QUI ---
            ScheduledFuture<?> future = scheduler.schedule(() -> {
                System.out.println("[" + now() + "] Eseguo job: " + jobId);
                task.run();
                jobs.remove(jobId);  // Rimuovi quando completato
            }, delayMs, TimeUnit.MILLISECONDS);

            jobs.put(jobId, future);
            // --- FINE CODICE ---

            return jobId;
        }

        /**
         * TODO: Schedula un job periodico.
         */
        public String schedulePeriodic(String nome, Runnable task, long intervalloMs) {
            String jobId = nome + "-" + jobIdCounter.incrementAndGet();

            // --- SCRIVI IL TUO CODICE QUI ---
            ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(() -> {
                System.out.println("[" + now() + "] Eseguo job periodico: " + jobId);
                task.run();
            }, 0, intervalloMs, TimeUnit.MILLISECONDS);

            jobs.put(jobId, future);
            // --- FINE CODICE ---

            return jobId;
        }

        /**
         * Cancella un job.
         */
        public boolean cancel(String jobId) {
            ScheduledFuture<?> future = jobs.remove(jobId);
            if (future != null) {
                return future.cancel(false);
            }
            return false;
        }

        /**
         * Lista tutti i job attivi.
         */
        public void listaJobs() {
            System.out.println("=== Jobs Attivi ===");
            jobs.forEach((id, future) -> {
                String stato = future.isDone() ? "COMPLETATO" :
                        future.isCancelled() ? "CANCELLATO" : "ATTIVO";
                System.out.println("  " + id + ": " + stato);
            });
        }

        public void shutdown() {
            scheduler.shutdown();
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);

        System.out.println("=== Test Esercizio 4A: Task Ritardato ===");
        System.out.println("[" + now() + "] Schedulando task tra 500ms...");

        ScheduledFuture<?> delayed = TaskRitardato.eseguiDopo(scheduler,
                () -> System.out.println("[" + now() + "] Task eseguito!"), 500);

        Thread.sleep(700);

        System.out.println("\n--- Callable con delay ---");
        ScheduledFuture<Integer> calcolo = TaskRitardato.calcolaDopo(scheduler,
                () -> {
                    System.out.println("[" + now() + "] Calcolo in corso...");
                    return 42;
                }, 300);

        System.out.println("Risultato: " + calcolo.get());

        System.out.println("\n=== Test Esercizio 4B: Task Periodici ===");
        ScheduledFuture<?> heartbeat = TaskPeriodici.avviaHeartbeat(scheduler, "Server", 300);
        Thread.sleep(1500);
        heartbeat.cancel(false);
        System.out.println("Heartbeat fermato");

        Thread.sleep(500);

        System.out.println("\n--- Confronto scheduling ---");
        TaskPeriodici.confrontaScheduling(scheduler);

        System.out.println("\n=== Test Esercizio 4C: Retry con Backoff ===");
        AtomicInteger tentativi = new AtomicInteger(0);

        CompletableFuture<String> conRetry = SchedulerAvanzato.eseguiConRetry(scheduler,
                () -> {
                    int n = tentativi.incrementAndGet();
                    if (n < 3) {
                        throw new RuntimeException("Errore simulato #" + n);
                    }
                    return "Successo al tentativo " + n;
                }, 5, 100);

        System.out.println("Risultato: " + conRetry.get());

        System.out.println("\n=== Test Esercizio 4D: Job Scheduler ===");
        SimpleJobScheduler jobScheduler = new SimpleJobScheduler(2);

        String job1 = jobScheduler.scheduleOnce("Backup",
                () -> System.out.println("  Eseguo backup..."), 500);

        String job2 = jobScheduler.schedulePeriodic("Cleanup",
                () -> System.out.println("  Eseguo cleanup..."), 400);

        String job3 = jobScheduler.scheduleOnce("Email",
                () -> System.out.println("  Invio email..."), 1000);

        jobScheduler.listaJobs();

        Thread.sleep(1500);

        System.out.println("\nCancello job cleanup...");
        jobScheduler.cancel(job2);

        jobScheduler.listaJobs();

        Thread.sleep(500);
        jobScheduler.shutdown();

        scheduler.shutdown();
        scheduler.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\n=== Tutti i test completati ===");
    }
}
