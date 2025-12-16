package it.itis.concurrency.modulo01_thread_basics;

/**
 * ============================================================================
 * MODULO 1 - ESERCIZIO 3: Ciclo di Vita del Thread
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Esercizio01, Esercizio02                             │
 * │ • Conoscere: start(), run(), Thread.sleep(), join()                     │
 * │ • Conoscere: synchronized, wait(), notify() (introdotti qui)            │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  METODO 1: Da terminale                                                   ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  javac -d target src/main/java/it/itis/concurrency/modulo01_thread_basics/Esercizio03_ThreadLifecycle.java
 * ║  java -cp target it.itis.concurrency.modulo01_thread_basics.Esercizio03_ThreadLifecycle
 * ║                                                                           ║
 * ║  METODO 2: Con Maven                                                      ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo01_thread_basics.Esercizio03_ThreadLifecycle"
 * ║                                                                           ║
 * ║  METODO 3: Da IDE - Clicca ▶ accanto al metodo main                      ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  STEP 1: Studia il diagramma degli stati del thread nella teoria         ║
 * ║                                                                           ║
 * ║  STEP 2: Completa ThreadStateObserver (3A) - Osserva stati del thread    ║
 * ║          → Implementa il loop che monitora getState()                     ║
 * ║                                                                           ║
 * ║  STEP 3: Completa ThreadControllabile (3B) - Pausa e riprendi            ║
 * ║          → Usa wait() per mettere in pausa                                ║
 * ║          → Usa notify() per riprendere                                    ║
 * ║                                                                           ║
 * ║  STEP 4: DimostraStati (3C) è già implementato - osserva gli stati       ║
 * ║                                                                           ║
 * ║  STEP 5: Esegui il main e verifica di vedere le transizioni di stato     ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  ✓ Esercizio 3A CORRETTO se:                                              ║
 * ║    - Vedi transizioni tipo: RUNNABLE -> TIMED_WAITING -> ...             ║
 * ║    - Termina con TERMINATED                                               ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 3B CORRETTO se:                                              ║
 * ║    - Il thread si mette in pausa (stato WAITING)                          ║
 * ║    - Il thread riprende dopo riprendi()                                   ║
 * ║    - Il thread termina dopo termina()                                     ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 3C: Osserva i vari stati durante l'esecuzione               ║
 * ║    - TIMED_WAITING durante sleep()                                        ║
 * ║    - BLOCKED mentre aspetta il lock                                       ║
 * ║    - WAITING durante join()                                               ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Comprendere gli stati di un thread e le transizioni tra di essi.
 *
 * TEORIA - Stati del Thread (Thread.State):
 *
 * 1. NEW: Thread creato ma non ancora avviato
 *    - Creato con new Thread()
 *    - start() non ancora chiamato
 *
 * 2. RUNNABLE: Thread in esecuzione o pronto per essere eseguito
 *    - Dopo la chiamata a start()
 *    - Lo scheduler decide quando effettivamente viene eseguito
 *
 * 3. BLOCKED: Thread bloccato in attesa di un lock
 *    - Sta cercando di entrare in un blocco synchronized
 *    - Un altro thread detiene il lock
 *
 * 4. WAITING: Thread in attesa indefinita
 *    - Object.wait() senza timeout
 *    - Thread.join() senza timeout
 *    - LockSupport.park()
 *
 * 5. TIMED_WAITING: Thread in attesa con timeout
 *    - Thread.sleep(ms)
 *    - Object.wait(timeout)
 *    - Thread.join(timeout)
 *
 * 6. TERMINATED: Thread terminato
 *    - Il metodo run() è completato
 *    - È stata lanciata un'eccezione non gestita
 *
 * DIAGRAMMA STATI:
 *
 *    NEW ──start()──> RUNNABLE <──────────────────────┐
 *                        │                            │
 *                        ├──sleep()/wait(t)──> TIMED_WAITING
 *                        │                            │
 *                        ├──wait()/join()────> WAITING
 *                        │                            │
 *                        ├──synchronized────> BLOCKED─┘
 *                        │
 *                        └──run() ends──> TERMINATED
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 3A: ThreadStateObserver ===                          │
 * │ Stato iniziale: NEW                                                     │
 * │ Transizioni osservate: RUNNABLE -> TIMED_WAITING -> RUNNABLE ->         │
 * │                        TIMED_WAITING -> RUNNABLE -> TERMINATED          │
 * │                                                                         │
 * │ === Test Esercizio 3B: ThreadControllabile ===                          │
 * │ [ThreadControllabile] Iterazione #1                                     │
 * │ [ThreadControllabile] Iterazione #2                                     │
 * │ [ThreadControllabile] Iterazione #3                                     │
 * │ >> Metto in pausa                                                       │
 * │ Stato dopo pausa: WAITING                                               │
 * │ >> Riprendo                                                             │
 * │ [ThreadControllabile] Iterazione #4                                     │
 * │ [ThreadControllabile] Iterazione #5                                     │
 * │ >> Termino                                                              │
 * │ [ThreadControllabile] Terminato dopo 5 iterazioni                       │
 * │ Iterazioni totali: 5                                                    │
 * │                                                                         │
 * │ === Test Esercizio 3C: DimostraStati ===                                │
 * │ [LockHolder] Ho il lock, lo tengo per 1 secondo                         │
 * │ [DimostraStati] Entro in sleep (TIMED_WAITING)                          │
 * │   Stato: TIMED_WAITING | Fase: SLEEP                                    │
 * │ ...                                                                     │
 * │   Stato: BLOCKED | Fase: ACQUIRING_LOCK                                 │
 * │ ...                                                                     │
 * │   Stato: WAITING | Fase: JOINING                                        │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * @author Studente
 */
public class Esercizio03_ThreadLifecycle {

    /**
     * ESERCIZIO 3A: Osservatore di Stati
     *
     * Crea una classe che monitora e registra i cambiamenti di stato
     * di un thread target.
     */
    public static class ThreadStateObserver implements Runnable {

        private final Thread threadDaOsservare;
        private final StringBuilder logStati = new StringBuilder();
        private volatile boolean continua = true;
        private Thread.State ultimoStato = null;

        public ThreadStateObserver(Thread threadDaOsservare) {
            this.threadDaOsservare = threadDaOsservare;
        }

        @Override
        public void run() {
            // TODO: Implementa il monitoraggio degli stati
            // 1. Mentre 'continua' è true:
            //    a. Ottieni lo stato corrente del thread con getState()
            //    b. Se lo stato è diverso da ultimoStato:
            //       - Registra la transizione chiamando registraStato()
            //       - Aggiorna ultimoStato
            //    c. Se lo stato è TERMINATED, imposta continua = false
            //    d. Fai un breve sleep (1ms) per non sovraccaricare la CPU

            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        private void registraStato(Thread.State stato) {
            if (logStati.length() > 0) {
                logStati.append(" -> ");
            }
            logStati.append(stato.name());
        }

        public void ferma() {
            continua = false;
        }

        public String getLogStati() {
            return logStati.toString();
        }
    }


    /**
     * ESERCIZIO 3B: Thread Controllabile
     *
     * Crea un thread che può essere messo in pausa e ripreso.
     * Questo dimostra l'uso di wait() e notify().
     *
     * NOTA: wait() e notify() devono essere chiamati dentro un blocco synchronized!
     */
    public static class ThreadControllabile extends Thread {

        private volatile boolean inPausa = false;
        private volatile boolean terminato = false;
        private final Object lock = new Object();
        private int conteggioIterazioni = 0;

        public ThreadControllabile() {
            super("ThreadControllabile");
        }

        @Override
        public void run() {
            while (!terminato) {
                // Controlla se deve mettersi in pausa
                synchronized (lock) {
                    while (inPausa && !terminato) {
                        try {
                            // TODO: Metti il thread in attesa usando lock.wait()
                            // Questo cambierà lo stato in WAITING

                            // --- SCRIVI IL TUO CODICE QUI ---


                            // --- FINE CODICE ---
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                }

                if (!terminato) {
                    // Esegui un'iterazione di lavoro
                    conteggioIterazioni++;
                    System.out.println("[" + getName() + "] Iterazione #" + conteggioIterazioni);

                    try {
                        Thread.sleep(200);  // Simula lavoro
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
            System.out.println("[" + getName() + "] Terminato dopo " + conteggioIterazioni + " iterazioni");
        }

        /**
         * Mette in pausa il thread.
         */
        public void pausa() {
            // TODO: Imposta inPausa a true
            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        /**
         * Riprende il thread dalla pausa.
         */
        public void riprendi() {
            // TODO:
            // 1. Imposta inPausa a false
            // 2. Notifica il thread in attesa usando synchronized(lock) e lock.notify()

            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        /**
         * Termina il thread.
         */
        public void termina() {
            // TODO:
            // 1. Imposta terminato a true
            // 2. Notifica il thread nel caso sia in pausa

            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        public int getConteggioIterazioni() {
            return conteggioIterazioni;
        }

        public boolean isInPausa() {
            return inPausa;
        }
    }


    /**
     * ESERCIZIO 3C: Dimostratore di Stati
     *
     * Crea un thread che passa attraverso diversi stati in modo controllato,
     * permettendo di osservare le transizioni.
     */
    public static class DimostraStati extends Thread {

        private final Object lockEsterno;
        private volatile String faseCorrente = "INIT";

        public DimostraStati(Object lockEsterno) {
            super("DimostraStati");
            this.lockEsterno = lockEsterno;
        }

        @Override
        public void run() {
            try {
                // Fase 1: TIMED_WAITING (sleep)
                faseCorrente = "SLEEP";
                System.out.println("[" + getName() + "] Entro in sleep (TIMED_WAITING)");
                Thread.sleep(500);

                // Fase 2: Tentativo di acquisire lock (potenzialmente BLOCKED)
                faseCorrente = "ACQUIRING_LOCK";
                System.out.println("[" + getName() + "] Tento di acquisire il lock (potrebbe essere BLOCKED)");
                synchronized (lockEsterno) {
                    faseCorrente = "HAS_LOCK";
                    System.out.println("[" + getName() + "] Ho acquisito il lock");
                    Thread.sleep(200);
                }

                // Fase 3: WAITING con join su altro thread
                faseCorrente = "JOINING";
                Thread threadDaAspettare = new Thread(() -> {
                    try {
                        Thread.sleep(300);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }, "ThreadDaAspettare");
                threadDaAspettare.start();
                System.out.println("[" + getName() + "] Aspetto un altro thread (WAITING)");
                threadDaAspettare.join();

                faseCorrente = "COMPLETED";
                System.out.println("[" + getName() + "] Completato!");

            } catch (InterruptedException e) {
                faseCorrente = "INTERRUPTED";
                Thread.currentThread().interrupt();
            }
        }

        public String getFaseCorrente() {
            return faseCorrente;
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Test Esercizio 3A: ThreadStateObserver ===");

        // Thread da osservare che fa varie cose
        Thread threadTarget = new Thread(() -> {
            try {
                Thread.sleep(100);  // TIMED_WAITING
                for (int i = 0; i < 3; i++) {
                    // Lavoro (RUNNABLE)
                    double x = 0;
                    for (int j = 0; j < 1000000; j++) {
                        x += Math.random();
                    }
                }
                Thread.sleep(50);  // TIMED_WAITING
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "TargetThread");

        System.out.println("Stato iniziale: " + threadTarget.getState());  // NEW

        ThreadStateObserver observer = new ThreadStateObserver(threadTarget);
        Thread observerThread = new Thread(observer, "Observer");

        observerThread.start();
        threadTarget.start();

        threadTarget.join();
        Thread.sleep(10);  // Permetti all'observer di registrare TERMINATED
        observer.ferma();
        observerThread.join();

        System.out.println("Transizioni osservate: " + observer.getLogStati());

        System.out.println("\n=== Test Esercizio 3B: ThreadControllabile ===");
        ThreadControllabile controllabile = new ThreadControllabile();
        controllabile.start();

        Thread.sleep(600);  // Lascia fare 3 iterazioni

        System.out.println(">> Metto in pausa");
        controllabile.pausa();
        System.out.println("Stato dopo pausa: " + controllabile.getState());

        Thread.sleep(500);  // Aspetta un po' mentre è in pausa

        System.out.println(">> Riprendo");
        controllabile.riprendi();

        Thread.sleep(400);  // Altre 2 iterazioni

        System.out.println(">> Termino");
        controllabile.termina();
        controllabile.join();

        System.out.println("Iterazioni totali: " + controllabile.getConteggioIterazioni());

        System.out.println("\n=== Test Esercizio 3C: DimostraStati ===");
        Object lockCondiviso = new Object();

        // Prima blocchiamo il lock
        Thread lockHolder = new Thread(() -> {
            synchronized (lockCondiviso) {
                System.out.println("[LockHolder] Ho il lock, lo tengo per 1 secondo");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("[LockHolder] Rilascio il lock");
            }
        }, "LockHolder");

        DimostraStati demo = new DimostraStati(lockCondiviso);

        lockHolder.start();
        Thread.sleep(100);  // Assicurati che lockHolder abbia il lock

        demo.start();

        // Monitora gli stati per un po'
        for (int i = 0; i < 25; i++) {
            System.out.println("  Stato: " + demo.getState() + " | Fase: " + demo.getFaseCorrente());
            Thread.sleep(100);
        }

        demo.join();
        lockHolder.join();

        System.out.println("\n=== Tutti i test completati ===");
    }
}
