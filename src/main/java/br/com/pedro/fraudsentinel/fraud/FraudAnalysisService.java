package br.com.pedro.fraudsentinel.fraud;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

import br.com.pedro.fraudsentinel.audit.FraudAuditEventType;
import br.com.pedro.fraudsentinel.audit.FraudAuditService;
import br.com.pedro.fraudsentinel.config.FraudRuleConfig;
import br.com.pedro.fraudsentinel.customer.CustomerProfile;
import br.com.pedro.fraudsentinel.customer.CustomerProfileService;
import br.com.pedro.fraudsentinel.device.DeviceService;
import br.com.pedro.fraudsentinel.device.KnownDevice;
import br.com.pedro.fraudsentinel.event.FraudDecisionEvent;
import br.com.pedro.fraudsentinel.event.FraudEventProducer;
import br.com.pedro.fraudsentinel.fraud.rules.FraudRule;
import br.com.pedro.fraudsentinel.merchant.MerchantBlacklistService;
import br.com.pedro.fraudsentinel.shared.ClockProvider;
import br.com.pedro.fraudsentinel.transaction.TransactionRepository;

@ApplicationScoped
public class FraudAnalysisService {

    private static final Logger LOG = Logger.getLogger(FraudAnalysisService.class);

    @Inject
    CustomerProfileService customerProfileService;

    @Inject
    DeviceService deviceService;

    @Inject
    MerchantBlacklistService merchantBlacklistService;

    @Inject
    TransactionRepository transactionRepository;

    @Inject
    FraudAuditService auditService;

    @Inject
    FraudEventProducer eventProducer;

    @Inject
    RiskScoreCalculator scoreCalculator;

    @Inject
    ClockProvider clockProvider;

    @Inject
    FraudRuleConfig ruleConfig;

    @Any
    @Inject
    Instance<FraudRule> fraudRules;

    public FraudAnalysisResult analyze(TransactionContext context) {
        String correlationId = MDC.get("correlationId") != null ? MDC.get("correlationId").toString() : "unknown";

        LOG.infof("Starting fraud analysis for transaction [%s] customer [%s] correlationId [%s]",
                context.getTransactionId(), context.getCustomerId(), correlationId);

        auditService.record(context.getTransactionId(), FraudAuditEventType.TRANSACTION_RECEIVED,
                String.format("Transaction received: amount=%s, merchant=%s, country=%s, channel=%s, type=%s",
                        context.getAmount(), context.getMerchant(), context.getCountry(),
                        context.getChannel(), context.getTransactionType()));

        CustomerProfile profile = loadCustomerProfile(context);
        context.setCustomerProfile(profile);

        loadRecentTransactions(context);
        loadKnownDevices(context);
        loadBlacklistedMerchants(context);

        List<RiskReason> reasons = executeRules(context);

        int totalScore = reasons.stream().mapToInt(RiskReason::getScoreAdded).sum();
        int finalScore = scoreCalculator.calculate(totalScore);
        FraudDecision decision = scoreCalculator.decide(finalScore);

        auditService.record(context.getTransactionId(), FraudAuditEventType.RISK_SCORE_CALCULATED,
                String.format("Risk score calculated: %d (raw: %d)", finalScore, totalScore));

        auditService.record(context.getTransactionId(), FraudAuditEventType.DECISION_TAKEN,
                String.format("Decision taken: %s (score: %d)", decision, finalScore));

        var fraudEvent = new FraudDecisionEvent(
                context.getTransactionId(),
                context.getCustomerId(),
                decision.name(),
                finalScore,
                correlationId,
                context.getOccurredAt()
        );
        eventProducer.publish(fraudEvent);

        auditService.record(context.getTransactionId(), FraudAuditEventType.EVENT_PUBLISHED,
                String.format("Event published: transactionId=%s, decision=%s", context.getTransactionId(), decision));

        LOG.infof("Analysis complete [%s] decision=%s score=%d correlationId=%s",
                context.getTransactionId(), decision, finalScore, correlationId);

        return new FraudAnalysisResult(context.getTransactionId(), decision, finalScore, reasons);
    }

    private CustomerProfile loadCustomerProfile(TransactionContext context) {
        try {
            CustomerProfile profile = customerProfileService.findByCustomerId(context.getCustomerId()).orElse(null);
            auditService.record(context.getTransactionId(), FraudAuditEventType.CUSTOMER_PROFILE_LOADED,
                    profile != null
                            ? String.format("Profile loaded: riskLevel=%s, avgAmount=%s, country=%s",
                            profile.getRiskLevel(), profile.getAverageTransactionAmount(), profile.getUsualCountry())
                            : "Profile not found for customer: " + context.getCustomerId());
            return profile;
        } catch (Exception e) {
            LOG.error("Failed to load customer profile", e);
            auditService.record(context.getTransactionId(), FraudAuditEventType.ANALYSIS_FAILED,
                    "Failed to load customer profile: " + e.getMessage());
            return null;
        }
    }

    private void loadRecentTransactions(TransactionContext context) {
        try {
            LocalDateTime since = context.getOccurredAt().minusMinutes(10);
            long count = transactionRepository.countRecentByCustomer(context.getCustomerId(), since);
            context.setRecentTransactionCount(count);
            auditService.record(context.getTransactionId(), FraudAuditEventType.RECENT_TRANSACTIONS_CHECKED,
                    String.format("Recent transactions (last 10 min): %d", count));
        } catch (Exception e) {
            LOG.error("Failed to check recent transactions", e);
        }
    }

    private void loadKnownDevices(TransactionContext context) {
        try {
            List<KnownDevice> devices = deviceService.findByCustomerId(context.getCustomerId());
            context.setKnownDevices(devices);
        } catch (Exception e) {
            LOG.error("Failed to load known devices", e);
        }
    }

    private void loadBlacklistedMerchants(TransactionContext context) {
        try {
            var merchants = merchantBlacklistService.findAllActive();
            context.setBlacklistedMerchants(merchants);
        } catch (Exception e) {
            LOG.error("Failed to load blacklisted merchants", e);
        }
    }

    private List<RiskReason> executeRules(TransactionContext context) {
        List<RiskReason> reasons = new ArrayList<>();

        for (FraudRule rule : fraudRules) {
            try {
                var result = rule.evaluate(context);
                result.ifPresent(reason -> {
                    reasons.add(reason);
                    auditService.record(context.getTransactionId(), FraudAuditEventType.FRAUD_RULE_EXECUTED,
                            String.format("Rule [%s] triggered: %s (+%d points)",
                                    reason.getRuleName(), reason.getDescription(), reason.getScoreAdded()));
                });
            } catch (Exception e) {
                LOG.errorf("Error executing rule [%s]: %s", rule.getName(), e.getMessage());
            }
        }

        return reasons;
    }
}
