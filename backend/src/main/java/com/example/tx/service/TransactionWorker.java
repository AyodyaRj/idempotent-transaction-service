package com.example.tx.service;
import com.example.tx.domain.*;
import com.example.tx.repository.TransactionRequestRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Component
public class TransactionWorker {
 private final TransactionRequestRepository repo;
 @Value("${app.worker.enabled:true}") private boolean enabled;
 @Value("${app.worker.max-attempts:3}") private int maxAttempts;
 public TransactionWorker(TransactionRequestRepository repo){this.repo=repo;}
 @Scheduled(fixedDelayString="${app.worker.fixed-delay-ms:1500}") public void poll(){
  if(!enabled)return;
  for(var r:repo.findByStatusOrderByCreatedAtAsc(TransactionStatus.PENDING)){if(processOne(r.getId()))break;}
 }
 @Transactional public boolean processOne(Long id){
  var opt=repo.findById(id);if(opt.isEmpty())return false;var r=opt.get();
  if(r.getStatus()!=TransactionStatus.PENDING)return false;
  boolean earlier=repo.existsByAccountIdAndSequenceLessThanAndStatusIn(r.getAccountId(),r.getSequence(),List.of(TransactionStatus.PENDING,TransactionStatus.PROCESSING));
  if(earlier)return false;
  r.setStatus(TransactionStatus.PROCESSING);r.incrementAttempts();
  try{if(r.getAmount().signum()<=0)throw new IllegalStateException("Amount must be positive");r.setStatus(TransactionStatus.COMPLETED);r.setLastError(null);}
  catch(RuntimeException ex){r.setLastError(ex.getMessage());r.setStatus(r.getAttempts()>=maxAttempts?TransactionStatus.FAILED:TransactionStatus.PENDING);}
  repo.save(r);
  return true;
 }
}