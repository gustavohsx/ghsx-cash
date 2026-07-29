package br.com.ghsx.cash.cards;

import br.com.ghsx.cash.people.Person;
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
@Table(name = "credit_cards")
public class CreditCard extends AuditableEntity {
  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "person_id", nullable = false)
  private Person person;

  @Column(nullable = false)
  private String name;

  @Column(name = "limit_amount", nullable = false, precision = 19, scale = 2)
  private BigDecimal limitAmount;

  @Column(name = "closing_day", nullable = false)
  private int closingDay;

  @Column(name = "due_day", nullable = false)
  private int dueDay;

  @Column(nullable = false)
  private boolean active = true;

  protected CreditCard() {
  }

  public CreditCard(UUID userId, Person person, String name, BigDecimal limitAmount, int closingDay, int dueDay) {
    this.userId = userId;
    this.person = person;
    this.name = name;
    this.limitAmount = limitAmount;
    this.closingDay = closingDay;
    this.dueDay = dueDay;
  }

  public UUID getUserId() { return userId; }
  public Person getPerson() { return person; }
  public String getName() { return name; }
  public BigDecimal getLimitAmount() { return limitAmount; }
  public int getClosingDay() { return closingDay; }
  public int getDueDay() { return dueDay; }
  public boolean isActive() { return active; }
}
