package br.com.pedro.fraudsentinel.merchant;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class MerchantBlacklistService {

    @Inject
    MerchantBlacklistRepository repository;

    public List<MerchantBlacklist> findAllActive() {
        return repository.findAllActive();
    }
}
