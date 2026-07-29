package br.com.ghsx.cash.transactions;

import br.com.ghsx.cash.shared.security.CurrentUser;
import br.com.ghsx.cash.transactions.dto.CreateTransactionRequest;
import br.com.ghsx.cash.transactions.dto.CreateTransferRequest;
import br.com.ghsx.cash.transactions.dto.TransactionDto;
import br.com.ghsx.cash.transactions.dto.TransferDto;
import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
public class TransactionsController {
  private final TransactionService transactionService;

  public TransactionsController(TransactionService transactionService) {
    this.transactionService = transactionService;
  }

  @PostMapping
  TransactionDto create(CurrentUser currentUser, @Valid @RequestBody CreateTransactionRequest request) {
    return transactionService.create(currentUser.id(), request);
  }

  @PostMapping("/transfers")
  TransferDto transfer(CurrentUser currentUser, @Valid @RequestBody CreateTransferRequest request) {
    return transactionService.transfer(currentUser.id(), request);
  }

  @GetMapping
  List<TransactionDto> list(
      CurrentUser currentUser,
      @RequestParam YearMonth month,
      @RequestParam(required = false) UUID personId
  ) {
    return transactionService.list(currentUser.id(), month, personId);
  }
}
