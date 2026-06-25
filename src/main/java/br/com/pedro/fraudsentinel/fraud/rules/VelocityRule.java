package br.com.pedro.fraudsentinel.fraud.rules;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import br.com.pedro.fraudsentinel.config.FraudRuleConfig;
import br.com.pedro.fraudsentinel.fraud.RiskReason;
import br.com.pedro.fraudsentinel.fraud.TransactionContext;

@ApplicationScoped
public class VelocityRule implements FraudRule {

    private final FraudRuleConfig config;

    public VelocityRule(FraudRuleConfig config) {
        this.config = config;
    }

    @Override
    public Optional<RiskReason> evaluate(TransactionContext context) {
        if (!isEnabled()) {
            return Optional.empty();
        }

        long count = context.getRecentTransactionCount();

        if (count > 10) {
            return Optional.of(new RiskReason(
                    getName(),
                    "More than 10 transactions in the last 10 minutes",
                    40
            ));
        }

        if (count > 5) {
            return Optional.of(new RiskReason(
                    getName(),
                    "More than 5 transactions in the last 10 minutes",
                    25
            ));
        }

        return Optional.empty();
    }

    @Override
    public String getName() {
        return "VELOCITY_RULE";
    }

    @Override
    public String getDescription() {
        return "Flags high frequency of transactions in a short time window";
    }

    @Override
    public boolean isEnabled() {
        return config.isVelocityEnabled();
    }
}
