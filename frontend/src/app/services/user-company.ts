
import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Company } from '../interfaces/company';



@Injectable({
  providedIn: 'root'
})
export class UserCompanyService {
  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/user/companies';

  getMyCompanies(): Observable<Company[]> {
    return this.http.get<Company[]>(this.apiUrl);
  }
}
