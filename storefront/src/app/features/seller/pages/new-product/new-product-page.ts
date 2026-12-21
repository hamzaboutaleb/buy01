import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { NoticeService } from '../../../../core/notice/notice.service';
import { MarketHeader } from '../../../../shared/components/market-header/market-header';
import { CatalogService } from '../../../catalog/data-access/catalog.service';

const notBlank = Validators.pattern(/\S/);
const upToTwoDecimals = Validators.pattern(/^\d{1,10}(\.\d{1,2})?$/);
const wholeNumber = Validators.pattern(/^\d+$/);
const maxQuantity = 2_147_483_647;

@Component({
  selector: 'app-new-product-page',
  imports: [MarketHeader, ReactiveFormsModule, RouterLink],
  templateUrl: './new-product-page.html',
  styleUrl: './new-product-page.css',
})
export class NewProductPage {
  private readonly catalog = inject(CatalogService);
  private readonly notice = inject(NoticeService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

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

  protected save(): void {
    if (this.saving()) return;
    this.error.set('');
    this.form.markAllAsTouched();
    const { name, description, price, quantity } = this.form.getRawValue();
    if (this.form.invalid || price === null || quantity === null) return;

    this.saving.set(true);
    this.catalog
      .createProduct({ name, description, price, quantity, imageUrls: [] })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(false)),
      )
      .subscribe({
        next: () => {
          this.notice.show('Product added.');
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
        : 'Could not add the product. Please try again.',
    );
  }
}
