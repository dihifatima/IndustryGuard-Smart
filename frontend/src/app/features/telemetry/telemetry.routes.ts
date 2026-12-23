import {Routes} from '@angular/router';
import {RoleGuard} from '../../core/auth/role.guard';
import {READ_ROLES, WRITE_ROLES} from '../../core/auth/permissions';

export const TELEMETRY_ROUTES: Routes = [
    {path: '', pathMatch: 'full', redirectTo: 'history'},
    {
        path: 'history',
        canActivate: [RoleGuard],
        data: {roles: READ_ROLES},
        loadComponent: () => import('./telemetry-history/telemetry-history.component')
            .then(m => m.TelemetryHistoryComponent)
    },
    {
        path: 'import',
        canActivate: [RoleGuard],
        data: {roles: WRITE_ROLES},
        loadComponent: () => import('./telemetry-import/telemetry-import.component')
            .then(m => m.TelemetryImportComponent)
    }
];
