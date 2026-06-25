package br.com.pedro.fraudsentinel.shared;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@ApplicationScoped
public class ClockProvider {

    private final Clock clock;

    public ClockProvider() {
        this.clock = Clock.systemUTC();
    }

    public ClockProvider(Clock clock) {
        this.clock = clock;
    }

    public LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    public String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
}
