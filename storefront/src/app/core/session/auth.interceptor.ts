import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { SessionService } from './session.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (request.url !== '/me' && request.url !== '/me/avatar') return next(request);

  const session = inject(SessionService);
  const router = inject(Router);
  const token = session.accessToken();
  const headers = { Authorization: `Bearer ${token}` };
  return next(token ? request.clone({ setHeaders: headers }) : request).pipe(
    tap({
      error: (error: HttpErrorResponse) => {
        if (error.status === 401 && token === session.accessToken()) {
          session.clear();
          void router.navigateByUrl('/login', { replaceUrl: true });
        }
      },
    }),
  );
};
