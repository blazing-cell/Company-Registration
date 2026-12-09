
import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import {  Router, RouterLink } from '@angular/router';
import { Sidebar } from '../../shared/sidebar/sidebar';
import { User } from '../../interfaces/user';
import { UserService } from '../../services/user';
import { ToastService } from '../../services/toat';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { ChangeRoleComponent } from '../../shared/change-role/change-role';


@Component({
  selector: 'app-users',
  standalone: true,
  imports: [RouterLink, Sidebar,ConfirmDialog,ChangeRoleComponent],
  templateUrl: './users.html',
  styleUrl: './users.scss',
})
export class Users implements OnInit {
  private cdr = inject(ChangeDetectorRef);
  private userService = inject(UserService);
  private toast=inject(ToastService);
  private router = inject(Router);

  users: User[] = [];
  user:User|null=null;
  loading = false;

  currentPage = 0;
  pageSize = 5;
  totalPages = 0;
  totalElements = 0;
   
  role="user";
  selectedUser:User|null=null;
  showupdateRole=false;
  showConfirm=false;

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.loading = true;

    this.userService.getAllUsers(this.currentPage, this.pageSize)
      .subscribe({
        next: (response) => {
          this.users = response.content;
          this.currentPage = response.number;
          this.totalPages = response.totalPages;
          this.totalElements = response.totalElements;
          this.loading = false;
          this.cdr.detectChanges();
        },
        error: (error) => {
          console.error('Failed to load users:', error);
          this.loading = false;
          this.cdr.detectChanges();
        }
      });
  }

  changePage(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.currentPage = page;
      this.loadUsers();
    }
  }

  changePageSize(size: number): void {
    this.pageSize = size;

    this.currentPage = 0;
    this.cdr.detectChanges();
    this.loadUsers();
    
  }

  get startRecord(): number {
    return this.totalElements === 0
      ? 0
      : this.currentPage * this.pageSize + 1;
  }

  get endRecord(): number {
    return Math.min(
      (this.currentPage + 1) * this.pageSize,
      this.totalElements
    );
  }
 updateStatus(user: User): void {
  // Only ask for confirmation when disabling an account.
  if (user.enabled) {
    this.user = user;
    this.showConfirm = true;
  } else {
    // Enabling an account does not require confirmation.
    this.user = user;
    this.changeUserStatus(true);
  }
}

confirmDelete(): void {
  if (!this.user) {
    return;
  }

  this.changeUserStatus(!this.user.enabled);
}

private changeUserStatus(enabled: boolean): void {
  const selectedUser = this.user;

  if (!selectedUser) {
    return;
  }

  this.loading = true;

  this.userService.updateStatus(selectedUser.id, enabled).subscribe({
    next: (response) => {
      selectedUser.enabled = response.enabled;

      this.toast.show(
        `Successfully ${enabled ? 'enabled' : 'disabled'} ${selectedUser.name} account`,
        'success'
      );

      this.showConfirm = false;
      this.user = null;
      this.loading = false;
      this.cdr.detectChanges();
    },
    error: (error) => {
      console.error('Failed to update user status:', error);

      this.toast.show(
        `Failed to ${enabled ? 'enable' : 'disable'} account`,
        'error'
      );

      this.showConfirm = false;
      this.user = null;
      this.loading = false;
      this.cdr.detectChanges();
    }
  });
}

cancleDelete(): void {
  this.showConfirm = false;
  this.user = null;
}
addUser():void{
this.router.navigate(["/users/add-user"])
}
closeRole():void{
  this.showupdateRole=false;
}
updateRole(user:User):void{
this.showupdateRole=true;
this.selectedUser=user;
this.cdr.detectChanges();
}
changeRole(user: User, role: string): void {
  this.userService.updateRole(user.id, role).subscribe({
    next: () => {
      this.toast.show('User role updated successfully', 'success');
      this.closeRole();
      this.loadUsers();
    },
    error: (error) => {
      console.error('Role update failed:', error);
      this.toast.show('Failed to update user role', 'error');
    }
  });
}
}
