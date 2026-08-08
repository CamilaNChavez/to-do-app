# Sicherheitskonzept

## JWT-basierte Authentifizierung

Die Anwendung verwendet JSON Web Tokens (JWT) zur Authentifizierung.

Nach erfolgreichem Login stellt der Identity Provider ein JWT aus.
Das Frontend sendet dieses Token bei Anfragen an die To-Do-API im
`Authorization`-Header:

```text
Authorization: Bearer <token>
```

Die To-Do-API überprüft das Token, bevor ein geschützter Endpunkt
ausgeführt wird.

Fehlende oder ungültige Tokens führen zu:

```text
401 Unauthorized
```

---

## RSA-Signatur

JWTs werden mit dem Algorithmus `RS256` signiert.

Dabei werden zwei Schlüssel verwendet:

* Private Key: Signierung der Tokens im Identity Provider
* Public Key: Überprüfung der Signatur in der To-Do-API

Der Private Key ist geheim und darf nicht in Git gespeichert werden.

Der Public Key ist dagegen nicht geheim. Er wird dennoch über die
Docker-Compose-Konfiguration in die benötigten Container eingebunden,
damit Schlüssel und Anwendungscode voneinander getrennt bleiben.

Beispiel:

```yaml
secrets:
  private-key:
    file: ./identity-provider/keys/private-key.pem

  public-key:
    file: ./identity-provider/keys/public-key.pem
```

Innerhalb der Container stehen die Dateien unter `/run/secrets/...`
zur Verfügung.

---

## Autorisierung der To-Dos

Eine erfolgreiche Authentifizierung allein reicht nicht aus, um auf
beliebige To-Dos zuzugreifen.

Die To-Do-API verwendet die Benutzer-ID aus dem `sub`-Claim des JWT.

Jedes To-Do wird intern einem Benutzer zugeordnet.

Bei folgenden Operationen wird die Benutzer-ID berücksichtigt:

* Anzeigen aller To-Dos
* Anzeigen eines einzelnen To-Dos
* Erstellen eines To-Dos
* Bearbeiten eines To-Dos
* Änderung des Status
* Löschen eines To-Dos

Dadurch kann ein Benutzer nicht über die ID eines To-Dos auf Daten
eines anderen Benutzers zugreifen.

---

## Passwortspeicherung

Passwörter werden nicht im Klartext in PostgreSQL gespeichert.

Vor dem Speichern wird das Passwort gehasht.

Die Passwortverarbeitung findet zentral im Identity Provider statt.

---

## Registrierung

Bei der Registrierung werden Eingaben serverseitig validiert.

Unter anderem werden geprüft:

* Pflichtfelder
* Format der E-Mail-Adresse
* Mindestlänge des Passworts
* Eindeutigkeit der E-Mail-Adresse

Ungültige Eingaben führen zu:

```text
400 Bad Request
```

Eine bereits registrierte E-Mail-Adresse führt zu:

```text
409 Conflict
```

Zusätzlich besitzt die E-Mail-Spalte in PostgreSQL eine
`UNIQUE`-Constraint.

---

## Umgebungsvariablen

Lokale Konfigurationswerte und Zugangsdaten werden über eine `.env`
Datei bereitgestellt.

Beispielsweise:

```env
POSTGRES_USER=user
POSTGRES_PASSWORD=...
POSTGRES_DB=idp
```

Die lokale `.env`-Datei wird nicht in Git versioniert.

Stattdessen enthält das Repository eine:

```text
.env.example
```

mit Beispielwerten bzw. den benötigten Variablennamen.

---

## Nicht versionierte Daten

Folgende Dateien bzw. Verzeichnisse werden nicht in Git gespeichert:

* privater RSA-Schlüssel
* `.env`
* `node_modules`
* Build-Artefakte
* IDE-Konfiguration
* lokale Datenbankdateien

---

## Memory-Stress-Test

Die im Rahmen der Lehrveranstaltung implementierte
`/stress-memory`-Route kann bewusst Speicher reservieren.

Für die Portfolio-Version ist sie daher standardmäßig deaktiviert.

Sie muss explizit über

```env
ENABLE_STRESS_TEST=true
```

aktiviert werden.

Zusätzlich ist die pro Request reservierbare Speichermenge begrenzt.

Der Endpunkt ist ausschließlich für kontrollierte Entwicklungs- und
Container-Experimente vorgesehen.
