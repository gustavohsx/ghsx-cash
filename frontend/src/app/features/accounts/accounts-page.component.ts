import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AccountDto, AccountsApi, PeopleApi, PersonDto } from '../../core/api/management-api';

@Component({
  selector: 'app-accounts-page',
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="page">
      <header class="page-header">
        <h1>Contas</h1>
        <p>Organize carteiras, bancos, poupancas e corretoras por pessoa.</p>
      </header>

      <form class="panel form-grid" [formGroup]="form" (ngSubmit)="create()">
        <label>Pessoa
          <select formControlName="personId">
            <option value="">Selecione</option>
            <option *ngFor="let person of people()" [value]="person.id">{{ person.name }}</option>
          </select>
        </label>
        <label>Nome <input formControlName="name" /></label>
        <label>Tipo
          <select formControlName="type">
            <option value="CHECKING">Conta corrente</option>
            <option value="WALLET">Carteira</option>
            <option value="SAVINGS">Poupanca</option>
            <option value="BROKERAGE">Corretora</option>
            <option value="OTHER">Outra</option>
          </select>
        </label>
        <label>Instituicao <input formControlName="institution" /></label>
        <label>Saldo inicial <input type="number" step="0.01" formControlName="initialBalance" /></label>
        <button type="submit" [disabled]="form.invalid || loading()">Salvar</button>
      </form>

      <p class="error" *ngIf="error()">{{ error() }}</p>

      <section class="panel">
        <table *ngIf="accounts().length; else empty">
          <thead><tr><th>Nome</th><th>Tipo</th><th>Instituicao</th><th>Saldo inicial</th></tr></thead>
          <tbody>
            <tr *ngFor="let account of accounts()">
              <td>{{ account.name }}</td>
              <td>{{ account.type }}</td>
              <td>{{ account.institution || '-' }}</td>
              <td>{{ account.initialBalance | currency:'BRL' }}</td>
            </tr>
          </tbody>
        </table>
        <ng-template #empty><p class="empty">Nenhuma conta cadastrada.</p></ng-template>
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
