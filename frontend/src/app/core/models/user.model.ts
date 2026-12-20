import {AppRole} from '../auth/auth.service';
import {TagSeverity} from './equipment.model';

export interface User {
    id: string;
    username: string;
    email: string;
    firstName: string;
    lastName: string;
    enabled: boolean;
    role: AppRole;
}

/** GET /api/users/technicians (liste déroulante des interventions). */
export interface Technician {
    id: string;
    fullName: string;
}

/** Mêmes contraintes que CreateUserRequest côté Spring. */
export interface CreateUserRequest {
    username: string;
    email: string;
    firstName: string;
    lastName: string;
    role: AppRole;
    temporaryPassword: string;
}

/** Le username ne change pas. */
export interface UpdateUserRequest {
    email: string;
    firstName: string;
    lastName: string;
}

export const ROLE_OPTIONS: { label: string; value: AppRole; severity: TagSeverity }[] = [
    {label: 'Administrateur', value: 'ADMIN', severity: 'danger'},
    {label: 'Responsable maintenance', value: 'MAINTENANCE_MANAGER', severity: 'info'},
    {label: 'Technicien', value: 'TECHNICIAN', severity: 'success'}
];

export function roleLabel(role?: AppRole | null): string {
    return ROLE_OPTIONS.find(o => o.value === role)?.label ?? '—';
}

export function roleSeverity(role?: AppRole | null): TagSeverity {
    return ROLE_OPTIONS.find(o => o.value === role)?.severity ?? 'info';
}

export function fullName(u: Pick<User, 'firstName' | 'lastName'>): string {
    return `${u.firstName} ${u.lastName}`.trim();
}
