package br.com.ghsx.cash.categories.dto;

import br.com.ghsx.cash.categories.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
    @NotBlank @Size(max = 120) String name,
    @NotNull CategoryType type
) {
}
