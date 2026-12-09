
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LocationService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/locations';

  getCountries(): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.apiUrl}/countries`
    );
  }

  getStates(countryIso2: string): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.apiUrl}/countries/${encodeURIComponent(countryIso2)}/states`
    );
  }

  getCities(
    countryIso2: string,
    stateIso2: string,
    search?: string
  ): Observable<any[]> {
    let params = new HttpParams();

    if (search?.trim()) {
      params = params.set('search', search.trim());
    }

    return this.http.get<any[]>(
      `${this.apiUrl}/countries/${encodeURIComponent(countryIso2)}/states/${encodeURIComponent(stateIso2)}/cities`,
      { params }
    );
  }
}
