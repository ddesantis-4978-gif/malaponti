package it.itis.concurrency.modulo07_collezioni_concorrenti;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/**
 * ============================================================================
 * MODULO 7 - ESERCIZIO 2: Classi Atomic
 * ============================================================================
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║  ESECUZIONE: Da IDE (▶) o mvn exec:java -Dexec.mainClass="...Esercizio02_Atomic"
 * ║  STEPS: 1) Usa AtomicInteger invece di int  2) Usa LongAdder per contatori
 * ║  VERIFICA: ✓ Conteggio sempre corretto senza synchronized  ✓ LongAdder più veloce
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Padroneggiare le classi atomic per operazioni lock-free.
 *
 * TEORIA:
 * Le classi atomic (java.util.concurrent.atomic) permettono operazioni
 * atomiche senza lock, usando istruzioni CPU speciali (CAS - Compare And Swap).
 *
 * PRINCIPALI CLASSI:
 *
 * Scalari:
 * - AtomicInteger, AtomicLong, AtomicBoolean
 * - AtomicReference<V>: riferimento atomico
 *
 * Array:
 * - AtomicIntegerArray, AtomicLongArray
 * - AtomicReferenceArray<V>
 *
 * Updater (per campi esistenti):
 * - AtomicIntegerFieldUpdater
 * - AtomicLongFieldUpdater
 * - AtomicReferenceFieldUpdater
 *
 * Accumulatori (Java 8+, alta contesa):
 * - LongAdder, DoubleAdder: per contatori
 * - LongAccumulator, DoubleAccumulator: operazioni custom
 *
 * OPERAZIONE CAS (Compare And Swap):
 * ```
 * compareAndSet(expectedValue, newValue)
 * ```
 * Se il valore corrente == expectedValue, imposta newValue e ritorna true.
 * Altrimenti non fa nulla e ritorna false.
 *
 * @author Studente
 */
public class Esercizio02_Atomic {

    /**
     * ESERCIZIO 2A: AtomicInteger
     */
    public static class AtomicIntegerDemo {

        /**
         * Confronto: int vs AtomicInteger sotto concorrenza.
         */
        public static void confrontoSicurezza() throws InterruptedException {
            final int THREADS = 10;
            final int INCREMENTI = 100000;

            // Test con int normale (RACE CONDITION!)
            class ContatoreNonSicuro {
                int valore = 0;
                void incrementa() { valore++; }
            }

            ContatoreNonSicuro nonSicuro = new ContatoreNonSicuro();
            ExecutorService exec1 = Executors.newFixedThreadPool(THREADS);

            for (int i = 0; i < THREADS; i++) {
                exec1.submit(() -> {
                    for (int j = 0; j < INCREMENTI; j++) {
                        nonSicuro.incrementa();
                    }
                });
            }

            exec1.shutdown();
            exec1.awaitTermination(10, TimeUnit.SECONDS);

            System.out.println("int normale: " + nonSicuro.valore +
                    " (atteso: " + (THREADS * INCREMENTI) + ")");

            // Test con AtomicInteger (SICURO!)
            AtomicInteger sicuro = new AtomicInteger(0);
            ExecutorService exec2 = Executors.newFixedThreadPool(THREADS);

            for (int i = 0; i < THREADS; i++) {
                exec2.submit(() -> {
                    for (int j = 0; j < INCREMENTI; j++) {
                        sicuro.incrementAndGet();
                    }
                });
            }

            exec2.shutdown();
            exec2.awaitTermination(10, TimeUnit.SECONDS);

            System.out.println("AtomicInteger: " + sicuro.get() +
                    " (atteso: " + (THREADS * INCREMENTI) + ")");
        }

        /**
         * TODO: Dimostra le operazioni principali di AtomicInteger.
         */
        public static void operazioniPrincipali() {
            AtomicInteger counter = new AtomicInteger(0);

            // incrementAndGet: incrementa e restituisce nuovo valore
            System.out.println("incrementAndGet: " + counter.incrementAndGet());  // 1

            // getAndIncrement: restituisce valore e poi incrementa
            System.out.println("getAndIncrement: " + counter.getAndIncrement());  // 1
            System.out.println("Dopo getAndIncrement: " + counter.get());         // 2

            // TODO: Usa addAndGet per aggiungere 10
            // --- SCRIVI IL TUO CODICE QUI ---
            System.out.println("addAndGet(10): " + counter.addAndGet(10));  // 12
            // --- FINE CODICE ---

            // compareAndSet: CAS
            boolean successo = counter.compareAndSet(12, 100);
            System.out.println("compareAndSet(12, 100): " + successo);  // true
            System.out.println("Valore dopo CAS: " + counter.get());    // 100

            successo = counter.compareAndSet(12, 200);  // Fallisce!
            System.out.println("compareAndSet(12, 200): " + successo);  // false
            System.out.println("Valore dopo CAS fallito: " + counter.get());  // 100

            // TODO: Usa updateAndGet per elevare al quadrato
            // --- SCRIVI IL TUO CODICE QUI ---
            int quadrato = counter.updateAndGet(x -> x * x);
            System.out.println("updateAndGet(x*x): " + quadrato);  // 10000
            // --- FINE CODICE ---

            // accumulateAndGet: combina con un valore
            int combinato = counter.accumulateAndGet(3, (old, delta) -> old / delta);
            System.out.println("accumulateAndGet(/3): " + combinato);  // 3333
        }
    }


    /**
     * ESERCIZIO 2B: AtomicReference
     *
     * Per aggiornare riferimenti in modo atomico.
     */
    public static class AtomicReferenceDemo {

        /**
         * Stato immutabile aggiornato atomicamente.
         */
        public static class StatoApplicazione {
            public final String utente;
            public final int sessioni;
            public final long timestamp;

            public StatoApplicazione(String utente, int sessioni) {
                this.utente = utente;
                this.sessioni = sessioni;
                this.timestamp = System.currentTimeMillis();
            }

            @Override
            public String toString() {
                return "Stato[utente=" + utente + ", sessioni=" + sessioni + "]";
            }
        }

        /**
         * TODO: Implementa aggiornamento atomico dello stato.
         */
        public static void aggiornaStatoAtomicamente() {
            AtomicReference<StatoApplicazione> statoRef =
                    new AtomicReference<>(new StatoApplicazione("guest", 0));

            System.out.println("Stato iniziale: " + statoRef.get());

            // TODO: Aggiorna lo stato incrementando le sessioni
            // Usa updateAndGet per creare un nuovo stato con sessioni+1
            // --- SCRIVI IL TUO CODICE QUI ---
            StatoApplicazione nuovoStato = statoRef.updateAndGet(old ->
                    new StatoApplicazione(old.utente, old.sessioni + 1));
            System.out.println("Dopo incremento sessioni: " + nuovoStato);
            // --- FINE CODICE ---

            // Aggiornamento condizionale: cambia utente solo se è guest
            boolean changed = statoRef.compareAndSet(
                    statoRef.get(),
                    new StatoApplicazione("admin", statoRef.get().sessioni)
            );
            System.out.println("Cambio utente riuscito: " + changed);
            System.out.println("Stato finale: " + statoRef.get());
        }

        /**
         * Pattern: Stack lock-free con AtomicReference.
         */
        public static class LockFreeStack<T> {

            private final AtomicReference<Node<T>> top = new AtomicReference<>();

            private static class Node<T> {
                final T value;
                final Node<T> next;

                Node(T value, Node<T> next) {
                    this.value = value;
                    this.next = next;
                }
            }

            public void push(T value) {
                Node<T> newNode = new Node<>(value, null);
                while (true) {
                    Node<T> currentTop = top.get();
                    newNode = new Node<>(value, currentTop);
                    if (top.compareAndSet(currentTop, newNode)) {
                        return;  // Successo
                    }
                    // Riprova se qualcun altro ha modificato
                }
            }

            public T pop() {
                while (true) {
                    Node<T> currentTop = top.get();
                    if (currentTop == null) {
                        return null;  // Stack vuoto
                    }
                    if (top.compareAndSet(currentTop, currentTop.next)) {
                        return currentTop.value;
                    }
                    // Riprova
                }
            }

            public boolean isEmpty() {
                return top.get() == null;
            }
        }
    }


    /**
     * ESERCIZIO 2C: LongAdder e Accumulatori
     *
     * Ottimizzati per alta contesa su contatori.
     */
    public static class AccumulatoriDemo {

        /**
         * Confronto: AtomicLong vs LongAdder sotto alta contesa.
         */
        public static void confrontoPerformance() throws InterruptedException {
            final int THREADS = 10;
            final int INCREMENTI = 1_000_000;

            // Test con AtomicLong
            AtomicLong atomicLong = new AtomicLong(0);
            long tempoAtomic = testCounter(() -> atomicLong.incrementAndGet(),
                    THREADS, INCREMENTI);
            System.out.println("AtomicLong: " + tempoAtomic + " ms, valore: " + atomicLong.get());

            // Test con LongAdder (più veloce sotto contesa!)
            LongAdder longAdder = new LongAdder();
            long tempoAdder = testCounter(longAdder::increment, THREADS, INCREMENTI);
            System.out.println("LongAdder: " + tempoAdder + " ms, valore: " + longAdder.sum());

            System.out.println("Speedup: " + String.format("%.2f", (double) tempoAtomic / tempoAdder) + "x");
        }

        private static long testCounter(Runnable incrementOp, int threads, int ops)
                throws InterruptedException {

            ExecutorService exec = Executors.newFixedThreadPool(threads);
            CountDownLatch latch = new CountDownLatch(threads);

            long start = System.currentTimeMillis();

            for (int i = 0; i < threads; i++) {
                exec.submit(() -> {
                    for (int j = 0; j < ops; j++) {
                        incrementOp.run();
                    }
                    latch.countDown();
                });
            }

            latch.await();
            long elapsed = System.currentTimeMillis() - start;

            exec.shutdown();
            return elapsed;
        }

        /**
         * TODO: Usa LongAccumulator per calcolare il massimo.
         */
        public static void accumulatoreCustom() throws InterruptedException {
            // LongAccumulator permette operazioni custom
            // --- SCRIVI IL TUO CODICE QUI ---
            LongAccumulator maxAccumulator = new LongAccumulator(Long::max, Long.MIN_VALUE);

            // Simula più thread che trovano valori
            ExecutorService exec = Executors.newFixedThreadPool(4);

            for (int i = 0; i < 4; i++) {
                exec.submit(() -> {
                    for (int j = 0; j < 1000; j++) {
                        long value = ThreadLocalRandom.current().nextLong(1_000_000);
                        maxAccumulator.accumulate(value);
                    }
                });
            }

            exec.shutdown();
            exec.awaitTermination(5, TimeUnit.SECONDS);

            System.out.println("Massimo trovato: " + maxAccumulator.get());
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 2D: Pattern Lock-Free Avanzati
     */
    public static class PatternLockFree {

        /**
         * Generatore di ID unici thread-safe.
         */
        public static class IdGenerator {
            private final AtomicLong counter = new AtomicLong(0);

            public long nextId() {
                return counter.incrementAndGet();
            }
        }

        /**
         * Lazy initialization thread-safe con AtomicReference.
         */
        public static class LazyValue<T> {
            private final AtomicReference<T> value = new AtomicReference<>();
            private final Supplier<T> supplier;

            public LazyValue(Supplier<T> supplier) {
                this.supplier = supplier;
            }

            public T get() {
                T result = value.get();
                if (result == null) {
                    result = supplier.get();
                    if (!value.compareAndSet(null, result)) {
                        result = value.get();  // Qualcun altro ha inizializzato
                    }
                }
                return result;
            }
        }

        /**
         * TODO: Implementa un contatore con limite massimo.
         */
        public static class BoundedCounter {
            private final AtomicInteger counter = new AtomicInteger(0);
            private final int max;

            public BoundedCounter(int max) {
                this.max = max;
            }

            /**
             * Incrementa solo se non supera il limite.
             * @return true se incrementato, false se al limite
             */
            public boolean tryIncrement() {
                // --- SCRIVI IL TUO CODICE QUI ---
                while (true) {
                    int current = counter.get();
                    if (current >= max) {
                        return false;
                    }
                    if (counter.compareAndSet(current, current + 1)) {
                        return true;
                    }
                    // Riprova se qualcun altro ha modificato
                }
                // --- FINE CODICE ---
            }

            public boolean tryDecrement() {
                while (true) {
                    int current = counter.get();
                    if (current <= 0) {
                        return false;
                    }
                    if (counter.compareAndSet(current, current - 1)) {
                        return true;
                    }
                }
            }

            public int get() {
                return counter.get();
            }
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test 2A: AtomicInteger ===\n");

        System.out.println("--- Confronto Sicurezza ---");
        AtomicIntegerDemo.confrontoSicurezza();

        System.out.println("\n--- Operazioni Principali ---");
        AtomicIntegerDemo.operazioniPrincipali();

        System.out.println("\n=== Test 2B: AtomicReference ===\n");
        AtomicReferenceDemo.aggiornaStatoAtomicamente();

        System.out.println("\n--- Lock-Free Stack ---");
        var stack = new AtomicReferenceDemo.LockFreeStack<Integer>();
        stack.push(1);
        stack.push(2);
        stack.push(3);
        System.out.println("Pop: " + stack.pop());  // 3
        System.out.println("Pop: " + stack.pop());  // 2
        System.out.println("Pop: " + stack.pop());  // 1
        System.out.println("Pop su vuoto: " + stack.pop());  // null

        System.out.println("\n=== Test 2C: Accumulatori ===\n");
        System.out.println("--- Confronto Performance ---");
        AccumulatoriDemo.confrontoPerformance();

        System.out.println("\n--- Accumulatore Custom ---");
        AccumulatoriDemo.accumulatoreCustom();

        System.out.println("\n=== Test 2D: Pattern Lock-Free ===\n");

        System.out.println("--- ID Generator ---");
        var idGen = new PatternLockFree.IdGenerator();
        System.out.println("ID: " + idGen.nextId());
        System.out.println("ID: " + idGen.nextId());
        System.out.println("ID: " + idGen.nextId());

        System.out.println("\n--- Bounded Counter ---");
        var bounded = new PatternLockFree.BoundedCounter(3);
        System.out.println("tryIncrement: " + bounded.tryIncrement());  // true, 1
        System.out.println("tryIncrement: " + bounded.tryIncrement());  // true, 2
        System.out.println("tryIncrement: " + bounded.tryIncrement());  // true, 3
        System.out.println("tryIncrement (al limite): " + bounded.tryIncrement());  // false
        System.out.println("Valore: " + bounded.get());

        System.out.println("\n=== Tutti i test completati ===");
    }
}
