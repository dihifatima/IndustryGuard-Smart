import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, Router, RouterModule} from '@angular/router';
import {HttpErrorResponse} from '@angular/common/http';
import {MessageService} from 'primeng/api';
import {ButtonModule} from 'primeng/button';
import {InputTextModule} from 'primeng/inputtext';
import {InputNumberModule} from 'primeng/inputnumber';
import {InputSwitchModule} from 'primeng/inputswitch';
import {DropdownModule} from 'primeng/dropdown';
import {RippleModule} from 'primeng/ripple';
import {EquipmentService} from '../../../core/services/equipment.service';
import {EquipmentRequest, MACHINE_STATE_OPTIONS} from '../../../core/models/equipment.model';
import {applyServerErrors, emptyToNull, fieldError} from '../../../core/forms/form-errors';

@Component({
    selector: 'app-equipment-form',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterModule, ButtonModule, InputTextModule,
        InputNumberModule, InputSwitchModule, DropdownModule, RippleModule],
    templateUrl: './equipment-form.component.html',
    styleUrls: ['./equipment-form.component.scss']
})
export class EquipmentFormComponent implements OnInit {
    readonly stateOptions = MACHINE_STATE_OPTIONS;

    id: string | null = null;
    loading = false;
    saving = false;
    form: FormGroup;

    constructor(
        private fb: FormBuilder,
        private route: ActivatedRoute,
        private router: Router,
        private service: EquipmentService,
        private messages: MessageService
    ) {
        // Mêmes contraintes que EquipmentRequest côté Spring
        this.form = this.fb.group({
            code: ['', [Validators.required, Validators.maxLength(50)]],
            name: ['', [Validators.required, Validators.maxLength(150)]],
            type: ['', [Validators.maxLength(100)]],
            serialNumber: ['', [Validators.maxLength(100)]],
            location: this.fb.group({
                site: ['', [Validators.maxLength(100)]],
                workshop: ['', [Validators.maxLength(100)]],
                line: ['', [Validators.maxLength(100)]],
                zone: ['', [Validators.maxLength(100)]]
            }),
            machineStatus: this.fb.group({
                state: [null],
                reason: ['', [Validators.maxLength(255)]]
            }),
            sensors: this.fb.array([]),
            characteristics: this.fb.array([])
        });
    }

    get isEdit(): boolean { return this.id !== null; }
    get sensors(): FormArray { return this.form.get('sensors') as FormArray; }
    get characteristics(): FormArray { return this.form.get('characteristics') as FormArray; }
    error(path: string): string | null { return fieldError(this.form, path); }

    ngOnInit(): void {
        this.id = this.route.snapshot.paramMap.get('id');
        if (!this.id) return;

        this.loading = true;
        this.service.getById(this.id).subscribe({
            next: eq => {
                this.form.patchValue({
                    code: eq.code, name: eq.name, type: eq.type ?? '', serialNumber: eq.serialNumber ?? '',
                    location: {
                        site: eq.location?.site ?? '', workshop: eq.location?.workshop ?? '',
                        line: eq.location?.line ?? '', zone: eq.location?.zone ?? ''
                    }
                });
                eq.characteristics.forEach(c => this.addCharacteristic(c));
                this.loading = false;
            },
            error: () => this.router.navigate(['/equipments'])
        });
    }

    addCharacteristic(c?: {name: string; value: string | null; unit: string | null}): void {
        this.characteristics.push(this.fb.group({
            name: [c?.name ?? '', [Validators.required, Validators.maxLength(100)]],
            value: [c?.value ?? '', [Validators.maxLength(255)]],
            unit: [c?.unit ?? '', [Validators.maxLength(30)]]
        }));
    }

    addSensor(): void {
        this.sensors.push(this.fb.group({
            code: ['', [Validators.required, Validators.maxLength(50)]],
            sensorType: ['', [Validators.required, Validators.maxLength(100)]],
            samplingRateHz: [null, [Validators.min(0.000001)]],
            unit: ['', [Validators.maxLength(30)]],
            active: [true]
        }));
    }

    save(): void {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            return;
        }
        const v = this.form.getRawValue();
        const codes: string[] = v.sensors.map((s: any) => s.code.trim().toLowerCase());
        const duplicate = codes.findIndex((c, i) => codes.indexOf(c) !== i);
        if (!this.isEdit && duplicate >= 0) {
            const control = this.sensors.at(duplicate).get('code')!;
            control.setErrors({server: 'Ce code capteur est déjà utilisé ci-dessus'});
            control.markAsTouched();
            return;
        }
        const request: EquipmentRequest = {
            code: v.code.trim(),
            name: v.name.trim(),
            type: emptyToNull(v.type),
            serialNumber: emptyToNull(v.serialNumber),
            location: {
                site: emptyToNull(v.location.site), workshop: emptyToNull(v.location.workshop),
                line: emptyToNull(v.location.line), zone: emptyToNull(v.location.zone)
            },
            characteristics: v.characteristics.map((c: any) => ({
                name: c.name.trim(), value: emptyToNull(c.value), unit: emptyToNull(c.unit)
            }))
        };
        if (!this.isEdit) {
            request.sensors = v.sensors.map((s: any) => ({
                code: s.code.trim(), sensorType: s.sensorType.trim(),
                samplingRateHz: s.samplingRateHz, unit: emptyToNull(s.unit), active: s.active
            }));
            if (v.machineStatus.state) {
                request.machineStatus = {state: v.machineStatus.state, reason: emptyToNull(v.machineStatus.reason)};
            }
        }

        this.saving = true;
        const call$ = this.isEdit ? this.service.update(this.id!, request) : this.service.create(request);
        call$.subscribe({
            next: eq => {
                this.saving = false;
                this.messages.add({
                    severity: 'success',
                    summary: this.isEdit ? 'Équipement modifié' : 'Équipement créé',
                    detail: eq.code
                });
                this.router.navigate(['/equipments', eq.id]);
            },
            error: (err: HttpErrorResponse) => {
                this.saving = false;
                applyServerErrors(this.form, err.error?.errors);
            }
        });
    }
}
