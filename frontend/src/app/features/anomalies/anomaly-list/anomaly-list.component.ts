import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, Router, RouterModule} from '@angular/router';
import {MenuItem} from 'primeng/api';
import {TabMenuModule} from 'primeng/tabmenu';
import {MessageService} from 'primeng/api';
import {TableModule} from 'primeng/table';
import {ButtonModule} from 'primeng/button';
import {InputTextModule} from 'primeng/inputtext';
import {InputTextareaModule} from 'primeng/inputtextarea';
import {DropdownModule} from 'primeng/dropdown';
import {TagModule} from 'primeng/tag';
import {DialogModule} from 'primeng/dialog';
import {RippleModule} from 'primeng/ripple';
import {TooltipModule} from 'primeng/tooltip';
import {EMPTY, Subject, Subscription} from 'rxjs';
import {catchError, debounceTime, switchMap, tap} from 'rxjs/operators';
import {AnomalyService} from '../../../core/services/anomaly.service';
import {EquipmentService} from '../../../core/services/equipment.service';
import {SensorService} from '../../../core/services/sensor.service';
import {
    Anomaly,
    AnomalyStats,
    QUALIFICATION_OPTIONS,
    qualificationLabel,
    qualificationSeverity,
    SEVERITY_OPTIONS,
    severityLabel,
    severityTag
} from '../../../core/models/anomaly.model';
import {EquipmentSummary} from '../../../core/models/equipment.model';
import {Sensor} from '../../../core/models/sensor.model';
import {HasRoleDirective} from '../../../core/auth/has-role.directive';
import {WRITE_ROLES} from '../../../core/auth/permissions';

interface LazyEvent {
    first?: number;
    rows?: number;
    sortField?: string | string[] | null;
    sortOrder?: number | null;
}

@Component({
    selector: 'app-anomaly-list',
    standalone: true,
    imports: [
        CommonModule, ReactiveFormsModule, RouterModule, TableModule, ButtonModule,
        InputTextModule, InputTextareaModule, DropdownModule,
        TagModule, DialogModule, RippleModule, TooltipModule, TabMenuModule, HasRoleDirective
    ],
    templateUrl: './anomaly-list.component.html',
    styleUrls: ['./anomaly-list.component.scss']
})
export class AnomalyListComponent implements OnInit, OnDestroy {
    readonly writeRoles = WRITE_ROLES;
    readonly severityOptions = SEVERITY_OPTIONS;
    readonly qualificationOptions = QUALIFICATION_OPTIONS;
    readonly severityLabel = severityLabel;
    readonly severityTag = severityTag;
    readonly qualificationLabel = qualificationLabel;
    readonly qualificationSeverity = qualificationSeverity;

    items: Anomaly[] = [];
    stats: AnomalyStats | null = null;
    total = 0;
    loading = false;
    first = 0;
    rows = 10;
    sortField = 'detectedAt';
    sortOrder = -1;

    filters: FormGroup;
    qualifyForm: FormGroup;

    qualifyDialogVisible = false;
    submitting = false;
    selectedAnomaly: Anomaly | null = null;

    equipments: EquipmentSummary[] = [];
    sensors: Sensor[] = [];

    anomalyFilter: boolean | null = null;
    readonly tabs: MenuItem[] = [
        {label: 'Tous', command: () => this.selectTab(null)},
        {label: 'Anomalies', command: () => this.selectTab(true)},
        {label: 'Normaux', command: () => this.selectTab(false)}
    ];
    activeTab = this.tabs[0];
    loadError = false;

    private reload$ = new Subject<void>();
    private sub = new Subscription();

    constructor(
        fb: FormBuilder,
        private service: AnomalyService,
        private equipmentService: EquipmentService,
        private sensorService: SensorService,
        private messages: MessageService,
        private route: ActivatedRoute,
        private router: Router
    ) {
        this.filters = fb.group({
            q: [''], severity: [null], qualification: [null], equipmentId: [null], sensorId: [null]
        });
        this.qualifyForm = fb.group({
            qualification: ['CONFIRMED', Validators.required],
            comment: ['']
        });
    }

    ngOnInit(): void {
        const params = this.route.snapshot.queryParamMap;
        const tab = params.get('anomaly');
        if (tab === 'true' || tab === 'false') {
            this.anomalyFilter = tab === 'true';
            this.activeTab = this.tabs[this.anomalyFilter ? 1 : 2];
        }
        const equipmentId = params.get('equipmentId');
        if (equipmentId) {
            this.filters.patchValue({equipmentId}, {emitEvent: false});
            this.loadSensors(equipmentId);
        }
        this.equipmentService.search({page: 0, size: 100, sort: 'name,asc'}).pipe(catchError(() => EMPTY))
            .subscribe(p => (this.equipments = p.content));

        this.sub.add(
            this.reload$.pipe(
                tap(() => { this.loading = true; this.loadError = false; }),
                switchMap(() => {
                    const f = this.filters.value;
                    return this.service.search({
                        q: f.q,
                        severity: f.severity,
                        qualification: f.qualification,
                        equipmentId: f.equipmentId,
                        sensorId: f.sensorId,
                        anomaly: this.anomalyFilter,
                        page: Math.floor(this.first / this.rows),
                        size: this.rows,
                        sort: `${this.sortField},${this.sortOrder === 1 ? 'asc' : 'desc'}`
                    }).pipe(catchError(() => {
                        this.loading = false;
                        this.loadError = true;
                        this.items = [];
                        this.total = 0;
                        return EMPTY;
                    }));
                })
            ).subscribe(page => {
                this.items = page.content;
                this.total = page.totalElements;
                this.loading = false;
            })
        );

        this.sub.add(
            this.filters.valueChanges.pipe(debounceTime(300)).subscribe(() => {
                this.first = 0;
                this.reload$.next();
            })
        );

        this.loadStats();
        this.reload$.next();
    }

    ngOnDestroy(): void {
        this.sub.unsubscribe();
    }

    onLazyLoad(e: LazyEvent): void {
        this.first = e.first ?? 0;
        this.rows = e.rows ?? 10;
        if (typeof e.sortField === 'string' && e.sortField) {
            this.sortField = e.sortField;
            this.sortOrder = e.sortOrder ?? -1;
        }
        this.reload$.next();
    }

    loadStats(): void {
        this.service.getStats().pipe(catchError(() => EMPTY)).subscribe(s => (this.stats = s));
    }

    resetFilters(): void {
        this.sensors = [];
        this.filters.reset({q: '', severity: null, qualification: null, equipmentId: null, sensorId: null});
    }

    selectTab(value: boolean | null): void {
        this.anomalyFilter = value;
        this.activeTab = this.tabs[value === null ? 0 : value ? 1 : 2];
        this.first = 0;
        this.router.navigate([], {relativeTo: this.route, queryParams: {anomaly: value}, queryParamsHandling: 'merge'});
        this.reload$.next();
    }

    onEquipmentFilter(equipmentId: string | null): void {
        this.sensors = [];
        this.filters.patchValue({sensorId: null});
        if (equipmentId) this.loadSensors(equipmentId);
    }

    private loadSensors(equipmentId: string): void {
        this.sensorService.list(equipmentId).pipe(catchError(() => EMPTY)).subscribe(list => (this.sensors = list));
    }

    retry(): void {
        this.reload$.next();
    }


    openQualifyDialog(anomaly: Anomaly): void {
        this.selectedAnomaly = anomaly;
        this.qualifyForm.reset({
            qualification: anomaly.qualification,
            comment: anomaly.qualificationComment ?? ''
        });
        this.qualifyDialogVisible = true;
    }

    submitQualify(): void {
        if (!this.selectedAnomaly || this.qualifyForm.invalid) {
            return;
        }
        this.submitting = true;
        const v = this.qualifyForm.value;
        this.service.qualify(this.selectedAnomaly.id, {
            qualification: v.qualification,
            comment: v.comment
        }).subscribe({
            next: () => {
                this.submitting = false;
                this.qualifyDialogVisible = false;
                this.messages.add({severity: 'success', summary: 'Anomalie qualifiée', detail: 'Statut mis à jour.'});
                this.loadStats();
                this.reload$.next();
            },
            error: () => {
                this.submitting = false;
            }
        });
    }
}
