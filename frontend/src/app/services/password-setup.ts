
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PasswordSetupService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/auth';

  validateInvitation(token: string): Observable<{ message: string }> {
    console.log(token);
    
    return this.http.post<{ message: string }>(
      `${this.apiUrl}/invitation/validate`,
      { token }
    );
  }

  setPassword(token: string, password: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(
      `${this.apiUrl}/password-setup`,
      { token, password }
    );
  }
}
