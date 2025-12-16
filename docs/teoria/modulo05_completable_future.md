# Modulo 5: CompletableFuture

## Indice
1. [Introduzione a CompletableFuture](#introduzione-a-completablefuture)
2. [Creazione di CompletableFuture](#creazione-di-completablefuture)
3. [Trasformazione: thenApply e thenCompose](#trasformazione-thenapply-e-thencompose)
4. [Combinazione di Future](#combinazione-di-future)
5. [Gestione degli Errori](#gestione-degli-errori)
6. [Async vs Non-Async](#async-vs-non-async)
7. [Analogie dalla Vita Reale](#analogie-dalla-vita-reale)
8. [Pattern Comuni](#pattern-comuni)
9. [FAQ e Misconceptions](#faq-e-misconceptions)
10. [Checklist di Comprensione](#checklist-di-comprensione)

---

## Introduzione a CompletableFuture

CompletableFuture (Java 8+) rappresenta il risultato di un'operazione asincrona
che può essere completata in futuro. A differenza di Future, permette di:
- Comporre operazioni asincrone
- Gestire errori in modo funzionale
- Combinare più future insieme

```
┌─────────────────────────────────────────────────────────────────────┐
│              FUTURE vs COMPLETABLEFUTURE                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   FUTURE (Java 5)                                                  │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Future<String> future = executor.submit(callable);        │  │
│   │                                                             │  │
│   │   // BLOCCA finché il risultato non è pronto!              │  │
│   │   String result = future.get();                             │  │
│   │                                                             │  │
│   │   ┌─────────┐         ┌─────────┐                          │  │
│   │   │ Thread  │━━━━━━━━▶│ BLOCCATO│━━━━━━▶ ottiene result    │  │
│   │   │  Main   │  get()  │ ASPETTA │                          │  │
│   │   └─────────┘         └─────────┘                          │  │
│   │                                                             │  │
│   │   Problemi:                                                 │  │
│   │   ✗ get() blocca il thread                                 │  │
│   │   ✗ Non si possono comporre futures                        │  │
│   │   ✗ Gestione errori macchinosa (try/catch)                 │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   COMPLETABLEFUTURE (Java 8+)                                      │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   CompletableFuture.supplyAsync(() -> getData())            │  │
│   │       .thenApply(data -> process(data))                     │  │
│   │       .thenAccept(result -> save(result));                  │  │
│   │                                                             │  │
│   │   ┌─────────┐   supplyAsync    ┌─────────┐                 │  │
│   │   │ Thread  │━━━━━━━━━━━━━━━━━▶│ NON     │                 │  │
│   │   │  Main   │   continua!      │ BLOCCATO│                 │  │
│   │   └─────────┘                  └─────────┘                 │  │
│   │        │                                                    │  │
│   │        │ thenApply (callback automatico quando pronto)      │  │
│   │        ▼                                                    │  │
│   │   ┌─────────────────────────────────────────────────┐      │  │
│   │   │  getData() ──▶ process() ──▶ save()            │      │  │
│   │   │     ↑              ↑            ↑               │      │  │
│   │   │  eseguiti in background, concatenati!           │      │  │
│   │   └─────────────────────────────────────────────────┘      │  │
│   │                                                             │  │
│   │   Vantaggi:                                                 │  │
│   │   ✓ Non blocca                                             │  │
│   │   ✓ Composizione fluente                                   │  │
│   │   ✓ Gestione errori elegante                               │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Creazione di CompletableFuture

```
┌─────────────────────────────────────────────────────────────────────┐
│                MODI PER CREARE UN COMPLETABLEFUTURE                 │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   1. supplyAsync - con valore di ritorno                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  CompletableFuture<String> cf = CompletableFuture           │  │
│   │      .supplyAsync(() -> {                                   │  │
│   │          return fetchData();  // Supplier<T>                │  │
│   │      });                                                    │  │
│   │                                                             │  │
│   │  Thread: ForkJoinPool.commonPool() (default)                │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   2. runAsync - senza valore di ritorno                            │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  CompletableFuture<Void> cf = CompletableFuture             │  │
│   │      .runAsync(() -> {                                      │  │
│   │          doSomething();  // Runnable                        │  │
│   │      });                                                    │  │
│   │                                                             │  │
│   │  Ritorna: CompletableFuture<Void>                          │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   3. Con Executor custom                                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  ExecutorService myPool = Executors.newFixedThreadPool(10); │  │
│   │                                                             │  │
│   │  CompletableFuture.supplyAsync(                             │  │
│   │      () -> fetchData(),                                     │  │
│   │      myPool  // Usa il tuo pool!                            │  │
│   │  );                                                         │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   4. Già completato (per testing/valori immediati)                 │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  // Già completato con valore                               │  │
│   │  CompletableFuture<String> cf =                             │  │
│   │      CompletableFuture.completedFuture("valore");           │  │
│   │                                                             │  │
│   │  // Già fallito                                             │  │
│   │  CompletableFuture<String> failed =                         │  │
│   │      CompletableFuture.failedFuture(new Exception());       │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   5. Vuoto da completare manualmente                               │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  CompletableFuture<String> cf = new CompletableFuture<>();  │  │
│   │                                                             │  │
│   │  // Più tardi...                                            │  │
│   │  cf.complete("risultato");        // Completa normalmente   │  │
│   │  // oppure                                                  │  │
│   │  cf.completeExceptionally(ex);    // Completa con errore    │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Trasformazione: thenApply e thenCompose

La differenza tra `thenApply` e `thenCompose` è CRUCIALE:

```
┌─────────────────────────────────────────────────────────────────────┐
│              thenApply vs thenCompose                               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   thenApply: Trasforma il valore (Function<T, U>)                  │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   CF<String>  ───thenApply(s -> s.length())───▶  CF<Integer>│  │
│   │                                                             │  │
│   │   "hello"  ────────────────────────────────────▶  5         │  │
│   │                                                             │  │
│   │   La funzione ritorna un VALORE normale (Integer)          │  │
│   │   Il risultato è wrappato in CompletableFuture             │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   thenCompose: Concatena CompletableFuture (flatMap)               │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   CF<String>  ───thenCompose(s -> fetchAsync(s))───▶  CF<T> │  │
│   │                                                             │  │
│   │   La funzione ritorna un ALTRO CompletableFuture           │  │
│   │   Il risultato è "appiattito" (flattened)                  │  │
│   │                                                             │  │
│   │   SENZA thenCompose:                                       │  │
│   │   CF<String> ──thenApply(s -> fetchAsync(s))──▶ CF<CF<T>>  │  │
│   │                                        ↑                    │  │
│   │                               NESTED! Brutto!              │  │
│   │                                                             │  │
│   │   CON thenCompose:                                         │  │
│   │   CF<String> ──thenCompose(s -> fetchAsync(s))──▶ CF<T>    │  │
│   │                                        ↑                    │  │
│   │                               Appiattito! Pulito!          │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   ANALOGIA: map vs flatMap negli Stream                            │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Stream:                   CompletableFuture:             │  │
│   │   map()         ──────────▶  thenApply()                   │  │
│   │   flatMap()     ──────────▶  thenCompose()                 │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Famiglia di metodi then*

```
┌─────────────────────────────────────────────────────────────────────┐
│                    METODI DI TRASFORMAZIONE                         │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   thenApply(Function<T,U>)                                         │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  CF<String> → thenApply(s -> s.toUpperCase()) → CF<String>  │  │
│   │  Trasforma T → U                                            │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   thenAccept(Consumer<T>)                                          │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  CF<String> → thenAccept(s -> println(s)) → CF<Void>        │  │
│   │  Consuma T, non ritorna nulla                               │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   thenRun(Runnable)                                                │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  CF<String> → thenRun(() -> cleanup()) → CF<Void>           │  │
│   │  Esegue azione, ignora input                                │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   thenCompose(Function<T, CF<U>>)                                  │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │  CF<String> → thenCompose(s -> fetchAsync(s)) → CF<Data>    │  │
│   │  Concatena operazioni async                                  │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   VERSIONI ASYNC (esegue callback su altro thread):                │
│   - thenApplyAsync()                                               │
│   - thenAcceptAsync()                                              │
│   - thenRunAsync()                                                 │
│   - thenComposeAsync()                                             │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Esempio Pratico

```java
CompletableFuture<String> result =
    CompletableFuture.supplyAsync(() -> fetchUserId())    // "user123"
        .thenApply(id -> fetchUserName(id))               // "Mario"
        .thenApply(name -> "Ciao, " + name)               // "Ciao, Mario"
        .thenCompose(greeting ->
            sendNotificationAsync(greeting))              // async call
        .thenApply(response -> response.getStatus());     // "OK"
```

---

## Combinazione di Future

```
┌─────────────────────────────────────────────────────────────────────┐
│                  COMBINARE MULTIPLE FUTURES                         │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   1. thenCombine: Combina DUE future                               │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │    CF<String> name      CF<Integer> age                     │  │
│   │         │                    │                              │  │
│   │         └────────┬───────────┘                              │  │
│   │                  │                                          │  │
│   │          thenCombine((n, a) -> n + " ha " + a + " anni")   │  │
│   │                  │                                          │  │
│   │                  ▼                                          │  │
│   │          CF<String> "Mario ha 30 anni"                      │  │
│   │                                                             │  │
│   │   CompletableFuture<String> combined = nameFuture           │  │
│   │       .thenCombine(ageFuture, (name, age) ->               │  │
│   │           name + " ha " + age + " anni");                   │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   2. allOf: Aspetta TUTTI i future                                 │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │    CF1        CF2        CF3        CF4                     │  │
│   │     │          │          │          │                      │  │
│   │     └──────────┴──────────┴──────────┘                      │  │
│   │                     │                                       │  │
│   │               allOf(CF1, CF2, CF3, CF4)                     │  │
│   │                     │                                       │  │
│   │                     ▼                                       │  │
│   │              CF<Void> (completa quando TUTTI completano)    │  │
│   │                                                             │  │
│   │   CompletableFuture<Void> all = CompletableFuture.allOf(    │  │
│   │       future1, future2, future3                             │  │
│   │   );                                                        │  │
│   │                                                             │  │
│   │   // Per ottenere i risultati:                              │  │
│   │   all.thenRun(() -> {                                       │  │
│   │       String r1 = future1.join();                           │  │
│   │       String r2 = future2.join();                           │  │
│   │       String r3 = future3.join();                           │  │
│   │   });                                                       │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   3. anyOf: Prende il PRIMO che completa                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │    CF1        CF2        CF3        CF4                     │  │
│   │     │          │          │          │                      │  │
│   │     │          │ ←── Completa per primo!                   │  │
│   │     │          │          │          │                      │  │
│   │     └──────────┴──────────┴──────────┘                      │  │
│   │                     │                                       │  │
│   │               anyOf(CF1, CF2, CF3, CF4)                     │  │
│   │                     │                                       │  │
│   │                     ▼                                       │  │
│   │         CF<Object> con risultato del primo                  │  │
│   │                                                             │  │
│   │   // Utile per: timeout, server ridondanti, cache + fetch   │  │
│   │   CompletableFuture<Object> fastest = CompletableFuture     │  │
│   │       .anyOf(fromCache, fromDB, fromAPI);                   │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   4. thenAcceptBoth: Consuma due futures                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   future1.thenAcceptBoth(future2, (result1, result2) -> {   │  │
│   │       // usa entrambi i risultati                           │  │
│   │       process(result1, result2);                            │  │
│   │   });                                                       │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Pattern: Fetch Parallelo con allOf

```java
// Fetch 3 dati in parallelo, combina quando tutti pronti
CompletableFuture<User> userFuture = fetchUserAsync(userId);
CompletableFuture<List<Order>> ordersFuture = fetchOrdersAsync(userId);
CompletableFuture<Settings> settingsFuture = fetchSettingsAsync(userId);

CompletableFuture<UserDashboard> dashboard = CompletableFuture
    .allOf(userFuture, ordersFuture, settingsFuture)
    .thenApply(v -> new UserDashboard(
        userFuture.join(),
        ordersFuture.join(),
        settingsFuture.join()
    ));
```

---

## Gestione degli Errori

```
┌─────────────────────────────────────────────────────────────────────┐
│                     GESTIONE ERRORI                                 │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   1. exceptionally: Gestisce errori, ritorna valore alternativo    │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │      ┌─────────┐    errore!     ┌─────────────┐            │  │
│   │      │ CF<T>   │───────────────▶│exceptionally│───▶ CF<T>  │  │
│   │      └─────────┘                └─────────────┘            │  │
│   │                                        │                    │  │
│   │                                  valore di fallback         │  │
│   │                                                             │  │
│   │   CompletableFuture<String> safe = riskyOperation()         │  │
│   │       .exceptionally(ex -> {                                │  │
│   │           log.error("Errore: " + ex.getMessage());          │  │
│   │           return "valore default";  // DEVE ritornare T    │  │
│   │       });                                                   │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   2. handle: Gestisce SEMPRE (successo O errore)                   │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │      ┌─────────┐                ┌────────┐                 │  │
│   │      │ CF<T>   │───────────────▶│ handle │───▶ CF<U>       │  │
│   │      └─────────┘   successo     └────────┘                 │  │
│   │           │        o errore          │                      │  │
│   │           │                    BiFunction<T, Throwable, U> │  │
│   │           │                                                 │  │
│   │   CompletableFuture<String> result = operation()            │  │
│   │       .handle((value, error) -> {                           │  │
│   │           if (error != null) {                              │  │
│   │               return "fallback";                            │  │
│   │           }                                                 │  │
│   │           return value.toUpperCase();                       │  │
│   │       });                                                   │  │
│   │                                                             │  │
│   │   NOTA: handle riceve (value, null) se successo             │  │
│   │         handle riceve (null, error) se errore               │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   3. whenComplete: Osserva il risultato (non trasforma)            │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   CompletableFuture<String> logged = operation()            │  │
│   │       .whenComplete((value, error) -> {                     │  │
│   │           if (error != null) {                              │  │
│   │               log.error("Failed", error);                   │  │
│   │           } else {                                          │  │
│   │               log.info("Got: " + value);                    │  │
│   │           }                                                 │  │
│   │       });                                                   │  │
│   │                                                             │  │
│   │   DIFFERENZA da handle:                                     │  │
│   │   - whenComplete NON cambia il tipo/valore                  │  │
│   │   - Se c'era errore, resta errore                           │  │
│   │   - Utile per logging/cleanup                               │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   DIAGRAMMA DI FLUSSO ERRORI:                                      │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   supplyAsync() ──▶ thenApply() ──▶ thenApply() ──▶ ...    │  │
│   │        │                 │                │                 │  │
│   │     errore?           errore?          errore?             │  │
│   │        │                 │                │                 │  │
│   │        └────────────────┴────────────────┘                  │  │
│   │                         │                                   │  │
│   │                         ▼                                   │  │
│   │              exceptionally() / handle()                     │  │
│   │                         │                                   │  │
│   │                         ▼                                   │  │
│   │                   recovery / fallback                       │  │
│   │                                                             │  │
│   │   Gli errori "saltano" i thenApply fino al primo handler!  │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Esempio: Pipeline con Error Handling

```java
CompletableFuture<OrderResult> result =
    getOrderAsync(orderId)
        .thenApply(order -> validateOrder(order))
        .thenCompose(order -> processPaymentAsync(order))
        .thenApply(payment -> createShipment(payment))
        .exceptionally(ex -> {
            // Gestisce QUALSIASI errore nella catena
            log.error("Order failed: " + ex.getMessage());
            return OrderResult.failed(ex.getMessage());
        });
```

---

## Async vs Non-Async

```
┌─────────────────────────────────────────────────────────────────────┐
│                    ASYNC vs NON-ASYNC                               │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   thenApply vs thenApplyAsync                                      │
│                                                                     │
│   NON-ASYNC (thenApply):                                           │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Thread A                                                  │  │
│   │   ┌────────────────────────────────────────────────────┐   │  │
│   │   │ supplyAsync ────────▶ thenApply ────────▶ done     │   │  │
│   │   │     ↑                     ↑                         │   │  │
│   │   │  esegue              esegue sullo STESSO thread    │   │  │
│   │   │  su pool             che ha completato il primo     │   │  │
│   │   └────────────────────────────────────────────────────┘   │  │
│   │                                                             │  │
│   │   La callback viene eseguita dal thread che ha completato  │  │
│   │   lo stage precedente (può essere il thread chiamante!)   │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   ASYNC (thenApplyAsync):                                          │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Thread A                      Thread B                    │  │
│   │   ┌──────────────────┐         ┌──────────────────┐        │  │
│   │   │ supplyAsync      │         │ thenApplyAsync   │        │  │
│   │   │      │           │         │       │          │        │  │
│   │   │      ▼           │──────▶  │       ▼          │        │  │
│   │   │    done          │         │     done         │        │  │
│   │   └──────────────────┘         └──────────────────┘        │  │
│   │                                                             │  │
│   │   La callback viene eseguita su un ALTRO thread dal pool   │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   QUANDO USARE ASYNC?                                              │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   USA thenApply (non-async) quando:                        │  │
│   │   ✓ La callback è veloce (< 1ms)                           │  │
│   │   ✓ Non vuoi overhead di scheduling                        │  │
│   │   ✓ Non importa su quale thread esegue                     │  │
│   │                                                             │  │
│   │   USA thenApplyAsync quando:                               │  │
│   │   ✓ La callback è lenta/pesante                            │  │
│   │   ✓ Vuoi controllare il pool di esecuzione                 │  │
│   │   ✓ Vuoi evitare di bloccare il thread completante         │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Analogie dalla Vita Reale

### Analogia 1: L'Ordine al Ristorante

```
┌─────────────────────────────────────────────────────────────────────┐
│          COMPLETABLEFUTURE = ORDINE AL RISTORANTE                   │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   FUTURE TRADIZIONALE (bloccante):                                 │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Tu: "Vorrei una pizza"                                    │  │
│   │   Cameriere: "Aspetti qui in piedi"                         │  │
│   │                                                             │  │
│   │   ┌─────┐         ┌─────────────────────┐                  │  │
│   │   │ TU  │ ═══════▶│ ASPETTI IN PIEDI... │═══▶ Ricevi pizza │  │
│   │   └─────┘  30 min │ (non fai nulla)     │                  │  │
│   │                   └─────────────────────┘                  │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   COMPLETABLEFUTURE (callback):                                    │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Tu: "Vorrei una pizza, mi chiami quando è pronta"         │  │
│   │   Cameriere: "Certo, si accomodi!"                          │  │
│   │                                                             │  │
│   │   ┌─────┐         ┌─────────────────────┐                  │  │
│   │   │ TU  │ ═══════▶│ Ti siedi, chatti,   │                  │  │
│   │   └─────┘         │ bevi un aperitivo   │                  │  │
│   │      ▲            └─────────────────────┘                  │  │
│   │      │                                                      │  │
│   │      │   🔔 "La sua pizza è pronta!"                       │  │
│   │      │                                                      │  │
│   │      └──────── thenAccept(pizza -> mangia(pizza))          │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   thenApply = "quando la pizza è pronta, aggiungici del pepe"     │
│   thenCompose = "quando la pizza è pronta, ordina il dolce"       │
│   exceptionally = "se la pizza è bruciata, dammi la margherita"   │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Analogia 2: Lo Shopping Online

```
┌─────────────────────────────────────────────────────────────────────┐
│              allOf / anyOf = SHOPPING ONLINE                        │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   allOf = "Aspetta TUTTI i pacchi"                                 │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Ordine Amazon: 3 pacchi                                   │  │
│   │                                                             │  │
│   │   📦 Pacco 1 (da Milano)     ──────▶ arrivato!             │  │
│   │   📦 Pacco 2 (da Roma)       ──────────────▶ arrivato!     │  │
│   │   📦 Pacco 3 (da Napoli)     ────────────────────▶ arrivato!│  │
│   │                                                   │          │  │
│   │                                                   │          │  │
│   │   allOf().thenRun(() -> apriTuttiIPacchi())  ◀───┘          │  │
│   │                                                             │  │
│   │   Inizi ad aprire solo quando TUTTI sono arrivati          │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
│   anyOf = "Vai con il primo corriere"                              │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                                                             │  │
│   │   Cerchi un prodotto su più siti:                          │  │
│   │                                                             │  │
│   │   🌐 Amazon     ──────▶ risposta!  ◀═══ PRIMO!             │  │
│   │   🌐 eBay       ────────────▶ risposta                      │  │
│   │   🌐 AliExpress ──────────────────────▶ risposta            │  │
│   │                      │                                      │  │
│   │                      │                                      │  │
│   │   anyOf().thenAccept(r -> mostraPrezzo(r))                 │  │
│   │                                                             │  │
│   │   Mostri il prezzo del PRIMO che risponde                  │  │
│   │                                                             │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Analogia 3: La Catena di Montaggio

```
┌─────────────────────────────────────────────────────────────────────┐
│           PIPELINE = CATENA DI MONTAGGIO                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   CompletableFuture pipeline = catena di montaggio automatica      │
│                                                                     │
│   supplyAsync()     thenApply()    thenApply()    thenAccept()     │
│        │                │              │               │            │
│        ▼                ▼              ▼               ▼            │
│   ┌─────────┐      ┌─────────┐    ┌─────────┐    ┌─────────┐       │
│   │MATERIA  │ ───▶ │ TAGLIA  │───▶│ ASSEMBLA│───▶│ IMBALLA │       │
│   │ PRIMA   │      │         │    │         │    │         │       │
│   └─────────┘      └─────────┘    └─────────┘    └─────────┘       │
│        │                │              │               │            │
│        │                │              │               │            │
│        └────────────────┴──────────────┴───────────────┘            │
│                              │                                      │
│                              ▼                                      │
│                   exceptionally() = CONTROLLO QUALITÀ               │
│                              │                                      │
│                   "Se c'è un difetto, scarta e riprova"            │
│                                                                     │
│   Il pezzo si muove automaticamente da una stazione all'altra!     │
│   Non devi aspettare manualmente a ogni passaggio.                 │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Pattern Comuni

### Pattern 1: Timeout

```java
CompletableFuture<String> withTimeout = operation()
    .orTimeout(5, TimeUnit.SECONDS)  // Java 9+
    .exceptionally(ex -> "timeout!");

// Pre-Java 9
CompletableFuture<String> result = operation();
ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
scheduler.schedule(
    () -> result.completeExceptionally(new TimeoutException()),
    5, TimeUnit.SECONDS
);
```

### Pattern 2: Retry

```java
public static <T> CompletableFuture<T> retry(
        Supplier<CompletableFuture<T>> supplier,
        int maxRetries) {

    CompletableFuture<T> cf = supplier.get();
    for (int i = 0; i < maxRetries; i++) {
        cf = cf.exceptionally(ex -> supplier.get().join());
    }
    return cf;
}

// Uso
CompletableFuture<String> result = retry(
    () -> fetchFromAPI(),
    3  // 3 tentativi
);
```

### Pattern 3: Default Value on Timeout

```java
CompletableFuture<String> result = operation()
    .completeOnTimeout("default", 5, TimeUnit.SECONDS);  // Java 9+
```

---

## FAQ e Misconceptions

### ❌ Misconception 1: "CompletableFuture è sempre asincrono"

```
┌─────────────────────────────────────────────────────────────────────┐
│   SBAGLIATO: le callback possono eseguire sul thread chiamante!    │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   CompletableFuture<String> cf = CompletableFuture                  │
│       .completedFuture("hello")  // Già completato!                │
│       .thenApply(s -> {                                            │
│           System.out.println(Thread.currentThread().getName());     │
│           return s.toUpperCase();                                   │
│       });                                                           │
│                                                                     │
│   Output: "main"  ← Eseguito sul thread main, non su pool!         │
│                                                                     │
│   Se vuoi GARANTIRE esecuzione asincrona, usa versioni *Async      │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ❌ Misconception 2: "exceptionally cattura solo il primo errore"

```
┌─────────────────────────────────────────────────────────────────────┐
│   exceptionally cattura errori da QUALSIASI stage precedente!      │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   supplyAsync() → thenApply() → thenApply() → exceptionally()      │
│        │              │             │               │               │
│      errore?       errore?       errore?    cattura TUTTI          │
│        └─────────────┴─────────────┴────────────────┘               │
│                                                                     │
│   L'errore "salta" tutti i thenApply fino a exceptionally          │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ❌ Misconception 3: "join() è uguale a get()"

```
┌─────────────────────────────────────────────────────────────────────┐
│   join() e get() sono SIMILI ma non identici!                      │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   get():                                                           │
│   - Throws checked exceptions (ExecutionException)                 │
│   - Richiede try/catch                                             │
│   - Può avere timeout: get(1, TimeUnit.SECONDS)                    │
│                                                                     │
│   join():                                                          │
│   - Throws unchecked exception (CompletionException)               │
│   - Non richiede try/catch                                         │
│   - Non supporta timeout                                           │
│                                                                     │
│   Preferisci join() per lambda e stream (meno boilerplate)        │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### ✓ Best Practices

```
┌─────────────────────────────────────────────────────────────────────┐
│                     BEST PRACTICES                                  │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│   1. USA SEMPRE exceptionally() O handle()                         │
│      Gli errori silenziosi sono pericolosi                         │
│                                                                     │
│   2. PREFERISCI thenCompose A thenApply NESTED                     │
│      Evita CompletableFuture<CompletableFuture<T>>                 │
│                                                                     │
│   3. SPECIFICA L'EXECUTOR PER OPERAZIONI I/O                       │
│      Il commonPool è per CPU-bound, non I/O                        │
│                                                                     │
│   4. EVITA get() NEL CODICE DI PRODUZIONE                          │
│      Blocca il thread! Usa callback invece                         │
│                                                                     │
│   5. USA orTimeout() O completeOnTimeout() (Java 9+)               │
│      Non lasciare future che pendono per sempre                    │
│                                                                     │
│   6. ATTENZIONE AL COMMON POOL                                     │
│      È condiviso da parallelStream(), altri CF, Fork/Join          │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Checklist di Comprensione

Prima di procedere al modulo successivo, verifica di saper rispondere:

### Creazione
- [ ] Come creo un CompletableFuture che esegue codice async?
- [ ] Qual è la differenza tra supplyAsync e runAsync?
- [ ] Come specifico un executor custom?

### Trasformazione
- [ ] Quando uso thenApply?
- [ ] Quando uso thenCompose?
- [ ] Qual è la differenza tra le versioni sync e async?

### Combinazione
- [ ] Come combino due futures con thenCombine?
- [ ] Quando uso allOf vs anyOf?
- [ ] Come ottengo i risultati dopo allOf?

### Error Handling
- [ ] Come gestisco gli errori con exceptionally?
- [ ] Qual è la differenza tra handle e whenComplete?
- [ ] Gli errori "saltano" i thenApply?

### Best Practices
- [ ] Quando usare le versioni *Async?
- [ ] Perché evitare get() nel codice di produzione?
- [ ] Come gestisco i timeout?

---

## Navigazione

| Precedente | Indice | Successivo |
|------------|--------|------------|
| [Modulo 4: Fork/Join](modulo04_fork_join.md) | [README](../../README.md) | [Modulo 6: Problemi Classici](modulo06_problemi_classici.md) |
