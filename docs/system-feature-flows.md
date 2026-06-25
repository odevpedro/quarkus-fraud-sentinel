# System Feature Flows - Quarkus Fraud Sentinel

## 1. Analise de fraude transacional

### Fluxo principal

1. Cliente envia requisicao POST /transactions/analyze com dados da transacao
2. Sistema valida payload com Hibernate Validator
3. Gera transactionId unico (TX-XXXXXXXX)
4. Extrai ou gera correlationId do header X-Correlation-Id
5. Registra evento de auditoria TRANSACTION_RECEIVED
6. Carrega perfil do cliente (CustomerProfile) pelo customerId
7. Registra evento CUSTOMER_PROFILE_LOADED
8. Consulta transacoes recentes do cliente (ultimos 10 minutos)
9. Registra evento RECENT_TRANSACTIONS_CHECKED
10. Carrega dispositivos conhecidos do cliente
11. Carrega merchants bloqueados ativos
12. Executa todas as FraudRule implementations registradas no CDI
13. Cada regra que dispara registra evento FRAUD_RULE_EXECUTED
14. Acumula scores das regras disparadas
15. Calcula score final (cap 100) via RiskScoreCalculator
16. Determina decisao (APPROVED / MANUAL_REVIEW / BLOCKED)
17. Registra evento RISK_SCORE_CALCULATED
18. Registra evento DECISION_TAKEN
19. Publica evento FraudDecisionEvent via FraudEventProducer
20. Registra evento EVENT_PUBLISHED
21. Persiste TransactionEntity com decisao e score
22. Retorna AnalyzeTransactionResponse

### Fluxo de erro

1. Validacao falha -> ConstraintViolationException -> GlobalExceptionMapper -> 400
2. Recurso nao encontrado -> NotFoundException -> GlobalExceptionMapper -> 404
3. Erro interno -> Exception generica -> GlobalExceptionMapper -> 500
4. Falha na analise -> registra ANALYSIS_FAILED na auditoria

## 2. Consulta de transacao

GET /transactions/{transactionId}
- Busca TransactionEntity por transactionId
- Retorna 404 se nao encontrado

## 3. Consulta de decisao

GET /transactions/{transactionId}/decision
- Busca TransactionEntity por transactionId
- Retorna apenas transactionId, decision, riskScore, reasons

## 4. Consulta de auditoria

GET /transactions/{transactionId}/audit
- Busca FraudAuditEvent por transactionId ordenado por createdAt
- Retorna timeline completa da analise

## 5. Perfil de risco do cliente

GET /customers/{customerId}/risk-profile
- Busca CustomerProfile por customerId
- Busca KnownDevice por customerId
- Retorna profile + dispositivos conhecidos

## 6. Listagem de regras

GET /fraud/rules
- Itera todas as FraudRule implementations via CDI Instance
- Retorna nome, descricao e status ativo

## 7. Health check

GET /q/health
- Liveness: padrao Quarkus
- Readiness: inclui DatabaseHealthCheck customizado (valida conexao JDBC)

## 8. Metricas

GET /q/metrics
- fraud.transactions.analyzed (counter)
- fraud.transactions.approved (counter)
- fraud.transactions.blocked (counter)
- fraud.transactions.manual_review (counter)
- fraud.analysis.time (timer)
