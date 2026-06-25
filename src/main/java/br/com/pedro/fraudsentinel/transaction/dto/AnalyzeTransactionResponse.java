package br.com.pedro.fraudsentinel.transaction.dto;

import java.util.List;

public class AnalyzeTransactionResponse {

    private String transactionId;
    private String decision;
    private int riskScore;
    private List<FraudReasonResponse> reasons;

    public AnalyzeTransactionResponse() {
    }

    public AnalyzeTransactionResponse(String transactionId, String decision, int riskScore, List<FraudReasonResponse> reasons) {
        this.transactionId = transactionId;
        this.decision = decision;
        this.riskScore = riskScore;
        this.reasons = reasons;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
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

    public List<FraudReasonResponse> getReasons() {
        return reasons;
    }

    public void setReasons(List<FraudReasonResponse> reasons) {
        this.reasons = reasons;
    }
}
