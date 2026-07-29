package br.com.ghsx.cash.cards;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CardInstallmentRepository extends JpaRepository<CardInstallment, UUID> {
  List<CardInstallment> findByPurchaseIdOrderByInstallmentNumber(UUID purchaseId);

  @Query("select coalesce(sum(i.amount), 0) from CardInstallment i where i.userId = :userId and i.statement.status <> 'PAID'")
  BigDecimal sumOpenInstallments(@Param("userId") UUID userId);
}
