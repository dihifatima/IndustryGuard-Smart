import {Injectable} from '@angular/core';
import {ActivatedRouteSnapshot, Router, RouterStateSnapshot} from '@angular/router';
import {KeycloakAuthGuard, KeycloakService} from 'keycloak-angular';

@Injectable({providedIn: 'root'})
export class RoleGuard extends KeycloakAuthGuard {
    constructor(router: Router, private keycloak: KeycloakService) {
        super(router, keycloak);
    }

    async isAccessAllowed(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
        if (!this.authenticated) {
            await this.keycloak.login({redirectUri: window.location.origin + state.url});
            return false;
        }
        const allowed: string[] = route.data['roles'] ?? [];
        return allowed.length === 0 || allowed.some(r => this.roles.includes(r))
            ? true
            : this.router.parseUrl('/denied');
    }
}