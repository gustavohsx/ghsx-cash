import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { AuthApi } from '../../core/auth/auth-api';
import { AuthStore } from '../../core/auth/auth-store';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';

@Component({
  selector: 'app-login-page',
  imports: [CommonModule, ReactiveFormsModule, ButtonModule, InputTextModule, MessageModule, PageHeaderComponent],
  template: `
    <section class="page auth-page">
      <app-page-header
        [title]="mode() === 'login' ? 'Login' : 'Criar conta'"
        description="Acesse sua area financeira para carregar e salvar seus dados."
      />

      <form class="page-surface form-grid !grid-cols-1" [formGroup]="form" (ngSubmit)="submit()">
        <label class="field">
          <span>E-mail</span>
          <input pInputText type="email" formControlName="email" autocomplete="email" />
        </label>
        <label class="field">
          <span>Senha</span>
          <input pInputText type="password" formControlName="password" autocomplete="current-password" />
        </label>
        <div class="actions">
          <p-button
            type="submit"
            [label]="mode() === 'login' ? 'Entrar' : 'Cadastrar'"
            [loading]="loading()"
            [disabled]="form.invalid || loading()"
          />
          <p-button
            type="button"
            severity="secondary"
            [outlined]="true"
            [label]="mode() === 'login' ? 'Criar conta' : 'Ja tenho conta'"
            (onClick)="toggleMode()"
          />
        </div>
      </form>

      <p-message *ngIf="error()" severity="error" [text]="error() ?? ''" />
    </section>
  `,
  styleUrl: '../shared/form-page.scss',
})
export class LoginPageComponent {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(AuthApi);
  private readonly auth = inject(AuthStore);
  private readonly router = inject(Router);

  protected readonly mode = signal<'login' | 'register'>('login');
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
  });

  protected toggleMode(): void {
    this.error.set(null);
    this.mode.set(this.mode() === 'login' ? 'register' : 'login');
  }

  protected submit(): void {
    if (this.form.invalid) return;
    this.loading.set(true);
    this.error.set(null);

    const request = this.form.getRawValue();
    const operation = this.mode() === 'login' ? this.api.login(request) : this.api.register(request);
    operation.subscribe({
      next: (response) => {
        this.auth.save(response.accessToken, response.email);
        this.loading.set(false);
        this.router.navigateByUrl('/people');
      },
      error: () => {
        this.loading.set(false);
        this.error.set(this.mode() === 'login' ? 'Login invalido.' : 'Nao foi possivel criar a conta.');
      },
    });
  }
}
