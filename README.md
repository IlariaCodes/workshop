# Workshop – Gestionale officina

Applicazione full stack per la gestione dei veicoli presenti in un'officina,
realizzata nell'ambito del corso Full Stack Developer.

## Funzionalità

L'applicazione consente di:

- Visualizzare i veicoli attualmente presenti in officina.
- Registrare nuovi ingressi.
- Recuperare automaticamente i dati dei veicoli e dei proprietari
  già registrati.
- Modificare lo stato di lavorazione direttamente dalla Home.
- Aggiornare automaticamente le date associate agli stati.
- Consultare lo storico di un veicolo tramite targa.
- Visualizzare i dati del proprietario associato all'ultima permanenza.
- Ricercare i veicoli presenti in officina in una determinata data.
- Esportare in formato Excel i veicoli attualmente presenti.

## Stack tecnologico

| Tecnologia | Utilizzo |
|---|---|
| Java | Linguaggio di programmazione |
| Quarkus | Framework backend |
| Hibernate ORM con Panache | Accesso e gestione della persistenza |
| PostgreSQL | Database relazionale |
| DataGrip | Gestione del database |
| REST e JSON | Comunicazione tra client e backend |
| Qute | Generazione delle pagine HTML |
| HTML, CSS e JavaScript | Sviluppo del frontend |
| Apache POI | Generazione dei documenti Excel |
| Maven Wrapper | Gestione delle dipendenze e della compilazione |
| Git e GitHub | Versionamento del codice |

Il progetto è configurato con Java 21 come versione di compilazione
ed è stato sviluppato utilizzando JDK 25.

## Architettura del progetto

Il progetto è organizzato separando le responsabilità dei diversi componenti.

```text
org.workshop
├── persistence
│   ├── entity
│   ├── enums
│   └── repository
├── service
│   └── model
└── web
    ├── page
    ├── resource
    └── template
```

### Persistence

Contiene le entità JPA, gli enum e i repository.
Si occupa della rappresentazione dei dati e dell'accesso al database.

### Service

Contiene la logica applicativa, la validazione dei dati, la gestione
degli stati, la conversione delle entità in DTO e la generazione
del documento Excel.

### Service model

Contiene i Data Transfer Object (DTO), utilizzati per rappresentare
i dati in ingresso e in uscita senza esporre direttamente le entità JPA.

### Web

Contiene le Resource REST, le Resource dedicate alla generazione
delle pagine Qute e le funzioni di supporto ai template.

La logica applicativa viene delegata ai Service.

## Database

Il database PostgreSQL è costituito da tre tabelle principali.

| Tabella | Descrizione |
|---|---|
| `owner` | Dati dei proprietari |
| `vehicle` | Dati identificativi dei veicoli |
| `workshop_visit` | Permanenze dei veicoli in officina |

Ogni permanenza è associata a un veicolo e al relativo proprietario.

Un veicolo può avere più permanenze nel tempo, ma non può avere
contemporaneamente più di una permanenza aperta.

Il database utilizza chiavi primarie, chiavi esterne, vincoli CHECK,
vincoli di unicità e un indice univoco parziale per garantire
l'integrità dei dati.

## Gestione degli stati

Gli stati di lavorazione sono:

| Stato | Descrizione |
|---|---|
| ARRIVED | Arrivato |
| ACCEPTED | Accettato |
| IN_PROGRESS | In lavorazione |
| READY | Pronto |
| COLLECTED | Ritirato |

Il ciclo di lavorazione segue questo ordine:

```text
ARRIVED → ACCEPTED → IN_PROGRESS → READY → COLLECTED
```

È possibile avanzare o tornare allo stato precedente senza saltare
gli stati intermedi.

Lo stato COLLECTED conclude la permanenza e non è reversibile.

Le date di ingresso, inizio lavorazione, fine lavorazione e ritiro
sono gestite automaticamente dal backend.

Le date vengono memorizzate utilizzando TIMESTAMPTZ e visualizzate
nel fuso orario Europe/Rome.

## Interfaccia grafica

Il frontend è realizzato attraverso Qute, HTML, CSS personalizzato
e JavaScript nativo.

L'interfaccia comprende:

- Tema scuro con palette cromatica personalizzata.
- Logo cliccabile per tornare alla Home.
- Menu a tendina per il salvataggio automatico degli stati.
- Calendario personalizzato senza librerie esterne.
- Popup di conferma del ritiro.
- Form di registrazione con recupero automatico dei dati esistenti.
- Collegamenti diretti allo storico attraverso la targa del veicolo.

## API REST

| Metodo | Endpoint | Descrizione |
|---|---|---|
| GET | `/api/owners/{fiscalCode}` | Ricerca proprietario |
| GET | `/api/vehicles/{licensePlate}` | Ricerca veicolo |
| GET | `/api/visits/current` | Permanenze attualmente aperte |
| GET | `/api/visits/history?licensePlate=AB123CD` | Storico del veicolo |
| GET | `/api/visits?date=YYYY-MM-DD` | Ricerca per data |
| POST | `/api/visits` | Registrazione di un ingresso |
| PATCH | `/api/visits/{id}/status` | Modifica dello stato |
| GET | `/api/visits/export` | Download del documento Excel |

Il backend gestisce la validazione dei dati ricevuti, le regole
applicative e la restituzione dei codici HTTP appropriati.

## Esportazione Excel

L'esportazione viene realizzata attraverso Apache POI.

Il documento contiene i veicoli attualmente presenti in officina,
i dati dei proprietari, gli stati, i motivi di ingresso e le date
relative alle permanenze.

Il file viene generato dinamicamente al momento della richiesta.

## Configurazione e avvio

### Prerequisiti

- JDK compatibile con Java 21.
- PostgreSQL in esecuzione.
- Git.

Il progetto include Maven Wrapper, pertanto non è necessario
installare Maven separatamente.

### Configurazione del database

1. Creare un database PostgreSQL chiamato `workshop`.
2. Collegarsi al database attraverso DataGrip o un altro client PostgreSQL.
3. Eseguire la sezione relativa alla creazione dello schema contenuta
   nel file `database/workshop.sql`.

Il file SQL contiene anche query di consultazione e test manuali.
Queste ultime non devono essere eseguite durante la sola
inizializzazione del database.

### Configurazione delle credenziali

Creare un file `.env` nella cartella principale del progetto,
utilizzando `.env.example` come riferimento.

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/workshop
DB_USERNAME=postgres
DB_PASSWORD=INSERISCI_LA_TUA_PASSWORD
```

Inserire le credenziali della propria installazione PostgreSQL.

Il file `.env` è escluso dal repository per evitare la pubblicazione
di credenziali personali.

### Avvio dell'applicazione su Windows

Dalla cartella principale del progetto, eseguire:

```powershell
.\mvnw.cmd quarkus:dev
```

L'applicazione è disponibile all'indirizzo:

http://localhost:8080

Se la porta 8080 è già occupata, è possibile configurare una porta
alternativa aggiungendo al file `.env`:

```dotenv
QUARKUS_HTTP_PORT=8081
```

## Finalità didattiche

Il progetto è stato sviluppato a scopo esclusivamente didattico,
con particolare attenzione alla separazione delle responsabilità,
alla gestione della persistenza, alla comunicazione tramite API REST
e al versionamento incrementale del codice.

L'applicazione non prevede autenticazione e non è destinata
all'utilizzo in produzione con dati personali reali.