package br.com.pedro.fraudsentinel.transaction;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.jboss.logging.Logger;

import br.com.pedro.fraudsentinel.audit.FraudAuditEvent;
import br.com.pedro.fraudsentinel.audit.FraudAuditService;
import br.com.pedro.fraudsentinel.fraud.FraudAnalysisResult;
import br.com.pedro.fraudsentinel.fraud.FraudAnalysisService;
import br.com.pedro.fraudsentinel.fraud.TransactionContext;
import br.com.pedro.fraudsentinel.metrics.FraudMetrics;
import br.com.pedro.fraudsentinel.shared.ClockProvider;
import br.com.pedro.fraudsentinel.shared.NotFoundException;
import br.com.pedro.fraudsentinel.transaction.dto.AnalyzeTransactionRequest;
import br.com.pedro.fraudsentinel.transaction.dto.AnalyzeTransactionResponse;
import br.com.pedro.fraudsentinel.transaction.dto.FraudReasonResponse;

import io.micrometer.core.instrument.Timer;

@ApplicationScoped
public class TransactionService {

    private static final Logger LOG = Logger.getLogger(TransactionService.class);

    @Inject
    TransactionRepository repository;

    @Inject
    FraudAnalysisService fraudAnalysisService;

    @Inject
    FraudAuditService auditService;

    @Inject
    ClockProvider clockProvider;

    @Inject
    FraudMetrics fraudMetrics;

    @Transactional
    public AnalyzeTransactionResponse analyze(AnalyzeTransactionRequest request) {
        Timer.Sample timer = fraudMetrics.startTimer();
        String transactionId = generateTransactionId();
        LocalDateTime now = clockProvider.now();

        TransactionContext context = buildContext(transactionId, request, now);

        FraudAnalysisResult result = fraudAnalysisService.analyze(context);

        TransactionEntity entity = new TransactionEntity();
        entity.setTransactionId(transactionId);
        entity.setAccountId(request.getAccountId());
        entity.setCustomerId(request.getCustomerId());
        entity.setAmount(request.getAmount());
        entity.setMerchant(request.getMerchant());
        entity.setCountry(request.getCountry());
        entity.setChannel(request.getChannel());
        entity.setTransactionType(request.getTransactionType());
        entity.setDeviceId(request.getDeviceId());
        entity.setOccurredAt(request.getOccurredAt());
        entity.setDecision(result.getDecision());
        entity.setRiskScore(result.getRiskScore());
        entity.setCreatedAt(now);
        repository.persist(entity);

        fraudMetrics.incrementAnalyzed();
        switch (result.getDecision()) {
            case APPROVED -> fraudMetrics.incrementApproved();
            case BLOCKED -> fraudMetrics.incrementBlocked();
            case MANUAL_REVIEW -> fraudMetrics.incrementManualReview();
        }

        List<FraudReasonResponse> reasons = result.getReasons().stream()
                .map(r -> new FraudReasonResponse(r.getRuleName(), r.getDescription(), r.getScoreAdded()))
                .collect(Collectors.toList());

        fraudMetrics.stopTimer(timer);
        return new AnalyzeTransactionResponse(transactionId, result.getDecision().name(), result.getRiskScore(), reasons);
    }

    public TransactionEntity findByTransactionId(String transactionId) {
        return repository.findByTransactionId(transactionId)
                .orElseThrow(() -> new NotFoundException("Transaction not found: " + transactionId));
    }

    public AnalyzeTransactionResponse findDecisionByTransactionId(String transactionId) {
        TransactionEntity entity = findByTransactionId(transactionId);
        return new AnalyzeTransactionResponse(
                entity.getTransactionId(),
                entity.getDecision().name(),
                entity.getRiskScore(),
                List.of()
        );
    }

    public List<FraudAuditEvent> findAuditByTransactionId(String transactionId) {
        findByTransactionId(transactionId);
        return auditService.findByTransactionId(transactionId);
    }

    private TransactionContext buildContext(String transactionId, AnalyzeTransactionRequest request, LocalDateTime now) {
        TransactionContext context = new TransactionContext();
        context.setTransactionId(transactionId);
        context.setAccountId(request.getAccountId());
        context.setCustomerId(request.getCustomerId());
        context.setAmount(request.getAmount());
        context.setMerchant(request.getMerchant());
        context.setCountry(request.getCountry());
        context.setChannel(request.getChannel());
        context.setTransactionType(request.getTransactionType());
        context.setDeviceId(request.getDeviceId());
        context.setOccurredAt(request.getOccurredAt());
        context.setCurrentTime(now);
        return context;
    }

    private String generateTransactionId() {
        return "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
