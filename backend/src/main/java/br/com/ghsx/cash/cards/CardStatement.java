package br.com.ghsx.cash.cards;

import br.com.ghsx.cash.shared.domain.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "card_statements")
public class CardStatement extends AuditableEntity {
  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "card_id", nullable = false)
  private CreditCard card;

  @Column(name = "reference_month", nullable = false)
  private LocalDate referenceMonth;

  @Column(name = "due_date", nullable = false)
  private LocalDate dueDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private StatementStatus status;

  protected CardStatement() {
  }

  public CardStatement(UUID userId, CreditCard card, LocalDate referenceMonth, LocalDate dueDate) {
    this.userId = userId;
    this.card = card;
    this.referenceMonth = referenceMonth;
    this.dueDate = dueDate;
    this.status = StatementStatus.OPEN;
  }

  public LocalDate getReferenceMonth() { return referenceMonth; }
  public LocalDate getDueDate() { return dueDate; }
  public StatementStatus getStatus() { return status; }
}
