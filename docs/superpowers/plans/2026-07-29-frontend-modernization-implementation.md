# Frontend Modernization Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Modernize the existing Angular 21 frontend with PrimeNG free components and Tailwind CSS while preserving current business flows and backend API contracts.

**Architecture:** Keep the current standalone Angular page components and API services. Add PrimeNG as the component layer, Tailwind as the layout and utility layer, and small shared UI components only where they remove repeated page markup.

**Tech Stack:** Angular 21, TypeScript 5.9, Reactive Forms, PrimeNG 21, PrimeUI Aura theme, PrimeIcons, Tailwind CSS 4, tailwindcss-primeui, SCSS.

## Global Constraints

- Scope covers login, shell principal, navegacao, formularios e listas das telas atuais.
- Do not create new financial modules.
- Do not alter API contracts, DTOs, backend rules, backend code, database code, authentication interceptors, or route guards.
- Use PrimeNG gratuito as the main component library.
- Use Tailwind CSS for layout, spacing, responsiveness, and visual refinement.
- Keep Reactive Forms in all existing forms.
- Preserve login, people, accounts, transactions, cards, purchase simulation, card purchase save, and categories behavior.
- Use a modern financial app style, not a landing page.
- Avoid hero sections, decorative illustrations, and promotional layout.
- Run `npm run build` in `frontend` before completion.

---

## File Structure

Modify these existing files:

- `frontend/package.json`: add PrimeNG, PrimeIcons, PrimeUI theme, Tailwind, PostCSS, and PrimeUI Tailwind integration dependencies.
- `frontend/package-lock.json`: update dependency lockfile through `npm install`.
- `frontend/angular.json`: revise production bundle budgets after adding the UI library.
- `frontend/src/styles.scss`: import Tailwind and `tailwindcss-primeui`; define global app tokens and PrimeNG-friendly base styles.
- `frontend/src/app/app.config.ts`: configure `providePrimeNG` with the Aura preset.
- `frontend/src/app/app.html`: replace the basic shell markup with a modern responsive application shell.
- `frontend/src/app/app.scss`: style the shell and route navigation.
- `frontend/src/app/features/shared/form-page.scss`: replace the prototype form/table styles with reusable page layout styles that coexist with Tailwind and PrimeNG.
- `frontend/src/app/features/auth/login-page.component.ts`: migrate login form controls and actions to PrimeNG.
- `frontend/src/app/features/people/people-page.component.ts`: migrate form, error, empty state, and list table to PrimeNG.
- `frontend/src/app/features/accounts/accounts-page.component.ts`: migrate form, select inputs, error, empty state, and list table to PrimeNG.
- `frontend/src/app/features/transactions/transactions-page.component.ts`: migrate transaction form and table to PrimeNG while preserving conditional transfer/category fields.
- `frontend/src/app/features/cards/cards-page.component.ts`: migrate card form, purchase simulation form, projection result, error, empty state, and cards table to PrimeNG.
- `frontend/src/app/features/settings/categories-page.component.ts`: migrate category form and table to PrimeNG.

Create these files:

- `frontend/.postcssrc.json`: register Tailwind's PostCSS plugin.
- `frontend/src/app/shared/ui/page-header.component.ts`: standalone reusable page heading component.
- `frontend/src/app/shared/ui/empty-state.component.ts`: standalone reusable empty-state component.

No backend files are modified by this plan.

---

### Task 1: Install and Configure PrimeNG and Tailwind

**Files:**
- Modify: `frontend/package.json`
- Modify: `frontend/package-lock.json`
- Modify: `frontend/angular.json`
- Modify: `frontend/src/app/app.config.ts`
- Modify: `frontend/src/styles.scss`
- Create: `frontend/.postcssrc.json`

**Interfaces:**
- Produces: Tailwind classes available in Angular templates.
- Produces: PrimeNG theme tokens available globally.
- Produces: Angular standalone components able to import PrimeNG modules one component at a time.

- [ ] **Step 1: Install dependencies**

Run from `frontend`:

```bash
npm install primeng @primeuix/themes primeicons tailwindcss @tailwindcss/postcss postcss tailwindcss-primeui
```

Expected: `package.json` and `package-lock.json` include the new dependencies.

- [ ] **Step 2: Add PostCSS configuration**

Create `frontend/.postcssrc.json`:

```json
{
  "plugins": {
    "@tailwindcss/postcss": {}
  }
}
```

- [ ] **Step 3: Configure PrimeNG provider**

Modify `frontend/src/app/app.config.ts` so the final file has this provider setup:

```ts
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { providePrimeNG } from 'primeng/config';
import Aura from '@primeuix/themes/aura';

import { routes } from './app.routes';
import { authInterceptor } from './core/auth/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(withInterceptors([authInterceptor])),
    provideRouter(routes),
    providePrimeNG({
      theme: {
        preset: Aura,
        options: {
          cssLayer: {
            name: 'primeng',
            order: 'theme, base, primeng',
          },
        },
      },
    }),
  ],
};
```

- [ ] **Step 4: Add Tailwind imports and app base styles**

Replace `frontend/src/styles.scss` with:

```scss
@import "tailwindcss";
@import "tailwindcss-primeui";
@import "primeicons/primeicons.css";

:root {
  color-scheme: light;
  --app-bg: #f6f8fb;
  --app-surface: #ffffff;
  --app-border: #d9e2ec;
  --app-text: #172033;
  --app-muted: #64748b;
}

* {
  box-sizing: border-box;
}

html,
body {
  min-height: 100%;
  margin: 0;
}

body {
  background: var(--app-bg);
  color: var(--app-text);
  font-family: Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
}

a {
  color: inherit;
}

.p-component {
  font-family: inherit;
}
```

- [ ] **Step 5: Revise production bundle budgets**

Modify `frontend/angular.json` production budgets:

```json
{
  "type": "initial",
  "maximumWarning": "1.2MB",
  "maximumError": "2MB"
},
{
  "type": "anyComponentStyle",
  "maximumWarning": "8kB",
  "maximumError": "16kB"
}
```

- [ ] **Step 6: Verify configuration build**

Run from `frontend`:

```bash
npm run build
```

Expected: Angular production build succeeds. If it fails with missing CSS import or PostCSS errors, fix the exact import/configuration error before continuing.

- [ ] **Step 7: Commit**

```bash
git add frontend/package.json frontend/package-lock.json frontend/angular.json frontend/.postcssrc.json frontend/src/app/app.config.ts frontend/src/styles.scss
git commit -m "chore: add PrimeNG and Tailwind"
```

---

### Task 2: Build Shared Page Primitives and Base Page Styles

**Files:**
- Create: `frontend/src/app/shared/ui/page-header.component.ts`
- Create: `frontend/src/app/shared/ui/empty-state.component.ts`
- Modify: `frontend/src/app/features/shared/form-page.scss`

**Interfaces:**
- Produces: `PageHeaderComponent` with required inputs `title` and `description`.
- Produces: `EmptyStateComponent` with required inputs `title` and `description`.
- Produces: shared CSS classes `.page`, `.page-surface`, `.form-grid`, `.field`, `.table-wrap`, `.actions`, `.projection-list`.

- [ ] **Step 1: Add reusable page header**

Create `frontend/src/app/shared/ui/page-header.component.ts`:

```ts
import { Component, input } from '@angular/core';

@Component({
  selector: 'app-page-header',
  template: `
    <header class="grid gap-1">
      <p class="m-0 text-xs font-semibold uppercase tracking-wide text-primary">GHSX Cash</p>
      <h1 class="m-0 text-2xl font-semibold text-surface-950 sm:text-3xl">{{ title() }}</h1>
      <p class="m-0 max-w-3xl text-sm leading-6 text-muted-color">{{ description() }}</p>
    </header>
  `,
})
export class PageHeaderComponent {
  readonly title = input.required<string>();
  readonly description = input.required<string>();
}
```

- [ ] **Step 2: Add reusable empty state**

Create `frontend/src/app/shared/ui/empty-state.component.ts`:

```ts
import { Component, input } from '@angular/core';

@Component({
  selector: 'app-empty-state',
  template: `
    <div class="grid min-h-32 place-items-center rounded-md border border-dashed border-surface-300 bg-surface-50 px-4 py-8 text-center">
      <div class="grid max-w-md gap-1">
        <strong class="text-sm font-semibold text-surface-900">{{ title() }}</strong>
        <span class="text-sm text-muted-color">{{ description() }}</span>
      </div>
    </div>
  `,
})
export class EmptyStateComponent {
  readonly title = input.required<string>();
  readonly description = input.required<string>();
}
```

- [ ] **Step 3: Replace shared page SCSS**

Replace `frontend/src/app/features/shared/form-page.scss`:

```scss
:host {
  display: block;
}

.page {
  display: grid;
  gap: 1.25rem;
  max-width: 1180px;
}

.page-surface {
  background: var(--app-surface);
  border: 1px solid var(--app-border);
  border-radius: 8px;
  box-shadow: 0 10px 30px rgb(15 23 42 / 0.04);
  padding: 1rem;
}

.form-grid {
  display: grid;
  gap: 1rem;
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.field {
  display: grid;
  gap: 0.4rem;
}

.field span {
  color: #334155;
  font-size: 0.8125rem;
  font-weight: 600;
}

.actions {
  align-items: end;
  display: flex;
  gap: 0.5rem;
}

.table-wrap {
  overflow-x: auto;
}

.projection-list {
  margin: 0;
  padding-left: 1.1rem;
}

@media (max-width: 980px) {
  .form-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .page-surface {
    padding: 0.875rem;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .actions {
    align-items: stretch;
    flex-direction: column;
  }
}
```

- [ ] **Step 4: Verify TypeScript compilation**

Run from `frontend`:

```bash
npm run build
```

Expected: build succeeds and both shared components compile.

- [ ] **Step 5: Commit**

```bash
git add frontend/src/app/shared/ui frontend/src/app/features/shared/form-page.scss
git commit -m "feat: add shared page UI primitives"
```

---

### Task 3: Modernize the Application Shell

**Files:**
- Modify: `frontend/src/app/app.html`
- Modify: `frontend/src/app/app.scss`

**Interfaces:**
- Consumes: existing Angular routes from `frontend/src/app/app.routes.ts`.
- Produces: desktop sidebar and compact mobile navigation with the existing route paths.

- [ ] **Step 1: Replace shell template**

Replace `frontend/src/app/app.html`:

```html
<main class="app-shell">
  <aside class="sidebar" aria-label="Navegacao principal">
    <a class="brand" routerLink="/people" aria-label="GHSX Cash">
      <span class="brand-mark">G</span>
      <span>
        <strong>GHSX Cash</strong>
        <small>Controle financeiro</small>
      </span>
    </a>

    <nav class="nav-list">
      <a routerLink="/people" routerLinkActive="active">
        <i class="pi pi-users" aria-hidden="true"></i>
        <span>Pessoas</span>
      </a>
      <a routerLink="/accounts" routerLinkActive="active">
        <i class="pi pi-wallet" aria-hidden="true"></i>
        <span>Contas</span>
      </a>
      <a routerLink="/transactions" routerLinkActive="active">
        <i class="pi pi-arrow-right-arrow-left" aria-hidden="true"></i>
        <span>Transacoes</span>
      </a>
      <a routerLink="/cards" routerLinkActive="active">
        <i class="pi pi-credit-card" aria-hidden="true"></i>
        <span>Cartoes</span>
      </a>
      <a routerLink="/settings/categories" routerLinkActive="active">
        <i class="pi pi-tags" aria-hidden="true"></i>
        <span>Categorias</span>
      </a>
      <a routerLink="/login" routerLinkActive="active">
        <i class="pi pi-sign-in" aria-hidden="true"></i>
        <span>Login</span>
      </a>
    </nav>
  </aside>

  <section class="content">
    <router-outlet />
  </section>
</main>
```

- [ ] **Step 2: Replace shell styles**

Replace `frontend/src/app/app.scss`:

```scss
:host {
  display: block;
  min-height: 100vh;
}

.app-shell {
  display: grid;
  grid-template-columns: 260px minmax(0, 1fr);
  min-height: 100vh;
}

.sidebar {
  background: #101820;
  border-right: 1px solid rgb(255 255 255 / 0.08);
  color: #fff;
  display: grid;
  grid-template-rows: auto 1fr;
  gap: 1.5rem;
  padding: 1.25rem;
}

.brand {
  align-items: center;
  color: #fff;
  display: flex;
  gap: 0.75rem;
  text-decoration: none;
}

.brand-mark {
  align-items: center;
  background: #2dd4bf;
  border-radius: 8px;
  color: #0f172a;
  display: inline-flex;
  font-weight: 800;
  height: 2.5rem;
  justify-content: center;
  width: 2.5rem;
}

.brand strong,
.brand small {
  display: block;
}

.brand strong {
  font-size: 1rem;
}

.brand small {
  color: #9fb0c3;
  font-size: 0.75rem;
  margin-top: 0.1rem;
}

.nav-list {
  display: grid;
  align-content: start;
  gap: 0.35rem;
}

.nav-list a {
  align-items: center;
  border-radius: 8px;
  color: #d8e1ea;
  display: flex;
  gap: 0.7rem;
  min-height: 2.65rem;
  padding: 0.65rem 0.75rem;
  text-decoration: none;
}

.nav-list a.active,
.nav-list a:hover {
  background: rgb(255 255 255 / 0.1);
  color: #fff;
}

.content {
  min-width: 0;
  padding: 1.5rem;
}

@media (max-width: 760px) {
  .app-shell {
    grid-template-columns: 1fr;
  }

  .sidebar {
    gap: 0.9rem;
    padding: 1rem;
  }

  .nav-list {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .nav-list a {
    justify-content: center;
  }

  .nav-list a span {
    display: none;
  }

  .content {
    padding: 1rem;
  }
}
```

- [ ] **Step 3: Verify shell build**

Run from `frontend`:

```bash
npm run build
```

Expected: build succeeds and PrimeIcons classes do not cause template errors.

- [ ] **Step 4: Commit**

```bash
git add frontend/src/app/app.html frontend/src/app/app.scss
git commit -m "feat: modernize app shell"
```

---

### Task 4: Modernize Login, People, Accounts, and Categories Pages

**Files:**
- Modify: `frontend/src/app/features/auth/login-page.component.ts`
- Modify: `frontend/src/app/features/people/people-page.component.ts`
- Modify: `frontend/src/app/features/accounts/accounts-page.component.ts`
- Modify: `frontend/src/app/features/settings/categories-page.component.ts`

**Interfaces:**
- Consumes: `PageHeaderComponent`, `EmptyStateComponent`.
- Consumes PrimeNG modules: `ButtonModule`, `InputTextModule`, `SelectModule`, `MessageModule`, `TableModule`.
- Produces: unchanged public component class names and unchanged route targets.

- [ ] **Step 1: Add PrimeNG imports to login page**

In `frontend/src/app/features/auth/login-page.component.ts`, add:

```ts
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';
```

Set component imports:

```ts
imports: [CommonModule, ReactiveFormsModule, ButtonModule, InputTextModule, MessageModule, PageHeaderComponent],
```

- [ ] **Step 2: Replace login template**

Use this template content inside the component:

```html
<section class="page max-w-xl">
  <app-page-header
    [title]="mode() === 'login' ? 'Login' : 'Criar conta'"
    description="Acesse sua area financeira para carregar e salvar seus dados."
  />

  <form class="page-surface form-grid !grid-cols-1" [formGroup]="form" (ngSubmit)="submit()">
    <label class="field">
      <span>E-mail</span>
      <input pInputText type="email" formControlName="email" autocomplete="email" />
    </label>
    <label class="field">
      <span>Senha</span>
      <input pInputText type="password" formControlName="password" autocomplete="current-password" />
    </label>
    <div class="actions">
      <p-button
        type="submit"
        [label]="mode() === 'login' ? 'Entrar' : 'Cadastrar'"
        [loading]="loading()"
        [disabled]="form.invalid || loading()"
      />
      <p-button
        type="button"
        severity="secondary"
        [outlined]="true"
        [label]="mode() === 'login' ? 'Criar conta' : 'Ja tenho conta'"
        (onClick)="toggleMode()"
      />
    </div>
  </form>

  <p-message *ngIf="error()" severity="error" [text]="error() ?? ''" />
</section>
```

- [ ] **Step 3: Add imports to people page**

Add imports:

```ts
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { TableModule } from 'primeng/table';
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';
```

Set component imports:

```ts
imports: [
  CommonModule,
  ReactiveFormsModule,
  ButtonModule,
  InputTextModule,
  MessageModule,
  TableModule,
  EmptyStateComponent,
  PageHeaderComponent,
],
```

- [ ] **Step 4: Replace people template**

Use this template content:

```html
<section class="page">
  <app-page-header title="Pessoas" description="Cadastre as pessoas cujo dinheiro sera acompanhado por voce." />

  <form class="page-surface form-grid" [formGroup]="form" (ngSubmit)="create()">
    <label class="field">
      <span>Nome</span>
      <input pInputText formControlName="name" />
    </label>
    <label class="field">
      <span>Relacao</span>
      <input pInputText formControlName="relation" />
    </label>
    <div class="actions">
      <p-button type="submit" label="Salvar" [loading]="loading()" [disabled]="form.invalid || loading()" />
    </div>
  </form>

  <p-message *ngIf="error()" severity="error" [text]="error() ?? ''" />

  <section class="page-surface">
    <p-table *ngIf="people().length; else empty" [value]="people()" responsiveLayout="scroll">
      <ng-template pTemplate="header">
        <tr><th>Nome</th><th>Relacao</th><th>Status</th></tr>
      </ng-template>
      <ng-template pTemplate="body" let-person>
        <tr>
          <td>{{ person.name }}</td>
          <td>{{ person.relation || '-' }}</td>
          <td>{{ person.active ? 'Ativa' : 'Inativa' }}</td>
        </tr>
      </ng-template>
    </p-table>
    <ng-template #empty>
      <app-empty-state title="Nenhuma pessoa cadastrada" description="Cadastre uma pessoa para comecar a organizar as contas." />
    </ng-template>
  </section>
</section>
```

- [ ] **Step 5: Modernize accounts and categories with the same exact pattern**

For `accounts-page.component.ts`, add `SelectModule` in addition to the modules used by people. Replace native selects with:

```html
<p-select formControlName="type" [options]="accountTypes" optionLabel="label" optionValue="value" />
```

Add this readonly property to `AccountsPageComponent`:

```ts
protected readonly accountTypes = [
  { label: 'Conta corrente', value: 'CHECKING' },
  { label: 'Carteira', value: 'WALLET' },
  { label: 'Poupanca', value: 'SAVINGS' },
  { label: 'Corretora', value: 'BROKERAGE' },
  { label: 'Outra', value: 'OTHER' },
];
```

For dynamic people options, use:

```html
<p-select
  formControlName="personId"
  [options]="people()"
  optionLabel="name"
  optionValue="id"
  placeholder="Selecione"
/>
```

For `categories-page.component.ts`, add:

```ts
protected readonly categoryTypes = [
  { label: 'Receita', value: 'INCOME' },
  { label: 'Despesa', value: 'EXPENSE' },
  { label: 'Investimento', value: 'INVESTMENT' },
];
```

Use:

```html
<p-select formControlName="type" [options]="categoryTypes" optionLabel="label" optionValue="value" />
```

- [ ] **Step 6: Verify these pages compile**

Run from `frontend`:

```bash
npm run build
```

Expected: build succeeds with no unknown PrimeNG element errors and no template type errors.

- [ ] **Step 7: Commit**

```bash
git add frontend/src/app/features/auth/login-page.component.ts frontend/src/app/features/people/people-page.component.ts frontend/src/app/features/accounts/accounts-page.component.ts frontend/src/app/features/settings/categories-page.component.ts
git commit -m "feat: modernize core management pages"
```

---

### Task 5: Modernize Transactions and Cards Pages

**Files:**
- Modify: `frontend/src/app/features/transactions/transactions-page.component.ts`
- Modify: `frontend/src/app/features/cards/cards-page.component.ts`

**Interfaces:**
- Consumes: `PageHeaderComponent`, `EmptyStateComponent`.
- Consumes PrimeNG modules: `ButtonModule`, `InputTextModule`, `SelectModule`, `MessageModule`, `TableModule`.
- Produces: unchanged transaction create behavior and unchanged card purchase simulation/save behavior.

- [ ] **Step 1: Add shared and PrimeNG imports to transactions page**

Add:

```ts
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';
```

Set component imports to include the modules and shared components.

- [ ] **Step 2: Add transactions option arrays**

Inside `TransactionsPageComponent`, add:

```ts
protected readonly transactionModes = [
  { label: 'Receita', value: 'INCOME' },
  { label: 'Despesa', value: 'EXPENSE' },
  { label: 'Transferencia', value: 'TRANSFER' },
];

protected readonly transactionStatuses = [
  { label: 'Realizada', value: 'REALIZED' },
  { label: 'Prevista', value: 'PLANNED' },
];
```

- [ ] **Step 3: Replace transactions form controls**

Use `p-select` for mode, person, account, category, destination account, and status. Use `pInputText` for month, amount, date, and description:

```html
<p-select formControlName="mode" [options]="transactionModes" optionLabel="label" optionValue="value" />
<p-select formControlName="personId" [options]="people()" optionLabel="name" optionValue="id" placeholder="Selecione" />
<p-select formControlName="accountId" [options]="accounts()" optionLabel="name" optionValue="id" placeholder="Selecione" />
<p-select formControlName="categoryId" [options]="categories()" optionLabel="name" optionValue="id" placeholder="Sem categoria" [showClear]="true" />
<p-select formControlName="toAccountId" [options]="accounts()" optionLabel="name" optionValue="id" placeholder="Selecione" />
<p-select formControlName="status" [options]="transactionStatuses" optionLabel="label" optionValue="value" />
```

Keep these native input types with `pInputText`:

```html
<input pInputText type="month" formControlName="month" (change)="load()" />
<input pInputText type="number" step="0.01" formControlName="amount" />
<input pInputText type="date" formControlName="date" />
<input pInputText formControlName="description" />
```

- [ ] **Step 4: Replace transactions table**

Use:

```html
<p-table *ngIf="transactions().length; else empty" [value]="transactions()" responsiveLayout="scroll">
  <ng-template pTemplate="header">
    <tr><th>Data</th><th>Descricao</th><th>Tipo</th><th>Status</th><th>Valor</th></tr>
  </ng-template>
  <ng-template pTemplate="body" let-transaction>
    <tr>
      <td>{{ transaction.date }}</td>
      <td>{{ transaction.description }}</td>
      <td>{{ transaction.type }}</td>
      <td>{{ transaction.status }}</td>
      <td>{{ transaction.amount | currency:'BRL' }}</td>
    </tr>
  </ng-template>
</p-table>
```

- [ ] **Step 5: Add shared and PrimeNG imports to cards page**

Add the same PrimeNG/shared imports used by the transactions page.

- [ ] **Step 6: Replace cards page controls and projection result**

Use `p-select` for card, person, and category fields. Use `pInputText` for card name, limit, closing day, due day, description, purchase date, total amount, and installments. Use two `p-button` components for "Simular" and "Salvar compra".

Render the projection result as:

```html
<section class="page-surface" *ngIf="projection() as result">
  <div class="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
    <h2 class="m-0 text-lg font-semibold text-surface-950">
      {{ result.recommended ? 'Compra recomendada' : 'Compra nao recomendada' }}
    </h2>
    <span class="text-sm font-semibold text-muted-color">
      Limite apos compra: {{ result.availableLimitAfterPurchase | currency:'BRL' }}
    </span>
  </div>
  <ul class="projection-list mt-3">
    <li *ngFor="let reason of result.reasons">{{ reason }}</li>
  </ul>
</section>
```

- [ ] **Step 7: Replace cards table**

Use `p-table` with columns `Nome`, `Limite`, `Fechamento`, and `Vencimento`. Use `app-empty-state` with title `Nenhum cartao cadastrado`.

- [ ] **Step 8: Verify complex pages compile**

Run from `frontend`:

```bash
npm run build
```

Expected: build succeeds and conditional `TRANSFER` fields still compile.

- [ ] **Step 9: Commit**

```bash
git add frontend/src/app/features/transactions/transactions-page.component.ts frontend/src/app/features/cards/cards-page.component.ts
git commit -m "feat: modernize transaction and card pages"
```

---

### Task 6: Final Verification and Polish

**Files:**
- Modify only frontend files already touched in Tasks 1 through 5 if verification finds build, layout, or template issues.

**Interfaces:**
- Produces: frontend build passing with modernized PrimeNG/Tailwind UI.
- Produces: manual verification notes for desktop and mobile.

- [ ] **Step 1: Run production build**

Run from `frontend`:

```bash
npm run build
```

Expected: build succeeds with no budget error.

- [ ] **Step 2: Run frontend tests**

Run from `frontend`:

```bash
npm test
```

Expected: tests pass. If the existing generated app test fails because shell text changed, update the assertion to check for `GHSX Cash` or for the router outlet host component instead of the old content.

- [ ] **Step 3: Start local frontend**

Run from `frontend`:

```bash
npm start
```

Expected: Angular dev server starts and prints a local URL, normally `http://localhost:4200`.

- [ ] **Step 4: Manual desktop check**

Open the app at desktop width and verify:

```text
1. Sidebar displays brand and six navigation links.
2. Active navigation state is visible.
3. Login page form controls are PrimeNG styled.
4. People, Accounts, Transactions, Cards, and Categories pages show modern page headers.
5. Form controls align in responsive grids.
6. Tables render with PrimeNG styling.
7. Empty states render without overlapping text.
```

- [ ] **Step 5: Manual mobile check**

Open the app at mobile width and verify:

```text
1. Navigation remains usable.
2. Form fields stack into one column.
3. Button text does not overflow.
4. Tables scroll horizontally instead of breaking layout.
5. Page content does not overlap the shell.
```

- [ ] **Step 6: Stop the dev server**

Stop the `npm start` session with `Ctrl+C`.

- [ ] **Step 7: Commit final polish**

If verification required additional edits:

```bash
git add frontend
git commit -m "fix: polish frontend modernization"
```

If no additional edits were needed, do not create an empty commit.

---

## Self-Review

Spec coverage:

- PrimeNG gratuito as the main component library: Tasks 1, 4, and 5.
- Tailwind CSS for layout, spacing, responsiveness, and refinement: Tasks 1, 2, and 3.
- Login, shell, navigation, forms, and lists: Tasks 3, 4, and 5.
- Reactive Forms preserved: Tasks 4 and 5 keep the existing form groups and submit methods.
- Backend/API unchanged: File structure and Global Constraints prohibit backend edits.
- Existing flows preserved: Tasks 4 and 5 keep current methods, APIs, signals, and route component names.
- Bundle budget risk addressed: Task 1 revises Angular budgets and Task 6 verifies production build.
- CSS ordering risk addressed: Task 1 configures PrimeNG CSS layer and imports Tailwind before `tailwindcss-primeui`.
- Desktop and mobile verification: Task 6.

Placeholder scan:

- The plan contains no TBD markers, no open-ended gaps, and no references to future code without an explicit file or snippet.

Type and template consistency:

- Option arrays use string values matching existing form control values: `CHECKING`, `WALLET`, `SAVINGS`, `BROKERAGE`, `OTHER`, `INCOME`, `EXPENSE`, `INVESTMENT`, `TRANSFER`, `REALIZED`, and `PLANNED`.
- Dynamic `p-select` controls use existing DTO properties `id` and `name`.
- Shared components use Angular signal inputs through `input.required<string>()`, compatible with Angular 21.
