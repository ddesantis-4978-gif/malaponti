package it.itis.concurrency.modulo06_problemi_classici;

import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================================
 * MODULO 6 - ESERCIZIO 3: Il Problema Lettori-Scrittori
 * ============================================================================
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║  ESECUZIONE: Da IDE (▶) o mvn exec:java -Dexec.mainClass="...Esercizio03_ReaderWriter"
 * ║  STEPS: 1) Implementa con ReentrantReadWriteLock  2) Testa con più reader/writer
 * ║  VERIFICA: ✓ Più reader leggono in parallelo  ✓ Writer ha accesso esclusivo
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Implementare il problema lettori-scrittori con diverse politiche.
 *
 * TEORIA:
 * Molti lettori possono leggere contemporaneamente, ma uno scrittore
 * necessita accesso esclusivo.
 *
 * REGOLE:
 * 1. Più lettori possono leggere simultaneamente
 * 2. Un solo scrittore alla volta
 * 3. Nessun lettore mentre uno scrittore scrive
 * 4. Nessuno scrittore mentre ci sono lettori
 *
 * POLITICHE:
 * 1. Preferenza ai Lettori: I lettori non aspettano se ci sono altri lettori
 *    - Rischio: starvation degli scrittori
 *
 * 2. Preferenza agli Scrittori: Gli scrittori hanno priorità
 *    - Rischio: starvation dei lettori
 *
 * 3. Fair: Nessuna preferenza, ordine FIFO
 *
 * JAVA OFFRE: ReadWriteLock (ReentrantReadWriteLock)
 *
 * @author Studente
 */
public class Esercizio03_ReaderWriter {

    /**
     * ESERCIZIO 3A: Implementazione con ReadWriteLock
     *
     * La soluzione più semplice usando le classi Java.
     */
    public static class DatabaseConRWLock {

        private final ReadWriteLock rwLock = new ReentrantReadWriteLock(true);  // fair
        private final Lock readLock = rwLock.readLock();
        private final Lock writeLock = rwLock.writeLock();

        private String dati = "Dati iniziali";
        private final AtomicInteger lettoriAttivi = new AtomicInteger(0);

        /**
         * Legge i dati (può avvenire in parallelo).
         */
        public String leggi(String lettore) {
            readLock.lock();
            try {
                int attivi = lettoriAttivi.incrementAndGet();
                System.out.println("[" + lettore + "] Inizio lettura (lettori attivi: " + attivi + ")");

                Thread.sleep((long) (Math.random() * 100));  // Simula lettura
                String result = dati;

                System.out.println("[" + lettore + "] Fine lettura: " + result);
                lettoriAttivi.decrementAndGet();
                return result;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            } finally {
                readLock.unlock();
            }
        }

        /**
         * Scrive i dati (accesso esclusivo).
         */
        public void scrivi(String scrittore, String nuoviDati) {
            writeLock.lock();
            try {
                System.out.println("[" + scrittore + "] Inizio scrittura...");

                Thread.sleep((long) (Math.random() * 200));  // Simula scrittura
                dati = nuoviDati;

                System.out.println("[" + scrittore + "] Fine scrittura: " + nuoviDati);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                writeLock.unlock();
            }
        }
    }


    /**
     * ESERCIZIO 3B: Implementazione Manuale con Preferenza ai Lettori
     *
     * I lettori non bloccano altri lettori.
     */
    public static class RWLockPreferenzaLettori {

        private int lettori = 0;
        private boolean scrittoreAttivo = false;
        private final Object lock = new Object();

        /**
         * TODO: Implementa l'acquisizione del lock in lettura.
         */
        public void acquisisciLettura() throws InterruptedException {
            synchronized (lock) {
                // --- SCRIVI IL TUO CODICE QUI ---
                // Aspetta se c'è uno scrittore attivo
                while (scrittoreAttivo) {
                    lock.wait();
                }
                // Incrementa contatore lettori
                lettori++;
                // --- FINE CODICE ---
            }
        }

        public void rilasciaLettura() {
            synchronized (lock) {
                lettori--;
                if (lettori == 0) {
                    lock.notifyAll();  // Sveglia eventuali scrittori
                }
            }
        }

        /**
         * TODO: Implementa l'acquisizione del lock in scrittura.
         */
        public void acquisisciScrittura() throws InterruptedException {
            synchronized (lock) {
                // --- SCRIVI IL TUO CODICE QUI ---
                // Aspetta se ci sono lettori o un altro scrittore
                while (lettori > 0 || scrittoreAttivo) {
                    lock.wait();
                }
                scrittoreAttivo = true;
                // --- FINE CODICE ---
            }
        }

        public void rilasciaScrittura() {
            synchronized (lock) {
                scrittoreAttivo = false;
                lock.notifyAll();
            }
        }
    }


    /**
     * ESERCIZIO 3C: Implementazione con Preferenza agli Scrittori
     *
     * Gli scrittori hanno priorità per evitare starvation.
     */
    public static class RWLockPreferenzaScrittori {

        private int lettori = 0;
        private int scrittoriInAttesa = 0;
        private boolean scrittoreAttivo = false;
        private final Object lock = new Object();

        /**
         * TODO: Implementa l'acquisizione del lock in lettura.
         * Deve cedere la precedenza agli scrittori in attesa.
         */
        public void acquisisciLettura() throws InterruptedException {
            synchronized (lock) {
                // --- SCRIVI IL TUO CODICE QUI ---
                // Aspetta se c'è uno scrittore attivo O scrittori in attesa
                while (scrittoreAttivo || scrittoriInAttesa > 0) {
                    lock.wait();
                }
                lettori++;
                // --- FINE CODICE ---
            }
        }

        public void rilasciaLettura() {
            synchronized (lock) {
                lettori--;
                if (lettori == 0) {
                    lock.notifyAll();
                }
            }
        }

        /**
         * TODO: Implementa l'acquisizione del lock in scrittura.
         */
        public void acquisisciScrittura() throws InterruptedException {
            synchronized (lock) {
                // --- SCRIVI IL TUO CODICE QUI ---
                scrittoriInAttesa++;
                try {
                    while (lettori > 0 || scrittoreAttivo) {
                        lock.wait();
                    }
                    scrittoreAttivo = true;
                } finally {
                    scrittoriInAttesa--;
                }
                // --- FINE CODICE ---
            }
        }

        public void rilasciaScrittura() {
            synchronized (lock) {
                scrittoreAttivo = false;
                lock.notifyAll();
            }
        }
    }


    /**
     * ESERCIZIO 3D: Cache Thread-Safe con Upgrade Lock
     *
     * Pattern comune: leggi, e se necessario scrivi.
     * Nota: Java non supporta upgrade diretto da read a write lock.
     */
    public static class CacheConUpgrade<K, V> {

        private final ConcurrentHashMap<K, V> cache = new ConcurrentHashMap<>();
        private final ReadWriteLock rwLock = new ReentrantReadWriteLock();

        /**
         * Ottiene un valore, calcolandolo se assente.
         */
        public V getOrCompute(K key, java.util.function.Function<K, V> compute) {
            // Prima prova a leggere
            rwLock.readLock().lock();
            try {
                V value = cache.get(key);
                if (value != null) {
                    return value;
                }
            } finally {
                rwLock.readLock().unlock();
            }

            // Non trovato: acquisici write lock e calcola
            rwLock.writeLock().lock();
            try {
                // Double-check: qualcun altro potrebbe aver scritto
                V value = cache.get(key);
                if (value != null) {
                    return value;
                }

                // Calcola e inserisci
                value = compute.apply(key);
                cache.put(key, value);
                return value;
            } finally {
                rwLock.writeLock().unlock();
            }
        }

        /**
         * Alternativa più semplice con computeIfAbsent (Java 8+).
         */
        public V getOrComputeSimple(K key, java.util.function.Function<K, V> compute) {
            return cache.computeIfAbsent(key, compute);
        }

        public void clear() {
            rwLock.writeLock().lock();
            try {
                cache.clear();
            } finally {
                rwLock.writeLock().unlock();
            }
        }

        public int size() {
            return cache.size();
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test 3A: ReadWriteLock Java ===\n");

        DatabaseConRWLock db = new DatabaseConRWLock();

        // Avvia lettori e scrittori
        ExecutorService executor = Executors.newFixedThreadPool(10);

        // 5 lettori
        for (int i = 0; i < 5; i++) {
            final int id = i;
            executor.submit(() -> {
                for (int j = 0; j < 3; j++) {
                    db.leggi("Lettore-" + id);
                    try { Thread.sleep(50); } catch (InterruptedException e) {}
                }
            });
        }

        // 2 scrittori
        for (int i = 0; i < 2; i++) {
            final int id = i;
            executor.submit(() -> {
                for (int j = 0; j < 2; j++) {
                    db.scrivi("Scrittore-" + id, "Dati-" + id + "-" + j);
                    try { Thread.sleep(150); } catch (InterruptedException e) {}
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println("\n=== Test 3B: Preferenza Lettori (manuale) ===\n");

        RWLockPreferenzaLettori rwLettori = new RWLockPreferenzaLettori();
        ExecutorService exec2 = Executors.newFixedThreadPool(8);

        // 3 lettori continui
        for (int i = 0; i < 3; i++) {
            final int id = i;
            exec2.submit(() -> {
                for (int j = 0; j < 5; j++) {
                    try {
                        rwLettori.acquisisciLettura();
                        System.out.println("[L" + id + "] Legge...");
                        Thread.sleep(50);
                        rwLettori.rilasciaLettura();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
        }

        // 1 scrittore (potrebbe soffrire starvation)
        exec2.submit(() -> {
            try {
                Thread.sleep(100);  // Ritardo iniziale
                System.out.println("[S0] Vuole scrivere...");
                rwLettori.acquisisciScrittura();
                System.out.println("[S0] SCRIVE!");
                Thread.sleep(100);
                rwLettori.rilasciaScrittura();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        exec2.shutdown();
        exec2.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\n=== Test 3C: Preferenza Scrittori (manuale) ===\n");

        RWLockPreferenzaScrittori rwScrittori = new RWLockPreferenzaScrittori();
        ExecutorService exec3 = Executors.newFixedThreadPool(8);

        // Scrittore ha priorità
        exec3.submit(() -> {
            try {
                Thread.sleep(50);  // Parte leggermente dopo
                System.out.println("[S0] Vuole scrivere...");
                rwScrittori.acquisisciScrittura();
                System.out.println("[S0] SCRIVE! (lettori bloccati)");
                Thread.sleep(200);
                rwScrittori.rilasciaScrittura();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // Lettori
        for (int i = 0; i < 3; i++) {
            final int id = i;
            exec3.submit(() -> {
                for (int j = 0; j < 3; j++) {
                    try {
                        rwScrittori.acquisisciLettura();
                        System.out.println("[L" + id + "] Legge...");
                        Thread.sleep(30);
                        rwScrittori.rilasciaLettura();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
        }

        exec3.shutdown();
        exec3.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\n=== Test 3D: Cache con Upgrade ===\n");

        CacheConUpgrade<String, Integer> cache = new CacheConUpgrade<>();

        ExecutorService exec4 = Executors.newFixedThreadPool(5);

        for (int i = 0; i < 5; i++) {
            final int id = i;
            exec4.submit(() -> {
                String key = "key-" + (id % 3);  // Solo 3 chiavi uniche
                Integer value = cache.getOrCompute(key, k -> {
                    System.out.println("[Thread-" + id + "] Calcolo valore per " + k);
                    try { Thread.sleep(100); } catch (InterruptedException e) {}
                    return k.hashCode();
                });
                System.out.println("[Thread-" + id + "] " + key + " = " + value);
            });
        }

        exec4.shutdown();
        exec4.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("Cache size: " + cache.size() + " (dovrebbe essere 3)");

        System.out.println("\n=== Tutti i test completati ===");
    }
}
