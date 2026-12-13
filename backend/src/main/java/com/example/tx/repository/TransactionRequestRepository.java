package com.example.tx.repository;
import com.example.tx.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface TransactionRequestRepository extends JpaRepository<TransactionRequest,Long> {
 Optional<TransactionRequest> findByRequestId(String requestId);
 boolean existsByAccountIdAndSequence(String accountId,Integer sequence);
 List<TransactionRequest> findAllByOrderByCreatedAtDesc();
 List<TransactionRequest> findByStatusOrderByCreatedAtAsc(TransactionStatus status);
 boolean existsByAccountIdAndSequenceLessThanAndStatusIn(String accountId,Integer sequence,List<TransactionStatus> statuses);
 long countByStatus(TransactionStatus status);
}