package com.fde.txn;

import com.fde.txn.model.TransactionRecord;
import com.fde.txn.model.TransactionRequest;
import com.fde.txn.model.TransactionStatus;
import com.fde.txn.service.TransactionProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TransactionProcessorTest {
    private TransactionProcessor processor;

    @BeforeEach
    void setUp() { processor = new TransactionProcessor(); }

    private TransactionRequest tx(String req, String txn, String account, String amount, int sequence) {
        return new TransactionRequest(req, txn, account, new BigDecimal(amount), sequence);
    }

    @Test
    void processesValidTransactionAndUpdatesBalance() {
        List<TransactionRecord> result = processor.processBatch(List.of(tx("r1","t1","ACC-201","85",1)));
        assertEquals(TransactionStatus.PROCESSED, result.get(0).getStatus());
        assertEquals(new BigDecimal("85"), processor.report().get("balances") instanceof Map
                ? ((Map<String, BigDecimal>) processor.report().get("balances")).get("ACC-201") : null);
    }

    @Test
    void repeatedRequestAndTransactionIsDuplicate() {
        processor.processBatch(List.of(tx("r1","t1","ACC-201","85",1)));
        List<TransactionRecord> result = processor.processBatch(List.of(tx("r1","t1","ACC-201","85",1)));
        assertEquals(TransactionStatus.DUPLICATE, result.get(0).getStatus());
    }

    @Test
    void processesTransactionsInSequenceOrder() {
        List<TransactionRecord> result = processor.processBatch(List.of(
                tx("r2","t2","ACC-201","20",2), tx("r1","t1","ACC-201","10",1)));
        assertEquals(TransactionStatus.PROCESSED, result.get(0).getStatus());
        assertEquals(TransactionStatus.PROCESSED, result.get(1).getStatus());
        assertEquals(new BigDecimal("30"),
                ((Map<String, BigDecimal>) processor.report().get("balances")).get("ACC-201"));
    }

    @Test
    void rejectsOutOfOrderSequence() {
        processor.processBatch(List.of(tx("r2","t2","ACC-201","20",2)));
        List<TransactionRecord> result = processor.processBatch(List.of(tx("r1","t1","ACC-201","10",1)));
        assertEquals(TransactionStatus.FAILED, result.get(0).getStatus());
    }

    @Test
    void reportsProcessedDuplicateAndFailedCounts() {
        processor.processBatch(List.of(
                tx("r1","t1","ACC-201","85",1),
                tx("r1","t1","ACC-201","85",1),
                tx("r2","t2","ACC-201","10",1)));
        Map<String, Object> report = processor.report();
        assertEquals(1L, report.get("processed"));
        assertEquals(1L, report.get("duplicate"));
        assertEquals(1L, report.get("failed"));
    }
}
