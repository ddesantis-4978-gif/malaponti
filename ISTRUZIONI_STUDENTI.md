# Istruzioni per gli Studenti

## Esercitazione Concorrenza Java

---

## Prerequisiti

Prima di iniziare, assicurati di avere installato:

- [ ] **JDK 11 o superiore** - Scaricalo da [adoptium.net](https://adoptium.net)
- [ ] **Git** - Scaricalo da [git-scm.com](https://git-scm.com)
- [ ] **Un IDE** - Consigliato: IntelliJ IDEA Community (gratuito) o VS Code

### Verifica installazione

Apri il terminale e verifica:

```bash
java -version
# Deve mostrare: openjdk version "11.x.x" o superiore

git --version
# Deve mostrare: git version 2.x.x
```

---

## STEP 1: Scarica il Repository

Apri il terminale e esegui:

```bash
# Vai nella cartella dove vuoi salvare il progetto
cd ~/Documenti

# Scarica il repository
git clone https://github.com/cmeducardano/esercitazione-concorrenza-java.git

# Entra nella cartella
cd esercitazione-concorrenza-java
```

Oppure scarica come ZIP da GitHub (pulsante verde "Code" → "Download ZIP").

---

## STEP 2: Apri il Progetto

### Con IntelliJ IDEA
1. File → Open
2. Seleziona la cartella `esercitazione-concorrenza-java`
3. Clicca "Trust Project"

### Con VS Code
1. File → Open Folder
2. Seleziona la cartella `esercitazione-concorrenza-java`
3. Installa l'estensione "Extension Pack for Java" se richiesto

---

## STEP 3: Lavora sugli Esercizi

### Struttura del Progetto

```
esercitazione-concorrenza-java/
├── src/main/java/it/itis/concurrency/
│   ├── modulo01_thread_basics/      ← Inizia da qui!
│   ├── modulo02_sincronizzazione/
│   ├── modulo03_executor/
│   ├── modulo04_fork_join/
│   ├── modulo05_completable_future/
│   ├── modulo06_problemi_classici/
│   └── modulo07_collezioni_concorrenti/
└── docs/teoria/                      ← Documentazione teorica
```

### Come Usare lo Scaffolding

Ogni file di esercizio ha una struttura precisa. Ecco come leggerla e usarla:

#### 1. INTESTAZIONE DEL FILE

All'inizio di ogni file trovi un commento con tutte le informazioni:

```
╔═══════════════════════════════════════════════════════════════╗
║  PREREQUISITI         → Cosa devi già sapere                  ║
║  COME ESEGUIRE        → 3 metodi per eseguire il programma    ║
║  COSA DEVI FARE       → Steps numerati da seguire             ║
║  COME VERIFICARE      → Criteri per capire se è corretto      ║
║  TEORIA               → Spiegazione del concetto              ║
║  OUTPUT ATTESO        → Esempio di output corretto            ║
╚═══════════════════════════════════════════════════════════════╝
```

**Leggi SEMPRE queste sezioni prima di iniziare a scrivere codice!**

#### 2. TROVARE DOVE SCRIVERE

Nel codice, cerca questi marcatori:

```java
// TODO: Descrizione di cosa devi fare
// 1. Prima istruzione
// 2. Seconda istruzione
// 3. Terza istruzione

// --- SCRIVI IL TUO CODICE QUI ---

        ← Il tuo codice va QUI, tra i due marcatori

// --- FINE CODICE ---
```

**IMPORTANTE:**
- Scrivi SOLO tra `SCRIVI IL TUO CODICE QUI` e `FINE CODICE`
- NON modificare il codice fuori da questi blocchi
- Segui le istruzioni numerate nel TODO

#### 3. USARE I METODI HELPER

Ogni esercizio fornisce metodi già pronti per aiutarti:

```java
// Metodi helper già forniti - USALI!
protected void stampaConteggio(int n) { ... }
protected void stampaMessaggio(String msg) { ... }
public int getConteggioAttuale() { ... }
```

**Non riscrivere questi metodi** - sono già implementati, devi solo chiamarli.

#### 4. ESEMPIO PRATICO

Ecco un TODO e come completarlo:

```java
// TODO: Implementa il ciclo di conteggio
// 1. Usa un ciclo for da 1 a maxConteggio
// 2. Per ogni iterazione:
//    a. Stampa il numero corrente usando stampaConteggio()
//    b. Aggiorna conteggioAttuale
//    c. Usa Thread.sleep(delayMs) per attendere
// 3. Alla fine stampa "Completato!" usando stampaMessaggio()

// --- SCRIVI IL TUO CODICE QUI ---

for (int i = 1; i <= maxConteggio; i++) {
    stampaConteggio(i);
    conteggioAttuale = i;
    try {
        Thread.sleep(delayMs);
    } catch (InterruptedException e) {
        e.printStackTrace();
    }
}
stampaMessaggio("Completato!");

// --- FINE CODICE ---
```

#### 5. VERIFICARE L'OUTPUT

Confronta il tuo output con la sezione `OUTPUT ATTESO`:

```
OUTPUT ATTESO:
┌─────────────────────────────────────────────────────────────┐
│ [ContatoreTh] Conteggio: 1                                  │
│ [ContatoreTh] Conteggio: 2                                  │
│ ...                                                         │
│ [ContatoreTh] Completato!                                   │
│ Conteggio finale: 5                                         │
└─────────────────────────────────────────────────────────────┘
```

**Nota:** Con i thread, l'ordine delle righe può variare. È normale!

#### 6. ESEGUIRE IL PROGRAMMA

**Da IDE (consigliato):**
- Clicca ▶ accanto a `public static void main`

**Da terminale:**
```bash
# Compila
javac -d target src/main/java/it/itis/concurrency/modulo01_thread_basics/Esercizio01_CreazioneThread.java

# Esegui
java -cp target it.itis.concurrency.modulo01_thread_basics.Esercizio01_CreazioneThread
```

**Con Maven:**
```bash
mvn compile exec:java -Dexec.mainClass="it.itis.concurrency.modulo01_thread_basics.Esercizio01_CreazioneThread"
```

### Ordine Consigliato

Segui i moduli in ordine:

| # | Modulo | Esercizi | Argomento |
|---|--------|----------|-----------|
| 1 | thread_basics | 4 | Creazione e gestione thread |
| 2 | sincronizzazione | 4 | Race condition, synchronized, lock |
| 3 | executor | 4 | ExecutorService, ThreadPool |
| 4 | fork_join | 3 | Divide et impera parallelo |
| 5 | completable_future | 4 | Programmazione asincrona |
| 6 | problemi_classici | 4 | Produttore-consumatore, filosofi |
| 7 | collezioni_concorrenti | 2 | ConcurrentHashMap, Atomic |

---

## STEP 4: Dimostra il Funzionamento

Per ogni esercizio completato, devi fornire una **prova di funzionamento**.

### Opzione A: Screenshot dell'Output (Consigliata)

1. Esegui il programma
2. Cattura lo screenshot della console con l'output:
   - **Windows**: `Win + Shift + S` → seleziona l'area
   - **Mac**: `Cmd + Shift + 4` → seleziona l'area
   - **Linux**: `Print Screen` o usa `gnome-screenshot`
3. Salva l'immagine come `Esercizio01_output.png`

**Esempio di screenshot corretto:**
```
┌─────────────────────────────────────────────────────────┐
│  Console Output                                         │
├─────────────────────────────────────────────────────────┤
│  > Esercizio01_CreazioneThread                         │
│  Thread principale: main                                │
│  Thread secondario avviato: Thread-0                   │
│  Conteggio: 1                                          │
│  Conteggio: 2                                          │
│  Conteggio: 3                                          │
│  Thread secondario terminato                           │
│  Conteggio finale: 3                                   │
│                                                        │
│  Process finished with exit code 0                     │
└─────────────────────────────────────────────────────────┘
```

### Opzione B: Copia dell'Output Testuale

1. Esegui il programma
2. Seleziona tutto l'output nella console (`Ctrl+A`)
3. Copia (`Ctrl+C`)
4. Incolla in un file `Esercizio01_output.txt`

### Opzione C: Video Breve (per esercizi complessi)

Per gli esercizi della Settimana 4 (Problemi Classici), puoi registrare un breve video (30-60 secondi):

1. Registra lo schermo mentre esegui il programma
2. Mostra l'output che dimostra il corretto funzionamento
3. Salva come `Esercizio22_demo.mp4`

**Strumenti gratuiti per registrare:**
- **Windows**: Xbox Game Bar (`Win + G`)
- **Mac**: QuickTime Player → File → Nuova registrazione schermo
- **Online**: [screencastify.com](https://screencastify.com)

---

## STEP 5: Consegna su Google Classroom

### 1. Prepara la Cartella di Consegna

```
consegna_COGNOME_NOME/
├── codice/
│   ├── modulo01/
│   │   ├── Esercizio01_CreazioneThread.java
│   │   ├── Esercizio02_Runnable.java
│   │   └── ...
│   ├── modulo02/
│   │   └── ...
│   └── ...
│
└── prove_funzionamento/
    ├── modulo01/
    │   ├── Esercizio01_output.png
    │   ├── Esercizio02_output.png
    │   └── ...
    ├── modulo02/
    │   └── ...
    └── ...
```

### 2. Crea un File ZIP

- **Windows**: Tasto destro sulla cartella → "Comprimi in file ZIP"
- **Mac**: Tasto destro → "Comprimi"
- **Linux**: `zip -r consegna_COGNOME_NOME.zip consegna_COGNOME_NOME/`

### 3. Carica su Google Classroom

1. Vai su [classroom.google.com](https://classroom.google.com)
2. Apri il corso
3. Trova l'assegnazione "Esercitazione Concorrenza Java"
4. Clicca "Aggiungi" → "File"
5. Carica il file ZIP
6. Clicca "Consegna"

### Checklist Pre-Consegna

Prima di consegnare, verifica:

```
[ ] Tutti i file .java richiesti sono presenti
[ ] Ogni esercizio ha la sua prova di funzionamento (screenshot/txt/video)
[ ] I TODO nel codice sono stati completati (non devono esserci più)
[ ] Il codice compila senza errori
[ ] La cartella è organizzata come indicato sopra
[ ] Il file ZIP non supera i 50MB
```

---

## Uso dell'Intelligenza Artificiale

```
╔═══════════════════════════════════════════════════════════════════════════╗
║                        POLICY SULL'USO DELL'AI                            ║
╠═══════════════════════════════════════════════════════════════════════════╣
║                                                                           ║
║  L'uso di strumenti AI (ChatGPT, Claude, Copilot, ecc.) è AMMESSO         ║
║                                                                           ║
║  A CONDIZIONE CHE:                                                        ║
║                                                                           ║
║  ✓ Sai spiegare OGNI riga di codice che consegni                         ║
║  ✓ Sai giustificare le scelte progettuali                                ║
║  ✓ Sai rispondere a domande sul funzionamento                            ║
║  ✓ Capisci i concetti di concorrenza applicati                           ║
║                                                                           ║
╠═══════════════════════════════════════════════════════════════════════════╣
║                                                                           ║
║  ⚠  ATTENZIONE: Potresti essere INTERROGATO sul codice consegnato        ║
║                                                                           ║
║  Se non sai rispondere → il codice non è considerato tuo                 ║
║                                                                           ║
╚═══════════════════════════════════════════════════════════════════════════╝

### Esempi di Domande per Verifica Competenze

**MODULO 1 - Thread Basics**
```
Q: Che differenza c'è tra chiamare start() e chiamare run() direttamente?
   → start() crea un nuovo thread, run() esegue nel thread corrente

Q: Se creo 3 thread e li avvio, in che ordine vengono eseguiti?
   → Non c'è ordine garantito, lo scheduler del SO decide

Q: Cosa fa Thread.join()? Perché è utile?
   → Blocca il thread corrente finché il thread target non termina

Q: Un thread può essere riavviato dopo che è terminato?
   → No, un thread può essere avviato una sola volta
```

**MODULO 2 - Sincronizzazione**
```
Q: Cos'è una race condition? Fammi un esempio pratico.
   → Due thread modificano la stessa variabile contemporaneamente

Q: Che differenza c'è tra synchronized e ReentrantLock?
   → Lock offre tryLock(), timeout, fairness, multiple conditions

Q: Quali sono le 4 condizioni necessarie per un deadlock?
   → Mutua esclusione, hold & wait, no preemption, attesa circolare

Q: Se due thread incrementano una variabile int 1000 volte ciascuno,
   il risultato finale sarà sempre 2000?
   → No, senza sincronizzazione può essere qualsiasi valore ≤ 2000
```

**MODULO 3 - Executor**
```
Q: Perché usare un ThreadPool invece di creare thread manualmente?
   → Riuso thread, controllo risorse, gestione coda, performance

Q: Che differenza c'è tra submit() e execute()?
   → submit() restituisce Future, execute() restituisce void

Q: Quando useresti CachedThreadPool vs FixedThreadPool?
   → Cached per task brevi e variabili, Fixed per carico prevedibile

Q: Cosa succede se non chiami shutdown() su un ExecutorService?
   → L'applicazione non termina, i thread del pool restano attivi
```

**MODULO 4 - Fork/Join**
```
Q: Cos'è il work stealing e perché è efficiente?
   → Thread inattivi "rubano" task dalla coda di altri thread

Q: Quando conviene dividere un task e quando no?
   → Dividere se il costo di divisione < beneficio parallelismo

Q: Che differenza c'è tra RecursiveTask e RecursiveAction?
   → RecursiveTask restituisce un valore, RecursiveAction no

Q: Perché si usa una soglia (threshold) nel Fork/Join?
   → Sotto una certa dimensione, il costo di fork > beneficio
```

**MODULO 5 - CompletableFuture**
```
Q: Che differenza c'è tra thenApply() e thenCompose()?
   → thenApply: T→U, thenCompose: T→CompletableFuture<U>

Q: Come gestisci un errore in una catena di CompletableFuture?
   → exceptionally(), handle(), o whenComplete()

Q: Cosa fa allOf()? E anyOf()?
   → allOf: completa quando tutti completano, anyOf: quando uno completa

Q: Perché CompletableFuture è meglio di Future?
   → Non bloccante, componibile, gestione errori, callbacks
```

**MODULO 6 - Problemi Classici**
```
Q: Nel Produttore-Consumatore, perché si usa una BlockingQueue?
   → Gestisce automaticamente attesa quando piena/vuota

Q: Come eviti il deadlock nel problema dei Filosofi?
   → Ordinamento risorse, limite filosofi, asimmetria

Q: Nel Reader-Writer, perché i lettori possono essere multipli?
   → Lettura non modifica i dati, nessun conflitto

Q: Cos'è un Semaforo e quando lo useresti?
   → Limita accessi concorrenti a una risorsa (es. pool connessioni)
```

**MODULO 7 - Collezioni Concorrenti**
```
Q: Perché ConcurrentHashMap è meglio di synchronized HashMap?
   → Lock per segmenti, non globale; maggiore parallelismo

Q: Quando useresti CopyOnWriteArrayList?
   → Molte letture, poche scritture (es. lista listener)

Q: Cos'è un'operazione atomica? Perché AtomicInteger è thread-safe?
   → Operazione indivisibile; usa Compare-And-Swap (CAS)

Q: Che differenza c'è tra volatile e Atomic?
   → volatile: visibilità; Atomic: visibilità + operazioni atomiche
```

**DOMANDE TRASVERSALI**
```
Q: Mostrami nel tuo codice dove potrebbe verificarsi un problema
   di concorrenza se rimuovessi la sincronizzazione.

Q: Spiega passo passo cosa succede quando esegui questo metodo
   con 2 thread contemporaneamente.

Q: Se l'output è diverso ogni volta che esegui, è un bug?
   → Dipende: se il risultato finale è corretto, è normale

Q: Cosa significa "thread-safe"?
   → Il codice funziona correttamente con accesso multi-thread
```
```

### Come Usare l'AI in Modo Efficace

1. **USA l'AI per capire**, non solo per copiare
2. **Chiedi spiegazioni** del codice generato
3. **Modifica il codice** per assicurarti di averlo compreso
4. **Testa varianti** per vedere cosa succede
5. **Prendi appunti** sui concetti nuovi

### Esempio di Studio Corretto

```
❌ SBAGLIATO:
   "Scrivi il codice per l'esercizio 1A" → Copia/Incolla → Consegna

✓ CORRETTO:
   1. Prova a risolvere da solo
   2. Se bloccato, chiedi: "Spiega come funziona Thread.sleep()"
   3. Leggi la spiegazione
   4. Scrivi il codice tu stesso
   5. Se non funziona, chiedi: "Perché questo codice dà errore?"
   6. Correggi e comprendi
```

---

## Risoluzione Problemi

### "java: command not found"
Java non è installato o non è nel PATH. Reinstalla JDK da [adoptium.net](https://adoptium.net).

### "git: command not found"
Git non è installato. Scaricalo da [git-scm.com](https://git-scm.com).

### Il codice non compila
- Controlla di aver completato tutti i TODO
- Verifica la sintassi (parentesi, punto e virgola)
- Leggi il messaggio di errore per capire il problema

### L'output non è quello atteso
- Rileggi la sezione "COME VERIFICARE" nell'esercizio
- Confronta il tuo output con quello atteso
- I thread possono produrre output in ordine diverso (è normale!)

---

## Documentazione

Per ogni modulo c'è un documento teorico in `docs/teoria/`:

- `modulo01_thread_basics.md` - Come Java gestisce i thread
- `modulo02_sincronizzazione.md` - Problemi di concorrenza
- `modulo03_executor.md` - Framework Executor
- `modulo04_fork_join.md` - Fork/Join e parallelismo
- `modulo05_completable_future.md` - Programmazione asincrona
- `modulo06_problemi_classici.md` - Problemi classici di sincronizzazione
- `modulo07_collezioni_concorrenti.md` - Collezioni thread-safe

---

Buon lavoro!
