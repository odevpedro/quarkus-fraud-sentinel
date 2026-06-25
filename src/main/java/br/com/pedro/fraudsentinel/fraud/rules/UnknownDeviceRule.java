package br.com.pedro.fraudsentinel.fraud.rules;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import br.com.pedro.fraudsentinel.config.FraudRuleConfig;
import br.com.pedro.fraudsentinel.fraud.RiskReason;
import br.com.pedro.fraudsentinel.fraud.TransactionContext;

@ApplicationScoped
public class UnknownDeviceRule implements FraudRule {

    private final FraudRuleConfig config;

    public UnknownDeviceRule(FraudRuleConfig config) {
        this.config = config;
    }

    @Override
    public Optional<RiskReason> evaluate(TransactionContext context) {
        if (!isEnabled()) {
            return Optional.empty();
        }

        var knownDevices = context.getKnownDevices();

        if (knownDevices == null || knownDevices.isEmpty()) {
            return Optional.of(new RiskReason(
                    getName(),
                    "Device has not been used by this customer before",
                    20
            ));
        }

        boolean isTrusted = knownDevices.stream()
                .anyMatch(d -> d.getDeviceId().equals(context.getDeviceId()) && d.isTrusted());

        if (!isTrusted) {
            boolean isKnown = knownDevices.stream()
                    .anyMatch(d -> d.getDeviceId().equals(context.getDeviceId()));

            if (!isKnown) {
                return Optional.of(new RiskReason(
                        getName(),
                        "Device has not been used by this customer before",
                        20
                ));
            }

            return Optional.of(new RiskReason(
                    getName(),
                    "Device is known but not trusted",
                    10
            ));
        }

        return Optional.empty();
    }

    @Override
    public String getName() {
        return "UNKNOWN_DEVICE_RULE";
    }

    @Override
    public String getDescription() {
        return "Flags transactions using unrecognized or untrusted devices";
    }

    @Override
    public boolean isEnabled() {
        return config.isUnknownDeviceEnabled();
    }
}
