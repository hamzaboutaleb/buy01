import { HttpClient } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { catchError, map, of } from 'rxjs';

type CatalogState =
  | { status: 'loading' }
  | { status: 'loaded'; productCount: number }
  | { status: 'error' };

@Component({
  selector: 'app-catalog-page',
  template: `
    <main class="container py-5" aria-labelledby="catalog-title">
      <h1 id="catalog-title" class="display-5 fw-semibold mb-4">Products</h1>
      <div class="rounded-3 border bg-white px-4 py-5" aria-live="polite">
        @let catalog = state();
        @switch (catalog.status) {
          @case ('loading') {
            <p class="mb-0 text-body-secondary">Loading products…</p>
          }
          @case ('loaded') {
            @if (catalog.productCount === 0) {
              <p class="mb-0 text-body-secondary">No products to display.</p>
            } @else {
              <p class="mb-0">Products available: {{ catalog.productCount }}</p>
            }
          }
          @case ('error') {
            <p class="mb-0 text-danger">Could not load products. Please try again later.</p>
          }
        }
      </div>
    </main>
  `,
})
export class CatalogPage {
  private readonly http = inject(HttpClient);

  protected readonly state = toSignal(
    this.http.get<unknown>('/products', { timeout: 10000 }).pipe(
      map((response): CatalogState => {
        if (!Array.isArray(response)) {
          throw new Error('Expected a product list.');
        }

        return { status: 'loaded', productCount: response.length };
      }),
      catchError(() => of<CatalogState>({ status: 'error' })),
    ),
    { initialValue: { status: 'loading' } },
  );
}
