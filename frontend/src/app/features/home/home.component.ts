import {Component} from '@angular/core';
import {NgClass, NgFor} from '@angular/common';
import {KeycloakService} from 'keycloak-angular';

@Component({
    standalone: true,
    imports: [NgClass, NgFor],
    templateUrl: './home.component.html',
    styleUrls: ['./home.component.scss']
})
export class HomeComponent {
    readonly annee = new Date().getFullYear();
    readonly filtres = ['Tous', 'Normal', 'Alerte', 'Maintenance'];
    filtre = 'Tous';

    // Exemples fictifs : la page est publique, aucune donnée réelle n'est affichée
    private readonly exemples = [
        {nom: 'Compresseur A1', etat: 'Normal'},
        {nom: 'Pompe P2', etat: 'Alerte'},
        {nom: 'Convoyeur C3', etat: 'Maintenance'},
        {nom: 'Moteur M4', etat: 'Normal'}
    ];

    constructor(private keycloak: KeycloakService) {}

    get equipements() {
        return this.exemples.filter(e => this.filtre === 'Tous' || e.etat === this.filtre);
    }

    login() {
        this.keycloak.login({redirectUri: window.location.origin + '/dashboard'});
    }
}
