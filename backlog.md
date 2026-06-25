# Backlog - Quarkus Fraud Sentinel

## Em andamento

- Nenhuma tarefa em andamento no momento.

## Concluidas

- [x] **2026-06-24** - Criar projeto Quarkus com Maven (pom.xml, estrutura base)
- [x] **2026-06-24** - Criar dominio principal (Transaction entity, DTOs, enums)
- [x] **2026-06-24** - Implementar 7 regras antifraude (FraudRule interface + implementacoes)
- [x] **2026-06-24** - Criar FraudAnalysisService, RiskScoreCalculator, TransactionContext
- [x] **2026-06-24** - Criar TransactionResource e TransactionService
- [x] **2026-06-24** - Adicionar persistencia com Hibernate Panache e PostgreSQL
- [x] **2026-06-24** - Adicionar dominios CustomerProfile, KnownDevice, MerchantBlacklist, FraudAuditEvent
- [x] **2026-06-24** - Configurar dados iniciais via import.sql
- [x] **2026-06-24** - Criar testes de integracao com @QuarkusTest (9 cenarios)
- [x] **2026-06-24** - Implementar CorrelationIdFilter
- [x] **2026-06-24** - Implementar Health Check (database custom)
- [x] **2026-06-24** - Configurar OpenAPI / Swagger
- [x] **2026-06-24** - Adicionar metricas Micrometer (Prometheus)
- [x] **2026-06-24** - Tratamento de erro global (GlobalExceptionMapper)
- [x] **2026-06-24** - Criar Dockerfile e docker-compose.yml
- [x] **2026-06-24** - Documentacao completa (README, backlog, feature-flows, data-model)

## Pendentes

- Integracao Kafka via SmallRye Reactive Messaging (fraud.transaction.analyzed)
- Cache Redis para merchant blacklist e customer profiles
- ExternalRiskScoreClient com @Retry, @CircuitBreaker, @Fallback
- OpenTelemetry tracing
- Rate limiting
- Endpoints administrativos para gerenciamento de regras
- Testcontainers para PostgreSQL em testes (substituir H2)
- Perfil native com GraalVM
- CI/CD pipeline
