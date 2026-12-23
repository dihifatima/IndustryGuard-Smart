import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {RouterLink} from '@angular/router';
import {forkJoin, Observable, of} from 'rxjs';
import {catchError, map} from 'rxjs/operators';
import {AuthService} from '../../core/auth/auth.service';
import {AnomalyService} from '../../core/services/anomaly.service';
import {EquipmentService} from '../../core/services/equipment.service';
import {AlertService} from '../../core/services/alert.service';
import {InterventionService} from '../../core/services/intervention.service';
import {AnomalyStats} from '../../core/models/anomaly.model';
import {MachineState} from '../../core/models/equipment.model';
import {Alert, alertStatusLabel} from '../../core/models/alert.model';
import {Intervention, interventionStatusLabel} from '../../core/models/intervention.model';

interface Part { label: string; value: number; couleur: string; }

@Component({
    standalone: true,
    imports: [CommonModule, RouterLink],
    templateUrl: './dashboard.component.html',
    styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
    readonly aujourdhui = new Date();
    readonly prenom: string;
    readonly alertLabel = alertStatusLabel;
    readonly interventionLabel = interventionStatusLabel;

    loading = true;
    erreur = false;
    stats: AnomalyStats | null = null;
    etats: Part[] = [];
    severites: Part[] = [];
    alertes: Alert[] = [];
    interventions: Intervention[] = [];

    constructor(auth: AuthService, private anomalyApi: AnomalyService, private equipmentApi: EquipmentService,
                private alertApi: AlertService, private interventionApi: InterventionService) {
        this.prenom = auth.getUser()?.fullName.split(' ')[0] ?? '';
    }

    ngOnInit() {
        this.charger();
    }

    charger() {
        this.loading = true;
        this.erreur = false;
        const recent = {page: 0, size: 5, sort: 'createdAt,desc'};

        forkJoin({
            stats: this.safe(this.anomalyApi.getStats(), null),
            marche: this.compter('RUNNING'),
            arret: this.compter('STOPPED'),
            maintenance: this.compter('MAINTENANCE'),
            panne: this.compter('FAULT'),
            alertes: this.safe(this.alertApi.search(recent).pipe(map(p => p.content)), []),
            interventions: this.safe(this.interventionApi.search(recent).pipe(map(p => p.content)), [])
        }).subscribe(r => {
            this.stats = r.stats;
            this.etats = [
                {label: 'En marche', value: r.marche, couleur: '#10b981'},
                {label: 'Arrêtés', value: r.arret, couleur: '#f59e0b'},
                {label: 'Maintenance', value: r.maintenance, couleur: '#6366f1'},
                {label: 'En panne', value: r.panne, couleur: '#ef4444'}
            ];
            this.severites = r.stats ? [
                {label: 'Critique', value: r.stats.criticalCount, couleur: '#ef4444'},
                {label: 'Haute', value: r.stats.highCount, couleur: '#f97316'},
                {label: 'Moyenne', value: r.stats.mediumCount, couleur: '#eab308'},
                {label: 'Faible', value: r.stats.lowCount, couleur: '#10b981'}
            ] : [];
            this.alertes = r.alertes;
            this.interventions = r.interventions;
            this.loading = false;
        });
    }

    get parc(): number {
        return this.etats.reduce((s, e) => s + e.value, 0);
    }

    get disponibilite(): number {
        return this.parc ? Math.round(100 * this.etats[0].value / this.parc) : 0;
    }

    /** Dégradé conique qui dessine l'anneau d'état du parc. */
    get anneau(): string {
        if (!this.parc) {
            return 'var(--surface-border)';
        }
        let debut = 0;
        const parts = this.etats.map(e => {
            const fin = debut + 100 * e.value / this.parc;
            const segment = `${e.couleur} ${debut}% ${fin}%`;
            debut = fin;
            return segment;
        });
        return `conic-gradient(${parts.join(', ')})`;
    }

    largeur(v: number): number {
        const max = Math.max(1, ...this.severites.map(s => s.value));
        return 100 * v / max;
    }

    private compter(state: MachineState): Observable<number> {
        return this.safe(this.equipmentApi.search({state, page: 0, size: 1}).pipe(map(p => p.totalElements)), 0);
    }

    private safe<T>(source: Observable<T>, secours: T): Observable<T> {
        return source.pipe(catchError(() => {
            this.erreur = true;
            return of(secours);
        }));
    }
}
