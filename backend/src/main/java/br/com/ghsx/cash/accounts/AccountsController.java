package br.com.ghsx.cash.accounts;

import br.com.ghsx.cash.accounts.dto.AccountDto;
import br.com.ghsx.cash.accounts.dto.CreateAccountRequest;
import br.com.ghsx.cash.shared.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/accounts")
public class AccountsController {
  private final AccountsService accountsService;

  public AccountsController(AccountsService accountsService) {
    this.accountsService = accountsService;
  }

  @PostMapping
  AccountDto create(CurrentUser currentUser, @Valid @RequestBody CreateAccountRequest request) {
    return accountsService.create(currentUser.id(), request);
  }

  @GetMapping
  List<AccountDto> list(CurrentUser currentUser, @RequestParam(required = false) UUID personId) {
    return accountsService.list(currentUser.id(), personId);
  }
}
