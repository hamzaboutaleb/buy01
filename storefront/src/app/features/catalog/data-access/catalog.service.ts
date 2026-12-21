import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map } from 'rxjs';
import { Product, ProductRequest } from './product.model';

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);

  getProducts(page: number) {
    return this.getPage('/products', page);
  }

  getSellerProducts(page: number) {
    return this.getPage('/me/products', page);
  }

  createProduct(product: ProductRequest) {
    return this.http.post<Product>('/products', product, { timeout: 10000 });
  }

  private getPage(url: string, page: number) {
    return this.http
      .get<Product[]>(url, {
        params: { page, size: 20 },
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
