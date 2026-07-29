import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthApi } from '../../core/auth/auth-api';
import { AuthStore } from '../../core/auth/auth-store';

@Component({
  selector: 'app-login-page',
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="page">
      <header class="page-header">
        <h1>{{ mode() === 'login' ? 'Login' : 'Criar conta' }}</h1>
        <p>Acesse sua area financeira para carregar e salvar seus dados.</p>
      </header>

      <form class="panel form-grid" [formGroup]="form" (ngSubmit)="submit()">
        <label>E-mail <input type="email" formControlName="email" /></label>
        <label>Senha <input type="password" formControlName="password" /></label>
        <button type="submit" [disabled]="form.invalid || loading()">
          {{ mode() === 'login' ? 'Entrar' : 'Cadastrar' }}
        </button>
        <button type="button" class="secondary" (click)="toggleMode()">
          {{ mode() === 'login' ? 'Criar conta' : 'Ja tenho conta' }}
        </button>
      </form>

      <p class="error" *ngIf="error()">{{ error() }}</p>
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
