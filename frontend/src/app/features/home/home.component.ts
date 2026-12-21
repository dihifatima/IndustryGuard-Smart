import {Component} from '@angular/core';
import {KeycloakService} from 'keycloak-angular';

@Component({
    standalone: true,
    template: `
        <div class="flex flex-column align-items-center justify-content-center min-h-screen">
            <h1>IndustryGuard Smart</h1>
            <p>Surveillance intelligente des équipements industriels</p>
            <button class="p-button" (click)="login()">Se connecter</button>
        </div>`
})
export class HomeComponent {
    constructor(private keycloak: KeycloakService) {}

    login() {
        this.keycloak.login({redirectUri: window.location.origin + '/dashboard'});
    }
}