package br.com.pedro.fraudsentinel.audit;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FraudAuditRepository implements PanacheRepository<FraudAuditEvent> {

    public List<FraudAuditEvent> findByTransactionId(String transactionId) {
        return find("transactionId = ?1 order by createdAt", transactionId).list();
    }
}
