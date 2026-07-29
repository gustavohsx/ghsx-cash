package br.com.ghsx.cash.transactions;

import br.com.ghsx.cash.accounts.Account;
import br.com.ghsx.cash.accounts.AccountsService;
import br.com.ghsx.cash.categories.Category;
import br.com.ghsx.cash.categories.CategoriesService;
import br.com.ghsx.cash.people.Person;
import br.com.ghsx.cash.people.PeopleService;
import br.com.ghsx.cash.shared.domain.Money;
import br.com.ghsx.cash.transactions.dto.CreateTransactionRequest;
import br.com.ghsx.cash.transactions.dto.CreateTransferRequest;
import br.com.ghsx.cash.transactions.dto.TransactionDto;
import br.com.ghsx.cash.transactions.dto.TransferDto;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransactionService {
  private final FinancialTransactionRepository transactions;
  private final PeopleService peopleService;
  private final AccountsService accountsService;
  private final CategoriesService categoriesService;

  public TransactionService(
      FinancialTransactionRepository transactions,
      PeopleService peopleService,
      AccountsService accountsService,
      CategoriesService categoriesService
  ) {
    this.transactions = transactions;
    this.peopleService = peopleService;
    this.accountsService = accountsService;
    this.categoriesService = categoriesService;
  }

  @Transactional
  public TransactionDto create(UUID userId, CreateTransactionRequest request) {
    if (request.type() == TransactionType.TRANSFER_IN || request.type() == TransactionType.TRANSFER_OUT) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use transfer endpoint for transfers");
    }
    Money amount = Money.positive(request.amount());
    Person person = peopleService.getOwned(userId, request.personId());
    Account account = accountsService.getOwned(userId, request.accountId());
    Category category = request.categoryId() == null ? null : categoriesService.getOwned(userId, request.categoryId());

    FinancialTransaction transaction = new FinancialTransaction(
        userId,
        person,
        account,
        category,
        null,
        request.type(),
        request.status(),
        amount.value(),
        request.date(),
        request.description().trim());
    return toDto(transactions.save(transaction));
  }

  @Transactional
  public TransferDto transfer(UUID userId, CreateTransferRequest request) {
    Money amount = Money.positive(request.amount());
    if (request.fromAccountId().equals(request.toAccountId())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transfer accounts must be different");
    }

    Person person = peopleService.getOwned(userId, request.personId());
    Account from = accountsService.getOwned(userId, request.fromAccountId());
    Account to = accountsService.getOwned(userId, request.toAccountId());
    UUID transferGroupId = UUID.randomUUID();

    transactions.save(new FinancialTransaction(
        userId, person, from, null, transferGroupId, TransactionType.TRANSFER_OUT,
        TransactionStatus.REALIZED, amount.value(), request.date(), request.description().trim()));
    transactions.save(new FinancialTransaction(
        userId, person, to, null, transferGroupId, TransactionType.TRANSFER_IN,
        TransactionStatus.REALIZED, amount.value(), request.date(), request.description().trim()));

    return new TransferDto(transferGroupId);
  }

  @Transactional(readOnly = true)
  public List<TransactionDto> list(UUID userId, YearMonth month, UUID personId) {
    var start = month.atDay(1);
    var end = month.atEndOfMonth();
    List<FinancialTransaction> result = personId == null
        ? transactions.findByUserIdAndOccurredOnBetweenOrderByOccurredOnDesc(userId, start, end)
        : transactions.findByUserIdAndPersonIdAndOccurredOnBetweenOrderByOccurredOnDesc(userId, personId, start, end);
    return result.stream().map(this::toDto).toList();
  }

  @Transactional(readOnly = true)
  public BigDecimal accountBalance(UUID userId, UUID accountId) {
    Account account = accountsService.getOwned(userId, accountId);
    BigDecimal balance = account.getInitialBalance();
    for (FinancialTransaction transaction : transactions.findByUserIdAndAccountIdAndStatus(
        userId, accountId, TransactionStatus.REALIZED)) {
      balance = switch (transaction.getType()) {
        case INCOME, TRANSFER_IN -> balance.add(transaction.getAmount());
        case EXPENSE, TRANSFER_OUT -> balance.subtract(transaction.getAmount());
      };
    }
    return balance;
  }

  private TransactionDto toDto(FinancialTransaction transaction) {
    UUID categoryId = transaction.getCategory() == null ? null : transaction.getCategory().getId();
    return new TransactionDto(
        transaction.getId(),
        transaction.getPerson().getId(),
        transaction.getAccount().getId(),
        categoryId,
        transaction.getTransferGroupId(),
        transaction.getType(),
        transaction.getStatus(),
        transaction.getAmount(),
        transaction.getOccurredOn(),
        transaction.getDescription());
  }
}
