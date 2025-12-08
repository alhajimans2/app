import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, RouterStateSnapshot, Router, UrlTree } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({ providedIn: 'root' })
export class AuthRoleGuard implements CanActivate {
  constructor(private auth: AuthService, private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean | UrlTree {
    // Require login
    if (!this.auth.isLoggedIn()) {
      return this.router.parseUrl('/login');
    }

    const roles: string[] = route.data?.['roles'] || [];
    if (!roles.length) {
      return true;
    }

    const user = this.auth.getCurrentUser();
    const role = String(user?.userType || '').toUpperCase();
    if (roles.includes(role)) {
      return true;
    }

    // Fallback: send to dashboard
    return this.router.parseUrl('/dashboard');
  }
}
