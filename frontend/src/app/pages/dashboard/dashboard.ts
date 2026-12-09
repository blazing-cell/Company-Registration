
import {
  Component,
  OnInit,
  inject,
  ChangeDetectorRef
} from '@angular/core';
import { RouterLink } from '@angular/router';
import { DashboardSummary } from '../../interfaces/dashboard-summary';
import { CompanySummary } from '../../interfaces/company-summary';
import { Dashboard as DashboardService } from '../../services/dashboard';
import { DatePipe } from '@angular/common';
import { Sidebar } from '../../shared/sidebar/sidebar';
@Component({
  selector: 'app-dashboard',
 imports: [RouterLink, DatePipe, Sidebar],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class Dashboard implements OnInit {
  private dashboardService = inject(DashboardService);
private cdr = inject(ChangeDetectorRef);
  userName = localStorage.getItem('userName') || 'Admin';

  summary: DashboardSummary = {
    totalCompanies: 0,
    activeCompanies: 0,
    inactiveCompanies: 0,
    recentCompanies: []
  };

  loading = true;
  errorMessage = '';

  get recentCompanies(): CompanySummary[] {
    return this.summary.recentCompanies;
  }

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;
    this.errorMessage = '';

    this.dashboardService.getSummary().subscribe({
      next: (data) => {
        this.summary = data;
        this.loading = false;
         this.cdr.detectChanges();
        
      },
    error: (error) => {
  console.error('HTTP status:', error.status);
  console.error('Error message:', error.message);
  console.error('Response body:', error.error);

  this.errorMessage =
    'Unable to load dashboard data. Please try again.';
  this.loading = false;
}
    });
  }
}
