package it.itis.concurrency.modulo06_problemi_classici;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================================
 * MODULO 6 - ESERCIZIO 1: Produttore-Consumatore
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Moduli 1-5                                           │
 * │ • Conoscere: synchronized, wait/notify, Lock, Condition                 │
 * │ • Conoscere: BlockingQueue (introdotta nel Modulo 3)                    │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                    COME ESEGUIRE / COSA FARE / VERIFICARE                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  ESECUZIONE: Da IDE (clicca ▶) o Maven:                                  ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo06_problemi_classici.Esercizio01_ProduttoreConsumatore"
 * ║                                                                           ║
 * ║  STEPS:                                                                   ║
 * ║  1. Leggi teoria sul problema Produttore-Consumatore                     ║
 * ║  2. Completa BufferCondiviso (1A) - usa wait/notify classico             ║
 * ║  3. Completa versione BlockingQueue (1B) - molto più semplice!           ║
 * ║  4. Confronta le due implementazioni                                     ║
 * ║                                                                           ║
 * ║  VERIFICA:                                                                ║
 * ║  ✓ 1A: Producer attende quando buffer pieno, Consumer quando vuoto       ║
 * ║  ✓ 1B: BlockingQueue gestisce tutto automaticamente                      ║
 * ║  ✓ Nessun item perso, nessun deadlock                                    ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 1A: wait/notify classico ===                         │
 * │ [Producer] Prodotto: item-1                                             │
 * │ [Producer] Prodotto: item-2                                             │
 * │ [Producer] Buffer pieno, attendo...                                     │
 * │ [Consumer] Consumato: item-1                                            │
 * │ [Producer] Prodotto: item-3                                             │
 * │ [Consumer] Consumato: item-2                                            │
 * │ ...                                                                     │
 * │                                                                         │
 * │ === Test Esercizio 1B: BlockingQueue (CONSIGLIATO) ===                  │
 * │ [Producer] put: item-1                                                  │
 * │ [Consumer] take: item-1                                                 │
 * │ ...molto più semplice!                                                  │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Implementare il classico problema Produttore-Consumatore con varie tecniche.
 *
 * TEORIA:
 * Il problema Produttore-Consumatore è uno dei problemi fondamentali della
 * programmazione concorrente. Consiste in:
 * - Uno o più PRODUTTORI che generano dati
 * - Uno o più CONSUMATORI che elaborano i dati
 * - Un BUFFER condiviso per passare i dati
 *
 * SFIDE:
 * 1. Il buffer può riempirsi (produttore deve aspettare)
 * 2. Il buffer può svuotarsi (consumatore deve aspettare)
 * 3. Accesso al buffer deve essere sincronizzato
 *
 * SOLUZIONI:
 * 1. wait/notify classico
 * 2. Lock + Condition
 * 3. BlockingQueue (soluzione moderna preferita)
 * 4. Semafori
 *
 * @author Studente
 */
public class Esercizio01_ProduttoreConsumatore {

    /**
     * ESERCIZIO 1A: Implementazione con wait/notify
     *
     * Implementazione classica usando i metodi base di Object.
     */
    public static class BufferWaitNotify<T> {

        private final Object[] buffer;
        private int count = 0;
        private int putIndex = 0;
        private int takeIndex = 0;

        public BufferWaitNotify(int capacita) {
            this.buffer = new Object[capacita];
        }

        /**
         * TODO: Implementa put con wait/notify.
         * Se il buffer è pieno, aspetta.
         */
        @SuppressWarnings("unchecked")
        public synchronized void put(T elemento) throws InterruptedException {
            // --- SCRIVI IL TUO CODICE QUI ---
            // 1. Mentre il buffer è pieno, aspetta con wait()
            while (count == buffer.length) {
                wait();
            }

            // 2. Inserisci l'elemento
            buffer[putIndex] = elemento;
            putIndex = (putIndex + 1) % buffer.length;
            count++;

            // 3. Notifica i consumatori in attesa
            notifyAll();
            // --- FINE CODICE ---
        }

        /**
         * TODO: Implementa take con wait/notify.
         * Se il buffer è vuoto, aspetta.
         */
        @SuppressWarnings("unchecked")
        public synchronized T take() throws InterruptedException {
            // --- SCRIVI IL TUO CODICE QUI ---
            // 1. Mentre il buffer è vuoto, aspetta
            while (count == 0) {
                wait();
            }

            // 2. Prendi l'elemento
            T elemento = (T) buffer[takeIndex];
            buffer[takeIndex] = null;
            takeIndex = (takeIndex + 1) % buffer.length;
            count--;

            // 3. Notifica i produttori in attesa
            notifyAll();

            return elemento;
            // --- FINE CODICE ---
        }

        public synchronized int size() {
            return count;
        }
    }


    /**
     * ESERCIZIO 1B: Implementazione con BlockingQueue
     *
     * Soluzione moderna e preferita - la BlockingQueue gestisce tutto!
     */
    public static class SistemaConBlockingQueue {

        private final BlockingQueue<String> coda;
        private final AtomicInteger prodotti = new AtomicInteger(0);
        private final AtomicInteger consumati = new AtomicInteger(0);

        public SistemaConBlockingQueue(int capacita) {
            this.coda = new ArrayBlockingQueue<>(capacita);
        }

        /**
         * TODO: Implementa il produttore.
         */
        public Runnable creaProduttore(String nome, int numMessaggi) {
            return () -> {
                // --- SCRIVI IL TUO CODICE QUI ---
                for (int i = 0; i < numMessaggi; i++) {
                    try {
                        String messaggio = nome + "-MSG-" + i;
                        coda.put(messaggio);  // Blocca se pieno
                        prodotti.incrementAndGet();
                        System.out.println("[" + nome + "] Prodotto: " + messaggio);
                        Thread.sleep(50);  // Simula tempo di produzione
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                System.out.println("[" + nome + "] Terminato");
                // --- FINE CODICE ---
            };
        }

        /**
         * TODO: Implementa il consumatore.
         */
        public Runnable creaConsumatore(String nome, int numMessaggi) {
            return () -> {
                // --- SCRIVI IL TUO CODICE QUI ---
                for (int i = 0; i < numMessaggi; i++) {
                    try {
                        String messaggio = coda.take();  // Blocca se vuoto
                        consumati.incrementAndGet();
                        System.out.println("[" + nome + "] Consumato: " + messaggio);
                        Thread.sleep(100);  // Simula elaborazione
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                System.out.println("[" + nome + "] Terminato");
                // --- FINE CODICE ---
            };
        }

        /**
         * Consumatore con timeout.
         */
        public Runnable creaConsumatoreConTimeout(String nome, long timeoutMs) {
            return () -> {
                while (true) {
                    try {
                        String messaggio = coda.poll(timeoutMs, TimeUnit.MILLISECONDS);
                        if (messaggio == null) {
                            System.out.println("[" + nome + "] Timeout, nessun messaggio");
                            break;
                        }
                        consumati.incrementAndGet();
                        System.out.println("[" + nome + "] Consumato: " + messaggio);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                System.out.println("[" + nome + "] Terminato");
            };
        }

        public int getProdotti() { return prodotti.get(); }
        public int getConsumati() { return consumati.get(); }
        public int inCoda() { return coda.size(); }
    }


    /**
     * ESERCIZIO 1C: Pattern Pipeline (catena di prod-cons)
     *
     * Una catena dove l'output di uno stadio è l'input del successivo.
     */
    public static class Pipeline {

        /**
         * TODO: Implementa una pipeline a 3 stadi:
         * Stage 1: Genera numeri
         * Stage 2: Moltiplica per 2
         * Stage 3: Converte in stringa e stampa
         */
        public static void eseguiPipeline(int numElementi) throws InterruptedException {
            // Code tra gli stadi
            BlockingQueue<Integer> coda1to2 = new LinkedBlockingQueue<>(10);
            BlockingQueue<Integer> coda2to3 = new LinkedBlockingQueue<>(10);

            // Stage 1: Generatore
            Thread stage1 = new Thread(() -> {
                try {
                    for (int i = 1; i <= numElementi; i++) {
                        coda1to2.put(i);
                        System.out.println("[Stage1] Generato: " + i);
                        Thread.sleep(30);
                    }
                    coda1to2.put(-1);  // Segnale di fine
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Stage1-Generator");

            // TODO: Stage 2 - Moltiplicatore
            Thread stage2 = new Thread(() -> {
                // --- SCRIVI IL TUO CODICE QUI ---
                try {
                    while (true) {
                        Integer n = coda1to2.take();
                        if (n == -1) {
                            coda2to3.put(-1);  // Propaga fine
                            break;
                        }
                        int risultato = n * 2;
                        coda2to3.put(risultato);
                        System.out.println("[Stage2] " + n + " * 2 = " + risultato);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // --- FINE CODICE ---
            }, "Stage2-Multiplier");

            // TODO: Stage 3 - Printer
            Thread stage3 = new Thread(() -> {
                // --- SCRIVI IL TUO CODICE QUI ---
                try {
                    while (true) {
                        Integer n = coda2to3.take();
                        if (n == -1) break;
                        System.out.println("[Stage3] Risultato finale: \"" + n + "\"");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // --- FINE CODICE ---
            }, "Stage3-Printer");

            // Avvia la pipeline
            stage1.start();
            stage2.start();
            stage3.start();

            // Aspetta completamento
            stage1.join();
            stage2.join();
            stage3.join();

            System.out.println("Pipeline completata!");
        }
    }


    /**
     * ESERCIZIO 1D: Produttore-Consumatore con Priorità
     *
     * I messaggi hanno priorità e vengono consumati in ordine di priorità.
     */
    public static class SistemaConPriorita {

        private final PriorityBlockingQueue<Messaggio> coda;

        public SistemaConPriorita() {
            this.coda = new PriorityBlockingQueue<>();
        }

        public static class Messaggio implements Comparable<Messaggio> {
            private final int priorita;  // 1 = alta, 10 = bassa
            private final String contenuto;
            private final long timestamp;

            public Messaggio(int priorita, String contenuto) {
                this.priorita = priorita;
                this.contenuto = contenuto;
                this.timestamp = System.nanoTime();
            }

            @Override
            public int compareTo(Messaggio other) {
                // TODO: Ordina per priorità, poi per timestamp (FIFO a parità)
                // --- SCRIVI IL TUO CODICE QUI ---
                int cmp = Integer.compare(this.priorita, other.priorita);
                if (cmp == 0) {
                    cmp = Long.compare(this.timestamp, other.timestamp);
                }
                return cmp;
                // --- FINE CODICE ---
            }

            @Override
            public String toString() {
                return "[P" + priorita + "] " + contenuto;
            }
        }

        public void invia(int priorita, String contenuto) {
            coda.put(new Messaggio(priorita, contenuto));
        }

        public Messaggio ricevi() throws InterruptedException {
            return coda.take();
        }

        public Messaggio riceviConTimeout(long timeoutMs) throws InterruptedException {
            return coda.poll(timeoutMs, TimeUnit.MILLISECONDS);
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test Esercizio 1A: Buffer con wait/notify ===");

        BufferWaitNotify<Integer> buffer = new BufferWaitNotify<>(5);

        Thread produttore = new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                try {
                    buffer.put(i);
                    System.out.println("[Prod] Put: " + i + " (size: " + buffer.size() + ")");
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }, "Produttore");

        Thread consumatore = new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                try {
                    Integer val = buffer.take();
                    System.out.println("[Cons] Take: " + val + " (size: " + buffer.size() + ")");
                    Thread.sleep(100);  // Consumatore più lento
                } catch (InterruptedException e) {
                    break;
                }
            }
        }, "Consumatore");

        produttore.start();
        consumatore.start();
        produttore.join();
        consumatore.join();

        System.out.println("\n=== Test Esercizio 1B: BlockingQueue ===");

        SistemaConBlockingQueue sistema = new SistemaConBlockingQueue(5);

        Thread p1 = new Thread(sistema.creaProduttore("P1", 5), "P1");
        Thread p2 = new Thread(sistema.creaProduttore("P2", 5), "P2");
        Thread c1 = new Thread(sistema.creaConsumatore("C1", 5), "C1");
        Thread c2 = new Thread(sistema.creaConsumatore("C2", 5), "C2");

        p1.start(); p2.start();
        c1.start(); c2.start();

        p1.join(); p2.join();
        c1.join(); c2.join();

        System.out.println("Prodotti: " + sistema.getProdotti());
        System.out.println("Consumati: " + sistema.getConsumati());

        System.out.println("\n=== Test Esercizio 1C: Pipeline ===");
        Pipeline.eseguiPipeline(5);

        System.out.println("\n=== Test Esercizio 1D: Priorità ===");
        SistemaConPriorita priority = new SistemaConPriorita();

        // Invia messaggi con priorità diverse
        priority.invia(5, "Messaggio normale");
        priority.invia(1, "URGENTE!");
        priority.invia(3, "Importante");
        priority.invia(5, "Altro normale");
        priority.invia(1, "Altro urgente");

        System.out.println("Messaggi in ordine di priorità:");
        for (int i = 0; i < 5; i++) {
            System.out.println("  " + priority.ricevi());
        }

        System.out.println("\n=== Tutti i test completati ===");
    }
}
