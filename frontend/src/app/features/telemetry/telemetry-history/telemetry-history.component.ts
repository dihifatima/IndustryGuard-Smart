import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {ActivatedRoute, RouterModule} from '@angular/router';
import {TableModule} from 'primeng/table';
import {ButtonModule} from 'primeng/button';
import {DropdownModule} from 'primeng/dropdown';
import {CalendarModule} from 'primeng/calendar';
import {RippleModule} from 'primeng/ripple';
import {EMPTY, Subject, Subscription} from 'rxjs';
import {catchError, switchMap, tap} from 'rxjs/operators';
import {TelemetryService} from '../../../core/services/telemetry.service';
import {EquipmentService} from '../../../core/services/equipment.service';
import {
    BUCKET_OPTIONS,
    HistoryBucket,
    HistoryPoint,
    Measurement,
    MeasurementFilter,
    Signal
} from '../../../core/models/telemetry.model';
import {HasRoleDirective} from '../../../core/auth/has-role.directive';
import {WRITE_ROLES} from '../../../core/auth/permissions';

const DAY_MS = 24 * 60 * 60 * 1000;

interface Chart {
    line: string;
    band: string | null;
    min: number;
    max: number;
    start: string;
    end: string;
    points: number;
}

@Component({
    selector: 'app-telemetry-history',
    standalone: true,
    imports: [CommonModule, FormsModule, RouterModule, TableModule, ButtonModule, DropdownModule,
        CalendarModule, RippleModule, HasRoleDirective],
    templateUrl: './telemetry-history.component.html',
    styleUrls: ['./telemetry-history.component.scss']
})
export class TelemetryHistoryComponent implements OnInit, OnDestroy {
    readonly writeRoles = WRITE_ROLES;
    readonly bucketOptions = BUCKET_OPTIONS;

    equipments: { id: string; label: string }[] = [];
    signals: Signal[] = [];

    equipmentId: string | null = null;
    signalId: string | null = null;
    batchId: string | null = null;
    from: Date | null = null;
    to: Date | null = null;
    bucket: HistoryBucket | null = null;

    chart: Chart | null = null;
    chartLoading = false;
    emptyChart = false;

    measurements: Measurement[] = [];
    total = 0;
    loading = false;
    first = 0;
    rows = 50;

    /** Filtres appliqués au tableau : figés au clic sur « Afficher ». */
    private applied: Omit<MeasurementFilter, 'page' | 'size'> = {};
    private table$ = new Subject<void>();
    private chart$ = new Subject<void>();
    private equipment$ = new Subject<string | null>();
    private latest$ = new Subject<string>();
    private sub = new Subscription();

    constructor(
        private route: ActivatedRoute,
        private service: TelemetryService,
        private equipmentService: EquipmentService
    ) {}

    get signal(): Signal | undefined {
        return this.signals.find(s => s.id === this.signalId);
    }

    ngOnInit(): void {
        // switchMap : une réponse tardive ne remplace jamais une requête plus récente
        this.sub.add(
            this.table$.pipe(
                tap(() => (this.loading = true)),
                switchMap(() => this.service.search({
                    ...this.applied,
                    page: Math.floor(this.first / this.rows),
                    size: this.rows
                }).pipe(catchError(() => {
                    this.loading = false;
                    return EMPTY;
                })))
            ).subscribe(page => {
                this.measurements = page.content;
                this.total = page.totalElements;
                this.loading = false;
            })
        );

        this.sub.add(
            this.chart$.pipe(
                tap(() => {
                    this.chart = null;
                    this.emptyChart = false;
                }),
                switchMap(() => {
                    if (!this.signalId || !this.from || !this.to || this.signal?.valueType !== 'NUMERIC') {
                        this.chartLoading = false;
                        return EMPTY;
                    }
                    this.chartLoading = true;
                    return this.service.history(this.signalId, this.from, this.to, this.bucket).pipe(catchError(() => {
                        this.chartLoading = false;
                        return EMPTY;
                    }));
                })
            ).subscribe(points => {
                this.chartLoading = false;
                this.chart = this.buildChart(points);
                this.emptyChart = !this.chart;
            })
        );

        this.sub.add(
            this.equipment$.pipe(
                switchMap(id => id
                    ? this.service.signals(id).pipe(catchError(() => EMPTY))
                    : EMPTY)
            ).subscribe(signals => (this.signals = signals))
        );

        // Période par défaut : les 24 h qui précèdent la dernière mesure du signal
        this.sub.add(
            this.latest$.pipe(
                switchMap(signalId => this.service.search({signalId, page: 0, size: 1})
                    .pipe(catchError(() => EMPTY)))
            ).subscribe(page => {
                const last = page.content[0];
                if (last) {
                    // +1 ms puis -24 h : la dernière mesure reste incluse malgré les microsecondes de la base
                    this.to = new Date(new Date(last.measuredAt).getTime() + 1);
                    this.from = new Date(this.to.getTime() - DAY_MS);
                }
            })
        );

        this.sub.add(
            this.equipmentService.search({page: 0, size: 100, sort: 'name,asc'}).subscribe(page => {
                this.equipments = page.content.map(e => ({id: e.id, label: `${e.code} — ${e.name}`}));
            })
        );

        // Arrivée depuis la liste des lots : ?batchId=&equipmentId=
        const query = this.route.snapshot.queryParamMap;
        this.batchId = query.get('batchId');
        this.equipmentId = query.get('equipmentId');
        this.applied = {batchId: this.batchId, equipmentId: this.equipmentId};
        this.equipment$.next(this.equipmentId);
    }

    ngOnDestroy(): void {
        this.sub.unsubscribe();
    }

    onEquipmentChange(): void {
        this.signalId = null;
        this.batchId = null;
        this.signals = [];
        this.equipment$.next(this.equipmentId);
    }

    onSignalChange(): void {
        this.chart = null;
        this.emptyChart = false;
        this.from = null;
        this.to = null;
        if (this.signalId) {
            this.latest$.next(this.signalId);
        }
    }

    apply(): void {
        this.applied = {
            equipmentId: this.equipmentId,
            signalId: this.signalId,
            batchId: this.batchId,
            from: this.from,
            to: this.to
        };
        this.first = 0;
        this.table$.next();
        this.chart$.next();
    }

    reset(): void {
        this.equipmentId = null;
        this.from = null;
        this.to = null;
        this.bucket = null;
        this.onEquipmentChange();
        this.apply();
    }

    onLazyLoad(e: { first?: number; rows?: number | null }): void {
        this.first = e.first ?? 0;
        this.rows = e.rows ?? this.rows;
        this.table$.next();
    }

    /** Courbe SVG dans un repère 1000 x 300 ; en mode agrégé, ajoute la bande min-max. */
    private buildChart(points: HistoryPoint[]): Chart | null {
        const data = points
            .map(p => ({
                t: new Date(p.measuredAt).getTime(),
                v: p.avg ?? p.valueNum,
                lo: p.min,
                hi: p.max
            }))
            .filter((p): p is { t: number; v: number; lo: number | undefined; hi: number | undefined } =>
                p.v !== undefined);
        if (data.length === 0) {
            return null;
        }
        let min = Infinity;
        let max = -Infinity;
        for (const p of data) {
            min = Math.min(min, p.lo ?? p.v);
            max = Math.max(max, p.hi ?? p.v);
        }
        const t0 = data[0].t;
        const span = data[data.length - 1].t - t0 || 1;
        const height = max - min;
        const x = (t: number) => ((t - t0) / span) * 1000;
        const y = (v: number) => height === 0 ? 150 : 290 - ((v - min) / height) * 280;
        // Un seul point : trait horizontal pour qu'il reste visible
        const series = data.length === 1 ? [data[0], {...data[0], t: t0 + 1}] : data;
        const aggregated = data[0].lo !== undefined;

        return {
            line: series.map(p => `${x(p.t)},${y(p.v)}`).join(' '),
            band: aggregated
                ? [
                    ...series.map(p => `${x(p.t)},${y(p.hi ?? p.v)}`),
                    ...[...series].reverse().map(p => `${x(p.t)},${y(p.lo ?? p.v)}`)
                ].join(' ')
                : null,
            min,
            max,
            start: points[0].measuredAt,
            end: points[points.length - 1].measuredAt,
            points: data.length
        };
    }
}
