package com.fde.txn.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class TransactionRequest {
    @NotBlank private String requestId;
    @NotBlank private String transactionId;
    @NotBlank private String accountId;
    @NotNull @Positive private BigDecimal amount;
    @NotNull private Integer sequence;

    public TransactionRequest() {}
    public TransactionRequest(String requestId, String transactionId, String accountId,
                              BigDecimal amount, Integer sequence) {
        this.requestId = requestId;
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.amount = amount;
        this.sequence = sequence;
    }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Integer getSequence() { return sequence; }
    public void setSequence(Integer sequence) { this.sequence = sequence; }
}
