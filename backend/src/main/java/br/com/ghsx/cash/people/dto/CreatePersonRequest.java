package br.com.ghsx.cash.people.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePersonRequest(
    @NotBlank @Size(max = 120) String name,
    @Size(max = 80) String relation
) {
}
