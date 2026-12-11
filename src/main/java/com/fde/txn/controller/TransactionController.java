package com.fde.txn.controller;

import com.fde.txn.model.TransactionRecord;
import com.fde.txn.model.TransactionRequest;
import com.fde.txn.service.TransactionProcessor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class TransactionController {
    private final TransactionProcessor processor;
    public TransactionController(TransactionProcessor processor) { this.processor = processor; }

    @PostMapping("/transactions/batch")
    public ResponseEntity<List<TransactionRecord>> processBatch(
            @Valid @RequestBody List<@Valid TransactionRequest> requests) {
        return ResponseEntity.ok(processor.processBatch(requests));
    }

    @GetMapping("/report")
    public Map<String, Object> report() { return processor.report(); }

    @GetMapping("/transactions")
    public List<TransactionRecord> history() { return processor.getHistory(); }
}
