import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute, RouterModule} from '@angular/router';
import {ButtonModule} from 'primeng/button';
import {TagModule} from 'primeng/tag';
import {ProgressBarModule} from 'primeng/progressbar';
import {AnomalyService} from '../../../core/services/anomaly.service';
import {
    Anomaly,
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
    imports: [CommonModule, RouterModule, ButtonModule, TagModule, ProgressBarModule, HasRoleDirective],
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

    constructor(
        private route: ActivatedRoute,
        private service: AnomalyService
    ) {}

    ngOnInit(): void {
        const id = this.route.snapshot.paramMap.get('id');
        if (id) {
            this.service.getById(id).subscribe({
                next: data => {
                    this.anomaly = data;
                    this.loading = false;
                },
                error: () => {
                    this.loading = false;
                }
            });
        }
    }
}
