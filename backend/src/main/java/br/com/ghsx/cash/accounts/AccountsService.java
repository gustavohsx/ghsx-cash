package br.com.ghsx.cash.accounts;

import br.com.ghsx.cash.accounts.dto.AccountDto;
import br.com.ghsx.cash.accounts.dto.CreateAccountRequest;
import br.com.ghsx.cash.people.Person;
import br.com.ghsx.cash.people.PeopleService;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountsService {
  private final AccountRepository accounts;
  private final PeopleService peopleService;

  public AccountsService(AccountRepository accounts, PeopleService peopleService) {
    this.accounts = accounts;
    this.peopleService = peopleService;
  }

  @Transactional
  public AccountDto create(UUID userId, CreateAccountRequest request) {
    Person person = peopleService.getOwned(userId, request.personId());
    Account account = new Account(
        userId,
        person,
        request.name().trim(),
        request.type(),
        request.institution(),
        request.initialBalance());
    return toDto(accounts.save(account));
  }

  @Transactional(readOnly = true)
  public List<AccountDto> list(UUID userId, UUID personId) {
    List<Account> result = personId == null
        ? accounts.findByUserIdOrderByName(userId)
        : accounts.findByUserIdAndPersonIdOrderByName(userId, personId);
    return result.stream().map(this::toDto).toList();
  }

  public Account getOwned(UUID userId, UUID accountId) {
    return accounts.findByIdAndUserId(accountId, userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
  }

  private AccountDto toDto(Account account) {
    return new AccountDto(
        account.getId(),
        account.getPerson().getId(),
        account.getName(),
        account.getType(),
        account.getInstitution(),
        account.getInitialBalance(),
        account.getCurrency(),
        account.isActive());
  }
}
