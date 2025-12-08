import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent {
  title = 'Agri-Connect';
  constructor(public router: Router, public auth: AuthService) {}

  isAuthPage(): boolean {
    const url = this.router.url.split('?')[0];
    return url === '/login' || url === '/register';
  }

  showPublicNav(): boolean {
    // Hide public nav on auth pages; show after login or on other routes
    return !this.isAuthPage() && !this.auth.isLoggedIn();
  }

  showAuthActions(): boolean {
    // Show Login/Register only when not logged in and not on auth pages
    return !this.auth.isLoggedIn() && !this.isAuthPage();
  }

  showAppNav(): boolean {
    // Show app navigation when logged in
    return this.auth.isLoggedIn();
  }
}
