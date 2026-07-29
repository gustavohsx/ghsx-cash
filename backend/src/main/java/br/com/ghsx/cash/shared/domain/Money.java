package br.com.ghsx.cash.shared.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Money(BigDecimal value) {
  public Money {
    if (value == null) {
      throw new IllegalArgumentException("Money value is required");
    }
    value = value.setScale(2, RoundingMode.HALF_UP);
  }

  public static Money of(BigDecimal value) {
    return new Money(value);
  }

  public static Money positive(BigDecimal value) {
    Money money = new Money(value);
    if (money.value.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Money value must be positive");
    }
    return money;
  }
}
