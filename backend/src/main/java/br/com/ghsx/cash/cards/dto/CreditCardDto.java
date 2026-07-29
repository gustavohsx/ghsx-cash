package br.com.ghsx.cash.cards.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CreditCardDto(
    UUID id,
    UUID personId,
    String name,
    BigDecimal limitAmount,
    int closingDay,
    int dueDay,
    boolean active
) {
}
