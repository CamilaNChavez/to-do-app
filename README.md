# To-Do-App

Eine containerisierte Full-Stack-To-Do-Anwendung mit Benutzerverwaltung,
JWT-basierter Authentifizierung und benutzerbezogenen To-Do-Listen.

Das Projekt entstand im Rahmen des Hochschulmoduls **Praktische Informatik 2 (INF1006)**.
Als Ausgangsbasis wurde vom Lehrteam eine bereits implementierte To-Do-Anwendung
bereitgestellt, die während des Semesters im Zweierteam analysiert, containerisiert
und zu einer verteilten Anwendung weiterentwickelt wurde.

Anschließend habe ich den Semesterstand für mein Portfolio technisch überarbeitet
und um weitere Funktionen sowie Sicherheitsverbesserungen ergänzt.

---

## Funktionen

- Benutzerregistrierung
- Login und Logout
- JWT-basierte Authentifizierung
- RSA-signierte Tokens mit `RS256`
- benutzerbezogene To-Do-Listen
- To-Dos erstellen, bearbeiten und löschen
- Status von To-Dos ändern
- To-Dos filtern und sortieren
- persistente Speicherung der To-Dos
- PostgreSQL-basierte Benutzerverwaltung
- Validierung von Registrierungsdaten
- Docker-Compose-basierte Multi-Service-Architektur
- optionaler pgAdmin-Zugang
- optionaler Memory-Stress-Test für Container-Experimente

---

## Screenshots

### To-Do-Dashboard

![To-Do-Dashboard](docs/images/dashboard.png)

### Login

![Login](docs/images/login.png)

### Registrierung

![Registrierung](docs/images/registration.png)

---

## Architektur

Die Anwendung besteht aus mehreren getrennten Services:

```text
                    ┌─────────────────────┐
                    │       Browser       │
                    └──────────┬──────────┘
                               │
                         localhost:8080
                               │
                    ┌──────────▼──────────┐
                    │   Client / Nginx    │
                    │      TypeScript     │
                    └────────┬───┬────────┘
                             │   │
                             │   │ Authentifizierung
                       To-Dos│   │
                             │   │
                         :8081   :8090
                             │   │
                  ┌──────────▼┐ ┌▼──────────────────┐
                  │ To-Do-API │ │ Identity Provider │
                  │  Express  │ │   Java / Vert.x   │
                  └─────┬─────┘ └─────────┬─────────┘
                        │                 │
                   Todo-Volume            │
                                          │
                               ┌──────────▼──────────┐
                               │     PostgreSQL      │
                               │      Benutzer       │
                               └─────────────────────┘
```

### Authentifizierungsablauf

1. Ein Benutzer registriert sich beim Identity Provider.
2. Das Passwort wird gehasht in PostgreSQL gespeichert.
3. Beim Login prüft der Identity Provider die Zugangsdaten.
4. Bei erfolgreicher Anmeldung wird ein mit RSA signiertes JWT erstellt.
5. Das Frontend sendet das JWT im `Authorization`-Header an die To-Do-API.
6. Die To-Do-API verifiziert das JWT.
7. Die Benutzer-ID aus dem Token wird verwendet, um ausschließlich die
   To-Dos des angemeldeten Benutzers bereitzustellen.

Dadurch kann ein Benutzer weder die To-Dos anderer Benutzer anzeigen noch
über deren IDs verändern oder löschen.

---

## Technologie-Stack

### Frontend

- TypeScript
- HTML
- Bootstrap 5
- Font Awesome
- Nginx

### To-Do-API

- Node.js
- TypeScript
- Express
- LowDB
- `express-jwt`

### Identity Provider

- Java
- Vert.x
- Gradle
- PostgreSQL
- JWT
- RSA / RS256
- Passwort-Hashing

### Infrastruktur

- Docker
- Docker Compose
- PostgreSQL
- Nginx
- optional: pgAdmin

---

## Projektstruktur

```text
to-do-app/
├── client_app/              # Frontend
│   ├── public/
│   ├── src/
│   ├── scripts/
│   └── Dockerfile
│
├── todo_api/                # REST API für To-Dos
│   ├── src/
│   ├── docs/
│   └── Dockerfile
│
├── identity-provider/       # Authentifizierung und Benutzerverwaltung
│   ├── idp/
│   │   ├── src/
│   │   ├── gradle/
│   │   └── Dockerfile
│   └── keys/
│
├── docs/
│   ├── architecture.md
│   └── security.md
│
├── compose.yml
├── .env.example
├── .gitignore
└── README.md
```

Generierte Dateien wie `node_modules`, `build`, `.idea` und lokale
Anwendungsdaten werden nicht versioniert.

Die lokal erzeugten RSA-Schlüssel (`private-key.pem` und `public-key.pem`)
werden über `.gitignore` vom Repository ausgeschlossen.

---

# Installation

## Voraussetzungen

Für den einfachsten Start werden benötigt:

- Docker Desktop
- Docker Compose
- OpenSSL

Node.js und Java sind nur notwendig, wenn die einzelnen Services außerhalb
von Docker gebaut oder entwickelt werden sollen.

---

## 1. Repository klonen

```bash
git clone https://github.com/CamilaNChavez/to-do-app.git
cd to-do-app
```

---

## 2. Umgebungsvariablen einrichten

Die Beispieldatei kopieren:

```bash
cp .env.example .env
```

Beispiel:

```env
POSTGRES_USER=user
POSTGRES_PASSWORD=your_password
POSTGRES_DB=idp

PGADMIN_EMAIL=admin@example.com
PGADMIN_PASSWORD=your_admin_password
```

Die Datei `.env` enthält lokale Zugangsdaten und wird deshalb nicht
in Git versioniert.

---

## 3. RSA-Schlüsselpaar erzeugen

In den Schlüsselordner wechseln:

```bash
cd identity-provider/keys
```

Privaten RSA-Schlüssel erzeugen:

```bash
openssl genrsa -out private-key.pem 4096
```

Öffentlichen Schlüssel erzeugen:

```bash
openssl rsa -in private-key.pem -pubout -out public-key.pem
```

Zurück in den Projektordner:

```bash
cd ../..
```

`private-key.pem` ist über `.gitignore` vom Repository ausgeschlossen.

---

## 4. Anwendung starten

```bash
docker compose up --build
```

Alternativ:

```bash
npm run compose:up
```

Danach sind folgende Services verfügbar:

| Service | Adresse |
|---|---|
| Frontend | `http://localhost:8080` |
| To-Do-API | `http://localhost:8081` |
| Identity Provider | `http://localhost:8090` |

---

## Registrierung

Nach dem Start kann unter

```text
http://localhost:8080/register.html
```

ein Benutzerkonto erstellt werden.

Der Login befindet sich unter:

```text
http://localhost:8080/login.html
```

Jeder registrierte Benutzer erhält anschließend eine eigene To-Do-Liste.

---

# Persistenz

Die Anwendung verwendet zwei Docker-Volumes:

```text
idp_postgres_data
todo_data
```

### `idp_postgres_data`

Speichert die PostgreSQL-Daten des Identity Providers.

### `todo_data`

Speichert die LowDB-Daten der To-Do-API.

Ein normales

```bash
docker compose down
```

löscht diese Daten nicht.

Um Container **und** persistente Daten bewusst zu entfernen:

```bash
docker compose down -v
```

> Achtung: Dabei werden sowohl Benutzerkonten als auch To-Dos gelöscht.

---

# Sicherheit

Für die Portfolio-Version wurden verschiedene Sicherheitsaspekte überarbeitet.

### Authentifizierung

- JWT-basierte Authentifizierung
- RSA-Signatur mit `RS256`
- Prüfung des Tokens in der To-Do-API
- fehlende oder ungültige Tokens führen zu `401 Unauthorized`

### Autorisierung

Die Benutzer-ID aus dem JWT wird serverseitig verwendet, um To-Dos einem
Benutzer zuzuordnen.

Ein Benutzer kann dadurch ausschließlich seine eigenen To-Dos:

- anzeigen
- bearbeiten
- abschließen
- löschen

### Benutzerverwaltung

- Passwörter werden gehasht gespeichert
- E-Mail-Adressen müssen eindeutig sein
- PostgreSQL besitzt zusätzlich eine `UNIQUE`-Constraint für E-Mail-Adressen
- Registrierungsdaten werden validiert
- doppelte E-Mail-Adressen führen zu `409 Conflict`

### Secrets

Folgende Daten werden nicht im Repository gespeichert:

- privater RSA-Schlüssel
- öffentlicher RSA-Schlüssel des lokal erzeugten Schlüsselpaars
- `.env`
- Datenbankpasswörter
- lokale Laufzeitdaten

Der öffentliche RSA-Schlüssel ist nicht geheim, wird in diesem Projekt jedoch
gemeinsam mit dem privaten Schlüssel lokal erzeugt und daher ebenfalls nicht
versioniert.

### Dependencies

Die produktiven npm-Abhängigkeiten von Frontend und To-Do-API wurden
mit `npm audit --omit=dev` überprüft.

---

# Nützliche Befehle

Compose-Konfiguration prüfen:

```bash
npm run compose:check
```

Images bauen:

```bash
npm run compose:build
```

Anwendung starten:

```bash
npm run compose:up
```

Anwendung stoppen:

```bash
npm run compose:down
```

Logs anzeigen:

```bash
npm run compose:logs
```

---

# Lokale Entwicklung

## Frontend

```bash
cd client_app
npm ci
npm run build
```

## To-Do-API

```bash
cd todo_api
npm ci
npm run build
```

## Identity Provider

```bash
cd identity-provider/idp
./gradlew build
```

---

# Optional: pgAdmin

pgAdmin ist als optionales Docker-Compose-Profil konfiguriert und wird
beim normalen Start nicht ausgeführt.

Start:

```bash
docker compose --profile tools up
```

Danach erreichbar unter:

```text
http://localhost:5050
```

---

# Memory-Stress-Test

Im Rahmen einer Hausübung wurde untersucht, wie sich ein Docker-Container
bei einer begrenzten Speichermenge verhält.

Dafür existiert ein optionaler Endpunkt:

```text
GET /stress-memory
```

In der Portfolio-Version ist dieser Endpunkt standardmäßig deaktiviert.

Für einen kontrollierten Test kann er aktiviert werden:

```bash
ENABLE_STRESS_TEST=true STRESS_TEST_MB=64 docker compose up --build
```

Der Endpunkt reserviert bei einem Request zusätzlichen Arbeitsspeicher und
dient ausschließlich Entwicklungs- und Lernzwecken.

Er sollte nicht in produktiven Umgebungen aktiviert werden.

---

# Projektentstehung

Das Projekt entstand im Rahmen des Hochschulmoduls
**Praktische Informatik 2 (INF1006)**.

Als Ausgangsbasis stellte das Lehrteam eine bereits implementierte
To-Do-Anwendung mit Frontend und REST-API bereit.

Diese Ausgangsbasis wurde im Verlauf des Semesters in einer Zweiergruppe
analysiert und schrittweise erweitert.

Zu den Themen der Hausübungen gehörten unter anderem:

- Git und kollaborative Versionsverwaltung
- Analyse einer bestehenden Softwarearchitektur
- Docker und Containerisierung
- Docker Compose
- Prozess- und Speicherverwaltung
- verteilte Systeme
- CORS
- Authentifizierung und Autorisierung
- JWT
- Identity Provider
- relationale Datenbanken

---

# Team und Beiträge

Das Semesterprojekt wurde gemeinsam von:

- **Camila Chavez**
- **Rojda Adir**

bearbeitet.

Die ursprüngliche To-Do-Anwendung selbst war eine bereitgestellte
Ausgangsbasis des Lehrteams und wurde nicht von uns von Grund auf neu
entwickelt.

## Mein Beitrag im Semesterprojekt

Meine Beiträge im Rahmen der Gruppenarbeit umfassten unter anderem:

- Arbeiten an der Aufteilung und Weiterentwicklung der To-Do-API
- Umbenennung von `server_api` zu `todo_api`
- Dockerisierung von Client und To-Do-API
- Integration mehrerer Services mit Docker Compose
- Arbeiten am Echo-Server
- CORS-Konfiguration
- Umsetzung der Login-Oberfläche
- Umsetzung der Logout-Funktion
- Übertragung des JWT im Frontend
- Integration von `express-jwt`
- Validierung von JWTs in der To-Do-API
- Übergabe des RSA Public Keys an die To-Do-API
- Einbindung des Identity Providers in Docker Compose
- Verwendung von Docker Secrets für RSA-Schlüssel
- Arbeiten an Datenbank- und Compose-Konfigurationen
- technische Dokumentation zu Architektur, JWT und Authentifizierung
- Arbeiten am Memory-Stress-Test und dessen Docker-Konfiguration

Weitere Bestandteile des Semesterprojekts wurden gemeinsam mit meiner
Teampartnerin umgesetzt.

---

## Erweiterungen für die Portfolio-Version

Nach Abschluss des Hochschulprojekts habe ich den Semesterstand
eigenständig weiter überarbeitet.

Dabei wurden unter anderem folgende Änderungen vorgenommen:

- Projektstruktur bereinigt
- nicht benötigte Übungsbestandteile entfernt
- neuen privaten RSA-Schlüssel erzeugt
- Secrets aus dem Repository entfernt
- reproduzierbaren Docker-Build für den Identity Provider eingerichtet
- PostgreSQL-Healthcheck ergänzt
- Startreihenfolge der Container verbessert
- persistentes Docker-Volume für To-Dos eingerichtet
- JWT-Fehlerbehandlung korrigiert (`401` statt `500`)
- CORS-Middleware korrigiert
- Memory-Stress-Test standardmäßig deaktiviert
- öffentlichen Registrierungsablauf ergänzt
- Register-Seite im Frontend erstellt
- doppeltes Passwort-Hashing korrigiert
- Benutzer-Update in der Datenbank korrigiert
- Registrierungsdaten validiert
- `400`, `409` und `500` sauber unterschieden
- Fehlerantworten als JSON vereinheitlicht
- Datenbankabfragen für nicht vorhandene Benutzer korrigiert
- To-Dos einem Benutzer zugeordnet
- Zugriff auf fremde To-Dos verhindert
- Identity-Provider-Startlogik verbessert
- Graceful Shutdown des Identity Providers verbessert
- produktive npm-Sicherheitslücken behoben
- Frontend-Build von vollständigem `node_modules` auf benötigte Assets reduziert
- lokale Zugangsdaten in `.env` ausgelagert
- Dokumentation für die Portfolio-Version überarbeitet

---

# Weitere Dokumentation

Zusätzliche technische Informationen:

- [`docs/architecture.md`](docs/architecture.md)
- [`docs/security.md`](docs/security.md)
- [`todo_api/docs/api.md`](todo_api/docs/api.md)

---

# Hinweis zur Veröffentlichung

Dieses Repository basiert teilweise auf einer für das Hochschulmodul
bereitgestellten Projektgrundlage.

Vor einer öffentlichen Veröffentlichung sollte daher geprüft werden,
unter welcher Lizenz bzw. mit welcher Freigabe die ursprüngliche
Ausgangsbasis weiterveröffentlicht werden darf.
