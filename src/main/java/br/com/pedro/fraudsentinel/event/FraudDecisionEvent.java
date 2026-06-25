package br.com.pedro.fraudsentinel.event;

import java.time.LocalDateTime;

public class FraudDecisionEvent {

    private String transactionId;
    private String customerId;
    private String decision;
    private int riskScore;
    private String correlationId;
    private LocalDateTime occurredAt;

    public FraudDecisionEvent() {
    }

    public FraudDecisionEvent(String transactionId, String customerId, String decision,
                               int riskScore, String correlationId, LocalDateTime occurredAt) {
        this.transactionId = transactionId;
        this.customerId = customerId;
        this.decision = decision;
        this.riskScore = riskScore;
        this.correlationId = correlationId;
        this.occurredAt = occurredAt;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}
