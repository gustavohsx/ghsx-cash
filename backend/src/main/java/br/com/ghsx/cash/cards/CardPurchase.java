package br.com.ghsx.cash.cards;

import br.com.ghsx.cash.categories.Category;
import br.com.ghsx.cash.people.Person;
import br.com.ghsx.cash.shared.domain.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "card_purchases")
public class CardPurchase extends AuditableEntity {
  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "person_id", nullable = false)
  private Person person;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "card_id", nullable = false)
  private CreditCard card;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "category_id")
  private Category category;

  @Column(nullable = false)
  private String description;

  @Column(name = "purchase_date", nullable = false)
  private LocalDate purchaseDate;

  @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
  private BigDecimal totalAmount;

  @Column(nullable = false)
  private int installments;

  protected CardPurchase() {
  }

  public CardPurchase(UUID userId, Person person, CreditCard card, Category category, String description,
      LocalDate purchaseDate, BigDecimal totalAmount, int installments) {
    this.userId = userId;
    this.person = person;
    this.card = card;
    this.category = category;
    this.description = description;
    this.purchaseDate = purchaseDate;
    this.totalAmount = totalAmount;
    this.installments = installments;
  }

  public UUID getUserId() { return userId; }
  public Person getPerson() { return person; }
  public CreditCard getCard() { return card; }
  public Category getCategory() { return category; }
  public String getDescription() { return description; }
  public LocalDate getPurchaseDate() { return purchaseDate; }
  public BigDecimal getTotalAmount() { return totalAmount; }
  public int getInstallments() { return installments; }
}
