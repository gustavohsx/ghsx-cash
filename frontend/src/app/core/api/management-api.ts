import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type AccountType = 'CHECKING' | 'WALLET' | 'SAVINGS' | 'BROKERAGE' | 'OTHER';
export type CategoryType = 'INCOME' | 'EXPENSE' | 'INVESTMENT';

export interface PersonDto {
  id: string;
  name: string;
  relation: string | null;
  active: boolean;
}

export interface CreatePersonRequest {
  name: string;
  relation: string | null;
}

export interface AccountDto {
  id: string;
  personId: string;
  name: string;
  type: AccountType;
  institution: string | null;
  initialBalance: number;
  currency: string;
  active: boolean;
}

export interface CreateAccountRequest {
  personId: string;
  name: string;
  type: AccountType;
  institution: string | null;
  initialBalance: number;
}

export interface CategoryDto {
  id: string;
  name: string;
  type: CategoryType;
  active: boolean;
}

export interface CreateCategoryRequest {
  name: string;
  type: CategoryType;
}

@Injectable({ providedIn: 'root' })
export class PeopleApi {
  private readonly http = inject(HttpClient);

  createPerson(request: CreatePersonRequest): Observable<PersonDto> {
    return this.http.post<PersonDto>('/api/people', request);
  }

  listPeople(): Observable<PersonDto[]> {
    return this.http.get<PersonDto[]>('/api/people');
  }
}

@Injectable({ providedIn: 'root' })
export class AccountsApi {
  private readonly http = inject(HttpClient);

  createAccount(request: CreateAccountRequest): Observable<AccountDto> {
    return this.http.post<AccountDto>('/api/accounts', request);
  }

  listAccounts(personId?: string): Observable<AccountDto[]> {
    const params = personId ? new HttpParams().set('personId', personId) : undefined;
    return this.http.get<AccountDto[]>('/api/accounts', { params });
  }
}

@Injectable({ providedIn: 'root' })
export class CategoriesApi {
  private readonly http = inject(HttpClient);

  createCategory(request: CreateCategoryRequest): Observable<CategoryDto> {
    return this.http.post<CategoryDto>('/api/categories', request);
  }

  listCategories(type?: CategoryType): Observable<CategoryDto[]> {
    const params = type ? new HttpParams().set('type', type) : undefined;
    return this.http.get<CategoryDto[]>('/api/categories', { params });
  }
}
