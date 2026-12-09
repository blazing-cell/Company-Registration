
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { Sidebar } from '../sidebar/sidebar';
import { CompaniesService } from '../../services/companies';
import { ToastService } from '../../services/toat';
import { Company } from '../../interfaces/company';
import { CompanyRequestService } from '../../services/company-request';

@Component({
  selector: 'app-company-edit',
  standalone: true,
  imports: [CommonModule, FormsModule, Sidebar],
  templateUrl: './company-edit.html',
  styleUrl: './company-edit.scss'
})
export class CompanyEdit implements OnInit {

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private companiesService = inject(CompaniesService);
  private toast = inject(ToastService);
  private cdr = inject(ChangeDetectorRef);
  private companyRequestSerive=inject(CompanyRequestService);

  company: Company = {
    id: 0,
    name: '',
    legalName: '',
    gstin: '',
    pan: '',
    email: '',
    phone: '',
    type: '',
    state: '',
    registrationDate: '',
    status: 'ACTIVE'
  };

  loading = false;
  saving = false;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    if (!Number.isInteger(id) || id <= 0) {
      this.toast.show('Invalid company ID.', 'error');
      this.goBack();
      return;
    }

    this.loading = true;

    this.companiesService.getCompanyById(id).subscribe({
      next: (data) => {
        this.company = {
          ...data,
          registrationDate: data.registrationDate
            ? data.registrationDate.substring(0, 10)
            : ''
        };

        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.loading = false;
        this.toast.show('Failed to load company details.', 'error');
      }
    });
  }

  updateCompany(): void {
    if (this.saving) {
      return;
    }

    if (!this.company.name.trim()) {
      this.toast.show('Company name is required.', 'error');
      return;
    }

    this.saving = true;
    const storedRoles = localStorage.getItem('roles');
let roles: string[] = [];

try {
  roles = storedRoles
    ? JSON.parse(storedRoles)
    : [];
} catch {
  roles = [];
}

// Support either a single role or a roles array.
const role = (
  localStorage.getItem('role') ||
  roles[0] ||
  ''
).replace(/^ROLE_/i, '').toUpperCase();

  if (role !== 'ADMIN' && role !== 'USER') {
    this.toast.show(
      'Unable to identify your role. Please sign in again.',
      'error'
    );
    return;
  }
const success =
  role === 'ADMIN'
    ? 'updated successfully'
    : 'update request submitted for admin approval';
const request$ = role === 'ADMIN'
  ? this.companiesService.updateCompany(this.company.id, this.company)
   :this.companyRequestSerive.submitCompanyUpdate(this.company)
     
     request$.subscribe({
       next: () => {
         this.saving = false;
         this.toast.show(`Company updated ${success}.`, 'success');
         this.goBack();
       },
       error: () => {
         this.saving = false;
         this.toast.show('Failed to update company.', 'error');
       }
     });
 

  }

  goBack(): void {
    this.router.navigate(['/companies']);
  }
}
