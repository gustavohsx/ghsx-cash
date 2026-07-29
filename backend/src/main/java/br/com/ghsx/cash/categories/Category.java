package br.com.ghsx.cash.categories;

import br.com.ghsx.cash.shared.domain.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "categories")
public class Category extends AuditableEntity {
  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(nullable = false)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private CategoryType type;

  @Column(nullable = false)
  private boolean active = true;

  protected Category() {
  }

  public Category(UUID userId, String name, CategoryType type) {
    this.userId = userId;
    this.name = name;
    this.type = type;
  }

  public String getName() {
    return name;
  }

  public UUID getUserId() {
    return userId;
  }

  public CategoryType getType() {
    return type;
  }

  public boolean isActive() {
    return active;
  }
}
