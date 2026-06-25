package br.com.pedro.fraudsentinel.transaction;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TransactionRepository implements PanacheRepository<TransactionEntity> {

    public Optional<TransactionEntity> findByTransactionId(String transactionId) {
        return find("transactionId", transactionId).firstResultOptional();
    }

    public List<TransactionEntity> findRecentByCustomer(String customerId, LocalDateTime since) {
        return find("customerId = ?1 and occurredAt >= ?2 order by occurredAt desc", customerId, since).list();
    }

    public long countRecentByCustomer(String customerId, LocalDateTime since) {
        return count("customerId = ?1 and occurredAt >= ?2", customerId, since);
    }
}
