import { Component, inject, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DeleteDialog } from '../../../../shared/components/delete-dialog/delete-dialog';
import { MarketHeader } from '../../../../shared/components/market-header/market-header';
import { PagedList } from '../../../../shared/data-access/paged-list';
import { CatalogService } from '../../../catalog/data-access/catalog.service';
import { Product } from '../../../catalog/data-access/product.model';

@Component({
  selector: 'app-seller-products-page',
  imports: [DeleteDialog, MarketHeader, RouterLink],
  templateUrl: './seller-products-page.html',
  styleUrl: './seller-products-page.css',
})
export class SellerProductsPage {
  private readonly catalog = inject(CatalogService);
  private readonly deleteDialog = viewChild.required(DeleteDialog);
  protected readonly list = new PagedList((page) => this.catalog.getSellerProducts(page));

  protected askToDelete({ id, name }: Product): void {
    this.deleteDialog().open({
      title: `Delete “${name}”?`,
      details: 'Buyers will no longer see it. You cannot undo this.',
      request: this.catalog.deleteProduct(id),
      success: 'Product deleted.',
      onDeleted: () => this.list.remove(id),
    });
  }
}
