package br.com.ghsx.cash.cards.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateCreditCardRequest(
    @NotNull UUID personId,
    @NotBlank @Size(max = 120) String name,
    @NotNull @DecimalMin("0.01") BigDecimal limitAmount,
    @Min(1) @Max(31) int closingDay,
    @Min(1) @Max(31) int dueDay
) {
}
