# Data Model - Quarkus Fraud Sentinel

## TransactionEntity

Tabela: `transactions`

| Campo | Tipo | Constraints | Descricao |
|-------|------|-------------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT | Identificador interno |
| transaction_id | VARCHAR | UNIQUE, NOT NULL | ID unico da transacao (TX-XXXXXXXX) |
| account_id | VARCHAR | NOT NULL | Conta de origem |
| customer_id | VARCHAR | NOT NULL | Cliente da transacao |
| amount | DECIMAL(15,2) | NOT NULL | Valor da transacao |
| merchant | VARCHAR | NOT NULL | Estabelecimento |
| country | VARCHAR(2) | NOT NULL | Pais (ISO 3166-1 alpha-2) |
| channel | VARCHAR | NOT NULL | Canal (MOBILE, WEB, ATM, AGENCY, API) |
| transaction_type | VARCHAR | NOT NULL | Tipo (PIX, TED, BOLETO, CARD, TRANSFER) |
| device_id | VARCHAR | NOT NULL | Identificador do dispositivo |
| occurred_at | TIMESTAMP | NOT NULL | Data/hora original da transacao |
| decision | VARCHAR | - | Decisao (APPROVED, MANUAL_REVIEW, BLOCKED) |
| risk_score | INTEGER | - | Score de risco calculado (0-100) |
| created_at | TIMESTAMP | NOT NULL | Data/hora do registro |

Relacionamentos:
- Nenhum FK direto. Referencia indireta a CustomerProfile via customerId.

---

## CustomerProfile

Tabela: `customer_profiles`

| Campo | Tipo | Constraints | Descricao |
|-------|------|-------------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT | Identificador interno |
| customer_id | VARCHAR | UNIQUE, NOT NULL | ID externo do cliente |
| document | VARCHAR | NOT NULL | Documento (CPF/CNPJ) |
| name | VARCHAR | NOT NULL | Nome do cliente |
| segment | VARCHAR | NOT NULL | Segmento (PF, PJ, PREMIUM, HIGH_INCOME, CORPORATE) |
| usual_country | VARCHAR(2) | NOT NULL | Pais habitual (ISO 3166-1 alpha-2) |
| average_transaction_amount | DECIMAL(15,2) | NOT NULL | Valor medio das transacoes |
| risk_level | VARCHAR | NOT NULL | Nivel de risco (LOW, MEDIUM, HIGH) |
| created_at | TIMESTAMP | NOT NULL | Data de criacao |
| updated_at | TIMESTAMP | NOT NULL | Data de atualizacao |

Relacionamentos:
- customer_id referenciado por KnownDevice.customer_id (logico)
- customer_id referenciado por TransactionEntity.customer_id (logico)

---

## KnownDevice

Tabela: `known_devices`

| Campo | Tipo | Constraints | Descricao |
|-------|------|-------------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT | Identificador interno |
| customer_id | VARCHAR | NOT NULL | Cliente proprietario |
| device_id | VARCHAR | NOT NULL | Identificador do dispositivo |
| first_seen_at | TIMESTAMP | NOT NULL | Primeira vez visto |
| last_seen_at | TIMESTAMP | NOT NULL | Ultima vez visto |
| trusted | BOOLEAN | NOT NULL | Dispositivo confiavel |

Relacionamentos:
- customer_id referencia CustomerProfile.customer_id (logico)

---

## MerchantBlacklist

Tabela: `merchant_blacklist`

| Campo | Tipo | Constraints | Descricao |
|-------|------|-------------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT | Identificador interno |
| merchant_name | VARCHAR | NOT NULL | Nome do estabelecimento |
| reason | VARCHAR | NOT NULL | Motivo do bloqueio |
| active | BOOLEAN | NOT NULL | Se esta ativo |
| created_at | TIMESTAMP | NOT NULL | Data de criacao |

---

## FraudAuditEvent

Tabela: `fraud_audit_events`

| Campo | Tipo | Constraints | Descricao |
|-------|------|-------------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT | Identificador interno |
| transaction_id | VARCHAR | NOT NULL | ID da transacao |
| event_type | VARCHAR | NOT NULL | Tipo (TRANSACTION_RECEIVED, CUSTOMER_PROFILE_LOADED, RECENT_TRANSACTIONS_CHECKED, FRAUD_RULE_EXECUTED, RISK_SCORE_CALCULATED, DECISION_TAKEN, EVENT_PUBLISHED, ANALYSIS_FAILED) |
| payload | TEXT | NOT NULL | Dados do evento (JSON) |
| created_at | TIMESTAMP | NOT NULL | Data/hora do evento |

Relacionamentos:
- transaction_id referencia TransactionEntity.transaction_id (logico)

---

## Regras de dominio

### TransactionType (enum)
PIX, TED, BOLETO, CARD, TRANSFER

### Channel (enum)
MOBILE, WEB, ATM, AGENCY, API

### FraudDecision (enum)
APPROVED, MANUAL_REVIEW, BLOCKED

### CustomerSegment (string)
PF, PJ, PREMIUM, HIGH_INCOME, CORPORATE

### CustomerRiskLevel (enum)
LOW, MEDIUM, HIGH

### FraudAuditEventType (enum)
TRANSACTION_RECEIVED, CUSTOMER_PROFILE_LOADED, RECENT_TRANSACTIONS_CHECKED, FRAUD_RULE_EXECUTED, RISK_SCORE_CALCULATED, DECISION_TAKEN, EVENT_PUBLISHED, ANALYSIS_FAILED

---

## Decisoes de arquitetura (ADR)

### ADR-001: H2 para testes ao inves de Testcontainers

Contexto: Testcontainers requer Docker, nem sempre disponivel em CI.
Decisao: Usar H2 em modo memoria no perfil de teste para garantir portabilidade.
Consequencia: import.sql deve ser compativel com ambos PostgreSQL e H2 (uso de DATEADD).

### ADR-002: Event producer abstrato (log-based)

Contexto: Kafka adiciona complexidade operacional significativa.
Decisao: FraudEventProducer implementa log-based publishing. Integracao Kafka preparada via configuracao MP.
Consequencia: Para ativar Kafka, basta configurar mp.messaging.outgoing.fraud-transaction-analyzed.
