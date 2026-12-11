# Idempotent Transaction Service

A Java 17 + Spring Boot 3.2 REST service demonstrating idempotent batch transaction processing.

## Requirements
- JDK 17
- Maven 3.8+
- Internet access for the first Maven dependency download

## Run
```bash
mvn test
mvn spring-boot:run
```

In another terminal:
```bash
curl -X POST http://localhost:8080/api/v1/transactions/batch -H "Content-Type: application/json" -d @sample-input.json
curl http://localhost:8080/api/v1/report
```

## Design
- Idempotency key: `requestId + transactionId`
- Transactions are sorted by `accountId` and `sequence` before processing.
- Per-account sequence checks reject stale/out-of-order transactions.
- Valid requests update an in-memory balance.
- Invalid requests are recorded in a demo dead-letter queue.
- Retry policy is bounded at three attempts; this demo succeeds on the first attempt because it has no transient downstream system.

## Important limitations
This is an assessment/demo implementation. State is in memory and is cleared on restart. For production, replace it with a durable database, unique constraints, transactional balance updates, a real retry scheduler, and a persistent DLQ.
