
import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Auth } from '../../services/auth';
import { ToastService } from '../../services/toat';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss'
})
export class Login implements OnInit {
  private auth = inject(Auth);
  private toast = inject(ToastService);
  private router = inject(Router);

  email = '';
  password = '';
  isLoading = false;
  
    ngOnInit(): void {
      localStorage.clear();
    }
  onSubmit(): void {
    if (this.isLoading) {
      return;
    }

    if (!this.email.trim() || !this.password) {
      this.toast.show('Please enter your email and password.', 'error');
      return;
    }

    this.isLoading = true;

    this.auth.login(this.email.trim(), this.password).subscribe({
     
next: (response) => {
  localStorage.setItem('token', response.token);
  localStorage.setItem('userId', String(response.id));
  localStorage.setItem('userName', response.name);
  localStorage.setItem('userEmail', response.email);

  
  localStorage.setItem('roles', JSON.stringify(response.roles));

  this.isLoading = false;

  this.toast.show(
    response.message || 'Login successful!',
    'success'
  );

  if (response.roles.includes('ADMIN')) {
    this.router.navigate(['/dashboard']);
  } else if (response.roles.includes('USER')) {
    this.router.navigate(['/user-dashboard']);
  } else {
    localStorage.clear();
    this.toast.show(
      'Your account does not have an authorized role.',
      'error'
    );
  }
}
,
      error: (error) => {
        this.isLoading = false;

        const message =
          error.error?.message ||
          (error.status === 0
            ? 'Cannot connect to the server. Please try again.'
            : 'Login failed. Check your email and password.');

        this.toast.show(message, 'error');
      }
    });
  }
}
