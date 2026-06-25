package br.com.pedro.fraudsentinel.fraud.rules;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import br.com.pedro.fraudsentinel.config.FraudRuleConfig;
import br.com.pedro.fraudsentinel.fraud.RiskReason;
import br.com.pedro.fraudsentinel.fraud.TransactionContext;

@ApplicationScoped
public class ForeignCountryRule implements FraudRule {

    private final FraudRuleConfig config;

    public ForeignCountryRule(FraudRuleConfig config) {
        this.config = config;
    }

    @Override
    public Optional<RiskReason> evaluate(TransactionContext context) {
        if (!isEnabled()) {
            return Optional.empty();
        }

        var profile = context.getCustomerProfile();
        if (profile == null || profile.getUsualCountry() == null) {
            return Optional.empty();
        }

        if (!profile.getUsualCountry().equalsIgnoreCase(context.getCountry())) {
            return Optional.of(new RiskReason(
                    getName(),
                    "Transaction country differs from customer's usual country",
                    35
            ));
        }

        return Optional.empty();
    }

    @Override
    public String getName() {
        return "FOREIGN_COUNTRY_RULE";
    }

    @Override
    public String getDescription() {
        return "Flags transactions from countries different from the customer's usual country";
    }

    @Override
    public boolean isEnabled() {
        return config.isForeignCountryEnabled();
    }
}
