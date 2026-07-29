package br.com.ghsx.cash.management;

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
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ManagementServiceTest {
  @Autowired
  private AuthService authService;

  @Autowired
  private UserRepository users;

  @Autowired
  private PeopleService peopleService;

  @Autowired
  private AccountsService accountsService;

  @Autowired
  private CategoriesService categoriesService;

  @Test
  void createsPersonAccountAndCategoryForCurrentUser() {
    UUID userId = registerUser("owner@example.com");

    PersonDto person = peopleService.create(userId, new CreatePersonRequest("Eu", "OWNER"));
    AccountDto account = accountsService.create(userId, new CreateAccountRequest(
        person.id(),
        "Conta Corrente",
        AccountType.CHECKING,
        "Banco",
        new BigDecimal("1000.00")));
    CategoryDto category = categoriesService.create(userId, new CreateCategoryRequest("Mercado", CategoryType.EXPENSE));

    assertThat(peopleService.list(userId)).extracting(PersonDto::id).contains(person.id());
    assertThat(accountsService.list(userId, person.id())).extracting(AccountDto::id).contains(account.id());
    assertThat(categoriesService.list(userId, CategoryType.EXPENSE)).extracting(CategoryDto::id).contains(category.id());
  }

  private UUID registerUser(String email) {
    authService.register(new RegisterRequest(email, "StrongPass123!"));
    return users.findByEmail(email).orElseThrow().getId();
  }
}
