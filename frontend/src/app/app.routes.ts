
import { Routes } from '@angular/router';

import { Login } from './pages/login/login';
import { Register } from './pages/register/register';
import { Dashboard } from './pages/dashboard/dashboard';
import { UserDashboard } from './user-pages/user-dashboard/user-dashboard';
import { roleGuard } from './guards/role-guard';
import { Companies } from './pages/companies/companies';
import { CompanyEdit } from './shared/company-edit/company-edit';
import { CompanyAdd } from './shared/company-add/company-add';
import { authGuard } from './guards/auth-guard';
import { Users } from './pages/users/users';
import { SetupPassword } from './pages/setup-password/setup-password';
import { AddUser } from './pages/users/add-user/add-user';

import { CompanyRequests } from './pages/company-requests/company-requests';
import { Usercompany } from './user-pages/user-company/Usercompany';



export const routes: Routes = [
  {
    path: 'login',
    component: Login
  },
  {
    path: 'register',
    component: Register
  },
   {
  path: 'setup-password',
  component: SetupPassword,
},
  {
    path: 'dashboard',
    component: Dashboard,
   canActivate: [authGuard, roleGuard],
    data: { role: 'ADMIN' }
  },
  {
  path: 'company-requests',
  component: CompanyRequests,
  canActivate: [authGuard, roleGuard],
  data: { role: 'ADMIN' }
},
  {
    path: 'user-dashboard',
    component: UserDashboard,
    canActivate: [authGuard, roleGuard],
    data: { role: 'USER' }
  },
    {
    path: 'user/my-companies',
    component: Usercompany,
    canActivate: [authGuard, roleGuard],
    data: { role: 'USER' }
  },
  
{
  path: 'user/my-requests',
  loadComponent: () =>
    import('./user-pages/request/request').then(m => m.Request),
  canActivate: [authGuard, roleGuard],
  data: { role: 'USER' }
},

      {
    path: 'user/company-registration',
    component: CompanyAdd,
    canActivate: [authGuard, roleGuard],
    data: { role: 'USER' }
  },
  {
  path: 'companies',
  component: Companies,
 canActivate: [authGuard, roleGuard],
  data: { role: 'ADMIN' }
},
// Admin: direct company editing
{
  path: 'companies/edit/:id',
  component: CompanyEdit,
  canActivate: [authGuard, roleGuard],
  data: { role: 'ADMIN' }
},

// User: submit an edit request
{
  path: 'user/companies/edit/:id',
  component: CompanyEdit,
  canActivate: [authGuard, roleGuard],
  data: { role: 'USER' }
},
 {
  path: 'companies/add-company',
  component: CompanyAdd,
  canActivate: [authGuard, roleGuard],
  data: { role: 'ADMIN' }
},
 {
  path: 'users',
  component: Users,
  canActivate: [authGuard, roleGuard],
  data: { role: 'ADMIN' }
},
 {
  path: 'users/add-user',
  component: AddUser,
  canActivate: [authGuard, roleGuard],
  data: { role: 'ADMIN' }
},

  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },
  {
    path: '**',
    redirectTo: 'login'
  },
 
];
