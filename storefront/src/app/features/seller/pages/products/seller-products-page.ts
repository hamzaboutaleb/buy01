import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MarketHeader } from '../../../../shared/components/market-header/market-header';
import { CatalogService } from '../../../catalog/data-access/catalog.service';
import { ProductList } from '../../../catalog/data-access/product-list';
import { DeleteProduct } from '../../components/delete-product/delete-product';

@Component({
  selector: 'app-seller-products-page',
  imports: [DeleteProduct, MarketHeader, RouterLink],
  templateUrl: './seller-products-page.html',
  styleUrl: './seller-products-page.css',
})
export class SellerProductsPage {
  private readonly catalog = inject(CatalogService);
  protected readonly list = new ProductList((page) => this.catalog.getSellerProducts(page));
}
