package br.com.pedro.fraudsentinel.customer;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.jboss.logging.Logger;

import br.com.pedro.fraudsentinel.shared.NotFoundException;

@ApplicationScoped
public class CustomerProfileService {

    private static final Logger LOG = Logger.getLogger(CustomerProfileService.class);

    @Inject
    CustomerProfileRepository repository;

    public Optional<CustomerProfile> findByCustomerId(String customerId) {
        return repository.findByCustomerId(customerId);
    }

    public CustomerProfile getByCustomerId(String customerId) {
        return repository.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Customer profile not found: " + customerId));
    }
}
