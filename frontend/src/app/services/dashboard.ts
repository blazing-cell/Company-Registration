
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DashboardSummary } from '../interfaces/dashboard-summary';
import { CompanySummary } from '../interfaces/company-summary';

@Injectable({
  providedIn: 'root'
})
export class Dashboard {
  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/dashboard';

  getSummary(): Observable<DashboardSummary> {
    return this.http.get<DashboardSummary>(
      `${this.apiUrl}/summary`
    );
  }
}
