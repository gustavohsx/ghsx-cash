package br.com.ghsx.cash.accounts;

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
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class Account extends AuditableEntity {
  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "person_id", nullable = false)
  private Person person;

  @Column(nullable = false)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private AccountType type;

  private String institution;

  @Column(name = "initial_balance", nullable = false, precision = 19, scale = 2)
  private BigDecimal initialBalance;

  @Column(nullable = false, length = 3)
  private String currency = "BRL";

  @Column(nullable = false)
  private boolean active = true;

  protected Account() {
  }

  public Account(UUID userId, Person person, String name, AccountType type, String institution, BigDecimal initialBalance) {
    this.userId = userId;
    this.person = person;
    this.name = name;
    this.type = type;
    this.institution = institution;
    this.initialBalance = initialBalance;
  }

  public UUID getUserId() {
    return userId;
  }

  public Person getPerson() {
    return person;
  }

  public String getName() {
    return name;
  }

  public AccountType getType() {
    return type;
  }

  public String getInstitution() {
    return institution;
  }

  public BigDecimal getInitialBalance() {
    return initialBalance;
  }

  public String getCurrency() {
    return currency;
  }

  public boolean isActive() {
    return active;
  }
}
