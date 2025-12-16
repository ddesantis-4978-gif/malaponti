package it.itis.concurrency.modulo02_sincronizzazione;

/**
 * ============================================================================
 * MODULO 2 - ESERCIZIO 2: La Parola Chiave synchronized
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Esercizio01_RaceCondition                            │
 * │ • Conoscere: cosa sono le race condition e perché sono pericolose       │
 * │ • Conoscere: Thread Basics (start, join, sleep)                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  METODO 1: Da terminale                                                   ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  javac -d target src/main/java/it/itis/concurrency/modulo02_sincronizzazione/Esercizio02_Synchronized.java
 * ║  java -cp target it.itis.concurrency.modulo02_sincronizzazione.Esercizio02_Synchronized
 * ║                                                                           ║
 * ║  METODO 2: Con Maven                                                      ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo02_sincronizzazione.Esercizio02_Synchronized"
 * ║                                                                           ║
 * ║  METODO 3: Da IDE - Clicca ▶ accanto al metodo main                      ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  STEP 1: Leggi la teoria sui 3 modi di usare synchronized                 ║
 * ║                                                                           ║
 * ║  STEP 2: Completa ContatoreSicuro (2A)                                    ║
 * ║          → Aggiungi 'synchronized' al metodo incrementa()                ║
 * ║                                                                           ║
 * ║  STEP 3: Completa ContoBancarioSicuro (2B)                                ║
 * ║          → Sincronizza prelievo e deposito                               ║
 * ║          → Usa synchronized(this) o metodi synchronized                  ║
 * ║                                                                           ║
 * ║  STEP 4: Analizza MonitorDiversi (2C)                                     ║
 * ║          → Capisci quando i thread si bloccano a vicenda                 ║
 * ║                                                                           ║
 * ║  STEP 5: Esegui e verifica che ora i valori sono SEMPRE corretti         ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  ✓ Esercizio 2A CORRETTO se:                                              ║
 * ║    - Valore ottenuto = 20000 SEMPRE (non più variabile!)                 ║
 * ║    - "Test PASSATO!"                                                      ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 2B CORRETTO se:                                              ║
 * ║    - Saldo finale = 1000.0 SEMPRE                                        ║
 * ║    - Mai negativo                                                         ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 2C: Osserva come thread su monitor diversi sono paralleli   ║
 * ║    mentre thread sullo stesso monitor si aspettano                       ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 2A: Contatore Sicuro ===                             │
 * │ Valore atteso: 20000                                                    │
 * │ Valore ottenuto: 20000  <-- SEMPRE corretto ora!                        │
 * │ Test PASSATO!                                                           │
 * │                                                                         │
 * │ === Test Esercizio 2B: Conto Bancario Sicuro ===                        │
 * │ Saldo iniziale: 1000.0                                                  │
 * │ Saldo finale: 1000.0  <-- MAI negativo, operazioni atomiche            │
 * │ Test PASSATO!                                                           │
 * │                                                                         │
 * │ === Test Esercizio 2C: Monitor Diversi ===                              │
 * │ Thread 1 su monitor A - Thread 2 su monitor B: PARALLELI               │
 * │ Thread 3 su monitor A: ASPETTA Thread 1                                 │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Imparare a usare synchronized per prevenire race condition.
 *
 * TEORIA:
 * 'synchronized' garantisce mutua esclusione: solo un thread alla volta
 * può eseguire codice synchronized sullo stesso oggetto monitor.
 *
 * TRE MODI DI USARE SYNCHRONIZED:
 *
 * 1. METODO DI ISTANZA synchronized:
 *    ```java
 *    public synchronized void metodo() {
 *        // Monitor: this (l'istanza corrente)
 *    }
 *    ```
 *
 * 2. METODO STATICO synchronized:
 *    ```java
 *    public static synchronized void metodo() {
 *        // Monitor: NomeClasse.class
 *    }
 *    ```
 *
 * 3. BLOCCO synchronized:
 *    ```java
 *    synchronized (oggetto) {
 *        // Monitor: oggetto specificato
 *    }
 *    ```
 *
 * TERMINOLOGIA:
 * - MONITOR: L'oggetto usato come "lock"
 * - SEZIONE CRITICA: Il codice protetto da synchronized
 * - MUTUA ESCLUSIONE: Solo un thread alla volta può entrare
 *
 * REGOLE:
 * 1. Un thread deve acquisire il monitor per entrare nella sezione critica
 * 2. Se il monitor è già occupato, il thread si blocca (stato BLOCKED)
 * 3. Quando il thread esce, rilascia il monitor
 * 4. Lo stesso thread può riacquisire lo stesso monitor (reentrant)
 *
 * @author Studente
 */
public class Esercizio02_Synchronized {

    /**
     * ESERCIZIO 2A: Contatore Thread-Safe
     *
     * Correggi il contatore dell'esercizio precedente usando synchronized.
     */
    public static class ContatoreSicuro {

        private int valore = 0;

        /**
         * TODO: Rendi questo metodo thread-safe usando synchronized.
         * Opzione 1: aggiungi 'synchronized' alla firma del metodo
         * Opzione 2: usa un blocco synchronized(this) interno
         */
        public void incrementa() {
            // --- MODIFICA QUESTO METODO ---
            valore++;
            // --- FINE MODIFICA ---
        }

        /**
         * TODO: Rendi anche questo metodo thread-safe.
         */
        public void decrementa() {
            // --- MODIFICA QUESTO METODO ---
            valore--;
            // --- FINE MODIFICA ---
        }

        /**
         * TODO: Anche getValore deve essere synchronized?
         * Rifletti: cosa succede se lo lasci non-synchronized?
         */
        public int getValore() {
            return valore;
        }

        /** Test del contatore sicuro */
        public static int testContatoreSicuro(int numThread, int incrementiPerThread)
                throws InterruptedException {

            ContatoreSicuro contatore = new ContatoreSicuro();
            Thread[] threads = new Thread[numThread];

            for (int i = 0; i < numThread; i++) {
                threads[i] = new Thread(() -> {
                    for (int j = 0; j < incrementiPerThread; j++) {
                        contatore.incrementa();
                    }
                }, "Worker-" + i);
            }

            for (Thread t : threads) t.start();
            for (Thread t : threads) t.join();

            return contatore.getValore();
        }
    }


    /**
     * ESERCIZIO 2B: Conto Corrente Thread-Safe
     *
     * Implementa un conto corrente che gestisce correttamente
     * depositi, prelievi e trasferimenti concorrenti.
     */
    public static class ContoCorrenteSicuro {

        private double saldo;
        private final String titolare;

        public ContoCorrenteSicuro(String titolare, double saldoIniziale) {
            this.titolare = titolare;
            this.saldo = saldoIniziale;
        }

        /**
         * TODO: Implementa un deposito thread-safe.
         *
         * @param importo Importo da depositare (deve essere positivo)
         * @return true se il deposito è avvenuto, false se importo non valido
         */
        public boolean deposita(double importo) {
            // --- SCRIVI IL TUO CODICE QUI ---
            // 1. Valida l'importo (deve essere > 0)
            // 2. Usa synchronized per proteggere la modifica del saldo
            // 3. Aggiorna il saldo

            return false;  // Sostituisci con l'implementazione corretta
            // --- FINE CODICE ---
        }

        /**
         * TODO: Implementa un prelievo thread-safe.
         *
         * @param importo Importo da prelevare
         * @return true se il prelievo è avvenuto, false se saldo insufficiente
         */
        public boolean preleva(double importo) {
            // --- SCRIVI IL TUO CODICE QUI ---
            // 1. Valida l'importo
            // 2. Usa synchronized per proteggere check-then-act
            // 3. Verifica che il saldo sia sufficiente
            // 4. Aggiorna il saldo

            return false;  // Sostituisci con l'implementazione corretta
            // --- FINE CODICE ---
        }

        /**
         * TODO: Implementa un trasferimento thread-safe.
         *
         * ATTENZIONE: Devi acquisire il lock su ENTRAMBI i conti!
         * Ma attenzione all'ordine: può causare deadlock!
         *
         * SOLUZIONE: Acquisisci sempre i lock nello stesso ordine
         * (es: per hashCode o per ordine di creazione)
         *
         * @param destinazione Conto di destinazione
         * @param importo Importo da trasferire
         * @return true se il trasferimento è avvenuto
         */
        public boolean trasferisciA(ContoCorrenteSicuro destinazione, double importo) {
            // --- SCRIVI IL TUO CODICE QUI ---
            // HINT: Per evitare deadlock, ordina i lock in modo consistente
            // Puoi usare System.identityHashCode() per determinare l'ordine

            // Determina l'ordine dei lock
            Object primoLock = System.identityHashCode(this) < System.identityHashCode(destinazione)
                    ? this : destinazione;
            Object secondoLock = primoLock == this ? destinazione : this;

            // TODO: Acquisisci i lock nell'ordine corretto e fai il trasferimento

            return false;  // Sostituisci con l'implementazione corretta
            // --- FINE CODICE ---
        }

        public synchronized double getSaldo() {
            return saldo;
        }

        public String getTitolare() {
            return titolare;
        }
    }


    /**
     * ESERCIZIO 2C: Monitor Multipli
     *
     * A volte serve usare lock diversi per dati indipendenti,
     * per aumentare la parallelizzazione.
     */
    public static class StatisticheParallele {

        // Due contatori indipendenti
        private int contatoreA = 0;
        private int contatoreB = 0;

        // Lock dedicati per ogni contatore
        private final Object lockA = new Object();
        private final Object lockB = new Object();

        /**
         * TODO: Incrementa contatoreA in modo thread-safe.
         * Usa lockA come monitor.
         */
        public void incrementaA() {
            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        /**
         * TODO: Incrementa contatoreB in modo thread-safe.
         * Usa lockB come monitor.
         */
        public void incrementaB() {
            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        /**
         * TODO: Incrementa entrambi atomicamente.
         * Devi acquisire ENTRAMBI i lock.
         */
        public void incrementaEntrambi() {
            // --- SCRIVI IL TUO CODICE QUI ---
            // Usa synchronized annidati


            // --- FINE CODICE ---
        }

        /**
         * TODO: Restituisci la somma in modo thread-safe.
         */
        public int getSomma() {
            // --- SCRIVI IL TUO CODICE QUI ---

            return 0;  // Sostituisci
            // --- FINE CODICE ---
        }

        public int getContatoreA() {
            synchronized (lockA) {
                return contatoreA;
            }
        }

        public int getContatoreB() {
            synchronized (lockB) {
                return contatoreB;
            }
        }
    }


    /**
     * ESERCIZIO 2D: Analisi di Codice Synchronized
     *
     * Analizza i seguenti metodi e rispondi alle domande nei commenti.
     */
    public static class AnalisiSynchronized {

        private int x = 0;
        private int y = 0;

        /**
         * DOMANDA 1: Questo codice è thread-safe?
         * Se un thread chiama metodoA() e un altro metodoB() contemporaneamente,
         * cosa può succedere?
         *
         * TODO: Scrivi la tua analisi:
         */
        public synchronized void metodoA() {
            x++;
            y++;
        }

        public synchronized void metodoB() {
            if (x != y) {
                System.out.println("x != y : x=" + x + ", y=" + y);
            }
        }

        /**
         * DOMANDA 2: Cosa c'è di sbagliato in questo pattern?
         *
         * TODO: Scrivi la tua analisi:
         */
        public void metodoProblematico() {
            synchronized (this) {
                x++;
            }
            // Codice non sincronizzato qui
            y++;  // PROBLEMA?
        }

        /**
         * DOMANDA 3: Questo crea un deadlock? Perché sì/no?
         *
         * TODO: Scrivi la tua analisi:
         */
        public synchronized void metodoReentrant() {
            System.out.println("Prima chiamata");
            metodoReentrantHelper();  // Chiama altro metodo synchronized
        }

        private synchronized void metodoReentrantHelper() {
            System.out.println("Chiamata helper");
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Test Esercizio 2A: Contatore Sicuro ===");
        System.out.println("Eseguendo 10 thread, 100000 incrementi ciascuno...\n");

        int atteso = 10 * 100000;
        for (int test = 1; test <= 3; test++) {
            int risultato = ContatoreSicuro.testContatoreSicuro(10, 100000);
            String status = risultato == atteso ? "OK" : "ERRORE";
            System.out.println("Test " + test + ": " + risultato + " / " + atteso + " - " + status);
        }

        System.out.println("\n=== Test Esercizio 2B: Conto Corrente Sicuro ===");
        ContoCorrenteSicuro contoA = new ContoCorrenteSicuro("Alice", 1000);
        ContoCorrenteSicuro contoB = new ContoCorrenteSicuro("Bob", 1000);

        Thread[] threads = new Thread[10];
        for (int i = 0; i < 5; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    contoA.trasferisciA(contoB, 10);
                }
            }, "A->B-" + i);

            threads[i + 5] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    contoB.trasferisciA(contoA, 10);
                }
            }, "B->A-" + i);
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        double saldoTotale = contoA.getSaldo() + contoB.getSaldo();
        System.out.println("Saldo A: " + contoA.getSaldo());
        System.out.println("Saldo B: " + contoB.getSaldo());
        System.out.println("Saldo Totale: " + saldoTotale + " (atteso: 2000)");
        System.out.println("Invariante rispettato: " + (saldoTotale == 2000));

        System.out.println("\n=== Test Esercizio 2C: Statistiche Parallele ===");
        StatisticheParallele stats = new StatisticheParallele();

        Thread incrementerA = new Thread(() -> {
            for (int i = 0; i < 100000; i++) stats.incrementaA();
        }, "IncrementerA");

        Thread incrementerB = new Thread(() -> {
            for (int i = 0; i < 100000; i++) stats.incrementaB();
        }, "IncrementerB");

        long start = System.currentTimeMillis();
        incrementerA.start();
        incrementerB.start();
        incrementerA.join();
        incrementerB.join();
        long end = System.currentTimeMillis();

        System.out.println("Contatore A: " + stats.getContatoreA());
        System.out.println("Contatore B: " + stats.getContatoreB());
        System.out.println("Tempo: " + (end - start) + "ms");
        System.out.println("(Con lock separati, i due contatori si aggiornano in parallelo!)");

        System.out.println("\n=== Test Esercizio 2D: Analisi Reentrant ===");
        AnalisiSynchronized analisi = new AnalisiSynchronized();
        analisi.metodoReentrant();
        System.out.println("Nessun deadlock! synchronized è reentrant.");

        System.out.println("\n=== Tutti i test completati ===");
    }
}
