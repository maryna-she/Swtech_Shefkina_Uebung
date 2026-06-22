# Movie API

Dieses Projekt ist eine REST-API zur Verwaltung von Filmen. Die Anwendung wurde mit
Java 21 und Spring Boot entwickelt. Im Docker-Betrieb werden die Filme dauerhaft
in einer PostgreSQL-Datenbank gespeichert.

## Voraussetzungen

Für den lokalen Start:

- Java 21

Für den Start als Container:

- Docker Desktop

## Anwendung lokal starten

Unter Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Unter Linux oder macOS:

```bash
./mvnw spring-boot:run
```

Die Anwendung ist anschließend unter `http://localhost:8080` erreichbar.

Unter `http://localhost:8080/` steht außerdem eine einfache Weboberfläche zur
Verfügung. Über sie können alle Funktionen der REST-API verwendet werden.

## Tests ausführen

Unter Windows:

```powershell
.\mvnw.cmd test
```

Unter Linux oder macOS:

```bash
./mvnw test
```

## Docker-Image bauen und starten

Image bauen:

```bash
docker build -t movies-app .
```

Container starten:

```bash
docker run --rm -p 8080:8080 movies-app
```

Der Parameter `--rm` entfernt den Container nach dem Beenden. Das Image bleibt
weiterhin erhalten.

## Anwendung mit Docker Compose starten

Die Anwendung kann inklusive Image-Build mit Docker Compose gestartet werden:

```bash
docker compose up --build
```

Anschließend ist die API unter `http://localhost:8080` erreichbar.

Docker Compose startet zwei Services:

- `movies-app`: die Spring-Boot-Anwendung
- `movies-db`: die PostgreSQL-Datenbank

Die Anwendung wird erst gestartet, wenn die Datenbank betriebsbereit ist.

Container beenden und entfernen:

```bash
docker compose down
```

Die gespeicherten Filme bleiben dabei erhalten, weil PostgreSQL das Docker-Volume
`movies-data` verwendet. Beim nächsten Start mit `docker compose up` stehen die
Daten wieder zur Verfügung.

Das Volume und alle gespeicherten Daten werden nur mit folgendem Befehl gelöscht:

```bash
docker compose down --volumes
```

## Endpunkte

### Alle Filme abfragen

```http
GET /movies
```

Erfolgreiche Response: `200 OK`

### Film hinzufügen

```http
POST /movies
Content-Type: application/json
```

Request-Body:

```json
{
  "name": "Prey"
}
```

Beim Speichern wird automatisch eine UUID erzeugt. Erfolgreiche Response:
`201 Created`

Beispiel:

```json
{
  "id": "2c5ef63d-e1e4-4ec8-8807-aaf93d27b89e",
  "name": "Prey"
}
```

### Film anhand der ID abfragen

```http
GET /movies/{id}
```

- Film gefunden: `200 OK`
- Film nicht gefunden: `404 Not Found`

### Filme anhand des Namens suchen

```http
GET /movies/name/{name}
```

Die Suche unterscheidet nicht zwischen Groß- und Kleinschreibung. Da ein Name
mehrfach vorkommen darf, wird immer eine Liste zurückgegeben.

- Treffer vorhanden: `200 OK` mit allen Treffern
- Keine Treffer: `200 OK` mit einer leeren Liste

Beispiel:

```http
GET /movies/name/pREy
```

### Film anhand der ID löschen

```http
DELETE /movies/id/{id}
```

- Film erfolgreich gelöscht: `204 No Content`
- Film nicht gefunden: `404 Not Found`

## Beispiel mit curl

Alle Filme abfragen:

```bash
curl http://localhost:8080/movies
```

Film hinzufügen:

```bash
curl -X POST http://localhost:8080/movies \
  -H "Content-Type: application/json" \
  -d '{"name":"Prey"}'
```

## Speicherung

Im Docker-Betrieb verwendet die Anwendung PostgreSQL 17. Die Datenbank läuft in
einem eigenen Container und speichert ihre Dateien im Volume `movies-data`.
Dadurch bleiben neu hinzugefügte Filme auch nach einem Neustart der Anwendung und
der Container erhalten.

Beim ersten Start werden `Inception`, `The Matrix` und `Interstellar` eingefügt.
Sind bereits Filme vorhanden, werden diese Startdaten nicht erneut angelegt.

Für lokale Maven-Tests wird eine eingebettete H2-Datenbank verwendet.

## Continuous Integration

Die GitHub-Actions-Pipeline befindet sich unter
`.github/workflows/ci.yaml`. Sie wird bei jedem Push und bei jedem Pull Request
automatisch ausgeführt.

Die Pipeline:

1. richtet Java 21 ein,
2. baut die Anwendung,
3. führt alle automatisierten Tests aus,
4. baut das Docker-Image,
5. veröffentlicht das Image bei einem Push in der GitHub Container Registry.

Der aktuelle Status ist im GitHub-Repository unter `Actions` sichtbar.

Das veröffentlichte Image kann folgendermaßen heruntergeladen werden:

```bash
docker pull ghcr.io/maryna-she/swtech-shefkina-uebung:latest
```

Neben dem Tag `latest` wird jedes Image zusätzlich mit dem Git-Commit-Hash
versehen. Bei Pull Requests wird das Image nur gebaut und nicht veröffentlicht.

## Projektstruktur

```text
src/main/java/.../movie/
├── MovieController.java
├── MovieStorage.java
├── MovieDataInitializer.java
├── Movie.java
├── CreateMovieRequest.java
├── MovieNotFoundException.java
├── MovieExceptionHandler.java
└── ErrorResponse.java
```

- `MovieController` stellt die REST-Endpunkte bereit.
- `MovieStorage` verwaltet die Filme über JDBC in der Datenbank.
- `MovieDataInitializer` legt die Startdaten bei einer leeren Datenbank an.
- `Movie` beschreibt ein Film-Objekt mit UUID und Name.
- `MovieExceptionHandler` erzeugt die `404`-Response für unbekannte Filme.
