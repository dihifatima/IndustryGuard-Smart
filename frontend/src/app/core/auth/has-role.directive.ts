import {Directive, Input, TemplateRef, ViewContainerRef} from '@angular/core';
import {AppRole, AuthService} from './auth.service';

/**
 * Affiche l'élément seulement si l'utilisateur a l'un des rôles donnés.
 * Usage : <button *appHasRole="writeRoles">Modifier</button>
 */
@Directive({selector: '[appHasRole]', standalone: true})
export class HasRoleDirective {
    private hasView = false;

    constructor(
        private template: TemplateRef<unknown>,
        private container: ViewContainerRef,
        private auth: AuthService
    ) {}

    @Input() set appHasRole(roles: AppRole[] | null | undefined) {
        const allowed = !roles || roles.length === 0 || roles.some(r => this.auth.hasRole(r));
        if (allowed && !this.hasView) {
            this.container.createEmbeddedView(this.template);
            this.hasView = true;
        } else if (!allowed && this.hasView) {
            this.container.clear();
            this.hasView = false;
        }
    }
}
