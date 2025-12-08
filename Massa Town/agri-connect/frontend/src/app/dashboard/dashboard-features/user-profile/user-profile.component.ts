import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../../services/auth.service';
import { User } from '../../../dto/UserDTO';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

@Component({
  selector: 'app-user-profile',
  templateUrl: './user-profile.component.html',
  styleUrls: ['./user-profile.component.scss']
})
export class UserProfileComponent implements OnInit {
  currentUser: User | null = null;
  profileForm!: FormGroup;
  loading = false;
  successMessage: string = '';
  errorMessage: string = '';
  editMode = false;

  constructor(
    private authService: AuthService,
    private fb: FormBuilder
  ) { }

  ngOnInit(): void {
    this.authService.currentUser$.subscribe((user: User | null) => {
      this.currentUser = user;
      this.initializeForm();
    });
  }

  initializeForm(): void {
    if (this.currentUser) {
      this.profileForm = this.fb.group({
        firstName: [this.currentUser.firstName, Validators.required],
        lastName: [this.currentUser.lastName, Validators.required],
        email: [this.currentUser.email, [Validators.required, Validators.email]],
        phoneNumber: [this.currentUser.phoneNumber, [Validators.required, Validators.pattern(/^\+?[0-9]{7,15}$/)]],
        location: [this.currentUser.location || ''],
        bio: [this.currentUser.bio || '']
      });
    } else {
      // Handle case where no user is logged in, perhaps redirect to login
      this.profileForm = this.fb.group({
        firstName: ['', Validators.required],
        lastName: ['', Validators.required],
        email: ['', [Validators.required, Validators.email]],
        phoneNumber: ['', [Validators.required, Validators.pattern(/^\+?[0-9]{7,15}$/)]],
        location: [''],
        bio: ['']
      });
    }
  }

  toggleEditMode(): void {
    this.editMode = !this.editMode;
    if (!this.editMode) {
      this.profileForm.patchValue(this.currentUser!); // Reset form if cancelling edit
    }
  }

  onSubmit(): void {
    this.clearMessages();
    if (this.profileForm.invalid) {
      this.errorMessage = 'Please fill in all required fields correctly.';
      return;
    }

    this.loading = true;
    // TODO: Implement API call to update user profile
    // In a real app, you would call a userService.updateProfile(this.profileForm.value)

    // Mock success/error
    setTimeout(() => {
      this.loading = false;
      this.successMessage = 'Profile updated successfully!';
      this.currentUser = { ...this.currentUser!, ...this.profileForm.value }; // Update local user object
      this.authService.updateCurrentUser(this.currentUser); // Update user in auth service
      this.editMode = false;
    }, 1000);
    // For mock error:
    // setTimeout(() => {
    //   this.loading = false;
    //   this.errorMessage = 'Failed to update profile. Please try again.';
    // }, 1000);
  }

  clearMessages(): void {
    this.successMessage = '';
    this.errorMessage = '';
  }

}
