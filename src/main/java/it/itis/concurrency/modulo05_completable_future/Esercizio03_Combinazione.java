package it.itis.concurrency.modulo05_completable_future;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

/**
 * ============================================================================
 * MODULO 5 - ESERCIZIO 3: Combinazione di CompletableFuture Multipli
 * ============================================================================
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║  ESECUZIONE: Da IDE (▶) o mvn exec:java -Dexec.mainClass="...Esercizio03_Combinazione"
 * ║  STEPS: 1) Usa thenCombine per unire due CF  2) Usa allOf/anyOf per multipli
 * ║  VERIFICA: ✓ thenCombine combina 2 risultati  ✓ allOf aspetta tutti  ✓ anyOf prende primo
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OBIETTIVO:
 * Combinare i risultati di più CompletableFuture.
 *
 * TEORIA:
 *
 * COMBINARE DUE CF:
 * - thenCombine(cf, BiFunction): combina risultati di entrambi
 * - thenAcceptBoth(cf, BiConsumer): consuma entrambi i risultati
 * - runAfterBoth(cf, Runnable): esegue dopo entrambi
 *
 * RACE - PRIMO CHE COMPLETA:
 * - applyToEither(cf, Function): usa il primo risultato disponibile
 * - acceptEither(cf, Consumer): consuma il primo risultato
 * - runAfterEither(cf, Runnable): esegue dopo il primo
 *
 * COMBINARE MOLTI CF:
 * - allOf(cf...): completa quando TUTTI completano (Void)
 * - anyOf(cf...): completa quando UNO completa (Object)
 *
 * @author Studente
 */
public class Esercizio03_Combinazione {

    private static void simulaLatenza(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


    /**
     * ESERCIZIO 3A: Combinare Due Future
     */
    public static class CombinaDue {

        /**
         * TODO: Combina prezzo e sconto per calcolare prezzo finale.
         */
        public static CompletableFuture<Double> calcolaPrezzoFinale(
                CompletableFuture<Double> prezzoFuture,
                CompletableFuture<Double> scontoFuture) {

            // --- SCRIVI IL TUO CODICE QUI ---
            return prezzoFuture.thenCombine(scontoFuture, (prezzo, sconto) -> {
                return prezzo * (1 - sconto / 100);
            });
            // --- FINE CODICE ---
        }

        /**
         * TODO: Aspetta entrambi i servizi e logga il risultato.
         */
        public static CompletableFuture<Void> logEntrambi(
                CompletableFuture<String> servizio1,
                CompletableFuture<String> servizio2) {

            // --- SCRIVI IL TUO CODICE QUI ---
            return servizio1.thenAcceptBoth(servizio2, (r1, r2) -> {
                System.out.println("Servizio 1: " + r1);
                System.out.println("Servizio 2: " + r2);
            });
            // --- FINE CODICE ---
        }

        /**
         * Combina risultati di query parallele.
         */
        public static CompletableFuture<Map<String, Object>> queryParallele() {
            CompletableFuture<String> utente = CompletableFuture.supplyAsync(() -> {
                simulaLatenza(100);
                return "Mario Rossi";
            });

            CompletableFuture<List<String>> ordini = CompletableFuture.supplyAsync(() -> {
                simulaLatenza(150);
                return Arrays.asList("ORD-1", "ORD-2", "ORD-3");
            });

            CompletableFuture<Integer> punti = CompletableFuture.supplyAsync(() -> {
                simulaLatenza(80);
                return 1500;
            });

            // Combina prima utente con ordini
            return utente.thenCombine(ordini, (u, o) -> {
                Map<String, Object> result = new HashMap<>();
                result.put("utente", u);
                result.put("ordini", o);
                return result;
            }).thenCombine(punti, (map, p) -> {
                map.put("punti", p);
                return map;
            });
        }
    }


    /**
     * ESERCIZIO 3B: Race - Primo che Completa
     */
    public static class PrimoVince {

        /**
         * TODO: Query a server multipli, usa la prima risposta.
         */
        public static CompletableFuture<String> queryPrimoServer(
                List<String> serverUrls) {

            if (serverUrls.isEmpty()) {
                return CompletableFuture.completedFuture("Nessun server");
            }

            // Crea CF per ogni server
            List<CompletableFuture<String>> futures = serverUrls.stream()
                    .map(url -> CompletableFuture.supplyAsync(() -> {
                        // Latenza random per simulare server diversi
                        simulaLatenza((long) (Math.random() * 500 + 100));
                        return "Risposta da " + url;
                    }))
                    .collect(Collectors.toList());

            // TODO: Usa applyToEither in catena o anyOf
            // --- SCRIVI IL TUO CODICE QUI ---
            CompletableFuture<String> result = futures.get(0);
            for (int i = 1; i < futures.size(); i++) {
                result = result.applyToEither(futures.get(i), s -> s);
            }
            return result;
            // --- FINE CODICE ---
        }

        /**
         * TODO: Implementa timeout usando race con un CF di timeout.
         */
        public static <T> CompletableFuture<T> conTimeout(
                CompletableFuture<T> future,
                long timeoutMs,
                T defaultValue) {

            // Crea un future che completa dopo il timeout
            CompletableFuture<T> timeout = CompletableFuture.supplyAsync(() -> {
                simulaLatenza(timeoutMs);
                return defaultValue;
            });

            // --- SCRIVI IL TUO CODICE QUI ---
            return future.applyToEither(timeout, x -> x);
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 3C: allOf - Aspetta Tutti
     */
    public static class AspettaTutti {

        /**
         * TODO: Esegui task in parallelo e raccogli tutti i risultati.
         */
        public static CompletableFuture<List<String>> eseguiTutti(
                List<Callable<String>> tasks) {

            // Converti Callable in CompletableFuture
            List<CompletableFuture<String>> futures = tasks.stream()
                    .map(task -> CompletableFuture.supplyAsync(() -> {
                        try {
                            return task.call();
                        } catch (Exception e) {
                            throw new CompletionException(e);
                        }
                    }))
                    .collect(Collectors.toList());

            // TODO: Usa allOf e poi raccogli i risultati
            // --- SCRIVI IL TUO CODICE QUI ---
            return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .thenApply(v -> futures.stream()
                            .map(CompletableFuture::join)
                            .collect(Collectors.toList()));
            // --- FINE CODICE ---
        }

        /**
         * TODO: Scarica dati da più URL in parallelo.
         */
        public static CompletableFuture<Map<String, String>> scaricaTutti(
                List<String> urls) {

            Map<String, CompletableFuture<String>> futureMap = new HashMap<>();

            for (String url : urls) {
                futureMap.put(url, CompletableFuture.supplyAsync(() -> {
                    simulaLatenza((long) (Math.random() * 200 + 100));
                    return "Contenuto di " + url;
                }));
            }

            // --- SCRIVI IL TUO CODICE QUI ---
            CompletableFuture<?>[] allFutures = futureMap.values()
                    .toArray(new CompletableFuture[0]);

            return CompletableFuture.allOf(allFutures)
                    .thenApply(v -> {
                        Map<String, String> risultati = new HashMap<>();
                        futureMap.forEach((url, future) ->
                                risultati.put(url, future.join()));
                        return risultati;
                    });
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 3D: Pattern Avanzati
     */
    public static class PatternAvanzati {

        /**
         * TODO: Implementa parallel map con limite di concorrenza.
         *
         * Elabora elementi in parallelo ma con al massimo N task contemporanei.
         */
        public static <T, R> CompletableFuture<List<R>> parallelMap(
                List<T> items,
                java.util.function.Function<T, R> mapper,
                int maxConcurrency) {

            // Usa un Semaphore per limitare la concorrenza
            Semaphore semaphore = new Semaphore(maxConcurrency);

            List<CompletableFuture<R>> futures = items.stream()
                    .map(item -> CompletableFuture.supplyAsync(() -> {
                        try {
                            semaphore.acquire();
                            try {
                                return mapper.apply(item);
                            } finally {
                                semaphore.release();
                            }
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new CompletionException(e);
                        }
                    }))
                    .collect(Collectors.toList());

            return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .thenApply(v -> futures.stream()
                            .map(CompletableFuture::join)
                            .collect(Collectors.toList()));
        }

        /**
         * TODO: Implementa "first N of M" - aspetta i primi N risultati.
         */
        public static <T> CompletableFuture<List<T>> primiN(
                List<CompletableFuture<T>> futures,
                int n) {

            List<T> risultati = Collections.synchronizedList(new ArrayList<>());
            CompletableFuture<List<T>> result = new CompletableFuture<>();

            // --- SCRIVI IL TUO CODICE QUI ---
            for (CompletableFuture<T> future : futures) {
                future.thenAccept(value -> {
                    risultati.add(value);
                    if (risultati.size() >= n && !result.isDone()) {
                        result.complete(new ArrayList<>(risultati.subList(0, n)));
                    }
                });
            }

            // Fallback se non ci sono abbastanza risultati
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .thenRun(() -> {
                        if (!result.isDone()) {
                            result.complete(new ArrayList<>(risultati));
                        }
                    });
            // --- FINE CODICE ---

            return result;
        }

        /**
         * Retry con backoff esponenziale.
         */
        public static <T> CompletableFuture<T> retryWithBackoff(
                Supplier<CompletableFuture<T>> supplier,
                int maxRetries,
                long initialDelayMs) {

            return supplier.get().exceptionally(e -> null)
                    .thenCompose(result -> {
                        if (result != null) {
                            return CompletableFuture.completedFuture(result);
                        }
                        if (maxRetries <= 0) {
                            return CompletableFuture.failedFuture(
                                    new RuntimeException("Max retries exceeded"));
                        }

                        // Attendi e riprova
                        return CompletableFuture.supplyAsync(() -> {
                                    simulaLatenza(initialDelayMs);
                                    return (T) null;
                                })
                                .thenCompose(v -> retryWithBackoff(
                                        supplier, maxRetries - 1, initialDelayMs * 2));
                    });
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test Esercizio 3A: Combina Due ===");

        CompletableFuture<Double> prezzo = CompletableFuture.supplyAsync(() -> {
            simulaLatenza(100);
            return 100.0;
        });
        CompletableFuture<Double> sconto = CompletableFuture.supplyAsync(() -> {
            simulaLatenza(80);
            return 20.0;  // 20% sconto
        });

        Double prezzoFinale = CombinaDue.calcolaPrezzoFinale(prezzo, sconto).get();
        System.out.println("Prezzo finale (100 - 20%): €" + prezzoFinale);

        System.out.println("\n--- Query Parallele ---");
        Map<String, Object> dati = CombinaDue.queryParallele().get();
        System.out.println("Dati utente: " + dati);

        System.out.println("\n=== Test Esercizio 3B: Primo Vince ===");
        List<String> servers = Arrays.asList("server1.com", "server2.com", "server3.com");
        String risposta = PrimoVince.queryPrimoServer(servers).get();
        System.out.println("Prima risposta: " + risposta);

        System.out.println("\n--- Con Timeout ---");
        CompletableFuture<String> lento = CompletableFuture.supplyAsync(() -> {
            simulaLatenza(2000);
            return "Risposta lenta";
        });
        String conTimeout = PrimoVince.conTimeout(lento, 500, "TIMEOUT!").get();
        System.out.println("Risultato: " + conTimeout);

        System.out.println("\n=== Test Esercizio 3C: Aspetta Tutti ===");
        List<Callable<String>> tasks = Arrays.asList(
                () -> { simulaLatenza(100); return "Task 1"; },
                () -> { simulaLatenza(150); return "Task 2"; },
                () -> { simulaLatenza(80); return "Task 3"; }
        );

        long start = System.currentTimeMillis();
        List<String> risultati = AspettaTutti.eseguiTutti(tasks).get();
        long tempo = System.currentTimeMillis() - start;
        System.out.println("Risultati: " + risultati);
        System.out.println("Tempo: " + tempo + "ms (parallelo, non ~330ms)");

        System.out.println("\n--- Scarica Tutti ---");
        List<String> urls = Arrays.asList("url1.com", "url2.com", "url3.com");
        Map<String, String> contenuti = AspettaTutti.scaricaTutti(urls).get();
        contenuti.forEach((url, content) -> System.out.println(url + " -> " + content));

        System.out.println("\n=== Test Esercizio 3D: Pattern Avanzati ===");

        System.out.println("--- Parallel Map con limite ---");
        List<Integer> numeri = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        start = System.currentTimeMillis();
        List<Integer> quadrati = PatternAvanzati.parallelMap(numeri, n -> {
            simulaLatenza(100);  // Simula elaborazione
            System.out.println(Thread.currentThread().getName() + " elabora " + n);
            return n * n;
        }, 3).get();  // Max 3 concurrent
        tempo = System.currentTimeMillis() - start;
        System.out.println("Quadrati: " + quadrati);
        System.out.println("Tempo: " + tempo + "ms");

        System.out.println("\n--- Primi N di M ---");
        List<CompletableFuture<String>> moltiFutures = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            final int id = i;
            moltiFutures.add(CompletableFuture.supplyAsync(() -> {
                simulaLatenza((long) (Math.random() * 500));
                return "Result-" + id;
            }));
        }
        List<String> primi3 = PatternAvanzati.primiN(moltiFutures, 3).get();
        System.out.println("Primi 3 risultati: " + primi3);

        System.out.println("\n=== Tutti i test completati ===");
    }
}
