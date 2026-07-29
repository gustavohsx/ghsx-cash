package br.com.ghsx.cash.transactions;

import br.com.ghsx.cash.accounts.Account;
import br.com.ghsx.cash.categories.Category;
import br.com.ghsx.cash.people.Person;
import br.com.ghsx.cash.shared.domain.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class FinancialTransaction extends AuditableEntity {
  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "person_id", nullable = false)
  private Person person;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "account_id", nullable = false)
  private Account account;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "category_id")
  private Category category;

  @Column(name = "transfer_group_id")
  private UUID transferGroupId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private TransactionType type;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private TransactionStatus status;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal amount;

  @Column(name = "occurred_on", nullable = false)
  private LocalDate occurredOn;

  @Column(nullable = false)
  private String description;

  protected FinancialTransaction() {
  }

  public FinancialTransaction(
      UUID userId,
      Person person,
      Account account,
      Category category,
      UUID transferGroupId,
      TransactionType type,
      TransactionStatus status,
      BigDecimal amount,
      LocalDate occurredOn,
      String description
  ) {
    this.userId = userId;
    this.person = person;
    this.account = account;
    this.category = category;
    this.transferGroupId = transferGroupId;
    this.type = type;
    this.status = status;
    this.amount = amount;
    this.occurredOn = occurredOn;
    this.description = description;
  }

  public UUID getUserId() { return userId; }
  public Person getPerson() { return person; }
  public Account getAccount() { return account; }
  public Category getCategory() { return category; }
  public UUID getTransferGroupId() { return transferGroupId; }
  public TransactionType getType() { return type; }
  public TransactionStatus getStatus() { return status; }
  public BigDecimal getAmount() { return amount; }
  public LocalDate getOccurredOn() { return occurredOn; }
  public String getDescription() { return description; }
}
