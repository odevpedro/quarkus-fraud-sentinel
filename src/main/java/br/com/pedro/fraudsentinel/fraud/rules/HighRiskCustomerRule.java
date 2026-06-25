package br.com.pedro.fraudsentinel.fraud.rules;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import br.com.pedro.fraudsentinel.config.FraudRuleConfig;
import br.com.pedro.fraudsentinel.customer.CustomerRiskLevel;
import br.com.pedro.fraudsentinel.fraud.RiskReason;
import br.com.pedro.fraudsentinel.fraud.TransactionContext;

@ApplicationScoped
public class HighRiskCustomerRule implements FraudRule {

    private final FraudRuleConfig config;

    public HighRiskCustomerRule(FraudRuleConfig config) {
        this.config = config;
    }

    @Override
    public Optional<RiskReason> evaluate(TransactionContext context) {
        if (!isEnabled()) {
            return Optional.empty();
        }

        var profile = context.getCustomerProfile();
        if (profile == null || profile.getRiskLevel() == null) {
            return Optional.empty();
        }

        if (profile.getRiskLevel() == CustomerRiskLevel.HIGH) {
            return Optional.of(new RiskReason(
                    getName(),
                    "Customer has high risk profile",
                    30
            ));
        }

        if (profile.getRiskLevel() == CustomerRiskLevel.MEDIUM) {
            return Optional.of(new RiskReason(
                    getName(),
                    "Customer has medium risk profile",
                    15
            ));
        }

        return Optional.empty();
    }

    @Override
    public String getName() {
        return "HIGH_RISK_CUSTOMER_RULE";
    }

    @Override
    public String getDescription() {
        return "Flags transactions from customers with elevated risk profiles";
    }

    @Override
    public boolean isEnabled() {
        return config.isHighRiskCustomerEnabled();
    }
}
