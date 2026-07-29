import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CategoriesApi, CategoryDto } from '../../core/api/management-api';

@Component({
  selector: 'app-categories-page',
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="page">
      <header class="page-header">
        <h1>Categorias</h1>
        <p>Defina categorias para receitas, despesas e investimentos.</p>
      </header>

      <form class="panel form-grid" [formGroup]="form" (ngSubmit)="create()">
        <label>Nome <input formControlName="name" /></label>
        <label>Tipo
          <select formControlName="type">
            <option value="INCOME">Receita</option>
            <option value="EXPENSE">Despesa</option>
            <option value="INVESTMENT">Investimento</option>
          </select>
        </label>
        <button type="submit" [disabled]="form.invalid || loading()">Salvar</button>
      </form>

      <p class="error" *ngIf="error()">{{ error() }}</p>

      <section class="panel">
        <table *ngIf="categories().length; else empty">
          <thead><tr><th>Nome</th><th>Tipo</th><th>Status</th></tr></thead>
          <tbody>
            <tr *ngFor="let category of categories()">
              <td>{{ category.name }}</td>
              <td>{{ category.type }}</td>
              <td>{{ category.active ? 'Ativa' : 'Inativa' }}</td>
            </tr>
          </tbody>
        </table>
        <ng-template #empty><p class="empty">Nenhuma categoria cadastrada.</p></ng-template>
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
