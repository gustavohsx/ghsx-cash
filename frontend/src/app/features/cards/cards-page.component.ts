import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import {
  CardsApi,
  CategoriesApi,
  CategoryDto,
  CreditCardDto,
  PeopleApi,
  PersonDto,
} from '../../core/api/management-api';
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';

@Component({
  selector: 'app-cards-page',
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
      <app-page-header title="Cartoes" description="Cadastre cartoes, simule compras e salve compras parceladas." />

      <form class="page-surface form-grid" [formGroup]="cardForm" (ngSubmit)="createCard()">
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
          <span>Cartao</span>
          <input pInputText formControlName="name" />
        </label>
        <label class="field">
          <span>Limite</span>
          <input pInputText type="number" step="0.01" formControlName="limitAmount" />
        </label>
        <label class="field">
          <span>Fechamento</span>
          <input pInputText type="number" min="1" max="31" formControlName="closingDay" />
        </label>
        <label class="field">
          <span>Vencimento</span>
          <input pInputText type="number" min="1" max="31" formControlName="dueDay" />
        </label>
        <div class="actions">
          <p-button type="submit" label="Salvar cartao" [loading]="loading()" [disabled]="cardForm.invalid || loading()" />
        </div>
      </form>

      <form class="page-surface form-grid" [formGroup]="purchaseForm">
        <label class="field">
          <span>Cartao</span>
          <p-select
            formControlName="cardId"
            [options]="cards()"
            optionLabel="name"
            optionValue="id"
            placeholder="Selecione"
          />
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
        <label class="field">
          <span>Descricao</span>
          <input pInputText formControlName="description" />
        </label>
        <label class="field">
          <span>Data</span>
          <input pInputText type="date" formControlName="purchaseDate" />
        </label>
        <label class="field">
          <span>Total</span>
          <input pInputText type="number" step="0.01" formControlName="totalAmount" />
        </label>
        <label class="field">
          <span>Parcelas</span>
          <input pInputText type="number" min="1" formControlName="installments" />
        </label>
        <div class="actions">
          <p-button
            type="button"
            label="Simular"
            severity="secondary"
            [outlined]="true"
            [disabled]="purchaseForm.invalid || loading()"
            (onClick)="simulate()"
          />
          <p-button
            type="button"
            label="Salvar compra"
            [loading]="loading()"
            [disabled]="purchaseForm.invalid || loading()"
            (onClick)="savePurchase()"
          />
        </div>
      </form>

      <p-message *ngIf="error()" severity="error" [text]="error() ?? ''" />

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

      <section class="page-surface">
        <p-table *ngIf="cards().length; else empty" [value]="cards()" responsiveLayout="scroll">
          <ng-template pTemplate="header">
            <tr><th>Nome</th><th>Limite</th><th>Fechamento</th><th>Vencimento</th></tr>
          </ng-template>
          <ng-template pTemplate="body" let-card>
            <tr>
              <td>{{ card.name }}</td>
              <td>{{ card.limitAmount | currency:'BRL' }}</td>
              <td>{{ card.closingDay }}</td>
              <td>{{ card.dueDay }}</td>
            </tr>
          </ng-template>
        </p-table>
        <ng-template #empty>
          <app-empty-state title="Nenhum cartao cadastrado" description="Cadastre um cartao para simular compras." />
        </ng-template>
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
