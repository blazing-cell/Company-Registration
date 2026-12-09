
import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Company } from '../interfaces/company';

export type CompanyRequestStatus =
  | 'PENDING'
  | 'APPROVED'
  | 'REJECTED';

export type CompanyRequestType =
  | 'CREATE'
  | 'UPDATE'
  | 'DELETE'
  | 'STATUS_CHANGE';

export interface CompanyRequest {
  id: number;
  requestType: CompanyRequestType | string;
  status: CompanyRequestStatus | string;
  requestData?: string | Record<string, unknown>;
  company?: {
    id?: number;
    name?: string;
  } | null;
  requestedBy?: {
    id?: number;
    name?: string;
    email?: string;
  } | null;
  reviewedBy?: {
    id?: number;
    name?: string;
  } | null;
  createdAt?: string;
  reviewedAt?: string;
  remarks?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class CompanyRequestService {
  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8080/api/company-requests';

  getPendingRequests(): Observable<CompanyRequest[]> {
    return this.http.get<CompanyRequest[]>(
      `${this.apiUrl}/pending`
    );
  }

  approveRequest(
    requestId: number,
    remarks: string
  ): Observable<unknown> {
    return this.http.put(
      `${this.apiUrl}/${requestId}/approve`,
      { remarks }
    );
  }

  rejectRequest(
    requestId: number,
    remarks: string
  ): Observable<unknown> {
    return this.http.put(
      `${this.apiUrl}/${requestId}/reject`,
      { remarks }
    );
  }
  submitCompanyRequest(company: Partial<Company>): Observable<any> {
    return this.http.post(
       `${this.apiUrl}/create`,
      company
    );
  }
  submitCompanyUpdate(company:Partial<Company>):Observable<any>{
    return this.http.put(
      `${this.apiUrl}/${company.id}/update`,
      company
    )

  }
submitCompanyDelete(companyId: number): Observable<any> {
  return this.http.post(
    `${this.apiUrl}/${companyId}/delete`,
    {}
  );
}

}
