import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

const MAIN_APP_LOGIN = 'http://localhost:4201/login';

export const ssoEntryGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const token = auth.getAccessToken();
  if (!token) {
    window.location.href = MAIN_APP_LOGIN;
    return false;
  }
  const role = auth.user()?.role ?? auth.decodeRoleFromToken();
  const target = role === 'ROLE_ADMIN' ? '/admin/resources' : '/user/resources';
  router.navigateByUrl(target);
  return false;
};
