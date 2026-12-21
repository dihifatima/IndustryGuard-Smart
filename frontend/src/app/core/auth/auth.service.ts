import {Injectable} from '@angular/core';
import {KeycloakService} from 'keycloak-angular';

export type AppRole = 'ADMIN' | 'MAINTENANCE_MANAGER' | 'TECHNICIAN';
const APP_ROLES: AppRole[] = ['ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN'];

export interface CurrentUser {
    username: string;
    fullName: string;
    email: string;
    roles: AppRole[];
}

@Injectable({providedIn: 'root'})
export class AuthService {
    constructor(private keycloak: KeycloakService) {}

    /** Synchrone, quelle que soit la version de keycloak-angular (isLoggedIn() y est parfois une Promise). */
    isLoggedIn(): boolean {
        return !!this.keycloak.getKeycloakInstance()?.authenticated;
    }

    getUser(): CurrentUser | null {
        if (!this.isLoggedIn()) {
            return null;
        }
        const token: any = this.keycloak.getKeycloakInstance().tokenParsed ?? {};
        const realmRoles: string[] = token.realm_access?.roles ?? [];
        const username: string = token.preferred_username ?? '';
        const fullName: string =
            token.name || [token.given_name, token.family_name].filter(Boolean).join(' ') || username;

        return {
            username,
            fullName,
            email: token.email ?? '',
            roles: APP_ROLES.filter(r => realmRoles.includes(r))
        };
    }

    hasRole(role: AppRole): boolean {
        return this.getUser()?.roles.includes(role) ?? false;
    }

    logout(): Promise<void> {
        return this.keycloak.logout(window.location.origin);
    }
}