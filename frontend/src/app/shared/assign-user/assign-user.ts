
import { ChangeDetectorRef, Component, EventEmitter, inject, Input, OnInit, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { UserService } from '../../services/user';
import { User } from '../../interfaces/user';
import { CompaniesService } from '../../services/companies';
import { ToastService } from '../../services/toat';

interface AssignableCompany {
  id: number;
  name: string;
  gstin?: string;
  owner?: {
    id: number;
    name: string;
    email: string;
  } | null;
}

export interface AssignableUser {
  id: number;
  name: string;
  email: string;
}

@Component({
  selector: 'app-assign-user',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './assign-user.html',
  styleUrl: './assign-user.scss'
})
export class AssignUserComponent implements OnInit {
private userService=inject(UserService);
private companyService=inject(CompaniesService);
private cdr=inject(ChangeDetectorRef);
private toast=inject(ToastService);

  @Input() company: AssignableCompany | null = null;


  @Output() cancelled = new EventEmitter<void>();
  @Output() assigned = new EventEmitter<void>();
 

  selectedUserId: number | null = null;
  users:User[]=[];

  ngOnInit(): void {
   
    
    if(this.company?.owner){
      this.toast.show("Alreaady owner present","info")
      
    }
    this.userService.getAllUsers(0, 1000).subscribe({
  next: (response) => {
    this.users = response.content;
    this.cdr.detectChanges();
  },
  error: (error) => {
    console.error('Failed to load users:', error);
    this.toast.show('Failed to load users', 'error');
  }
});
  }

  cancel(): void {
    this.cancelled.emit();
  }

 
confirmAssignment(): void {
  if (!this.company || this.selectedUserId === null) {
    return;
  }

  this.companyService
    .assignUser(this.company.id, this.selectedUserId)
    .subscribe({
      next: () => {
        this.toast.show('Successfully assigned user', 'success');
      this.assigned.emit();
      },
      error: (error) => {
        console.error('Failed to assign user:', error);
        this.toast.show('Failed to assign user', 'error');
      }
    });
}
searchTerm = '';

get filteredUsers(): User[] {
  const term = this.searchTerm.trim().toLowerCase();

  if (!term) {
    return this.users;
  }

  return this.users.filter(user =>
    user.name.toLowerCase().includes(term) ||
    user.email.toLowerCase().includes(term)
  );
}
}
