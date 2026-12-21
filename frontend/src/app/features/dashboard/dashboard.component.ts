import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {AuthService, CurrentUser} from '../../core/auth/auth.service';

@Component({
    standalone: true,
    imports: [CommonModule],
    template: `
        <h2>Tableau de bord</h2>
        <div *ngIf="user">
            <p>Connecté : <b>{{ user.fullName }}</b> ({{ user.username }})</p>
            <p>Rôle : <b>{{ user.roles.join(', ') }}</b></p>
            <button class="p-button" (click)="logout()">Se déconnecter</button>
        </div>`
})
export class DashboardComponent {
    user: CurrentUser | null;

    constructor(private auth: AuthService) {
        this.user = this.auth.getUser();
    }

    logout() {
        this.auth.logout();
    }
}