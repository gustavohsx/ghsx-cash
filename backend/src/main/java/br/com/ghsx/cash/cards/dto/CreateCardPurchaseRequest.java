package br.com.ghsx.cash.cards.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateCardPurchaseRequest(
    @NotNull UUID personId,
    UUID categoryId,
    @NotBlank @Size(max = 255) String description,
    @NotNull LocalDate purchaseDate,
    @NotNull @DecimalMin("0.01") BigDecimal totalAmount,
    @Min(1) int installments
) {
}
