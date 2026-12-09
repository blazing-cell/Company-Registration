
import {
  ChangeDetectorRef,
  Component,
  inject,
  OnInit
} from '@angular/core';

import { Router } from '@angular/router';
import { UserCompanyService } from '../../services/user-company';
import { UserSidebar } from '../../shared/user-sidebar/user-sidebar';
import { Company } from '../../interfaces/company';

@Component({
  selector: 'app-user-dashboard',
  standalone: true,
  imports: [UserSidebar],
  templateUrl: './user-dashboard.html',
  styleUrl: './user-dashboard.scss'
})
export class UserDashboard implements OnInit {
  private router = inject(Router);
  private companyService = inject(UserCompanyService);
  private cdr = inject(ChangeDetectorRef);

  userName = localStorage.getItem('userName') || 'User';

  companies: Company[] = [];
  isLoading = true;
  errorMessage = '';

  ngOnInit(): void {
    this.loadCompanies();
  }

  loadCompanies(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.companyService.getMyCompanies().subscribe({
      next: (data: Company[]) => {
        this.companies = Array.isArray(data) ? data : [];
        this.isLoading = false;
        this.cdr.detectChanges();

        console.log('My companies:', this.companies);
      },
      error: (error) => {
        console.error('Failed to load companies:', error);
        this.companies = [];
        this.errorMessage =
          'Unable to load your companies. Please try again.';
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  get totalCompanies(): number {
    return this.companies.length;
  }

  get activeCompanies(): number {
    return this.companies.filter(
      company => company.status === 'ACTIVE'
    ).length;
  }

  get inactiveCompanies(): number {
    return this.companies.filter(
      company => company.status === 'INACTIVE'
    ).length;
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('userName');
    localStorage.removeItem('userEmail');
    localStorage.removeItem('roles');
    localStorage.removeItem('role');

    this.router.navigate(['/login']);
  }

  startRegistration(): void {
    this.router.navigate(['/user/company-registration']);
  }
}
