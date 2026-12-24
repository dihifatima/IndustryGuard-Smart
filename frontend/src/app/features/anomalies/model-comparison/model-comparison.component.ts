import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, RouterModule} from '@angular/router';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {MessageService} from 'primeng/api';
import {DropdownModule} from 'primeng/dropdown';
import {InputTextareaModule} from 'primeng/inputtextarea';
import {ButtonModule} from 'primeng/button';
import {TagModule} from 'primeng/tag';
import {ProgressBarModule} from 'primeng/progressbar';
import {AnomalyService} from '../../../core/services/anomaly.service';
import {
    Anomaly,
    QUALIFICATION_OPTIONS,
    qualificationLabel,
    qualificationSeverity,
    severityLabel,
    severityTag
} from '../../../core/models/anomaly.model';
import {HasRoleDirective} from '../../../core/auth/has-role.directive';
import {WRITE_ROLES} from '../../../core/auth/permissions';

@Component({
    selector: 'app-model-comparison',
    standalone: true,
    imports: [CommonModule, RouterModule, ButtonModule, TagModule, ProgressBarModule, HasRoleDirective,
        ReactiveFormsModule, DropdownModule, InputTextareaModule],
    templateUrl: './model-comparison.component.html',
    styleUrls: ['./model-comparison.component.scss']
})
export class ModelComparisonComponent implements OnInit {
    readonly writeRoles = WRITE_ROLES;
    readonly severityLabel = severityLabel;
    readonly severityTag = severityTag;
    readonly qualificationLabel = qualificationLabel;
    readonly qualificationSeverity = qualificationSeverity;

    anomaly: Anomaly | null = null;
    loading = true;
    saving = false;
    readonly qualificationOptions = QUALIFICATION_OPTIONS;
    readonly form: FormGroup;

    constructor(
        private route: ActivatedRoute,
        private service: AnomalyService,
        private messages: MessageService,
        fb: FormBuilder
    ) {
        this.form = fb.group({qualification: ['PENDING', Validators.required], comment: ['']});
    }

    save(): void {
        if (!this.anomaly || this.form.invalid) return;
        this.saving = true;
        this.service.qualify(this.anomaly.id, this.form.value).subscribe({
            next: updated => {
                this.anomaly = updated;
                this.saving = false;
                this.messages.add({severity: 'success', summary: 'Qualification enregistrée'});
            },
            error: () => (this.saving = false)
        });
    }

    ngOnInit(): void {
        const id = this.route.snapshot.paramMap.get('id');
        if (id) {
            this.service.getById(id).subscribe({
                next: data => {
                    this.anomaly = data;
                    this.form.reset({qualification: data.qualification, comment: data.qualificationComment ?? ''});
                    this.loading = false;
                },
                error: () => {
                    this.loading = false;
                }
            });
        }
    }
}
