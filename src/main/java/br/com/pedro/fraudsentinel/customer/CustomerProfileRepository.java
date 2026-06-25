package br.com.pedro.fraudsentinel.customer;

import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CustomerProfileRepository implements PanacheRepository<CustomerProfile> {

    public Optional<CustomerProfile> findByCustomerId(String customerId) {
        return find("customerId", customerId).firstResultOptional();
    }
}
