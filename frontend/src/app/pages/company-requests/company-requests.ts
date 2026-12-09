
import { CommonModule, DatePipe } from '@angular/common';
import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CompanyRequestService } from '../../services/company-request';
import { CompanyRequest } from '../../services/company-request';
import { ToastService } from '../../services/toat';
import { Sidebar } from '../../shared/sidebar/sidebar';

@Component({
  selector: 'app-company-requests',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe, Sidebar],
  templateUrl: './company-requests.html',
  styleUrl: './company-requests.scss'
})
export class CompanyRequests implements OnInit {
  private readonly requestService = inject(CompanyRequestService);
  private readonly toast = inject(ToastService);
 private cdr=inject(ChangeDetectorRef);
  requests: CompanyRequest[] = [];
  selectedRequest: CompanyRequest | null = null;

  searchTerm = '';
  loading = false;
  processing = false;
  errorMessage = '';
  remarks = '';

  ngOnInit(): void {
    this.loadRequests();
  }

  loadRequests(): void {
    this.loading = true;
    this.errorMessage = '';

    this.requestService.getPendingRequests().subscribe({
      next: (response) => {
        this.requests = Array.isArray(response) ? response : [];
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Failed to load pending requests:', error);
        this.loading = false;

        this.errorMessage =
          error.status === 401
            ? 'Your session has expired. Please sign in again.'
            : error.status === 403
              ? 'Only administrators can view pending requests.'
              : 'Unable to load requests. Please try again.';
      }
    });
  }

  get filteredRequests(): CompanyRequest[] {
    const term = this.searchTerm.trim().toLowerCase();

    if (!term) {
      return this.requests;
    }

    return this.requests.filter(request => {
      const data = this.getRequestData(request);

      return (
        String(request.id).includes(term) ||
        this.getCompanyName(request).toLowerCase().includes(term) ||
        this.formatType(request.requestType).toLowerCase().includes(term) ||
        (request.requestedBy?.name || '').toLowerCase().includes(term) ||
        (request.requestedBy?.email || '').toLowerCase().includes(term) ||
        JSON.stringify(data).toLowerCase().includes(term)
      );
    });
  }

  get pendingCount(): number {
    return this.requests.filter(
      request => request.status?.toUpperCase() === 'PENDING'
    ).length;
  }

  getRequestData(
    request: CompanyRequest
  ): Record<string, unknown> {
    if (!request.requestData) {
      return {};
    }

    if (typeof request.requestData === 'object') {
      return request.requestData;
    }

    try {
      const parsed: unknown = JSON.parse(request.requestData);

      return parsed && typeof parsed === 'object'
        ? parsed as Record<string, unknown>
        : {};
    } catch {
      return {};
    }
  }

  getCompanyName(request: CompanyRequest): string {
    return (
      request.company?.name ||
      String(this.getRequestData(request)['name'] || '') ||
      'Company request'
    );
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

  viewRequest(request: CompanyRequest): void {
    this.selectedRequest = request;
    this.remarks = '';
  }

  closeDetails(): void {
    if (!this.processing) {
      this.selectedRequest = null;
      this.remarks = '';
    }
  }

  approveSelected(): void {
    this.processSelectedRequest('APPROVED');
  }

  rejectSelected(): void {
    if (!this.remarks.trim()) {
      this.toast.show(
        'Please provide a reason for rejecting this request.',
        'error'
      );
      return;
    }

    this.processSelectedRequest('REJECTED');
  }

  private processSelectedRequest(
    action: 'APPROVED' | 'REJECTED'
  ): void {
    const request = this.selectedRequest;

    if (!request || this.processing) {
      return;
    }

    this.processing = true;

    const remarks = this.remarks.trim();

    const operation = action === 'APPROVED'
      ? this.requestService.approveRequest(request.id, remarks)
      : this.requestService.rejectRequest(request.id, remarks);

    operation.subscribe({
      next: () => {
        this.processing = false;
        this.selectedRequest = null;
        this.remarks = '';

        this.toast.show(
          action === 'APPROVED'
            ? 'Request approved successfully.'
            : 'Request rejected successfully.',
          'success'
        );

        this.loadRequests();
      },
      error: (error) => {
        this.processing = false;

        this.toast.show(
          error.error?.message ||
          error.error?.detail ||
          (error.status === 403
            ? 'You are not authorized to review requests.'
            : 'Unable to process the request. Please try again.'),
          'error'
        );
      }
    });
  }

  formatFieldName(field: string): string {
    return field
      .replace(/([A-Z])/g, ' $1')
      .replace(/^./, character => character.toUpperCase())
      .replace(/_/g, ' ');
  }

  formatValue(value: unknown): string {
    if (value === null || value === undefined || value === '') {
      return '—';
    }

    if (typeof value === 'object') {
      return JSON.stringify(value);
    }

    return String(value);
  }
}
