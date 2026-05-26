import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

const AUTH_LOGIN_URL = 'http://localhost:4200/?logout=1';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  if (auth.isLoggedIn()) {
    return true;
  }
  // SSO: redirige vers le login du module auth (port 4200)
  window.location.href = AUTH_LOGIN_URL;
  return false;
};

export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (auth.isAdmin()) {
    return true;
  }
  router.navigate(['/feed']);
  return false;
};

// Guard utilise pour les anciennes routes /login et /register du social :
// on les neutralise et on renvoie vers le login auth.
export const externalLoginRedirect: CanActivateFn = () => {
  window.location.href = AUTH_LOGIN_URL;
  return false;
};
