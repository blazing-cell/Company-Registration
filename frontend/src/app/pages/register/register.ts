
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Auth } from '../../services/auth';
import { ToastService } from '../../services/toat';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.scss'
})
export class Register {
  private auth = inject(Auth);
  private toast = inject(ToastService);
  private router = inject(Router);

  name = '';
  email = '';
  password = '';
  confirmPassword = '';
  isLoading = false;

  onSubmit(): void {
    if (this.isLoading) {
      return;
    }

    if (!this.name.trim() || !this.email.trim() || !this.password) {
      this.toast.show('Please fill in all required fields.', 'error');
      return;
    }

    if (this.password !== this.confirmPassword) {
      this.toast.show('Passwords do not match.', 'error');
      return;
    }

    if (this.password.length < 8) {
      this.toast.show(
        'Password must contain at least 8 characters.',
        'error'
      );
      return;
    }

    this.isLoading = true;

    this.auth.register(
      this.name.trim(),
      this.email.trim(),
      this.password
    ).subscribe({
      next: (response) => {
        this.isLoading = false;

        this.toast.show(
          response.message || 'Registration successful!',
          'success'
        );

        this.router.navigate(['/login']);
      },
      error: (error) => {
        this.isLoading = false;

        const message =
          error.error?.message ||
          (error.status === 0
            ? 'Cannot connect to the server. Please try again.'
            : 'Registration failed. Please check your details.');

        this.toast.show(message, 'error');
      }
    });
  }
}
