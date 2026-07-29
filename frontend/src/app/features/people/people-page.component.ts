import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { TableModule } from 'primeng/table';
import { PeopleApi, PersonDto } from '../../core/api/management-api';
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';

@Component({
  selector: 'app-people-page',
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
  template: `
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
          <app-empty-state
            title="Nenhuma pessoa cadastrada"
            description="Cadastre uma pessoa para comecar a organizar as contas."
          />
        </ng-template>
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
