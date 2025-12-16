package it.itis.concurrency.modulo05_completable_future;

import java.util.concurrent.*;
import java.util.function.*;

/**
 * ============================================================================
 * MODULO 5 - ESERCIZIO 1: CompletableFuture Basics
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Moduli 1-4 (Thread, Sync, Executor, Fork/Join)       │
 * │ • Conoscere: Future, Callable, lambda expressions                       │
 * │ • Conoscere: functional interfaces (Supplier, Function, Consumer)       │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                    COME ESEGUIRE / COSA FARE / VERIFICARE                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  ESECUZIONE: Da IDE (clicca ▶) o Maven:                                  ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo05_completable_future.Esercizio01_CompletableFutureBasics"
 * ║                                                                           ║
 * ║  STEPS:                                                                   ║
 * ║  1. Leggi teoria su CompletableFuture vs Future                          ║
 * ║  2. Completa supplyAsync (1A) - crea future con valore                   ║
 * ║  3. Completa thenApply (1B) - trasforma risultato                        ║
 * ║  4. Completa thenCompose (1C) - concatena futures                        ║
 * ║  5. Completa thenAccept/thenRun (1D) - azioni finali                     ║
 * ║                                                                           ║
 * ║  VERIFICA:                                                                ║
 * ║  ✓ 1A: supplyAsync restituisce "Hello from async!"                       ║
 * ║  ✓ 1B: Trasformazione "hello" -> "HELLO" -> "HELLO!!!"                   ║
 * ║  ✓ 1C: Concatenazione getUserId -> getUserName funziona                  ║
 * ║  ✓ 1D: thenAccept stampa, thenRun esegue senza parametri                 ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 1A: Creazione Base ===                               │
 * │ supplyAsync risultato: "Hello from async!"                              │
 * │ completedFuture risultato: 42                                           │
 * │                                                                         │
 * │ === Test Esercizio 1B: thenApply (trasformazione) ===                   │
 * │ "hello" -> "HELLO" -> "HELLO!!!"                                        │
 * │ Risultato finale: "HELLO!!!"                                            │
 * │                                                                         │
 * │ === Test Esercizio 1C: thenCompose (flatMap) ===                        │
 * │ getUserId() -> getUserName(id) -> "User: Mario"                         │
 * │                                                                         │
 * │ === Test Esercizio 1D: thenAccept e thenRun ===                         │
 * │ thenAccept: stampa risultato                                            │
 * │ thenRun: esegue azione finale                                           │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Padroneggiare CompletableFuture per programmazione asincrona moderna.
 *
 * TEORIA:
 * CompletableFuture (Java 8+) è la risposta di Java alla programmazione
 * asincrona e reattiva. Combina:
 * - Future: risultato asincrono
 * - CompletionStage: composizione di operazioni
 *
 * PERCHÉ COMPLETABLEFUTURE?
 * Future classico ha limitazioni:
 * - get() è bloccante
 * - Non si possono combinare facilmente
 * - Non si possono concatenare operazioni
 *
 * CompletableFuture risolve tutto questo!
 *
 * CREAZIONE:
 * ```java
 * // Esegue in ForkJoinPool.commonPool()
 * CompletableFuture.supplyAsync(() -> calcolaValore());
 * CompletableFuture.runAsync(() -> eseguiSenzaRisultato());
 *
 * // Con executor custom
 * CompletableFuture.supplyAsync(() -> valore, executor);
 *
 * // Già completato
 * CompletableFuture.completedFuture(valore);
 * ```
 *
 * SUFFISSI METODI:
 * - xxxAsync: esegue nel pool (default o specificato)
 * - xxx (senza Async): esegue nel thread che completa il precedente
 *
 * @author Studente
 */
public class Esercizio01_CompletableFutureBasics {

    // Simula latenza di rete/IO
    private static void simulaLatenza(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String thread() {
        return "[" + Thread.currentThread().getName() + "]";
    }


    /**
     * ESERCIZIO 1A: Creazione di CompletableFuture
     */
    public static class CreazioneBase {

        /**
         * TODO: Crea un CompletableFuture che calcola il fattoriale.
         */
        public static CompletableFuture<Long> calcolaFattorialeAsync(int n) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return CompletableFuture.supplyAsync(() -> {
                System.out.println(thread() + " Calcolo fattoriale di " + n);
                long result = 1;
                for (int i = 2; i <= n; i++) {
                    result *= i;
                }
                return result;
            });
            // --- FINE CODICE ---
        }

        /**
         * TODO: Crea un CompletableFuture che simula una chiamata HTTP.
         */
        public static CompletableFuture<String> chiamataHttpAsync(String url) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return CompletableFuture.supplyAsync(() -> {
                System.out.println(thread() + " Chiamata a " + url);
                simulaLatenza(500);  // Simula latenza di rete
                return "Risposta da " + url;
            });
            // --- FINE CODICE ---
        }

        /**
         * TODO: Crea un CompletableFuture già completato con un valore.
         */
        public static CompletableFuture<String> giaCompletato(String valore) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return CompletableFuture.completedFuture(valore);
            // --- FINE CODICE ---
        }

        /**
         * TODO: Crea un CompletableFuture che esegue senza restituire un valore.
         */
        public static CompletableFuture<Void> eseguiSenzaRisultato(Runnable task) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return CompletableFuture.runAsync(task);
            // --- FINE CODICE ---
        }

        /**
         * CompletableFuture con executor custom.
         */
        public static CompletableFuture<Integer> conExecutorCustom(int valore) {
            ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "MioThread-Custom");
                return t;
            });

            return CompletableFuture.supplyAsync(() -> {
                System.out.println(thread() + " Elaboro " + valore);
                return valore * 2;
            }, executor);
        }
    }


    /**
     * ESERCIZIO 1B: Completamento Manuale
     *
     * CompletableFuture può essere completato manualmente da altro codice.
     */
    public static class CompletamentoManuale {

        /**
         * TODO: Crea un CF che viene completato manualmente.
         */
        public static void demoCompletamentoManuale() throws Exception {
            CompletableFuture<String> cf = new CompletableFuture<>();

            // Thread che completa il future dopo un delay
            new Thread(() -> {
                simulaLatenza(500);
                // TODO: Completa il future con un valore
                // --- SCRIVI IL TUO CODICE QUI ---
                cf.complete("Valore impostato manualmente!");
                // --- FINE CODICE ---
            }).start();

            System.out.println("In attesa del valore...");
            String risultato = cf.get();  // Blocca finché non completato
            System.out.println("Ricevuto: " + risultato);
        }

        /**
         * TODO: Crea un CF che viene completato con eccezione.
         */
        public static CompletableFuture<String> completaConErrore(String messaggio) {
            CompletableFuture<String> cf = new CompletableFuture<>();

            // --- SCRIVI IL TUO CODICE QUI ---
            cf.completeExceptionally(new RuntimeException(messaggio));
            // --- FINE CODICE ---

            return cf;
        }

        /**
         * Pattern: Completamento con timeout.
         */
        public static <T> CompletableFuture<T> conTimeout(
                CompletableFuture<T> future,
                long timeoutMs,
                T defaultValue) {

            // Java 9+ ha orTimeout(), per Java 8 facciamo manualmente
            CompletableFuture<T> timeout = new CompletableFuture<>();

            ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
            scheduler.schedule(() -> {
                timeout.complete(defaultValue);
                scheduler.shutdown();
            }, timeoutMs, TimeUnit.MILLISECONDS);

            return future.applyToEither(timeout, Function.identity());
        }
    }


    /**
     * ESERCIZIO 1C: Ottenere il Risultato
     *
     * Modi diversi per ottenere il valore da un CompletableFuture.
     */
    public static class OttenereRisultato {

        /**
         * get() - blocca indefinitamente.
         */
        public static <T> T conGet(CompletableFuture<T> cf) throws Exception {
            return cf.get();  // Può lanciare InterruptedException, ExecutionException
        }

        /**
         * get(timeout) - blocca con timeout.
         */
        public static <T> T conGetTimeout(CompletableFuture<T> cf, long timeoutMs)
                throws Exception {
            return cf.get(timeoutMs, TimeUnit.MILLISECONDS);
        }

        /**
         * join() - blocca come get() ma lancia unchecked exception.
         */
        public static <T> T conJoin(CompletableFuture<T> cf) {
            return cf.join();  // Lancia CompletionException (unchecked)
        }

        /**
         * getNow(default) - restituisce subito il valore o il default.
         */
        public static <T> T conGetNow(CompletableFuture<T> cf, T defaultValue) {
            return cf.getNow(defaultValue);
        }

        /**
         * TODO: Implementa un wrapper che gestisce tutti i casi.
         */
        public static <T> T ottieniSicuro(
                CompletableFuture<T> cf,
                long timeoutMs,
                T defaultValue) {

            // --- SCRIVI IL TUO CODICE QUI ---
            try {
                return cf.get(timeoutMs, TimeUnit.MILLISECONDS);
            } catch (TimeoutException e) {
                System.out.println("Timeout, uso valore default");
                return defaultValue;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return defaultValue;
            } catch (ExecutionException e) {
                System.out.println("Errore: " + e.getCause().getMessage());
                return defaultValue;
            }
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 1D: Callback Non-Bloccanti
     *
     * Esegui codice quando il future completa, senza bloccare.
     */
    public static class CallbackNonBloccanti {

        /**
         * thenAccept: consuma il risultato (Consumer)
         */
        public static CompletableFuture<Void> conThenAccept() {
            return CompletableFuture.supplyAsync(() -> {
                        simulaLatenza(200);
                        return "Risultato";
                    })
                    .thenAccept(risultato -> {
                        System.out.println(thread() + " Ricevuto: " + risultato);
                    });
        }

        /**
         * thenRun: esegue un'azione dopo il completamento (ignora risultato)
         */
        public static CompletableFuture<Void> conThenRun() {
            return CompletableFuture.supplyAsync(() -> {
                        simulaLatenza(200);
                        return "Risultato";
                    })
                    .thenRun(() -> {
                        System.out.println(thread() + " Task completato!");
                    });
        }

        /**
         * whenComplete: callback che riceve sia risultato che eccezione
         */
        public static CompletableFuture<String> conWhenComplete(boolean successo) {
            return CompletableFuture.supplyAsync(() -> {
                        if (!successo) {
                            throw new RuntimeException("Errore simulato");
                        }
                        return "OK";
                    })
                    .whenComplete((risultato, eccezione) -> {
                        if (eccezione != null) {
                            System.out.println("Fallito: " + eccezione.getMessage());
                        } else {
                            System.out.println("Successo: " + risultato);
                        }
                    });
        }

        /**
         * TODO: Usa thenAcceptAsync per eseguire il callback in un altro thread.
         */
        public static CompletableFuture<Void> callbackAsync() {
            // --- SCRIVI IL TUO CODICE QUI ---
            return CompletableFuture.supplyAsync(() -> {
                        System.out.println(thread() + " Calcolo...");
                        simulaLatenza(100);
                        return 42;
                    })
                    .thenAcceptAsync(risultato -> {
                        System.out.println(thread() + " Processo risultato: " + risultato);
                    });
            // --- FINE CODICE ---
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test Esercizio 1A: Creazione ===");

        CompletableFuture<Long> fattoriale = CreazioneBase.calcolaFattorialeAsync(10);
        System.out.println("Future creato, in attesa...");
        System.out.println("10! = " + fattoriale.get());

        CompletableFuture<String> http = CreazioneBase.chiamataHttpAsync("api.example.com");
        System.out.println("HTTP: " + http.get());

        System.out.println("Già completato: " + CreazioneBase.giaCompletato("ciao").get());

        CreazioneBase.eseguiSenzaRisultato(() ->
                System.out.println(thread() + " Task eseguito!")).get();

        System.out.println("Custom executor: " + CreazioneBase.conExecutorCustom(21).get());

        System.out.println("\n=== Test Esercizio 1B: Completamento Manuale ===");
        CompletamentoManuale.demoCompletamentoManuale();

        try {
            CompletamentoManuale.completaConErrore("Test errore").get();
        } catch (ExecutionException e) {
            System.out.println("Eccezione catturata: " + e.getCause().getMessage());
        }

        // Test timeout
        CompletableFuture<String> lento = CompletableFuture.supplyAsync(() -> {
            simulaLatenza(2000);
            return "Troppo tardi";
        });
        String risultato = CompletamentoManuale.conTimeout(lento, 500, "TIMEOUT").get();
        System.out.println("Con timeout: " + risultato);

        System.out.println("\n=== Test Esercizio 1C: Ottenere Risultato ===");

        CompletableFuture<Integer> cf = CompletableFuture.supplyAsync(() -> {
            simulaLatenza(100);
            return 42;
        });

        System.out.println("getNow (non pronto): " + OttenereRisultato.conGetNow(cf, -1));
        Thread.sleep(200);
        System.out.println("getNow (pronto): " + OttenereRisultato.conGetNow(cf, -1));

        Integer sicuro = OttenereRisultato.ottieniSicuro(
                CompletableFuture.supplyAsync(() -> {
                    simulaLatenza(100);
                    return 99;
                }), 1000, -1);
        System.out.println("Ottenuto sicuro: " + sicuro);

        System.out.println("\n=== Test Esercizio 1D: Callback ===");

        CallbackNonBloccanti.conThenAccept().get();
        CallbackNonBloccanti.conThenRun().get();

        System.out.println("\n--- whenComplete ---");
        CallbackNonBloccanti.conWhenComplete(true).exceptionally(e -> "fallback").get();
        CallbackNonBloccanti.conWhenComplete(false).exceptionally(e -> "fallback").get();

        System.out.println("\n--- Async callback ---");
        CallbackNonBloccanti.callbackAsync().get();

        // Dai tempo ai thread di completare
        Thread.sleep(500);

        System.out.println("\n=== Tutti i test completati ===");
    }
}
