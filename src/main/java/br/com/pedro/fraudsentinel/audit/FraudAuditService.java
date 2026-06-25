package br.com.pedro.fraudsentinel.audit;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

import br.com.pedro.fraudsentinel.shared.ClockProvider;

@ApplicationScoped
public class FraudAuditService {

    private static final Logger LOG = Logger.getLogger(FraudAuditService.class);

    @Inject
    FraudAuditRepository repository;

    @Inject
    ClockProvider clockProvider;

    public void record(String transactionId, FraudAuditEventType eventType, String payload) {
        FraudAuditEvent event = new FraudAuditEvent();
        event.setTransactionId(transactionId);
        event.setEventType(eventType);
        event.setPayload(payload);
        event.setCreatedAt(clockProvider.now());

        String correlationId = MDC.get("correlationId") != null ? MDC.get("correlationId").toString() : "unknown";
        LOG.infof("AUDIT [%s] [%s] %s - %s", correlationId, transactionId, eventType, payload);

        repository.persist(event);
    }

    public List<FraudAuditEvent> findByTransactionId(String transactionId) {
        return repository.findByTransactionId(transactionId);
    }
}
