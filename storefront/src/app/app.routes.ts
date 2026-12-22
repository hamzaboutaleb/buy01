import { Routes } from '@angular/router';
import { authGuard } from './core/session/auth.guard';
import { roleGuard } from './core/session/role.guard';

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
  {
    path: 'profile',
    title: 'My profile | Souqna',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/auth/pages/profile/profile-page').then((m) => m.ProfilePage),
  },
  {
    path: 'seller/products',
    title: 'My products | Souqna',
    canActivate: [roleGuard('SELLER')],
    loadComponent: () =>
      import('./features/seller/pages/products/seller-products-page').then(
        (m) => m.SellerProductsPage,
      ),
  },
  {
    path: 'seller/products/new',
    title: 'Add a product | Souqna',
    canActivate: [roleGuard('SELLER')],
    loadComponent: () =>
      import('./features/seller/pages/product-editor/product-editor-page').then(
        (m) => m.ProductEditorPage,
      ),
  },
  {
    path: 'seller/products/:id/edit',
    title: 'Edit product | Souqna',
    canActivate: [roleGuard('SELLER')],
    loadComponent: () =>
      import('./features/seller/pages/product-editor/product-editor-page').then(
        (m) => m.ProductEditorPage,
      ),
  },
  {
    path: 'seller/images',
    title: 'My images | Souqna',
    canActivate: [roleGuard('SELLER')],
    loadComponent: () =>
      import('./features/seller/pages/images/seller-images-page').then((m) => m.SellerImagesPage),
  },
  { path: '**', redirectTo: '' },
];
