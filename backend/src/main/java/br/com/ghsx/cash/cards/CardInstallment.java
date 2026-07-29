package br.com.ghsx.cash.cards;

import br.com.ghsx.cash.shared.domain.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "card_installments")
public class CardInstallment extends AuditableEntity {
  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "purchase_id", nullable = false)
  private CardPurchase purchase;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "statement_id", nullable = false)
  private CardStatement statement;

  @Column(name = "installment_number", nullable = false)
  private int installmentNumber;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal amount;

  protected CardInstallment() {
  }

  public CardInstallment(UUID userId, CardPurchase purchase, CardStatement statement, int installmentNumber, BigDecimal amount) {
    this.userId = userId;
    this.purchase = purchase;
    this.statement = statement;
    this.installmentNumber = installmentNumber;
    this.amount = amount;
  }

  public CardStatement getStatement() { return statement; }
  public int getInstallmentNumber() { return installmentNumber; }
  public BigDecimal getAmount() { return amount; }
}
