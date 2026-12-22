import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, ElementRef, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable, finalize } from 'rxjs';
import { NoticeService } from '../../../../core/notice/notice.service';

export interface Deletion {
  title: string;
  details: string;
  request: Observable<void>;
  success: string;
  onDeleted: () => void;
}

@Component({
  selector: 'app-delete-dialog',
  templateUrl: './delete-dialog.html',
  styleUrl: './delete-dialog.css',
})
export class DeleteDialog {
  private readonly notice = inject(NoticeService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  protected readonly deletion = signal<Deletion | null>(null);
  protected readonly deleting = signal(false);
  protected readonly error = signal('');

  open(deletion: Deletion): void {
    if (this.deleting()) return;
    this.deletion.set(deletion);
    this.error.set('');
    this.dialog().nativeElement.showModal();
  }

  protected confirm(): void {
    const deletion = this.deletion();
    if (!deletion || this.deleting()) return;
    this.deleting.set(true);
    this.error.set('');
    deletion.request
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.deleting.set(false)),
      )
      .subscribe({
        next: () => this.finish(deletion),
        error: (response: HttpErrorResponse) => {
          // Already deleted, for example in another tab.
          if (response.status === 404) this.finish(deletion);
          else this.error.set(describe(response));
        },
      });
  }

  private finish(deletion: Deletion): void {
    this.dialog().nativeElement.close();
    deletion.onDeleted();
    this.notice.show(deletion.success);
  }
}

function describe({ status, error }: HttpErrorResponse): string {
  // On a conflict, the API explains what still uses the item.
  return (status === 409 && error?.detail) || 'Could not delete it. Please try again.';
}
