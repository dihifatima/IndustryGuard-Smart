import {Component, EventEmitter, OnDestroy, OnInit, Output} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {HttpErrorResponse} from '@angular/common/http';
import {ButtonModule} from 'primeng/button';
import {DropdownModule} from 'primeng/dropdown';
import {TagModule} from 'primeng/tag';
import {Subscription, timer} from 'rxjs';
import {exhaustMap, takeUntil, takeWhile} from 'rxjs/operators';
import {EquipmentService} from '../../../core/services/equipment.service';
import {SensorService} from '../../../core/services/sensor.service';
import {AnomalyService} from '../../../core/services/anomaly.service';
import {TelemetryService} from '../../../core/services/telemetry.service';
import {serverMessage} from '../../../core/http/error.interceptor';
import {
    Anomaly, DATASET_OPTIONS, DatasetName, MODEL_OPTIONS, ModelName, severityLabel, severityTag
} from '../../../core/models/anomaly.model';
import {batchStatusLabel, batchStatusSeverity, TelemetryBatch} from '../../../core/models/telemetry.model';
import {EquipmentSummary} from '../../../core/models/equipment.model';
import {Sensor} from '../../../core/models/sensor.model';

const POLL_MS = 1000;
const TIMEOUT_MS = 120_000;

/** Import d'un CSV puis analyse IA, depuis la page Télémétrie. */
@Component({
    selector: 'app-signal-analysis',
    standalone: true,
    imports: [CommonModule, FormsModule, RouterModule, ButtonModule, DropdownModule, TagModule],
    templateUrl: './signal-analysis.component.html'
})
export class SignalAnalysisComponent implements OnInit, OnDestroy {
    /** Signale un nouvel import, pour rafraîchir la liste des lots. */
    @Output() importStarted = new EventEmitter<void>();

    equipments: (EquipmentSummary & {label: string})[] = [];
    equipment: EquipmentSummary | null = null;
    sensors: Sensor[] = [];
    private equipmentsSub?: Subscription;
    private sensorsSub?: Subscription;

    readonly modelOptions = MODEL_OPTIONS;
    readonly datasetOptions = DATASET_OPTIONS;
    readonly statusLabel = batchStatusLabel;
    readonly statusSeverity = batchStatusSeverity;
    readonly severityLabel = severityLabel;
    readonly severityTag = severityTag;

    file: File | null = null;
    uploading = false;
    polling = false;
    timedOut = false;
    analyzing = false;
    batchId: string | null = null;
    batch: TelemetryBatch | null = null;
    importError: string | null = null;
    analysisError: string | null = null;
    result: Anomaly | null = null;

    sensorId: string | null = null;
    model: ModelName = 'tcn';
    dataset: DatasetName = 'cwru_p2';

    private importSub?: Subscription;
    private analysisSub?: Subscription;

    constructor(private telemetry: TelemetryService, private anomalies: AnomalyService,
                private equipmentService: EquipmentService, private sensorService: SensorService) {}

    ngOnInit(): void {
        this.equipmentsSub = this.equipmentService.search({page: 0, size: 100, sort: 'name,asc'}).subscribe(page => {
            this.equipments = page.content.map(e => ({...e, label: `${e.code} — ${e.name}`}));
        });
    }

    onEquipmentChange(): void {
        this.resetImport();
        this.sensorsSub?.unsubscribe();
        this.sensors = [];
        this.sensorId = null;
        if (this.equipment) {
            this.sensorsSub = this.sensorService.list(this.equipment.id)
                .subscribe(list => (this.sensors = list.filter(s => s.active)));
        }
    }

    get expectedHeader(): string {
        const sensor = this.sensors.find(s => s.id === this.sensorId);
        return sensor ? `timestamp,${sensor.code}` : '';
    }

    get imported(): boolean {
        return !!this.batch && (this.batch.status === 'COMPLETED' || this.batch.status === 'COMPLETED_WITH_ERRORS');
    }

    get minPoints(): number {
        return this.datasetOptions.find(d => d.value === this.dataset)!.minPoints;
    }

    get enoughPoints(): boolean {
        return !!this.batch && this.batch.rowCount >= this.minPoints;
    }

    onFileSelected(event: Event): void {
        this.resetImport();
        const file = (event.target as HTMLInputElement).files?.[0] ?? null;
        if (file && (!file.name.toLowerCase().endsWith('.csv') || file.size === 0 || file.size > 200 * 1024 * 1024)) {
            this.importError = 'Choisissez un fichier .csv non vide, de 200 Mo au maximum.';
            this.file = null;
            return;
        }
        this.file = file;
    }

    upload(): void {
        if (!this.file || !this.equipment || !this.sensorId) return;
        this.resetImport();
        this.uploading = true;
        this.importSub = this.telemetry.importCsv(this.equipment.id, this.file).subscribe({
            next: response => {
                this.uploading = false;
                this.batchId = response.batchId;
                this.importStarted.emit();
                this.poll();
            },
            error: (e: HttpErrorResponse) => {
                this.uploading = false;
                this.importError = serverMessage(e);
            }
        });
    }

    /** Suit le lot chaque seconde tant qu'il est en cours, pendant 2 minutes au plus. */
    poll(): void {
        this.importSub?.unsubscribe();
        this.polling = true;
        this.timedOut = false;
        this.importError = null;
        this.importSub = timer(0, POLL_MS).pipe(
            exhaustMap(() => this.telemetry.getBatch(this.batchId!)),
            takeWhile(batch => batch.status === 'IN_PROGRESS', true),
            takeUntil(timer(TIMEOUT_MS))
        ).subscribe({
            next: batch => (this.batch = batch),
            error: (e: HttpErrorResponse) => {
                this.polling = false;
                this.importError = serverMessage(e);
            },
            complete: () => {
                this.polling = false;
                this.importStarted.emit();
                this.timedOut = !this.batch || this.batch.status === 'IN_PROGRESS';
            }
        });
    }

    /** Un résultat affiché ne doit plus correspondre à d'anciens choix. */
    clearResult(): void {
        this.analysisSub?.unsubscribe();
        this.analyzing = false;
        this.result = null;
        this.analysisError = null;
    }

    analyze(): void {
        const sensor = this.sensors.find(s => s.id === this.sensorId);
        if (!sensor || !this.equipment || !this.imported || !this.enoughPoints) return;
        this.clearResult();
        this.analyzing = true;
        this.analysisSub = this.anomalies.analyze({
            equipmentId: this.equipment.id,
            equipmentCode: this.equipment.code,
            equipmentName: this.equipment.name,
            sensorId: sensor.id,
            sensorCode: sensor.code,
            dataset: this.dataset,
            model: this.model,
            batchId: this.batch!.id
        }).subscribe({
            next: result => {
                this.analyzing = false;
                this.result = result;
            },
            error: (e: HttpErrorResponse) => {
                this.analyzing = false;
                this.analysisError = serverMessage(e);
            }
        });
    }

    ngOnDestroy(): void {
        this.equipmentsSub?.unsubscribe();
        this.sensorsSub?.unsubscribe();
        this.importSub?.unsubscribe();
        this.analysisSub?.unsubscribe();
    }

    private resetImport(): void {
        this.importSub?.unsubscribe();
        this.clearResult();
        this.batch = null;
        this.batchId = null;
        this.importError = null;
        this.uploading = false;
        this.polling = false;
        this.timedOut = false;
    }
}
