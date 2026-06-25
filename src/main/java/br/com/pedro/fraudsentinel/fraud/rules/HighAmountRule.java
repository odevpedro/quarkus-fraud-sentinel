package br.com.pedro.fraudsentinel.fraud.rules;

import java.math.BigDecimal;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import br.com.pedro.fraudsentinel.config.FraudRuleConfig;
import br.com.pedro.fraudsentinel.fraud.RiskReason;
import br.com.pedro.fraudsentinel.fraud.TransactionContext;

@ApplicationScoped
public class HighAmountRule implements FraudRule {

    private final FraudRuleConfig config;

    public HighAmountRule(FraudRuleConfig config) {
        this.config = config;
    }

    @Override
    public Optional<RiskReason> evaluate(TransactionContext context) {
        if (!isEnabled()) {
            return Optional.empty();
        }

        var profile = context.getCustomerProfile();
        if (profile == null || profile.getAverageTransactionAmount() == null) {
            return Optional.empty();
        }

        BigDecimal amount = context.getAmount();
        BigDecimal avg = profile.getAverageTransactionAmount();

        if (amount.compareTo(avg.multiply(BigDecimal.valueOf(5))) > 0) {
            return Optional.of(new RiskReason(
                    getName(),
                    "Transaction amount is 5x above customer average",
                    45
            ));
        }

        if (amount.compareTo(avg.multiply(BigDecimal.valueOf(3))) > 0) {
            return Optional.of(new RiskReason(
                    getName(),
                    "Transaction amount is 3x above customer average",
                    30
            ));
        }

        return Optional.empty();
    }

    @Override
    public String getName() {
        return "HIGH_AMOUNT_RULE";
    }

    @Override
    public String getDescription() {
        return "Flags transactions with amount significantly above customer average";
    }

    @Override
    public boolean isEnabled() {
        return config.isHighAmountEnabled();
    }
}
