# Quarkus Fraud Sentinel

A transaction antifraud API built with Java 21 and Quarkus, designed to analyze financial transactions through a rule-based risk engine.

> A realistic Quarkus backend project for studying fraud detection, transaction risk scoring and financial system architecture.

## Objective

Create a transaction fraud analysis API that receives financial transactions, executes a rule-based antifraud engine, calculates a risk score, makes a decision (APPROVED, MANUAL_REVIEW, or BLOCKED), and records a complete audit trail.

## Stack

### Core
- Java 21
- Quarkus 3.17
- Maven
- REST API (quarkus-rest)
- CDI / ArC
- Hibernate ORM with Panache
- PostgreSQL
- Hibernate Validator

### Observability
- SmallRye OpenAPI (Swagger)
- SmallRye Health
- Micrometer + Prometheus

### Testing
- JUnit 5
- REST Assured
- H2 (in-memory for tests)
- Quarkus Dev Services (PostgreSQL for dev mode)

### Prepared for evolution
- Kafka / SmallRye Reactive Messaging
- Redis
- SmallRye Fault Tolerance
- REST Client
- OpenTelemetry

## Quarkus concepts explored

- Quarkus REST (formerly RESTEasy Reactive)
- CDI / ArC with Instance injection for rule discovery
- Hibernate ORM with Panache repositories
- Dev Services for PostgreSQL auto-start
- Profile-specific configuration (dev, test, prod)
- Hibernate Validator for request validation
- SmallRye OpenAPI for Swagger documentation
- SmallRye Health with custom health checks
- Micrometer for metrics and Prometheus export
- JAX-RS filters for Correlation ID propagation
- Global exception mapper for standardized error responses
- @Transactional for transaction management

## Fraud analysis flow

```mermaid
flowchart TD
    A[Transaction Received] --> B[Validate Request]
    B --> C[Load Customer Profile]
    C --> D[Check Recent Transactions]
    D --> E[Execute Fraud Rules]
    E --> F[Calculate Risk Score]
    F --> G{Decision}
    G -->|0-39| H[APPROVED]
    G -->|40-79| I[MANUAL_REVIEW]
    G -->|80-100| J[BLOCKED]
    H --> K[Save Audit Trail]
    I --> K
    J --> K
    K --> L[Publish Fraud Event]
    L --> M[Return Response]
```

## Fraud rules

| Rule | Trigger | Points |
|------|---------|--------|
| HIGH_AMOUNT_RULE | Amount > 3x customer average | +30 |
| HIGH_AMOUNT_RULE | Amount > 5x customer average | +45 |
| VELOCITY_RULE | More than 5 transactions in 10 min | +25 |
| VELOCITY_RULE | More than 10 transactions in 10 min | +40 |
| UNKNOWN_DEVICE_RULE | Device never used by customer | +20 |
| UNKNOWN_DEVICE_RULE | Device known but not trusted | +10 |
| SUSPICIOUS_MERCHANT_RULE | Merchant on active blacklist | +40 |
| FOREIGN_COUNTRY_RULE | Country differs from customer's usual | +35 |
| NIGHT_TRANSACTION_RULE | Nighttime (00-05h) + amount > 1000 | +15 |
| HIGH_RISK_CUSTOMER_RULE | Customer risk level HIGH | +30 |
| HIGH_RISK_CUSTOMER_RULE | Customer risk level MEDIUM | +15 |

### Decision thresholds

- 0 to 39: APPROVED
- 40 to 79: MANUAL_REVIEW
- 80 to 100: BLOCKED (capped at 100)

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | /transactions/analyze | Analyze a transaction for fraud |
| GET | /transactions/{id} | Get transaction details |
| GET | /transactions/{id}/decision | Get transaction decision only |
| GET | /transactions/{id}/audit | Get audit trail for transaction |
| GET | /customers/{id}/risk-profile | Get customer risk profile |
| GET | /fraud/rules | List all fraud rules |
| GET | /q/health | Health check (SmallRye Health) |
| GET | /q/health/live | Liveness probe |
| GET | /q/health/ready | Readiness probe (includes DB check) |
| GET | /q/openapi | OpenAPI specification |
| GET | /q/metrics | Prometheus metrics |
| GET | /swagger | Swagger UI |

## How to run locally

### Prerequisites

- Java 21 (Corretto or OpenJDK)
- Maven 3.9+
- Docker (for Dev Services PostgreSQL)

### Development mode (with Dev Services)

```bash
./mvnw quarkus:dev
```

This starts the application in dev mode. Quarkus Dev Services automatically starts a PostgreSQL container. The schema is created and sample data is loaded via import.sql.

### Production mode

```bash
# Build
./mvnw clean package

# Run (requires PostgreSQL)
java -jar target/quarkus-fraud-sentinel-runner.jar
```

### Using Docker Compose

```bash
docker compose up --build
```

## How to run tests

```bash
./mvnw clean test
```

Tests use H2 in-memory database and do not require Docker. All 9 integration tests validate:
- Low risk transaction approval
- Manual review for high amount + unknown device
- Block for suspicious merchant + foreign country
- Invalid payload returns 400
- Audit trail is recorded
- 404 for non-existent transaction
- Fraud rules listing
- Customer risk profile
- 404 for non-existent customer

## API examples

### Analyze transaction

```bash
curl -X POST http://localhost:8080/transactions/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "ACC-123",
    "customerId": "CUS-HIGH-001",
    "amount": 5000.00,
    "merchant": "Suspicious Store",
    "country": "US",
    "channel": "MOBILE",
    "transactionType": "PIX",
    "deviceId": "UNKNOWN-DEVICE",
    "occurredAt": "2026-06-24T20:10:00"
  }'
```

Response:
```json
{
  "transactionId": "TX-A1B2C3D4",
  "decision": "BLOCKED",
  "riskScore": 95,
  "reasons": [
    { "rule": "HIGH_AMOUNT_RULE", "description": "Transaction amount is 3x above customer average", "scoreAdded": 30 },
    { "rule": "UNKNOWN_DEVICE_RULE", "description": "Device has not been used by this customer before", "scoreAdded": 20 },
    { "rule": "SUSPICIOUS_MERCHANT_RULE", "description": "Merchant is blacklisted", "scoreAdded": 40 },
    { "rule": "FOREIGN_COUNTRY_RULE", "description": "Transaction country differs from customer usual country", "scoreAdded": 35 }
  ]
}
```

### Health check

```bash
curl http://localhost:8080/q/health
```

## Project structure

```
src/main/java/br/com/pedro/fraudsentinel/
├── transaction/       # Transaction domain (Resource, Service, Repository, Entity, DTOs)
├── fraud/             # Fraud analysis engine (rules, score calculator, context)
├── customer/           # Customer profile domain
├── device/            # Known device domain
├── merchant/          # Merchant blacklist domain
├── audit/             # Audit trail domain
├── event/             # Fraud event producer
├── config/            # Configuration and filters
├── health/            # Custom health checks
├── metrics/           # Micrometer metrics
└── shared/            # Shared exceptions, mappers, utilities
```

## Architecture decisions

- **Dev Services vs Testcontainers**: Dev Services is used for development mode (auto-starts PostgreSQL). Tests use H2 in-memory to avoid Docker dependency during CI. For full integration testing with real PostgreSQL, use testcontainers profile.
- **Kafka**: Abstracted via `FraudEventProducer` interface. Phase 1 logs events. Phase 2 will use SmallRye Reactive Messaging.
- **Redis**: Cache prepared for phase 2. Phase 1 uses local in-memory via Quarkus cache.
- **Fault Tolerance**: `ExternalRiskScoreClient` interface prepared for phase 2.
- **H2 for tests**: PostgreSQL-specific SQL in import.sql is wrapped in `DATEADD()` for H2 compatibility.

## Roadmap

### Phase 1 (current)
- [x] REST API with fraud analysis
- [x] 7 antifraud rules
- [x] PostgreSQL persistence with Panache
- [x] Hibernate Validator
- [x] OpenAPI / Swagger
- [x] Health check
- [x] Correlation ID
- [x] Metrics
- [x] Audit trail
- [x] Integration tests
- [x] Docker support

### Phase 2 (next)
- [ ] Kafka integration via SmallRye Reactive Messaging
- [ ] Redis caching for merchant blacklist and customer profiles
- [ ] ExternalRiskScoreClient with fault tolerance (@Retry, @CircuitBreaker, @Fallback)
- [ ] OpenTelemetry tracing
- [ ] Rate limiting
- [ ] Admin endpoints for rule management
