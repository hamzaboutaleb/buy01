import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    title: 'Products | Souqna',
    loadComponent: () =>
      import('./features/catalog/pages/catalog/catalog-page').then((m) => m.CatalogPage),
  },
  {
    path: 'login',
    title: 'Sign in | Souqna',
    loadComponent: () => import('./features/auth/pages/login/login-page').then((m) => m.LoginPage),
  },
  {
    path: 'register',
    title: 'Create an account | Souqna',
    loadComponent: () =>
      import('./features/auth/pages/register/register-page').then((m) => m.RegisterPage),
  },
  { path: '**', redirectTo: '' },
];
