import {Routes} from '@angular/router';
import {RoleGuard} from '../../core/auth/role.guard';
import {READ_ROLES, WRITE_ROLES} from '../../core/auth/permissions';

// L'ordre compte : 'new' doit précéder ':id'.
export const EQUIPMENT_ROUTES: Routes = [
    {
        path: '',
        canActivate: [RoleGuard],
        data: {roles: READ_ROLES},
        loadComponent: () => import('./equipment-list/equipment-list.component').then(m => m.EquipmentListComponent)
    },
    {
        path: 'new',
        canActivate: [RoleGuard],
        data: {roles: WRITE_ROLES},
        loadComponent: () => import('./equipment-form/equipment-form.component').then(m => m.EquipmentFormComponent)
    },
    {
        path: ':id/edit',
        canActivate: [RoleGuard],
        data: {roles: WRITE_ROLES},
        loadComponent: () => import('./equipment-form/equipment-form.component').then(m => m.EquipmentFormComponent)
    },
    {
        path: ':id',
        canActivate: [RoleGuard],
        data: {roles: READ_ROLES},
        loadComponent: () => import('./equipment-detail/equipment-detail.component').then(m => m.EquipmentDetailComponent)
    }
];
