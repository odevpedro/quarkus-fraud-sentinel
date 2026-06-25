package br.com.pedro.fraudsentinel.metrics;

import jakarta.enterprise.context.ApplicationScoped;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

@ApplicationScoped
public class FraudMetrics {

    private final Counter transactionsAnalyzed;
    private final Counter transactionsApproved;
    private final Counter transactionsBlocked;
    private final Counter transactionsManualReview;
    private final Timer analysisTimer;

    public FraudMetrics(MeterRegistry registry) {
        this.transactionsAnalyzed = Counter.builder("fraud.transactions.analyzed")
                .description("Total number of transactions analyzed")
                .register(registry);

        this.transactionsApproved = Counter.builder("fraud.transactions.approved")
                .description("Total number of approved transactions")
                .register(registry);

        this.transactionsBlocked = Counter.builder("fraud.transactions.blocked")
                .description("Total number of blocked transactions")
                .register(registry);

        this.transactionsManualReview = Counter.builder("fraud.transactions.manual_review")
                .description("Total number of transactions sent to manual review")
                .register(registry);

        this.analysisTimer = Timer.builder("fraud.analysis.time")
                .description("Time taken to analyze a transaction")
                .register(registry);
    }

    public void incrementAnalyzed() {
        transactionsAnalyzed.increment();
    }

    public void incrementApproved() {
        transactionsApproved.increment();
    }

    public void incrementBlocked() {
        transactionsBlocked.increment();
    }

    public void incrementManualReview() {
        transactionsManualReview.increment();
    }

    public Timer.Sample startTimer() {
        return Timer.start();
    }

    public void stopTimer(Timer.Sample sample) {
        sample.stop(analysisTimer);
    }
}
