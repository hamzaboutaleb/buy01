import { DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable, finalize } from 'rxjs';
import { Product } from './product.model';

type FetchPage = (page: number) => Observable<{ items: Product[]; hasNext: boolean }>;

/** Loads products page by page. Create it in a component field so it stops with the component. */
export class ProductList {
  private readonly destroyRef = inject(DestroyRef);
  private nextPage = 0;

  readonly products = signal<Product[]>([]);
  readonly loading = signal(false);
  readonly failed = signal(false);
  readonly hasNext = signal(true);

  constructor(private readonly fetchPage: FetchPage) {
    this.loadMore();
  }

  loadMore(): void {
    if (this.loading() || !this.hasNext()) return;
    this.loading.set(true);
    this.failed.set(false);
    this.fetchPage(this.nextPage)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.loading.set(false)),
      )
      .subscribe({
        next: ({ items, hasNext }) => {
          const byId = new Map(this.products().map((product) => [product.id, product]));
          for (const product of items) byId.set(product.id, product);
          this.products.set([...byId.values()]);
          this.hasNext.set(hasNext);
          this.nextPage++;
        },
        error: () => this.failed.set(true),
      });
  }
}
