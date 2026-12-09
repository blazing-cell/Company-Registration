
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PasswordSetupService } from '../../services/password-setup';
import { ToastService } from '../../services/toat';

@Component({
  selector: 'app-setup-password',
  standalone: true,
imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './setup-password.html',
  styleUrl: './setup-password.scss'
})
export class SetupPassword implements OnInit {

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private passwordSetupService = inject(PasswordSetupService);
  private toastService = inject(ToastService);
  private cdr=inject(ChangeDetectorRef)

  token = '';
  password = '';
  confirmPassword = '';

  loading = true;
  submitting = false;
  invitationValid = false;

  ngOnInit(): void {
    this.token = this.route.snapshot.queryParamMap.get('token') ?? '';
      localStorage.clear();
    if (!this.token) {
      this.loading = false;
      this.toastService.show('Invitation token is missing.',"error");
      return;
    }

    this.passwordSetupService.validateInvitation(this.token).subscribe({
      next: () => {
        this.invitationValid = true;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.loading = false;
        this.toastService.show(
          'This invitation is invalid or has expired.',"error"
        );
      }
    });
  }

  submitPassword(): void {
    if (this.password.length < 8) {
      this.toastService.show(
        'Password must contain at least 8 characters.',"error"
      );
      return;
    }

    if (this.password !== this.confirmPassword) {
      this.toastService.show('Passwords do not match.',"error");
      return;
    }

    this.submitting = true;

    this.passwordSetupService
      .setPassword(this.token, this.password)
      .subscribe({
        next: () => {
          this.submitting = false;
          this.toastService.show(
            'Password set successfully. You can now log in.',"success"
          );
          this.router.navigate(['/login']);
        },
        error: () => {
          this.submitting = false;
          this.toastService.show(
            'Unable to set password. The invitation may have expired.',"success"
          );
        }
      });
  }
}
