package br.com.pedro.fraudsentinel.fraud;

import java.util.List;

public class FraudAnalysisResult {

    private String transactionId;
    private FraudDecision decision;
    private int riskScore;
    private List<RiskReason> reasons;

    public FraudAnalysisResult() {
    }

    public FraudAnalysisResult(String transactionId, FraudDecision decision, int riskScore, List<RiskReason> reasons) {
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

    public FraudDecision getDecision() {
        return decision;
    }

    public void setDecision(FraudDecision decision) {
        this.decision = decision;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public List<RiskReason> getReasons() {
        return reasons;
    }

    public void setReasons(List<RiskReason> reasons) {
        this.reasons = reasons;
    }
}
