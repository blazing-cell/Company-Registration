
import {
  HttpInterceptorFn,
  HttpErrorResponse
} from '@angular/common/http';

import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const token = localStorage.getItem('token');

  const isBackendRequest = req.url.startsWith(
    'http://localhost:8080/'
  );

  const isAuthRequest =
    req.url.includes('/api/auth/login') ||
    req.url.includes('/api/auth/register');

  const authRequest =
    token && isBackendRequest
      ? req.clone({
          setHeaders: {
            Authorization: `Bearer ${token}`
          }
        })
      : req;

  return next(authRequest).pipe(
    catchError((error: HttpErrorResponse) => {
      
      if (
        error.status === 401 &&
        token &&
        isBackendRequest &&
        !isAuthRequest
      ) {
        
        
        localStorage.removeItem('token');
        localStorage.removeItem('role');
        localStorage.removeItem('userName');

        router.navigateByUrl('/login');
      }

      return throwError(() => error);
    })
  );
};
