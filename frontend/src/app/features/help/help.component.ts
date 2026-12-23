import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {RouterLink} from '@angular/router';

@Component({
    standalone: true,
    imports: [CommonModule, RouterLink],
    template: `
        <header class="banner">
            <h2>Aide et documentation</h2>
            <p>Trouvez comment utiliser chaque module d’IndustryGuard Smart.</p>
        </header>

        <h3>Guide des modules</h3>
        <div class="grid">
            <div class="col-12 md:col-6 xl:col-4" *ngFor="let m of modules">
                <a class="card-link" [routerLink]="m.lien">
                    <i class="pi" [ngClass]="m.icone" [style.color]="m.couleur"></i>
                    <b>{{ m.titre }}</b>
                    <span>{{ m.texte }}</span>
                </a>
            </div>
        </div>

        <section class="panel">
            <h3>Questions fréquentes</h3>
            <details *ngFor="let q of faq">
                <summary>{{ q.question }}</summary>
                <p>{{ q.reponse }}</p>
            </details>
        </section>

        <section class="panel">
            <h3>Assistance</h3>
            <p>Décrivez le problème, la page concernée et l’heure à laquelle il s’est produit.</p>
            <a class="p-button" [href]="'mailto:' + support + '?subject=Assistance IndustryGuard'">Contacter le support</a>
        </section>`,
    styles: [`
        .banner { padding: 1.75rem; border-radius: 14px; background: #1e1b4b; color: #fff; margin-bottom: 1.5rem; }
        .banner h2 { color: #fff; margin: 0 0 .25rem; }
        .banner p { margin: 0; }
        .card-link, .panel { display: block; background: var(--surface-card); border: 1px solid var(--surface-border); border-radius: 14px; padding: 1.25rem; }
        .card-link { height: 100%; color: var(--text-color); }
        .card-link:hover { border-color: var(--primary-color); }
        .card-link i { font-size: 1.6rem; }
        .card-link b { display: block; margin: .75rem 0 .25rem; }
        .panel { margin-top: 1rem; }
        details { border-top: 1px solid var(--surface-border); padding: .85rem 0; }
        summary { cursor: pointer; font-weight: 600; }
        .p-button { text-decoration: none; }
    `]
})
export class HelpComponent {
    readonly support = 'support@industryguard.example'; // à remplacer par la vraie adresse

    readonly modules = [
        {titre: 'Tableau de bord', texte: 'Vue d’ensemble du parc, des anomalies et des alertes.', icone: 'pi-chart-bar', couleur: '#4f46e5', lien: '/dashboard'},
        {titre: 'Équipements', texte: 'Fiches, capteurs, localisation et état des machines.', icone: 'pi-cog', couleur: '#0891b2', lien: '/equipments'},
        {titre: 'Télémétrie', texte: 'Import CSV et historique des mesures.', icone: 'pi-wave-pulse', couleur: '#059669', lien: '/telemetry'},
        {titre: 'Anomalies et IA', texte: 'Détection, comparaison CNN et TCN, qualification.', icone: 'pi-bolt', couleur: '#7c3aed', lien: '/anomalies'},
        {titre: 'Alertes', texte: 'Acquitter, escalader puis clôturer.', icone: 'pi-bell', couleur: '#dc2626', lien: '/alerts'},
        {titre: 'Interventions', texte: 'Planifier, assigner, démarrer et terminer.', icone: 'pi-wrench', couleur: '#d97706', lien: '/interventions'}
    ];

    readonly faq = [
        {question: 'Pourquoi certains boutons ne sont-ils pas visibles ?', reponse: 'Les actions dépendent de votre rôle. Vos droits sont listés sur la page Mon profil.'},
        {question: 'Que signifie un faux positif ?', reponse: 'Une anomalie signalée par le modèle mais non confirmée après vérification.'},
        {question: 'Qui peut clôturer une alerte ?', reponse: 'Le responsable maintenance.'},
        {question: 'Comment changer mon mot de passe ?', reponse: 'Ouvrez Mon profil, puis Paramètres, puis Changer le mot de passe.'}
    ];
}
