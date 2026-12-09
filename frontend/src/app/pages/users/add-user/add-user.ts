
import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { ToastService } from '../../../services/toat';
import { Sidebar } from '../../../shared/sidebar/sidebar';

@Component({
  selector: 'app-add-user',
  standalone: true,
  imports: [CommonModule, FormsModule,Sidebar],
  templateUrl: './add-user.html',
  styleUrl: './add-user.scss'
})
export class AddUser {

  private http = inject(HttpClient);
  private router = inject(Router);
  private toastService = inject(ToastService);

  name = '';
  email = '';
  submitting = false;

  createUser(): void {
    if (!this.name.trim() || !this.email.trim()) {
      this.toastService.show('Name and email are required.',"error");
      return;
    }

    this.submitting = true;

    this.http.post('http://localhost:8080/api/admin/users', {
      name: this.name.trim(),
      email: this.email.trim()
    }).subscribe({
      next: () => {
        this.submitting = false;
        this.toastService.show(
          'User created. A password setup invitation has been sent.',"success"
        );
        this.router.navigate(['/users']);
      },
      error: (error) => {
        this.submitting = false;

        const message =
          error.error?.message ||
          'Unable to create user. Please check the details and try again.';

        this.toastService.show(message,"error");
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/users']);
  }
}
