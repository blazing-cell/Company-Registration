import {
  Component,
  EventEmitter,
  Input,
  OnInit,
  Output
} from '@angular/core';

import { User } from '../../interfaces/user';

@Component({
  selector: 'app-change-role',
  standalone: true,
  imports: [],
  templateUrl: './change-role.html',
  styleUrl: './change-role.scss'
})
export class ChangeRoleComponent implements OnInit {

  @Input({ required: true }) user!: User;

  @Output() cancelled = new EventEmitter<void>();

  @Output() roleChanged = new EventEmitter<{
    user: User;
    role: string;
  }>();

  selectedRole = 'USER';

  ngOnInit(): void {
    this.selectedRole = this.user.roles?.[0] || 'USER';
  }

  cancel(): void {
    this.cancelled.emit();
  }

  saveRole(): void {
    if (this.selectedRole === (this.user.roles?.[0] || 'USER')) {
      return;
    }

    this.roleChanged.emit({
      user: this.user,
      role: this.selectedRole
    });
  }
}