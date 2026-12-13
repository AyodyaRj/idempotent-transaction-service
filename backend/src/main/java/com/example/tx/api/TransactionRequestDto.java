package com.example.tx.api;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record TransactionRequestDto(@NotBlank String requestId,@NotBlank String transactionId,@NotBlank String accountId,
 @NotNull @Positive BigDecimal amount,@NotNull @Positive Integer sequence) {}