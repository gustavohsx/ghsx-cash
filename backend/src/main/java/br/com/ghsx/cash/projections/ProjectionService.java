package br.com.ghsx.cash.projections;

import br.com.ghsx.cash.cards.CardService;
import br.com.ghsx.cash.cards.CreditCard;
import br.com.ghsx.cash.projections.dto.CardPurchaseProjectionRequest;
import br.com.ghsx.cash.projections.dto.CardPurchaseProjectionResult;
import br.com.ghsx.cash.projections.dto.MonthlyImpactDto;
import br.com.ghsx.cash.shared.domain.Money;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectionService {
  private final CardService cardService;

  public ProjectionService(CardService cardService) {
    this.cardService = cardService;
  }

  @Transactional(readOnly = true)
  public CardPurchaseProjectionResult projectCardPurchase(UUID userId, CardPurchaseProjectionRequest request) {
    CreditCard card = cardService.getOwned(userId, request.cardId());
    BigDecimal total = Money.positive(request.totalAmount()).value();
    BigDecimal installmentAmount = cardService.installmentAmount(total, request.installments());
    YearMonth firstMonth = cardService.firstStatementMonth(request.purchaseDate(), card.getClosingDay());
    List<MonthlyImpactDto> months = new ArrayList<>();
    for (int index = 0; index < request.installments(); index++) {
      months.add(new MonthlyImpactDto(firstMonth.plusMonths(index), installmentAmount));
    }

    BigDecimal availableLimit = card.getLimitAmount().subtract(cardService.usedOpenLimit(userId)).subtract(total);
    List<String> reasons = new ArrayList<>();
    if (availableLimit.signum() < 0) {
      reasons.add("Available card limit would become negative");
    }

    return new CardPurchaseProjectionResult(reasons.isEmpty(), availableLimit, months, reasons);
  }
}
