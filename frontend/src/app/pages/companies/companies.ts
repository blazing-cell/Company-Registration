
import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { ToastService } from '../../services/toat';
import { CompaniesService } from '../../services/companies';
import { Sidebar } from '../../shared/sidebar/sidebar';
import { Company } from '../../interfaces/company';
import { CompanyDetail } from '../../shared/company-detail/company-detail';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { Router, RouterLink } from '@angular/router';


import {
  Subject,
  debounceTime,
  distinctUntilChanged,
  switchMap,
  of,
  catchError,
  tap
} from 'rxjs';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AssignUserComponent } from '../../shared/assign-user/assign-user';


@Component({
  selector: 'app-companies',
  standalone: true,
  imports: [RouterLink, Sidebar,CompanyDetail,ConfirmDialog,CommonModule,FormsModule,AssignUserComponent,CompanyDetail],
  templateUrl: './companies.html',
  styleUrl: './companies.scss'
})
export class Companies implements OnInit {
  private toast = inject(ToastService);
  private cdr = inject(ChangeDetectorRef);
  private companiesService = inject(CompaniesService);
  private router = inject(Router);

  selectedCompany: Company | null = null;
private searchSubject = new Subject<string>();
showConfirmDialog = false;
showAssignUser=false;
companyToDelete: Company | null = null;
companyToAssign:Company|null=null;

  searchTerm = '';
  selectedStatus = '';
  selectedType = '';
  selectedState = '';
  currentPage = 1;
  pageSize = 5;

  companies: Company[] = [];
  loading = false;
ngOnInit(): void {
  this.loadCompanies();

 this.searchSubject
  .pipe(
    debounceTime(500),
    distinctUntilChanged(),
    tap(() => this.loading = true),
    switchMap(search =>
      (search
        ? this.companiesService.searchCompany(search)
        : this.companiesService.getCompanies()
      ).pipe(
        catchError(() => {
          this.toast.show('Failed to load companies.', 'error');
          return of(null);
        })
      )
    )
  )
  .subscribe((data: any) => {
    if (data !== null) {
      this.companies = Array.isArray(data)
        ? data
        : data?.content ?? [];

      this.currentPage = 1;
    }

    this.loading = false;
    this.cdr.detectChanges();
  });
}

onSearchInput(value: string): void {
  this.searchTerm = value;
  this.currentPage = 1;
  this.searchSubject.next(value.trim());
}

  loadCompanies(): void {
    this.loading = true;

    this.companiesService.getCompanies().subscribe({
      next: (data: Company[]) => {
      
       this.companies = Array.isArray(data) ? data : (data as any).content;
        this.currentPage = 1;
        this.loading = false;
         this.cdr.detectChanges();
      },
      error: () => {
        this.loading = false;
        this.toast.show('Failed to load companies.', 'error');
      }
    });
  }

get filteredCompanies(): Company[] {
  return this.companies.filter(company =>
    (!this.selectedStatus || company.status === this.selectedStatus) &&
    (!this.selectedType || company.type === this.selectedType) &&
    (!this.selectedState || company.state === this.selectedState)
  );
}

  get totalCompanies(): number {
    return this.companies.length;
  }

  get activeCompanies(): number {
    return this.companies.filter(c => c.status === 'ACTIVE').length;
  }

  get inactiveCompanies(): number {
    return this.companies.filter(c => c.status === 'INACTIVE').length;
  }

  get totalPages(): number {
    return Math.max(
      1,
      Math.ceil(this.filteredCompanies.length / this.pageSize)
    );
  }

  get paginatedCompanies(): Company[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.filteredCompanies.slice(start, start + this.pageSize);
  }

  get startRecord(): number {
    return this.filteredCompanies.length === 0
      ? 0
      : (this.currentPage - 1) * this.pageSize + 1;
  }

  get endRecord(): number {
    return Math.min(
      this.currentPage * this.pageSize,
      this.filteredCompanies.length
    );
  }

updateFilters(): void {
  this.currentPage = 1;
}

  changePage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }

 resetFilters(): void {
  this.searchTerm = '';
  this.selectedStatus = '';
  this.selectedType = '';
  this.selectedState = '';
  this.currentPage = 1;
  this.updateFilters();
  this.searchSubject.next('');
}

  addCompany(): void {
   this.router.navigate(['companies/add-company'])
  }
showViewCompany=false;
viewCompany(company: Company): void {
  this.showViewCompany=true;
  this.selectedCompany = company;
  console.log(this.selectedCompany);
  
  this.cdr.detectChanges();
}
closeViewCompany():void{
  this.showViewCompany=false;
  this.cdr.detectChanges();
}
editCompany(company: Company): void {
  this.router.navigate(['/companies/edit', company.id]);
}
assignUser(company: Company):void{
   this.showAssignUser=true;
   this.companyToAssign=company;
}
cancelAssign():void{
  this.showAssignUser=false;
}
onUserAssigned(): void {
  this.cancelAssign();
  this.loadCompanies();
}
  deleteCompany(company: Company): void {
 
    
  this.companyToDelete = company;
  this.showConfirmDialog = true;

}

cancelDelete(): void {
  this.showConfirmDialog = false;
  this.companyToDelete = null;
}

confirmDelete(): void {
  console.log("deleting");
  
  if (!this.companyToDelete) {
    return;
  }

  const company = this.companyToDelete;

  this.companiesService.deleteCompany(company.id).subscribe({
    next: () => {
      this.toast.show(
        `${company.name} deleted successfully.`,
        'success'
      );

      this.showConfirmDialog = false;
      this.companyToDelete = null;

      this.loadCompanies();
      this.cdr.detectChanges();
    },
    error: () => {
      this.toast.show(
        `Failed to delete ${company.name}.`,
        'error'
      );

      this.showConfirmDialog = false;
      this.companyToDelete = null;
    }
  });
}
changePageSize(size: number): void {
  this.pageSize = size;
  this.currentPage = 1;
}
}
