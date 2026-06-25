package br.com.pedro.fraudsentinel.fraud;

public class RiskReason {

    private String ruleName;
    private String description;
    private int scoreAdded;

    public RiskReason() {
    }

    public RiskReason(String ruleName, String description, int scoreAdded) {
        this.ruleName = ruleName;
        this.description = description;
        this.scoreAdded = scoreAdded;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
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
