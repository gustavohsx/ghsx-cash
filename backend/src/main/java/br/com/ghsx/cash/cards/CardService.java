package br.com.ghsx.cash.cards;

import br.com.ghsx.cash.cards.dto.CardInstallmentDto;
import br.com.ghsx.cash.cards.dto.CardPurchaseDto;
import br.com.ghsx.cash.cards.dto.CreateCardPurchaseRequest;
import br.com.ghsx.cash.cards.dto.CreateCreditCardRequest;
import br.com.ghsx.cash.cards.dto.CreditCardDto;
import br.com.ghsx.cash.categories.Category;
import br.com.ghsx.cash.categories.CategoriesService;
import br.com.ghsx.cash.people.Person;
import br.com.ghsx.cash.people.PeopleService;
import br.com.ghsx.cash.shared.domain.Money;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CardService {
  private final CreditCardRepository cards;
  private final CardPurchaseRepository purchases;
  private final CardStatementRepository statements;
  private final CardInstallmentRepository installments;
  private final PeopleService peopleService;
  private final CategoriesService categoriesService;

  public CardService(CreditCardRepository cards, CardPurchaseRepository purchases,
      CardStatementRepository statements, CardInstallmentRepository installments,
      PeopleService peopleService, CategoriesService categoriesService) {
    this.cards = cards;
    this.purchases = purchases;
    this.statements = statements;
    this.installments = installments;
    this.peopleService = peopleService;
    this.categoriesService = categoriesService;
  }

  @Transactional
  public CreditCardDto create(UUID userId, CreateCreditCardRequest request) {
    Person person = peopleService.getOwned(userId, request.personId());
    CreditCard card = new CreditCard(
        userId,
        person,
        request.name().trim(),
        Money.positive(request.limitAmount()).value(),
        request.closingDay(),
        request.dueDay());
    return toDto(cards.save(card));
  }

  @Transactional(readOnly = true)
  public List<CreditCardDto> list(UUID userId) {
    return cards.findByUserIdOrderByName(userId).stream().map(this::toDto).toList();
  }

  @Transactional
  public CardPurchaseDto purchase(UUID userId, UUID cardId, CreateCardPurchaseRequest request) {
    CreditCard card = getOwned(userId, cardId);
    Person person = peopleService.getOwned(userId, request.personId());
    Category category = request.categoryId() == null ? null : categoriesService.getOwned(userId, request.categoryId());
    Money total = Money.positive(request.totalAmount());

    CardPurchase purchase = purchases.save(new CardPurchase(
        userId,
        person,
        card,
        category,
        request.description().trim(),
        request.purchaseDate(),
        total.value(),
        request.installments()));

    List<CardInstallmentDto> generated = generateInstallments(userId, card, purchase);
    return new CardPurchaseDto(
        purchase.getId(),
        card.getId(),
        person.getId(),
        purchase.getDescription(),
        purchase.getPurchaseDate(),
        purchase.getTotalAmount(),
        purchase.getInstallments(),
        generated);
  }

  @Transactional(readOnly = true)
  public CreditCard getOwned(UUID userId, UUID cardId) {
    return cards.findByIdAndUserId(cardId, userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Credit card not found"));
  }

  @Transactional(readOnly = true)
  public BigDecimal usedOpenLimit(UUID userId) {
    return installments.sumOpenInstallments(userId);
  }

  public YearMonth firstStatementMonth(LocalDate purchaseDate, int closingDay) {
    if (purchaseDate.getDayOfMonth() > closingDay) {
      return YearMonth.from(purchaseDate).plusMonths(1);
    }
    return YearMonth.from(purchaseDate);
  }

  public BigDecimal installmentAmount(BigDecimal totalAmount, int installmentCount) {
    return totalAmount.divide(BigDecimal.valueOf(installmentCount), 2, RoundingMode.HALF_UP);
  }

  private List<CardInstallmentDto> generateInstallments(UUID userId, CreditCard card, CardPurchase purchase) {
    YearMonth firstMonth = firstStatementMonth(purchase.getPurchaseDate(), card.getClosingDay());
    BigDecimal amount = installmentAmount(purchase.getTotalAmount(), purchase.getInstallments());
    List<CardInstallmentDto> result = new ArrayList<>();

    for (int number = 1; number <= purchase.getInstallments(); number++) {
      YearMonth reference = firstMonth.plusMonths(number - 1L);
      CardStatement statement = statementFor(userId, card, reference);
      CardInstallment installment = installments.save(new CardInstallment(userId, purchase, statement, number, amount));
      result.add(new CardInstallmentDto(
          installment.getInstallmentNumber(),
          installment.getAmount(),
          YearMonth.from(statement.getReferenceMonth())));
    }
    return result;
  }

  private CardStatement statementFor(UUID userId, CreditCard card, YearMonth reference) {
    LocalDate referenceDate = reference.atDay(1);
    return statements.findByCardIdAndReferenceMonth(card.getId(), referenceDate)
        .orElseGet(() -> statements.save(new CardStatement(
            userId,
            card,
            referenceDate,
            dueDate(reference, card.getDueDay()))));
  }

  private LocalDate dueDate(YearMonth reference, int dueDay) {
    return reference.atDay(Math.min(dueDay, reference.lengthOfMonth()));
  }

  private CreditCardDto toDto(CreditCard card) {
    return new CreditCardDto(
        card.getId(),
        card.getPerson().getId(),
        card.getName(),
        card.getLimitAmount(),
        card.getClosingDay(),
        card.getDueDay(),
        card.isActive());
  }
}
