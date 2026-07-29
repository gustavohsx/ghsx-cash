package br.com.ghsx.cash.auth.dto;

public record AuthResponse(String accessToken, String email, boolean twoFactorEnabled) {
}
