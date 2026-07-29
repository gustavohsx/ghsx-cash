package br.com.ghsx.cash.cards.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CardPurchaseDto(
    UUID id,
    UUID cardId,
    UUID personId,
    String description,
    LocalDate purchaseDate,
    BigDecimal totalAmount,
    int installmentsCount,
    List<CardInstallmentDto> installments
) {
}
