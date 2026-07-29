import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { PeopleApi, PersonDto } from '../../core/api/management-api';

@Component({
  selector: 'app-people-page',
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="page">
      <header class="page-header">
        <h1>Pessoas</h1>
        <p>Cadastre as pessoas cujo dinheiro sera acompanhado por voce.</p>
      </header>

      <form class="panel form-grid" [formGroup]="form" (ngSubmit)="create()">
        <label>Nome <input formControlName="name" /></label>
        <label>Relacao <input formControlName="relation" /></label>
        <button type="submit" [disabled]="form.invalid || loading()">Salvar</button>
      </form>

      <p class="error" *ngIf="error()">{{ error() }}</p>

      <section class="panel">
        <table *ngIf="people().length; else empty">
          <thead><tr><th>Nome</th><th>Relacao</th><th>Status</th></tr></thead>
          <tbody>
            <tr *ngFor="let person of people()">
              <td>{{ person.name }}</td>
              <td>{{ person.relation || '-' }}</td>
              <td>{{ person.active ? 'Ativa' : 'Inativa' }}</td>
            </tr>
          </tbody>
        </table>
        <ng-template #empty><p class="empty">Nenhuma pessoa cadastrada.</p></ng-template>
      </section>
    </section>
  `,
  styleUrl: '../shared/form-page.scss',
})
export class PeoplePageComponent implements OnInit {
  private readonly api = inject(PeopleApi);
  private readonly fb = inject(FormBuilder);

  protected readonly people = signal<PersonDto[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    relation: [''],
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.api.listPeople().subscribe({
      next: (people) => this.people.set(people),
      error: () => this.error.set('Nao foi possivel carregar pessoas.'),
    });
  }

  protected create(): void {
    if (this.form.invalid) return;
    this.loading.set(true);
    this.api.createPerson(this.form.getRawValue()).subscribe({
      next: () => {
        this.form.reset();
        this.loading.set(false);
        this.load();
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Nao foi possivel salvar a pessoa.');
      },
    });
  }
}
