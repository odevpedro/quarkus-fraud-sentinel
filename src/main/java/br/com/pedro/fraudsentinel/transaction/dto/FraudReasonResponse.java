package br.com.pedro.fraudsentinel.transaction.dto;

public class FraudReasonResponse {

    private String rule;
    private String description;
    private int scoreAdded;

    public FraudReasonResponse() {
    }

    public FraudReasonResponse(String rule, String description, int scoreAdded) {
        this.rule = rule;
        this.description = description;
        this.scoreAdded = scoreAdded;
    }

    public String getRule() {
        return rule;
    }

    public void setRule(String rule) {
        this.rule = rule;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getScoreAdded() {
        return scoreAdded;
    }

    public void setScoreAdded(int scoreAdded) {
        this.scoreAdded = scoreAdded;
    }
}
