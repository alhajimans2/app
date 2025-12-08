import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent implements OnInit {
  loginForm!: FormGroup;
  registerForm!: FormGroup;
  loading = false;
  errorMessage = '';
  successMessage = '';
  activeTab: 'login' | 'register' = 'login';
  showPassword = false;
  showConfirmPassword = false;
  rememberMe = false;

  onRememberMeChange(event: Event): void {
    this.rememberMe = (event.target as HTMLInputElement).checked;
  }

  userTypes = [
    { value: 'FARMER', label: '👨‍🌾 Farmer', icon: 'bi-flower1' },
    { value: 'BUYER', label: '🛍️ Buyer', icon: 'bi-bag' },
    { value: 'ADMIN', label: '👨‍💼 Admin', icon: 'bi-shield-check' }
  ];

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.initializeForms();
  }

  initializeForms(): void {
    this.loginForm = this.formBuilder.group({
      loginIdentifier: ['', [Validators.required, Validators.pattern(/^[^\s@]+@[^\s@]+\.[^\s@]+$|^\+?[0-9]{7,15}$/)]],
      password: ['', Validators.required]
    });

    this.registerForm = this.formBuilder.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^\+?[0-9]{7,15}$/)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', Validators.required],
      userType: ['FARMER', Validators.required],
      location: ['Default Location', Validators.required],
      terms: [false, Validators.requiredTrue]
    }, { validators: this.passwordMatchValidator });
  }

  passwordMatchValidator(group: FormGroup): { [key: string]: any } | null {
    const password = group.get('password')?.value;
    const confirmPassword = group.get('confirmPassword')?.value;
    return password === confirmPassword ? null : { passwordMismatch: true };
  }

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  toggleConfirmPasswordVisibility(): void {
    this.showConfirmPassword = !this.showConfirmPassword;
  }

  switchTab(tab: 'login' | 'register'): void {
    this.activeTab = tab;
    this.errorMessage = '';
    this.successMessage = '';
  }

  onLoginSubmit(): void {
    if (this.loginForm.invalid) {
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    const { loginIdentifier, password } = this.loginForm.value;

    this.authService.login(loginIdentifier, password).subscribe(
      response => {
        this.loading = false;
        this.successMessage = response.message || 'Login successful! Redirecting...';
        setTimeout(() => this.router.navigate(['/dashboard']), 1500);
      },
      error => {
        this.loading = false;
        if (error.status === 401 || error.status === 404) {
          this.errorMessage = error.error?.message || 'Invalid email/phone number or password.';
        } else if (error.error?.message) {
          this.errorMessage = error.error.message;
        } else {
          this.errorMessage = 'An unexpected error occurred during login.';
        }
      }
    );
  }

  onRegisterSubmit(): void {
    if (this.registerForm.invalid) {
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    const formData = this.registerForm.value;
    delete formData.terms;

    this.authService.register(formData).subscribe(
      response => {
        this.loading = false;
        this.successMessage = response.message || 'Account created successfully! Please log in.';
        setTimeout(() => {
          this.registerForm.reset();
          this.switchTab('login');
          this.router.navigate(['/dashboard']); // Redirect to dashboard after successful registration and login
        }, 1500);
      },
      error => {
        this.loading = false;
        // Handle validation errors
        if (error.error?.details) {
          const details = error.error.details;
          const errorMessages = Object.values(details).join(', ');
          this.errorMessage = errorMessages || error.error.message || 'Registration failed. Please check your input.';
        } else {
          this.errorMessage = error.error?.message || error.message || 'Registration failed. Please try again.';
        }
      }
    );
  }

  simulateSocialLogin(provider: string): void {
    this.loading = true;
    setTimeout(() => {
      this.loading = false;
      this.successMessage = `Logging in with ${provider}...`;
      setTimeout(() => this.router.navigate(['/home']), 1500);
    }, 1500);
  }
}
