import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MarketHeader } from '../../../../shared/components/market-header/market-header';

@Component({
  selector: 'app-seller-images-page',
  imports: [MarketHeader, RouterLink],
  templateUrl: './seller-images-page.html',
  styleUrl: './seller-images-page.css',
})
export class SellerImagesPage {
  protected readonly images = [
    '#f3c9a5',
    '#a9cbe8',
    '#b9d8c2',
    '#e8c4cf',
    '#d9cff0',
    '#f0dfa8',
  ].map((color) => ({ id: color, url: sampleImage(color) }));
}

function sampleImage(color: string): string {
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1 1"><path fill="${color}" d="M0 0h1v1H0z"/></svg>`;
  return `data:image/svg+xml,${encodeURIComponent(svg)}`;
}
