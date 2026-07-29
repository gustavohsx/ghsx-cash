import { Injectable, signal } from '@angular/core';

const TOKEN_KEY = 'ghsx_cash_token';
const EMAIL_KEY = 'ghsx_cash_email';

@Injectable({ providedIn: 'root' })
export class AuthStore {
  private readonly token = signal<string | null>(localStorage.getItem(TOKEN_KEY));
  private readonly emailValue = signal<string | null>(localStorage.getItem(EMAIL_KEY));

  accessToken(): string | null {
    return this.token();
  }

  email(): string | null {
    return this.emailValue();
  }

  isAuthenticated(): boolean {
    return !!this.token();
  }

  save(accessToken: string, email: string): void {
    localStorage.setItem(TOKEN_KEY, accessToken);
    localStorage.setItem(EMAIL_KEY, email);
    this.token.set(accessToken);
    this.emailValue.set(email);
  }

  clear(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(EMAIL_KEY);
    this.token.set(null);
    this.emailValue.set(null);
  }
}
