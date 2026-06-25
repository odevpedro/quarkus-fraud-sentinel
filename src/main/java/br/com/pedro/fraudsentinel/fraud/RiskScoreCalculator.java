package br.com.pedro.fraudsentinel.fraud;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RiskScoreCalculator {

    private static final int MAX_SCORE = 100;

    public int calculate(int accumulatedScore) {
        return Math.min(accumulatedScore, MAX_SCORE);
    }

    public FraudDecision decide(int riskScore) {
        if (riskScore >= 80) {
            return FraudDecision.BLOCKED;
        }
        if (riskScore >= 40) {
            return FraudDecision.MANUAL_REVIEW;
        }
        return FraudDecision.APPROVED;
    }
}
