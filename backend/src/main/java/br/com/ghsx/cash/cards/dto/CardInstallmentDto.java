package br.com.ghsx.cash.cards.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public record CardInstallmentDto(int installmentNumber, BigDecimal amount, YearMonth referenceMonth) {
}
