# Architektur der To-Do-App

## Überblick

Die To-Do-App ist als containerisierte, verteilte Anwendung aufgebaut.
Sie besteht aus drei Anwendungsdiensten sowie einer PostgreSQL-Datenbank:

- Frontend
- To-Do-API
- Identity Provider
- PostgreSQL

Die Services werden gemeinsam über Docker Compose gestartet.

## Komponenten

### Frontend

Das Frontend besteht aus HTML und TypeScript und wird über Nginx ausgeliefert.

Aufgaben:

- Registrierung und Login
- Darstellung der To-Dos
- Erstellen, Bearbeiten und Löschen von To-Dos
- Filtern und Sortieren
- Speicherung des JWT im Browser
- Übertragung des JWT an die To-Do-API

Standard-Port:

```text
8080
````

### To-Do-API

Die To-Do-API basiert auf Node.js, TypeScript und Express.

Aufgaben:

* Bereitstellung der REST-Endpunkte für To-Dos
* Validierung eingehender Daten
* Geschäftslogik
* Verifikation von JWTs
* Zuordnung der To-Dos zum authentifizierten Benutzer
* Persistente Speicherung der To-Dos

Standard-Port im Docker-Setup:

```text
8081
```

Die Daten werden dateibasiert gespeichert und über ein Docker-Volume
persistiert.

### Identity Provider

Der Identity Provider ist mit Java und Vert.x implementiert.

Aufgaben:

* Registrierung neuer Benutzer
* Verwaltung der Benutzerkonten
* Prüfung von Login-Daten
* Passwort-Hashing
* Erstellung RSA-signierter JWTs

Standard-Port:

```text
8090
```

Benutzerdaten werden in PostgreSQL gespeichert.

### PostgreSQL

PostgreSQL dient als persistente Datenbank des Identity Providers.

Gespeichert werden unter anderem:

* Benutzer-ID
* E-Mail-Adresse
* Passwort-Hash
* Vorname
* Nachname

Die Daten werden über ein Docker-Volume persistiert.

---

## Architekturdiagramm

```text
                     ┌─────────────────────┐
                     │       Browser       │
                     └──────────┬──────────┘
                                │
                           HTTP │
                                ▼
                     ┌─────────────────────┐
                     │   Frontend / Nginx  │
                     │     TypeScript      │
                     │       :8080         │
                     └─────────┬───────────┘
                               │
                ┌──────────────┴──────────────┐
                │                             │
                │ Todo-Anfragen               │ Login /
                │ + JWT                       │ Registrierung
                ▼                             ▼
       ┌──────────────────┐          ┌──────────────────────┐
       │    To-Do-API     │          │  Identity Provider   │
       │ Express / Node.js│          │    Java / Vert.x     │
       │      :8081       │          │        :8090         │
       └────────┬─────────┘          └──────────┬───────────┘
                │                               │
                │                               │ SQL
                ▼                               ▼
       ┌──────────────────┐          ┌──────────────────────┐
       │   Todo-Volume    │          │      PostgreSQL      │
       │     LowDB        │          │    Benutzerkonten    │
       └──────────────────┘          └──────────────────────┘
```

---

## Authentifizierung

Beim Login sendet der Client die Zugangsdaten an den Identity Provider.

Nach erfolgreicher Authentifizierung erzeugt der Identity Provider ein
mit dem privaten RSA-Schlüssel signiertes JWT.

Das Frontend speichert das Token und sendet es bei Anfragen an die
To-Do-API im HTTP-Header:

```text
Authorization: Bearer <token>
```

Die To-Do-API validiert die Signatur mit dem öffentlichen RSA-Schlüssel.

Zwischen Identity Provider und To-Do-API ist dadurch für die
Token-Verifikation keine direkte HTTP-Kommunikation notwendig.

---

## Benutzerbezogene Autorisierung

Die To-Do-API verwendet die Benutzer-ID aus dem `sub`-Claim des JWT.

Neue To-Dos werden dieser Benutzer-ID zugeordnet.

Bei Lese-, Änderungs- und Löschoperationen wird sowohl die ID des To-Dos
als auch die ID des angemeldeten Benutzers berücksichtigt.

Dadurch kann ein Benutzer ausschließlich auf seine eigenen To-Dos zugreifen.

---

## Persistenz

Für persistente Daten verwendet Docker Compose zwei Volumes:

```text
todo_data
idp_postgres_data
```

`todo_data` enthält die Daten der To-Do-API.

`idp_postgres_data` enthält die PostgreSQL-Daten des Identity Providers.

Die Daten bleiben bei einem normalen

```bash
docker compose down
```

erhalten.

Mit

```bash
docker compose down -v
```

werden die Volumes bewusst entfernt.

---

## Containerisierung

Alle Anwendungsbestandteile laufen in separaten Docker-Containern.

Docker Compose übernimmt:

* Build und Start der Services
* gemeinsames Netzwerk
* Umgebungsvariablen
* Docker Volumes
* RSA-Key-Mounts
* PostgreSQL-Healthcheck
* Startabhängigkeiten

pgAdmin kann optional über ein separates Compose-Profil gestartet werden.

---

## Architekturstil

Die Anwendung kombiniert zwei Ebenen der Strukturierung.

### Verteilte Service-Architektur

Frontend, To-Do-API und Identity Provider laufen als unabhängige Services.

### Schichten innerhalb der To-Do-API

Die To-Do-API ist intern in mehrere Verantwortungsbereiche gegliedert:

```text
API Layer
    ↓
Service Layer
    ↓
Persistence Layer
```

Dadurch werden HTTP-Verarbeitung, Geschäftslogik und Datenzugriff
voneinander getrennt.
