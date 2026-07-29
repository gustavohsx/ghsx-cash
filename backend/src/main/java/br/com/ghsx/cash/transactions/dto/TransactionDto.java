package br.com.ghsx.cash.transactions.dto;

import br.com.ghsx.cash.transactions.TransactionStatus;
import br.com.ghsx.cash.transactions.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionDto(
    UUID id,
    UUID personId,
    UUID accountId,
    UUID categoryId,
    UUID transferGroupId,
    TransactionType type,
    TransactionStatus status,
    BigDecimal amount,
    LocalDate date,
    String description
) {
}
