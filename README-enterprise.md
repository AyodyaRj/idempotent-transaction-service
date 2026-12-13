# Enterprise Transaction Processing Platform
Angular + Java Spring Boot + SDET + optional local AI (Ollama)

## Features
- REST API accepts asynchronous transaction requests and persists them as PENDING.
- `requestId` is the idempotency key: duplicate submissions return the existing request.
- `accountId + sequence` is unique; duplicate account sequence is rejected with HTTP 409.
- Scheduled background worker processes only the lowest outstanding sequence per account.
- Statuses: PENDING, PROCESSING, COMPLETED, FAILED; failed requests can be retried.
- Angular dashboard supports request intake, status metrics, filtering, auto-refresh and retry.
- AI Business Context endpoint uses local Ollama if enabled; otherwise returns rule-based SDET/risk guidance.
- SDET test suite covers validation and idempotent submission.

## Run backend
Requirements: JDK 17+, Maven 3.9+.
```bash
cd backend
mvn spring-boot:run
```
API: http://localhost:8080
H2 console: http://localhost:8080/h2-console (JDBC `jdbc:h2:mem:txdb`, user `sa`, blank password).

## Run frontend
Requirements: Node.js 20+.
```bash
cd frontend
npm install
npm start
```
Open http://localhost:4200. The Angular dev server proxies `/api` to port 8080.

## Run SDET tests
```bash
cd backend
mvn test
```

## Optional local AI
Install Ollama from https://ollama.com/, then run `ollama pull llama3.2`.
Set `app.ai.enabled=true` in `backend/src/main/resources/application.properties`, restart Spring Boot, and use the AI panel. No OpenAI API key or paid credits are required. If Ollama is offline, a deterministic fallback is returned.

## IntelliJ
Open the extracted root folder. Open `backend/pom.xml` as a Maven project and run `TransactionProcessingApplication`. Run frontend commands in IntelliJ Terminal.

> Educational reference implementation, not a production payment processor. Production deployments should add Kafka/RabbitMQ, transactional outbox, distributed worker locking, Flyway/Liquibase, authentication, secrets management, monitoring, and reconciliation.
