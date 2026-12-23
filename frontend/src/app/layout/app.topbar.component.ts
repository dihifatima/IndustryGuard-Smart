import {Component, ElementRef, HostListener, OnInit} from '@angular/core';
import {LayoutService} from './service/app.layout.service';
import {AuthService, CurrentUser} from '../core/auth/auth.service';
import {AnomalyService} from '../core/services/anomaly.service';
import {roleLabel} from '../core/models/user.model';

@Component({
    selector: 'app-topbar',
    template: `
        <div class="layout-topbar">
            <a class="layout-topbar-logo" routerLink="/dashboard">
                <img src="assets/images/industryguard-logo-v2.svg" alt="IndustryGuard Smart">
            </a>
            <button type="button" class="p-link layout-menu-button layout-topbar-button"
                    aria-label="Afficher ou masquer le menu" (click)="layoutService.onMenuToggle()">
                <i class="pi pi-bars"></i>
            </button>

            <div class="actions">
                <span class="online" title="Session active"><i></i>Connecté</span>

                <a class="p-link layout-topbar-button" routerLink="/alerts" title="Alertes ouvertes">
                    <i class="pi pi-bell"></i>
                    <b class="badge" *ngIf="alerts">{{ alerts > 99 ? '99+' : alerts }}</b>
                </a>
                <button type="button" class="p-link layout-topbar-button" (click)="layoutService.toggleTheme()"
                        [title]="layoutService.dark ? 'Thème clair' : 'Thème sombre'">
                    <i class="pi" [ngClass]="layoutService.dark ? 'pi-sun' : 'pi-moon'"></i>
                </button>
                <a class="p-link layout-topbar-button" routerLink="/help" title="Aide">
                    <i class="pi pi-question-circle"></i>
                </a>

                <button type="button" class="p-link user" [attr.aria-expanded]="open" (click)="open = !open">
                    <span class="avatar">{{ initials }}</span>
                    <span class="who"><b>{{ user?.fullName }}</b><small>{{ role }}</small></span>
                    <i class="pi pi-angle-down"></i>
                </button>

                <div class="dropdown" *ngIf="open" (click)="open = false">
                    <div class="head"><b>{{ user?.fullName }}</b><small>{{ user?.email }}</small></div>
                    <a routerLink="/profile"><i class="pi pi-user"></i>Mon profil</a>
                    <a routerLink="/profile" fragment="parametres"><i class="pi pi-cog"></i>Paramètres</a>
                    <a routerLink="/help"><i class="pi pi-book"></i>Documentation et aide</a>
                    <button type="button" class="p-link" (click)="auth.logout()">
                        <i class="pi pi-sign-out"></i>Se déconnecter
                    </button>
                </div>
            </div>
        </div>`,
    styles: [`
        .actions { margin-left: auto; display: flex; align-items: center; gap: .25rem; position: relative; }
        .online { display: flex; align-items: center; gap: .4rem; font-size: .85rem; margin-right: .75rem; color: var(--text-color-secondary); }
        .online i { width: 9px; height: 9px; border-radius: 50%; background: #22c55e; }
        .badge { position: absolute; top: 4px; right: 2px; min-width: 1.15rem; padding: 0 .3rem; border-radius: 1rem;
                 background: #ef4444; color: #fff; font-size: .7rem; line-height: 1.15rem; }
        .user { display: flex; align-items: center; gap: .6rem; padding: .35rem .6rem; border-radius: 12px; color: var(--text-color); }
        .user:hover { background: var(--surface-hover); }
        .avatar { display: grid; place-items: center; width: 2.5rem; height: 2.5rem; border-radius: 50%;
                  background: #4f46e5; color: #fff; font-weight: 700; }
        .who { display: flex; flex-direction: column; text-align: left; line-height: 1.2; }
        small { color: var(--text-color-secondary); }
        .dropdown { position: absolute; right: 0; top: calc(100% + .6rem); min-width: 16rem; padding: .5rem;
                    background: var(--surface-overlay); border: 1px solid var(--surface-border); border-radius: 12px;
                    box-shadow: 0 16px 40px rgba(15, 23, 42, .2); }
        .head { display: flex; flex-direction: column; padding: .5rem .75rem .75rem; border-bottom: 1px solid var(--surface-border); margin-bottom: .25rem; }
        .dropdown a, .dropdown button { display: flex; align-items: center; gap: .6rem; width: 100%; padding: .65rem .75rem; border-radius: 8px; color: var(--text-color); }
        .dropdown a:hover, .dropdown button:hover { background: var(--surface-hover); }
        @media (max-width: 991px) { .online, .who, .layout-menu-button { margin: 0; } .online, .who { display: none; } .actions { order: 3; } }
    `]
})
export class AppTopBarComponent implements OnInit {
    user: CurrentUser | null;
    open = false;
    alerts = 0;

    constructor(public layoutService: LayoutService, public auth: AuthService,
                private anomalies: AnomalyService, private host: ElementRef<HTMLElement>) {
        this.user = auth.getUser();
    }

    ngOnInit() {
        this.anomalies.getStats().subscribe({next: s => this.alerts = s.openAlertsCount, error: () => {}});
    }

    get initials() {
        return (this.user?.fullName ?? '?').split(' ').filter(Boolean).slice(0, 2).map(p => p[0].toUpperCase()).join('');
    }

    get role() {
        return roleLabel(this.user?.roles[0]);
    }

    @HostListener('document:click', ['$event.target'])
    closeOutside(target: Node) {
        if (!this.host.nativeElement.querySelector('.actions')?.contains(target)) {
            this.open = false;
        }
    }
}
