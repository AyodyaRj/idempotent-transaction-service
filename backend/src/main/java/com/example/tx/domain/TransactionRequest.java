package com.example.tx.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="transaction_requests", uniqueConstraints=@UniqueConstraint(name="uk_account_sequence", columnNames={"account_id","sequence_no"}))
public class TransactionRequest {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="request_id",nullable=false,unique=true,length=100) private String requestId;
 @Column(name="transaction_id",nullable=false,length=100) private String transactionId;
 @Column(name="account_id",nullable=false,length=100) private String accountId;
 @Column(nullable=false,precision=19,scale=4) private BigDecimal amount;
 @Column(name="sequence_no",nullable=false) private Integer sequence;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private TransactionStatus status=TransactionStatus.PENDING;
 @Column(nullable=false) private int attempts=0;
 @Column(length=1000) private String lastError;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 private Instant updatedAt=Instant.now();
 protected TransactionRequest() {}
 public TransactionRequest(String requestId,String transactionId,String accountId,BigDecimal amount,Integer sequence) {
  this.requestId=requestId; this.transactionId=transactionId; this.accountId=accountId; this.amount=amount; this.sequence=sequence;
  this.status=TransactionStatus.PENDING; this.createdAt=Instant.now(); this.updatedAt=this.createdAt;
 }
 @PreUpdate void touch(){updatedAt=Instant.now();}
 public Long getId(){return id;} public String getRequestId(){return requestId;} public String getTransactionId(){return transactionId;}
 public String getAccountId(){return accountId;} public BigDecimal getAmount(){return amount;} public Integer getSequence(){return sequence;}
 public TransactionStatus getStatus(){return status;} public int getAttempts(){return attempts;} public String getLastError(){return lastError;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
 public void setStatus(TransactionStatus s){status=s;} public void incrementAttempts(){attempts++;} public void setLastError(String e){lastError=e;}
}