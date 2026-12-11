package com.fde.txn.model;

import java.math.BigDecimal;

public class TransactionRecord {
    private final String requestId;
    private final String transactionId;
    private final String accountId;
    private final BigDecimal amount;
    private final int sequence;
    private final TransactionStatus status;
    private final String message;
    private final int attempts;

    public TransactionRecord(TransactionRequest request, TransactionStatus status,
                             String message, int attempts) {
        this.requestId = request.getRequestId();
        this.transactionId = request.getTransactionId();
        this.accountId = request.getAccountId();
        this.amount = request.getAmount();
        this.sequence = request.getSequence();
        this.status = status;
        this.message = message;
        this.attempts = attempts;
    }
    public String getRequestId() { return requestId; }
    public String getTransactionId() { return transactionId; }
    public String getAccountId() { return accountId; }
    public BigDecimal getAmount() { return amount; }
    public int getSequence() { return sequence; }
    public TransactionStatus getStatus() { return status; }
    public String getMessage() { return message; }
    public int getAttempts() { return attempts; }
}
