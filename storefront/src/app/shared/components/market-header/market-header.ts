import { Component, inject, input } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { SessionService } from '../../../core/session/session.service';

@Component({
  selector: 'app-market-header',
  imports: [RouterLink],
  templateUrl: './market-header.html',
  styleUrl: './market-header.css',
})
export class MarketHeader {
  private readonly router = inject(Router);
  protected readonly session = inject(SessionService);
  readonly onProfile = input(false);

  protected signOut(): void {
    this.session.clear();
    void this.router.navigateByUrl('/');
  }
}
