import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

const maxBytes = 2 * 1024 * 1024;

export interface UploadedImage {
  id: string;
  url: string;
}

@Injectable({ providedIn: 'root' })
export class ImageService {
  private readonly http = inject(HttpClient);

  upload(file: File) {
    const body = new FormData();
    body.append('file', file);
    return this.http.post<UploadedImage>('/media/images', body, { timeout: 30000 });
  }
}

export function isAcceptedImage({ type, size }: File): boolean {
  return ['image/jpeg', 'image/png'].includes(type) && size > 0 && size <= maxBytes;
}
