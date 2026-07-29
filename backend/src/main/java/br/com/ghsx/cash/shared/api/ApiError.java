package br.com.ghsx.cash.shared.api;

import java.util.Map;

public record ApiError(String message, Map<String, String> fieldErrors) {
  public static ApiError message(String message) {
    return new ApiError(message, Map.of());
  }
}
