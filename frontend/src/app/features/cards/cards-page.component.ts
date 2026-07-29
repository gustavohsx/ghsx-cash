import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  CardsApi,
  CategoriesApi,
  CategoryDto,
  CreditCardDto,
  PeopleApi,
  PersonDto,
} from '../../core/api/management-api';

@Component({
  selector: 'app-cards-page',
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="page">
      <header class="page-header">
        <h1>Cartoes</h1>
        <p>Cadastre cartoes, simule compras e salve compras parceladas.</p>
      </header>

      <form class="panel form-grid" [formGroup]="cardForm" (ngSubmit)="createCard()">
        <label>Pessoa
          <select formControlName="personId">
            <option value="">Selecione</option>
            <option *ngFor="let person of people()" [value]="person.id">{{ person.name }}</option>
          </select>
        </label>
        <label>Cartao <input formControlName="name" /></label>
        <label>Limite <input type="number" step="0.01" formControlName="limitAmount" /></label>
        <label>Fechamento <input type="number" min="1" max="31" formControlName="closingDay" /></label>
        <label>Vencimento <input type="number" min="1" max="31" formControlName="dueDay" /></label>
        <button type="submit" [disabled]="cardForm.invalid || loading()">Salvar cartao</button>
      </form>

      <form class="panel form-grid" [formGroup]="purchaseForm">
        <label>Cartao
          <select formControlName="cardId">
            <option value="">Selecione</option>
            <option *ngFor="let card of cards()" [value]="card.id">{{ card.name }}</option>
          </select>
        </label>
        <label>Pessoa
          <select formControlName="personId">
            <option value="">Selecione</option>
            <option *ngFor="let person of people()" [value]="person.id">{{ person.name }}</option>
          </select>
        </label>
        <label>Categoria
          <select formControlName="categoryId">
            <option value="">Sem categoria</option>
            <option *ngFor="let category of categories()" [value]="category.id">{{ category.name }}</option>
          </select>
        </label>
        <label>Descricao <input formControlName="description" /></label>
        <label>Data <input type="date" formControlName="purchaseDate" /></label>
        <label>Total <input type="number" step="0.01" formControlName="totalAmount" /></label>
        <label>Parcelas <input type="number" min="1" formControlName="installments" /></label>
        <button type="button" [disabled]="purchaseForm.invalid || loading()" (click)="simulate()">Simular</button>
        <button type="button" [disabled]="purchaseForm.invalid || loading()" (click)="savePurchase()">Salvar compra</button>
      </form>

      <p class="error" *ngIf="error()">{{ error() }}</p>

      <section class="panel" *ngIf="projection() as result">
        <h2>{{ result.recommended ? 'Compra recomendada' : 'Compra nao recomendada' }}</h2>
        <p>Limite apos compra: {{ result.availableLimitAfterPurchase | currency:'BRL' }}</p>
        <ul>
          <li *ngFor="let reason of result.reasons">{{ reason }}</li>
        </ul>
      </section>

      <section class="panel">
        <table *ngIf="cards().length; else empty">
          <thead><tr><th>Nome</th><th>Limite</th><th>Fechamento</th><th>Vencimento</th></tr></thead>
          <tbody>
            <tr *ngFor="let card of cards()">
              <td>{{ card.name }}</td>
              <td>{{ card.limitAmount | currency:'BRL' }}</td>
              <td>{{ card.closingDay }}</td>
              <td>{{ card.dueDay }}</td>
            </tr>
          </tbody>
        </table>
        <ng-template #empty><p class="empty">Nenhum cartao cadastrado.</p></ng-template>
      </section>
    </section>
  `,
  styleUrl: '../shared/form-page.scss',
})
export class CardsPageComponent implements OnInit {
  private readonly cardsApi = inject(CardsApi);
  private readonly peopleApi = inject(PeopleApi);
  private readonly categoriesApi = inject(CategoriesApi);
  private readonly fb = inject(FormBuilder);

  protected readonly people = signal<PersonDto[]>([]);
  protected readonly categories = signal<CategoryDto[]>([]);
  protected readonly cards = signal<CreditCardDto[]>([]);
  protected readonly projection = signal<null | {
    recommended: boolean;
    availableLimitAfterPurchase: number;
    reasons: string[];
  }>(null);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly cardForm = this.fb.nonNullable.group({
    personId: ['', Validators.required],
    name: ['', Validators.required],
    limitAmount: [0, Validators.required],
    closingDay: [10, Validators.required],
    dueDay: [20, Validators.required],
  });

  protected readonly purchaseForm = this.fb.nonNullable.group({
    cardId: ['', Validators.required],
    personId: ['', Validators.required],
    categoryId: [''],
    description: ['', Validators.required],
    purchaseDate: [new Date().toISOString().slice(0, 10), Validators.required],
    totalAmount: [0, Validators.required],
    installments: [1, Validators.required],
  });

  ngOnInit(): void {
    this.peopleApi.listPeople().subscribe({ next: (people) => this.people.set(people) });
    this.categoriesApi.listCategories('EXPENSE').subscribe({ next: (categories) => this.categories.set(categories) });
    this.loadCards();
  }

  protected createCard(): void {
    if (this.cardForm.invalid) return;
    this.loading.set(true);
    this.cardsApi.createCard(this.cardForm.getRawValue()).subscribe({
      next: () => {
        this.loading.set(false);
        this.cardForm.patchValue({ name: '', limitAmount: 0 });
        this.loadCards();
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Nao foi possivel salvar o cartao.');
      },
    });
  }

  protected simulate(): void {
    if (this.purchaseForm.invalid) return;
    this.cardsApi.projectPurchase({ ...this.purchaseForm.getRawValue(), categoryId: this.purchaseForm.value.categoryId || null })
      .subscribe({
        next: (result) => this.projection.set(result),
        error: () => this.error.set('Nao foi possivel simular a compra.'),
      });
  }

  protected savePurchase(): void {
    if (this.purchaseForm.invalid) return;
    this.loading.set(true);
    this.cardsApi.createPurchase({ ...this.purchaseForm.getRawValue(), categoryId: this.purchaseForm.value.categoryId || null })
      .subscribe({
        next: () => {
          this.loading.set(false);
          this.projection.set(null);
          this.purchaseForm.patchValue({ description: '', totalAmount: 0, installments: 1 });
        },
        error: () => {
          this.loading.set(false);
          this.error.set('Nao foi possivel salvar a compra.');
        },
      });
  }

  private loadCards(): void {
    this.cardsApi.listCards().subscribe({
      next: (cards) => this.cards.set(cards),
      error: () => this.error.set('Nao foi possivel carregar cartoes.'),
    });
  }
}
