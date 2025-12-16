package it.itis.concurrency.modulo05_completable_future;

import java.util.concurrent.*;
import java.util.function.*;

/**
 * ============================================================================
 * MODULO 5 - ESERCIZIO 4: Gestione Errori in CompletableFuture
 * ============================================================================
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║  ESECUZIONE: Da IDE (▶) o mvn exec:java -Dexec.mainClass="...Esercizio04_ErrorHandling"
 * ║  STEPS: 1) Usa exceptionally per fallback  2) Usa handle per entrambi i casi
 * ║  VERIFICA: ✓ exceptionally fornisce valore default  ✓ handle gestisce successo/errore
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Padroneggiare le tecniche di error handling in pipeline asincrone.
 *
 * TEORIA:
 *
 * METODI PER GESTIRE ERRORI:
 *
 * 1. exceptionally(Function<Throwable, T>)
 *    - Chiamato SOLO in caso di errore
 *    - Fornisce un valore di fallback
 *    - Non modifica il flusso se non c'è errore
 *
 * 2. handle(BiFunction<T, Throwable, U>)
 *    - Chiamato SEMPRE (successo o errore)
 *    - Riceve (risultato, eccezione) - uno è sempre null
 *    - Può trasformare sia successo che errore
 *
 * 3. whenComplete(BiConsumer<T, Throwable>)
 *    - Chiamato SEMPRE (come handle)
 *    - NON trasforma il risultato (side effect only)
 *    - Utile per logging, cleanup
 *
 * 4. exceptionallyCompose (Java 12+)
 *    - Come exceptionally ma restituisce CF
 *    - Utile per retry o fallback async
 *
 * PROPAGAZIONE ERRORI:
 * Gli errori si propagano lungo la pipeline finché non vengono gestiti.
 * Ogni eccezione è wrappata in CompletionException.
 *
 * @author Studente
 */
public class Esercizio04_ErrorHandling {

    private static void simulaLatenza(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


    /**
     * ESERCIZIO 4A: exceptionally - Valore di Fallback
     */
    public static class Exceptionally {

        /**
         * TODO: Fornisci un valore di default in caso di errore.
         */
        public static CompletableFuture<String> conFallback(boolean successo) {
            return CompletableFuture.supplyAsync(() -> {
                        if (!successo) {
                            throw new RuntimeException("Servizio non disponibile");
                        }
                        return "Dati dal servizio";
                    })
                    // --- SCRIVI IL TUO CODICE QUI ---
                    .exceptionally(ex -> {
                        System.out.println("Errore: " + ex.getMessage());
                        return "Dati di default";
                    });
            // --- FINE CODICE ---
        }

        /**
         * TODO: Gestisci errori in una pipeline.
         */
        public static CompletableFuture<Integer> pipelineConFallback() {
            return CompletableFuture.supplyAsync(() -> "42")
                    .thenApply(s -> {
                        // Simula errore di parsing
                        if (Math.random() < 0.5) {
                            throw new RuntimeException("Parse error");
                        }
                        return Integer.parseInt(s);
                    })
                    // --- SCRIVI IL TUO CODICE QUI ---
                    .exceptionally(ex -> {
                        System.out.println("Parse fallito, uso 0: " + ex.getMessage());
                        return 0;
                    })
                    // --- FINE CODICE ---
                    .thenApply(n -> n * 2);  // Continua normalmente
        }

        /**
         * Catena di fallback: prova servizi alternativi.
         */
        public static CompletableFuture<String> catenaDiFallback() {
            return servizioA()
                    .exceptionally(e -> {
                        System.out.println("Servizio A fallito, provo B");
                        return servizioB().join();  // Nota: join blocca!
                    })
                    .exceptionally(e -> {
                        System.out.println("Servizio B fallito, uso cache");
                        return "Dati dalla cache";
                    });
        }

        private static CompletableFuture<String> servizioA() {
            return CompletableFuture.supplyAsync(() -> {
                throw new RuntimeException("A non disponibile");
            });
        }

        private static CompletableFuture<String> servizioB() {
            return CompletableFuture.supplyAsync(() -> {
                throw new RuntimeException("B non disponibile");
            });
        }
    }


    /**
     * ESERCIZIO 4B: handle - Gestione Completa
     */
    public static class Handle {

        /**
         * TODO: Usa handle per gestire sia successo che errore.
         */
        public static CompletableFuture<Result<Integer>> dividiSicuro(int a, int b) {
            return CompletableFuture.supplyAsync(() -> a / b)
                    // --- SCRIVI IL TUO CODICE QUI ---
                    .handle((risultato, errore) -> {
                        if (errore != null) {
                            return Result.errore(errore.getCause().getMessage());
                        }
                        return Result.successo(risultato);
                    });
            // --- FINE CODICE ---
        }

        /**
         * TODO: Converti errori in codici di stato.
         */
        public static CompletableFuture<Integer> operazioneConCodice(String operazione) {
            return CompletableFuture.supplyAsync(() -> {
                        switch (operazione) {
                            case "ok": return "successo";
                            case "notfound": throw new NotFoundException("Risorsa non trovata");
                            case "forbidden": throw new ForbiddenException("Accesso negato");
                            default: throw new RuntimeException("Errore generico");
                        }
                    })
                    // --- SCRIVI IL TUO CODICE QUI ---
                    .handle((risultato, errore) -> {
                        if (errore == null) return 200;

                        Throwable cause = errore.getCause();
                        if (cause instanceof NotFoundException) return 404;
                        if (cause instanceof ForbiddenException) return 403;
                        return 500;
                    });
            // --- FINE CODICE ---
        }

        // Eccezioni custom
        static class NotFoundException extends RuntimeException {
            NotFoundException(String msg) { super(msg); }
        }
        static class ForbiddenException extends RuntimeException {
            ForbiddenException(String msg) { super(msg); }
        }
    }


    /**
     * ESERCIZIO 4C: whenComplete - Side Effects
     */
    public static class WhenComplete {

        /**
         * TODO: Logga risultato o errore senza modificare il valore.
         */
        public static CompletableFuture<String> conLogging(boolean successo) {
            return CompletableFuture.supplyAsync(() -> {
                        if (!successo) {
                            throw new RuntimeException("Errore!");
                        }
                        return "Risultato";
                    })
                    // --- SCRIVI IL TUO CODICE QUI ---
                    .whenComplete((risultato, errore) -> {
                        if (errore != null) {
                            System.out.println("[LOG] Errore: " + errore.getMessage());
                        } else {
                            System.out.println("[LOG] Successo: " + risultato);
                        }
                    });
            // --- FINE CODICE ---
            // Nota: whenComplete NON cattura l'errore, lo propaga!
        }

        /**
         * TODO: Cleanup risorse indipendentemente dal risultato.
         */
        public static CompletableFuture<String> conCleanup() {
            return CompletableFuture.supplyAsync(() -> {
                        System.out.println("Acquisisco risorsa...");
                        simulaLatenza(100);
                        if (Math.random() < 0.5) {
                            throw new RuntimeException("Errore durante elaborazione");
                        }
                        return "Elaborazione completata";
                    })
                    // --- SCRIVI IL TUO CODICE QUI ---
                    .whenComplete((r, e) -> {
                        System.out.println("Rilascio risorsa (sempre eseguito)");
                    });
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 4D: Pattern Avanzati di Error Handling
     */
    public static class PatternAvanzati {

        /**
         * TODO: Implementa retry con numero massimo di tentativi.
         */
        public static <T> CompletableFuture<T> retry(
                Supplier<CompletableFuture<T>> supplier,
                int maxTentativi) {

            // --- SCRIVI IL TUO CODICE QUI ---
            return supplier.get().exceptionally(e -> {
                if (maxTentativi <= 1) {
                    throw new CompletionException(e);
                }
                System.out.println("Retry, tentativi rimasti: " + (maxTentativi - 1));
                return retry(supplier, maxTentativi - 1).join();
            });
            // --- FINE CODICE ---
        }

        /**
         * TODO: Circuit breaker semplice.
         * Dopo N fallimenti consecutivi, restituisce errore immediato.
         */
        public static class CircuitBreaker {
            private int fallimentiConsecutivi = 0;
            private final int soglia;
            private long ultimoFallimento = 0;
            private final long resetTimeoutMs;

            public CircuitBreaker(int soglia, long resetTimeoutMs) {
                this.soglia = soglia;
                this.resetTimeoutMs = resetTimeoutMs;
            }

            public <T> CompletableFuture<T> esegui(Supplier<CompletableFuture<T>> supplier) {
                // --- SCRIVI IL TUO CODICE QUI ---
                // Se circuito aperto e non è passato il timeout, fallisci subito
                if (fallimentiConsecutivi >= soglia) {
                    if (System.currentTimeMillis() - ultimoFallimento < resetTimeoutMs) {
                        return CompletableFuture.failedFuture(
                                new RuntimeException("Circuit breaker OPEN"));
                    }
                    // Prova a resettare
                    fallimentiConsecutivi = 0;
                }

                return supplier.get()
                        .whenComplete((r, e) -> {
                            if (e != null) {
                                fallimentiConsecutivi++;
                                ultimoFallimento = System.currentTimeMillis();
                            } else {
                                fallimentiConsecutivi = 0;
                            }
                        });
                // --- FINE CODICE ---
            }

            public boolean isOpen() {
                return fallimentiConsecutivi >= soglia;
            }
        }

        /**
         * Recupero con fallback asincrono.
         */
        public static CompletableFuture<String> conFallbackAsync(boolean fallisci) {
            return CompletableFuture.supplyAsync(() -> {
                        if (fallisci) {
                            throw new RuntimeException("Servizio principale fallito");
                        }
                        return "Risposta principale";
                    })
                    .exceptionallyAsync(e -> {
                        System.out.println("Fallback asincrono...");
                        simulaLatenza(100);
                        return "Risposta fallback";
                    });
        }
    }


    /**
     * Classe utility per Result pattern (Either-like).
     */
    public static class Result<T> {
        private final T valore;
        private final String errore;
        private final boolean success;

        private Result(T valore, String errore, boolean success) {
            this.valore = valore;
            this.errore = errore;
            this.success = success;
        }

        public static <T> Result<T> successo(T valore) {
            return new Result<>(valore, null, true);
        }

        public static <T> Result<T> errore(String messaggio) {
            return new Result<>(null, messaggio, false);
        }

        public boolean isSuccess() { return success; }
        public T getValore() { return valore; }
        public String getErrore() { return errore; }

        @Override
        public String toString() {
            return success ? "Success(" + valore + ")" : "Error(" + errore + ")";
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test Esercizio 4A: exceptionally ===");

        System.out.println("Successo: " + Exceptionally.conFallback(true).get());
        System.out.println("Fallback: " + Exceptionally.conFallback(false).get());

        System.out.println("\n--- Pipeline con Fallback ---");
        for (int i = 0; i < 3; i++) {
            System.out.println("Tentativo " + i + ": " +
                    Exceptionally.pipelineConFallback().get());
        }

        System.out.println("\n--- Catena di Fallback ---");
        System.out.println("Risultato: " + Exceptionally.catenaDiFallback().get());

        System.out.println("\n=== Test Esercizio 4B: handle ===");

        System.out.println("10/2 = " + Handle.dividiSicuro(10, 2).get());
        System.out.println("10/0 = " + Handle.dividiSicuro(10, 0).get());

        System.out.println("\n--- Codici di Stato ---");
        System.out.println("ok: " + Handle.operazioneConCodice("ok").get());
        System.out.println("notfound: " + Handle.operazioneConCodice("notfound").get());
        System.out.println("forbidden: " + Handle.operazioneConCodice("forbidden").get());
        System.out.println("altro: " + Handle.operazioneConCodice("altro").get());

        System.out.println("\n=== Test Esercizio 4C: whenComplete ===");

        System.out.println("--- Logging ---");
        try {
            WhenComplete.conLogging(true).get();
            WhenComplete.conLogging(false).get();
        } catch (Exception e) {
            System.out.println("Eccezione propagata: " + e.getCause().getMessage());
        }

        System.out.println("\n--- Cleanup ---");
        try {
            System.out.println("Risultato: " + WhenComplete.conCleanup().get());
        } catch (Exception e) {
            System.out.println("Errore (ma cleanup eseguito): " + e.getCause().getMessage());
        }

        System.out.println("\n=== Test Esercizio 4D: Pattern Avanzati ===");

        System.out.println("--- Retry ---");
        java.util.concurrent.atomic.AtomicInteger tentativi = new java.util.concurrent.atomic.AtomicInteger(0);
        try {
            String risultato = PatternAvanzati.retry(() ->
                    CompletableFuture.supplyAsync(() -> {
                        int t = tentativi.incrementAndGet();
                        System.out.println("Tentativo " + t);
                        if (t < 3) {
                            throw new RuntimeException("Errore " + t);
                        }
                        return "Successo al tentativo " + t;
                    }), 5).get();
            System.out.println("Risultato: " + risultato);
        } catch (Exception e) {
            System.out.println("Fallito dopo tutti i tentativi");
        }

        System.out.println("\n--- Circuit Breaker ---");
        PatternAvanzati.CircuitBreaker cb = new PatternAvanzati.CircuitBreaker(3, 1000);

        for (int i = 0; i < 5; i++) {
            try {
                cb.esegui(() -> CompletableFuture.supplyAsync(() -> {
                    throw new RuntimeException("Fallimento");
                })).get();
            } catch (Exception e) {
                System.out.println("Chiamata " + i + " fallita. Circuito aperto: " + cb.isOpen());
            }
        }

        System.out.println("\n--- Fallback Asincrono ---");
        System.out.println("Principale: " + PatternAvanzati.conFallbackAsync(false).get());
        System.out.println("Fallback: " + PatternAvanzati.conFallbackAsync(true).get());

        System.out.println("\n=== Tutti i test completati ===");
    }
}
