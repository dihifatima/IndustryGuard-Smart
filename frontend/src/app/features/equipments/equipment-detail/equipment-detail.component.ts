import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, Router, RouterModule} from '@angular/router';
import {HttpErrorResponse} from '@angular/common/http';
import {ConfirmationService, MessageService} from 'primeng/api';
import {ButtonModule} from 'primeng/button';
import {TableModule} from 'primeng/table';
import {TagModule} from 'primeng/tag';
import {DialogModule} from 'primeng/dialog';
import {DropdownModule} from 'primeng/dropdown';
import {InputTextModule} from 'primeng/inputtext';
import {InputNumberModule} from 'primeng/inputnumber';
import {InputSwitchModule} from 'primeng/inputswitch';
import {RippleModule} from 'primeng/ripple';
import {EquipmentService} from '../../../core/services/equipment.service';
import {SensorService} from '../../../core/services/sensor.service';
import {Equipment, MACHINE_STATE_OPTIONS, stateLabel, stateSeverity} from '../../../core/models/equipment.model';
import {Sensor} from '../../../core/models/sensor.model';
import {HasRoleDirective} from '../../../core/auth/has-role.directive';
import {DELETE_ROLES, WRITE_ROLES} from '../../../core/auth/permissions';
import {applyServerErrors, emptyToNull, fieldError} from '../../../core/forms/form-errors';

@Component({
    selector: 'app-equipment-detail',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterModule, ButtonModule, TableModule, TagModule,
        DialogModule, DropdownModule, InputTextModule, InputNumberModule, InputSwitchModule, RippleModule,
        HasRoleDirective],
    templateUrl: './equipment-detail.component.html',
    styleUrls: ['./equipment-detail.component.scss']
})
export class EquipmentDetailComponent implements OnInit {
    readonly writeRoles = WRITE_ROLES;
    readonly deleteRoles = DELETE_ROLES;
    readonly stateOptions = MACHINE_STATE_OPTIONS;
    readonly stateLabel = stateLabel;
    readonly stateSeverity = stateSeverity;

    equipment: Equipment | null = null;
    sensors: Sensor[] = [];
    loading = true;
    saving = false;

    statusDialog = false;
    locationDialog = false;
    sensorDialog = false;
    editingSensor: Sensor | null = null;

    statusForm: FormGroup;
    locationForm: FormGroup;
    sensorForm: FormGroup;

    constructor(
        fb: FormBuilder,
        private route: ActivatedRoute,
        private router: Router,
        private equipmentService: EquipmentService,
        private sensorService: SensorService,
        private confirmation: ConfirmationService,
        private messages: MessageService
    ) {
        this.statusForm = fb.group({
            state: [null, Validators.required],
            reason: ['', Validators.maxLength(255)]
        });
        this.locationForm = fb.group({
            site: ['', Validators.maxLength(100)],
            workshop: ['', Validators.maxLength(100)],
            line: ['', Validators.maxLength(100)],
            zone: ['', Validators.maxLength(100)]
        });
        this.sensorForm = fb.group({
            code: ['', [Validators.required, Validators.maxLength(50)]],
            sensorType: ['', [Validators.required, Validators.maxLength(100)]],
            samplingRateHz: [null, Validators.min(0.000001)],
            unit: ['', Validators.maxLength(30)],
            active: [true]
        });
    }

    get id(): string { return this.equipment!.id; }
    statusError(p: string) { return fieldError(this.statusForm, p); }
    locationError(p: string) { return fieldError(this.locationForm, p); }
    sensorError(p: string) { return fieldError(this.sensorForm, p); }

    ngOnInit(): void {
        const id = this.route.snapshot.paramMap.get('id')!;
        this.equipmentService.getById(id).subscribe({
            next: eq => {
                this.equipment = eq;
                this.sensors = eq.sensors ?? [];
                this.loading = false;
            },
            error: () => this.router.navigate(['/equipments'])
        });
    }

    // ---------- statut ----------
    openStatus(): void {
        this.statusForm.reset({state: this.equipment?.machineStatus?.state ?? null, reason: this.equipment?.machineStatus?.reason ?? ''});
        this.statusDialog = true;
    }

    saveStatus(): void {
        if (this.statusForm.invalid) { this.statusForm.markAllAsTouched(); return; }
        const v = this.statusForm.value;
        this.saving = true;
        this.equipmentService.updateStatus(this.id, {state: v.state, reason: emptyToNull(v.reason)}).subscribe({
            next: status => {
                this.equipment!.machineStatus = status;
                this.saving = false;
                this.statusDialog = false;
                this.messages.add({severity: 'success', summary: 'Statut mis à jour'});
            },
            error: (e: HttpErrorResponse) => { this.saving = false; applyServerErrors(this.statusForm, e.error?.errors); }
        });
    }

    // ---------- localisation ----------
    openLocation(): void {
        const l = this.equipment?.location;
        this.locationForm.reset({site: l?.site ?? '', workshop: l?.workshop ?? '', line: l?.line ?? '', zone: l?.zone ?? ''});
        this.locationDialog = true;
    }

    saveLocation(): void {
        if (this.locationForm.invalid) { this.locationForm.markAllAsTouched(); return; }
        const v = this.locationForm.value;
        this.saving = true;
        this.equipmentService.updateLocation(this.id, {
            site: emptyToNull(v.site), workshop: emptyToNull(v.workshop), line: emptyToNull(v.line), zone: emptyToNull(v.zone)
        }).subscribe({
            next: loc => {
                this.equipment!.location = loc;
                this.saving = false;
                this.locationDialog = false;
                this.messages.add({severity: 'success', summary: 'Localisation mise à jour'});
            },
            error: (e: HttpErrorResponse) => { this.saving = false; applyServerErrors(this.locationForm, e.error?.errors); }
        });
    }

    // ---------- capteurs ----------
    openSensor(sensor?: Sensor): void {
        this.editingSensor = sensor ?? null;
        this.sensorForm.reset({
            code: sensor?.code ?? '', sensorType: sensor?.sensorType ?? '', samplingRateHz: sensor?.samplingRateHz ?? null,
            unit: sensor?.unit ?? '', active: sensor?.active ?? true
        });
        this.sensorDialog = true;
    }

    saveSensor(): void {
        if (this.sensorForm.invalid) { this.sensorForm.markAllAsTouched(); return; }
        const v = this.sensorForm.value;
        const request = {
            code: v.code.trim(), sensorType: v.sensorType.trim(),
            samplingRateHz: v.samplingRateHz, unit: emptyToNull(v.unit), active: v.active
        };
        this.saving = true;
        const call$ = this.editingSensor
            ? this.sensorService.update(this.id, this.editingSensor.id, request)
            : this.sensorService.create(this.id, request);
        call$.subscribe({
            next: saved => {
                this.sensors = this.editingSensor
                    ? this.sensors.map(s => (s.id === saved.id ? saved : s))
                    : [...this.sensors, saved];
                this.saving = false;
                this.sensorDialog = false;
                this.messages.add({severity: 'success', summary: this.editingSensor ? 'Capteur modifié' : 'Capteur ajouté', detail: saved.code});
            },
            error: (e: HttpErrorResponse) => { this.saving = false; applyServerErrors(this.sensorForm, e.error?.errors); }
        });
    }

    toggleSensor(sensor: Sensor): void {
        const call$ = sensor.active
            ? this.sensorService.deactivate(this.id, sensor.id)
            : this.sensorService.activate(this.id, sensor.id);
        call$.subscribe(updated => {
            this.replaceSensor(updated);
            this.messages.add({severity: 'success', summary: updated.active ? 'Capteur activé' : 'Capteur désactivé', detail: updated.code});
        });
    }

    confirmCalibrate(sensor: Sensor): void {
        this.confirmation.confirm({
            header: 'Calibrer le capteur',
            message: `Enregistrer une calibration pour « ${sensor.code} » ?`,
            icon: 'pi pi-question-circle',
            acceptLabel: 'Calibrer',
            rejectLabel: 'Annuler',
            accept: () => this.sensorService.calibrate(this.id, sensor.id).subscribe(updated => {
                this.replaceSensor(updated);
                this.messages.add({severity: 'success', summary: 'Capteur calibré', detail: updated.code});
            })
        });
    }

    confirmDeleteSensor(sensor: Sensor): void {
        this.confirmation.confirm({
            header: 'Supprimer le capteur',
            message: `Supprimer le capteur « ${sensor.code} » ?`,
            icon: 'pi pi-exclamation-triangle',
            acceptLabel: 'Supprimer',
            rejectLabel: 'Annuler',
            acceptButtonStyleClass: 'p-button-danger',
            accept: () => this.sensorService.delete(this.id, sensor.id).subscribe(() => {
                this.sensors = this.sensors.filter(s => s.id !== sensor.id);
                this.messages.add({severity: 'success', summary: 'Capteur supprimé', detail: sensor.code});
            })
        });
    }

    // ---------- équipement ----------
    confirmDeleteEquipment(): void {
        this.confirmation.confirm({
            header: 'Supprimer l\'équipement',
            message: `Supprimer « ${this.equipment!.name} » (${this.equipment!.code}) ? Cette action est définitive.`,
            icon: 'pi pi-exclamation-triangle',
            acceptLabel: 'Supprimer',
            rejectLabel: 'Annuler',
            acceptButtonStyleClass: 'p-button-danger',
            accept: () => this.equipmentService.delete(this.id).subscribe(() => {
                this.messages.add({severity: 'success', summary: 'Équipement supprimé', detail: this.equipment!.code});
                this.router.navigate(['/equipments']);
            })
        });
    }

    private replaceSensor(updated: Sensor): void {
        this.sensors = this.sensors.map(s => (s.id === updated.id ? updated : s));
    }
}
