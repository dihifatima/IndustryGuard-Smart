import {Routes} from '@angular/router';
import {RoleGuard} from '../../core/auth/role.guard';
import {READ_ROLES, WRITE_ROLES} from '../../core/auth/permissions';

export const INTERVENTION_ROUTES: Routes = [
    {
        path: '',
        canActivate: [RoleGuard],
        data: {roles: READ_ROLES},
        loadComponent: () => import('./intervention-list/intervention-list.component').then(m => m.InterventionListComponent)
    },
    {
        path: 'new',
        canActivate: [RoleGuard],
        data: {roles: WRITE_ROLES},
        loadComponent: () => import('./intervention-form/intervention-form.component').then(m => m.InterventionFormComponent)
    }
];
