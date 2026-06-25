package br.com.pedro.fraudsentinel.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.enterprise.context.ApplicationScoped;

import br.com.pedro.fraudsentinel.fraud.FraudDecision;
import br.com.pedro.fraudsentinel.transaction.dto.AnalyzeTransactionRequest;

@ApplicationScoped
public class TransactionMapper {

    public TransactionEntity fromRequest(AnalyzeTransactionRequest request,
                                          String transactionId,
                                          FraudDecision decision,
                                          int riskScore,
                                          LocalDateTime createdAt) {
        TransactionEntity entity = new TransactionEntity();
        entity.setTransactionId(transactionId);
        entity.setAccountId(request.getAccountId());
        entity.setCustomerId(request.getCustomerId());
        entity.setAmount(request.getAmount());
        entity.setMerchant(request.getMerchant());
        entity.setCountry(request.getCountry());
        entity.setChannel(request.getChannel());
        entity.setTransactionType(request.getTransactionType());
        entity.setDeviceId(request.getDeviceId());
        entity.setOccurredAt(request.getOccurredAt());
        entity.setDecision(decision);
        entity.setRiskScore(riskScore);
        entity.setCreatedAt(createdAt);
        return entity;
    }
}
