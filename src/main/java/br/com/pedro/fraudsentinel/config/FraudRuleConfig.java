package br.com.pedro.fraudsentinel.config;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FraudRuleConfig {

    private boolean highAmountEnabled = true;
    private boolean velocityEnabled = true;
    private boolean unknownDeviceEnabled = true;
    private boolean suspiciousMerchantEnabled = true;
    private boolean foreignCountryEnabled = true;
    private boolean nightTransactionEnabled = true;
    private boolean highRiskCustomerEnabled = true;

    public boolean isHighAmountEnabled() {
        return highAmountEnabled;
    }

    public boolean isVelocityEnabled() {
        return velocityEnabled;
    }

    public boolean isUnknownDeviceEnabled() {
        return unknownDeviceEnabled;
    }

    public boolean isSuspiciousMerchantEnabled() {
        return suspiciousMerchantEnabled;
    }

    public boolean isForeignCountryEnabled() {
        return foreignCountryEnabled;
    }

    public boolean isNightTransactionEnabled() {
        return nightTransactionEnabled;
    }

    public boolean isHighRiskCustomerEnabled() {
        return highRiskCustomerEnabled;
    }
}
