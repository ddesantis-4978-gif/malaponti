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

### Come Svolgere un Esercizio

1. **Apri il file** dell'esercizio (es. `Esercizio01_CreazioneThread.java`)

2. **Leggi le istruzioni** nel commento all'inizio:
   - `OBIETTIVO` - Cosa devi imparare
   - `COSA DEVI FARE` - Passi da seguire
   - `COME VERIFICARE` - Come capire se è corretto

3. **Cerca i TODO** nel codice - sono i punti dove devi scrivere

4. **Implementa** il codice richiesto

5. **Esegui** il programma:
   - IntelliJ/VS Code: clicca ▶ accanto al metodo `main`
   - Terminale: `javac NomeFile.java && java NomeFile`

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

## STEP 4: Consegna su Google Classroom

Quando hai completato gli esercizi richiesti:

### 1. Prepara i File

Crea una cartella con i file completati:
```
consegna_COGNOME_NOME/
├── modulo01/
│   ├── Esercizio01_CreazioneThread.java
│   ├── Esercizio02_Runnable.java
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
