# Istruzioni per i Docenti

> **DOCUMENTO RISERVATO** - Non includere nel template GitHub Classroom per gli studenti.
>
> Questo file deve rimanere SOLO nel repository principale del corso, non nelle copie degli studenti.

---

## Indice

1. [Setup GitHub Classroom](#1-setup-github-classroom)
2. [Creare un Assignment](#2-creare-un-assignment)
3. [Gestire le Consegne](#3-gestire-le-consegne)
4. [Valutazione degli Elaborati](#4-valutazione-degli-elaborati)
5. [Griglia di Valutazione](#5-griglia-di-valutazione)
6. [Soluzioni degli Esercizi](#6-soluzioni-degli-esercizi)
7. [Problemi Comuni](#7-problemi-comuni)
8. [Checklist Pre-Assegnazione](#8-checklist-pre-assegnazione)

---

## 1. Setup GitHub Classroom

### 1.1 Prerequisiti

- Account GitHub (docente)
- Account GitHub Education (consigliato per funzionalità extra)
- Questo repository come "template"

### 1.2 Creare la Classroom

1. Vai su [classroom.github.com](https://classroom.github.com)
2. Clicca **"New classroom"**
3. Seleziona l'organizzazione GitHub della scuola (o creane una)
4. Dai un nome alla classroom (es. "5A-Informatica-2024")
5. Invita eventuali docenti collaboratori

### 1.3 Collegare il Roster (Elenco Studenti)

1. Nella classroom, vai su **"Students"**
2. Puoi:
   - Importare da Google Classroom
   - Importare da file CSV
   - Creare manualmente l'elenco
3. Gli studenti collegheranno il loro GitHub al nome nell'elenco

---

## 2. Creare un Assignment

### 2.1 Preparare il Template

Prima di creare l'assignment, configura questo repository come template:

1. Vai nelle **Settings** del repository
2. Spunta **"Template repository"**
3. **IMPORTANTE**: Rimuovi o sposta `ISTRUZIONI_DOCENTI.md` prima di creare l'assignment

### 2.2 Creare l'Assignment

1. Nella classroom, clicca **"New assignment"**
2. Configura:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    CONFIGURAZIONE ASSIGNMENT                             │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  Titolo: "Esercitazione Concorrenza Java"                               │
│                                                                          │
│  Deadline: [imposta data e ora]                                          │
│                                                                          │
│  Tipo: ○ Individual  ○ Group                                            │
│        └── Consigliato per questo corso                                 │
│                                                                          │
│  Repository visibility: ○ Public  ● Private                             │
│                         └── IMPORTANTE: Usa Private!                    │
│                                                                          │
│  Template repository: cmeducardano/esercitazione-concorrenza-java       │
│                                                                          │
│  Grant admin access: □ No                                                │
│                      └── Gli studenti non devono modificare settings    │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### 2.3 Opzioni Avanzate

**Autograding** (valutazione automatica):
- Puoi aggiungere test automatici
- Esempio: verificare che il codice compili

```yaml
# Esempio test di compilazione
- name: "Compila il progetto"
  setup: ""
  run: "mvn compile"
  comparison: "included"
  expected_output: "BUILD SUCCESS"
  points: 10
```

**Starter Code**:
- Tutto il contenuto del template verrà copiato
- Gli studenti vedranno i TODO da completare

---

## 3. Gestire le Consegne

### 3.1 Monitorare i Repository

Dalla dashboard della classroom puoi vedere:

```
┌─────────────────────────────────────────────────────────────────────────┐
│  STUDENTE              REPOSITORY                  ULTIMO COMMIT        │
├─────────────────────────────────────────────────────────────────────────┤
│  Mario Rossi           esercitazione-...-mrossi    2 ore fa ✓          │
│  Anna Verdi            esercitazione-...-averdi    1 giorno fa ✓       │
│  Luca Bianchi          esercitazione-...-lbianchi  Non accettato ✗     │
│  ...                                                                    │
└─────────────────────────────────────────────────────────────────────────┘
```

### 3.2 Scaricare Tutti i Repository

Usa lo strumento `classroom-assistant` o questo script:

```bash
#!/bin/bash
# download_submissions.sh
# Scarica tutti i repository degli studenti

CLASSROOM_ORG="nome-organizzazione"
ASSIGNMENT_PREFIX="esercitazione-concorrenza-java"

# Lista tutti i repository dell'assignment
gh repo list $CLASSROOM_ORG --limit 100 | grep $ASSIGNMENT_PREFIX | while read repo _; do
    echo "Clonando $repo..."
    gh repo clone $repo submissions/$(basename $repo)
done
```

### 3.3 Verificare le Consegne Prima della Deadline

```bash
# Controlla l'ultimo commit di ogni studente
for dir in submissions/*/; do
    echo "=== $(basename $dir) ==="
    cd "$dir"
    git log -1 --format="%ai - %s"
    cd ../..
done
```

---

## 4. Valutazione degli Elaborati

### 4.1 Script di Verifica Automatica

Crea uno script per verificare rapidamente le soluzioni:

```bash
#!/bin/bash
# verifica_esercizi.sh

STUDENT_DIR=$1

echo "=== Verifica esercizi per: $STUDENT_DIR ==="

cd "$STUDENT_DIR"

# Compila
echo -n "Compilazione: "
if mvn compile -q 2>/dev/null; then
    echo "✓ OK"
else
    echo "✗ FALLITA"
    exit 1
fi

# Esegui ogni modulo
for modulo in modulo01 modulo02 modulo03 modulo04 modulo05 modulo06 modulo07; do
    echo ""
    echo "--- $modulo ---"

    for esercizio in src/main/java/it/itis/concurrency/${modulo}_*/*.java; do
        classname=$(basename $esercizio .java)
        package="it.itis.concurrency.${modulo}_*"

        echo -n "  $classname: "

        # Verifica che abbia modificato il file (non solo TODO)
        if grep -q "// TODO" "$esercizio"; then
            echo "⚠ TODO non completati"
        else
            echo "✓ Completato"
        fi
    done
done
```

### 4.2 Cosa Controllare Manualmente

Per ogni esercizio, verifica:

| Criterio | Cosa Cercare |
|----------|--------------|
| **Correttezza** | Il codice produce l'output atteso? |
| **Thread Safety** | Ha usato synchronized/lock dove necessario? |
| **Comprensione** | I commenti mostrano comprensione del concetto? |
| **Stile** | Codice leggibile e ben formattato? |
| **Originalità** | È lavoro proprio? (confronta con altri studenti) |

---

## 5. Griglia di Valutazione

### 5.1 Valutazione per Modulo

```
┌─────────────────────────────────────────────────────────────────────────┐
│                       GRIGLIA DI VALUTAZIONE                             │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  MODULO 1 - Thread Basics (4 esercizi)                    Max: 20 punti │
│  ├── Esercizio 1A: Creazione Thread                              5 pt   │
│  ├── Esercizio 1B: Calcolo con Thread                            5 pt   │
│  ├── Esercizio 1C: Thread multipli                               5 pt   │
│  └── Esercizio 1D: Join e coordinazione                          5 pt   │
│                                                                          │
│  MODULO 2 - Sincronizzazione (4 esercizi)                 Max: 25 punti │
│  ├── Esercizio 2A: Race Condition (identificazione)              5 pt   │
│  ├── Esercizio 2B: Synchronized                                  7 pt   │
│  ├── Esercizio 2C: Lock espliciti                                7 pt   │
│  └── Esercizio 2D: Deadlock (identificazione/risoluzione)        6 pt   │
│                                                                          │
│  MODULO 3 - Executor Framework (4 esercizi)               Max: 20 punti │
│  ├── Esercizio 3A: ExecutorService base                          5 pt   │
│  ├── Esercizio 3B: ThreadPool                                    5 pt   │
│  ├── Esercizio 3C: Callable e Future                             5 pt   │
│  └── Esercizio 3D: ScheduledExecutor                             5 pt   │
│                                                                          │
│  MODULO 4 - Fork/Join (3 esercizi)                        Max: 15 punti │
│  ├── Esercizio 4A: ForkJoin base                                 5 pt   │
│  ├── Esercizio 4B: RecursiveTask avanzato                        5 pt   │
│  └── Esercizio 4C: Parallel Arrays                               5 pt   │
│                                                                          │
│  MODULO 5 - CompletableFuture (4 esercizi)                Max: 20 punti │
│  ├── Esercizio 5A: CompletableFuture base                        5 pt   │
│  ├── Esercizio 5B: Composizione                                  5 pt   │
│  ├── Esercizio 5C: Combinazione                                  5 pt   │
│  └── Esercizio 5D: Error handling                                5 pt   │
│                                                                          │
│  MODULO 6 - Problemi Classici (4 esercizi)                Max: 20 punti │
│  ├── Esercizio 6A: Produttore-Consumatore                        5 pt   │
│  ├── Esercizio 6B: Filosofi a Cena                               5 pt   │
│  ├── Esercizio 6C: Reader-Writer                                 5 pt   │
│  └── Esercizio 6D: Barbiere                                      5 pt   │
│                                                                          │
│  MODULO 7 - Collections Concurrent (2 esercizi)           Max: 10 punti │
│  ├── Esercizio 7A: Concurrent Collections                        5 pt   │
│  └── Esercizio 7B: Atomic Variables                              5 pt   │
│                                                                          │
├─────────────────────────────────────────────────────────────────────────┤
│  BONUS                                                                   │
│  ├── Commit regolari e messaggi chiari                          +5 pt   │
│  ├── Codice particolarmente elegante                            +5 pt   │
│  └── Gestione edge case                                         +5 pt   │
│                                                                          │
│  PENALITÀ                                                                │
│  ├── Consegna in ritardo (per ogni giorno)                     -10 pt   │
│  ├── Codice copiato da compagni                          ZERO PUNTI     │
│  └── TODO non rimossi / codice non funzionante                  -5 pt   │
│                                                                          │
├─────────────────────────────────────────────────────────────────────────┤
│  TOTALE MASSIMO: 130 punti + 15 bonus = 145 punti                       │
│                                                                          │
│  CONVERSIONE IN VOTO:                                                    │
│  ├── 130-145: 10        ├── 78-90: 7         ├── 39-51: 4               │
│  ├── 117-129: 9         ├── 65-77: 6         └── 0-38: 3                │
│  └── 91-116: 8          └── 52-64: 5                                    │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### 5.2 Template Feedback per Studente

```markdown
## Valutazione Esercitazione Concorrenza Java

**Studente**: [Nome]
**Data Consegna**: [Data]
**Ultimo Commit**: [Hash]

### Riepilogo Punteggio

| Modulo | Punteggio | Note |
|--------|-----------|------|
| Modulo 1 | /20 | |
| Modulo 2 | /25 | |
| Modulo 3 | /20 | |
| Modulo 4 | /15 | |
| Modulo 5 | /20 | |
| Modulo 6 | /20 | |
| Modulo 7 | /10 | |
| **Totale** | **/130** | |
| Bonus | | |
| Penalità | | |
| **FINALE** | **/130** | **VOTO: ** |

### Commenti Dettagliati

**Punti di Forza:**
-

**Aree di Miglioramento:**
-

**Suggerimenti:**
-
```

---

## 6. Soluzioni degli Esercizi

> **NOTA**: Le soluzioni complete sono in un repository separato privato.
> Contattare il coordinatore del corso per l'accesso.

### 6.1 Hint per la Correzione

**Modulo 1 - Valori Attesi:**
- Esercizio 1A: `getConteggioAttuale() = 5`
- Esercizio 1B: `getRisultato() = 5050` (somma 1-100)
- Esercizio 1C: Output con prefissi [Alfa-XX] e [Beta-YY]

**Modulo 2 - Valori Attesi:**
- Esercizio 2A: Contatore finale ≠ 20000 (race condition)
- Esercizio 2B: Contatore finale = 20000 (con synchronized)
- Esercizio 2D: Nessun deadlock, tutti i filosofi mangiano

**Modulo 4 - Valori Attesi:**
- Esercizio 4A: Somma corretta dell'array
- Esercizio 4B: MergeSort parallelo funzionante

---

## 7. Problemi Comuni

### 7.1 Studenti che Non Riescono ad Accettare l'Assignment

**Causa**: Account GitHub non verificato o problema con l'organizzazione.

**Soluzione**:
1. Far verificare l'email su GitHub
2. Verificare che l'organizzazione accetti nuovi membri
3. Inviare nuovamente il link

### 7.2 Studenti che Pushano sulla Branch Sbagliata

**Causa**: Non hanno letto le istruzioni.

**Soluzione**:
```bash
# Lo studente deve fare:
git checkout main
git push origin main
```

### 7.3 Conflitti di Merge

**Causa**: Lo studente ha modificato file che non doveva toccare.

**Soluzione**: Istruire lo studente a:
```bash
git stash
git pull origin main
git stash pop
# Risolvere conflitti manualmente
```

### 7.4 Repository Vuoto o Solo README

**Causa**: Lo studente non ha fatto push.

**Soluzione**:
1. Verificare che abbiano commit locali (`git log`)
2. Verificare la configurazione del remote (`git remote -v`)
3. Verificare le credenziali GitHub

---

## 8. Checklist Pre-Assegnazione

Prima di distribuire l'assignment agli studenti:

```
□ Repository configurato come template
□ ISTRUZIONI_DOCENTI.md rimosso dal template
□ ISTRUZIONI_STUDENTI.md presente e aggiornato
□ Tutti gli esercizi hanno i TODO chiari
□ Deadline impostata correttamente
□ Repository degli studenti impostati come PRIVATI
□ Test automatici configurati (opzionale)
□ Link assignment testato personalmente
□ Comunicato agli studenti: link, deadline, istruzioni
```

---

## Note per Docenti Collaboratori

- Per accedere ai repository degli studenti, dovete essere aggiunti come collaboratori nella classroom
- Non modificate direttamente i repository degli studenti senza avvisarli
- Usate le **Issues** di GitHub per comunicare feedback
- Per plagio, confrontate i commit timestamp e il codice tra studenti diversi

---

## Contatti

Per problemi tecnici con GitHub Classroom o questo repository:
- [Inserire email/contatto del responsabile del corso]

---

*Ultimo aggiornamento: Dicembre 2024*
