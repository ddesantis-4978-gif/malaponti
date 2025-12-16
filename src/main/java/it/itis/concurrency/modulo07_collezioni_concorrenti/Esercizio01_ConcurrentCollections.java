package it.itis.concurrency.modulo07_collezioni_concorrenti;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================================
 * MODULO 7 - ESERCIZIO 1: Collezioni Concorrenti
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Moduli 1-6                                           │
 * │ • Conoscere: HashMap, ArrayList (versioni non thread-safe)              │
 * │ • Conoscere: race condition e perché serve sincronizzazione             │
 * │ • Questo è il MODULO FINALE del corso!                                  │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                    COME ESEGUIRE / COSA FARE / VERIFICARE                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  ESECUZIONE: Da IDE (clicca ▶) o Maven:                                  ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo07_collezioni_concorrenti.Esercizio01_ConcurrentCollections"
 * ║                                                                           ║
 * ║  STEPS:                                                                   ║
 * ║  1. Osserva fallimento HashMap vs successo ConcurrentHashMap (1A)        ║
 * ║  2. Completa operazioni atomiche (1B) - putIfAbsent, computeIfAbsent     ║
 * ║  3. Testa CopyOnWriteArrayList (1C) - iterazione sicura                  ║
 * ║  4. Usa BlockingQueue (1D) - ArrayBlockingQueue, PriorityBlockingQueue   ║
 * ║                                                                           ║
 * ║  VERIFICA:                                                                ║
 * ║  ✓ 1A: HashMap fallisce, ConcurrentHashMap funziona                      ║
 * ║  ✓ 1B: Operazioni atomiche senza race condition                          ║
 * ║  ✓ 1C: Nessun ConcurrentModificationException                            ║
 * ║  ✓ 1D: BlockingQueue bloccante e thread-safe                             ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 1A: HashMap vs ConcurrentHashMap ===                 │
 * │ HashMap con 4 thread: ConcurrentModificationException! (o dati corrotti)│
 * │ ConcurrentHashMap con 4 thread: OK! Tutti i dati corretti              │
 * │                                                                         │
 * │ === Test Esercizio 1B: Operazioni Atomiche ===                          │
 * │ putIfAbsent: inserito solo se chiave assente                            │
 * │ computeIfAbsent: calcola valore lazy                                    │
 * │ merge: combina valori atomicamente                                      │
 * │                                                                         │
 * │ === Test Esercizio 1C: CopyOnWriteArrayList ===                         │
 * │ Iterazione sicura anche durante modifiche!                              │
 * │ Nessun ConcurrentModificationException                                  │
 * │                                                                         │
 * │ === Test Esercizio 1D: BlockingQueue ===                                │
 * │ ArrayBlockingQueue: capacità fissa, FIFO                                │
 * │ PriorityBlockingQueue: ordinata per priorità                            │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * │ 🎉 CONGRATULAZIONI! Hai completato il corso sulla concorrenza!          │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Padroneggiare le collezioni thread-safe di java.util.concurrent.
 *
 * TEORIA:
 * Le collezioni standard (ArrayList, HashMap, etc.) NON sono thread-safe.
 * Java offre due approcci:
 *
 * 1. WRAPPER SINCRONIZZATI (vecchio stile):
 *    Collections.synchronizedList/Map/Set
 *    - Lock globale su ogni operazione
 *    - Performance scarse sotto contesa
 *
 * 2. COLLEZIONI CONCORRENTI (moderno):
 *    ConcurrentHashMap, CopyOnWriteArrayList, etc.
 *    - Lock più granulari o lock-free
 *    - Performance molto migliori
 *
 * PRINCIPALI COLLEZIONI CONCORRENTI:
 *
 * Maps:
 * - ConcurrentHashMap: alta concorrenza, operazioni atomiche
 * - ConcurrentSkipListMap: ordinata, O(log n)
 *
 * Lists:
 * - CopyOnWriteArrayList: ottima per letture frequenti, scritture rare
 *
 * Sets:
 * - ConcurrentSkipListSet: ordinato, thread-safe
 * - CopyOnWriteArraySet: per scritture rare
 * - ConcurrentHashMap.newKeySet(): set basato su CHM
 *
 * Queues:
 * - ConcurrentLinkedQueue: non bloccante, FIFO
 * - LinkedBlockingQueue: bloccante
 * - ArrayBlockingQueue: bloccante, limitata
 *
 * @author Studente
 */
public class Esercizio01_ConcurrentCollections {

    /**
     * ESERCIZIO 1A: ConcurrentHashMap Basics
     */
    public static class ConcurrentHashMapDemo {

        /**
         * Confronto: HashMap vs ConcurrentHashMap sotto concorrenza.
         */
        public static void confrontoPerformance() throws InterruptedException {
            final int NUM_THREADS = 10;
            final int OPERAZIONI = 100000;

            // Test con HashMap sincronizzata
            Map<Integer, Integer> syncMap = Collections.synchronizedMap(new HashMap<>());
            long tempoSync = testMap(syncMap, NUM_THREADS, OPERAZIONI);

            // Test con ConcurrentHashMap
            Map<Integer, Integer> concMap = new ConcurrentHashMap<>();
            long tempoConcurrent = testMap(concMap, NUM_THREADS, OPERAZIONI);

            System.out.println("synchronizedMap: " + tempoSync + " ms");
            System.out.println("ConcurrentHashMap: " + tempoConcurrent + " ms");
            System.out.println("Speedup: " + String.format("%.2f", (double) tempoSync / tempoConcurrent) + "x");
        }

        private static long testMap(Map<Integer, Integer> map, int threads, int ops)
                throws InterruptedException {

            ExecutorService executor = Executors.newFixedThreadPool(threads);
            CountDownLatch latch = new CountDownLatch(threads);

            long start = System.currentTimeMillis();

            for (int t = 0; t < threads; t++) {
                final int threadId = t;
                executor.submit(() -> {
                    for (int i = 0; i < ops; i++) {
                        int key = (threadId * ops + i) % 1000;
                        map.put(key, i);
                        map.get(key);
                    }
                    latch.countDown();
                });
            }

            latch.await();
            long elapsed = System.currentTimeMillis() - start;

            executor.shutdown();
            return elapsed;
        }

        /**
         * TODO: Dimostra le operazioni atomiche di ConcurrentHashMap.
         */
        public static void operazioniAtomiche() {
            ConcurrentHashMap<String, Integer> contatori = new ConcurrentHashMap<>();

            // putIfAbsent: inserisce solo se la chiave non esiste
            contatori.putIfAbsent("visite", 0);
            contatori.putIfAbsent("visite", 100);  // Non fa nulla!
            System.out.println("Visite (putIfAbsent): " + contatori.get("visite"));

            // TODO: Usa compute per incrementare atomicamente
            // --- SCRIVI IL TUO CODICE QUI ---
            contatori.compute("visite", (key, oldValue) -> {
                return (oldValue == null) ? 1 : oldValue + 1;
            });
            System.out.println("Visite dopo compute: " + contatori.get("visite"));

            // Usa merge per aggregare valori
            contatori.merge("visite", 5, Integer::sum);
            System.out.println("Visite dopo merge(+5): " + contatori.get("visite"));

            // computeIfAbsent: calcola valore solo se assente
            int valore = contatori.computeIfAbsent("nuovoContatore", k -> {
                System.out.println("Calcolo valore per " + k);
                return 42;
            });
            System.out.println("NuovoContatore: " + valore);

            // Chiamata successiva non ricalcola
            contatori.computeIfAbsent("nuovoContatore", k -> {
                System.out.println("NON DOVREBBE APPARIRE");
                return 100;
            });
            // --- FINE CODICE ---
        }

        /**
         * Pattern: Contatore thread-safe con ConcurrentHashMap.
         */
        public static class ContatoreConcorrente {
            private final ConcurrentHashMap<String, AtomicInteger> contatori =
                    new ConcurrentHashMap<>();

            public void incrementa(String chiave) {
                contatori.computeIfAbsent(chiave, k -> new AtomicInteger(0))
                        .incrementAndGet();
            }

            public int getConteggio(String chiave) {
                AtomicInteger counter = contatori.get(chiave);
                return counter == null ? 0 : counter.get();
            }

            public Map<String, Integer> getTutti() {
                Map<String, Integer> result = new HashMap<>();
                contatori.forEach((k, v) -> result.put(k, v.get()));
                return result;
            }
        }
    }


    /**
     * ESERCIZIO 1B: CopyOnWriteArrayList
     *
     * Ottima per scenari con MOLTE letture e POCHE scritture.
     * Ogni scrittura crea una nuova copia dell'array interno.
     */
    public static class CopyOnWriteDemo {

        /**
         * Dimostra quando usare CopyOnWriteArrayList.
         */
        public static void demoUsoCOW() {
            // Scenario: lista di listener (aggiunti/rimossi raramente, notificati spesso)
            CopyOnWriteArrayList<String> listeners = new CopyOnWriteArrayList<>();

            // Aggiungi listener
            listeners.add("Listener1");
            listeners.add("Listener2");
            listeners.add("Listener3");

            // Iterazione sicura anche se un altro thread modifica
            // Non lancia ConcurrentModificationException
            for (String listener : listeners) {
                System.out.println("Notifica: " + listener);
                // Modifica durante iterazione - SICURO con COW!
                if (listener.equals("Listener2")) {
                    listeners.add("Listener4");  // Aggiunto alla prossima iterazione
                }
            }

            System.out.println("Lista finale: " + listeners);
        }

        /**
         * TODO: Confronta ArrayList sincronizzata vs CopyOnWriteArrayList.
         */
        public static void confrontoPerformance() throws InterruptedException {
            final int LETTORI = 10;
            final int SCRITTORI = 2;
            final int LETTURE = 10000;
            final int SCRITTURE = 100;

            // Test con ArrayList sincronizzata
            List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
            syncList.add(0);

            long tempoSync = testList(syncList, LETTORI, SCRITTORI, LETTURE, SCRITTURE);

            // Test con CopyOnWriteArrayList
            List<Integer> cowList = new CopyOnWriteArrayList<>();
            cowList.add(0);

            long tempoCOW = testList(cowList, LETTORI, SCRITTORI, LETTURE, SCRITTURE);

            System.out.println("synchronizedList: " + tempoSync + " ms");
            System.out.println("CopyOnWriteArrayList: " + tempoCOW + " ms");

            // COW è più veloce quando le letture dominano
        }

        private static long testList(List<Integer> list, int lettori, int scrittori,
                                     int letture, int scritture) throws InterruptedException {

            ExecutorService executor = Executors.newCachedThreadPool();
            CountDownLatch latch = new CountDownLatch(lettori + scrittori);

            long start = System.currentTimeMillis();

            // Lettori
            for (int i = 0; i < lettori; i++) {
                executor.submit(() -> {
                    for (int j = 0; j < letture; j++) {
                        // Leggi tutti gli elementi
                        int sum = 0;
                        for (Integer val : list) {
                            sum += val;
                        }
                    }
                    latch.countDown();
                });
            }

            // Scrittori
            for (int i = 0; i < scrittori; i++) {
                executor.submit(() -> {
                    for (int j = 0; j < scritture; j++) {
                        list.add(j);
                    }
                    latch.countDown();
                });
            }

            latch.await();
            long elapsed = System.currentTimeMillis() - start;

            executor.shutdown();
            return elapsed;
        }
    }


    /**
     * ESERCIZIO 1C: Code Concorrenti
     */
    public static class CodeConcorrentiDemo {

        /**
         * TODO: Confronta ConcurrentLinkedQueue vs LinkedBlockingQueue.
         */
        public static void confrontoCode() throws InterruptedException {
            // ConcurrentLinkedQueue: non bloccante, poll() ritorna null se vuota
            ConcurrentLinkedQueue<String> nonBlocking = new ConcurrentLinkedQueue<>();

            // LinkedBlockingQueue: bloccante, take() aspetta se vuota
            LinkedBlockingQueue<String> blocking = new LinkedBlockingQueue<>();

            System.out.println("=== ConcurrentLinkedQueue ===");
            nonBlocking.offer("A");
            nonBlocking.offer("B");
            System.out.println("poll(): " + nonBlocking.poll());
            System.out.println("poll() su vuota: " + nonBlocking.poll());  // Ritorna null
            System.out.println("poll() su vuota: " + nonBlocking.poll());  // Ritorna null

            System.out.println("\n=== LinkedBlockingQueue ===");
            blocking.offer("X");

            // Lancia thread che aggiunge elemento dopo un delay
            new Thread(() -> {
                try {
                    Thread.sleep(500);
                    blocking.put("Y");
                    System.out.println("  [Thread] Aggiunto Y");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();

            System.out.println("take(): " + blocking.take());  // Prende X
            System.out.println("take() aspetta...");
            System.out.println("take(): " + blocking.take());  // Aspetta e prende Y
        }

        /**
         * Produttore-consumatore con ArrayBlockingQueue (limitata).
         */
        public static void demoArrayBlockingQueue() throws InterruptedException {
            // Coda con capacità massima 3
            ArrayBlockingQueue<Integer> queue = new ArrayBlockingQueue<>(3);

            // Produttore veloce
            Thread produttore = new Thread(() -> {
                for (int i = 0; i < 10; i++) {
                    try {
                        System.out.println("[Prod] Inserisco " + i);
                        queue.put(i);  // Blocca se piena
                        System.out.println("[Prod] Inserito " + i + " (size: " + queue.size() + ")");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });

            // Consumatore lento
            Thread consumatore = new Thread(() -> {
                for (int i = 0; i < 10; i++) {
                    try {
                        Thread.sleep(200);  // Lento
                        Integer val = queue.take();  // Blocca se vuota
                        System.out.println("[Cons] Estratto " + val);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });

            produttore.start();
            consumatore.start();
            produttore.join();
            consumatore.join();
        }
    }


    /**
     * ESERCIZIO 1D: Pattern Pratici
     */
    public static class PatternPratici {

        /**
         * Cache thread-safe con ConcurrentHashMap.
         */
        public static class SimpleCache<K, V> {
            private final ConcurrentHashMap<K, V> cache = new ConcurrentHashMap<>();
            private final java.util.function.Function<K, V> loader;

            public SimpleCache(java.util.function.Function<K, V> loader) {
                this.loader = loader;
            }

            public V get(K key) {
                return cache.computeIfAbsent(key, loader);
            }

            public void invalidate(K key) {
                cache.remove(key);
            }

            public void clear() {
                cache.clear();
            }
        }

        /**
         * Registro di callback thread-safe.
         */
        public static class CallbackRegistry<T> {
            private final CopyOnWriteArrayList<java.util.function.Consumer<T>> callbacks =
                    new CopyOnWriteArrayList<>();

            public void registra(java.util.function.Consumer<T> callback) {
                callbacks.add(callback);
            }

            public void deregistra(java.util.function.Consumer<T> callback) {
                callbacks.remove(callback);
            }

            public void notifica(T evento) {
                for (var callback : callbacks) {
                    try {
                        callback.accept(evento);
                    } catch (Exception e) {
                        System.err.println("Errore in callback: " + e.getMessage());
                    }
                }
            }
        }

        /**
         * Coda di lavoro con priorità.
         */
        public static class PriorityWorkQueue<T extends Comparable<T>> {
            private final PriorityBlockingQueue<T> queue = new PriorityBlockingQueue<>();
            private volatile boolean running = true;

            public void submit(T task) {
                queue.offer(task);
            }

            public T take() throws InterruptedException {
                return queue.take();
            }

            public void stop() {
                running = false;
            }

            public boolean isRunning() {
                return running;
            }
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test 1A: ConcurrentHashMap ===\n");

        System.out.println("--- Confronto Performance ---");
        ConcurrentHashMapDemo.confrontoPerformance();

        System.out.println("\n--- Operazioni Atomiche ---");
        ConcurrentHashMapDemo.operazioniAtomiche();

        System.out.println("\n--- Contatore Concorrente ---");
        var contatore = new ConcurrentHashMapDemo.ContatoreConcorrente();
        ExecutorService exec = Executors.newFixedThreadPool(5);

        for (int i = 0; i < 5; i++) {
            final String categoria = "cat" + (i % 2);
            exec.submit(() -> {
                for (int j = 0; j < 1000; j++) {
                    contatore.incrementa(categoria);
                }
            });
        }

        exec.shutdown();
        exec.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("Contatori: " + contatore.getTutti());

        System.out.println("\n=== Test 1B: CopyOnWriteArrayList ===\n");
        CopyOnWriteDemo.demoUsoCOW();

        System.out.println("\n--- Confronto Performance ---");
        CopyOnWriteDemo.confrontoPerformance();

        System.out.println("\n=== Test 1C: Code Concorrenti ===\n");
        CodeConcorrentiDemo.confrontoCode();

        System.out.println("\n--- ArrayBlockingQueue ---");
        CodeConcorrentiDemo.demoArrayBlockingQueue();

        System.out.println("\n=== Test 1D: Pattern Pratici ===\n");

        System.out.println("--- Simple Cache ---");
        var cache = new PatternPratici.SimpleCache<String, Integer>(key -> {
            System.out.println("Caricamento per " + key);
            return key.hashCode();
        });

        System.out.println("get(a): " + cache.get("a"));  // Carica
        System.out.println("get(a): " + cache.get("a"));  // Da cache
        System.out.println("get(b): " + cache.get("b"));  // Carica

        System.out.println("\n--- Callback Registry ---");
        var registry = new PatternPratici.CallbackRegistry<String>();
        registry.registra(msg -> System.out.println("Callback 1: " + msg));
        registry.registra(msg -> System.out.println("Callback 2: " + msg));
        registry.notifica("Evento importante!");

        System.out.println("\n=== Tutti i test completati ===");
    }
}
