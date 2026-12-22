import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { fetchPage } from '../../../shared/data-access/paged-list';
import { Product, ProductRequest } from './product.model';

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);

  getProducts(page: number) {
    return fetchPage<Product>(this.http, '/products', page);
  }

  getSellerProducts(page: number) {
    return fetchPage<Product>(this.http, '/me/products', page);
  }

  getProduct(id: string) {
    return this.http.get<Product>(`/products/${encodeURIComponent(id)}`, { timeout: 10000 });
  }

  createProduct(product: ProductRequest) {
    return this.http.post<Product>('/products', product, { timeout: 10000 });
  }

  updateProduct(id: string, product: ProductRequest) {
    return this.http.put<Product>(`/products/${encodeURIComponent(id)}`, product, {
      timeout: 10000,
    });
  }

  deleteProduct(id: string) {
    return this.http.delete<void>(`/products/${encodeURIComponent(id)}`, { timeout: 10000 });
  }
}
