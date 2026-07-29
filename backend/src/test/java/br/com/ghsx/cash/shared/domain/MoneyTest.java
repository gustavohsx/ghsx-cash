package br.com.ghsx.cash.shared.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyTest {
  @Test
  void normalizesScaleToTwoDecimals() {
    Money money = Money.of(new BigDecimal("10.5"));

    assertThat(money.value()).isEqualByComparingTo("10.50");
    assertThat(money.value().scale()).isEqualTo(2);
  }

  @Test
  void rejectsNegativeWhenRequested() {
    assertThatThrownBy(() -> Money.positive(new BigDecimal("-1.00")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Money value must be positive");
  }
}
