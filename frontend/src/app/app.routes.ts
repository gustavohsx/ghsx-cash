import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'people',
  },
  {
    path: 'people',
    loadComponent: () => import('./features/people/people-page.component').then((m) => m.PeoplePageComponent),
  },
  {
    path: 'accounts',
    loadComponent: () => import('./features/accounts/accounts-page.component').then((m) => m.AccountsPageComponent),
  },
  {
    path: 'transactions',
    loadComponent: () =>
      import('./features/transactions/transactions-page.component').then((m) => m.TransactionsPageComponent),
  },
  {
    path: 'cards',
    loadComponent: () => import('./features/cards/cards-page.component').then((m) => m.CardsPageComponent),
  },
  {
    path: 'settings/categories',
    loadComponent: () =>
      import('./features/settings/categories-page.component').then((m) => m.CategoriesPageComponent),
  },
];
