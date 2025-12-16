package it.itis.concurrency.modulo05_completable_future;

import java.util.concurrent.*;

/**
 * ============================================================================
 * MODULO 5 - ESERCIZIO 2: Composizione di CompletableFuture
 * ============================================================================
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║  ESECUZIONE: Da IDE (▶) o mvn exec:java -Dexec.mainClass="...Esercizio02_Composizione"
 * ║  STEPS: 1) Usa thenApply per trasformare  2) Usa thenCompose per concatenare
 * ║  VERIFICA: ✓ Pipeline asincrona funziona  ✓ Risultati trasformati correttamente
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Concatenare e trasformare CompletableFuture in pipeline asincrone.
 *
 * TEORIA:
 * La vera potenza di CompletableFuture sta nella composizione:
 *
 * TRASFORMAZIONE (map-like):
 * - thenApply(Function): trasforma il risultato
 * - thenApplyAsync(Function): trasforma in altro thread
 *
 * CONCATENAZIONE (flatMap-like):
 * - thenCompose(Function<T, CF<U>>): concatena con altro CF
 * - thenComposeAsync: concatena in altro thread
 *
 * ESECUZIONE DOPO:
 * - thenAccept(Consumer): consuma il risultato
 * - thenRun(Runnable): esegue dopo, ignora risultato
 *
 * PIPELINE TIPICA:
 * ```java
 * completableFuture
 *     .thenApply(x -> trasforma(x))        // T -> U
 *     .thenCompose(y -> altraOp(y))        // U -> CF<V>
 *     .thenApply(z -> finalizza(z))        // V -> W
 *     .thenAccept(w -> System.out.println(w));
 * ```
 *
 * @author Studente
 */
public class Esercizio02_Composizione {

    private static void simulaLatenza(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String thread() {
        return "[" + Thread.currentThread().getName() + "]";
    }


    /**
     * ESERCIZIO 2A: thenApply - Trasformazione
     *
     * thenApply è come map() per Stream: trasforma il valore.
     */
    public static class Trasformazione {

        /**
         * TODO: Crea una pipeline che:
         * 1. Ottiene un numero
         * 2. Lo moltiplica per 2
         * 3. Lo converte in stringa
         */
        public static CompletableFuture<String> pipelineSemplice(int valore) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return CompletableFuture.supplyAsync(() -> valore)
                    .thenApply(n -> n * 2)
                    .thenApply(n -> "Risultato: " + n);
            // --- FINE CODICE ---
        }

        /**
         * TODO: Pipeline più complessa - elaborazione stringa.
         * 1. Ricevi una stringa
         * 2. Convertila in uppercase
         * 3. Rimuovi spazi
         * 4. Calcola la lunghezza
         */
        public static CompletableFuture<Integer> elaboraStringa(String input) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return CompletableFuture.supplyAsync(() -> input)
                    .thenApply(String::toUpperCase)
                    .thenApply(s -> s.replace(" ", ""))
                    .thenApply(String::length);
            // --- FINE CODICE ---
        }

        /**
         * Confronto: thenApply vs thenApplyAsync
         */
        public static void confrontaSync() {
            System.out.println("Main: " + thread());

            // thenApply: esegue nello stesso thread del precedente
            CompletableFuture.supplyAsync(() -> {
                        System.out.println("Supply: " + thread());
                        return "valore";
                    })
                    .thenApply(s -> {
                        System.out.println("thenApply: " + thread());
                        return s.toUpperCase();
                    })
                    .join();

            System.out.println();

            // thenApplyAsync: esegue in un thread del pool
            CompletableFuture.supplyAsync(() -> {
                        System.out.println("Supply: " + thread());
                        return "valore";
                    })
                    .thenApplyAsync(s -> {
                        System.out.println("thenApplyAsync: " + thread());
                        return s.toUpperCase();
                    })
                    .join();
        }
    }


    /**
     * ESERCIZIO 2B: thenCompose - Concatenazione
     *
     * thenCompose è come flatMap(): quando la trasformazione restituisce
     * un altro CompletableFuture.
     */
    public static class Concatenazione {

        // Simula query al database
        private static CompletableFuture<String> getUtente(int id) {
            return CompletableFuture.supplyAsync(() -> {
                simulaLatenza(100);
                return "Utente-" + id;
            });
        }

        // Simula query dettagli utente
        private static CompletableFuture<String> getDettagli(String utente) {
            return CompletableFuture.supplyAsync(() -> {
                simulaLatenza(100);
                return "Dettagli di " + utente + ": email@example.com";
            });
        }

        /**
         * SBAGLIATO: thenApply restituisce CF<CF<String>>!
         */
        public static CompletableFuture<CompletableFuture<String>> sbagliatoConApply(int id) {
            return getUtente(id).thenApply(utente -> getDettagli(utente));
            // Risultato: CompletableFuture<CompletableFuture<String>> - annidato!
        }

        /**
         * TODO: CORRETTO con thenCompose - appiattisce il risultato.
         */
        public static CompletableFuture<String> correttoConCompose(int id) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return getUtente(id).thenCompose(utente -> getDettagli(utente));
            // Risultato: CompletableFuture<String> - appiattito!
            // --- FINE CODICE ---
        }

        /**
         * TODO: Pipeline completa con multiple operazioni async.
         *
         * 1. Ottieni utente
         * 2. Ottieni dettagli utente
         * 3. Formatta il risultato
         */
        public static CompletableFuture<String> pipelineCompleta(int userId) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return getUtente(userId)
                    .thenCompose(utente -> getDettagli(utente))
                    .thenApply(dettagli -> "=== " + dettagli + " ===");
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 2C: Pipeline Real-World
     *
     * Simula una pipeline reale: ordine e-commerce.
     */
    public static class PipelineEcommerce {

        // Step 1: Valida ordine
        private static CompletableFuture<String> validaOrdine(String ordineId) {
            return CompletableFuture.supplyAsync(() -> {
                System.out.println(thread() + " Validando ordine " + ordineId);
                simulaLatenza(100);
                return ordineId + "-VALIDATO";
            });
        }

        // Step 2: Verifica disponibilità
        private static CompletableFuture<String> verificaDisponibilita(String ordineValidato) {
            return CompletableFuture.supplyAsync(() -> {
                System.out.println(thread() + " Verificando disponibilità per " + ordineValidato);
                simulaLatenza(150);
                return ordineValidato + "-DISPONIBILE";
            });
        }

        // Step 3: Calcola totale
        private static CompletableFuture<Double> calcolaTotale(String ordineDisponibile) {
            return CompletableFuture.supplyAsync(() -> {
                System.out.println(thread() + " Calcolando totale per " + ordineDisponibile);
                simulaLatenza(80);
                return 99.99;
            });
        }

        // Step 4: Processa pagamento
        private static CompletableFuture<String> processaPagamento(Double totale) {
            return CompletableFuture.supplyAsync(() -> {
                System.out.println(thread() + " Processando pagamento di €" + totale);
                simulaLatenza(200);
                return "PAY-" + System.currentTimeMillis();
            });
        }

        // Step 5: Conferma ordine
        private static CompletableFuture<String> confermaOrdine(String paymentId) {
            return CompletableFuture.supplyAsync(() -> {
                System.out.println(thread() + " Confermando ordine con pagamento " + paymentId);
                simulaLatenza(50);
                return "ORDINE CONFERMATO - " + paymentId;
            });
        }

        /**
         * TODO: Implementa la pipeline completa dell'ordine.
         */
        public static CompletableFuture<String> processaOrdine(String ordineId) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return validaOrdine(ordineId)
                    .thenCompose(validato -> verificaDisponibilita(validato))
                    .thenCompose(disponibile -> calcolaTotale(disponibile))
                    .thenCompose(totale -> processaPagamento(totale))
                    .thenCompose(paymentId -> confermaOrdine(paymentId));
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 2D: handle e exceptionally
     *
     * Gestione delle trasformazioni con possibili errori.
     */
    public static class TrasformazioneConErrori {

        /**
         * TODO: Usa handle per gestire sia successo che errore.
         *
         * handle riceve (risultato, eccezione) - uno dei due è sempre null.
         */
        public static CompletableFuture<String> conHandle(boolean successo) {
            return CompletableFuture.supplyAsync(() -> {
                        if (!successo) {
                            throw new RuntimeException("Errore nel calcolo");
                        }
                        return 42;
                    })
                    // --- SCRIVI IL TUO CODICE QUI ---
                    .handle((risultato, eccezione) -> {
                        if (eccezione != null) {
                            return "Errore: " + eccezione.getMessage();
                        }
                        return "Successo: " + risultato;
                    });
            // --- FINE CODICE ---
        }

        /**
         * TODO: Pipeline con gestione errori in mezzo.
         */
        public static CompletableFuture<String> pipelineConRecovery() {
            return CompletableFuture.supplyAsync(() -> {
                        throw new RuntimeException("Step 1 fallito");
                    })
                    .handle((r, e) -> e != null ? "valore-recuperato" : r)
                    // --- SCRIVI IL TUO CODICE QUI ---
                    .thenApply(v -> v + " -> processato")
                    .thenApply(v -> v + " -> completato");
            // --- FINE CODICE ---
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test Esercizio 2A: Trasformazione ===");

        String risultato = Trasformazione.pipelineSemplice(21).get();
        System.out.println(risultato);

        int lunghezza = Trasformazione.elaboraStringa("Hello World Java").get();
        System.out.println("Lunghezza: " + lunghezza);

        System.out.println("\n--- Confronto Sync vs Async ---");
        Trasformazione.confrontaSync();

        System.out.println("\n=== Test Esercizio 2B: Concatenazione ===");

        System.out.println("Con thenCompose: " + Concatenazione.correttoConCompose(123).get());
        System.out.println("Pipeline completa: " + Concatenazione.pipelineCompleta(456).get());

        System.out.println("\n=== Test Esercizio 2C: Pipeline E-commerce ===");
        long start = System.currentTimeMillis();
        String ordine = PipelineEcommerce.processaOrdine("ORD-001").get();
        long tempo = System.currentTimeMillis() - start;
        System.out.println("\nRisultato: " + ordine);
        System.out.println("Tempo totale: " + tempo + " ms");

        System.out.println("\n=== Test Esercizio 2D: Trasformazione con Errori ===");

        System.out.println("Successo: " + TrasformazioneConErrori.conHandle(true).get());
        System.out.println("Errore: " + TrasformazioneConErrori.conHandle(false).get());

        System.out.println("\n--- Pipeline con Recovery ---");
        System.out.println(TrasformazioneConErrori.pipelineConRecovery().get());

        System.out.println("\n=== Tutti i test completati ===");
    }
}
