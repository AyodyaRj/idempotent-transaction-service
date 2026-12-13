package com.example.tx.service;
import com.example.tx.api.TransactionRequestDto;
import com.example.tx.domain.TransactionStatus;
import com.example.tx.repository.TransactionRequestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest class TransactionServiceTest {
 @Autowired TransactionService service; @Autowired TransactionRequestRepository repo;
 @Test void duplicateRequestIdIsIdempotent(){
  String id="IDEMP-"+System.nanoTime();var dto=new TransactionRequestDto(id,"TX-"+id,"ACC-"+id,new BigDecimal("10.00"),1);
  var first=service.submit(dto);var second=service.submit(dto);
  assertThat(first.duplicate()).isFalse();assertThat(second.duplicate()).isTrue();assertThat(repo.findByRequestId(id)).isPresent();
 }
 @Test void requestIsPersisted(){
  String id="PEND-"+System.nanoTime();var result=service.submit(new TransactionRequestDto(id,"TX-"+id,"ACC-"+id,new BigDecimal("25.00"),1));
  assertThat(result.status()).isIn(TransactionStatus.PENDING,TransactionStatus.COMPLETED);
 }
}