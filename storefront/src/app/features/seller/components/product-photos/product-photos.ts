import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, model } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { EMPTY, catchError, concatMap, finalize, from } from 'rxjs';
import { NoticeService } from '../../../../core/notice/notice.service';
import { ImageService, isAcceptedImage } from '../../data-access/image.service';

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
    const refused = files.find((file) => !isAcceptedImage(file));
    if (refused) {
      this.showRefused(refused);
      return;
    }
    this.upload(files);
  }

  protected remove(url: string): void {
    this.imageUrls.update((urls) => urls.filter((other) => other !== url));
  }

  private upload(files: File[]): void {
    this.uploading.set(true);
    from(files)
      .pipe(
        concatMap((file) =>
          this.images.upload(file).pipe(
            catchError((error: HttpErrorResponse) => {
              this.showFailure(file, error.status);
              return EMPTY;
            }),
          ),
        ),
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.uploading.set(false)),
      )
      .subscribe(({ url }) => this.imageUrls.update((urls) => [...urls, url]));
  }

  private showFailure(file: File, status: number): void {
    if (status === 401 || status === 403) return; // The interceptor handles these.
    if (status === 400 || status === 413) this.showRefused(file);
    else this.notice.show(`Could not upload “${file.name}”. Please try again.`);
  }

  private showRefused(file: File): void {
    this.notice.show(`“${file.name}” must be a JPEG or PNG up to 2 MB and 16 megapixels.`);
  }
}
