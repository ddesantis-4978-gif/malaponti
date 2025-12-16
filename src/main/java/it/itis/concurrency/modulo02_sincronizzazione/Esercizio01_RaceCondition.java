package it.itis.concurrency.modulo02_sincronizzazione;

/**
 * ============================================================================
 * MODULO 2 - ESERCIZIO 1: Race Condition
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: TUTTO il Modulo 1 (Thread Basics)                    │
 * │ • Conoscere: creazione thread, start(), join()                          │
 * │ • Questo è il primo esercizio del Modulo 2                              │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  METODO 1: Da terminale                                                   ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  javac -d target src/main/java/it/itis/concurrency/modulo02_sincronizzazione/Esercizio01_RaceCondition.java
 * ║  java -cp target it.itis.concurrency.modulo02_sincronizzazione.Esercizio01_RaceCondition
 * ║                                                                           ║
 * ║  METODO 2: Con Maven                                                      ║
 * ║  ─────────────────────────────────────────────────────────────────────    ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo02_sincronizzazione.Esercizio01_RaceCondition"
 * ║                                                                           ║
 * ║  METODO 3: Da IDE - Clicca ▶ accanto al metodo main                      ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  STEP 1: Leggi la teoria su cosa sono le Race Condition                   ║
 * ║                                                                           ║
 * ║  STEP 2: Esegui il main SENZA modificare nulla                            ║
 * ║          → Osserva che il risultato è diverso ad ogni esecuzione!        ║
 * ║          → Esegui 3-4 volte per vedere la variabilità                    ║
 * ║                                                                           ║
 * ║  STEP 3: Analizza PERCHÉ succede leggendo il codice                       ║
 * ║          → contatore++ non è un'operazione atomica!                      ║
 * ║                                                                           ║
 * ║  STEP 4: Completa gli esercizi 1B e 1C per vedere altre race condition    ║
 * ║                                                                           ║
 * ║  STEP 5: Nel prossimo esercizio imparerai a RISOLVERE questi problemi    ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║                                                                           ║
 * ║  ✓ Esercizio 1A: Il valore finale NON è 20000 - questa è la race!        ║
 * ║    → Varia ogni volta (es: 17423, 18901, 19234...)                       ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 1B: Vedi "Inizializzazioni multiple: true"                  ║
 * ║    → Il singleton viene inizializzato più volte (errore!)                ║
 * ║                                                                           ║
 * ║  ✓ Esercizio 1C: Il saldo può diventare NEGATIVO                          ║
 * ║    → Impossibile in un sistema corretto!                                 ║
 * ║                                                                           ║
 * ║  NOTA: Questi "errori" sono INTENZIONALI per mostrarti il problema       ║
 * ║                                                                           ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 1A: Race Condition su Contatore ===                  │
 * │ Valore atteso: 20000 (2 thread x 10000 incrementi)                      │
 * │ Valore ottenuto: 17423   <-- DIVERSO ogni volta! (race condition)       │
 * │ Differenza: 2577 incrementi persi!                                      │
 * │                                                                         │
 * │ === Test Esercizio 1B: Race Condition su Check-Then-Act ===             │
 * │ Inizializzazioni multiple rilevate: true                                │
 * │ (dovrebbe essere una sola!)                                             │
 * │                                                                         │
 * │ === Test Esercizio 1C: Race Condition su Read-Modify-Write ===          │
 * │ Saldo finale conto: -234.56  <-- NEGATIVO! Impossibile in teoria!       │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * │ NOTA: I valori variano ad ogni esecuzione - questo È il problema!       │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Comprendere cosa sono le race condition e perché sono pericolose.
 *
 * TEORIA:
 * Una RACE CONDITION si verifica quando:
 * 1. Due o più thread accedono a dati condivisi
 * 2. Almeno uno dei thread modifica i dati
 * 3. L'accesso non è sincronizzato
 *
 * Il risultato dipende dall'ordine di esecuzione (non deterministico).
 *
 * ESEMPIO CLASSICO - Incremento non atomico:
 * ```java
 * contatore++;  // Sembra una singola operazione, ma in realtà sono 3:
 * ```
 * 1. LEGGI il valore di contatore dalla memoria
 * 2. INCREMENTA il valore
 * 3. SCRIVI il nuovo valore in memoria
 *
 * Se due thread eseguono contemporaneamente:
 *
 * Thread A              Thread B              Valore contatore
 * --------              --------              ----------------
 *                                             0
 * leggi (0)
 *                       leggi (0)
 * incrementa (1)
 *                       incrementa (1)
 * scrivi (1)
 *                       scrivi (1)            1  (dovrebbe essere 2!)
 *
 * CONSEGUENZE:
 * - Dati corrotti
 * - Comportamento imprevedibile
 * - Bug difficili da riprodurre (Heisenbug)
 *
 * @author Studente
 */
public class Esercizio01_RaceCondition {

    /**
     * ESERCIZIO 1A: Osservare una Race Condition
     *
     * Questo codice ha una race condition INTENZIONALE.
     * Eseguilo più volte e osserva come il risultato cambia.
     */
    public static class ContatoreNonSicuro {

        private int valore = 0;

        /** Incrementa il contatore - NON THREAD-SAFE! */
        public void incrementa() {
            valore++;  // RACE CONDITION QUI!
        }

        /** Decrementa il contatore - NON THREAD-SAFE! */
        public void decrementa() {
            valore--;  // RACE CONDITION QUI!
        }

        public int getValore() {
            return valore;
        }

        /**
         * Dimostra la race condition con N thread che incrementano M volte.
         */
        public static int dimostraRaceCondition(int numThread, int incrementiPerThread)
                throws InterruptedException {

            ContatoreNonSicuro contatore = new ContatoreNonSicuro();
            Thread[] threads = new Thread[numThread];

            // Crea thread che incrementano
            for (int i = 0; i < numThread; i++) {
                threads[i] = new Thread(() -> {
                    for (int j = 0; j < incrementiPerThread; j++) {
                        contatore.incrementa();
                    }
                }, "Incrementer-" + i);
            }

            // Avvia tutti
            for (Thread t : threads) {
                t.start();
            }

            // Aspetta tutti
            for (Thread t : threads) {
                t.join();
            }

            return contatore.getValore();
        }
    }


    /**
     * ESERCIZIO 1B: Race Condition nel Check-Then-Act
     *
     * Pattern pericoloso: controllare una condizione e poi agire.
     * Tra il check e l'azione, un altro thread potrebbe modificare lo stato!
     */
    public static class StackNonSicuro {

        private final int[] elementi;
        private int top = 0;

        public StackNonSicuro(int capacita) {
            this.elementi = new int[capacita];
        }

        /** Push - NON THREAD-SAFE! */
        public void push(int valore) {
            // RACE CONDITION: Check-Then-Act
            if (top < elementi.length) {  // CHECK
                // Un altro thread potrebbe fare push qui!
                elementi[top] = valore;   // ACT
                top++;
            }
        }

        /** Pop - NON THREAD-SAFE! */
        public int pop() {
            // RACE CONDITION: Check-Then-Act
            if (top > 0) {               // CHECK
                // Un altro thread potrebbe fare pop qui!
                top--;                    // ACT
                return elementi[top];
            }
            throw new IllegalStateException("Stack vuoto");
        }

        public int size() {
            return top;
        }

        public boolean isEmpty() {
            return top == 0;
        }
    }


    /**
     * ESERCIZIO 1C: Analisi Race Condition
     *
     * TODO: Analizza il seguente codice e identifica le race condition.
     * Per ogni metodo, spiega DOVE e PERCHE' c'è una race condition.
     */
    public static class ContoCorrente {

        private double saldo;
        private int numeroOperazioni;

        public ContoCorrente(double saldoIniziale) {
            this.saldo = saldoIniziale;
            this.numeroOperazioni = 0;
        }

        /**
         * ANALISI RICHIESTA:
         * Identifica la race condition in questo metodo.
         *
         * TODO: Scrivi la tua analisi qui sotto come commento:
         * - Dove si trova la race condition?
         * - Cosa potrebbe andare storto?
         * - Esempio di scenario problematico?
         */
        public void deposita(double importo) {
            if (importo > 0) {
                saldo = saldo + importo;  // ANALIZZA QUESTA RIGA
                numeroOperazioni++;
            }
        }

        /**
         * ANALISI RICHIESTA:
         * Identifica la race condition in questo metodo.
         *
         * TODO: Scrivi la tua analisi qui sotto come commento:
         * - Questo metodo ha UNA o DUE race condition?
         * - Qual è lo scenario peggiore?
         */
        public boolean preleva(double importo) {
            if (importo > 0 && saldo >= importo) {  // CHECK
                saldo = saldo - importo;            // ACT
                numeroOperazioni++;
                return true;
            }
            return false;
        }

        /**
         * ANALISI RICHIESTA:
         * Questo metodo è thread-safe? Perché sì/no?
         */
        public boolean trasferisciA(ContoCorrente destinazione, double importo) {
            if (this.preleva(importo)) {
                destinazione.deposita(importo);
                return true;
            }
            return false;
        }

        public double getSaldo() {
            return saldo;
        }

        public int getNumeroOperazioni() {
            return numeroOperazioni;
        }
    }


    /**
     * ESERCIZIO 1D: Riproduci la Race Condition
     *
     * Scrivi codice che dimostra una race condition specifica.
     */
    public static class RaceConditionDemo {

        /**
         * TODO: Implementa un test che dimostra la race condition
         * nel trasferimento tra conti correnti.
         *
         * Setup:
         * - Conto A con 1000€
         * - Conto B con 1000€
         * - Thread 1: trasferisce 100€ da A a B, 50 volte
         * - Thread 2: trasferisce 100€ da B a A, 50 volte
         *
         * Se non ci fossero race condition, alla fine:
         * - Saldo A + Saldo B = 2000€ (invariante!)
         *
         * Verifica se l'invariante viene violato.
         *
         * @return true se l'invariante è stato violato (race condition rilevata)
         */
        public static boolean dimostraRaceConditionTrasferimento() throws InterruptedException {
            // --- SCRIVI IL TUO CODICE QUI ---

            ContoCorrente contoA = new ContoCorrente(1000);
            ContoCorrente contoB = new ContoCorrente(1000);

            // TODO: Crea due thread che fanno trasferimenti incrociati

            // TODO: Avvia e aspetta i thread

            // TODO: Verifica l'invariante
            double saldoTotale = contoA.getSaldo() + contoB.getSaldo();

            return saldoTotale != 2000;  // true = race condition rilevata
            // --- FINE CODICE ---
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Test Esercizio 1A: Contatore Non Sicuro ===");
        System.out.println("Eseguendo 10 thread, 100000 incrementi ciascuno...\n");

        int atteso = 10 * 100000;

        for (int test = 1; test <= 5; test++) {
            int risultato = ContatoreNonSicuro.dimostraRaceCondition(10, 100000);
            String status = risultato == atteso ? "OK" : "RACE CONDITION!";
            System.out.println("Test " + test + ": " + risultato + " / " + atteso + " - " + status);
        }

        System.out.println("\n=== Test Esercizio 1B: Stack Non Sicuro ===");
        StackNonSicuro stack = new StackNonSicuro(1000);

        Thread pusher = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                stack.push(i);
            }
        }, "Pusher");

        Thread popper = new Thread(() -> {
            for (int i = 0; i < 500; i++) {
                try {
                    if (!stack.isEmpty()) {
                        stack.pop();
                    }
                } catch (Exception e) {
                    System.out.println("Errore nel pop: " + e.getMessage());
                }
            }
        }, "Popper");

        pusher.start();
        popper.start();
        pusher.join();
        popper.join();

        System.out.println("Elementi rimasti nello stack: " + stack.size());
        System.out.println("(Il numero può variare a causa delle race condition)");

        System.out.println("\n=== Test Esercizio 1D: Trasferimento Race Condition ===");
        System.out.println("Eseguendo trasferimenti incrociati...\n");

        int raceConditionRilevate = 0;
        for (int test = 1; test <= 10; test++) {
            boolean violato = RaceConditionDemo.dimostraRaceConditionTrasferimento();
            if (violato) {
                raceConditionRilevate++;
                System.out.println("Test " + test + ": INVARIANTE VIOLATO!");
            } else {
                System.out.println("Test " + test + ": OK");
            }
        }
        System.out.println("\nRace condition rilevate: " + raceConditionRilevate + " / 10");

        System.out.println("\n=== Fine Demo Race Condition ===");
        System.out.println("Nel prossimo esercizio impareremo a prevenirle con synchronized!");
    }
}
