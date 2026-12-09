
import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { ToastService } from '../services/toat';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  const toast=inject(ToastService);
  const token = localStorage.getItem('token');

  if (!token) {
    toast.show("No token present",'error')
    return router.createUrlTree(['/login'], {
      queryParams: { returnUrl: state.url }
    });
  }

  try {
    const parts = token.split('.');

    // A JWT must contain three parts.
    if (parts.length !== 3 || !parts[1]) {
      throw new Error('Invalid JWT structure');
    }

    const base64 = parts[1]
      .replace(/-/g, '+')
      .replace(/_/g, '/');

    const decodedPayload = atob(
      base64.padEnd(
        base64.length + (4 - base64.length % 4) % 4,
        '='
      )
    );

    const claims = JSON.parse(decodedPayload);
    const expiration = claims.exp;

    if (
      typeof expiration !== 'number' ||
      !Number.isFinite(expiration) ||
      Date.now() >= expiration * 1000
    ) {
      throw new Error('JWT expired or invalid');
    }

    return true;
  } catch {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('userName');
   toast.show("Token Expired",'error')
    return router.createUrlTree(['/login'], {
      queryParams: { returnUrl: state.url }
    });
  }
};
