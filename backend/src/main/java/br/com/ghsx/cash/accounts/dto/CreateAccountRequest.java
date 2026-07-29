package br.com.ghsx.cash.accounts.dto;

import br.com.ghsx.cash.accounts.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateAccountRequest(
    @NotNull UUID personId,
    @NotBlank @Size(max = 120) String name,
    @NotNull AccountType type,
    @Size(max = 120) String institution,
    @NotNull @DecimalMin(value = "0.00") BigDecimal initialBalance
) {
}
