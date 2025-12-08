import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { SupportService } from '../../../services/support.service';

@Component({
  selector: 'app-support',
  templateUrl: './support.component.html',
  styleUrls: ['./support.component.scss']
})
export class SupportComponent implements OnInit {
  supportForm!: FormGroup;
  loading = false;
  successMessage: string = '';
  errorMessage: string = '';

  constructor(
    private fb: FormBuilder,
    private supportService: SupportService
  ) { }

  ngOnInit(): void {
    this.supportForm = this.fb.group({
      subject: ['', Validators.required],
      description: ['', Validators.required],
      contactEmail: ['', [Validators.email]], // Optional, with email validation
      contactPhoneNumber: ['', [Validators.pattern(/^\+?[0-9]{7,15}$/)]] // Optional, with phone number validation
    });
  }

  onSubmit(): void {
    this.clearMessages();
    if (this.supportForm.invalid) {
      this.errorMessage = 'Please fill in the required fields and provide a valid contact email or phone number.';
      return;
    }

    this.loading = true;
    this.supportService.submitSupportRequest(this.supportForm.value).subscribe(
      response => {
        this.loading = false;
        this.successMessage = response.message || 'Support request submitted successfully!';
        this.supportForm.reset();
      },
      error => {
        this.loading = false;
        this.errorMessage = error.error?.message || 'Failed to submit support request. Please try again.';
      }
    );
  }

  clearMessages(): void {
    this.successMessage = '';
    this.errorMessage = '';
  }

}