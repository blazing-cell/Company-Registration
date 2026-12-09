
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { User } from '../interfaces/user';
import { AdminCreateUser } from '../interfaces/admin-create-user';

export interface UserPage {
  content: User[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/admin/users';

  getAllUsers(page: number = 0, size: number = 5): Observable<UserPage> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);

    return this.http.get<UserPage>(this.apiUrl, { params });
  }
updateStatus(id: number, enabled: boolean): Observable<User> {
  return this.http.patch<User>(
    `${this.apiUrl}/${id}/status`,
    { enabled: enabled }
  );
}
addUser(user:AdminCreateUser):Observable<AdminCreateUser>{
return this.http.post<AdminCreateUser>(
   `${this.apiUrl}`,user
)
}
updateRole(id:number,role:String):Observable<User>{
  return this.http.patch<User>(
    `${this.apiUrl}/${id}/role`,
    {
      roleName:role
    }
  )
}
}
