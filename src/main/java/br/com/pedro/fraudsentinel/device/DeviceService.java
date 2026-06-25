package br.com.pedro.fraudsentinel.device;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class DeviceService {

    @Inject
    KnownDeviceRepository repository;

    public List<KnownDevice> findByCustomerId(String customerId) {
        return repository.findByCustomerId(customerId);
    }
}
