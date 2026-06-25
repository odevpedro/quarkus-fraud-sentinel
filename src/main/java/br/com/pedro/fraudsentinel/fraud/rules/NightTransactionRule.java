package br.com.pedro.fraudsentinel.fraud.rules;

import java.math.BigDecimal;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import br.com.pedro.fraudsentinel.config.FraudRuleConfig;
import br.com.pedro.fraudsentinel.fraud.RiskReason;
import br.com.pedro.fraudsentinel.fraud.TransactionContext;

@ApplicationScoped
public class NightTransactionRule implements FraudRule {

    private static final BigDecimal HIGH_AMOUNT_THRESHOLD = BigDecimal.valueOf(1000);
    private static final int NIGHT_START_HOUR = 0;
    private static final int NIGHT_END_HOUR = 5;

    private final FraudRuleConfig config;

    public NightTransactionRule(FraudRuleConfig config) {
        this.config = config;
    }

    @Override
    public Optional<RiskReason> evaluate(TransactionContext context) {
        if (!isEnabled()) {
            return Optional.empty();
        }

        var occurredAt = context.getOccurredAt();
        if (occurredAt == null) {
            return Optional.empty();
        }

        int hour = occurredAt.getHour();
        if (hour >= NIGHT_START_HOUR && hour <= NIGHT_END_HOUR
                && context.getAmount().compareTo(HIGH_AMOUNT_THRESHOLD) > 0) {
            return Optional.of(new RiskReason(
                    getName(),
                    "High amount transaction during nighttime (00:00-05:00)",
                    15
            ));
        }

        return Optional.empty();
    }

    @Override
    public String getName() {
        return "NIGHT_TRANSACTION_RULE";
    }

    @Override
    public String getDescription() {
        return "Flags high-value transactions during nighttime hours";
    }

    @Override
    public boolean isEnabled() {
        return config.isNightTransactionEnabled();
    }
}
