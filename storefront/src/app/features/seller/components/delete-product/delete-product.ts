import { HttpErrorResponse } from '@angular/common/http';
import {
  Component,
  DestroyRef,
  ElementRef,
  inject,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { NoticeService } from '../../../../core/notice/notice.service';
import { CatalogService } from '../../../catalog/data-access/catalog.service';
import { Product } from '../../../catalog/data-access/product.model';

@Component({
  selector: 'app-delete-product',
  templateUrl: './delete-product.html',
  styleUrl: './delete-product.css',
})
export class DeleteProduct {
  /** Emits the ID of the deleted product. */
  readonly deleted = output<string>();

  private readonly catalog = inject(CatalogService);
  private readonly notice = inject(NoticeService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  protected readonly product = signal<Product | null>(null);
  protected readonly deleting = signal(false);
  protected readonly error = signal('');

  open(product: Product): void {
    if (this.deleting()) return;
    this.product.set(product);
    this.error.set('');
    this.dialog().nativeElement.showModal();
  }

  protected confirm(): void {
    const product = this.product();
    if (!product || this.deleting()) return;
    this.deleting.set(true);
    this.error.set('');
    this.catalog
      .deleteProduct(product.id)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.deleting.set(false)),
      )
      .subscribe({
        next: () => this.finish(product.id),
        error: ({ status }: HttpErrorResponse) => {
          // Already deleted, for example in another tab.
          if (status === 404) this.finish(product.id);
          else this.error.set('Could not delete the product. Please try again.');
        },
      });
  }

  private finish(id: string): void {
    this.dialog().nativeElement.close();
    this.deleted.emit(id);
    this.notice.show('Product deleted.');
  }
}
