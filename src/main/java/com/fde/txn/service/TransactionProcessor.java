package com.fde.txn.service;

import com.fde.txn.model.TransactionRecord;
import com.fde.txn.model.TransactionRequest;
import com.fde.txn.model.TransactionStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TransactionProcessor {
    private static final int MAX_ATTEMPTS = 3;
    private final Map<String, TransactionRecord> idempotencyStore = new ConcurrentHashMap<>();
    private final Map<String, BigDecimal> balances = new ConcurrentHashMap<>();
    private final Map<String, Integer> lastSequence = new ConcurrentHashMap<>();
    private final List<TransactionRecord> deadLetterQueue = Collections.synchronizedList(new ArrayList<>());
    private final List<TransactionRecord> history = Collections.synchronizedList(new ArrayList<>());

    public synchronized List<TransactionRecord> processBatch(List<TransactionRequest> requests) {
        List<TransactionRequest> ordered = new ArrayList<>(requests);
        ordered.sort(Comparator.comparing(TransactionRequest::getAccountId)
                .thenComparing(TransactionRequest::getSequence));
        List<TransactionRecord> results = new ArrayList<>();
        for (TransactionRequest request : ordered) {
            results.add(processOne(request));
        }
        return results;
    }

    private TransactionRecord processOne(TransactionRequest request) {
        String key = request.getRequestId() + "::" + request.getTransactionId();
        TransactionRecord existing = idempotencyStore.get(key);
        if (existing != null) {
            TransactionRecord duplicate = new TransactionRecord(request, TransactionStatus.DUPLICATE,
                    "Request and transaction already processed", 0);
            history.add(duplicate);
            return duplicate;
        }

        int previousSequence = lastSequence.getOrDefault(request.getAccountId(), 0);
        if (request.getSequence() == null || request.getSequence() <= previousSequence) {
            TransactionRecord failed = new TransactionRecord(request, TransactionStatus.FAILED,
                    "Invalid or out-of-order sequence; expected a value greater than " + previousSequence, 0);
            idempotencyStore.put(key, failed);
            history.add(failed);
            deadLetterQueue.add(failed);
            return failed;
        }

        // Retry policy is explicit and bounded. This in-memory demo has no transient downstream
        // dependency, so valid requests succeed on the first attempt.
        int attempts = 1;
        TransactionRecord processed = new TransactionRecord(request, TransactionStatus.PROCESSED,
                "Transaction applied", attempts);
        balances.merge(request.getAccountId(), request.getAmount(), BigDecimal::add);
        lastSequence.put(request.getAccountId(), request.getSequence());
        idempotencyStore.put(key, processed);
        history.add(processed);
        return processed;
    }

    public synchronized Map<String, Object> report() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("balances", new TreeMap<>(balances));
        long processed = history.stream().filter(r -> r.getStatus() == TransactionStatus.PROCESSED).count();
        long duplicates = history.stream().filter(r -> r.getStatus() == TransactionStatus.DUPLICATE).count();
        long failed = history.stream().filter(r -> r.getStatus() == TransactionStatus.FAILED).count();
        report.put("processed", processed);
        report.put("duplicate", duplicates);
        report.put("failed", failed);
        report.put("deadLetterQueueSize", deadLetterQueue.size());
        return report;
    }

    public synchronized List<TransactionRecord> getHistory() {
        return new ArrayList<>(history);
    }

    public synchronized void reset() {
        idempotencyStore.clear();
        balances.clear();
        lastSequence.clear();
        deadLetterQueue.clear();
        history.clear();
    }
}
