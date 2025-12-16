package it.itis.concurrency.modulo01_thread_basics;

/**
 * ============================================================================
 * MODULO 1 - ESERCIZIO 2: Interfaccia Runnable
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Esercizio01_CreazioneThread                          │
 * │ • Conoscere: come creare e avviare un Thread                            │
 * │ • Conoscere: interfacce Java e lambda expressions                       │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  METODO 1: Da terminale (nella cartella del progetto)                     ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  1. Compila:                                                              ║
 * ║     javac -d target src/main/java/it/itis/concurrency/modulo01_thread_basics/Esercizio02_Runnable.java
 * ║                                                                           ║
 * ║  2. Esegui:                                                               ║
 * ║     java -cp target it.itis.concurrency.modulo01_thread_basics.Esercizio02_Runnable
 * ║                                                                           ║
 * ║  METODO 2: Con Maven                                                      ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo01_thread_basics.Esercizio02_Runnable"
 * ║                                                                           ║
 * ║  METODO 3: Da IDE (IntelliJ, Eclipse, VS Code)                            ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  Clicca sulla freccia verde ▶ accanto al metodo main                     ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  STEP 1: Leggi la teoria su Runnable vs Thread                            ║
 * ║                                                                           ║
 * ║  STEP 2: Completa gli esercizi 2A, 2B, 2C nei blocchi TODO                ║
 * ║                                                                           ║
 * ║  STEP 3: L'esercizio 2D è già completo - osserva la race condition!       ║
 * ║                                                                           ║
 * ║  STEP 4: Esegui il main e confronta con OUTPUT ATTESO                     ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  ✓ Esercizio 2A CORRETTO se:                                              ║
 * ║    - Stampa "[Stampatore-1] #1: Hello World" (3 volte)                    ║
 * ║    - getEsecuzioniCompletate() restituisce 3                              ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 2B CORRETTO se:                                              ║
 * ║    - getMassimo() restituisce 9                                           ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 2C CORRETTO se:                                              ║
 * ║    - creaSalutatore stampa "Ciao, Mario!" 3 volte                         ║
 * ║    - creaCountdown stampa "5... 4... 3... 2... 1... 0... Via!"            ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 2D: Il contatore finale NON sarà 20000 - è normale!          ║
 * ║    Questo dimostra la race condition (la risolverai nel Modulo 2)         ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Comprendere come creare thread implementando l'interfaccia Runnable.
 *
 * TEORIA:
 * Implementare Runnable è preferibile a estendere Thread perché:
 * 1. Java non supporta ereditarietà multipla - se estendi Thread non puoi
 *    estendere altre classi
 * 2. Separa il "cosa fare" (Runnable) dal "come eseguirlo" (Thread)
 * 3. Lo stesso Runnable può essere eseguito da diversi executor
 * 4. Più flessibile e riusabile
 *
 * PATTERN:
 * ```java
 * Runnable task = new MioRunnable();
 * Thread thread = new Thread(task);
 * thread.start();
 * ```
 *
 * Oppure con lambda (Java 8+):
 * ```java
 * Thread thread = new Thread(() -> {
 *     // codice da eseguire
 * });
 * ```
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 2A: StampatoreRunnable ===                           │
 * │ [Stampatore-1] #1: Hello World                                          │
 * │ [Stampatore-1] #2: Hello World                                          │
 * │ [Stampatore-1] #3: Hello World                                          │
 * │ Esecuzioni completate: 3                                                │
 * │                                                                         │
 * │ === Test Esercizio 2B: TrovaMaxRunnable ===                             │
 * │ Massimo trovato: 9 (atteso: 9)                                          │
 * │                                                                         │
 * │ === Test Esercizio 2C: RunnableFactory ===                              │
 * │ [Salutatore] Ciao, Mario!                                               │
 * │ [Salutatore] Ciao, Mario!                                               │
 * │ [Salutatore] Ciao, Mario!                                               │
 * │                                                                         │
 * │ --- Countdown ---                                                       │
 * │ [Countdown] 5...                                                        │
 * │ [Countdown] 4...                                                        │
 * │ [Countdown] 3...                                                        │
 * │ [Countdown] 2...                                                        │
 * │ [Countdown] 1...                                                        │
 * │ [Countdown] 0... Via!                                                   │
 * │                                                                         │
 * │ === Test Esercizio 2D: Race Condition Demo ===                          │
 * │ Contatore finale: 17834  (valore casuale, quasi mai 20000!)             │
 * │ Valore atteso (2 thread x 10000): 20000                                 │
 * │ NOTA: Se i valori non corrispondono, hai osservato una race condition!  │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * CONSEGNA:
 * Implementa i Runnable richiesti e comprendi la differenza con Thread.
 *
 * @author Studente
 */
public class Esercizio02_Runnable {

    /**
     * ESERCIZIO 2A: Runnable Stampatore
     *
     * Crea un Runnable che stampa un messaggio N volte con un delay.
     * Questo è l'equivalente Runnable del ContatoreThread.
     */
    public static class StampatoreRunnable implements Runnable {

        private final String messaggio;
        private final int ripetizioni;
        private final long delayMs;
        private int esecuzioniCompletate = 0;

        public StampatoreRunnable(String messaggio, int ripetizioni, long delayMs) {
            this.messaggio = messaggio;
            this.ripetizioni = ripetizioni;
            this.delayMs = delayMs;
        }

        @Override
        public void run() {
            // TODO: Implementa la stampa ripetuta
            // 1. Cicla per 'ripetizioni' volte
            // 2. Stampa: "[ThreadName] #X: messaggio"
            //    Usa Thread.currentThread().getName() per ottenere il nome
            // 3. Incrementa esecuzioniCompletate
            // 4. Usa Thread.sleep(delayMs) tra le stampe

            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        public int getEsecuzioniCompletate() {
            return esecuzioniCompletate;
        }
    }


    /**
     * ESERCIZIO 2B: Runnable con Risultato
     *
     * Problema: Runnable.run() non può restituire un valore!
     * Soluzione: Memorizza il risultato in una variabile di istanza.
     *
     * Crea un Runnable che trova il numero massimo in un array.
     */
    public static class TrovaMaxRunnable implements Runnable {

        private final int[] numeri;
        private int massimo = Integer.MIN_VALUE;
        private boolean completato = false;

        public TrovaMaxRunnable(int[] numeri) {
            this.numeri = numeri;
        }

        @Override
        public void run() {
            // TODO: Trova il valore massimo nell'array
            // 1. Se l'array è null o vuoto, termina subito
            // 2. Altrimenti, trova il massimo
            // 3. Imposta 'completato' a true

            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        public int getMassimo() {
            return massimo;
        }

        public boolean isCompletato() {
            return completato;
        }
    }


    /**
     * ESERCIZIO 2C: Factory di Runnable con Lambda
     *
     * Crea metodi factory che restituiscono Runnable usando lambda expressions.
     * Questo mostra la potenza della sintassi moderna di Java.
     */
    public static class RunnableFactory {

        /**
         * Crea un Runnable che stampa "Ciao, {nome}!" N volte.
         *
         * @param nome Il nome da salutare
         * @param volte Numero di saluti
         * @return Runnable configurato
         */
        public static Runnable creaSalutatore(String nome, int volte) {
            // TODO: Restituisci un Runnable usando una lambda
            // La lambda deve stampare "Ciao, {nome}!" per 'volte' volte
            // Formato: "[Thread-X] Ciao, Mario!"

            // --- SCRIVI IL TUO CODICE QUI ---
            return () -> {
                // Implementa qui
            };
            // --- FINE CODICE ---
        }

        /**
         * Crea un Runnable che esegue un countdown da N a 0.
         *
         * @param da Numero di partenza
         * @param delayMs Millisecondi tra ogni numero
         * @return Runnable configurato
         */
        public static Runnable creaCountdown(int da, long delayMs) {
            // TODO: Restituisci un Runnable che fa il countdown
            // Stampa: "3... 2... 1... 0... Via!"

            // --- SCRIVI IL TUO CODICE QUI ---
            return () -> {
                // Implementa qui
            };
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 2D: Runnable Condiviso
     *
     * ATTENZIONE: Questo esercizio mostra un problema!
     * Quando più thread condividono lo stesso Runnable, possono verificarsi
     * race condition. Osserva cosa succede e rifletti.
     */
    public static class ContatoreCOndivisoRunnable implements Runnable {

        private int contatore = 0;
        private final int incrementi;

        public ContatoreCOndivisoRunnable(int incrementi) {
            this.incrementi = incrementi;
        }

        @Override
        public void run() {
            // NOTA: Questo codice ha una race condition intenzionale!
            // Verrà analizzata nel Modulo 2 sulla sincronizzazione.
            for (int i = 0; i < incrementi; i++) {
                contatore++;  // PROBLEMA: non è atomico!
            }
        }

        public int getContatore() {
            return contatore;
        }

        public int getValoreAtteso() {
            return incrementi;  // Per singolo thread
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Test Esercizio 2A: StampatoreRunnable ===");
        StampatoreRunnable stampatore = new StampatoreRunnable("Hello World", 3, 100);
        Thread t1 = new Thread(stampatore, "Stampatore-1");
        t1.start();
        t1.join();
        System.out.println("Esecuzioni completate: " + stampatore.getEsecuzioniCompletate());

        System.out.println("\n=== Test Esercizio 2B: TrovaMaxRunnable ===");
        int[] numeri = {3, 7, 2, 9, 1, 8, 4, 6, 5};
        TrovaMaxRunnable trovaMax = new TrovaMaxRunnable(numeri);
        Thread t2 = new Thread(trovaMax, "TrovaMax");
        t2.start();
        t2.join();
        System.out.println("Massimo trovato: " + trovaMax.getMassimo() + " (atteso: 9)");

        System.out.println("\n=== Test Esercizio 2C: RunnableFactory ===");
        Thread t3 = new Thread(RunnableFactory.creaSalutatore("Mario", 3), "Salutatore");
        t3.start();
        t3.join();

        System.out.println("\n--- Countdown ---");
        Thread t4 = new Thread(RunnableFactory.creaCountdown(5, 500), "Countdown");
        t4.start();
        t4.join();

        System.out.println("\n=== Test Esercizio 2D: Race Condition Demo ===");
        ContatoreCOndivisoRunnable condiviso = new ContatoreCOndivisoRunnable(10000);
        Thread ta = new Thread(condiviso, "Thread-A");
        Thread tb = new Thread(condiviso, "Thread-B");
        ta.start();
        tb.start();
        ta.join();
        tb.join();
        System.out.println("Contatore finale: " + condiviso.getContatore());
        System.out.println("Valore atteso (2 thread x 10000): 20000");
        System.out.println("NOTA: Se i valori non corrispondono, hai osservato una race condition!");

        System.out.println("\n=== Tutti i test completati ===");
    }
}
