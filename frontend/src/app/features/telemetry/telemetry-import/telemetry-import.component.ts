import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {ConfirmationService, MessageService} from 'primeng/api';
import {TableModule} from 'primeng/table';
import {ButtonModule} from 'primeng/button';
import {DropdownModule} from 'primeng/dropdown';
import {TagModule} from 'primeng/tag';
import {RippleModule} from 'primeng/ripple';
import {TooltipModule} from 'primeng/tooltip';
import {EMPTY, Subject, Subscription, timer} from 'rxjs';
import {catchError, exhaustMap, switchMap, takeWhile} from 'rxjs/operators';
import {TelemetryService} from '../../../core/services/telemetry.service';
import {EquipmentService} from '../../../core/services/equipment.service';
import {EquipmentSummary} from '../../../core/models/equipment.model';
import {
    BATCH_STATUS_OPTIONS,
    BatchStatus,
    batchStatusLabel,
    batchStatusSeverity,
    TelemetryBatch
} from '../../../core/models/telemetry.model';
import {HasRoleDirective} from '../../../core/auth/has-role.directive';
import {DELETE_ROLES} from '../../../core/auth/permissions';

/** Limite par défaut du backend (IMPORT_MAX_SIZE). */
const MAX_SIZE = 200 * 1024 * 1024;
const POLL_MS = 3000;

@Component({
    selector: 'app-telemetry-import',
    standalone: true,
    imports: [CommonModule, FormsModule, RouterModule, TableModule, ButtonModule, DropdownModule,
        TagModule, RippleModule, TooltipModule, HasRoleDirective],
    templateUrl: './telemetry-import.component.html',
    styleUrls: ['./telemetry-import.component.scss']
})
export class TelemetryImportComponent implements OnInit, OnDestroy {
    @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

    readonly deleteRoles = DELETE_ROLES;
    readonly statusOptions = BATCH_STATUS_OPTIONS;
    readonly statusLabel = batchStatusLabel;
    readonly statusSeverity = batchStatusSeverity;

    equipments: { id: string; label: string }[] = [];
    equipmentId: string | null = null;
    file: File | null = null;
    fileError: string | null = null;
    uploading = false;

    batches: TelemetryBatch[] = [];
    total = 0;
    loading = false;
    first = 0;
    rows = 10;
    status: BatchStatus | null = null;
    filterEquipmentId: string | null = null;

    private reload$ = new Subject<void>();
    private sub = new Subscription();

    constructor(
        private service: TelemetryService,
        private equipmentService: EquipmentService,
        private confirmation: ConfirmationService,
        private messages: MessageService
    ) {}

    ngOnInit(): void {
        // Tant qu'un lot affiché est en cours d'import ou de suppression, la liste est rafraîchie.
        this.sub.add(
            this.reload$.pipe(
                switchMap(() => timer(0, POLL_MS).pipe(
                    exhaustMap(() => this.service.batches({
                        status: this.status,
                        equipmentId: this.filterEquipmentId,
                        page: Math.floor(this.first / this.rows),
                        size: this.rows
                    })),
                    takeWhile(page => page.content.some(
                        b => b.status === 'IN_PROGRESS' || b.status === 'DELETING'), true),
                    catchError(() => {
                        this.loading = false;
                        return EMPTY;
                    })
                ))
            ).subscribe(page => {
                this.batches = page.content;
                this.total = page.totalElements;
                this.loading = false;
            })
        );

        this.sub.add(
            this.equipmentService.search({page: 0, size: 100, sort: 'name,asc'}).subscribe(page => {
                this.equipments = page.content.map((e: EquipmentSummary) => ({id: e.id, label: `${e.code} — ${e.name}`}));
            })
        );
    }

    ngOnDestroy(): void {
        this.sub.unsubscribe();
    }

    equipmentLabel(id: string): string {
        return this.equipments.find(e => e.id === id)?.label ?? id;
    }

    onFileSelected(event: Event): void {
        const file = (event.target as HTMLInputElement).files?.[0] ?? null;
        this.fileError = null;
        if (file) {
            if (!file.name.toLowerCase().endsWith('.csv') || file.name.length > 255) {
                this.fileError = 'Le fichier doit avoir l\'extension .csv (255 caractères au maximum).';
            } else if (file.size === 0) {
                this.fileError = 'Le fichier est vide.';
            } else if (file.size > MAX_SIZE) {
                this.fileError = 'Le fichier dépasse 200 Mo.';
            }
        }
        this.file = this.fileError ? null : file;
    }

    upload(): void {
        if (!this.file || !this.equipmentId) {
            return;
        }
        this.uploading = true;
        this.service.importCsv(this.equipmentId, this.file).subscribe({
            next: () => {
                this.uploading = false;
                this.file = null;
                this.fileInput.nativeElement.value = '';
                this.messages.add({severity: 'success', summary: 'Import lancé', detail: 'Le traitement est en cours.'});
                this.applyFilters();
            },
            // Le message du backend est déjà affiché par ErrorInterceptor
            error: () => (this.uploading = false)
        });
    }

    onLazyLoad(e: { first?: number; rows?: number | null }): void {
        this.first = e.first ?? 0;
        this.rows = e.rows ?? this.rows;
        this.reload();
    }

    applyFilters(): void {
        this.first = 0;
        this.reload();
    }

    reload(): void {
        this.loading = true;
        this.reload$.next();
    }

    confirmDelete(batch: TelemetryBatch): void {
        this.confirmation.confirm({
            header: 'Supprimer le lot',
            message: `Supprimer « ${batch.fileName} » et toutes ses mesures ? Cette action est définitive.`,
            icon: 'pi pi-exclamation-triangle',
            acceptLabel: 'Supprimer',
            rejectLabel: 'Annuler',
            acceptButtonStyleClass: 'p-button-danger',
            accept: () => this.service.deleteBatch(batch.id).subscribe(() => {
                this.messages.add({severity: 'success', summary: 'Suppression lancée', detail: batch.fileName});
                this.reload();
            })
        });
    }
}
