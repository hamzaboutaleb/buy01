import { Component, DestroyRef, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { DeleteDialog } from '../../../../shared/components/delete-dialog/delete-dialog';
import { MarketHeader } from '../../../../shared/components/market-header/market-header';
import { PagedList } from '../../../../shared/data-access/paged-list';
import { ImageService, UploadedImage } from '../../data-access/image.service';

@Component({
  selector: 'app-seller-images-page',
  imports: [DeleteDialog, MarketHeader, RouterLink],
  templateUrl: './seller-images-page.html',
  styleUrl: './seller-images-page.css',
})
export class SellerImagesPage {
  private readonly images = inject(ImageService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly deleteDialog = viewChild.required(DeleteDialog);

  protected readonly list = new PagedList((page) => this.images.getImages(page));
  protected readonly uploading = signal(false);

  protected choose(input: HTMLInputElement): void {
    const files = [...(input.files ?? [])];
    input.value = '';
    if (!files.length || this.uploading()) return;

    this.uploading.set(true);
    this.images
      .upload(files)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.uploading.set(false)),
      )
      .subscribe((image) => this.list.prepend(image));
  }

  protected askToDelete({ id }: UploadedImage): void {
    this.deleteDialog().open({
      title: 'Delete this image?',
      details: 'You cannot undo this.',
      request: this.images.deleteImage(id),
      success: 'Image deleted.',
      onDeleted: () => this.list.remove(id),
    });
  }
}
