package com.example.tx.api;
import com.example.tx.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/transactions") @CrossOrigin(origins="http://localhost:4200")
public class TransactionController {
 private final TransactionService service;
 public TransactionController(TransactionService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.ACCEPTED) public TransactionResponse submit(@Valid @RequestBody TransactionRequestDto d){return service.submit(d);}
 @GetMapping public List<TransactionResponse> list(){return service.list();}
 @GetMapping("/{requestId}") public TransactionResponse get(@PathVariable String requestId){return service.get(requestId);}
 @PostMapping("/{requestId}/retry") public TransactionResponse retry(@PathVariable String requestId){return service.retry(requestId);}
 @GetMapping("/metrics") public Map<String,Long> metrics(){return service.metrics();}
}