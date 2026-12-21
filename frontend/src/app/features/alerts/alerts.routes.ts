import {Routes} from '@angular/router';
import {RoleGuard} from '../../core/auth/role.guard';
import {READ_ROLES} from '../../core/auth/permissions';

export const ALERT_ROUTES: Routes = [
    {
        path: '',
        canActivate: [RoleGuard],
        data: {roles: READ_ROLES},
        loadComponent: () => import('./alert-list/alert-list.component').then(m => m.AlertListComponent)
    }
];
