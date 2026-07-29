import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { AccountDto, AccountsApi, PeopleApi, PersonDto } from '../../core/api/management-api';
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';

@Component({
  selector: 'app-accounts-page',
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
      <app-page-header title="Contas" description="Organize carteiras, bancos, poupancas e corretoras por pessoa." />

      <form class="page-surface form-grid" [formGroup]="form" (ngSubmit)="create()">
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
          <span>Nome</span>
          <input pInputText formControlName="name" />
        </label>
        <label class="field">
          <span>Tipo</span>
          <p-select formControlName="type" [options]="accountTypes" optionLabel="label" optionValue="value" />
        </label>
        <label class="field">
          <span>Instituicao</span>
          <input pInputText formControlName="institution" />
        </label>
        <label class="field">
          <span>Saldo inicial</span>
          <input pInputText type="number" step="0.01" formControlName="initialBalance" />
        </label>
        <div class="actions">
          <p-button type="submit" label="Salvar" [loading]="loading()" [disabled]="form.invalid || loading()" />
        </div>
      </form>

      <p-message *ngIf="error()" severity="error" [text]="error() ?? ''" />

      <section class="page-surface">
        <p-table *ngIf="accounts().length; else empty" [value]="accounts()" responsiveLayout="scroll">
          <ng-template pTemplate="header">
            <tr><th>Nome</th><th>Tipo</th><th>Instituicao</th><th>Saldo inicial</th></tr>
          </ng-template>
          <ng-template pTemplate="body" let-account>
            <tr>
              <td>{{ account.name }}</td>
              <td>{{ account.type }}</td>
              <td>{{ account.institution || '-' }}</td>
              <td>{{ account.initialBalance | currency:'BRL' }}</td>
            </tr>
          </ng-template>
        </p-table>
        <ng-template #empty>
          <app-empty-state title="Nenhuma conta cadastrada" description="Cadastre uma conta para acompanhar saldos." />
        </ng-template>
      </section>
    </section>
  `,
  styleUrl: '../shared/form-page.scss',
})
export class AccountsPageComponent implements OnInit {
  private readonly accountsApi = inject(AccountsApi);
  private readonly peopleApi = inject(PeopleApi);
  private readonly fb = inject(FormBuilder);

  protected readonly accounts = signal<AccountDto[]>([]);
  protected readonly people = signal<PersonDto[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly accountTypes = [
    { label: 'Conta corrente', value: 'CHECKING' },
    { label: 'Carteira', value: 'WALLET' },
    { label: 'Poupanca', value: 'SAVINGS' },
    { label: 'Corretora', value: 'BROKERAGE' },
    { label: 'Outra', value: 'OTHER' },
  ];

  protected readonly form = this.fb.nonNullable.group({
    personId: ['', Validators.required],
    name: ['', Validators.required],
    type: ['CHECKING' as const, Validators.required],
    institution: [''],
    initialBalance: [0, Validators.required],
  });

  ngOnInit(): void {
    this.peopleApi.listPeople().subscribe({ next: (people) => this.people.set(people) });
    this.load();
  }

  protected load(): void {
    this.accountsApi.listAccounts().subscribe({
      next: (accounts) => this.accounts.set(accounts),
      error: () => this.error.set('Nao foi possivel carregar contas.'),
    });
  }

  protected create(): void {
    if (this.form.invalid) return;
    this.loading.set(true);
    this.accountsApi.createAccount(this.form.getRawValue()).subscribe({
      next: () => {
        this.form.reset({ personId: '', name: '', type: 'CHECKING', institution: '', initialBalance: 0 });
        this.loading.set(false);
        this.load();
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Nao foi possivel salvar a conta.');
      },
    });
  }
}
