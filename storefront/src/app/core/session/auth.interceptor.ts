import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { NoticeService } from '../notice/notice.service';
import { SessionService } from './session.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (!needsToken(request)) return next(request);

  const session = inject(SessionService);
  const router = inject(Router);
  const notice = inject(NoticeService);
  const token = session.accessToken();
  const headers = { Authorization: `Bearer ${token}` };
  return next(token ? request.clone({ setHeaders: headers }) : request).pipe(
    tap({
      error: (error: HttpErrorResponse) => {
        if (error.status === 401 && token === session.accessToken()) {
          session.clear();
          void router.navigateByUrl('/login', { replaceUrl: true });
        } else if (error.status === 403) {
          notice.show('Your account is not allowed to do that.');
        }
      },
    }),
  );
};

/** Public reads stay token-free, so an expired session cannot break browsing. */
function needsToken({ method, url }: HttpRequest<unknown>): boolean {
  if (isUnder('/me', url)) return true;
  return method !== 'GET' && (isUnder('/products', url) || isUnder('/media/images', url));
}

function isUnder(path: string, url: string): boolean {
  return url === path || url.startsWith(`${path}/`);
}
