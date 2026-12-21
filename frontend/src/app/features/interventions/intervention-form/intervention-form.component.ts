import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, Router, RouterModule} from '@angular/router';
import {MessageService} from 'primeng/api';
import {ButtonModule} from 'primeng/button';
import {InputTextModule} from 'primeng/inputtext';
import {InputTextareaModule} from 'primeng/inputtextarea';
import {DropdownModule} from 'primeng/dropdown';
import {CalendarModule} from 'primeng/calendar';
import {EMPTY} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {InterventionService} from '../../../core/services/intervention.service';
import {EquipmentService} from '../../../core/services/equipment.service';
import {UserService} from '../../../core/services/user.service';
import {INTERVENTION_PRIORITY_OPTIONS} from '../../../core/models/intervention.model';
import {EquipmentSummary} from '../../../core/models/equipment.model';
import {Technician} from '../../../core/models/user.model';

@Component({
    selector: 'app-intervention-form',
    standalone: true,
    imports: [
        CommonModule, ReactiveFormsModule, RouterModule, ButtonModule,
        InputTextModule, InputTextareaModule, DropdownModule, CalendarModule
    ],
    templateUrl: './intervention-form.component.html',
    styleUrls: ['./intervention-form.component.scss']
})
export class InterventionFormComponent implements OnInit {
    readonly priorityOptions = INTERVENTION_PRIORITY_OPTIONS;

    form: FormGroup;
    equipments: EquipmentSummary[] = [];
    technicians: Technician[] = [];
    submitting = false;
    private anomalyId?: string;
    private alertId?: string;

    constructor(
        fb: FormBuilder,
        private route: ActivatedRoute,
        private router: Router,
        private service: InterventionService,
        private equipmentService: EquipmentService,
        private userService: UserService,
        private messages: MessageService
    ) {
        this.form = fb.group({
            equipmentId: [null, Validators.required],
            title: ['', Validators.required],
            description: [''],
            priority: ['MEDIUM', Validators.required],
            assignedTechnicianId: [null],
            scheduledAt: [null]
        });
    }

    ngOnInit(): void {
        const qp = this.route.snapshot.queryParamMap;
        this.anomalyId = qp.get('anomalyId') ?? undefined;
        this.alertId = qp.get('alertId') ?? undefined;
        const equipId = qp.get('equipmentId');
        if (equipId) {
            this.form.patchValue({equipmentId: equipId});
        }

        this.equipmentService.search({page: 0, size: 100}).pipe(catchError(() => EMPTY)).subscribe(p => (this.equipments = p.content));
        this.userService.technicians().pipe(catchError(() => EMPTY)).subscribe(list => (this.technicians = list));
    }

    submit(): void {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            return;
        }
        const v = this.form.value;
        const equip = this.equipments.find(e => e.id === v.equipmentId);
        const tech = this.technicians.find(t => t.id === v.assignedTechnicianId);

        this.submitting = true;
        this.service.create({
            anomalyId: this.anomalyId,
            alertId: this.alertId,
            equipmentId: v.equipmentId,
            equipmentName: equip?.name,
            title: v.title,
            description: v.description || undefined,
            priority: v.priority,
            assignedTechnicianId: v.assignedTechnicianId || undefined,
            assignedTechnicianName: tech?.fullName,
            scheduledAt: v.scheduledAt ? new Date(v.scheduledAt).toISOString() : undefined
        }).subscribe({
            next: () => {
                this.submitting = false;
                this.messages.add({severity: 'success', summary: 'Intervention planifiée'});
                this.router.navigate(['/interventions']);
            },
            error: () => {
                this.submitting = false;
            }
        });
    }
}
