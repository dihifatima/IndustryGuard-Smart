import {Component} from '@angular/core';
import {AppRole, AuthService} from '../core/auth/auth.service';
import {ADMIN_ROLES, READ_ROLES, TECHNICIAN_LIST_ROLES} from '../core/auth/permissions';

interface MenuEntry {
    label: string;
    icon: string;
    routerLink: string[];
    roles: AppRole[];
}

@Component({
    selector: 'app-menu',
    template: `
        <ul class="layout-menu">
            <li app-menuitem *ngFor="let item of model; let i = index" [item]="item" [index]="i" [root]="true"></li>
        </ul>`
})
export class AppMenuComponent {
    // Rôles alignés sur le gateway : consultation autorisée aux 3 rôles pour tous les modules.
    private readonly entries: MenuEntry[] = [
        {label: 'Tableau de bord', icon: 'pi pi-chart-bar', routerLink: ['/dashboard'], roles: READ_ROLES},
        {label: 'Équipements', icon: 'pi pi-cog', routerLink: ['/equipments'], roles: READ_ROLES},
        {label: 'Télémétrie', icon: 'pi pi-wave-pulse', routerLink: ['/telemetry'], roles: READ_ROLES},
        {label: 'Anomalies', icon: 'pi pi-search', routerLink: ['/anomalies'], roles: READ_ROLES},
        {label: 'Analyse IA', icon: 'pi pi-bolt', routerLink: ['/ai'], roles: READ_ROLES},
        {label: 'Alertes', icon: 'pi pi-bell', routerLink: ['/alerts'], roles: READ_ROLES},
        {label: 'Interventions', icon: 'pi pi-wrench', routerLink: ['/interventions'], roles: READ_ROLES},
        {label: 'Techniciens', icon: 'pi pi-users', routerLink: ['/users/technicians'], roles: TECHNICIAN_LIST_ROLES},
        {label: 'Utilisateurs', icon: 'pi pi-user-edit', routerLink: ['/users'], roles: ADMIN_ROLES},
        {label: 'Mon profil', icon: 'pi pi-user', routerLink: ['/profile'], roles: READ_ROLES},
        {label: 'Aide', icon: 'pi pi-question-circle', routerLink: ['/help'], roles: READ_ROLES}
    ];

    model: any[];

    constructor(private auth: AuthService) {
        this.model = [{
            label: 'Menu',
            items: this.entries.map(e => ({
                label: e.label,
                icon: e.icon,
                routerLink: e.routerLink,
                visible: e.roles.some(r => this.auth.hasRole(r))
            }))
        }];
    }
}
