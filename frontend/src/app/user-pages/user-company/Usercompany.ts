
import {
  ChangeDetectorRef,
  Component,
  inject,
  OnInit
} from '@angular/core';
import { Router } from '@angular/router';
import { UserCompanyService } from '../../services/user-company';
import { CompanyRequestService } from '../../services/company-request';
import { ToastService } from '../../services/toat';
import { UserSidebar } from '../../shared/user-sidebar/user-sidebar';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { CompanyDetail } from '../../shared/company-detail/company-detail';
import { Company } from '../../interfaces/company';

@Component({
  selector: 'app-company',
  standalone: true,
  imports: [
    UserSidebar,
    ConfirmDialog,
    CompanyDetail
  ],
  templateUrl: './company.html',
  styleUrl: './company.scss'
})
export class Usercompany implements OnInit {

  private router = inject(Router);
  private companyService = inject(UserCompanyService);
  private companyRequestService = inject(CompanyRequestService);
  private cdr = inject(ChangeDetectorRef);
  private toast = inject(ToastService);

  userName = localStorage.getItem('userName') || 'User';

  companies: Company[] = [];

  searchTerm = '';
  selectedStatus = 'ALL';

  isLoading = true;
  errorMessage = '';

  // Company details modal
  showViewCompany = false;
  selectedCompany: Company | null = null;

  // Delete request confirmation
  showConfirm = false;
  selectedUserCompany: Company | null = null;
  isSubmittingDelete = false;

  ngOnInit(): void {
    this.loadCompanies();
  }

  loadCompanies(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.companyService.getMyCompanies().subscribe({
      next: (data) => {
        this.companies = Array.isArray(data) ? data : [];
        this.isLoading = false;
        this.cdr.detectChanges();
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

  get filteredCompanies(): Company[] {
    const search = this.searchTerm.trim().toLowerCase();

    return this.companies.filter((company) => {
      const matchesSearch =
        (company.name || '').toLowerCase().includes(search) ||
        (company.gstin || '').toLowerCase().includes(search);

      const matchesStatus =
        this.selectedStatus === 'ALL' ||
        company.status === this.selectedStatus;

      return matchesSearch && matchesStatus;
    });
  }

  onSearchChange(value: string): void {
    this.searchTerm = value;
  }

  onStatusChange(value: string): void {
    this.selectedStatus = value;
  }

  startRegistration(): void {
    this.router.navigate(['/user/company-registration']);
  }

  editCompany(company: Company): void {
    if (company.id == null) {
      this.toast.show('Invalid company ID.', 'error');
      return;
    }

    this.router.navigate([
      '/user/companies/edit',
      company.id
    ]);
  }

  viewCompany(company: Company): void {
    this.selectedCompany = company;
    this.showViewCompany = true;
    console.log(this.selectedCompany);
    this.cdr.detectChanges();
  }

  closeViewCompany(): void {
    this.showViewCompany = false;
    this.selectedCompany = null;
  }

  deleteCompany(company: Company): void {
    if (company.id == null) {
      this.toast.show('Invalid company ID.', 'error');
      return;
    }

    this.selectedUserCompany = company;
    this.showConfirm = true;
  }

  confirmDelete(): void {
    const companyId = this.selectedUserCompany?.id;

    if (companyId == null || this.isSubmittingDelete) {
      return;
    }

    this.isSubmittingDelete = true;

    this.companyRequestService
      .submitCompanyDelete(companyId)
      .subscribe({
        next: () => {
          this.isSubmittingDelete = false;
          this.showConfirm = false;
          this.selectedUserCompany = null;

          this.toast.show(
            'Company deletion request submitted for admin approval.',
            'success'
          );

          this.cdr.detectChanges();
        },
        error: (error) => {
          console.error(
            'Failed to submit company deletion request:',
            error
          );

          this.isSubmittingDelete = false;

          this.toast.show(
            'Failed to submit deletion request.',
            'error'
          );

          this.cdr.detectChanges();
        }
      });
  }

  cancelDelete(): void {
    if (this.isSubmittingDelete) {
      return;
    }

    this.showConfirm = false;
    this.selectedUserCompany = null;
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
}
