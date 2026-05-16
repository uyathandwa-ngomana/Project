# MediClinic — Patient Profile & Symptoms Module

Spring Boot 3.2 + Java 17 + MySQL + vanilla HTML/CSS/JS (dark theme).

## Run

1. Create MySQL DB (or let JPA auto-create):
   ```sql
   SOURCE src/main/resources/db/schema.sql;
   ```
2. Update credentials in `src/main/resources/application.properties`.
3. Build & run:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Open http://localhost:8080
5. Health: http://localhost:8080/api/health (or `/actuator/health`)

## Endpoints

- `GET/POST/PUT/DELETE /api/patients[/{id}]`
- `POST /api/patients/{id}/symptoms` — submit symptoms, get AI analysis
- `GET  /api/patients/{id}/analyses`
- `POST /api/analyses/{id}/review` — doctor approves/rejects
- `GET  /api/patients/{id}/history`
- `POST /api/patients/{id}/history/sync` — pull from external EHR (simulated)
