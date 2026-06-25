package br.com.pedro.fraudsentinel.event;

import jakarta.enterprise.context.ApplicationScoped;

import org.jboss.logging.Logger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Fraud event producer.
 *
 * In phase 1, events are logged only. In phase 2, this will be replaced
 * with a SmallRye Reactive Messaging Kafka producer.
 *
 * Kafka topic: fraud.transaction.analyzed
 */
@ApplicationScoped
public class FraudEventProducer {

    private static final Logger LOG = Logger.getLogger(FraudEventProducer.class);

    private final ObjectMapper objectMapper;

    public FraudEventProducer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void publish(FraudDecisionEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            LOG.infof("EVENT PUBLISHED [topic: fraud.transaction.analyzed]: %s", json);
        } catch (JsonProcessingException e) {
            LOG.error("Failed to serialize fraud decision event", e);
        }
    }
}
