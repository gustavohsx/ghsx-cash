package br.com.ghsx.cash.transactions;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, UUID> {
  List<FinancialTransaction> findByUserIdAndOccurredOnBetweenOrderByOccurredOnDesc(
      UUID userId,
      LocalDate start,
      LocalDate end
  );

  List<FinancialTransaction> findByUserIdAndPersonIdAndOccurredOnBetweenOrderByOccurredOnDesc(
      UUID userId,
      UUID personId,
      LocalDate start,
      LocalDate end
  );

  List<FinancialTransaction> findByUserIdAndAccountIdAndStatus(UUID userId, UUID accountId, TransactionStatus status);
}
