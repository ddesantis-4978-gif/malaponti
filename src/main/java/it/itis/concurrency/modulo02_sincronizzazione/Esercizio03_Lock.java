package it.itis.concurrency.modulo02_sincronizzazione;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.TimeUnit;

/**
 * ============================================================================
 * MODULO 2 - ESERCIZIO 3: Lock Espliciti (java.util.concurrent.locks)
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Esercizio01, Esercizio02                             │
 * │ • Conoscere: synchronized, monitor, mutua esclusione                    │
 * │ • Sapere quando synchronized non è sufficiente                          │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  METODO 1: Da terminale                                                   ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  javac -d target src/main/java/it/itis/concurrency/modulo02_sincronizzazione/Esercizio03_Lock.java
 * ║  java -cp target it.itis.concurrency.modulo02_sincronizzazione.Esercizio03_Lock
 * ║                                                                           ║
 * ║  METODO 2: Con Maven                                                      ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo02_sincronizzazione.Esercizio03_Lock"
 * ║                                                                           ║
 * ║  METODO 3: Da IDE - Clicca ▶ accanto al metodo main                      ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  STEP 1: Leggi la teoria su Lock vs synchronized                          ║
 * ║                                                                           ║
 * ║  STEP 2: Completa ContatoreConLock (3A)                                   ║
 * ║          → Usa lock.lock() e lock.unlock() nel pattern try-finally       ║
 * ║                                                                           ║
 * ║  STEP 3: Completa TryLockDemo (3B)                                        ║
 * ║          → Usa tryLock(timeout, TimeUnit) per evitare blocchi infiniti   ║
 * ║                                                                           ║
 * ║  STEP 4: Completa ReadWriteLockDemo (3C)                                  ║
 * ║          → Usa readLock per letture parallele                            ║
 * ║          → Usa writeLock per scritture esclusive                         ║
 * ║                                                                           ║
 * ║  STEP 5: Analizza ConditionDemo (3D) - producer/consumer pattern         ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  ✓ Esercizio 3A CORRETTO se: Valore finale = 20000                        ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 3B CORRETTO se:                                              ║
 * ║    - Thread-1 acquisisce il lock                                         ║
 * ║    - Thread-2 va in timeout (non blocca indefinitamente)                 ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 3C CORRETTO se:                                              ║
 * ║    - I Reader leggono in PARALLELO (stesso timestamp)                    ║
 * ║    - Il Writer scrive in modo ESCLUSIVO                                  ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 3D CORRETTO se:                                              ║
 * ║    - Consumer aspetta, Producer produce, Consumer riceve                 ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 3A: Contatore con ReentrantLock ===                  │
 * │ Valore finale: 20000 (corretto!)                                        │
 * │                                                                         │
 * │ === Test Esercizio 3B: tryLock con Timeout ===                          │
 * │ [Thread-1] Lock acquisito!                                              │
 * │ [Thread-2] Timeout! Non riesco ad acquisire il lock in 200ms           │
 * │ [Thread-1] Lock rilasciato                                              │
 * │                                                                         │
 * │ === Test Esercizio 3C: ReadWriteLock ===                                │
 * │ [Reader-1] Legge: 0                                                     │
 * │ [Reader-2] Legge: 0   <-- letture PARALLELE!                           │
 * │ [Writer-1] Scrive: 1  <-- scrittura ESCLUSIVA                          │
 * │ [Reader-3] Legge: 1                                                     │
 * │                                                                         │
 * │ === Test Esercizio 3D: Condition ===                                    │
 * │ [Consumer] In attesa di dati...                                         │
 * │ [Producer] Produco dato                                                 │
 * │ [Consumer] Ricevuto: DATO_PRODOTTO                                      │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Comprendere quando e come usare Lock espliciti invece di synchronized.
 *
 * TEORIA:
 * L'interfaccia Lock offre più controllo rispetto a synchronized:
 *
 * VANTAGGI dei Lock espliciti:
 * 1. tryLock(): tenta di acquisire senza bloccarsi
 * 2. tryLock(timeout): tenta con timeout
 * 3. lockInterruptibly(): può essere interrotto mentre aspetta
 * 4. Fairness: può garantire ordine FIFO
 * 5. Condition multiple: supporta più condition per lo stesso lock
 *
 * TIPI DI LOCK:
 *
 * 1. ReentrantLock: equivalente a synchronized ma con più features
 *    ```java
 *    Lock lock = new ReentrantLock();
 *    lock.lock();
 *    try {
 *        // sezione critica
 *    } finally {
 *        lock.unlock();  // SEMPRE nel finally!
 *    }
 *    ```
 *
 * 2. ReadWriteLock: ottimizza per letture frequenti
 *    - readLock(): multipli lettori possono accedere contemporaneamente
 *    - writeLock(): uno scrittore esclude tutti
 *
 * 3. StampedLock (Java 8+): ancora più ottimizzato (non in questo esercizio)
 *
 * REGOLA D'ORO:
 * Metti SEMPRE unlock() in un blocco finally!
 *
 * @author Studente
 */
public class Esercizio03_Lock {

    /**
     * ESERCIZIO 3A: ReentrantLock Base
     *
     * Riscrivi il contatore usando ReentrantLock invece di synchronized.
     */
    public static class ContatoreConLock {

        private int valore = 0;
        private final Lock lock = new ReentrantLock();

        /**
         * TODO: Implementa l'incremento usando ReentrantLock.
         * Ricorda: lock() e unlock() devono SEMPRE essere accoppiati!
         */
        public void incrementa() {
            // --- SCRIVI IL TUO CODICE QUI ---
            // Pattern: lock.lock(); try { ... } finally { lock.unlock(); }


            // --- FINE CODICE ---
        }

        /**
         * TODO: Implementa il decremento.
         */
        public void decrementa() {
            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        public int getValore() {
            lock.lock();
            try {
                return valore;
            } finally {
                lock.unlock();
            }
        }
    }


    /**
     * ESERCIZIO 3B: TryLock - Acquisizione Non Bloccante
     *
     * tryLock() ritorna immediatamente:
     * - true se il lock è stato acquisito
     * - false se il lock non è disponibile
     *
     * Utile per evitare di bloccarsi indefinitamente.
     */
    public static class RisorsaCondivisa {

        private final Lock lock = new ReentrantLock();
        private String stato = "libera";

        /**
         * TODO: Tenta di usare la risorsa.
         * Se la risorsa è occupata, ritorna false immediatamente.
         * Se disponibile, usala per 'durataMs' millisecondi e poi rilasciala.
         *
         * @param durataMs Durata dell'utilizzo
         * @return true se la risorsa è stata usata, false se era occupata
         */
        public boolean tentaUtilizzo(long durataMs) {
            // --- SCRIVI IL TUO CODICE QUI ---
            // 1. Usa tryLock() per tentare di acquisire il lock
            // 2. Se non riesci, ritorna false
            // 3. Se riesci:
            //    a. Imposta stato = "in uso da " + Thread.currentThread().getName()
            //    b. Simula lavoro con Thread.sleep(durataMs)
            //    c. Imposta stato = "libera"
            //    d. Rilascia il lock nel finally
            //    e. Ritorna true

            return false;  // Sostituisci
            // --- FINE CODICE ---
        }

        /**
         * TODO: Tenta di usare la risorsa con timeout.
         *
         * @param durataMs Durata dell'utilizzo
         * @param timeoutMs Tempo massimo di attesa per il lock
         * @return true se la risorsa è stata usata
         */
        public boolean tentaUtilizzoConTimeout(long durataMs, long timeoutMs)
                throws InterruptedException {
            // --- SCRIVI IL TUO CODICE QUI ---
            // Usa tryLock(timeout, TimeUnit)

            return false;  // Sostituisci
            // --- FINE CODICE ---
        }

        public String getStato() {
            return stato;
        }
    }


    /**
     * ESERCIZIO 3C: ReadWriteLock
     *
     * Scenario: una cache che viene letta frequentemente ma aggiornata raramente.
     * Con synchronized, anche le letture si escludono a vicenda.
     * Con ReadWriteLock, multiple letture possono avvenire in parallelo!
     */
    public static class CacheConReadWriteLock {

        private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
        private final Lock readLock = rwLock.readLock();
        private final Lock writeLock = rwLock.writeLock();

        private String[] dati = new String[100];
        private int size = 0;

        /**
         * TODO: Implementa la lettura usando readLock.
         * Multiple letture possono avvenire contemporaneamente.
         *
         * @param index Indice da leggere
         * @return Valore all'indice, o null se fuori bounds
         */
        public String leggi(int index) {
            // --- SCRIVI IL TUO CODICE QUI ---
            // Usa readLock.lock() e readLock.unlock()

            return null;  // Sostituisci
            // --- FINE CODICE ---
        }

        /**
         * TODO: Implementa la scrittura usando writeLock.
         * La scrittura esclude sia altre scritture che letture.
         *
         * @param valore Valore da aggiungere
         */
        public void aggiungi(String valore) {
            // --- SCRIVI IL TUO CODICE QUI ---
            // Usa writeLock.lock() e writeLock.unlock()


            // --- FINE CODICE ---
        }

        /**
         * TODO: Implementa size() in modo thread-safe.
         * Hint: è una lettura!
         */
        public int size() {
            // --- SCRIVI IL TUO CODICE QUI ---

            return 0;  // Sostituisci
            // --- FINE CODICE ---
        }

        /**
         * Simula una lettura lenta per testare la concorrenza.
         */
        public String leggiLento(int index) throws InterruptedException {
            readLock.lock();
            try {
                Thread.sleep(100);  // Simula lettura lenta
                if (index >= 0 && index < size) {
                    return dati[index];
                }
                return null;
            } finally {
                readLock.unlock();
            }
        }
    }


    /**
     * ESERCIZIO 3D: Condition Variables
     *
     * Le Condition sostituiscono wait()/notify() quando si usano Lock.
     * Offrono più flessibilità: un Lock può avere multiple Condition.
     *
     * Implementa un buffer limitato (produttore-consumatore) usando
     * Lock e Condition.
     */
    public static class BufferLimitato<T> {

        private final Object[] buffer;
        private int count = 0;
        private int putIndex = 0;
        private int takeIndex = 0;

        private final Lock lock = new ReentrantLock();
        private final Condition nonPieno = lock.newCondition();
        private final Condition nonVuoto = lock.newCondition();

        public BufferLimitato(int capacita) {
            this.buffer = new Object[capacita];
        }

        /**
         * TODO: Inserisci un elemento nel buffer.
         * Se il buffer è pieno, aspetta che si liberi spazio.
         *
         * Usa: nonPieno.await() per aspettare
         *      nonVuoto.signal() per notificare i consumatori
         */
        @SuppressWarnings("unchecked")
        public void put(T elemento) throws InterruptedException {
            lock.lock();
            try {
                // TODO: Aspetta finché il buffer è pieno
                while (count == buffer.length) {
                    // --- SCRIVI IL TUO CODICE QUI ---
                    // Usa la condition appropriata per aspettare

                    // --- FINE CODICE ---
                }

                // Inserisci l'elemento
                buffer[putIndex] = elemento;
                putIndex = (putIndex + 1) % buffer.length;
                count++;

                // TODO: Segnala che il buffer non è più vuoto
                // --- SCRIVI IL TUO CODICE QUI ---


                // --- FINE CODICE ---

            } finally {
                lock.unlock();
            }
        }

        /**
         * TODO: Rimuovi e restituisci un elemento dal buffer.
         * Se il buffer è vuoto, aspetta che arrivi un elemento.
         */
        @SuppressWarnings("unchecked")
        public T take() throws InterruptedException {
            lock.lock();
            try {
                // TODO: Aspetta finché il buffer è vuoto
                while (count == 0) {
                    // --- SCRIVI IL TUO CODICE QUI ---


                    // --- FINE CODICE ---
                }

                // Rimuovi l'elemento
                T elemento = (T) buffer[takeIndex];
                buffer[takeIndex] = null;
                takeIndex = (takeIndex + 1) % buffer.length;
                count--;

                // TODO: Segnala che il buffer non è più pieno
                // --- SCRIVI IL TUO CODICE QUI ---


                // --- FINE CODICE ---

                return elemento;

            } finally {
                lock.unlock();
            }
        }

        public int size() {
            lock.lock();
            try {
                return count;
            } finally {
                lock.unlock();
            }
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Test Esercizio 3A: ReentrantLock ===");
        ContatoreConLock contatore = new ContatoreConLock();
        Thread[] threads = new Thread[10];

        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10000; j++) {
                    contatore.incrementa();
                }
            });
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        System.out.println("Valore: " + contatore.getValore() + " (atteso: 100000)");

        System.out.println("\n=== Test Esercizio 3B: TryLock ===");
        RisorsaCondivisa risorsa = new RisorsaCondivisa();

        Thread t1 = new Thread(() -> {
            System.out.println("Thread 1: tento di usare la risorsa");
            boolean successo = risorsa.tentaUtilizzo(500);
            System.out.println("Thread 1: " + (successo ? "usata!" : "era occupata"));
        }, "Thread-1");

        Thread t2 = new Thread(() -> {
            System.out.println("Thread 2: tento di usare la risorsa");
            boolean successo = risorsa.tentaUtilizzo(500);
            System.out.println("Thread 2: " + (successo ? "usata!" : "era occupata"));
        }, "Thread-2");

        t1.start();
        Thread.sleep(100);  // Dai un vantaggio a t1
        t2.start();

        t1.join();
        t2.join();

        System.out.println("\n=== Test Esercizio 3C: ReadWriteLock ===");
        CacheConReadWriteLock cache = new CacheConReadWriteLock();

        // Aggiungi dati
        for (int i = 0; i < 10; i++) {
            cache.aggiungi("Elemento-" + i);
        }

        // Test letture parallele
        long start = System.currentTimeMillis();

        Thread[] lettori = new Thread[5];
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            lettori[i] = new Thread(() -> {
                try {
                    String val = cache.leggiLento(idx);
                    System.out.println("[" + Thread.currentThread().getName() +
                            "] Letto: " + val);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Lettore-" + i);
        }

        for (Thread t : lettori) t.start();
        for (Thread t : lettori) t.join();

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("Tempo per 5 letture parallele: " + elapsed + "ms");
        System.out.println("(Con synchronized sarebbero ~500ms, con RWLock ~100ms)");

        System.out.println("\n=== Test Esercizio 3D: Buffer con Condition ===");
        BufferLimitato<String> buffer = new BufferLimitato<>(3);

        Thread produttore = new Thread(() -> {
            try {
                for (int i = 0; i < 10; i++) {
                    String msg = "Messaggio-" + i;
                    System.out.println("[Produttore] Inserisco: " + msg);
                    buffer.put(msg);
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Produttore");

        Thread consumatore = new Thread(() -> {
            try {
                for (int i = 0; i < 10; i++) {
                    String msg = buffer.take();
                    System.out.println("[Consumatore] Estratto: " + msg);
                    Thread.sleep(200);  // Consumatore più lento
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Consumatore");

        produttore.start();
        consumatore.start();
        produttore.join();
        consumatore.join();

        System.out.println("\n=== Tutti i test completati ===");
    }
}
