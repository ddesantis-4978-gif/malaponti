package it.itis.concurrency.modulo03_executor;

import java.util.*;
import java.util.concurrent.*;

/**
 * ============================================================================
 * MODULO 3 - ESERCIZIO 3: Callable, Future e InvokeAll/InvokeAny
 * ============================================================================
 *
 * PREREQUISITI:
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ • Aver completato: Esercizio01, Esercizio02                             │
 * │ • Conoscere: ExecutorService, submit(), shutdown()                      │
 * │ • Conoscere: Runnable (ora impariamo Callable per avere risultati)      │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         COME ESEGUIRE L'ESERCIZIO                         ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  Da terminale: javac + java oppure Maven oppure IDE (clicca ▶ su main)   ║
 * ║  mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo03_executor.Esercizio03_CallableFuture"
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                          COSA DEVI FARE (STEPS)                           ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  STEP 1: Leggi la teoria su Callable vs Runnable                         ║
 * ║  STEP 2: Completa Callable Base (3A) - task che restituisce valore       ║
 * ║  STEP 3: Completa Future con Timeout (3B) - get() con tempo massimo      ║
 * ║  STEP 4: Completa invokeAll (3C) - esegui tutti, aspetta tutti           ║
 * ║  STEP 5: Completa invokeAny (3D) - esegui tutti, prendi il primo         ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           COME VERIFICARE                                 ║
 * ╠═══════════════════════════════════════════════════════════════════════════╣
 * ║  ✓ 3A: Somma 1-100 = 5050, Fattoriale 10 = 3628800                       ║
 * ║  ✓ 3B: Task lento lancia TimeoutException                                ║
 * ║  ✓ 3C: invokeAll restituisce tutti i risultati                          ║
 * ║  ✓ 3D: invokeAny restituisce solo il primo completato                   ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 *
 * OUTPUT ATTESO (quando esegui il main):
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ === Test Esercizio 3A: Callable Base ===                                │
 * │ Somma 1-100: 5050                                                       │
 * │ Fattoriale 10: 3628800                                                  │
 * │                                                                         │
 * │ === Test Esercizio 3B: Future.get() con Timeout ===                     │
 * │ Task veloce: risultato ottenuto!                                        │
 * │ Task lento: TimeoutException! (non ha finito in 500ms)                  │
 * │                                                                         │
 * │ === Test Esercizio 3C: invokeAll ===                                    │
 * │ Tutti i 5 task completati simultaneamente                               │
 * │ Risultati: [100, 200, 300, 400, 500]                                    │
 * │                                                                         │
 * │ === Test Esercizio 3D: invokeAny ===                                    │
 * │ Primo risultato disponibile: X (il più veloce vince!)                   │
 * │ Gli altri task vengono cancellati                                       │
 * │                                                                         │
 * │ === Tutti i test completati ===                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 *
 * OBIETTIVO:
 * Padroneggiare Callable per task con risultato e Future per gestire
 * il risultato asincrono.
 *
 * TEORIA:
 *
 * CALLABLE<V> vs RUNNABLE:
 * - Runnable.run(): void, no eccezioni checked
 * - Callable.call(): V (risultato), può lanciare Exception
 *
 * FUTURE<V>:
 * Rappresenta il risultato di un'operazione asincrona.
 *
 * Metodi principali:
 * - get(): blocca finché il risultato non è pronto
 * - get(timeout, unit): blocca con timeout
 * - isDone(): controlla se completato
 * - isCancelled(): controlla se cancellato
 * - cancel(mayInterrupt): tenta di cancellare
 *
 * INVOKEALL vs INVOKEANY:
 * - invokeAll(tasks): esegue tutti, ritorna quando TUTTI completati
 * - invokeAny(tasks): esegue tutti, ritorna quando il PRIMO completa
 *
 * @author Studente
 */
public class Esercizio03_CallableFuture {

    /**
     * ESERCIZIO 3A: Callable Base
     *
     * Crea Callable per diversi tipi di calcoli.
     */
    public static class CallableFactory {

        /**
         * TODO: Crea un Callable che calcola la somma da 1 a n.
         */
        public static Callable<Long> creaSommatore(int n) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return () -> {
                long somma = 0;
                for (int i = 1; i <= n; i++) {
                    somma += i;
                }
                return somma;
            };
            // --- FINE CODICE ---
        }

        /**
         * TODO: Crea un Callable che cerca un elemento in una lista.
         * Ritorna l'indice se trovato, -1 altrimenti.
         */
        public static <T> Callable<Integer> cercaElemento(List<T> lista, T elemento) {
            // --- SCRIVI IL TUO CODICE QUI ---
            return () -> {
                for (int i = 0; i < lista.size(); i++) {
                    if (lista.get(i).equals(elemento)) {
                        return i;
                    }
                }
                return -1;
            };
            // --- FINE CODICE ---
        }

        /**
         * TODO: Crea un Callable che può fallire.
         * Simula una chiamata a servizio esterno.
         *
         * @param probabilitaSuccesso Probabilità di successo (0.0 - 1.0)
         */
        public static Callable<String> creaChiamataEsterna(
                String servizio,
                double probabilitaSuccesso) {

            return () -> {
                // Simula latenza
                Thread.sleep((long) (Math.random() * 500 + 100));

                if (Math.random() < probabilitaSuccesso) {
                    return "Risposta da " + servizio;
                } else {
                    throw new RuntimeException("Servizio " + servizio + " non disponibile");
                }
            };
        }
    }


    /**
     * ESERCIZIO 3B: Gestione Future
     *
     * Impara a gestire correttamente i Future.
     */
    public static class GestioneFuture {

        /**
         * TODO: Esegui un task con timeout.
         * Se il task non completa in tempo, cancellalo.
         *
         * @return Optional.empty() se timeout, altrimenti il risultato
         */
        public static <T> Optional<T> eseguiConTimeout(
                ExecutorService executor,
                Callable<T> task,
                long timeoutMs) {

            Future<T> future = executor.submit(task);

            try {
                // --- SCRIVI IL TUO CODICE QUI ---
                // Usa future.get(timeout, unit)
                // Gestisci TimeoutException

                return Optional.of(future.get(timeoutMs, TimeUnit.MILLISECONDS));
            } catch (TimeoutException e) {
                future.cancel(true);  // Interrompi il task
                return Optional.empty();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return Optional.empty();
            } catch (ExecutionException e) {
                throw new RuntimeException("Task fallito", e.getCause());
            }
            // --- FINE CODICE ---
        }

        /**
         * TODO: Attendi più Future e raccogli i risultati.
         * Ignora i task falliti, raccogli solo quelli completati.
         */
        public static <T> List<T> attendiTutti(List<Future<T>> futures) {
            List<T> risultati = new ArrayList<>();

            // --- SCRIVI IL TUO CODICE QUI ---
            for (Future<T> future : futures) {
                try {
                    risultati.add(future.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    System.err.println("Task fallito: " + e.getCause().getMessage());
                }
            }
            // --- FINE CODICE ---

            return risultati;
        }

        /**
         * TODO: Attendi il primo Future che completa con successo.
         */
        public static <T> Optional<T> attendiPrimo(List<Future<T>> futures) {
            // --- SCRIVI IL TUO CODICE QUI ---
            // Polling: controlla periodicamente chi ha finito

            while (!futures.isEmpty()) {
                Iterator<Future<T>> it = futures.iterator();
                while (it.hasNext()) {
                    Future<T> future = it.next();
                    if (future.isDone()) {
                        try {
                            return Optional.of(future.get());
                        } catch (Exception e) {
                            it.remove();  // Rimuovi quelli falliti
                        }
                    }
                }
                try {
                    Thread.sleep(10);  // Breve pausa tra i controlli
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return Optional.empty();
                }
            }
            return Optional.empty();
            // --- FINE CODICE ---
        }
    }


    /**
     * ESERCIZIO 3C: InvokeAll e InvokeAny
     *
     * Metodi bulk dell'ExecutorService per gestire gruppi di task.
     */
    public static class BulkOperations {

        /**
         * TODO: Usa invokeAll per eseguire calcoli paralleli.
         *
         * Calcola la somma di più range in parallelo.
         */
        public static long sommaParallela(int totale, int numChunk)
                throws InterruptedException, ExecutionException {

            ExecutorService executor = Executors.newFixedThreadPool(numChunk);
            List<Callable<Long>> tasks = new ArrayList<>();

            int chunkSize = totale / numChunk;
            for (int i = 0; i < numChunk; i++) {
                int da = i * chunkSize + 1;
                int a = (i == numChunk - 1) ? totale : (i + 1) * chunkSize;

                // Crea task per questo chunk
                final int finalDa = da;
                final int finalA = a;
                tasks.add(() -> {
                    long somma = 0;
                    for (int n = finalDa; n <= finalA; n++) {
                        somma += n;
                    }
                    return somma;
                });
            }

            // TODO: Usa invokeAll e somma i risultati
            // --- SCRIVI IL TUO CODICE QUI ---
            try {
                List<Future<Long>> futures = executor.invokeAll(tasks);

                long totaleFinale = 0;
                for (Future<Long> f : futures) {
                    totaleFinale += f.get();
                }
                return totaleFinale;
            } finally {
                executor.shutdown();
            }
            // --- FINE CODICE ---
        }

        /**
         * TODO: Usa invokeAny per ottenere il primo risultato disponibile.
         *
         * Scenario: query a più server mirror, prendi la prima risposta.
         */
        public static String queryPrimoServer(List<String> serverUrls)
                throws InterruptedException, ExecutionException {

            ExecutorService executor = Executors.newCachedThreadPool();

            List<Callable<String>> queries = new ArrayList<>();
            for (String url : serverUrls) {
                queries.add(() -> {
                    // Simula latenza variabile
                    Thread.sleep((long) (Math.random() * 1000));
                    return "Risposta da " + url;
                });
            }

            // TODO: Usa invokeAny per ottenere la prima risposta
            // --- SCRIVI IL TUO CODICE QUI ---
            try {
                return executor.invokeAny(queries);
            } finally {
                executor.shutdown();
            }
            // --- FINE CODICE ---
        }

        /**
         * TODO: Usa invokeAll con timeout globale.
         *
         * Tutti i task che non completano in tempo vengono cancellati.
         */
        public static List<String> queryConTimeout(
                List<Callable<String>> queries,
                long timeoutMs)
                throws InterruptedException {

            ExecutorService executor = Executors.newCachedThreadPool();
            List<String> risultati = new ArrayList<>();

            // --- SCRIVI IL TUO CODICE QUI ---
            try {
                List<Future<String>> futures = executor.invokeAll(
                        queries, timeoutMs, TimeUnit.MILLISECONDS);

                for (Future<String> f : futures) {
                    if (!f.isCancelled()) {
                        try {
                            risultati.add(f.get());
                        } catch (ExecutionException e) {
                            // Ignora task falliti
                        }
                    }
                }
            } finally {
                executor.shutdown();
            }
            // --- FINE CODICE ---

            return risultati;
        }
    }


    /**
     * ESERCIZIO 3D: Pattern Map-Reduce con ExecutorService
     *
     * Implementa un semplice word count distribuito.
     */
    public static class MapReduceSimple {

        /**
         * TODO: Conta le occorrenze di parole in più documenti in parallelo.
         *
         * 1. MAP: ogni thread conta le parole in un documento
         * 2. REDUCE: combina i conteggi parziali
         */
        public static Map<String, Integer> wordCount(List<String> documenti)
                throws InterruptedException, ExecutionException {

            ExecutorService executor = Executors.newFixedThreadPool(
                    Math.min(documenti.size(), Runtime.getRuntime().availableProcessors()));

            // FASE MAP: crea task che contano parole per ogni documento
            List<Callable<Map<String, Integer>>> mapTasks = new ArrayList<>();

            for (String doc : documenti) {
                mapTasks.add(() -> {
                    Map<String, Integer> conteggio = new HashMap<>();
                    // TODO: Conta le parole nel documento
                    // Hint: split per spazi, lowercase, incrementa contatore

                    // --- SCRIVI IL TUO CODICE QUI ---
                    String[] parole = doc.toLowerCase().split("\\s+");
                    for (String parola : parole) {
                        if (!parola.isEmpty()) {
                            conteggio.merge(parola, 1, Integer::sum);
                        }
                    }
                    // --- FINE CODICE ---

                    return conteggio;
                });
            }

            // Esegui tutti i map in parallelo
            List<Future<Map<String, Integer>>> futures = executor.invokeAll(mapTasks);

            // FASE REDUCE: combina i risultati
            Map<String, Integer> risultatoFinale = new HashMap<>();

            // TODO: Combina tutti i conteggi parziali
            // --- SCRIVI IL TUO CODICE QUI ---
            for (Future<Map<String, Integer>> future : futures) {
                Map<String, Integer> parziale = future.get();
                for (Map.Entry<String, Integer> entry : parziale.entrySet()) {
                    risultatoFinale.merge(entry.getKey(), entry.getValue(), Integer::sum);
                }
            }
            // --- FINE CODICE ---

            executor.shutdown();
            return risultatoFinale;
        }
    }


    // =========================================================================
    // METODO MAIN PER TESTING MANUALE
    // =========================================================================

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test Esercizio 3A: Callable Factory ===");

        ExecutorService exec = Executors.newCachedThreadPool();

        Future<Long> sommaFuture = exec.submit(CallableFactory.creaSommatore(100));
        System.out.println("Somma 1-100: " + sommaFuture.get() + " (atteso: 5050)");

        List<String> lista = Arrays.asList("mela", "banana", "arancia", "kiwi");
        Future<Integer> cercaFuture = exec.submit(CallableFactory.cercaElemento(lista, "arancia"));
        System.out.println("Indice 'arancia': " + cercaFuture.get() + " (atteso: 2)");

        exec.shutdown();

        System.out.println("\n=== Test Esercizio 3B: Gestione Future ===");

        ExecutorService executor = Executors.newSingleThreadExecutor();

        // Test timeout
        Optional<String> risultato = GestioneFuture.eseguiConTimeout(executor,
                () -> {
                    Thread.sleep(500);
                    return "Completato";
                }, 1000);
        System.out.println("Con timeout 1000ms: " + risultato.orElse("TIMEOUT"));

        risultato = GestioneFuture.eseguiConTimeout(executor,
                () -> {
                    Thread.sleep(500);
                    return "Completato";
                }, 100);
        System.out.println("Con timeout 100ms: " + risultato.orElse("TIMEOUT"));

        executor.shutdown();

        System.out.println("\n=== Test Esercizio 3C: InvokeAll ===");

        long somma = BulkOperations.sommaParallela(1000000, 4);
        long atteso = (long) 1000000 * 1000001 / 2;
        System.out.println("Somma 1-1000000: " + somma + " (atteso: " + atteso + ")");

        System.out.println("\n--- InvokeAny ---");
        List<String> servers = Arrays.asList(
                "server1.example.com",
                "server2.example.com",
                "server3.example.com"
        );
        String primaRisposta = BulkOperations.queryPrimoServer(servers);
        System.out.println("Prima risposta: " + primaRisposta);

        System.out.println("\n=== Test Esercizio 3D: Map-Reduce ===");

        List<String> documenti = Arrays.asList(
                "ciao mondo come stai ciao",
                "il mondo è bello oggi",
                "ciao a tutti oggi è una bella giornata",
                "il mondo gira mondo"
        );

        Map<String, Integer> wordCount = MapReduceSimple.wordCount(documenti);
        System.out.println("Word count:");
        wordCount.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(5)
                .forEach(e -> System.out.println("  " + e.getKey() + ": " + e.getValue()));

        System.out.println("\n=== Tutti i test completati ===");
    }
}
