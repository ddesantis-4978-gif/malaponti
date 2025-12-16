package it.itis.concurrency.modulo02_sincronizzazione;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.TimeUnit;

/**
 * ============================================================================
 * MODULO 2 - ESERCIZIO 4: Deadlock
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Esercizio01, Esercizio02, Esercizio03                │
 * │ • Conoscere: synchronized, Lock, tryLock()                              │
 * │ • Conoscere: perché serve la sincronizzazione                           │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  METODO 1: Da terminale                                                   ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  javac -d target src/main/java/it/itis/concurrency/modulo02_sincronizzazione/Esercizio04_Deadlock.java
 * ║  java -cp target it.itis.concurrency.modulo02_sincronizzazione.Esercizio04_Deadlock
 * ║                                                                           ║
 * ║  METODO 2: Con Maven                                                      ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo02_sincronizzazione.Esercizio04_Deadlock"
 * ║                                                                           ║
 * ║  METODO 3: Da IDE - Clicca ▶ accanto al metodo main                      ║
 * ║                                                                           ║
 * ║  ⚠️  ATTENZIONE: L'esercizio 4A causa un DEADLOCK intenzionale!          ║
 * ║      Usa Ctrl+C per interrompere se si blocca                            ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  STEP 1: Leggi la teoria sulle 4 condizioni necessarie per un deadlock   ║
 * ║                                                                           ║
 * ║  STEP 2: Esegui EsempioDeadlock (4A) - OSSERVA il blocco!                ║
 * ║          → Il programma si ferma - usa Ctrl+C per uscire                 ║
 * ║          → Capisci PERCHÉ si blocca analizzando il codice                ║
 * ║                                                                           ║
 * ║  STEP 3: Completa PrevienDeadlockOrdinamento (4B)                         ║
 * ║          → Acquisisci SEMPRE i lock nello stesso ordine                  ║
 * ║                                                                           ║
 * ║  STEP 4: Completa PrevienDeadlockTryLock (4C)                             ║
 * ║          → Usa tryLock con timeout per evitare blocchi infiniti          ║
 * ║          → Se fallisce, rilascia tutto e riprova                         ║
 * ║                                                                           ║
 * ║  STEP 5: Verifica che 4B e 4C completano senza bloccarsi                 ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  ✓ Esercizio 4A: Si BLOCCA - questo è il comportamento atteso!           ║
 * ║    → Dimostra cosa succede con deadlock                                  ║
 * ║    → Usa Ctrl+C per terminare                                            ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 4B CORRETTO se:                                              ║
 * ║    - Tutti i thread completano                                           ║
 * ║    - "NESSUN DEADLOCK - tutti completano!"                               ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 4C CORRETTO se:                                              ║
 * ║    - I thread che falliscono tryLock riprovano                           ║
 * ║    - Alla fine tutti completano                                          ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 4A: Deadlock Intenzionale ===                        │
 * │ ATTENZIONE: Questo test causerà un DEADLOCK!                            │
 * │ [Thread-A] Ho acquisito risorsa1                                        │
 * │ [Thread-B] Ho acquisito risorsa2                                        │
 * │ [Thread-A] Provo ad acquisire risorsa2...                               │
 * │ [Thread-B] Provo ad acquisire risorsa1...                               │
 * │ ... (BLOCCATO - devi interrompere manualmente con Ctrl+C)               │
 * │                                                                         │
 * │ === Test Esercizio 4B: Prevenzione con Ordinamento ===                  │
 * │ [Thread-A] Acquisisco lock in ordine: 1 poi 2                           │
 * │ [Thread-B] Acquisisco lock in ordine: 1 poi 2                           │
 * │ NESSUN DEADLOCK - tutti completano!                                     │
 * │                                                                         │
 * │ === Test Esercizio 4C: Prevenzione con tryLock ===                      │
 * │ [Thread-A] Lock acquisiti con successo                                  │
 * │ [Thread-B] tryLock fallito, riprovo...                                  │
 * │ [Thread-B] Lock acquisiti con successo                                  │
 * │ NESSUN DEADLOCK - tutti completano!                                     │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Comprendere cosa sono i deadlock, come si verificano e come prevenirli.
 *
 * TEORIA:
 * Un DEADLOCK si verifica quando due o più thread si bloccano a vicenda
 * permanentemente, ognuno in attesa di una risorsa detenuta dall'altro.
 *
 * CONDIZIONI NECESSARIE (tutte e 4 devono essere vere):
 * 1. MUTUA ESCLUSIONE: Le risorse non sono condivisibili
 * 2. HOLD AND WAIT: Un thread detiene risorse mentre ne aspetta altre
 * 3. NO PREEMPTION: Le risorse non possono essere tolte forzatamente
 * 4. CIRCULAR WAIT: Esiste una catena circolare di thread in attesa
 *
 * ESEMPIO CLASSICO:
 * Thread A: lock(risorsa1) -> aspetta risorsa2
 * Thread B: lock(risorsa2) -> aspetta risorsa1
 *
 * STRATEGIE DI PREVENZIONE:
 * 1. ORDINAMENTO DEI LOCK: Acquisisci sempre i lock nello stesso ordine
 * 2. TIMEOUT: Usa tryLock con timeout invece di lock
 * 3. LOCK SINGOLO: Usa un solo lock per più risorse correlate
 * 4. DETECTION: Rileva deadlock e recupera
 *
 * @author Studente
 */
public class Esercizio04_Deadlock {

    /**
     * ESERCIZIO 4A: Creare un Deadlock
     *
     * Questo esercizio mostra COME si crea un deadlock.
     * ATTENZIONE: Il programma si bloccherà!
     */
    public static class EsempioDeadlock {

        private final Object risorsa1 = new Object();
        private final Object risorsa2 = new Object();

        /**
         * Thread A: acquisisce risorsa1, poi risorsa2
         */
        public void metodoA() {
            synchronized (risorsa1) {
                System.out.println("[" + Thread.currentThread().getName() +
                        "] Ho acquisito risorsa1");

                // Simula lavoro
                try { Thread.sleep(100); } catch (InterruptedException e) {}

                System.out.println("[" + Thread.currentThread().getName() +
                        "] Tento di acquisire risorsa2...");

                synchronized (risorsa2) {
                    System.out.println("[" + Thread.currentThread().getName() +
                            "] Ho acquisito risorsa2");
                }
            }
        }

        /**
         * Thread B: acquisisce risorsa2, poi risorsa1 (ordine inverso!)
         */
        public void metodoB() {
            synchronized (risorsa2) {
                System.out.println("[" + Thread.currentThread().getName() +
                        "] Ho acquisito risorsa2");

                // Simula lavoro
                try { Thread.sleep(100); } catch (InterruptedException e) {}

                System.out.println("[" + Thread.currentThread().getName() +
                        "] Tento di acquisire risorsa1...");

                synchronized (risorsa1) {
                    System.out.println("[" + Thread.currentThread().getName() +
                            "] Ho acquisito risorsa1");
                }
            }
        }

        /**
         * Esegue la demo del deadlock.
         * NOTA: Questo metodo potrebbe non terminare mai!
         */
        public static void demoDeadlock(long timeoutSeconds) throws InterruptedException {
            EsempioDeadlock esempio = new EsempioDeadlock();

            Thread threadA = new Thread(esempio::metodoA, "Thread-A");
            Thread threadB = new Thread(esempio::metodoB, "Thread-B");

            threadA.start();
            threadB.start();

            // Aspetta con timeout
            threadA.join(timeoutSeconds * 1000);
            threadB.join(timeoutSeconds * 1000);

            if (threadA.isAlive() || threadB.isAlive()) {
                System.out.println("\n!!! DEADLOCK RILEVATO !!!");
                System.out.println("Thread A stato: " + threadA.getState());
                System.out.println("Thread B stato: " + threadB.getState());

                // Interrompi i thread (non sempre funziona con synchronized)
                threadA.interrupt();
                threadB.interrupt();
            }
        }
    }


    /**
     * ESERCIZIO 4B: Prevenire Deadlock con Ordinamento Lock
     *
     * TODO: Riscrivi EsempioDeadlock in modo che non possa MAI
     * verificarsi un deadlock, usando l'ordinamento consistente dei lock.
     */
    public static class DeadlockPrevenuto {

        private final Object risorsa1 = new Object();
        private final Object risorsa2 = new Object();

        /**
         * TODO: Implementa questo metodo in modo sicuro.
         * Deve usare entrambe le risorse ma senza rischio di deadlock.
         */
        public void metodoA() {
            // --- SCRIVI IL TUO CODICE QUI ---
            // Hint: Acquisisci SEMPRE risorsa1 prima di risorsa2

            synchronized (risorsa1) {
                System.out.println("[" + Thread.currentThread().getName() +
                        "] Ho acquisito risorsa1");
                try { Thread.sleep(100); } catch (InterruptedException e) {}

                // TODO: Completa acquisendo risorsa2

            }
            // --- FINE CODICE ---
        }

        /**
         * TODO: Implementa questo metodo in modo sicuro.
         * Anche se logicamente "vuole" risorsa2 prima, deve acquisirle
         * nello stesso ordine di metodoA per evitare deadlock.
         */
        public void metodoB() {
            // --- SCRIVI IL TUO CODICE QUI ---
            // Hint: Acquisisci SEMPRE risorsa1 prima di risorsa2
            //       anche se concettualmente "vuoi" risorsa2!


            // --- FINE CODICE ---
        }

        public static void testNoDeadlock() throws InterruptedException {
            DeadlockPrevenuto esempio = new DeadlockPrevenuto();

            Thread threadA = new Thread(esempio::metodoA, "Thread-A");
            Thread threadB = new Thread(esempio::metodoB, "Thread-B");

            threadA.start();
            threadB.start();
            threadA.join();
            threadB.join();

            System.out.println("Completato senza deadlock!");
        }
    }


    /**
     * ESERCIZIO 4C: Prevenire Deadlock con TryLock
     *
     * Un'altra strategia: usare tryLock con timeout.
     * Se non riesci ad acquisire tutti i lock, rilascia quelli già acquisiti
     * e riprova.
     */
    public static class DeadlockConTryLock {

        private final Lock lock1 = new ReentrantLock();
        private final Lock lock2 = new ReentrantLock();

        /**
         * TODO: Implementa un metodo che acquisisce entrambi i lock
         * usando tryLock con timeout, evitando deadlock.
         *
         * @param timeoutMs Timeout per ogni tentativo
         * @return true se entrambi i lock sono stati acquisiti
         */
        public boolean acquisisciEntrambi(long timeoutMs) throws InterruptedException {
            // --- SCRIVI IL TUO CODICE QUI ---
            // Pattern consigliato:
            // 1. tryLock su lock1 con timeout
            // 2. Se ok, tryLock su lock2 con timeout
            // 3. Se lock2 fallisce, rilascia lock1 e ritorna false
            // 4. Se tutto ok, ritorna true
            // 5. Ricorda: rilascia nel finally se necessario

            long deadline = System.currentTimeMillis() + timeoutMs;

            while (true) {
                // Tenta di acquisire lock1
                if (lock1.tryLock(timeoutMs, TimeUnit.MILLISECONDS)) {
                    try {
                        // Tenta di acquisire lock2
                        long remaining = deadline - System.currentTimeMillis();
                        if (remaining <= 0) {
                            return false;
                        }

                        if (lock2.tryLock(remaining, TimeUnit.MILLISECONDS)) {
                            // Successo! Entrambi acquisiti
                            return true;
                        }
                        // Non siamo riusciti a prendere lock2
                    } finally {
                        // Se non abbiamo lock2, rilascia lock1
                        if (!lock2.tryLock(0, TimeUnit.MILLISECONDS)) {
                            lock1.unlock();
                        } else {
                            lock2.unlock();  // L'avevamo solo per il test
                            lock1.unlock();
                        }
                    }
                }

                // Controlla timeout globale
                if (System.currentTimeMillis() >= deadline) {
                    return false;
                }

                // Breve pausa prima di riprovare
                Thread.sleep(10);
            }
            // --- FINE CODICE ---
        }

        /**
         * TODO: Implementa un metodo che usa le risorse in modo sicuro.
         */
        public void usaRisorse() {
            try {
                if (acquisisciEntrambi(1000)) {
                    try {
                        // Usa le risorse
                        System.out.println("[" + Thread.currentThread().getName() +
                                "] Usando entrambe le risorse");
                        Thread.sleep(100);
                    } finally {
                        lock2.unlock();
                        lock1.unlock();
                    }
                } else {
                    System.out.println("[" + Thread.currentThread().getName() +
                            "] Timeout nell'acquisizione dei lock");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        public void rilasciaTutto() {
            // Utility per cleanup
        }
    }


    /**
     * ESERCIZIO 4D: Il Problema dei Filosofi a Cena (Preview)
     *
     * 5 filosofi seduti a una tavola rotonda.
     * Ogni filosofo ha bisogno di 2 bacchette per mangiare.
     * Ogni bacchetta è condivisa tra due filosofi adiacenti.
     *
     * Se tutti prendono la bacchetta sinistra contemporaneamente -> DEADLOCK!
     *
     * Questo è un preview - lo implementeremo completamente nel Modulo 6.
     */
    public static class FilosofoPreview extends Thread {

        private final int id;
        private final Object bacchettaSinistra;
        private final Object bacchettaDestra;
        private int pastiConsumati = 0;

        public FilosofoPreview(int id, Object bacchettaSinistra, Object bacchettaDestra) {
            super("Filosofo-" + id);
            this.id = id;
            this.bacchettaSinistra = bacchettaSinistra;
            this.bacchettaDestra = bacchettaDestra;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < 3; i++) {
                    pensa();
                    mangia();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        private void pensa() throws InterruptedException {
            System.out.println("[Filosofo-" + id + "] Sta pensando...");
            Thread.sleep((long) (Math.random() * 100));
        }

        /**
         * VERSIONE CON DEADLOCK POTENZIALE!
         *
         * TODO: Nel modulo 6 implementeremo versioni sicure.
         */
        private void mangia() throws InterruptedException {
            // Prende bacchetta sinistra
            synchronized (bacchettaSinistra) {
                System.out.println("[Filosofo-" + id + "] Ha preso bacchetta sinistra");
                Thread.sleep(10);  // Aumenta probabilità di deadlock

                // Prende bacchetta destra
                synchronized (bacchettaDestra) {
                    System.out.println("[Filosofo-" + id + "] Sta mangiando (pasto #" +
                            (++pastiConsumati) + ")");
                    Thread.sleep((long) (Math.random() * 100));
                }
            }
            System.out.println("[Filosofo-" + id + "] Ha finito di mangiare");
        }

        public int getPastiConsumati() {
            return pastiConsumati;
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== ATTENZIONE ===");
        System.out.println("Questo modulo include demo di deadlock.");
        System.out.println("Alcune parti potrebbero bloccarsi intenzionalmente.\n");

        // Test 4A: Demo Deadlock (con timeout di sicurezza)
        System.out.println("=== Test 4A: Demo Deadlock ===");
        System.out.println("Eseguendo demo con timeout 3 secondi...");
        EsempioDeadlock.demoDeadlock(3);

        // Test 4B: Prevenzione con ordinamento
        System.out.println("\n=== Test 4B: Prevenzione con Ordinamento ===");
        DeadlockPrevenuto.testNoDeadlock();

        // Test 4C: Prevenzione con TryLock
        System.out.println("\n=== Test 4C: Prevenzione con TryLock ===");
        DeadlockConTryLock tryLockDemo = new DeadlockConTryLock();

        Thread[] threads = new Thread[4];
        for (int i = 0; i < 4; i++) {
            threads[i] = new Thread(tryLockDemo::usaRisorse, "Worker-" + i);
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        System.out.println("Tutti i thread completati senza deadlock!");

        // Test 4D: Filosofi (preview)
        System.out.println("\n=== Test 4D: Filosofi a Cena (Preview) ===");
        System.out.println("NOTA: Potrebbe verificarsi deadlock!");

        Object[] bacchette = new Object[5];
        for (int i = 0; i < 5; i++) {
            bacchette[i] = new Object();
        }

        FilosofoPreview[] filosofi = new FilosofoPreview[5];
        for (int i = 0; i < 5; i++) {
            filosofi[i] = new FilosofoPreview(i,
                    bacchette[i],
                    bacchette[(i + 1) % 5]);
        }

        for (FilosofoPreview f : filosofi) f.start();

        // Aspetta con timeout
        boolean tuttiCompletati = true;
        for (FilosofoPreview f : filosofi) {
            f.join(3000);
            if (f.isAlive()) {
                tuttiCompletati = false;
            }
        }

        if (!tuttiCompletati) {
            System.out.println("\n!!! DEADLOCK nei filosofi! Alcuni non hanno completato.");
            for (FilosofoPreview f : filosofi) {
                if (f.isAlive()) {
                    System.out.println(f.getName() + " bloccato, pasti: " + f.getPastiConsumati());
                    f.interrupt();
                }
            }
        } else {
            System.out.println("\nTutti i filosofi hanno mangiato!");
        }

        System.out.println("\n=== Modulo 2 Completato ===");
        System.out.println("Nel prossimo modulo: ExecutorService e Thread Pools!");
    }
}
