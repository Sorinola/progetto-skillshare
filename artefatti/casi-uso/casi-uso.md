# Modello dei casi d'uso – SkillShare

Il modello descrive **chi** interagisce con il Sistema SkillShare e **quali obiettivi** può raggiungere. È composto dal diagramma dei casi d'uso e dalla descrizione testuale di ciascun caso d'uso.

## 1. Confini del sistema

Il sistema modellato è l'applicazione web **SkillShare**: la piattaforma in cui gli iscritti pubblicano offerte di insegnamento e si scambiano competenze in baratto. Tutto ciò che sta fuori dal software (le persone che lo usano) è un attore.

## 2. Attori

| Attore | Descrizione |
|---|---|
| **Visitatore** | Persona che apre l'applicazione senza essere autenticata. Può solo registrarsi o effettuare il login. |
| **Utente** | Iscritto autenticato. Come dice la specifica, ogni iscritto ha il doppio ruolo di studente e insegnante: per questo è modellato con un solo attore, non con due. |

Non ci sono attori secondari: il sistema non usa servizi esterni (pagamenti, SMS, email).

## 3. Diagramma

![Diagramma dei casi d'uso di SkillShare](casi-uso.png)

Il sorgente PlantUML del diagramma è nel file [`casi-uso.puml`](casi-uso.puml).

### Scelte di modellazione

- **Nessun `<<include>>` né `<<extend>>`.** La specifica non contiene passi riusati in più casi d'uso né comportamenti opzionali che giustifichino queste relazioni. L'autenticazione è riportata come **pre-condizione** dei casi d'uso dell'Utente, non come caso d'uso incluso.
- **Regola della tazzina di caffè.** Lo scambio di competenze è un processo lungo (richiesta, risposta, accordi in chat, completamento, recensione) che può durare giorni. Per questo è scomposto in casi d'uso brevi, ciascuno completabile in un'unica sessione: Invia Richiesta di Scambio, Rispondi a Richiesta di Scambio, Invia Messaggio in Chat, Completa Scambio, Lascia Recensione.
- **Un solo attore per l'iscritto**, perché studente e insegnante sono la stessa persona con gli stessi diritti.

## 4. Elenco dei casi d'uso

| ID | Caso d'uso | Attore principale | Funzionalità della specifica | Issue |
|---|---|---|---|---|
| UC1 | Registra Account | Visitatore | Accesso e Registrazione | #4 |
| UC2 | Effettua Login | Visitatore | Accesso e Registrazione | #5 |
| UC3 | Effettua Logout | Utente | Accesso e Registrazione | #5 |
| UC4 | Modifica Profilo | Utente | Profilo Utente | #8 |
| UC5 | Visualizza Profilo Utente | Utente | Trasparenza | #14 |
| UC6 | Pubblica Annuncio | Utente | Pubblicazione Annunci | #6 |
| UC7 | Modifica Annuncio | Utente | Gestione Annunci | #9 |
| UC8 | Rimuovi Annuncio | Utente | Gestione Annunci | #9 |
| UC9 | Consulta Marketplace | Utente | Lista delle proposte, Ricerca Avanzata | #10 |
| UC10 | Invia Richiesta di Scambio | Utente | Richiesta di Scambio | #7 |
| UC11 | Rispondi a Richiesta di Scambio | Utente | Gestione Prenotazioni | #11 |
| UC12 | Invia Messaggio in Chat | Utente | Chat Interna | #12 |
| UC13 | Completa Scambio | Utente | Sistema di Recensioni (post-sessione) | #13 |
| UC14 | Lascia Recensione | Utente | Sistema di Recensioni | #14 |

## 5. Descrizioni testuali

### UC1 – Registra Account

| Campo | Contenuto |
|---|---|
| **Attore principale** | Visitatore |
| **Pre-condizioni** | Il Visitatore non è autenticato. |
| **Post-condizioni** | Il nuovo account è registrato e il Visitatore può effettuare il login. |
| **Scenario principale** | 1. Il Visitatore chiede al Sistema di registrarsi.<br>2. Il Sistema chiede username, nome e password.<br>3. Il Visitatore inserisce i dati richiesti e conferma.<br>4. Il Sistema registra il nuovo account e conferma la registrazione. |
| **Estensioni** | 3a. Un campo obbligatorio è vuoto: il Sistema segnala il campo mancante e torna al passo 2.<br>3b. Lo username è già usato da un altro account: il Sistema lo segnala e torna al passo 2. |

### UC2 – Effettua Login

| Campo | Contenuto |
|---|---|
| **Attore principale** | Visitatore |
| **Pre-condizioni** | Il Visitatore ha un account registrato. |
| **Post-condizioni** | Il Visitatore è autenticato e diventa Utente. |
| **Scenario principale** | 1. Il Visitatore chiede al Sistema di accedere.<br>2. Il Sistema chiede username e password.<br>3. Il Visitatore inserisce le credenziali e conferma.<br>4. Il Sistema riconosce l'Utente e mostra la sua pagina principale. |
| **Estensioni** | 3a. Username o password non corretti: il Sistema mostra un messaggio di errore e torna al passo 2. |

### UC3 – Effettua Logout

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente |
| **Pre-condizioni** | L'Utente è autenticato. |
| **Post-condizioni** | L'Utente non è più autenticato e torna Visitatore. |
| **Scenario principale** | 1. L'Utente chiede al Sistema di uscire.<br>2. Il Sistema chiude la sessione e mostra la pagina di accesso. |
| **Estensioni** | Nessuna. |

### UC4 – Modifica Profilo

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente |
| **Pre-condizioni** | L'Utente è autenticato. |
| **Post-condizioni** | Il profilo dell'Utente mostra i nuovi dati. |
| **Scenario principale** | 1. L'Utente chiede al Sistema di modificare il proprio profilo.<br>2. Il Sistema mostra bio, foto e tag di competenza attuali.<br>3. L'Utente modifica i dati e conferma.<br>4. Il Sistema aggiorna il profilo e mostra i dati modificati. |
| **Estensioni** | 3a. L'Utente annulla la modifica: il Sistema lascia il profilo invariato. Il caso d'uso termina. |

### UC5 – Visualizza Profilo Utente

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente |
| **Pre-condizioni** | L'Utente è autenticato. |
| **Post-condizioni** | Nessuna: il caso d'uso non modifica dati. |
| **Scenario principale** | 1. L'Utente sceglie un iscritto (per esempio dall'autore di un annuncio).<br>2. Il Sistema mostra bio, foto, tag di competenza, rating medio, recensioni ricevute e storico degli scambi completati dell'iscritto. |
| **Estensioni** | 2a. L'iscritto non ha ancora ricevuto recensioni: il Sistema indica che non ci sono recensioni al posto del rating. |

### UC6 – Pubblica Annuncio

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente |
| **Pre-condizioni** | L'Utente è autenticato. |
| **Post-condizioni** | L'annuncio è registrato ed è visibile nel marketplace agli altri utenti. |
| **Scenario principale** | 1. L'Utente chiede al Sistema di pubblicare un nuovo annuncio.<br>2. Il Sistema chiede titolo, competenza insegnata, descrizione, disponibilità e controprestazione richiesta.<br>3. L'Utente inserisce i dati richiesti e conferma.<br>4. Il Sistema registra l'annuncio e lo mostra tra gli annunci dell'Utente. |
| **Estensioni** | 3a. Un campo obbligatorio è vuoto: il Sistema segnala il campo mancante e torna al passo 2. |

### UC7 – Modifica Annuncio

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente |
| **Pre-condizioni** | L'Utente è autenticato ed è l'autore dell'annuncio. |
| **Post-condizioni** | L'annuncio mostra i nuovi dati nel marketplace. |
| **Scenario principale** | 1. L'Utente sceglie uno dei propri annunci e chiede di modificarlo.<br>2. Il Sistema mostra i dati attuali dell'annuncio.<br>3. L'Utente modifica i dati e conferma.<br>4. Il Sistema aggiorna l'annuncio e conferma l'operazione. |
| **Estensioni** | 3a. Un campo obbligatorio è vuoto: il Sistema segnala il campo mancante e torna al passo 2. |

### UC8 – Rimuovi Annuncio

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente |
| **Pre-condizioni** | L'Utente è autenticato ed è l'autore dell'annuncio. |
| **Post-condizioni** | L'annuncio non è più visibile nel marketplace. |
| **Scenario principale** | 1. L'Utente sceglie uno dei propri annunci e chiede di rimuoverlo.<br>2. Il Sistema chiede conferma.<br>3. L'Utente conferma.<br>4. Il Sistema rimuove l'annuncio e aggiorna l'elenco degli annunci dell'Utente. |
| **Estensioni** | 3a. L'Utente non conferma: il Sistema lascia l'annuncio invariato. Il caso d'uso termina. |

### UC9 – Consulta Marketplace

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente |
| **Pre-condizioni** | L'Utente è autenticato. |
| **Post-condizioni** | Nessuna: il caso d'uso non modifica dati. |
| **Scenario principale** | 1. L'Utente chiede al Sistema di vedere il marketplace.<br>2. Il Sistema mostra gli annunci pubblicati dagli altri utenti.<br>3. L'Utente inserisce un testo di ricerca e, se vuole, sceglie una competenza come filtro e un criterio di ordinamento.<br>4. Il Sistema mostra gli annunci che corrispondono, nell'ordine scelto. |
| **Estensioni** | 4a. Nessun annuncio corrisponde ai criteri: il Sistema comunica che non ci sono risultati e torna al passo 3. |

### UC10 – Invia Richiesta di Scambio

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente (lo studente interessato) |
| **Pre-condizioni** | L'Utente è autenticato e sta consultando un annuncio pubblicato da un altro utente. |
| **Post-condizioni** | La richiesta è registrata in attesa di risposta ed è visibile all'autore dell'annuncio. |
| **Scenario principale** | 1. L'Utente chiede al Sistema di proporre uno scambio per l'annuncio.<br>2. Il Sistema chiede cosa l'Utente offre in cambio.<br>3. L'Utente scrive la propria proposta e conferma.<br>4. Il Sistema registra la richiesta e conferma l'invio. |
| **Estensioni** | 1a. L'annuncio è dell'Utente stesso: il Sistema non permette la richiesta. Il caso d'uso termina.<br>1b. L'Utente ha già una richiesta in attesa per lo stesso annuncio: il Sistema lo segnala e non ne crea una nuova. Il caso d'uso termina. |

### UC11 – Rispondi a Richiesta di Scambio

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente (l'autore dell'annuncio) |
| **Pre-condizioni** | L'Utente è autenticato e ha ricevuto almeno una richiesta in attesa di risposta. |
| **Post-condizioni** | La richiesta risulta accettata o rifiutata, e il richiedente ne vede l'esito. |
| **Scenario principale** | 1. L'Utente chiede al Sistema di vedere le richieste ricevute.<br>2. Il Sistema mostra le richieste in attesa con annuncio, richiedente e proposta.<br>3. L'Utente sceglie una richiesta e la accetta.<br>4. Il Sistema registra la richiesta come accettata e rende disponibile la chat con il richiedente. |
| **Estensioni** | 3a. L'Utente rifiuta la richiesta: il Sistema registra la richiesta come rifiutata. Il caso d'uso termina. |

### UC12 – Invia Messaggio in Chat

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente |
| **Pre-condizioni** | L'Utente è autenticato ed è una delle due parti di una richiesta di scambio accettata. |
| **Post-condizioni** | Il messaggio è visibile a entrambe le parti nella chat dello scambio. |
| **Scenario principale** | 1. L'Utente chiede al Sistema di aprire la chat dello scambio.<br>2. Il Sistema mostra i messaggi precedenti in ordine di invio.<br>3. L'Utente scrive un messaggio (per esempio i dettagli dell'incontro o un link) e lo invia.<br>4. Il Sistema aggiunge il messaggio alla conversazione. |
| **Estensioni** | 3a. Il messaggio è vuoto: il Sistema non lo invia e torna al passo 3. |

### UC13 – Completa Scambio

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente |
| **Pre-condizioni** | L'Utente è autenticato ed è una delle due parti di una richiesta di scambio accettata. La sessione di insegnamento si è svolta. |
| **Post-condizioni** | Lo scambio risulta completato, compare nello storico di entrambe le parti ed è possibile recensirlo. |
| **Scenario principale** | 1. L'Utente sceglie lo scambio e chiede al Sistema di segnarlo come completato.<br>2. Il Sistema chiede conferma.<br>3. L'Utente conferma.<br>4. Il Sistema registra lo scambio come completato e propone di lasciare una recensione. |
| **Estensioni** | 3a. L'Utente non conferma: lo scambio resta accettato. Il caso d'uso termina. |

### UC14 – Lascia Recensione

| Campo | Contenuto |
|---|---|
| **Attore principale** | Utente |
| **Pre-condizioni** | L'Utente è autenticato e ha uno scambio completato che non ha ancora recensito. |
| **Post-condizioni** | La recensione è registrata e il rating pubblico dell'altro utente è aggiornato. |
| **Scenario principale** | 1. L'Utente sceglie lo scambio completato e chiede di lasciare una recensione.<br>2. Il Sistema chiede un voto da 1 a 5 e un commento.<br>3. L'Utente inserisce voto e commento e conferma.<br>4. Il Sistema registra la recensione e mostra il rating aggiornato dell'altro utente. |
| **Estensioni** | 3a. Il voto non è compreso tra 1 e 5: il Sistema segnala l'errore e torna al passo 2. |
