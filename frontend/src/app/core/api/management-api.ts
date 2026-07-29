import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type AccountType = 'CHECKING' | 'WALLET' | 'SAVINGS' | 'BROKERAGE' | 'OTHER';
export type CategoryType = 'INCOME' | 'EXPENSE' | 'INVESTMENT';
export type TransactionType = 'INCOME' | 'EXPENSE' | 'TRANSFER_IN' | 'TRANSFER_OUT';
export type TransactionStatus = 'PLANNED' | 'REALIZED';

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

export interface TransactionDto {
  id: string;
  personId: string;
  accountId: string;
  categoryId: string | null;
  transferGroupId: string | null;
  type: TransactionType;
  status: TransactionStatus;
  amount: number;
  date: string;
  description: string;
}

export interface CreateTransactionRequest {
  personId: string;
  accountId: string;
  categoryId: string | null;
  type: 'INCOME' | 'EXPENSE';
  amount: number;
  date: string;
  description: string;
  status: TransactionStatus;
}

export interface CreateTransferRequest {
  personId: string;
  fromAccountId: string;
  toAccountId: string;
  amount: number;
  date: string;
  description: string;
}

export interface CreditCardDto {
  id: string;
  personId: string;
  name: string;
  limitAmount: number;
  closingDay: number;
  dueDay: number;
  active: boolean;
}

export interface CreateCreditCardRequest {
  personId: string;
  name: string;
  limitAmount: number;
  closingDay: number;
  dueDay: number;
}

export interface CardPurchaseProjectionResult {
  recommended: boolean;
  availableLimitAfterPurchase: number;
  months: Array<{ month: string; installmentAmount: number }>;
  reasons: string[];
}

export interface CardPurchaseRequest {
  cardId: string;
  personId: string;
  categoryId: string | null;
  purchaseDate: string;
  totalAmount: number;
  installments: number;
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

@Injectable({ providedIn: 'root' })
export class TransactionsApi {
  private readonly http = inject(HttpClient);

  createTransaction(request: CreateTransactionRequest): Observable<TransactionDto> {
    return this.http.post<TransactionDto>('/api/transactions', request);
  }

  createTransfer(request: CreateTransferRequest): Observable<{ transferGroupId: string }> {
    return this.http.post<{ transferGroupId: string }>('/api/transactions/transfers', request);
  }

  listTransactions(month: string, personId?: string): Observable<TransactionDto[]> {
    let params = new HttpParams().set('month', month);
    if (personId) {
      params = params.set('personId', personId);
    }
    return this.http.get<TransactionDto[]>('/api/transactions', { params });
  }
}

@Injectable({ providedIn: 'root' })
export class CardsApi {
  private readonly http = inject(HttpClient);

  createCard(request: CreateCreditCardRequest): Observable<CreditCardDto> {
    return this.http.post<CreditCardDto>('/api/cards', request);
  }

  listCards(): Observable<CreditCardDto[]> {
    return this.http.get<CreditCardDto[]>('/api/cards');
  }

  createPurchase(request: CardPurchaseRequest & { description: string }): Observable<unknown> {
    const { cardId, ...body } = request;
    return this.http.post(`/api/cards/${cardId}/purchases`, body);
  }

  projectPurchase(request: CardPurchaseRequest): Observable<CardPurchaseProjectionResult> {
    return this.http.post<CardPurchaseProjectionResult>('/api/projections/card-purchase', request);
  }
}
