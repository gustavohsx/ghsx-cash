package br.com.ghsx.cash.auth;

import br.com.ghsx.cash.shared.domain.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User extends AuditableEntity {
  @Column(nullable = false, unique = true)
  private String email;

  @Column(name = "password_hash", nullable = false)
  private String passwordHash;

  @Column(name = "two_factor_enabled", nullable = false)
  private boolean twoFactorEnabled;

  @Column(name = "two_factor_secret")
  private String twoFactorSecret;

  protected User() {
  }

  public User(String email, String passwordHash) {
    this.email = email.toLowerCase();
    this.passwordHash = passwordHash;
  }

  public String getEmail() {
    return email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public boolean isTwoFactorEnabled() {
    return twoFactorEnabled;
  }

  public String getTwoFactorSecret() {
    return twoFactorSecret;
  }
}
