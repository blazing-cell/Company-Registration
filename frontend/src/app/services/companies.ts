
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Company } from '../interfaces/company';
import { GstApiResponse } from '../interfaces/GstDetailsResponse';
import { CompanyAuditHistoryPage,CompanyAuditLog } from '../interfaces/company-audit';

@Injectable({
  providedIn: 'root'
})
export class CompaniesService {
  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/companies';

  getCompanies(): Observable<Company[]> {
    return this.http.get<Company[]>(this.apiUrl);
  }
  searchCompany(search?: string):Observable<Company[]>{
       let params = new HttpParams();

    if (search?.trim()) {
      params = params.set('search', search.trim());
    }
    return this.http.get<Company[]>(
        `${this.apiUrl}/search`,{params}
    )
  }
  getCompanyById(id: number): Observable<Company> {
  return this.http.get<Company>(`${this.apiUrl}/${id}`);
}

updateCompany(id: number, company: Partial<Company>): Observable<Company> {
  return this.http.put<Company>(`${this.apiUrl}/${id}`, company);
}
addCompany(company: Partial<Company>): Observable<Company> {
  return this.http.post<Company>(this.apiUrl, company);
}
 
verifyGstin(gstin: string): Observable<GstApiResponse> {
  return this.http.get<GstApiResponse>(
    `http://localhost:8080/api/gstin/${encodeURIComponent(gstin)}`
  );
}

deleteCompany(id:number):Observable<Company>{
  return this.http.delete<any>(`${this.apiUrl}/${id}`);
}

assignUser(companyId: number, userId: number): Observable<Company> {
  const params = new HttpParams().set('userId', userId);

  return this.http.patch<Company>(
    `${this.apiUrl}/${companyId}/assign-user`,
    null,
    { params }
  );
}

getCompanyHistory(
  companyId: number,
  page: number = 0,
  size: number = 10
): Observable<CompanyAuditHistoryPage> {
  const params = new HttpParams()
    .set('page', page)
    .set('size', size);

  return this.http.get<CompanyAuditHistoryPage>(
    `${this.apiUrl}/${companyId}/history`,
    { params }
  );
}


}
