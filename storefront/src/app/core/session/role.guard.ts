import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AccountRole, SessionService } from './session.service';

export function roleGuard(role: AccountRole): CanActivateFn {
  return () => {
    const session = inject(SessionService);
    const router = inject(Router);
    if (!session.signedIn()) return router.parseUrl('/login');
    return session.role() === role || router.parseUrl('/');
  };
}
