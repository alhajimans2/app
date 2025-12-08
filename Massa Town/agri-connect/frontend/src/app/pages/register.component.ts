import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.scss']
})
export class RegisterComponent implements OnInit {
  registrationForm!: FormGroup;
  loading = false;
  errorMessage = '';
  successMessage = '';
  showPassword = false;
  showConfirmPassword = false;

  userTypes = [
    { value: 'FARMER', label: '👨‍🌾 Farmer', icon: 'bi-flower1' },
    { value: 'BUYER', label: '🛍️ Buyer', icon: 'bi-bag' },
    { value: 'ADMIN', label: '👨‍💼 Admin', icon: 'bi-shield-check' }
  ];

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.registrationForm = this.formBuilder.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^\+?[0-9]{7,15}$/)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', Validators.required],
      userType: ['FARMER', Validators.required],
      location: ['']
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

  onSubmit(): void {
    if (this.registrationForm.invalid) {
      this.registrationForm.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    const formData = { ...this.registrationForm.value };
    // Keep confirmPassword as backend requires it
    // Add default location if not provided
    if (!formData.location || formData.location.trim() === '') {
      formData.location = 'Default Location';
    }

    this.authService.register(formData).subscribe({
      next: (response) => {
        this.loading = false;
        this.successMessage = response.message || 'Registration successful! Please log in.';
        this.registrationForm.reset();
        setTimeout(() => this.router.navigate(['/login']), 2000);
      },
      error: (error) => {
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
    });
  }
}
