import { Component, inject } from '@angular/core';
import { MarketHeader } from '../../../../shared/components/market-header/market-header';
import { CatalogService } from '../../data-access/catalog.service';
import { ProductList } from '../../data-access/product-list';

@Component({
  selector: 'app-catalog-page',
  imports: [MarketHeader],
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

  private readonly catalog = inject(CatalogService);
  protected readonly list = new ProductList((page) => this.catalog.getProducts(page));
}
