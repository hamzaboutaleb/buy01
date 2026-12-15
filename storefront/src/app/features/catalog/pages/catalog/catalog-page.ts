import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { SessionService } from '../../../../core/session/session.service';
import { Product } from '../../data-access/product.model';
import { CatalogService } from '../../data-access/catalog.service';

@Component({
  selector: 'app-catalog-page',
  imports: [RouterLink],
  templateUrl: './catalog-page.html',
  styleUrl: './catalog-page.css',
})
export class CatalogPage {
  protected readonly samples = [
    { art: 'vase', name: 'Painted ceramic vase', seller: 'Atelier Safi', price: 240 },
    { art: 'basket', name: 'Palm leaf tote', seller: 'Dar Noura', price: 180 },
    { art: 'slippers', name: 'Leather babouches', seller: 'Fès Leather', price: 320 },
    { art: 'cushion', name: 'Woven wool cushion', seller: 'Atlas Loom', price: 210 },
  ];

  protected readonly session = inject(SessionService);
  private readonly catalog = inject(CatalogService);
  private readonly destroyRef = inject(DestroyRef);
  private nextPage = 0;

  protected readonly products = signal<Product[]>([]);
  protected readonly loading = signal(false);
  protected readonly failed = signal(false);
  protected readonly hasNext = signal(true);

  constructor() {
    this.loadMore();
  }

  protected loadMore(): void {
    if (this.loading() || !this.hasNext()) return;
    this.loading.set(true);
    this.failed.set(false);
    this.catalog
      .getProducts(this.nextPage)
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
