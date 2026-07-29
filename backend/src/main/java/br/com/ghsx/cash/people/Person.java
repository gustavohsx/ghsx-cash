package br.com.ghsx.cash.people;

import br.com.ghsx.cash.shared.domain.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "persons")
public class Person extends AuditableEntity {
  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(nullable = false)
  private String name;

  private String relation;

  @Column(nullable = false)
  private boolean active = true;

  protected Person() {
  }

  public Person(UUID userId, String name, String relation) {
    this.userId = userId;
    this.name = name;
    this.relation = relation;
  }

  public UUID getUserId() {
    return userId;
  }

  public String getName() {
    return name;
  }

  public String getRelation() {
    return relation;
  }

  public boolean isActive() {
    return active;
  }
}
