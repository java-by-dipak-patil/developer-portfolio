import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Adds "Authorization: Bearer <token>" to admin requests, and ends the session if the API says 401.
 *
 * The token is only attached where the API requires it (mirrors SecurityConfig): Spring rejects an
 * invalid token even on public endpoints, so attaching a stale token everywhere could break public pages.
 */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const token = auth.token();

  if (!token || !needsToken(request)) {
    return next(request);
  }

  return next(request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })).pipe(
    catchError(error => {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        auth.logout('expired'); // token expired or revoked
      }
      return throwError(() => error);
    })
  );
};

function needsToken(request: HttpRequest<unknown>): boolean {
  const url = request.url;
  if (!url.startsWith('/api/') || url === '/api/auth/login') {
    return false;
  }
  if (request.method === 'GET') {
    return url.startsWith('/api/contact'); // the inbox is the only admin-only read
  }
  return !(request.method === 'POST' && url === '/api/contact'); // the contact form is public
}
