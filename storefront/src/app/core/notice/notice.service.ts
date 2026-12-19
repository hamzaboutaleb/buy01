import { Injectable, signal } from '@angular/core';

const visibleForMs = 8000;

@Injectable({ providedIn: 'root' })
export class NoticeService {
  private readonly current = signal('');
  private hideTimer?: ReturnType<typeof setTimeout>;
  readonly message = this.current.asReadonly();

  show(message: string): void {
    clearTimeout(this.hideTimer);
    this.current.set(message);
    this.hideTimer = setTimeout(() => this.dismiss(), visibleForMs);
  }

  dismiss(): void {
    clearTimeout(this.hideTimer);
    this.current.set('');
  }
}
