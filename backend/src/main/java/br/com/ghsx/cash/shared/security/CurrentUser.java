package br.com.ghsx.cash.shared.security;

import java.util.UUID;

public record CurrentUser(UUID id, String email) {
}
