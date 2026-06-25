package br.com.pedro.fraudsentinel.fraud.rules;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import br.com.pedro.fraudsentinel.config.FraudRuleConfig;
import br.com.pedro.fraudsentinel.fraud.RiskReason;
import br.com.pedro.fraudsentinel.fraud.TransactionContext;

@ApplicationScoped
public class SuspiciousMerchantRule implements FraudRule {

    private final FraudRuleConfig config;

    public SuspiciousMerchantRule(FraudRuleConfig config) {
        this.config = config;
    }

    @Override
    public Optional<RiskReason> evaluate(TransactionContext context) {
        if (!isEnabled()) {
            return Optional.empty();
        }

        var blacklisted = context.getBlacklistedMerchants();
        if (blacklisted == null || blacklisted.isEmpty()) {
            return Optional.empty();
        }

        boolean isSuspicious = blacklisted.stream()
                .anyMatch(b -> b.getMerchantName().equalsIgnoreCase(context.getMerchant()) && b.isActive());

        if (isSuspicious) {
            return Optional.of(new RiskReason(
                    getName(),
                    "Merchant is blacklisted",
                    40
            ));
        }

        return Optional.empty();
    }

    @Override
    public String getName() {
        return "SUSPICIOUS_MERCHANT_RULE";
    }

    @Override
    public String getDescription() {
        return "Flags transactions involving blacklisted merchants";
    }

    @Override
    public boolean isEnabled() {
        return config.isSuspiciousMerchantEnabled();
    }
}
