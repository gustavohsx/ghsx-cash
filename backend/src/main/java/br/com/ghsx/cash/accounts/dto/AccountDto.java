package br.com.ghsx.cash.accounts.dto;

import br.com.ghsx.cash.accounts.AccountType;
import java.math.BigDecimal;
import java.util.UUID;

public record AccountDto(
    UUID id,
    UUID personId,
    String name,
    AccountType type,
    String institution,
    BigDecimal initialBalance,
    String currency,
    boolean active
) {
}
