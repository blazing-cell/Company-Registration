
import { inject } from '@angular/core';
import {
  CanActivateFn,
  Router
} from '@angular/router';

export const roleGuard: CanActivateFn = (route) => {
  const router = inject(Router);

  const token = localStorage.getItem('token');
  const requiredRole = route.data['role'] as string;

  if (!token) {
    return router.createUrlTree(['/login']);
  }

  let roles: string[];

  try {
    roles = JSON.parse(
      localStorage.getItem('roles') || '[]'
    );
  } catch {
    return router.createUrlTree(['/login']);
  }

  if (!Array.isArray(roles)) {
    return router.createUrlTree(['/login']);
  }

  if (roles.includes(requiredRole)) {
    return true;
  }

  if (roles.includes('ADMIN')) {
    return router.createUrlTree(['/dashboard']);
  }

  if (roles.includes('USER')) {
    return router.createUrlTree(['/user-dashboard']);
  }

  return router.createUrlTree(['/login']);
};
