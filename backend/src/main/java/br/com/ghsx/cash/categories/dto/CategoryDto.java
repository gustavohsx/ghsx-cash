package br.com.ghsx.cash.categories.dto;

import br.com.ghsx.cash.categories.CategoryType;
import java.util.UUID;

public record CategoryDto(UUID id, String name, CategoryType type, boolean active) {
}
