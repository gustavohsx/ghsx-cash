# GHSX Cash Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first working web/PWA version of GHSX Cash for personal finance management across people, accounts, transactions, credit cards, budgets, investments, imports, projections, dashboard, and reports.

**Architecture:** Use an Angular 21 responsive frontend and a Spring Boot modular monolith backend. The Spring Boot API owns financial rules, persistence, authentication, imports, invoices, projections, and reports; Angular owns navigation, forms, responsive presentation, and API orchestration.

**Tech Stack:** Angular 21, TypeScript, Spring Boot, Java 21, Postgres, Flyway, Spring Security, JPA/Hibernate, JUnit 5, Testcontainers, Docker Compose.

## Global Constraints

- Platform: web responsivo/PWA.
- Stack: Angular 21, Spring Boot e Postgres.
- Architecture: monolito modular.
- Deployment target: aplicacao online privada, preparada para evoluir para SaaS no futuro sem implementar SaaS agora.
- Inputs: lancamentos manuais com importacao CSV/OFX no MVP.
- Organization model: pessoas gerenciadas e contas financeiras desde o inicio.
- Investments: controle por movimentacoes, com cotacoes/valores atuais manuais.
- Credit card projection: decisao completa considerando limite, faturas futuras, orcamento, receitas/despesas previstas, metas e alertas.
- Authentication: e-mail/senha com 2FA opcional.
- Money: use decimal types only; do not use `float` or `double` for money.
- Backend is the source of truth for financial rules.
- Out of MVP: Open Finance, automatic investment quotes, SaaS billing, native Android app, and complex user collaboration.

---

## File Structure

Create this repository layout:

```text
ghsx-cash/
  backend/
    pom.xml
    src/main/java/br/com/ghsx/cash/
      GhsxCashApplication.java
      shared/
        api/ApiError.java
        api/GlobalExceptionHandler.java
        domain/Money.java
        domain/AuditableEntity.java
        security/CurrentUser.java
      auth/
      people/
      accounts/
      categories/
      transactions/
      cards/
      budgets/
      investments/
      imports/
      projections/
      dashboard/
    src/main/resources/
      application.yml
      db/migration/
    src/test/java/br/com/ghsx/cash/
  frontend/
    angular.json
    package.json
    src/app/
      core/
      layout/
      features/
        auth/
        dashboard/
        people/
        accounts/
        transactions/
        cards/
        budgets/
        investments/
        imports/
        reports/
        settings/
  docker-compose.yml
  README.md
```

Backend packages are grouped by business domain. Each domain owns its controller, service, repository, DTOs, and tests. Shared code is limited to cross-cutting API, security, auditing, and money primitives.

Frontend features mirror backend domains. `core/` contains API clients, auth state, guards, interceptors, and shared models. `layout/` contains the responsive shell. Feature directories contain pages, forms, routes, and local components.

---

### Task 1: Repository Foundation

**Files:**
- Create: `docker-compose.yml`
- Create: `README.md`
- Create: `backend/pom.xml`
- Create: `backend/src/main/java/br/com/ghsx/cash/GhsxCashApplication.java`
- Create: `backend/src/main/resources/application.yml`
- Create: `backend/src/test/java/br/com/ghsx/cash/ContextLoadsTest.java`
- Create: `frontend/package.json`
- Create: `frontend/angular.json`
- Create: `frontend/src/main.ts`
- Create: `frontend/src/app/app.config.ts`
- Create: `frontend/src/app/app.routes.ts`

**Interfaces:**
- Produces: backend command `./mvnw test` or `mvn test` from `backend/`.
- Produces: frontend command `npm test` and `npm run build` from `frontend/`.
- Produces: Postgres service named `postgres` with database `ghsx_cash`.

- [ ] **Step 1: Create backend Spring Boot scaffold**

Use Spring Initializr or Maven archetype to create `backend/` with Java 21 and dependencies:

```xml
<dependencies>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
  </dependency>
  <dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
  </dependency>
  <dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
  </dependency>
  <dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>postgresql</artifactId>
    <scope>test</scope>
  </dependency>
</dependencies>
```

- [ ] **Step 2: Add application entry point**

```java
package br.com.ghsx.cash;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GhsxCashApplication {
  public static void main(String[] args) {
    SpringApplication.run(GhsxCashApplication.class, args);
  }
}
```

- [ ] **Step 3: Add Postgres Docker Compose**

```yaml
services:
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: ghsx_cash
      POSTGRES_USER: ghsx_cash
      POSTGRES_PASSWORD: ghsx_cash
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

- [ ] **Step 4: Add backend configuration**

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ghsx_cash
    username: ghsx_cash
    password: ghsx_cash
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        jdbc:
          time_zone: UTC
  flyway:
    enabled: true

server:
  servlet:
    context-path: /api
```

- [ ] **Step 5: Create Angular 21 app**

Run from repository root:

```bash
npx @angular/cli@21 new frontend --routing --style=scss --standalone --skip-git
```

Then set `package.json` scripts:

```json
{
  "scripts": {
    "start": "ng serve",
    "build": "ng build",
    "test": "ng test --watch=false"
  }
}
```

- [ ] **Step 6: Add first backend test**

```java
package br.com.ghsx.cash;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ContextLoadsTest {
  @Test
  void contextLoads() {
  }
}
```

- [ ] **Step 7: Verify foundation**

Run:

```bash
cd backend
mvn test
cd ../frontend
npm test
npm run build
```

Expected: backend tests pass, frontend tests pass, frontend build succeeds.

- [ ] **Step 8: Commit**

```bash
git add docker-compose.yml README.md backend frontend
git commit -m "chore: scaffold ghsx cash applications"
```

---

### Task 2: Shared Backend Primitives and Database Baseline

**Files:**
- Create: `backend/src/main/java/br/com/ghsx/cash/shared/domain/Money.java`
- Create: `backend/src/main/java/br/com/ghsx/cash/shared/domain/AuditableEntity.java`
- Create: `backend/src/main/java/br/com/ghsx/cash/shared/api/ApiError.java`
- Create: `backend/src/main/java/br/com/ghsx/cash/shared/api/GlobalExceptionHandler.java`
- Create: `backend/src/main/resources/db/migration/V1__baseline.sql`
- Test: `backend/src/test/java/br/com/ghsx/cash/shared/domain/MoneyTest.java`

**Interfaces:**
- Produces: `Money.of(BigDecimal value)` returning immutable decimal money.
- Produces: base columns `id`, `created_at`, and `updated_at` on auditable tables.
- Produces: normalized API error response `{ "message": "...", "fieldErrors": { ... } }`.

- [ ] **Step 1: Write money tests**

```java
package br.com.ghsx.cash.shared.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyTest {
  @Test
  void normalizesScaleToTwoDecimals() {
    Money money = Money.of(new BigDecimal("10.5"));
    assertThat(money.value()).isEqualByComparingTo("10.50");
  }

  @Test
  void rejectsNegativeWhenRequested() {
    assertThatThrownBy(() -> Money.positive(new BigDecimal("-1.00")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Money value must be positive");
  }
}
```

- [ ] **Step 2: Implement `Money`**

```java
package br.com.ghsx.cash.shared.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Money(BigDecimal value) {
  public Money {
    if (value == null) {
      throw new IllegalArgumentException("Money value is required");
    }
    value = value.setScale(2, RoundingMode.HALF_UP);
  }

  public static Money of(BigDecimal value) {
    return new Money(value);
  }

  public static Money positive(BigDecimal value) {
    Money money = new Money(value);
    if (money.value.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Money value must be positive");
    }
    return money;
  }
}
```

- [ ] **Step 3: Implement auditable base entity**

```java
package br.com.ghsx.cash.shared.domain;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@MappedSuperclass
public abstract class AuditableEntity {
  @Id
  @GeneratedValue
  private UUID id;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  public UUID getId() { return id; }
  public Instant getCreatedAt() { return createdAt; }
  public Instant getUpdatedAt() { return updatedAt; }
}
```

- [ ] **Step 4: Add API error response**

```java
package br.com.ghsx.cash.shared.api;

import java.util.Map;

public record ApiError(String message, Map<String, String> fieldErrors) {
  public static ApiError message(String message) {
    return new ApiError(message, Map.of());
  }
}
```

- [ ] **Step 5: Add baseline migration**

```sql
create extension if not exists pgcrypto;
```

- [ ] **Step 6: Run tests**

Run:

```bash
cd backend
mvn test
```

Expected: all tests pass.

- [ ] **Step 7: Commit**

```bash
git add backend
git commit -m "feat: add shared backend primitives"
```

---

### Task 3: Authentication and User Account

**Files:**
- Create: `backend/src/main/java/br/com/ghsx/cash/auth/User.java`
- Create: `backend/src/main/java/br/com/ghsx/cash/auth/UserRepository.java`
- Create: `backend/src/main/java/br/com/ghsx/cash/auth/AuthController.java`
- Create: `backend/src/main/java/br/com/ghsx/cash/auth/AuthService.java`
- Create: `backend/src/main/java/br/com/ghsx/cash/auth/dto/RegisterRequest.java`
- Create: `backend/src/main/java/br/com/ghsx/cash/auth/dto/LoginRequest.java`
- Create: `backend/src/main/java/br/com/ghsx/cash/auth/dto/AuthResponse.java`
- Create: `backend/src/main/java/br/com/ghsx/cash/shared/security/SecurityConfig.java`
- Create: `backend/src/main/resources/db/migration/V2__auth.sql`
- Test: `backend/src/test/java/br/com/ghsx/cash/auth/AuthServiceTest.java`
- Test: `backend/src/test/java/br/com/ghsx/cash/auth/AuthControllerIT.java`

**Interfaces:**
- Produces: `POST /api/auth/register` with `{ "email": "...", "password": "..." }`.
- Produces: `POST /api/auth/login` with `{ "email": "...", "password": "..." }`.
- Produces: `AuthResponse(String accessToken, String email, boolean twoFactorEnabled)`.
- Produces: `users.id` referenced by all future financial records.

- [ ] **Step 1: Add auth migration**

```sql
create table users (
  id uuid primary key default gen_random_uuid(),
  email varchar(320) not null unique,
  password_hash varchar(255) not null,
  two_factor_enabled boolean not null default false,
  two_factor_secret varchar(255),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
```

- [ ] **Step 2: Write registration service test**

```java
@Test
void registersUserWithEncodedPassword() {
  RegisterRequest request = new RegisterRequest("gustavo@example.com", "StrongPass123!");
  AuthResponse response = authService.register(request);
  User saved = userRepository.findByEmail("gustavo@example.com").orElseThrow();
  assertThat(response.email()).isEqualTo("gustavo@example.com");
  assertThat(passwordEncoder.matches("StrongPass123!", saved.getPasswordHash())).isTrue();
}
```

- [ ] **Step 3: Implement `User` and repository**

```java
@Entity
@Table(name = "users")
public class User extends AuditableEntity {
  @Column(nullable = false, unique = true)
  private String email;

  @Column(name = "password_hash", nullable = false)
  private String passwordHash;

  @Column(name = "two_factor_enabled", nullable = false)
  private boolean twoFactorEnabled;

  protected User() {}

  public User(String email, String passwordHash) {
    this.email = email.toLowerCase();
    this.passwordHash = passwordHash;
  }

  public String getEmail() { return email; }
  public String getPasswordHash() { return passwordHash; }
  public boolean isTwoFactorEnabled() { return twoFactorEnabled; }
}
```

- [ ] **Step 4: Implement register and login**

```java
@Service
public class AuthService {
  private final UserRepository users;
  private final PasswordEncoder passwordEncoder;
  private final TokenService tokenService;

  public AuthResponse register(RegisterRequest request) {
    if (users.existsByEmail(request.email().toLowerCase())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
    }
    User user = users.save(new User(request.email(), passwordEncoder.encode(request.password())));
    return new AuthResponse(tokenService.createToken(user), user.getEmail(), user.isTwoFactorEnabled());
  }
}
```

- [ ] **Step 5: Add controller integration test**

```java
mockMvc.perform(post("/auth/register")
    .contentType(MediaType.APPLICATION_JSON)
    .content("""
      {"email":"gustavo@example.com","password":"StrongPass123!"}
      """))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.accessToken").isNotEmpty())
    .andExpect(jsonPath("$.email").value("gustavo@example.com"));
```

- [ ] **Step 6: Configure protected API**

Allow unauthenticated access to `/auth/register`, `/auth/login`, and `/actuator/health`. Require authentication for all other `/api/**` routes. Use BCrypt for password hashing. Add token validation before controllers execute.

- [ ] **Step 7: Run tests**

Run:

```bash
cd backend
mvn test
```

Expected: auth service and controller tests pass.

- [ ] **Step 8: Commit**

```bash
git add backend
git commit -m "feat: add authentication"
```

---

### Task 4: People, Accounts, and Categories

**Files:**
- Create backend domain packages: `people/`, `accounts/`, `categories/`
- Create migrations: `V3__people_accounts_categories.sql`
- Create Angular feature routes and pages:
  - `frontend/src/app/features/people/people-page.component.ts`
  - `frontend/src/app/features/accounts/accounts-page.component.ts`
  - `frontend/src/app/features/settings/categories-page.component.ts`
- Test backend services and controllers for create/list/update.

**Interfaces:**
- Produces: `POST /api/people`, `GET /api/people`.
- Produces: `POST /api/accounts`, `GET /api/accounts?personId=...`.
- Produces: `POST /api/categories`, `GET /api/categories?type=EXPENSE`.
- Produces DTO names: `PersonDto`, `AccountDto`, `CategoryDto`.

- [ ] **Step 1: Add migration**

```sql
create table persons (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  name varchar(120) not null,
  relation varchar(80),
  active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table accounts (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  person_id uuid not null references persons(id),
  name varchar(120) not null,
  type varchar(40) not null,
  institution varchar(120),
  initial_balance numeric(19,2) not null default 0,
  currency char(3) not null default 'BRL',
  active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table categories (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  name varchar(120) not null,
  type varchar(40) not null,
  active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
```

- [ ] **Step 2: Write service tests**

```java
@Test
void createsPersonForCurrentUser() {
  PersonDto person = peopleService.create(userId, new CreatePersonRequest("Eu", "OWNER"));
  assertThat(person.name()).isEqualTo("Eu");
  assertThat(peopleService.list(userId)).extracting(PersonDto::id).contains(person.id());
}
```

- [ ] **Step 3: Implement domain entities and services**

Use one service per domain:

```java
public PersonDto create(UUID userId, CreatePersonRequest request);
public List<PersonDto> list(UUID userId);
public AccountDto create(UUID userId, CreateAccountRequest request);
public List<AccountDto> list(UUID userId, UUID personId);
public CategoryDto create(UUID userId, CreateCategoryRequest request);
public List<CategoryDto> list(UUID userId, CategoryType type);
```

- [ ] **Step 4: Add controllers**

Controllers must take current user id from `CurrentUser` and never accept `userId` from request body.

- [ ] **Step 5: Add Angular API clients**

Create `PeopleApi`, `AccountsApi`, and `CategoriesApi` with methods matching backend endpoints:

```ts
createPerson(request: CreatePersonRequest): Observable<PersonDto>
listPeople(): Observable<PersonDto[]>
createAccount(request: CreateAccountRequest): Observable<AccountDto>
listAccounts(personId?: string): Observable<AccountDto[]>
```

- [ ] **Step 6: Add basic CRUD pages**

Each page must support list, create form, active/inactive status display, loading state, empty state, and error banner.

- [ ] **Step 7: Run tests and build**

```bash
cd backend
mvn test
cd ../frontend
npm test
npm run build
```

- [ ] **Step 8: Commit**

```bash
git add backend frontend
git commit -m "feat: add people accounts and categories"
```

---

### Task 5: Transactions and Transfers

**Files:**
- Create: `backend/src/main/java/br/com/ghsx/cash/transactions/*`
- Create: `backend/src/main/resources/db/migration/V4__transactions.sql`
- Create: `frontend/src/app/features/transactions/*`
- Test: transaction service unit tests and controller integration tests.

**Interfaces:**
- Produces: `POST /api/transactions`.
- Produces: `GET /api/transactions?month=2026-07&personId=...`.
- Produces: `CreateTransactionRequest(UUID personId, UUID accountId, UUID categoryId, TransactionType type, BigDecimal amount, LocalDate date, String description, TransactionStatus status)`.
- Produces: `CreateTransferRequest(UUID personId, UUID fromAccountId, UUID toAccountId, BigDecimal amount, LocalDate date, String description)`.

- [ ] **Step 1: Add migration**

```sql
create table transactions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  person_id uuid not null references persons(id),
  account_id uuid not null references accounts(id),
  category_id uuid references categories(id),
  transfer_group_id uuid,
  type varchar(40) not null,
  status varchar(40) not null,
  amount numeric(19,2) not null,
  occurred_on date not null,
  description varchar(255) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index idx_transactions_user_month on transactions(user_id, occurred_on);
create index idx_transactions_transfer_group on transactions(transfer_group_id);
```

- [ ] **Step 2: Write transfer test**

```java
@Test
void transferCreatesLinkedExpenseAndIncomeMovements() {
  TransferDto transfer = transactionService.transfer(userId,
      new CreateTransferRequest(personId, checkingId, walletId, new BigDecimal("150.00"), LocalDate.of(2026, 7, 29), "Saque"));

  List<TransactionDto> entries = transactionService.list(userId, YearMonth.of(2026, 7), personId);
  assertThat(entries).filteredOn(t -> t.transferGroupId().equals(transfer.transferGroupId())).hasSize(2);
  assertThat(entries).extracting(TransactionDto::type).contains(TransactionType.TRANSFER_OUT, TransactionType.TRANSFER_IN);
}
```

- [ ] **Step 3: Implement transaction service**

Provide methods:

```java
public TransactionDto create(UUID userId, CreateTransactionRequest request);
public TransferDto transfer(UUID userId, CreateTransferRequest request);
public List<TransactionDto> list(UUID userId, YearMonth month, UUID personId);
public BigDecimal accountBalance(UUID userId, UUID accountId);
```

`accountBalance` equals account initial balance plus realized income and transfer-in values minus realized expenses and transfer-out values.

- [ ] **Step 4: Add transaction request rejection rules**

Reject amounts less than or equal to zero with message `"Transaction amount must be positive"`. Reject transfer where origin and destination accounts are equal with message `"Transfer accounts must be different"`. Reject accounts not owned by the current user with `404`.

- [ ] **Step 5: Add Angular transaction page**

The page must include filters by month and person, a transaction table, and buttons for receita, despesa, and transferencia. The form fields are person, account, category, amount, date, description, status, and transfer destination when type is transfer.

- [ ] **Step 6: Verify**

```bash
cd backend
mvn test
cd ../frontend
npm test
npm run build
```

- [ ] **Step 7: Commit**

```bash
git add backend frontend
git commit -m "feat: add transactions and transfers"
```

---

### Task 6: Credit Cards, Statements, and Purchase Projection

**Files:**
- Create: `backend/src/main/java/br/com/ghsx/cash/cards/*`
- Create: `backend/src/main/java/br/com/ghsx/cash/projections/*`
- Create: `backend/src/main/resources/db/migration/V5__credit_cards.sql`
- Create: `frontend/src/app/features/cards/*`
- Test: card statement tests, installment allocation tests, projection tests.

**Interfaces:**
- Produces: `POST /api/cards`.
- Produces: `POST /api/cards/{cardId}/purchases`.
- Produces: `POST /api/projections/card-purchase`.
- Produces: `CardPurchaseProjectionResult(boolean recommended, List<MonthlyImpactDto> months, List<String> reasons)`.

- [ ] **Step 1: Add migration**

```sql
create table credit_cards (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  person_id uuid not null references persons(id),
  name varchar(120) not null,
  limit_amount numeric(19,2) not null,
  closing_day int not null check (closing_day between 1 and 31),
  due_day int not null check (due_day between 1 and 31),
  active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table card_purchases (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  person_id uuid not null references persons(id),
  card_id uuid not null references credit_cards(id),
  category_id uuid references categories(id),
  description varchar(255) not null,
  purchase_date date not null,
  total_amount numeric(19,2) not null,
  installments int not null check (installments >= 1),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table card_statements (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  card_id uuid not null references credit_cards(id),
  reference_month date not null,
  due_date date not null,
  status varchar(40) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique(card_id, reference_month)
);

create table card_installments (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  purchase_id uuid not null references card_purchases(id),
  statement_id uuid not null references card_statements(id),
  installment_number int not null,
  amount numeric(19,2) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
```

- [ ] **Step 2: Write installment allocation test**

```java
@Test
void allocatesPurchaseAfterClosingToNextStatement() {
  CreditCard card = cardFixture.withClosingDay(10).withDueDay(20).save();
  CardPurchaseDto purchase = cardService.purchase(userId, card.getId(),
      new CreateCardPurchaseRequest(personId, categoryId, "Notebook", LocalDate.of(2026, 7, 11), new BigDecimal("3000.00"), 3));

  assertThat(purchase.installments()).extracting(CardInstallmentDto::referenceMonth)
      .containsExactly(YearMonth.of(2026, 8), YearMonth.of(2026, 9), YearMonth.of(2026, 10));
}
```

- [ ] **Step 3: Implement statement allocation**

Implement:

```java
public YearMonth firstStatementMonth(LocalDate purchaseDate, int closingDay) {
  if (purchaseDate.getDayOfMonth() > closingDay) {
    return YearMonth.from(purchaseDate).plusMonths(1);
  }
  return YearMonth.from(purchaseDate);
}
```

Create one `card_statement` per card/reference month and one installment per parcel.

- [ ] **Step 4: Write projection test**

```java
@Test
void projectionRejectsPurchaseWhenFutureMonthBudgetTurnsNegative() {
  ProjectionResult result = projectionService.projectCardPurchase(userId,
      new CardPurchaseProjectionRequest(cardId, personId, categoryId, LocalDate.of(2026, 7, 29), new BigDecimal("2400.00"), 4));

  assertThat(result.recommended()).isFalse();
  assertThat(result.reasons()).contains("Projected balance is negative in at least one future month");
}
```

- [ ] **Step 5: Implement projection service**

`ProjectionService.projectCardPurchase` must calculate monthly installment impact, existing card installments, recurring/fixed transactions, monthly budgets, card limit usage, and return reasons:

```java
public record CardPurchaseProjectionResult(
    boolean recommended,
    BigDecimal availableLimitAfterPurchase,
    List<MonthlyImpactDto> months,
    List<String> reasons
) {}
```

- [ ] **Step 6: Add Angular card and projection screens**

Cards page must manage cards, show open statements, show future installments, create purchases, and run simulation without saving. The simulation result must show recommendation, affected months, total fatura by month, available limit after purchase, and reasons.

- [ ] **Step 7: Verify**

```bash
cd backend
mvn test
cd ../frontend
npm test
npm run build
```

- [ ] **Step 8: Commit**

```bash
git add backend frontend
git commit -m "feat: add credit cards and projections"
```

---

### Task 7: Budgets and Dashboard Summary

**Files:**
- Create: `backend/src/main/java/br/com/ghsx/cash/budgets/*`
- Create: `backend/src/main/java/br/com/ghsx/cash/dashboard/*`
- Create: `backend/src/main/resources/db/migration/V6__budgets.sql`
- Create: `frontend/src/app/features/budgets/*`
- Create: `frontend/src/app/features/dashboard/*`
- Test: budget service tests and dashboard controller integration tests.

**Interfaces:**
- Produces: `PUT /api/budgets/{month}`.
- Produces: `GET /api/budgets/{month}`.
- Produces: `GET /api/dashboard?month=2026-07&personId=...`.
- Produces: `DashboardSummaryDto`.

- [ ] **Step 1: Add budget migration**

```sql
create table budgets (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  person_id uuid not null references persons(id),
  category_id uuid not null references categories(id),
  reference_month date not null,
  planned_amount numeric(19,2) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique(user_id, person_id, category_id, reference_month)
);
```

- [ ] **Step 2: Write budget comparison test**

```java
@Test
void calculatesCommittedBudgetFromTransactionsAndInstallments() {
  BudgetSummary summary = budgetService.summary(userId, personId, YearMonth.of(2026, 7));
  assertThat(summary.categories()).anySatisfy(category -> {
    assertThat(category.planned()).isEqualByComparingTo("1000.00");
    assertThat(category.committed()).isEqualByComparingTo("750.00");
  });
}
```

- [ ] **Step 3: Implement budget service**

Budget service must upsert monthly category values and calculate planned, realized, projected installments, available amount, and exceeded flag.

- [ ] **Step 4: Implement dashboard summary**

`DashboardSummaryDto` fields:

```java
public record DashboardSummaryDto(
    BigDecimal consolidatedBalance,
    BigDecimal monthIncome,
    BigDecimal monthExpenses,
    BigDecimal projectedMonthExpenses,
    List<CardStatementSummaryDto> upcomingStatements,
    List<BudgetAlertDto> alerts,
    BigDecimal investmentEquity
) {}
```

- [ ] **Step 5: Add Angular dashboard**

Dashboard must show saldo consolidado, fluxo do mes, faturas proximas, orcamento comprometido, patrimonio, alertas, and action buttons for new expense, new income, card purchase, and import.

- [ ] **Step 6: Verify**

```bash
cd backend
mvn test
cd ../frontend
npm test
npm run build
```

- [ ] **Step 7: Commit**

```bash
git add backend frontend
git commit -m "feat: add budgets and dashboard"
```

---

### Task 8: Investments by Movements

**Files:**
- Create: `backend/src/main/java/br/com/ghsx/cash/investments/*`
- Create: `backend/src/main/resources/db/migration/V7__investments.sql`
- Create: `frontend/src/app/features/investments/*`
- Test: investment position tests.

**Interfaces:**
- Produces: `POST /api/investments/assets`.
- Produces: `POST /api/investments/assets/{assetId}/movements`.
- Produces: `GET /api/investments/positions?personId=...`.
- Produces: `InvestmentPositionDto(UUID assetId, BigDecimal quantity, BigDecimal averageCost, BigDecimal currentValue)`.

- [ ] **Step 1: Add migration**

```sql
create table investment_assets (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  person_id uuid not null references persons(id),
  symbol varchar(40) not null,
  name varchar(160) not null,
  type varchar(40) not null,
  current_unit_price numeric(19,6),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table investment_movements (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  asset_id uuid not null references investment_assets(id),
  type varchar(40) not null,
  movement_date date not null,
  quantity numeric(19,8),
  unit_price numeric(19,6),
  gross_amount numeric(19,2) not null,
  fees numeric(19,2) not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
```

- [ ] **Step 2: Write position calculation test**

```java
@Test
void calculatesPositionFromBuySellAndDividends() {
  InvestmentPositionDto position = investmentService.position(userId, assetId);
  assertThat(position.quantity()).isEqualByComparingTo("8.00000000");
  assertThat(position.averageCost()).isEqualByComparingTo("105.00");
  assertThat(position.currentValue()).isEqualByComparingTo("960.00");
}
```

- [ ] **Step 3: Implement movement rules**

BUY increases quantity and total cost. SELL decreases quantity and records realized result. DIVIDEND and INCOME create financial events for reporting but do not change quantity. FEE reduces result and increases acquisition cost when attached to BUY.

- [ ] **Step 4: Add Angular investments page**

Page must show asset list, position, quantity, average cost, current unit price, current value, movement history, and forms for buy, sell, dividend/income, and fee.

- [ ] **Step 5: Verify**

```bash
cd backend
mvn test
cd ../frontend
npm test
npm run build
```

- [ ] **Step 6: Commit**

```bash
git add backend frontend
git commit -m "feat: add investment movements"
```

---

### Task 9: CSV and OFX Import

**Files:**
- Create: `backend/src/main/java/br/com/ghsx/cash/imports/*`
- Create: `backend/src/main/resources/db/migration/V8__imports.sql`
- Create: `frontend/src/app/features/imports/*`
- Test: CSV parser, OFX parser, deduplication service, import controller integration.

**Interfaces:**
- Produces: `POST /api/imports/upload`.
- Produces: `POST /api/imports/{batchId}/confirm`.
- Produces: `ImportPreviewDto(UUID batchId, List<ImportItemDto> items)`.

- [ ] **Step 1: Add migration**

```sql
create table import_batches (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  account_id uuid references accounts(id),
  file_name varchar(255) not null,
  file_type varchar(20) not null,
  status varchar(40) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table import_items (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references users(id),
  batch_id uuid not null references import_batches(id),
  transaction_id uuid references transactions(id),
  occurred_on date not null,
  description varchar(255) not null,
  normalized_description varchar(255) not null,
  amount numeric(19,2) not null,
  duplicate_candidate boolean not null default false,
  status varchar(40) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
```

- [ ] **Step 2: Write CSV parser test**

```java
@Test
void parsesMappedCsvRows() {
  CsvMapping mapping = new CsvMapping("Data", "Historico", "Valor");
  List<ParsedImportItem> items = csvImportParser.parse(csvBytes, mapping);
  assertThat(items).singleElement().satisfies(item -> {
    assertThat(item.date()).isEqualTo(LocalDate.of(2026, 7, 29));
    assertThat(item.description()).isEqualTo("Mercado");
    assertThat(item.amount()).isEqualByComparingTo("-120.45");
  });
}
```

- [ ] **Step 3: Write deduplication test**

```java
@Test
void marksDuplicateWhenDateAmountDescriptionAndAccountMatch() {
  ImportItemDto item = importService.preview(userId, accountId, file).items().getFirst();
  assertThat(item.duplicateCandidate()).isTrue();
}
```

- [ ] **Step 4: Implement parsers**

CSV parser uses user-provided column mapping. OFX parser reads posted transactions with date, memo/name, and amount. Both produce:

```java
public record ParsedImportItem(LocalDate date, String description, BigDecimal amount) {}
```

- [ ] **Step 5: Implement preview and confirm**

Preview creates `import_batch` and `import_items` with status `PENDING`, then flags duplicates. Confirm converts selected non-duplicate items into `transactions` and marks item status `IMPORTED`; ignored items become `IGNORED`.

- [ ] **Step 6: Add Angular import wizard**

Wizard screens: upload, CSV mapping when file type is CSV, review table, category/account assignment, duplicate warning, confirm result.

- [ ] **Step 7: Verify**

```bash
cd backend
mvn test
cd ../frontend
npm test
npm run build
```

- [ ] **Step 8: Commit**

```bash
git add backend frontend
git commit -m "feat: add csv and ofx imports"
```

---

### Task 10: Responsive Shell, Auth UI, PWA, and Reports

**Files:**
- Create: `frontend/src/app/layout/*`
- Create: `frontend/src/app/features/auth/*`
- Create: `frontend/src/app/features/reports/*`
- Modify: `frontend/src/app/app.routes.ts`
- Modify: `frontend/src/manifest.webmanifest`
- Modify: `frontend/src/styles.scss`
- Test: frontend unit tests for guards and API interceptors.

**Interfaces:**
- Consumes: all backend API endpoints from earlier tasks.
- Produces: authenticated app shell with route guard and token interceptor.
- Produces: PWA manifest and responsive layout.

- [ ] **Step 1: Add auth API client**

```ts
export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  email: string;
  twoFactorEnabled: boolean;
}
```

- [ ] **Step 2: Add token interceptor**

```ts
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = inject(AuthStore).accessToken();
  const authReq = token
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;
  return next(authReq);
};
```

- [ ] **Step 3: Add route guard**

```ts
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthStore);
  const router = inject(Router);
  return auth.isAuthenticated() ? true : router.createUrlTree(['/login']);
};
```

- [ ] **Step 4: Build responsive app shell**

Use a left sidebar on desktop and bottom navigation on mobile. Navigation items: Dashboard, Transacoes, Cartoes, Orcamento, Investimentos, Importacao, Relatorios, Configuracoes.

- [ ] **Step 5: Add reports page**

Reports page must show monthly cash flow, expenses by category, statement totals, and investment equity using backend dashboard/report endpoints. Use tables and compact charts; avoid marketing-style hero sections.

- [ ] **Step 6: Add PWA manifest**

Set app name `GHSX Cash`, short name `Cash`, display `standalone`, theme color `#101820`, and start URL `/`.

- [ ] **Step 7: Verify desktop and mobile layouts**

Run:

```bash
cd frontend
npm run build
npm test
```

Open the app at desktop width and mobile width. Confirm no button text overflows, navigation remains usable, and dashboard cards do not overlap.

- [ ] **Step 8: Commit**

```bash
git add frontend
git commit -m "feat: add responsive shell and reports"
```

---

### Task 11: End-to-End Verification and Documentation

**Files:**
- Modify: `README.md`
- Create: `docs/architecture.md`
- Create: `docs/manual-test-script.md`
- Create: `backend/src/test/java/br/com/ghsx/cash/FinancialFlowIT.java`

**Interfaces:**
- Consumes: completed backend and frontend.
- Produces: documented local setup and manual validation script.

- [ ] **Step 1: Write financial flow integration test**

```java
@Test
void completeFinancialFlowProducesExpectedDashboard() {
  UUID userId = testUser();
  UUID personId = createPerson(userId, "Eu");
  UUID accountId = createAccount(userId, personId, "Conta Corrente", "1000.00");
  UUID cardId = createCard(userId, personId, "Nubank", "5000.00", 10, 20);

  createIncome(userId, personId, accountId, "Salario", "5000.00", LocalDate.of(2026, 7, 5));
  createExpense(userId, personId, accountId, "Mercado", "500.00", LocalDate.of(2026, 7, 7));
  createCardPurchase(userId, personId, cardId, "Notebook", "3000.00", 3, LocalDate.of(2026, 7, 29));

  DashboardSummaryDto dashboard = dashboardService.summary(userId, YearMonth.of(2026, 8), personId);

  assertThat(dashboard.upcomingStatements()).isNotEmpty();
  assertThat(dashboard.projectedMonthExpenses()).isGreaterThan(new BigDecimal("0.00"));
}
```

- [ ] **Step 2: Document local setup**

`README.md` must include:

```markdown
## Local Development

1. Start Postgres: `docker compose up -d postgres`
2. Run backend: `cd backend && mvn spring-boot:run`
3. Run frontend: `cd frontend && npm install && npm start`
4. Open Angular at `http://localhost:4200`
5. Backend API runs at `http://localhost:8080/api`
```

- [ ] **Step 3: Document architecture**

`docs/architecture.md` must explain the modular monolith, backend financial rule ownership, Angular feature modules, Postgres/Flyway migrations, and future path to SaaS through `workspace_id` or `tenant_id`.

- [ ] **Step 4: Document manual test script**

`docs/manual-test-script.md` must include these checks:

```markdown
1. Register and log in.
2. Create person "Eu".
3. Create checking account with initial balance 1000.00.
4. Create categories Salario, Mercado, Tecnologia.
5. Add income of 5000.00.
6. Add expense of 500.00.
7. Create card with limit 5000.00, closing day 10, due day 20.
8. Simulate purchase of 3000.00 in 3 installments.
9. Confirm the simulation explains affected invoices and recommendation.
10. Save the purchase.
11. Import a CSV with one duplicate row and one new row.
12. Confirm duplicate warning appears before saving.
13. Register one investment asset and one buy movement.
14. Open dashboard and confirm balance, statements, budget, and investments are visible.
```

- [ ] **Step 5: Run full verification**

```bash
docker compose up -d postgres
cd backend
mvn test
cd ../frontend
npm test
npm run build
```

Expected: all backend tests pass, frontend tests pass, frontend production build succeeds.

- [ ] **Step 6: Commit**

```bash
git add README.md docs backend frontend
git commit -m "docs: add verification and architecture notes"
```

---

## Self-Review

Spec coverage:

- Web/PWA, Angular 21, Spring Boot, Postgres: Tasks 1 and 10.
- Auth with e-mail/senha and optional 2FA foundation: Task 3 creates auth and stores 2FA state; enabling OTP UI/API can be a follow-up after core login works.
- Pessoas, contas, categorias: Task 4.
- Transacoes and transferencias: Task 5.
- Cartoes, faturas, parcelas, simulacao de compra: Task 6.
- Orcamento: Task 7.
- Investimentos por movimentacoes: Task 8.
- CSV/OFX import with duplicate prevention: Task 9.
- Dashboard and reports: Tasks 7 and 10.
- Quality, migration, tests, docs: Tasks 1, 2, and 11.

Intentional scope controls:

- No Open Finance implementation.
- No automatic investment quotes.
- No SaaS billing or tenant enforcement.
- No native Android implementation.
- No complex collaboration permissions.

Type consistency:

- Monetary values use `BigDecimal` in backend DTOs/entities and decimal `numeric` columns in Postgres.
- All domain tables include `user_id` for private online operation and future SaaS evolution.
- Frontend feature names mirror backend domains.
