
import { CommonModule, DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { UserSidebar } from '../../shared/user-sidebar/user-sidebar';

type RequestStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

interface CompanyRequest {
  id: number;
  requestType: string;
  status: RequestStatus | string;
  requestData?: string | Record<string, unknown>;
  company?: {
    id?: number;
    name?: string;
  } | null;
  createdAt?: string;
  reviewedAt?: string;
  remarks?: string | null;
}

@Component({
  selector: 'app-request',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe,UserSidebar],
  templateUrl: './request.html',
  styleUrl: './request.scss'
})
export class Request implements OnInit {
  private readonly apiUrl = 'http://localhost:8080/api/company-requests/my';
  private cdr=inject(ChangeDetectorRef);
  requests: CompanyRequest[] = [];
  loading = false;
  errorMessage = '';
  searchTerm = '';
  selectedStatus = 'ALL';

  userName = localStorage.getItem('userName') || 'User';

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadRequests();
  }

  loadRequests(): void {
    this.loading = true;
    this.errorMessage = '';

    this.http.get<CompanyRequest[]>(this.apiUrl).subscribe({
      next: (response) => {
        this.requests = Array.isArray(response) ? response : [];
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Failed to load company requests:', error);
        this.errorMessage =
          error.status === 401
            ? 'Your session may have expired. Please sign in again.'
            : error.status === 403
              ? 'You do not have permission to view these requests.'
              : 'Unable to load your requests. Please try again.';
        this.loading = false;
      }
    });
  }

  get filteredRequests(): CompanyRequest[] {
    const term = this.searchTerm.trim().toLowerCase();

    return this.requests.filter((request) => {
      const matchesStatus =
        this.selectedStatus === 'ALL' ||
        request.status?.toUpperCase() === this.selectedStatus;

      const matchesSearch =
        !term ||
        this.companyName(request).toLowerCase().includes(term) ||
        this.formatType(request.requestType).toLowerCase().includes(term) ||
        String(request.id).includes(term);

      return matchesStatus && matchesSearch;
    });
  }

  get pendingCount(): number {
    return this.requests.filter(
      (request) => request.status?.toUpperCase() === 'PENDING'
    ).length;
  }

  get approvedCount(): number {
    return this.requests.filter(
      (request) => request.status?.toUpperCase() === 'APPROVED'
    ).length;
  }

  get rejectedCount(): number {
    return this.requests.filter(
      (request) => request.status?.toUpperCase() === 'REJECTED'
    ).length;
  }

  companyName(request: CompanyRequest): string {
    if (request.company?.name) {
      return request.company.name;
    }

    try {
      const data =
        typeof request.requestData === 'string'
          ? JSON.parse(request.requestData)
          : request.requestData;

      if (data && typeof data === 'object' && 'name' in data) {
        return String(data['name'] || 'Company request');
      }
   
    } catch {
      // Fall back to a generic title if requestData isn't valid JSON.
    }

    return 'Company request';
  }

  formatType(type: string): string {
    const labels: Record<string, string> = {
      CREATE: 'New Company',
      UPDATE: 'Company Update',
      DELETE: 'Company Deletion',
      STATUS_CHANGE: 'Status Change'
    };

    return labels[type?.toUpperCase()] || type || 'Company Request';
  }

  statusClass(status: string): string {
    switch (status?.toUpperCase()) {
      case 'APPROVED':
        return 'approved';
      case 'REJECTED':
        return 'rejected';
      default:
        return 'pending';
    }
  }

  signOut(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('userName');
    window.location.href = '/login';
  }
}
