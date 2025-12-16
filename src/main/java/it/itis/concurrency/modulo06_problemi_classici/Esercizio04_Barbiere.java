package it.itis.concurrency.modulo06_problemi_classici;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================================
 * MODULO 6 - ESERCIZIO 4: Il Problema del Barbiere Addormentato
 * ============================================================================
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║  ESECUZIONE: Da IDE (▶) o mvn exec:java -Dexec.mainClass="...Esercizio04_Barbiere"
 * ║  STEPS: 1) Implementa barbiere con Semaphore  2) Gestisci sala d'attesa
 * ║  VERIFICA: ✓ Barbiere dorme se nessun cliente  ✓ Clienti aspettano o vanno via
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Implementare il classico problema del barbiere addormentato.
 *
 * TEORIA:
 * Un barbiere ha un negozio con:
 * - 1 sedia da barbiere
 * - N sedie d'attesa
 *
 * REGOLE:
 * - Se non ci sono clienti, il barbiere dorme
 * - Quando arriva un cliente:
 *   - Se il barbiere dorme, lo sveglia
 *   - Se il barbiere è occupato e c'è posto, si siede ad aspettare
 *   - Se non c'è posto, se ne va
 * - Il barbiere serve un cliente alla volta
 *
 * PROBLEMI DA EVITARE:
 * 1. Race condition tra barbiere che va a dormire e cliente che arriva
 * 2. Cliente che si siede mentre il barbiere lo chiama
 * 3. Deadlock
 *
 * @author Studente
 */
public class Esercizio04_Barbiere {

    /**
     * ESERCIZIO 4A: Implementazione con Semafori
     */
    public static class NegozioConSemafori {

        private final int postiAttesa;
        private final Semaphore clientiInAttesa;  // Conta clienti in coda
        private final Semaphore seggioLibero;     // Seggio barbiere libero?
        private final Semaphore barbiereDisponibile;  // Barbiere pronto?
        private final Semaphore mutex;  // Per accesso esclusivo

        private volatile boolean aperto = true;
        private final AtomicInteger clientiServiti = new AtomicInteger(0);
        private final AtomicInteger clientiAndatiVia = new AtomicInteger(0);

        public NegozioConSemafori(int postiAttesa) {
            this.postiAttesa = postiAttesa;
            this.clientiInAttesa = new Semaphore(0);  // Inizialmente nessuno
            this.seggioLibero = new Semaphore(1);     // Seggio libero
            this.barbiereDisponibile = new Semaphore(0);  // Barbiere dorme
            this.mutex = new Semaphore(1);
        }

        /**
         * Il thread del barbiere.
         */
        public Runnable barbiere() {
            return () -> {
                while (aperto || clientiInAttesa.availablePermits() > 0) {
                    try {
                        System.out.println("[Barbiere] In attesa di clienti...");

                        // TODO: Aspetta un cliente
                        // --- SCRIVI IL TUO CODICE QUI ---
                        if (!clientiInAttesa.tryAcquire(1, TimeUnit.SECONDS)) {
                            continue;  // Controlla se ancora aperto
                        }
                        // --- FINE CODICE ---

                        System.out.println("[Barbiere] Sveglio! Chiamo il prossimo cliente");

                        // Segnala al cliente che può sedersi
                        barbiereDisponibile.release();

                        // Aspetta che il cliente si sieda
                        seggioLibero.acquire();

                        // Taglia i capelli
                        System.out.println("[Barbiere] Taglio capelli...");
                        Thread.sleep((long) (Math.random() * 500 + 300));

                        // Finito
                        seggioLibero.release();
                        clientiServiti.incrementAndGet();
                        System.out.println("[Barbiere] Taglio completato! (Serviti: " +
                                clientiServiti.get() + ")");

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                System.out.println("[Barbiere] Negozio chiuso. Serviti oggi: " + clientiServiti.get());
            };
        }

        /**
         * TODO: Il thread del cliente.
         */
        public Runnable cliente(int id) {
            return () -> {
                try {
                    System.out.println("[Cliente-" + id + "] Arriva al negozio");

                    mutex.acquire();
                    // Controlla se c'è posto
                    if (clientiInAttesa.availablePermits() >= postiAttesa) {
                        mutex.release();
                        System.out.println("[Cliente-" + id + "] Negozio pieno, se ne va!");
                        clientiAndatiVia.incrementAndGet();
                        return;
                    }

                    // C'è posto, si mette in coda
                    clientiInAttesa.release();  // Segnala presenza
                    mutex.release();

                    System.out.println("[Cliente-" + id + "] Si siede ad aspettare");

                    // --- SCRIVI IL TUO CODICE QUI ---
                    // Aspetta che il barbiere lo chiami
                    barbiereDisponibile.acquire();

                    // Si siede sulla sedia del barbiere
                    System.out.println("[Cliente-" + id + "] Si siede dal barbiere");
                    seggioLibero.release();  // Segnala che è seduto

                    // Aspetta la fine del taglio
                    seggioLibero.acquire();
                    seggioLibero.release();

                    System.out.println("[Cliente-" + id + "] Taglio fatto, esce felice!");
                    // --- FINE CODICE ---

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            };
        }

        public void chiudi() {
            aperto = false;
        }

        public int getClientiServiti() { return clientiServiti.get(); }
        public int getClientiAndatiVia() { return clientiAndatiVia.get(); }
    }


    /**
     * ESERCIZIO 4B: Implementazione con BlockingQueue
     *
     * Una soluzione più semplice e moderna.
     */
    public static class NegozioConQueue {

        private final BlockingQueue<Cliente> salaAttesa;
        private volatile boolean aperto = true;
        private final AtomicInteger clientiServiti = new AtomicInteger(0);
        private final AtomicInteger clientiAndatiVia = new AtomicInteger(0);

        public NegozioConQueue(int postiAttesa) {
            this.salaAttesa = new ArrayBlockingQueue<>(postiAttesa);
        }

        public static class Cliente {
            final int id;
            final CountDownLatch taglioCompletato = new CountDownLatch(1);

            Cliente(int id) { this.id = id; }
        }

        /**
         * TODO: Il thread del barbiere.
         */
        public Runnable barbiere() {
            return () -> {
                // --- SCRIVI IL TUO CODICE QUI ---
                while (aperto || !salaAttesa.isEmpty()) {
                    try {
                        System.out.println("[Barbiere] Aspetto cliente...");
                        Cliente cliente = salaAttesa.poll(1, TimeUnit.SECONDS);

                        if (cliente != null) {
                            System.out.println("[Barbiere] Servo cliente " + cliente.id);
                            Thread.sleep((long) (Math.random() * 300 + 200));
                            cliente.taglioCompletato.countDown();
                            clientiServiti.incrementAndGet();
                            System.out.println("[Barbiere] Cliente " + cliente.id + " servito!");
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                System.out.println("[Barbiere] Chiuso. Serviti: " + clientiServiti.get());
                // --- FINE CODICE ---
            };
        }

        /**
         * TODO: Il thread del cliente.
         */
        public Runnable cliente(int id) {
            return () -> {
                // --- SCRIVI IL TUO CODICE QUI ---
                Cliente cliente = new Cliente(id);
                System.out.println("[Cliente-" + id + "] Arriva");

                if (salaAttesa.offer(cliente)) {
                    System.out.println("[Cliente-" + id + "] In attesa...");
                    try {
                        cliente.taglioCompletato.await();
                        System.out.println("[Cliente-" + id + "] Servito, esce!");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    System.out.println("[Cliente-" + id + "] Pieno, se ne va!");
                    clientiAndatiVia.incrementAndGet();
                }
                // --- FINE CODICE ---
            };
        }

        public void chiudi() { aperto = false; }
        public int getClientiServiti() { return clientiServiti.get(); }
        public int getClientiAndatiVia() { return clientiAndatiVia.get(); }
    }


    /**
     * ESERCIZIO 4C: Negozio con Più Barbieri
     *
     * Estensione con N barbieri.
     */
    public static class NegozioMultiBarbiere {

        private final BlockingQueue<Cliente> salaAttesa;
        private final int numBarbieri;
        private volatile boolean aperto = true;
        private final AtomicInteger clientiServiti = new AtomicInteger(0);

        public NegozioMultiBarbiere(int postiAttesa, int numBarbieri) {
            this.salaAttesa = new ArrayBlockingQueue<>(postiAttesa);
            this.numBarbieri = numBarbieri;
        }

        public static class Cliente {
            final int id;
            final CountDownLatch taglioCompletato = new CountDownLatch(1);
            Cliente(int id) { this.id = id; }
        }

        public Runnable barbiere(int barbiereId) {
            return () -> {
                while (aperto || !salaAttesa.isEmpty()) {
                    try {
                        Cliente cliente = salaAttesa.poll(500, TimeUnit.MILLISECONDS);
                        if (cliente != null) {
                            System.out.println("[Barbiere-" + barbiereId +
                                    "] Serve cliente " + cliente.id);
                            Thread.sleep((long) (Math.random() * 200 + 100));
                            cliente.taglioCompletato.countDown();
                            clientiServiti.incrementAndGet();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            };
        }

        public Runnable cliente(int id) {
            return () -> {
                Cliente cliente = new Cliente(id);
                if (salaAttesa.offer(cliente)) {
                    try {
                        cliente.taglioCompletato.await();
                        System.out.println("[Cliente-" + id + "] Servito!");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    System.out.println("[Cliente-" + id + "] Pieno, via!");
                }
            };
        }

        public void avvia(ExecutorService executor) {
            for (int i = 0; i < numBarbieri; i++) {
                executor.submit(barbiere(i));
            }
        }

        public void chiudi() { aperto = false; }
        public int getClientiServiti() { return clientiServiti.get(); }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test 4A: Negozio con Semafori ===\n");

        NegozioConSemafori negozio1 = new NegozioConSemafori(3);
        ExecutorService exec1 = Executors.newCachedThreadPool();

        // Avvia barbiere
        exec1.submit(negozio1.barbiere());

        // Clienti arrivano a intervalli casuali
        for (int i = 0; i < 8; i++) {
            Thread.sleep((long) (Math.random() * 200));
            exec1.submit(negozio1.cliente(i));
        }

        Thread.sleep(3000);  // Tempo per servire
        negozio1.chiudi();

        exec1.shutdown();
        exec1.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\nRiepilogo: Serviti=" + negozio1.getClientiServiti() +
                ", Andati via=" + negozio1.getClientiAndatiVia());

        System.out.println("\n=== Test 4B: Negozio con BlockingQueue ===\n");

        NegozioConQueue negozio2 = new NegozioConQueue(3);
        ExecutorService exec2 = Executors.newCachedThreadPool();

        exec2.submit(negozio2.barbiere());

        for (int i = 0; i < 8; i++) {
            Thread.sleep((long) (Math.random() * 150));
            exec2.submit(negozio2.cliente(i));
        }

        Thread.sleep(3000);
        negozio2.chiudi();

        exec2.shutdown();
        exec2.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\nRiepilogo: Serviti=" + negozio2.getClientiServiti() +
                ", Andati via=" + negozio2.getClientiAndatiVia());

        System.out.println("\n=== Test 4C: Multi-Barbiere ===\n");

        NegozioMultiBarbiere negozio3 = new NegozioMultiBarbiere(5, 3);
        ExecutorService exec3 = Executors.newCachedThreadPool();

        negozio3.avvia(exec3);

        // Molti clienti
        for (int i = 0; i < 15; i++) {
            Thread.sleep((long) (Math.random() * 100));
            exec3.submit(negozio3.cliente(i));
        }

        Thread.sleep(2000);
        negozio3.chiudi();

        exec3.shutdown();
        exec3.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\nRiepilogo: Serviti=" + negozio3.getClientiServiti());

        System.out.println("\n=== Tutti i test completati ===");
    }
}
