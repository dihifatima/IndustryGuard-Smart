import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {MessageService} from 'primeng/api';
import {TableModule} from 'primeng/table';
import {ButtonModule} from 'primeng/button';
import {InputTextModule} from 'primeng/inputtext';
import {InputTextareaModule} from 'primeng/inputtextarea';
import {InputNumberModule} from 'primeng/inputnumber';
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
        InputTextModule, InputTextareaModule, InputNumberModule, DropdownModule,
        TagModule, DialogModule, RippleModule, TooltipModule, HasRoleDirective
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
    analyzeForm: FormGroup;
    qualifyForm: FormGroup;

    analyzeDialogVisible = false;
    qualifyDialogVisible = false;
    submitting = false;
    selectedAnomaly: Anomaly | null = null;

    equipments: EquipmentSummary[] = [];
    sensors: Sensor[] = [];

    private reload$ = new Subject<void>();
    private sub = new Subscription();

    constructor(
        fb: FormBuilder,
        private service: AnomalyService,
        private equipmentService: EquipmentService,
        private sensorService: SensorService,
        private messages: MessageService
    ) {
        this.filters = fb.group({q: [''], severity: [null], qualification: [null]});
        this.analyzeForm = fb.group({
            equipmentId: [null, Validators.required],
            sensorId: [null, Validators.required],
            windowSize: [64, [Validators.required, Validators.min(8)]],
            anomalyType: [''],
            description: ['']
        });
        this.qualifyForm = fb.group({
            qualification: ['CONFIRMED', Validators.required],
            comment: ['']
        });
    }

    ngOnInit(): void {
        this.sub.add(
            this.reload$.pipe(
                tap(() => (this.loading = true)),
                switchMap(() => {
                    const f = this.filters.value;
                    return this.service.search({
                        q: f.q,
                        severity: f.severity,
                        qualification: f.qualification,
                        page: Math.floor(this.first / this.rows),
                        size: this.rows,
                        sort: `${this.sortField},${this.sortOrder === 1 ? 'asc' : 'desc'}`
                    }).pipe(catchError(() => {
                        this.loading = false;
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
        this.filters.reset({q: '', severity: null, qualification: null});
    }

    openAnalyzeDialog(): void {
        this.analyzeForm.reset({equipmentId: null, sensorId: null, windowSize: 64, anomalyType: '', description: ''});
        this.sensors = [];
        this.analyzeDialogVisible = true;
        this.equipmentService.search({page: 0, size: 100}).pipe(catchError(() => EMPTY)).subscribe(p => {
            this.equipments = p.content;
        });
    }

    onEquipmentChange(equipmentId: string | null): void {
        this.analyzeForm.patchValue({sensorId: null});
        this.sensors = [];
        if (equipmentId) {
            this.sensorService.list(equipmentId).pipe(catchError(() => EMPTY)).subscribe(list => {
                this.sensors = list;
            });
        }
    }

    submitAnalyze(): void {
        if (this.analyzeForm.invalid) {
            this.analyzeForm.markAllAsTouched();
            return;
        }
        const v = this.analyzeForm.value;
        const equip = this.equipments.find(e => e.id === v.equipmentId);
        const sensor = this.sensors.find(s => s.id === v.sensorId);

        this.submitting = true;
        this.service.analyze({
            equipmentId: v.equipmentId,
            equipmentCode: equip?.code,
            equipmentName: equip?.name,
            sensorId: v.sensorId,
            sensorCode: sensor?.code,
            windowSize: v.windowSize,
            anomalyType: v.anomalyType || undefined,
            description: v.description || undefined
        }).subscribe({
            next: () => {
                this.submitting = false;
                this.analyzeDialogVisible = false;
                this.messages.add({severity: 'success', summary: 'Analyse terminée', detail: 'Anomalie enregistrée.'});
                this.loadStats();
                this.reload$.next();
            },
            error: () => {
                this.submitting = false;
            }
        });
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
