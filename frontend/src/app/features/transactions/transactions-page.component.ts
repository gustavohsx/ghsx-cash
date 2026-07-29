import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import {
  AccountDto,
  AccountsApi,
  CategoriesApi,
  CategoryDto,
  PeopleApi,
  PersonDto,
  TransactionDto,
  TransactionsApi,
} from '../../core/api/management-api';

@Component({
  selector: 'app-transactions-page',
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="page">
      <header class="page-header">
        <h1>Transacoes</h1>
        <p>Lance receitas, despesas e transferencias entre contas.</p>
      </header>

      <form class="panel form-grid" [formGroup]="form" (ngSubmit)="create()">
        <label>Mes <input type="month" formControlName="month" (change)="load()" /></label>
        <label>Tipo
          <select formControlName="mode">
            <option value="INCOME">Receita</option>
            <option value="EXPENSE">Despesa</option>
            <option value="TRANSFER">Transferencia</option>
          </select>
        </label>
        <label>Pessoa
          <select formControlName="personId">
            <option value="">Selecione</option>
            <option *ngFor="let person of people()" [value]="person.id">{{ person.name }}</option>
          </select>
        </label>
        <label>Conta
          <select formControlName="accountId">
            <option value="">Selecione</option>
            <option *ngFor="let account of accounts()" [value]="account.id">{{ account.name }}</option>
          </select>
        </label>
        <label *ngIf="form.controls.mode.value !== 'TRANSFER'">Categoria
          <select formControlName="categoryId">
            <option value="">Sem categoria</option>
            <option *ngFor="let category of categories()" [value]="category.id">{{ category.name }}</option>
          </select>
        </label>
        <label *ngIf="form.controls.mode.value === 'TRANSFER'">Conta destino
          <select formControlName="toAccountId">
            <option value="">Selecione</option>
            <option *ngFor="let account of accounts()" [value]="account.id">{{ account.name }}</option>
          </select>
        </label>
        <label>Valor <input type="number" step="0.01" formControlName="amount" /></label>
        <label>Data <input type="date" formControlName="date" /></label>
        <label>Descricao <input formControlName="description" /></label>
        <label>Status
          <select formControlName="status">
            <option value="REALIZED">Realizada</option>
            <option value="PLANNED">Prevista</option>
          </select>
        </label>
        <button type="submit" [disabled]="form.invalid || loading()">Salvar</button>
      </form>

      <p class="error" *ngIf="error()">{{ error() }}</p>

      <section class="panel">
        <table *ngIf="transactions().length; else empty">
          <thead><tr><th>Data</th><th>Descricao</th><th>Tipo</th><th>Status</th><th>Valor</th></tr></thead>
          <tbody>
            <tr *ngFor="let transaction of transactions()">
              <td>{{ transaction.date }}</td>
              <td>{{ transaction.description }}</td>
              <td>{{ transaction.type }}</td>
              <td>{{ transaction.status }}</td>
              <td>{{ transaction.amount | currency:'BRL' }}</td>
            </tr>
          </tbody>
        </table>
        <ng-template #empty><p class="empty">Nenhuma transacao no mes selecionado.</p></ng-template>
      </section>
    </section>
  `,
  styleUrl: '../shared/form-page.scss',
})
export class TransactionsPageComponent implements OnInit {
  private readonly transactionsApi = inject(TransactionsApi);
  private readonly peopleApi = inject(PeopleApi);
  private readonly accountsApi = inject(AccountsApi);
  private readonly categoriesApi = inject(CategoriesApi);
  private readonly fb = inject(FormBuilder);

  protected readonly people = signal<PersonDto[]>([]);
  protected readonly accounts = signal<AccountDto[]>([]);
  protected readonly categories = signal<CategoryDto[]>([]);
  protected readonly transactions = signal<TransactionDto[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    month: [new Date().toISOString().slice(0, 7), Validators.required],
    mode: ['EXPENSE' as 'INCOME' | 'EXPENSE' | 'TRANSFER', Validators.required],
    personId: ['', Validators.required],
    accountId: ['', Validators.required],
    categoryId: [''],
    toAccountId: [''],
    amount: [0, Validators.required],
    date: [new Date().toISOString().slice(0, 10), Validators.required],
    description: ['', Validators.required],
    status: ['REALIZED' as 'REALIZED' | 'PLANNED', Validators.required],
  });

  ngOnInit(): void {
    this.peopleApi.listPeople().subscribe({ next: (people) => this.people.set(people) });
    this.accountsApi.listAccounts().subscribe({ next: (accounts) => this.accounts.set(accounts) });
    this.categoriesApi.listCategories().subscribe({ next: (categories) => this.categories.set(categories) });
    this.load();
  }

  protected load(): void {
    this.transactionsApi.listTransactions(this.form.controls.month.value).subscribe({
      next: (transactions) => this.transactions.set(transactions),
      error: () => this.error.set('Nao foi possivel carregar transacoes.'),
    });
  }

  protected create(): void {
    if (this.form.invalid) return;
    this.loading.set(true);
    const value = this.form.getRawValue();
    const request$: Observable<unknown> = value.mode === 'TRANSFER'
      ? this.transactionsApi.createTransfer({
          personId: value.personId,
          fromAccountId: value.accountId,
          toAccountId: value.toAccountId,
          amount: value.amount,
          date: value.date,
          description: value.description,
        })
      : this.transactionsApi.createTransaction({
          personId: value.personId,
          accountId: value.accountId,
          categoryId: value.categoryId || null,
          type: value.mode,
          amount: value.amount,
          date: value.date,
          description: value.description,
          status: value.status,
        });

    request$.subscribe({
      next: () => {
        this.loading.set(false);
        this.form.patchValue({ amount: 0, description: '', categoryId: '', toAccountId: '' });
        this.load();
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Nao foi possivel salvar a transacao.');
      },
    });
  }
}
