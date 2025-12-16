package it.itis.concurrency.modulo06_problemi_classici;

import java.util.concurrent.*;
import java.util.concurrent.locks.*;

/**
 * ============================================================================
 * MODULO 6 - ESERCIZIO 2: Il Problema dei Filosofi a Cena
 * ============================================================================
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║  ESECUZIONE: Da IDE (▶) o mvn exec:java -Dexec.mainClass="...Esercizio02_FilosofiCena"
 * ║  STEPS: 1) Osserva deadlock nella versione naive  2) Implementa soluzione con ordinamento
 * ║  VERIFICA: ✓ Tutti i filosofi mangiano  ✓ Nessun deadlock  ✓ Nessuna starvation
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Risolvere il classico problema dei filosofi evitando deadlock e starvation.
 *
 * TEORIA:
 * 5 filosofi siedono a una tavola rotonda. Ogni filosofo:
 * - Pensa (non usa risorse)
 * - Mangia (necessita di 2 bacchette)
 *
 * Tra ogni coppia di filosofi c'è una bacchetta.
 * Ogni filosofo ha bisogno di ENTRAMBE le bacchette adiacenti per mangiare.
 *
 *         F0
 *       B4   B0
 *     F4       F1
 *       B3   B1
 *         F3
 *          B2
 *         F2
 *
 * PROBLEMI:
 * 1. DEADLOCK: Se tutti prendono la bacchetta sinistra contemporaneamente
 * 2. STARVATION: Un filosofo potrebbe non mangiare mai
 * 3. LIVELOCK: I filosofi potrebbero continuare a cedere senza mai mangiare
 *
 * SOLUZIONI:
 * 1. Ordinamento delle risorse (asimmetria)
 * 2. Limitare il numero di filosofi al tavolo
 * 3. Prendere entrambe le bacchette atomicamente
 * 4. Timeout e retry
 *
 * @author Studente
 */
public class Esercizio02_FilosofiCena {

    /**
     * ESERCIZIO 2A: Versione con DEADLOCK (da studiare)
     *
     * Questa implementazione può causare deadlock!
     */
    public static class FilosofoConDeadlock extends Thread {

        private final int id;
        private final Object bacchettaSinistra;
        private final Object bacchettaDestra;
        private int pastiConsumati = 0;
        private volatile boolean attivo = true;

        public FilosofoConDeadlock(int id, Object sinistra, Object destra) {
            super("Filosofo-" + id);
            this.id = id;
            this.bacchettaSinistra = sinistra;
            this.bacchettaDestra = destra;
        }

        @Override
        public void run() {
            while (attivo && pastiConsumati < 3) {
                try {
                    pensa();
                    pranzaConDeadlock();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        private void pensa() throws InterruptedException {
            System.out.println("[F" + id + "] Pensa...");
            Thread.sleep((long) (Math.random() * 50));
        }

        private void pranzaConDeadlock() throws InterruptedException {
            // PROBLEMA: Tutti prendono sinistra, poi aspettano destra -> DEADLOCK
            synchronized (bacchettaSinistra) {
                System.out.println("[F" + id + "] Prende bacchetta sinistra");
                Thread.sleep(10);  // Aumenta probabilità deadlock

                synchronized (bacchettaDestra) {
                    System.out.println("[F" + id + "] Prende bacchetta destra");
                    mangia();
                }
            }
        }

        private void mangia() throws InterruptedException {
            System.out.println("[F" + id + "] MANGIA (pasto #" + (++pastiConsumati) + ")");
            Thread.sleep((long) (Math.random() * 50));
        }

        public void ferma() { attivo = false; }
        public int getPastiConsumati() { return pastiConsumati; }
    }


    /**
     * ESERCIZIO 2B: Soluzione con Ordinamento delle Risorse
     *
     * I filosofi prendono sempre le bacchette in ordine crescente di ID.
     */
    public static class FilosofoOrdinato extends Thread {

        private final int id;
        private final Object primaBacketta;
        private final Object secondaBacchetta;
        private int pastiConsumati = 0;
        private volatile boolean attivo = true;

        public FilosofoOrdinato(int id, Object[] bacchette) {
            super("Filosofo-" + id);
            this.id = id;

            // Determina l'ordine delle bacchette
            int sinistra = id;
            int destra = (id + 1) % bacchette.length;

            // TODO: Prendi sempre prima la bacchetta con ID minore
            // --- SCRIVI IL TUO CODICE QUI ---
            if (sinistra < destra) {
                this.primaBacketta = bacchette[sinistra];
                this.secondaBacchetta = bacchette[destra];
            } else {
                this.primaBacketta = bacchette[destra];
                this.secondaBacchetta = bacchette[sinistra];
            }
            // --- FINE CODICE ---
        }

        @Override
        public void run() {
            while (attivo && pastiConsumati < 5) {
                try {
                    pensa();
                    pranza();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("[F" + id + "] Terminato con " + pastiConsumati + " pasti");
        }

        private void pensa() throws InterruptedException {
            Thread.sleep((long) (Math.random() * 100));
        }

        private void pranza() throws InterruptedException {
            synchronized (primaBacketta) {
                synchronized (secondaBacchetta) {
                    pastiConsumati++;
                    System.out.println("[F" + id + "] Mangia (pasto #" + pastiConsumati + ")");
                    Thread.sleep((long) (Math.random() * 50));
                }
            }
        }

        public int getPastiConsumati() { return pastiConsumati; }
    }


    /**
     * ESERCIZIO 2C: Soluzione con TryLock (no deadlock, no starvation)
     *
     * I filosofi provano a prendere le bacchette con timeout.
     * Se non riescono, rilasciano e riprovano.
     */
    public static class FilosofoConTryLock extends Thread {

        private final int id;
        private final Lock bacchettaSinistra;
        private final Lock bacchettaDestra;
        private int pastiConsumati = 0;
        private volatile boolean attivo = true;
        private static final long TIMEOUT_MS = 100;

        public FilosofoConTryLock(int id, Lock sinistra, Lock destra) {
            super("Filosofo-" + id);
            this.id = id;
            this.bacchettaSinistra = sinistra;
            this.bacchettaDestra = destra;
        }

        @Override
        public void run() {
            while (attivo && pastiConsumati < 5) {
                try {
                    pensa();
                    pranzaConTryLock();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("[F" + id + "] Terminato con " + pastiConsumati + " pasti");
        }

        private void pensa() throws InterruptedException {
            Thread.sleep((long) (Math.random() * 100));
        }

        /**
         * TODO: Implementa il pranzo con tryLock e backoff.
         */
        private void pranzaConTryLock() throws InterruptedException {
            // --- SCRIVI IL TUO CODICE QUI ---
            while (true) {
                // Prova a prendere la bacchetta sinistra
                if (bacchettaSinistra.tryLock(TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                    try {
                        // Prova a prendere la bacchetta destra
                        if (bacchettaDestra.tryLock(TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                            try {
                                // Successo! Mangia
                                pastiConsumati++;
                                System.out.println("[F" + id + "] Mangia (pasto #" + pastiConsumati + ")");
                                Thread.sleep((long) (Math.random() * 50));
                                return;  // Pasto completato
                            } finally {
                                bacchettaDestra.unlock();
                            }
                        }
                        // Non ho ottenuto la destra, rilascio la sinistra
                    } finally {
                        bacchettaSinistra.unlock();
                    }
                }
                // Non sono riuscito, aspetto un po' e riprovo
                Thread.sleep((long) (Math.random() * 50));
            }
            // --- FINE CODICE ---
        }

        public void ferma() { attivo = false; }
        public int getPastiConsumati() { return pastiConsumati; }
    }


    /**
     * ESERCIZIO 2D: Soluzione con Semaforo (limita filosofi al tavolo)
     *
     * Al massimo N-1 filosofi possono essere al tavolo contemporaneamente.
     * Questo previene il deadlock strutturalmente.
     */
    public static class FilosofoConSemaforo extends Thread {

        private final int id;
        private final Object bacchettaSinistra;
        private final Object bacchettaDestra;
        private final Semaphore tavolo;  // Limita quanti possono sedersi
        private int pastiConsumati = 0;
        private volatile boolean attivo = true;

        public FilosofoConSemaforo(int id, Object sinistra, Object destra, Semaphore tavolo) {
            super("Filosofo-" + id);
            this.id = id;
            this.bacchettaSinistra = sinistra;
            this.bacchettaDestra = destra;
            this.tavolo = tavolo;
        }

        @Override
        public void run() {
            while (attivo && pastiConsumati < 5) {
                try {
                    pensa();
                    pranza();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("[F" + id + "] Terminato con " + pastiConsumati + " pasti");
        }

        private void pensa() throws InterruptedException {
            Thread.sleep((long) (Math.random() * 100));
        }

        /**
         * TODO: Implementa il pranzo con semaforo.
         */
        private void pranza() throws InterruptedException {
            // --- SCRIVI IL TUO CODICE QUI ---
            // 1. Acquisisci un permesso dal semaforo (siediti al tavolo)
            tavolo.acquire();

            try {
                // 2. Ora puoi prendere le bacchette (al massimo N-1 filosofi qui)
                synchronized (bacchettaSinistra) {
                    synchronized (bacchettaDestra) {
                        pastiConsumati++;
                        System.out.println("[F" + id + "] Mangia (pasto #" + pastiConsumati + ")");
                        Thread.sleep((long) (Math.random() * 50));
                    }
                }
            } finally {
                // 3. Rilascia il permesso (alzati dal tavolo)
                tavolo.release();
            }
            // --- FINE CODICE ---
        }

        public void ferma() { attivo = false; }
        public int getPastiConsumati() { return pastiConsumati; }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        final int NUM_FILOSOFI = 5;

        System.out.println("=== Test 2A: Versione con possibile DEADLOCK ===");
        System.out.println("(Timeout dopo 3 secondi)\n");

        Object[] bacchette1 = new Object[NUM_FILOSOFI];
        for (int i = 0; i < NUM_FILOSOFI; i++) {
            bacchette1[i] = new Object();
        }

        FilosofoConDeadlock[] filosofi1 = new FilosofoConDeadlock[NUM_FILOSOFI];
        for (int i = 0; i < NUM_FILOSOFI; i++) {
            filosofi1[i] = new FilosofoConDeadlock(i,
                    bacchette1[i],
                    bacchette1[(i + 1) % NUM_FILOSOFI]);
            filosofi1[i].start();
        }

        Thread.sleep(3000);  // Timeout

        boolean deadlock = false;
        for (FilosofoConDeadlock f : filosofi1) {
            if (f.isAlive()) {
                deadlock = true;
                f.ferma();
                f.interrupt();
            }
        }

        for (FilosofoConDeadlock f : filosofi1) {
            f.join(1000);
        }

        if (deadlock) {
            System.out.println("!!! DEADLOCK RILEVATO !!!");
        }

        System.out.println("\n=== Test 2B: Soluzione con Ordinamento ===\n");

        Object[] bacchette2 = new Object[NUM_FILOSOFI];
        for (int i = 0; i < NUM_FILOSOFI; i++) {
            bacchette2[i] = new Object();
        }

        FilosofoOrdinato[] filosofi2 = new FilosofoOrdinato[NUM_FILOSOFI];
        for (int i = 0; i < NUM_FILOSOFI; i++) {
            filosofi2[i] = new FilosofoOrdinato(i, bacchette2);
            filosofi2[i].start();
        }

        for (FilosofoOrdinato f : filosofi2) {
            f.join();
        }

        System.out.println("Nessun deadlock con ordinamento!");

        System.out.println("\n=== Test 2C: Soluzione con TryLock ===\n");

        Lock[] locks = new Lock[NUM_FILOSOFI];
        for (int i = 0; i < NUM_FILOSOFI; i++) {
            locks[i] = new ReentrantLock();
        }

        FilosofoConTryLock[] filosofi3 = new FilosofoConTryLock[NUM_FILOSOFI];
        for (int i = 0; i < NUM_FILOSOFI; i++) {
            filosofi3[i] = new FilosofoConTryLock(i,
                    locks[i],
                    locks[(i + 1) % NUM_FILOSOFI]);
            filosofi3[i].start();
        }

        for (FilosofoConTryLock f : filosofi3) {
            f.join();
        }

        System.out.println("Nessun deadlock con tryLock!");

        System.out.println("\n=== Test 2D: Soluzione con Semaforo ===\n");

        Object[] bacchette4 = new Object[NUM_FILOSOFI];
        for (int i = 0; i < NUM_FILOSOFI; i++) {
            bacchette4[i] = new Object();
        }

        // Semaforo con N-1 permessi (al massimo 4 filosofi al tavolo)
        Semaphore tavolo = new Semaphore(NUM_FILOSOFI - 1);

        FilosofoConSemaforo[] filosofi4 = new FilosofoConSemaforo[NUM_FILOSOFI];
        for (int i = 0; i < NUM_FILOSOFI; i++) {
            filosofi4[i] = new FilosofoConSemaforo(i,
                    bacchette4[i],
                    bacchette4[(i + 1) % NUM_FILOSOFI],
                    tavolo);
            filosofi4[i].start();
        }

        for (FilosofoConSemaforo f : filosofi4) {
            f.join();
        }

        System.out.println("Nessun deadlock con semaforo!");

        System.out.println("\n=== Tutti i test completati ===");
    }
}
