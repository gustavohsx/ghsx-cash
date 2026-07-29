package br.com.ghsx.cash.projections.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlyImpactDto(YearMonth month, BigDecimal installmentAmount) {
}
