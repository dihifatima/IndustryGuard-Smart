import {Routes} from '@angular/router';
import {RoleGuard} from '../../core/auth/role.guard';
import {ADMIN_ROLES, TECHNICIAN_LIST_ROLES} from '../../core/auth/permissions';

// Tout le module est réservé à l'ADMIN (le gateway refuse de toute façon le reste : 403).
// Exception : /users/technicians (lecture seule) est aussi ouverte au MAINTENANCE_MANAGER, comme sur le gateway.
// L'ordre compte : 'new' et 'technicians' doivent précéder ':id/edit'.
export const USER_ROUTES: Routes = [
    {
        path: '',
        canActivate: [RoleGuard],
        data: {roles: ADMIN_ROLES},
        loadComponent: () => import('./user-list/user-list.component').then(m => m.UserListComponent)
    },
    {
        path: 'technicians',
        canActivate: [RoleGuard],
        data: {roles: TECHNICIAN_LIST_ROLES},
        loadComponent: () => import('./technician-list/technician-list.component').then(m => m.TechnicianListComponent)
    },
    {
        path: 'new',
        canActivate: [RoleGuard],
        data: {roles: ADMIN_ROLES},
        loadComponent: () => import('./user-form/user-form.component').then(m => m.UserFormComponent)
    },
    {
        path: ':id/edit',
        canActivate: [RoleGuard],
        data: {roles: ADMIN_ROLES},
        loadComponent: () => import('./user-form/user-form.component').then(m => m.UserFormComponent)
    }
];
