import { Component, DestroyRef, inject, model } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { NoticeService } from '../../../../core/notice/notice.service';
import { ImageService } from '../../data-access/image.service';

@Component({
  selector: 'app-product-photos',
  templateUrl: './product-photos.html',
  styleUrl: './product-photos.css',
})
export class ProductPhotos {
  readonly imageUrls = model.required<string[]>();
  readonly uploading = model(false);

  private readonly images = inject(ImageService);
  private readonly notice = inject(NoticeService);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly maxPhotos = 8;

  protected choose(input: HTMLInputElement): void {
    const files = [...(input.files ?? [])];
    input.value = '';
    if (!files.length || this.uploading()) return;

    if (files.length > this.maxPhotos - this.imageUrls().length) {
      this.notice.show(`A product can have up to ${this.maxPhotos} photos.`);
      return;
    }
    this.uploading.set(true);
    this.images
      .upload(files)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.uploading.set(false)),
      )
      .subscribe(({ url }) => this.imageUrls.update((urls) => [...urls, url]));
  }

  protected remove(url: string): void {
    this.imageUrls.update((urls) => urls.filter((other) => other !== url));
  }
}
