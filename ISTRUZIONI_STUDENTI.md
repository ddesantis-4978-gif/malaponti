# 📚 Istruzioni per gli Studenti

## Come Consegnare gli Esercizi di Concorrenza Java

---

## 🎯 Panoramica

Questo documento spiega come:
1. Accettare l'assegnazione su GitHub Classroom
2. Clonare il repository sul tuo computer
3. Completare gli esercizi
4. Consegnare il lavoro

---

## 📋 Prerequisiti

Prima di iniziare, assicurati di avere:

- [ ] **Account GitHub** - Creane uno gratuito su [github.com](https://github.com)
- [ ] **Git installato** - Scaricalo da [git-scm.com](https://git-scm.com)
- [ ] **JDK 11+** - Scaricalo da [adoptium.net](https://adoptium.net)
- [ ] **Un IDE** - Consigliato: IntelliJ IDEA Community (gratuito) o VS Code

### Verifica installazioni

```bash
# Verifica Git
git --version
# Deve mostrare: git version 2.x.x

# Verifica Java
java -version
# Deve mostrare: openjdk version "11.x.x" o superiore

# Verifica Maven (opzionale)
mvn -version
# Deve mostrare: Apache Maven 3.x.x
```

---

## 🚀 STEP 1: Accetta l'Assegnazione

1. **Riceverai un link** dal professore tipo:
   ```
   https://classroom.github.com/a/XXXXXXX
   ```

2. **Clicca sul link** e accedi con il tuo account GitHub

3. **Accetta l'assegnazione** cliccando "Accept this assignment"

4. **Attendi** che GitHub crei la tua copia personale del repository

5. **Copia l'URL** del tuo nuovo repository che sarà tipo:
   ```
   https://github.com/nome-classe/esercitazione-concorrenza-java-TUO_USERNAME
   ```

---

## 💻 STEP 2: Clona il Repository

Apri il terminale e esegui:

```bash
# Vai nella cartella dove vuoi salvare il progetto
cd ~/Documenti/Scuola

# Clona il TUO repository (sostituisci l'URL)
git clone https://github.com/nome-classe/esercitazione-concorrenza-java-TUO_USERNAME.git

# Entra nella cartella del progetto
cd esercitazione-concorrenza-java-TUO_USERNAME
```

### Configura Git (solo la prima volta)

```bash
git config user.name "Il Tuo Nome"
git config user.email "tua.email@studenti.scuola.it"
```

---

## 📝 STEP 3: Completa gli Esercizi

### Struttura del Progetto

```
esercitazione-concorrenza-java/
├── src/main/java/it/itis/concurrency/
│   ├── modulo01_thread_basics/      ← Inizia da qui!
│   │   ├── Esercizio01_CreazioneThread.java
│   │   ├── Esercizio02_Runnable.java
│   │   └── ...
│   ├── modulo02_sincronizzazione/
│   ├── modulo03_executor/
│   └── ...
└── docs/teoria/                      ← Documentazione teorica
```

### Come Lavorare su un Esercizio

1. **Apri il file** dell'esercizio nel tuo IDE

2. **Leggi le istruzioni** nel commento Javadoc all'inizio del file:
   - `OBIETTIVO` - Cosa devi imparare
   - `COSA DEVI FARE (STEPS)` - Passi da seguire
   - `COME VERIFICARE` - Come capire se è corretto

3. **Cerca i TODO** nel codice - sono i punti dove devi scrivere

4. **Implementa** il codice richiesto

5. **Esegui** il programma per testarlo

### Ordine Consigliato

Segui i moduli in ordine:
1. `modulo01_thread_basics` (4 esercizi)
2. `modulo02_sincronizzazione` (4 esercizi)
3. `modulo03_executor` (4 esercizi)
4. `modulo04_fork_join` (3 esercizi)
5. `modulo05_completable_future` (4 esercizi)
6. `modulo06_problemi_classici` (4 esercizi)
7. `modulo07_collections_concurrent` (2 esercizi)

---

## 💾 STEP 4: Salva il Lavoro (Commit)

Dopo aver completato un esercizio (o un gruppo di esercizi):

```bash
# 1. Controlla cosa hai modificato
git status

# 2. Aggiungi i file modificati
git add .

# 3. Crea un commit con un messaggio descrittivo
git commit -m "Completato Esercizio01 del Modulo 1"
```

### Buone Pratiche per i Commit

✅ **FAI** commit frequenti con messaggi chiari:
```bash
git commit -m "Completato Esercizio01: creazione thread"
git commit -m "Completato Esercizio02: implementazione Runnable"
git commit -m "Modulo 1 completato"
```

❌ **EVITA** commit generici:
```bash
git commit -m "update"
git commit -m "fix"
git commit -m "stuff"
```

---

## 📤 STEP 5: Consegna (Push)

Quando vuoi consegnare il lavoro:

```bash
# Carica i tuoi commit su GitHub
git push origin main
```

### Quando fare Push?

- ✅ Alla fine di ogni sessione di lavoro
- ✅ Dopo aver completato un modulo
- ✅ **OBBLIGATORIO** prima della scadenza!

### Verifica la Consegna

1. Vai sul tuo repository GitHub nel browser
2. Controlla che i file siano stati aggiornati
3. Verifica la data dell'ultimo commit

---

## 🔄 Flusso di Lavoro Completo

```
┌─────────────────────────────────────────────────────────┐
│                    FLUSSO GIORNALIERO                   │
├─────────────────────────────────────────────────────────┤
│                                                         │
│   1. Apri il terminale nella cartella del progetto     │
│                          ↓                              │
│   2. (Opzionale) git pull    ← Scarica aggiornamenti   │
│                          ↓                              │
│   3. Lavora sugli esercizi                             │
│                          ↓                              │
│   4. git add .           ← Prepara i file              │
│                          ↓                              │
│   5. git commit -m "..."  ← Salva localmente           │
│                          ↓                              │
│   6. git push            ← Consegna su GitHub          │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

---

## ❓ Risoluzione Problemi

### "Non riesco a fare push"

```bash
# Se ricevi errore di autenticazione, usa:
git push -u origin main

# Potrebbe chiederti le credenziali GitHub
```

### "Ho fatto modifiche sbagliate"

```bash
# Annulla le modifiche NON salvate di un file
git checkout -- nome_file.java

# Annulla TUTTE le modifiche non salvate
git checkout -- .
```

### "Git dice che ci sono conflitti"

Chiedi aiuto al professore - i conflitti si verificano quando modifichi file che sono stati cambiati anche sul server.

### "Ho dimenticato di fare pull"

```bash
git pull --rebase origin main
```

---

## 📊 Come Viene Valutato il Lavoro

Il professore valuterà:

| Criterio | Descrizione |
|----------|-------------|
| **Completezza** | Hai completato tutti gli esercizi richiesti? |
| **Correttezza** | Il codice funziona come richiesto? |
| **Qualità** | Il codice è pulito e ben commentato? |
| **Commit** | Hai fatto commit regolari con messaggi chiari? |
| **Tempistiche** | Hai consegnato entro la scadenza? |

---

## 📞 Supporto

Se hai problemi:

1. **Leggi la documentazione** in `docs/teoria/`
2. **Controlla questo file** per istruzioni Git
3. **Chiedi a un compagno** - collaborare è permesso!
4. **Contatta il professore** per problemi tecnici

---

## ⚠️ Regole Importanti

1. **Il lavoro deve essere TUO** - Puoi discutere con i compagni ma il codice deve essere originale
2. **Non copiare da Internet** - È più importante capire che completare
3. **Rispetta le scadenze** - GitHub registra quando fai push
4. **Fai commit regolari** - Dimostra il tuo progresso nel tempo

---

Buon lavoro! 🚀
