package br.com.ghsx.cash.transactions;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.ghsx.cash.accounts.AccountType;
import br.com.ghsx.cash.accounts.AccountsService;
import br.com.ghsx.cash.accounts.dto.AccountDto;
import br.com.ghsx.cash.accounts.dto.CreateAccountRequest;
import br.com.ghsx.cash.auth.AuthService;
import br.com.ghsx.cash.auth.UserRepository;
import br.com.ghsx.cash.auth.dto.RegisterRequest;
import br.com.ghsx.cash.categories.CategoriesService;
import br.com.ghsx.cash.categories.CategoryType;
import br.com.ghsx.cash.categories.dto.CategoryDto;
import br.com.ghsx.cash.categories.dto.CreateCategoryRequest;
import br.com.ghsx.cash.people.PeopleService;
import br.com.ghsx.cash.people.dto.CreatePersonRequest;
import br.com.ghsx.cash.people.dto.PersonDto;
import br.com.ghsx.cash.transactions.dto.CreateTransactionRequest;
import br.com.ghsx.cash.transactions.dto.CreateTransferRequest;
import br.com.ghsx.cash.transactions.dto.TransactionDto;
import br.com.ghsx.cash.transactions.dto.TransferDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class TransactionServiceTest {
  @Autowired private AuthService authService;
  @Autowired private UserRepository users;
  @Autowired private PeopleService peopleService;
  @Autowired private AccountsService accountsService;
  @Autowired private CategoriesService categoriesService;
  @Autowired private TransactionService transactionService;

  @Test
  void transferCreatesLinkedExpenseAndIncomeMovements() {
    Fixture fixture = fixture();

    TransferDto transfer = transactionService.transfer(fixture.userId,
        new CreateTransferRequest(
            fixture.person.id(),
            fixture.checking.id(),
            fixture.wallet.id(),
            new BigDecimal("150.00"),
            LocalDate.of(2026, 7, 29),
            "Saque"));

    List<TransactionDto> entries = transactionService.list(fixture.userId, YearMonth.of(2026, 7), fixture.person.id());

    assertThat(entries).filteredOn(t -> t.transferGroupId().equals(transfer.transferGroupId())).hasSize(2);
    assertThat(entries).extracting(TransactionDto::type)
        .contains(TransactionType.TRANSFER_OUT, TransactionType.TRANSFER_IN);
  }

  @Test
  void accountBalanceUsesOnlyRealizedMovements() {
    Fixture fixture = fixture();
    transactionService.create(fixture.userId, new CreateTransactionRequest(
        fixture.person.id(),
        fixture.checking.id(),
        fixture.salary.id(),
        TransactionType.INCOME,
        new BigDecimal("5000.00"),
        LocalDate.of(2026, 7, 5),
        "Salario",
        TransactionStatus.REALIZED));
    transactionService.create(fixture.userId, new CreateTransactionRequest(
        fixture.person.id(),
        fixture.checking.id(),
        fixture.market.id(),
        TransactionType.EXPENSE,
        new BigDecimal("500.00"),
        LocalDate.of(2026, 7, 7),
        "Mercado",
        TransactionStatus.REALIZED));
    transactionService.create(fixture.userId, new CreateTransactionRequest(
        fixture.person.id(),
        fixture.checking.id(),
        fixture.market.id(),
        TransactionType.EXPENSE,
        new BigDecimal("200.00"),
        LocalDate.of(2026, 7, 9),
        "Prevista",
        TransactionStatus.PLANNED));

    BigDecimal balance = transactionService.accountBalance(fixture.userId, fixture.checking.id());

    assertThat(balance).isEqualByComparingTo("5500.00");
  }

  private Fixture fixture() {
    UUID userId = registerUser("transactions@example.com");
    PersonDto person = peopleService.create(userId, new CreatePersonRequest("Eu", "OWNER"));
    AccountDto checking = accountsService.create(userId, new CreateAccountRequest(
        person.id(), "Conta Corrente", AccountType.CHECKING, "Banco", new BigDecimal("1000.00")));
    AccountDto wallet = accountsService.create(userId, new CreateAccountRequest(
        person.id(), "Carteira", AccountType.WALLET, null, new BigDecimal("0.00")));
    CategoryDto salary = categoriesService.create(userId, new CreateCategoryRequest("Salario", CategoryType.INCOME));
    CategoryDto market = categoriesService.create(userId, new CreateCategoryRequest("Mercado", CategoryType.EXPENSE));
    return new Fixture(userId, person, checking, wallet, salary, market);
  }

  private UUID registerUser(String email) {
    authService.register(new RegisterRequest(email, "StrongPass123!"));
    return users.findByEmail(email).orElseThrow().getId();
  }

  private record Fixture(
      UUID userId,
      PersonDto person,
      AccountDto checking,
      AccountDto wallet,
      CategoryDto salary,
      CategoryDto market
  ) {
  }
}
