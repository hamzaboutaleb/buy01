import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { NoticeService } from '../../../../core/notice/notice.service';
import { MarketHeader } from '../../../../shared/components/market-header/market-header';
import { CatalogService } from '../../../catalog/data-access/catalog.service';
import { Product } from '../../../catalog/data-access/product.model';
import { ProductPhotos } from '../../components/product-photos/product-photos';

const notBlank = Validators.pattern(/\S/);
const upToTwoDecimals = Validators.pattern(/^\d{1,10}(\.\d{1,2})?$/);
const wholeNumber = Validators.pattern(/^\d+$/);
const maxQuantity = 2_147_483_647;

@Component({
  selector: 'app-product-editor-page',
  imports: [MarketHeader, ProductPhotos, ReactiveFormsModule, RouterLink],
  templateUrl: './product-editor-page.html',
  styleUrl: './product-editor-page.css',
})
export class ProductEditorPage {
  private readonly catalog = inject(CatalogService);
  private readonly notice = inject(NoticeService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  /** Null when adding a new product. */
  protected readonly productId = inject(ActivatedRoute).snapshot.paramMap.get('id');
  protected readonly imageUrls = signal<string[]>([]);
  protected readonly uploading = signal(false);

  protected readonly ready = signal(!this.productId);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly form = new FormGroup({
    name: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, notBlank, Validators.maxLength(120)],
    }),
    description: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, notBlank, Validators.maxLength(2000)],
    }),
    price: new FormControl<number | null>(null, [
      Validators.required,
      Validators.min(0.01),
      upToTwoDecimals,
    ]),
    quantity: new FormControl<number | null>(null, [
      Validators.required,
      Validators.min(0),
      Validators.max(maxQuantity),
      wholeNumber,
    ]),
  });

  constructor() {
    if (this.productId) this.load(this.productId);
  }

  private load(id: string): void {
    this.error.set('');
    this.catalog
      .getProduct(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (product) => this.fill(product),
        error: (response: HttpErrorResponse) =>
          this.error.set(
            response.status === 404
              ? 'This product no longer exists.'
              : 'Could not load the product. Please try again.',
          ),
      });
  }

  private fill(product: Product): void {
    const { name, description, price, quantity, imageUrls } = product;
    this.form.setValue({ name, description, price, quantity });
    this.imageUrls.set(imageUrls);
    this.ready.set(true);
  }

  protected save(): void {
    if (this.saving() || this.uploading()) return;
    this.error.set('');
    this.form.markAllAsTouched();
    const { name, description, price, quantity } = this.form.getRawValue();
    if (this.form.invalid || price === null || quantity === null) return;

    this.saving.set(true);
    const product = { name, description, price, quantity, imageUrls: this.imageUrls() };
    const request = this.productId
      ? this.catalog.updateProduct(this.productId, product)
      : this.catalog.createProduct(product);
    request
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(false)),
      )
      .subscribe({
        next: () => {
          this.notice.show(this.productId ? 'Changes saved.' : 'Product added.');
          void this.router.navigateByUrl('/seller/products');
        },
        error: (response: HttpErrorResponse) => this.showError(response.status),
      });
  }

  private showError(status: number): void {
    if (status === 401 || status === 403) return; // The interceptor handles these.
    this.error.set(
      status === 400
        ? 'Check the product details and try again.'
        : status === 404
          ? 'This product or one of its photos is no longer available to you.'
          : 'Could not save the product. Please try again.',
    );
  }
}
