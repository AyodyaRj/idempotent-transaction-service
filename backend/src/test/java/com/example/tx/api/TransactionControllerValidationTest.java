package com.example.tx.api;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest @AutoConfigureMockMvc class TransactionControllerValidationTest {
 @Autowired MockMvc mvc;
 @Test void rejectsBlankRequestId() throws Exception {
  mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON).content("{\"requestId\":\" \",\"transactionId\":\"TX-1\",\"accountId\":\"ACC-1\",\"amount\":10,\"sequence\":1}")).andExpect(status().isBadRequest());
 }
 @Test void rejectsZeroAmount() throws Exception {
  mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON).content("{\"requestId\":\"REQ-Z\",\"transactionId\":\"TX-Z\",\"accountId\":\"ACC-Z\",\"amount\":0,\"sequence\":1}")).andExpect(status().isBadRequest());
 }
}