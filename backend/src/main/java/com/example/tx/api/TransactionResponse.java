package com.example.tx.api;
import com.example.tx.domain.*;
import java.math.BigDecimal;
import java.time.Instant;
public record TransactionResponse(String requestId,String transactionId,String accountId,BigDecimal amount,Integer sequence,
 TransactionStatus status,int attempts,String lastError,Instant createdAt,Instant updatedAt,boolean duplicate) {
 public static TransactionResponse from(TransactionRequest t,boolean duplicate){return new TransactionResponse(t.getRequestId(),t.getTransactionId(),t.getAccountId(),t.getAmount(),t.getSequence(),t.getStatus(),t.getAttempts(),t.getLastError(),t.getCreatedAt(),t.getUpdatedAt(),duplicate);}
}