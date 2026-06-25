package br.com.pedro.fraudsentinel.fraud.rules;

import java.util.Optional;

import br.com.pedro.fraudsentinel.fraud.RiskReason;
import br.com.pedro.fraudsentinel.fraud.TransactionContext;

public interface FraudRule {
    Optional<RiskReason> evaluate(TransactionContext context);
    String getName();
    String getDescription();
    boolean isEnabled();
}
