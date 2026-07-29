package br.com.ghsx.cash.cards;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.ghsx.cash.auth.AuthService;
import br.com.ghsx.cash.auth.UserRepository;
import br.com.ghsx.cash.auth.dto.RegisterRequest;
import br.com.ghsx.cash.cards.dto.CardPurchaseDto;
import br.com.ghsx.cash.cards.dto.CreateCardPurchaseRequest;
import br.com.ghsx.cash.cards.dto.CreateCreditCardRequest;
import br.com.ghsx.cash.cards.dto.CreditCardDto;
import br.com.ghsx.cash.categories.CategoriesService;
import br.com.ghsx.cash.categories.CategoryType;
import br.com.ghsx.cash.categories.dto.CategoryDto;
import br.com.ghsx.cash.categories.dto.CreateCategoryRequest;
import br.com.ghsx.cash.people.PeopleService;
import br.com.ghsx.cash.people.dto.CreatePersonRequest;
import br.com.ghsx.cash.people.dto.PersonDto;
import br.com.ghsx.cash.projections.ProjectionService;
import br.com.ghsx.cash.projections.dto.CardPurchaseProjectionRequest;
import br.com.ghsx.cash.projections.dto.CardPurchaseProjectionResult;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class CardServiceTest {
  @Autowired private AuthService authService;
  @Autowired private UserRepository users;
  @Autowired private PeopleService peopleService;
  @Autowired private CategoriesService categoriesService;
  @Autowired private CardService cardService;
  @Autowired private ProjectionService projectionService;

  @Test
  void allocatesPurchaseAfterClosingToNextStatement() {
    Fixture fixture = fixture();

    CardPurchaseDto purchase = cardService.purchase(fixture.userId, fixture.card.id(),
        new CreateCardPurchaseRequest(
            fixture.person.id(),
            fixture.category.id(),
            "Notebook",
            LocalDate.of(2026, 7, 11),
            new BigDecimal("3000.00"),
            3));

    assertThat(purchase.installments()).extracting(i -> i.referenceMonth())
        .containsExactly(YearMonth.of(2026, 8), YearMonth.of(2026, 9), YearMonth.of(2026, 10));
  }

  @Test
  void projectionRejectsPurchaseWhenLimitWouldBeNegative() {
    Fixture fixture = fixture();

    CardPurchaseProjectionResult result = projectionService.projectCardPurchase(fixture.userId,
        new CardPurchaseProjectionRequest(
            fixture.card.id(),
            fixture.person.id(),
            fixture.category.id(),
            LocalDate.of(2026, 7, 29),
            new BigDecimal("6000.00"),
            4));

    assertThat(result.recommended()).isFalse();
    assertThat(result.reasons()).contains("Available card limit would become negative");
    assertThat(result.months()).hasSize(4);
  }

  private Fixture fixture() {
    UUID userId = registerUser("cards@example.com");
    PersonDto person = peopleService.create(userId, new CreatePersonRequest("Eu", "OWNER"));
    CategoryDto category = categoriesService.create(userId, new CreateCategoryRequest("Tecnologia", CategoryType.EXPENSE));
    CreditCardDto card = cardService.create(userId, new CreateCreditCardRequest(
        person.id(), "Nubank", new BigDecimal("5000.00"), 10, 20));
    return new Fixture(userId, person, category, card);
  }

  private UUID registerUser(String email) {
    authService.register(new RegisterRequest(email, "StrongPass123!"));
    return users.findByEmail(email).orElseThrow().getId();
  }

  private record Fixture(UUID userId, PersonDto person, CategoryDto category, CreditCardDto card) {
  }
}
