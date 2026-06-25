package br.com.pedro.fraudsentinel.fraud;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.com.pedro.fraudsentinel.customer.CustomerProfile;
import br.com.pedro.fraudsentinel.device.KnownDevice;
import br.com.pedro.fraudsentinel.merchant.MerchantBlacklist;

public class TransactionContext {

    private String transactionId;
    private String accountId;
    private String customerId;
    private BigDecimal amount;
    private String merchant;
    private String country;
    private String channel;
    private String transactionType;
    private String deviceId;
    private LocalDateTime occurredAt;
    private LocalDateTime currentTime;

    private CustomerProfile customerProfile;
    private List<KnownDevice> knownDevices;
    private List<MerchantBlacklist> blacklistedMerchants;
    private long recentTransactionCount;

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMerchant() {
        return merchant;
    }

    public void setMerchant(String merchant) {
        this.merchant = merchant;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }

    public LocalDateTime getCurrentTime() {
        return currentTime;
    }

    public void setCurrentTime(LocalDateTime currentTime) {
        this.currentTime = currentTime;
    }

    public CustomerProfile getCustomerProfile() {
        return customerProfile;
    }

    public void setCustomerProfile(CustomerProfile customerProfile) {
        this.customerProfile = customerProfile;
    }

    public List<KnownDevice> getKnownDevices() {
        return knownDevices;
    }

    public void setKnownDevices(List<KnownDevice> knownDevices) {
        this.knownDevices = knownDevices;
    }

    public List<MerchantBlacklist> getBlacklistedMerchants() {
        return blacklistedMerchants;
    }

    public void setBlacklistedMerchants(List<MerchantBlacklist> blacklistedMerchants) {
        this.blacklistedMerchants = blacklistedMerchants;
    }

    public long getRecentTransactionCount() {
        return recentTransactionCount;
    }

    public void setRecentTransactionCount(long recentTransactionCount) {
        this.recentTransactionCount = recentTransactionCount;
    }
}
