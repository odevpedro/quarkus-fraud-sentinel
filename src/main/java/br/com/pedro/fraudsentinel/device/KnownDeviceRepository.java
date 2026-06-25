package br.com.pedro.fraudsentinel.device;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class KnownDeviceRepository implements PanacheRepository<KnownDevice> {

    public List<KnownDevice> findByCustomerId(String customerId) {
        return list("customerId", customerId);
    }
}
