package br.com.ghsx.cash.projections.dto;

import java.math.BigDecimal;
import java.util.List;

public record CardPurchaseProjectionResult(
    boolean recommended,
    BigDecimal availableLimitAfterPurchase,
    List<MonthlyImpactDto> months,
    List<String> reasons
) {
}
