import { Component, input } from '@angular/core';

@Component({
  selector: 'app-product-photos',
  templateUrl: './product-photos.html',
  styleUrl: './product-photos.css',
})
export class ProductPhotos {
  readonly imageUrls = input.required<string[]>();
  protected readonly maxPhotos = 8;
}
