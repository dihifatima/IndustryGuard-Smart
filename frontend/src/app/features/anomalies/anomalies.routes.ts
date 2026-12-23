import {Routes} from '@angular/router';
import {RoleGuard} from '../../core/auth/role.guard';
import {READ_ROLES} from '../../core/auth/permissions';

export const ANOMALY_ROUTES: Routes = [
    {
        path: '',
        canActivate: [RoleGuard],
        data: {roles: READ_ROLES},
        loadComponent: () => import('./anomaly-list/anomaly-list.component').then(m => m.AnomalyListComponent)
    },
    {
        path: ':id',
        canActivate: [RoleGuard],
        data: {roles: READ_ROLES},
        loadComponent: () => import('./model-comparison/model-comparison.component').then(m => m.ModelComparisonComponent)
    }
];
