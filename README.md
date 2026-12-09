# LogSense AI

Application monitoring and log analysis platform.
**Stack:** Java 21 + Spring Boot 3 (backend), Python FastAPI (analysis), H2 / PostgreSQL (database), plain HTML dashboard (React comes later).

## Folder structure
```
logsense-ai/
  backend/        Spring Boot API + dashboard (static/index.html)
  ai-service/     Python FastAPI analysis service
  log-generator/  Sends fake logs for testing
  docs/           Roadmap
  docker-compose.yml   Optional PostgreSQL
```

## Requirements
| Tool | Version | Check |
|---|---|---|
| JDK | 21 | `java -version` |
| Maven | 3.9+ | `mvn -version` |
| Python | 3.10+ | `python --version` |

Maven on Windows: download "Binary zip" from maven.apache.org, extract, add its `bin` folder to PATH
(or `winget install Apache.Maven`). Open a **new** terminal afterwards.
Docker is only needed if you want PostgreSQL.

## Run (open 3 terminals)

**1. Backend**
```
cd backend
mvn spring-boot:run
```
Dashboard: http://localhost:8080  (H2 console: http://localhost:8080/h2-console, JDBC URL `jdbc:h2:file:./data/logsense`, user `sa`)

**2. Log generator**
```
cd log-generator
pip install -r requirements.txt
python generate_logs.py
```
Logs appear on the dashboard. Use `python generate_logs.py --burst` to simulate an incident.

**3. AI analysis service**
```
cd ai-service
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
uvicorn main:app --port 8000
```
Open http://localhost:8000/analyze (or /docs). After a burst it reports `anomaly_detected: true`
(needs at least 3 minutes of data, so let the normal generator run for a few minutes first, then burst).

## API
| Method | URL | Purpose |
|---|---|---|
| POST | /api/v1/logs/ingest | Send a log `{applicationName, level, message, timestamp?}` |
| GET | /api/v1/logs?level=ERROR&limit=100 | List logs |
| GET | /api/v1/stats | Count per level |

Test with curl:
```
curl -X POST http://localhost:8080/api/v1/logs/ingest -H "Content-Type: application/json" -d "{\"applicationName\":\"Payment-Service\",\"level\":\"ERROR\",\"message\":\"Database connection failed\"}"
```

## Use PostgreSQL instead of H2
```
docker compose up -d
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## VS Code
Install the "Extension Pack for Java" and "Spring Boot Extension Pack", then open the `backend` folder.

## Next steps
See docs/ROADMAP.md. Planned: JWT login, applications + API keys, alerts, incidents, React dashboard.
