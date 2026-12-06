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
  protected readonly samples = [
    { art: 'vase', name: 'Painted ceramic vase', seller: 'Atelier Safi', price: 240 },
    { art: 'basket', name: 'Palm leaf tote', seller: 'Dar Noura', price: 180 },
    { art: 'slippers', name: 'Leather babouches', seller: 'Fès Leather', price: 320 },
    { art: 'cushion', name: 'Woven wool cushion', seller: 'Atlas Loom', price: 210 },
  ];

  protected readonly session = inject(SessionService);
  protected readonly count = toSignal(
    inject(CatalogService)
      .getProductCount()
      .pipe(catchError(() => of(null))),
  );
}
