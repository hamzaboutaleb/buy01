import { HttpClient } from '@angular/common/http';
import { DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable, finalize, map } from 'rxjs';

const pageSize = 20;

export interface Page<T> {
  items: T[];
  hasNext: boolean;
}

export function fetchPage<T>(http: HttpClient, url: string, page: number): Observable<Page<T>> {
  return http
    .get<T[]>(url, { params: { page, size: pageSize }, observe: 'response', timeout: 10000 })
    .pipe(
      map(({ body, headers }) => {
        if (!Array.isArray(body)) throw new Error('Expected a list.');
        return { items: body, hasNext: headers.get('X-Has-Next') === 'true' };
      }),
    );
}

/** Loads items page by page. Create it in a component field so it stops with the component. */
export class PagedList<T extends { id: string }> {
  private readonly destroyRef = inject(DestroyRef);
  private nextPage = 0;

  readonly items = signal<T[]>([]);
  readonly loading = signal(false);
  readonly failed = signal(false);
  readonly hasNext = signal(true);

  constructor(private readonly fetch: (page: number) => Observable<Page<T>>) {
    this.loadMore();
  }

  prepend(item: T): void {
    this.items.update((items) => [item, ...items]);
    this.realignNextPage();
  }

  remove(id: string): void {
    this.items.update((items) => items.filter((item) => item.id !== id));
    this.realignNextPage();
    if (!this.items().length) this.loadMore();
  }

  loadMore(): void {
    if (this.loading() || !this.hasNext()) return;
    this.loading.set(true);
    this.failed.set(false);
    this.fetch(this.nextPage)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.loading.set(false)),
      )
      .subscribe({
        next: ({ items, hasNext }) => {
          const byId = new Map(this.items().map((item) => [item.id, item]));
          for (const item of items) byId.set(item.id, item);
          this.items.set([...byId.values()]);
          this.hasNext.set(hasNext);
          this.nextPage++;
        },
        error: () => this.failed.set(true),
      });
  }

  /** Adding or removing an item moves the later ones, so continue from the first missing one. */
  private realignNextPage(): void {
    this.nextPage = Math.floor(this.items().length / pageSize);
  }
}
