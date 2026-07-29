package br.com.ghsx.cash.people.dto;

import java.util.UUID;

public record PersonDto(UUID id, String name, String relation, boolean active) {
}
