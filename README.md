# HackHub

**HackHub** è una piattaforma web/API REST per la gestione completa di **hackathon** — eventi collaborativi a squadre — che copre l'intero flusso organizzativo: dalla creazione dell'evento e iscrizione dei team fino al supporto durante la competizione, la valutazione delle sottomissioni e l'erogazione del premio finale.

---

## Ciclo di Vita di un Hackathon

Ogni hackathon attraversa cinque stati sequenziali:

1. **In iscrizione:** l'evento è pubblico e aperto alle registrazioni dei team fino alla scadenza prevista.
2. **In attesa:** periodo intermedio tra la chiusura delle iscrizioni e l'effettivo inizio della competizione.
3. **In corso:** la competizione è attiva; i team lavorano al progetto, possono richiedere supporto ai mentori e caricare/aggiornare la propria sottomissione entro il termine fissato.
4. **In valutazione:** le sottomissioni sono chiuse; il giudice esamina i progetti consegnati e assegna punteggi e giudizi.
5. **Concluso:** tutte le sottomissioni sono state valutate e l'organizzatore ha proclamato il team vincitore.

---

## Attori e Funzionalità

* **Visitatore (non autenticato):** consulta liberamente le informazioni pubbliche sugli hackathon; per accedere alle funzionalità operative deve registrarsi ed effettuare l'accesso.
* **Utente registrato:** crea un nuovo team invitando altri utenti oppure accetta un invito per unirsi a un team esistente (ogni utente può appartenere a **un solo team** alla volta).
* **Membro del Team:** consulta gli hackathon, iscrive il proprio team, invia e aggiorna la sottomissione entro la scadenza prevista e invia richieste di supporto.
* **Membro dello Staff:** personale assegnato a specifici hackathon (Organizzatore, Giudice o Mentore). Può consultare l'elenco di tutti gli hackathon ma accedere alle sottomissioni solo per gli eventi a cui è assegnato.
  * **Organizzatore:** crea gli hackathon definendo nome, regolamento, scadenza iscrizioni, date di inizio/fine, luogo, premio in denaro, dimensione massima dei team, un Giudice e uno o più Mentori (aggiungibili anche in seguito). Proclama l'unico team vincitore a valle delle valutazioni ed eroga il premio.
  * **Mentore:** affianca i team durante l'hackathon, gestisce le richieste di supporto proponendo call (prenotate tramite servizio Calendar esterno) e segnala eventuali violazioni del regolamento all'Organizzatore.
  * **Giudice:** al termine dell'hackathon valuta tutte le sottomissioni assegnate rilasciando un breve giudizio scritto e un punteggio numerico da `0` a `10`.

---

## Stack Tecnologico e Design Pattern

* **Linguaggio:** Java
* **Framework:** Spring Boot
* **Interfaccia / Esposizione:** API REST (stateless, senza gestione della sessione)

### Design Pattern Utilizzati

Per garantire disaccoppiamento, chiarezza nella creazione degli oggetti e facilità di testing, il progetto adotta due design pattern principali:

#### 1. Pattern Builder (`HackathonBuilder`)

* Utilizzato per gestire in modo fluido e controllato la costruzione di oggetti `Hackathon` complessi, caratterizzati da numerosi parametri (nome, regolamento, scadenza iscrizioni, date di inizio e fine, luogo, premio in denaro, dimensione massima dei team, giudice e lista di mentori).
* Evita costruttori telescopici e garantisce la coerenza dei dati dell'evento prima della sua creazione.

#### 2. Pattern Adapter (Pagamento e Calendar)

HackHub delega a due sistemi esterni la prenotazione delle call tra mentori e team (**Google Calendar**) e l'erogazione del premio in denaro al team vincitore (**PayPal**). Entrambi i servizi sono astratti tramite interfacce dedicate con doppia implementazione:

* **Implementazioni Reali (con variabili d'ambiente):**
  * **`PagamentoAdapter` & `CalendarioAdapter`**: effettuano chiamate API reali verso **PayPal** e **Google Calendar** utilizzando le credenziali configurate nell'ambiente.
* **Implementazioni Simulate (per test e sviluppo locale):**
  * **`PagamentoSimulato` & `CalendarioSimulato`**: simulano il comportamento dei provider in locale senza effettuare richieste di rete, permettendo di testare tutti i flussi applicativi **senza l'utilizzo di variabili d'ambiente**.

---

## Installazione e Avvio

### 1. Clona il repository

```bash
git clone https://github.com/NicoloDiNapoli/HackHub.git
cd HackHub
```

### 2. Configurazione Variabili d'Ambiente

* **Modalità Sviluppo / Test (`PagamentoSimulato`, `CalendarioSimulato`):** non è richiesta alcuna variabile d'ambiente.
* **Modalità Integrazione Reale (`PagamentoAdapter`, `CalendarioAdapter`):** imposta nel sistema (o nel file `.env`) le seguenti variabili:

```env
# Google Calendar API
GOOGLE_CALENDAR_CALENDAR_ID=il_tuo_calendar_id
GOOGLE_CALENDAR_CREDENTIALS_PATH=/percorso/alle/credenziali.json

# PayPal API
PAYPAL_CLIENT_ID=il_tuo_paypal_client_id
PAYPAL_CLIENT_SECRET=il_tuo_paypal_client_secret
```
### 3. Compilazione ed Esecuzione

```env
# Con Maven
mvn spring-boot:run
```

---

## Testing End-to-End con Postman

Per verificare il corretto funzionamento dell'intero ciclo di vita del progetto una volta avviata l'applicazione (`http://localhost:8080`), è disponibile la collezione Postman **`HackHub - test ridotti`**, suddivisa in 5 cartelle sequenziali (`01 Utenti e Login`, `02 Team e Inviti`, `03 Hackathon e Iscrizioni`, `04 Fase IN_CORSO`, `05 Chiusura`).

> **Nota importante sulle date e sulle variabili:** Per permettere al sistema di avanzare correttamente tra i vari stati dell'hackathon (*In iscrizione* --> *In attesa* --> *In corso* --> *In valutazione* --> *Concluso*), **è necessario modificare e valorizzare manualmente le date e gli ID all'interno dei body JSON o delle variabili di collezione** prima di eseguire le relative richieste:
>
> * **`h1Scadenza`**, **`h1Inizio`**, **`h1Fine`**: imposta date/ore coerenti al momento del test per creare l'hackathon (es. scadenza tra 1 minuto, inizio tra 2 minuti, fine tra 4 minuti) e attendi il passaggio temporale prima di inviare sottomissioni (fase *In corso*) o valutazioni (fase *In valutazione*).
> * **`dataCall`**: imposta una data/ora valida per la proposta di call da parte del mentore.
> * **`inv_bruno_Alpha`**, **`h1`**, **`reqAlpha`**, **`callAlpha`**: valorizza questi ID man mano che vengono restituiti dalle risposte precedenti.

---

## API Reference

> **Nota sulla gestione della sessione:** La sessione lato server **non è stata implementata** (architettura *stateless*). L'endpoint di accesso verifica esclusivamente le credenziali dell'utente e restituisce i suoi dati, mentre nelle chiamate successive l'identità del richiedente viene passata come parametro esplicito nella query string (`idOrganizzatore`, `idUtente`, `idCreatore`, `idMentore`, `idGiudice`).

### Codici di Risposta

* **`200 OK` / `201 Created`**: operazione completata con successo e creazione delle risorse.
* **`400 Bad Request`**: dati inviati non validi o che non superano i controlli di dominio.
* **`404 Not Found`**: risorsa richiesta inesistente (utente, team, hackathon, invito, richiesta o call).
* **`409 Conflict`**: richiesta in conflitto con lo stato attuale del sistema o dell'hackathon.
* **`502 Bad Gateway`**: errore o rifiuto da parte di un servizio esterno (Google Calendar o PayPal).

---

### Utenti e Autenticazione — `/api/utenti`

| Metodo | Path | Descrizione |
| :--- | :--- | :--- |
| `POST` | `/registrazione` | Registra un nuovo utente sulla piattaforma |
| `POST` | `/accesso` | Verifica le credenziali dell'utente e ne restituisce il profilo (non apre una sessione server) |

### Team e Inviti — `/api/team` e `/api/inviti`

| Metodo | Path | Descrizione |
| :--- | :--- | :--- |
| `POST` | `/api/team?idCreatore={id}` | Crea un nuovo team impostando il creatore come primo membro ed inviando gli eventuali inviti |
| `POST` | `/api/team/{idTeam}/iscrizioni/{idHackathon}` | Iscrive il team all'hackathon specificato (se in fase *In iscrizione*) |
| `GET` | `/api/inviti?idUtente={id}` | Restituisce la lista degli inviti ricevuti dall'utente |
| `PUT` | `/api/inviti/{idInvito}?idUtente={id}&scelta={bool}` | Accetta (`true`) o rifiuta (`false`) un invito a unirsi a un team |

### Hackathon — `/api/hackathon`

| Metodo | Path | Descrizione |
| :--- | :--- | :--- |
| `POST` | `/crea?idOrganizzatore={id}` | Crea un nuovo hackathon definendo regole, date, premio, giudice e mentori |
| `GET` | `/visualizza` | Restituisce l'elenco di tutti gli hackathon presenti nel sistema |
| `POST` | `/{idHackathon}/segnalazioni?idMentore={id}` | Permette a un mentore di segnalare un team per violazione del regolamento |
| `PUT` | `/{idHackathon}/vincitore?idOrganizzatore={id}&idTeam={idTeam}` | Proclama il team vincitore chiudendo l'hackathon (fase *Concluso*) |
| `POST` | `/{idHackathon}/premio?idOrganizzatore={id}` | Eroga il premio in denaro al team vincitore tramite il sistema di pagamento |

### Sottomissioni e Valutazioni — `/api/sottomissioni`

| Metodo | Path | Descrizione |
| :--- | :--- | :--- |
| `POST` | `/hackathon/{idHackathon}/team/{idTeam}` | Carica o aggiorna la sottomissione del team (consentito in fase *In corso*) |
| `PUT` | `/hackathon/{idHackathon}/team/{idTeam}/valutazione?idGiudice={id}` | Registra il voto (`0-10`) e il giudizio del giudice sulla sottomissione (fase *In valutazione*) |

### Supporto e Call — `/api/call`

| Metodo | Path | Descrizione |
| :--- | :--- | :--- |
| `POST` | `/hackathon/{idHackathon}/team/{idTeam}/richieste` | Invia una richiesta di supporto ai mentori dell'hackathon |
| `GET` | `/hackathon/{idHackathon}/richieste?idMentore={id}` | Elenca le richieste di supporto dell'hackathon per il mentore |
| `POST` | `/richieste/{idRichiesta}/proposta?idMentore={id}` | Propone una call in risposta a una richiesta di supporto |
| `GET` | `/hackathon/{idHackathon}/team/{idTeam}` | Visualizza le call proposte al team |
| `PUT` | `/{idCall}?idUtente={id}&scelta={bool}` | Accetta (`true`) o rifiuta (`false`) la call proposta, prenotando lo slot su Calendar |

---

## Struttura del Repository

```text
HackHub/
├── Documenti/
├── HackHub/
│   ├── src/
│   │   └── main/
│   │       ├── java/unicam/java/idsproject/
│   │       │   ├── controller/              # Endpoint REST
│   │       │   ├── designPattern/           # Implementazioni Adapter e Builder
│   │       │   ├── logic/service/           # Logica di business e servizi applicativi
│   │       │   ├── model/                   # Entità e modelli di dominio
│   │       │   └── HackHubApplication.java  # Entry point Spring Boot
│   │       └── resources/                   # Configurazioni applicative (application.properties)
│   └── pom.xml                              # Dipendenze e configurazione Maven
├── .gitignore
└── README.md
```
