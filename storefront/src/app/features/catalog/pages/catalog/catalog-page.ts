import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, of } from 'rxjs';
import { SessionService } from '../../../../core/session/session.service';
import { CatalogService } from '../../data-access/catalog.service';

@Component({
  selector: 'app-catalog-page',
  imports: [RouterLink],
  templateUrl: './catalog-page.html',
  styleUrl: './catalog-page.css',
})
export class CatalogPage {
  protected readonly session = inject(SessionService);
  protected readonly count = toSignal(
    inject(CatalogService)
      .getProductCount()
      .pipe(catchError(() => of(null))),
  );
}
