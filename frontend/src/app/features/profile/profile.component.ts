import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute} from '@angular/router';
import {KeycloakService} from 'keycloak-angular';
import {AppRole, AuthService, CurrentUser} from '../../core/auth/auth.service';
import {roleLabel} from '../../core/models/user.model';
import {UserService} from '../../core/services/user.service';
import {LayoutService} from '../../layout/service/app.layout.service';

const DROITS: Record<AppRole, {mission: string; couleur: string; liste: string[]}> = {
    ADMIN: {
        mission: 'Vous administrez la plateforme, ses utilisateurs et le parc.',
        couleur: '#4f46e5',
        liste: ['Gérer les utilisateurs et leurs rôles', 'Ajouter, modifier et supprimer équipements et capteurs',
            'Importer la télémétrie', 'Lancer les analyses IA', 'Consulter alertes et interventions']
    },
    MAINTENANCE_MANAGER: {
        mission: 'Vous pilotez la maintenance et traitez les alertes.',
        couleur: '#0e7490',
        liste: ['Ajouter et modifier équipements et capteurs', 'Importer la télémétrie et lancer les analyses IA',
            'Acquitter, escalader et clôturer les alertes', 'Planifier et assigner les interventions',
            'Consulter la liste des techniciens']
    },
    TECHNICIAN: {
        mission: 'Vous réalisez les interventions sur le terrain.',
        couleur: '#047857',
        liste: ['Consulter équipements, télémétrie et anomalies', 'Consulter les alertes',
            'Démarrer et terminer les interventions']
    }
};

@Component({
    standalone: true,
    imports: [CommonModule],
    template: `
        <ng-container *ngIf="user">
            <header class="banner" [style.background]="droits.couleur">
                <span class="avatar">{{ user.fullName.charAt(0).toUpperCase() }}</span>
                <div>
                    <h2>{{ user.fullName }}</h2>
                    <p>{{ role }}. {{ droits.mission }}</p>
                </div>
            </header>

            <div class="grid">
                <div class="col-12 lg:col-6">
                    <section class="panel">
                        <h3>Informations personnelles</h3>
                        <dl>
                            <dt>Identifiant</dt><dd>{{ user.username }}</dd>
                            <dt>E-mail</dt><dd>{{ user.email || 'Non renseigné' }}</dd>
                            <dt>Rôle</dt><dd>{{ role }}</dd>
                            <dt>Compte</dt><dd>{{ actif ? 'Actif' : 'Désactivé' }}</dd>
                        </dl>
                    </section>
                </div>
                <div class="col-12 lg:col-6">
                    <section class="panel">
                        <h3>Vos droits d’accès</h3>
                        <ul>
                            <li *ngFor="let d of droits.liste"><i class="pi pi-check" [style.color]="droits.couleur"></i>{{ d }}</li>
                        </ul>
                    </section>
                </div>
                <div class="col-12" id="parametres">
                    <section class="panel">
                        <h3>Paramètres</h3>
                        <div class="flex flex-wrap gap-2">
                            <button type="button" class="p-button p-button-outlined" (click)="layout.toggleTheme()">
                                {{ layout.dark ? 'Passer au thème clair' : 'Passer au thème sombre' }}
                            </button>
                            <button type="button" class="p-button p-button-outlined" (click)="changePassword()">Changer le mot de passe</button>
                            <button type="button" class="p-button p-button-danger p-button-outlined" (click)="auth.logout()">Se déconnecter</button>
                        </div>
                    </section>
                </div>
            </div>
        </ng-container>`,
    styles: [`
        .banner { display: flex; align-items: center; gap: 1.25rem; padding: 1.75rem; border-radius: 14px; color: #fff; margin-bottom: 1rem; }
        .banner h2 { color: #fff; margin: 0 0 .25rem; }
        .banner p { margin: 0; }
        .avatar { display: grid; place-items: center; flex: none; width: 4.5rem; height: 4.5rem; border-radius: 50%; background: #fff; color: #1e1b4b; font-size: 2rem; font-weight: 700; }
        .panel { height: 100%; background: var(--surface-card); border: 1px solid var(--surface-border); border-radius: 14px; padding: 1.5rem; }
        dl { display: grid; grid-template-columns: max-content 1fr; gap: .85rem 1.5rem; margin: 0; }
        dt { color: var(--text-color-secondary); }
        dd { margin: 0; font-weight: 600; overflow-wrap: anywhere; }
        ul { list-style: none; margin: 0; padding: 0; }
        li { display: flex; gap: .6rem; padding: .35rem 0; }
    `]
})
export class ProfileComponent implements OnInit {
    user: CurrentUser | null;
    actif = true;

    constructor(public auth: AuthService, public layout: LayoutService, private users: UserService,
                private keycloak: KeycloakService, private route: ActivatedRoute) {
        this.user = auth.getUser();
    }

    ngOnInit() {
        // Les données du token restent affichées si /users/me échoue
        this.users.me().subscribe({next: u => this.actif = u.enabled, error: () => {}});
        this.route.fragment.subscribe(f => {
            if (f) {
                setTimeout(() => document.getElementById(f)?.scrollIntoView({behavior: 'smooth'}));
            }
        });
    }

    get role() {
        return roleLabel(this.user?.roles[0]);
    }

    get droits() {
        return DROITS[this.user?.roles[0] ?? 'TECHNICIAN'];
    }

    changePassword() {
        this.keycloak.getKeycloakInstance().login({action: 'UPDATE_PASSWORD'});
    }
}
