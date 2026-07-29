package br.com.ghsx.cash.projections.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CardPurchaseProjectionRequest(
    @NotNull UUID cardId,
    @NotNull UUID personId,
    UUID categoryId,
    @NotNull LocalDate purchaseDate,
    @NotNull @DecimalMin("0.01") BigDecimal totalAmount,
    @Min(1) int installments
) {
}
