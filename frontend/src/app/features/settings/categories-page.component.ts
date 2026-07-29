import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { CategoriesApi, CategoryDto } from '../../core/api/management-api';
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';

@Component({
  selector: 'app-categories-page',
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
      <app-page-header title="Categorias" description="Defina categorias para receitas, despesas e investimentos." />

      <form class="page-surface form-grid" [formGroup]="form" (ngSubmit)="create()">
        <label class="field">
          <span>Nome</span>
          <input pInputText formControlName="name" />
        </label>
        <label class="field">
          <span>Tipo</span>
          <p-select formControlName="type" [options]="categoryTypes" optionLabel="label" optionValue="value" />
        </label>
        <div class="actions">
          <p-button type="submit" label="Salvar" [loading]="loading()" [disabled]="form.invalid || loading()" />
        </div>
      </form>

      <p-message *ngIf="error()" severity="error" [text]="error() ?? ''" />

      <section class="page-surface">
        <p-table *ngIf="categories().length; else empty" [value]="categories()" responsiveLayout="scroll">
          <ng-template pTemplate="header">
            <tr><th>Nome</th><th>Tipo</th><th>Status</th></tr>
          </ng-template>
          <ng-template pTemplate="body" let-category>
            <tr>
              <td>{{ category.name }}</td>
              <td>{{ category.type }}</td>
              <td>{{ category.active ? 'Ativa' : 'Inativa' }}</td>
            </tr>
          </ng-template>
        </p-table>
        <ng-template #empty>
          <app-empty-state title="Nenhuma categoria cadastrada" description="Cadastre categorias para classificar lancamentos." />
        </ng-template>
      </section>
    </section>
  `,
  styleUrl: '../shared/form-page.scss',
})
export class CategoriesPageComponent implements OnInit {
  private readonly api = inject(CategoriesApi);
  private readonly fb = inject(FormBuilder);

  protected readonly categories = signal<CategoryDto[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly categoryTypes = [
    { label: 'Receita', value: 'INCOME' },
    { label: 'Despesa', value: 'EXPENSE' },
    { label: 'Investimento', value: 'INVESTMENT' },
  ];

  protected readonly form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    type: ['EXPENSE' as const, Validators.required],
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.api.listCategories().subscribe({
      next: (categories) => this.categories.set(categories),
      error: () => this.error.set('Nao foi possivel carregar categorias.'),
    });
  }

  protected create(): void {
    if (this.form.invalid) return;
    this.loading.set(true);
    this.api.createCategory(this.form.getRawValue()).subscribe({
      next: () => {
        this.form.reset({ name: '', type: 'EXPENSE' });
        this.loading.set(false);
        this.load();
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Nao foi possivel salvar a categoria.');
      },
    });
  }
}
