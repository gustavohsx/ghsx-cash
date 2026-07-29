package br.com.ghsx.cash.transactions.dto;

import br.com.ghsx.cash.transactions.TransactionStatus;
import br.com.ghsx.cash.transactions.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateTransactionRequest(
    @NotNull UUID personId,
    @NotNull UUID accountId,
    UUID categoryId,
    @NotNull TransactionType type,
    @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
    @NotNull LocalDate date,
    @NotBlank @Size(max = 255) String description,
    @NotNull TransactionStatus status
) {
}
