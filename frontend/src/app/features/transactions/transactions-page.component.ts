import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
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
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';

@Component({
  selector: 'app-transactions-page',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    ButtonModule,
    InputTextModule,
    MessageModule,
    SelectModule,
    TableModule,
    EmptyStateComponent,
    PageHeaderComponent,
  ],
  template: `
    <section class="page">
      <app-page-header title="Transacoes" description="Lance receitas, despesas e transferencias entre contas." />

      <form class="page-surface form-grid" [formGroup]="form" (ngSubmit)="create()">
        <label class="field">
          <span>Mes</span>
          <input pInputText type="month" formControlName="month" (change)="load()" />
        </label>
        <label class="field">
          <span>Tipo</span>
          <p-select formControlName="mode" [options]="transactionModes" optionLabel="label" optionValue="value" />
        </label>
        <label class="field">
          <span>Pessoa</span>
          <p-select
            formControlName="personId"
            [options]="people()"
            optionLabel="name"
            optionValue="id"
            placeholder="Selecione"
          />
        </label>
        <label class="field">
          <span>Conta</span>
          <p-select
            formControlName="accountId"
            [options]="accounts()"
            optionLabel="name"
            optionValue="id"
            placeholder="Selecione"
          />
        </label>
        <label class="field" *ngIf="form.controls.mode.value !== 'TRANSFER'">
          <span>Categoria</span>
          <p-select
            formControlName="categoryId"
            [options]="categories()"
            optionLabel="name"
            optionValue="id"
            placeholder="Sem categoria"
            [showClear]="true"
          />
        </label>
        <label class="field" *ngIf="form.controls.mode.value === 'TRANSFER'">
          <span>Conta destino</span>
          <p-select
            formControlName="toAccountId"
            [options]="accounts()"
            optionLabel="name"
            optionValue="id"
            placeholder="Selecione"
          />
        </label>
        <label class="field">
          <span>Valor</span>
          <input pInputText type="number" step="0.01" formControlName="amount" />
        </label>
        <label class="field">
          <span>Data</span>
          <input pInputText type="date" formControlName="date" />
        </label>
        <label class="field">
          <span>Descricao</span>
          <input pInputText formControlName="description" />
        </label>
        <label class="field">
          <span>Status</span>
          <p-select formControlName="status" [options]="transactionStatuses" optionLabel="label" optionValue="value" />
        </label>
        <div class="actions">
          <p-button type="submit" label="Salvar" [loading]="loading()" [disabled]="form.invalid || loading()" />
        </div>
      </form>

      <p-message *ngIf="error()" severity="error" [text]="error() ?? ''" />

      <section class="page-surface">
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
        <ng-template #empty>
          <app-empty-state
            title="Nenhuma transacao no mes"
            description="Lance receitas, despesas ou transferencias para o mes selecionado."
          />
        </ng-template>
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
  protected readonly transactionModes = [
    { label: 'Receita', value: 'INCOME' },
    { label: 'Despesa', value: 'EXPENSE' },
    { label: 'Transferencia', value: 'TRANSFER' },
  ];
  protected readonly transactionStatuses = [
    { label: 'Realizada', value: 'REALIZED' },
    { label: 'Prevista', value: 'PLANNED' },
  ];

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
