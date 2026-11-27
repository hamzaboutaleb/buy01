import { Component } from '@angular/core';

@Component({
  selector: 'app-catalog-page',
  template: `
    <main class="container py-5" aria-labelledby="catalog-title">
      <h1 id="catalog-title" class="display-5 fw-semibold mb-4">Products</h1>
      <section class="rounded-3 border bg-white px-4 py-5">
        <p class="mb-0 text-body-secondary">No products to display.</p>
      </section>
    </main>
  `,
})
export class CatalogPage {}
