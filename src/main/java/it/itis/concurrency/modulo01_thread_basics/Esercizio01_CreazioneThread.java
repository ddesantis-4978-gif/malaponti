package it.itis.concurrency.modulo01_thread_basics;

/**
 * ============================================================================
 * MODULO 1 - ESERCIZIO 1: Creazione di Thread
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Conoscenza base di Java (classi, ereditarietà, metodi)                │
 * │ • Nessun esercizio precedente richiesto (questo è il primo!)            │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Comprendere come creare thread in Java estendendo la classe Thread.
 *
 * TEORIA:
 * In Java, un thread è la più piccola unità di esecuzione. Esistono due modi
 * principali per creare un thread:
 * 1. Estendere la classe Thread (questo esercizio)
 * 2. Implementare l'interfaccia Runnable (prossimo esercizio)
 *
 * Quando estendiamo Thread, dobbiamo:
 * - Sovrascrivere il metodo run() con il codice da eseguire
 * - Chiamare start() per avviare il thread (NON run() direttamente!)
 *
 * IMPORTANTE:
 * - start() crea un nuovo thread e poi chiama run()
 * - Chiamare run() direttamente NON crea un nuovo thread!
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 1A: ContatoreThread ===                              │
 * │ [ContatoreTh] Conteggio: 1                                              │
 * │ [ContatoreTh] Conteggio: 2                                              │
 * │ [ContatoreTh] Conteggio: 3                                              │
 * │ [ContatoreTh] Conteggio: 4                                              │
 * │ [ContatoreTh] Conteggio: 5                                              │
 * │ [ContatoreTh] Completato!                                               │
 * │ Conteggio finale: 5                                                     │
 * │                                                                         │
 * │ === Test Esercizio 1B: CalcolatoreThread ===                            │
 * │ Somma 1-100: 5050                                                       │
 * │ Atteso: 5050                                                            │
 * │                                                                         │
 * │ === Test Esercizio 1C: IdentificatoreThread ===                         │
 * │ [Alfa-21] Esecuzione #1                                                 │
 * │ [Beta-22] Esecuzione #1                                                 │
 * │ [Alfa-21] Esecuzione #2                                                 │
 * │ [Beta-22] Esecuzione #2                                                 │
 * │ ... (ordine può variare - i thread sono concorrenti!)                   │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * CONSEGNA:
 * Completa le classi TODO per creare thread che eseguono operazioni specifiche.
 *
 * @author Studente
 */
public class Esercizio01_CreazioneThread {

    /**
     * ESERCIZIO 1A: Thread Contatore
     *
     * Crea un thread che conta da 1 a N, stampando ogni numero.
     * Tra un numero e l'altro, il thread deve "dormire" per un tempo specificato.
     *
     * Esempio output per n=5, delayMs=100:
     * [ContatoreTh] Conteggio: 1
     * [ContatoreTh] Conteggio: 2
     * ...
     * [ContatoreTh] Conteggio: 5
     * [ContatoreTh] Completato!
     */
    public static class ContatoreThread extends Thread {

        private final int maxConteggio;
        private final long delayMs;
        private int conteggioAttuale = 0;

        public ContatoreThread(int maxConteggio, long delayMs) {
            super("ContatoreTh");  // Assegna un nome al thread
            this.maxConteggio = maxConteggio;
            this.delayMs = delayMs;
        }

        @Override
        public void run() {
            // TODO: Implementa il ciclo di conteggio
            // 1. Usa un ciclo for da 1 a maxConteggio
            // 2. Per ogni iterazione:
            //    a. Stampa il numero corrente usando stampaConteggio()
            //    b. Aggiorna conteggioAttuale
            //    c. Usa Thread.sleep(delayMs) per attendere
            //       (gestisci InterruptedException con try-catch)
            // 3. Alla fine stampa "Completato!" usando stampaMessaggio()

            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        /** Restituisce l'ultimo valore contato (per testing) */
        public int getConteggioAttuale() {
            return conteggioAttuale;
        }

        /** Helper per stampare messaggi formattati */
        protected void stampaConteggio(int n) {
            System.out.println("[" + getName() + "] Conteggio: " + n);
        }

        protected void stampaMessaggio(String msg) {
            System.out.println("[" + getName() + "] " + msg);
        }
    }


    /**
     * ESERCIZIO 1B: Thread Calcolatore
     *
     * Crea un thread che calcola la somma dei numeri da 1 a N.
     * Il risultato deve essere memorizzato e recuperabile dopo l'esecuzione.
     *
     * Formula: somma = 1 + 2 + 3 + ... + n = n * (n + 1) / 2
     * Ma qui vogliamo calcolarla iterativamente per simulare lavoro.
     */
    public static class CalcolatoreThread extends Thread {

        private final int n;
        private long risultato = 0;
        private boolean completato = false;

        public CalcolatoreThread(int n) {
            super("CalcolatoreTh");
            this.n = n;
        }

        @Override
        public void run() {
            // TODO: Implementa il calcolo della somma
            // 1. Inizializza una variabile somma a 0
            // 2. Usa un ciclo per sommare tutti i numeri da 1 a n
            // 3. Assegna il risultato alla variabile 'risultato'
            // 4. Imposta 'completato' a true

            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }

        /** Restituisce il risultato del calcolo */
        public long getRisultato() {
            return risultato;
        }

        /** Indica se il calcolo è stato completato */
        public boolean isCompletato() {
            return completato;
        }
    }


    /**
     * ESERCIZIO 1C: Thread con Nome Personalizzato
     *
     * Crea un thread che stampa il proprio nome e ID multiple volte.
     * Questo esercizio mostra come ogni thread ha un identificatore unico.
     */
    public static class IdentificatoreThread extends Thread {

        private final int ripetizioni;

        public IdentificatoreThread(String nome, int ripetizioni) {
            // TODO: Chiama il costruttore della superclasse per impostare il nome
            // Hint: usa super(nome)

            // --- SCRIVI IL TUO CODICE QUI ---
            super(nome);  // Esempio già fornito
            // --- FINE CODICE ---

            this.ripetizioni = ripetizioni;
        }

        @Override
        public void run() {
            // TODO: Stampa nome e ID del thread per 'ripetizioni' volte
            // 1. Usa getName() per ottenere il nome del thread
            // 2. Usa getId() per ottenere l'ID numerico del thread
            // 3. Formato: "[NomeThread-ID] Esecuzione #X"

            // --- SCRIVI IL TUO CODICE QUI ---


            // --- FINE CODICE ---
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Test Esercizio 1A: ContatoreThread ===");
        ContatoreThread contatore = new ContatoreThread(5, 200);
        contatore.start();
        contatore.join();  // Aspetta che il thread finisca
        System.out.println("Conteggio finale: " + contatore.getConteggioAttuale());

        System.out.println("\n=== Test Esercizio 1B: CalcolatoreThread ===");
        CalcolatoreThread calcolatore = new CalcolatoreThread(100);
        calcolatore.start();
        calcolatore.join();
        System.out.println("Somma 1-100: " + calcolatore.getRisultato());
        System.out.println("Atteso: " + (100 * 101 / 2));

        System.out.println("\n=== Test Esercizio 1C: IdentificatoreThread ===");
        IdentificatoreThread t1 = new IdentificatoreThread("Alfa", 3);
        IdentificatoreThread t2 = new IdentificatoreThread("Beta", 3);
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("\n=== Tutti i test completati ===");
    }
}
