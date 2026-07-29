import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'people',
  },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login-page.component').then((m) => m.LoginPageComponent),
  },
  {
    path: 'people',
    canActivate: [authGuard],
    loadComponent: () => import('./features/people/people-page.component').then((m) => m.PeoplePageComponent),
  },
  {
    path: 'accounts',
    canActivate: [authGuard],
    loadComponent: () => import('./features/accounts/accounts-page.component').then((m) => m.AccountsPageComponent),
  },
  {
    path: 'transactions',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/transactions/transactions-page.component').then((m) => m.TransactionsPageComponent),
  },
  {
    path: 'cards',
    canActivate: [authGuard],
    loadComponent: () => import('./features/cards/cards-page.component').then((m) => m.CardsPageComponent),
  },
  {
    path: 'settings/categories',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/settings/categories-page.component').then((m) => m.CategoriesPageComponent),
  },
];
