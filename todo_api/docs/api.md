# To-Do-API

Die `todo_api` ist eine mit TypeScript und Express implementierte REST-API
zur Verwaltung von To-Dos.

Die API unterstützt CRUD-Operationen sowie Sortierung und Filterung.

Alle To-Do-Daten sind einem Benutzer zugeordnet. Die Benutzer-ID wird
serverseitig aus dem authentifizierten JWT ermittelt.

---

## Authentifizierung

Die To-Do-Endpunkte sind geschützt.

Bei jedem Request muss ein gültiges JWT im HTTP-Header übertragen werden:

```http
Authorization: Bearer <token>
```

Das JWT wird vom Identity Provider ausgestellt und von der To-Do-API
mit dessen RSA Public Key überprüft.

Ein fehlendes oder ungültiges Token führt zu:

```text
401 Unauthorized
```

Die im Token enthaltene Benutzer-ID wird verwendet, um ausschließlich
die To-Dos des angemeldeten Benutzers zu lesen oder zu verändern.

---

## To-Do-Struktur

```json
{
  "id": "UUID V4",
  "title": "string",
  "description": "string",
  "status": "done | open",
  "dueDate": "optional ISO-8601 string",
  "createdAt": "ISO-8601 string"
}
```

Intern besitzt ein To-Do zusätzlich eine Zuordnung zum Benutzer.
Diese wird nicht vom Client gesetzt, sondern anhand des JWT bestimmt.

### CreateTodo

```json
{
  "title": "string",
  "description": "string",
  "dueDate": "optional ISO-8601 string"
}
```

### UpdateTodo

```json
{
  "title": "string",
  "description": "string",
  "status": "done | open",
  "dueDate": "optional ISO-8601 string"
}
```

### Status

```json
{
  "status": "done | open"
}
```

---

## Response-Struktur

Antworten werden als JSON zurückgegeben.

Beispiel:

```json
{
  "data": {},
  "message": "string",
  "status": 200
}
```

Je nach Endpunkt kann `data` ein einzelnes To-Do oder eine Liste von
To-Dos enthalten.

---

## Endpunkte

| Methode | Pfad                | Query-Parameter                     | Request Body | Status   |
| ------- | ------------------- | ----------------------------------- | ------------ | -------- |
| GET     | `/todos`            | optional: `sort`, `order`, `filter` | -            | 200      |
| POST    | `/todos`            | -                                   | `CreateTodo` | 201      |
| GET     | `/todos/:id`        | -                                   | -            | 200, 404 |
| PUT     | `/todos/:id`        | -                                   | `UpdateTodo` | 200, 404 |
| PATCH   | `/todos/:id/status` | -                                   | `Status`     | 200, 404 |
| DELETE  | `/todos/:id`        | -                                   | -            | 200, 404 |

Zusätzlich können folgende Fehler auftreten:

* `400 Bad Request` – ungültige Daten oder Parameter
* `401 Unauthorized` – fehlendes oder ungültiges JWT
* `404 Not Found` – To-Do existiert für den angemeldeten Benutzer nicht
* `500 Internal Server Error` – unerwarteter Serverfehler

---

## Query-Parameter

### `sort`

Bestimmt das Attribut, nach dem sortiert wird.

Beispiele:

```text
title
status
dueDate
createdAt
```

### `order`

Sortierreihenfolge:

```text
asc
desc
```

### `filter`

Filtert die To-Do-Liste nach den von der API unterstützten Kriterien.

---

## Architektur

Die To-Do-API verwendet eine Schichtenarchitektur:

```text
API Layer
    ↓
Service Layer
    ↓
Persistence Layer
```

### API Layer

Verarbeitet HTTP-Requests, Parameter und Responses.

### Service Layer

Enthält die Geschäftslogik und stellt sicher, dass Operationen im
Kontext des authentifizierten Benutzers ausgeführt werden.

### Persistence Layer

Verwaltet das Lesen und Schreiben der persistenten To-Do-Daten.

---

## Projektstruktur

```text
todo_api/src/
├── todo/
│   ├── api/
│   ├── service/
│   └── store/
│
├── util/
│   ├── api/
│   ├── error/
│   └── parser/
│
├── start.ts
└── todo-server.ts
```

Wichtige Bestandteile:

* `start.ts` – Startpunkt der Anwendung
* `todo-server.ts` – Einrichtung des Express-Servers und der Middleware
* `todo/api/` – REST-Endpunkte
* `todo/service/` – Geschäftslogik
* `todo/store/` – Datenzugriff und Persistenz
* `util/` – gemeinsame Hilfsklassen

---

## Konfiguration

Die API kann über Umgebungsvariablen konfiguriert werden.

Wichtige Variablen:

```text
PORT
HOST
DB_FILE_PATH
IDENTITY_PROVIDER_SECRET_FILE
ENABLE_STRESS_TEST
STRESS_TEST_MB
```

Im Docker-Compose-Setup wird die To-Do-Datenbank unter

```text
/data/db.json
```

gespeichert.

Dafür wird das persistente Docker-Volume `todo_data` verwendet.

---

## Memory-Stress-Test

Für Experimente mit Docker-Speicherlimits existiert optional:

```http
GET /stress-memory
```

Der Endpunkt ist standardmäßig deaktiviert und muss explizit über

```env
ENABLE_STRESS_TEST=true
```

aktiviert werden.

Er ist ausschließlich für kontrollierte Entwicklungs- und
Lehrzwecke vorgesehen.

---

## Fehlerbehandlung

Die API besitzt eine zentrale Express-Error-Middleware.

Dabei werden unter anderem unterschieden:

* Validierungsfehler → `400`
* Authentifizierungsfehler → `401`
* bekannte HTTP-Fehler → entsprechender HTTP-Status
* unerwartete Fehler → `500`
