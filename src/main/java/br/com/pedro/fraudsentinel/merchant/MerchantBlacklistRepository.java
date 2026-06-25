package br.com.pedro.fraudsentinel.merchant;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MerchantBlacklistRepository implements PanacheRepository<MerchantBlacklist> {

    public List<MerchantBlacklist> findAllActive() {
        return list("active", true);
    }
}
