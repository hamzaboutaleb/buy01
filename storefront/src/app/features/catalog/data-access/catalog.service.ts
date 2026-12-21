import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map } from 'rxjs';
import { Product, ProductRequest } from './product.model';

export const pageSize = 20;

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);

  getProducts(page: number) {
    return this.getPage('/products', page);
  }

  getSellerProducts(page: number) {
    return this.getPage('/me/products', page);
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

  private getPage(url: string, page: number) {
    return this.http
      .get<Product[]>(url, {
        params: { page, size: pageSize },
        observe: 'response',
        timeout: 10000,
      })
      .pipe(
        map(({ body, headers }) => {
          if (!Array.isArray(body)) throw new Error('Expected a product list.');
          return { items: body, hasNext: headers.get('X-Has-Next') === 'true' };
        }),
      );
  }
}
