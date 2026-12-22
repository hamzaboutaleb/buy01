import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { EMPTY, Observable, catchError, concatMap, from } from 'rxjs';
import { NoticeService } from '../../../core/notice/notice.service';
import { fetchPage } from '../../../shared/data-access/paged-list';

const maxBytes = 2 * 1024 * 1024;

export interface UploadedImage {
  id: string;
  url: string;
}

@Injectable({ providedIn: 'root' })
export class ImageService {
  private readonly http = inject(HttpClient);
  private readonly notice = inject(NoticeService);

  getImages(page: number) {
    return fetchPage<UploadedImage>(this.http, '/me/images', page);
  }

  deleteImage(id: string) {
    return this.http.delete<void>(`/media/images/${encodeURIComponent(id)}`, { timeout: 15000 });
  }

  /** Emits each uploaded image. Shows a notice for a file that fails and continues with the rest. */
  upload(files: File[]): Observable<UploadedImage> {
    const refused = files.find((file) => !isAcceptedImage(file));
    if (refused) {
      this.showRefused(refused);
      return EMPTY;
    }
    return from(files).pipe(
      concatMap((file) =>
        this.uploadOne(file).pipe(
          catchError((error: HttpErrorResponse) => {
            this.showFailure(file, error.status);
            return EMPTY;
          }),
        ),
      ),
    );
  }

  private uploadOne(file: File) {
    const body = new FormData();
    body.append('file', file);
    return this.http.post<UploadedImage>('/media/images', body, { timeout: 30000 });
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

function isAcceptedImage({ type, size }: File): boolean {
  return ['image/jpeg', 'image/png'].includes(type) && size > 0 && size <= maxBytes;
}
