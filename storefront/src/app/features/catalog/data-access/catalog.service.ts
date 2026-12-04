import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);

  getProductCount() {
    return this.http.get<unknown>('/products', { timeout: 10000 }).pipe(
      map((products) => {
        if (!Array.isArray(products)) {
          throw new Error('Expected a product list.');
        }
        return products.length;
      }),
    );
  }
}
