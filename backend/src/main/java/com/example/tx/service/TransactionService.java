package com.example.tx.service;
import com.example.tx.api.*;
import com.example.tx.domain.*;
import com.example.tx.repository.TransactionRequestRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@Service
public class TransactionService {
 private final TransactionRequestRepository repo;
 public TransactionService(TransactionRequestRepository repo){this.repo=repo;}
 @Transactional public TransactionResponse submit(TransactionRequestDto d){
  var old=repo.findByRequestId(d.requestId()); if(old.isPresent()) return TransactionResponse.from(old.get(),true);
  if(repo.existsByAccountIdAndSequence(d.accountId(),d.sequence())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Sequence already exists for this account");
  try{return TransactionResponse.from(repo.saveAndFlush(new TransactionRequest(d.requestId(),d.transactionId(),d.accountId(),d.amount(),d.sequence())),false);}
  catch(DataIntegrityViolationException e){var dup=repo.findByRequestId(d.requestId());if(dup.isPresent())return TransactionResponse.from(dup.get(),true);throw new ResponseStatusException(HttpStatus.CONFLICT,"Duplicate account sequence",e);}
 }
 @Transactional(readOnly=true) public List<TransactionResponse> list(){return repo.findAllByOrderByCreatedAtDesc().stream().map(t->TransactionResponse.from(t,false)).toList();}
 @Transactional(readOnly=true) public TransactionResponse get(String id){return repo.findByRequestId(id).map(t->TransactionResponse.from(t,false)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Request not found"));}
 @Transactional public TransactionResponse retry(String id){var t=repo.findByRequestId(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Request not found"));if(t.getStatus()!=TransactionStatus.FAILED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Only FAILED requests can be retried");t.setStatus(TransactionStatus.PENDING);t.setLastError(null);return TransactionResponse.from(t,false);}
 @Transactional(readOnly=true) public Map<String,Long> metrics(){return Map.of("pending",repo.countByStatus(TransactionStatus.PENDING),"processing",repo.countByStatus(TransactionStatus.PROCESSING),"completed",repo.countByStatus(TransactionStatus.COMPLETED),"failed",repo.countByStatus(TransactionStatus.FAILED));}
}