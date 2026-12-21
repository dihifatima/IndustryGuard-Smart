import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {RouterModule} from '@angular/router';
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
import {InterventionService} from '../../../core/services/intervention.service';
import {UserService} from '../../../core/services/user.service';
import {
    Intervention,
    INTERVENTION_PRIORITY_OPTIONS,
    INTERVENTION_STATUS_OPTIONS,
    interventionStatusLabel,
    interventionStatusSeverity,
    priorityLabel,
    prioritySeverity
} from '../../../core/models/intervention.model';
import {Technician} from '../../../core/models/user.model';
import {HasRoleDirective} from '../../../core/auth/has-role.directive';
import {WRITE_ROLES} from '../../../core/auth/permissions';

interface LazyEvent {
    first?: number;
    rows?: number;
    sortField?: string | string[] | null;
    sortOrder?: number | null;
}

@Component({
    selector: 'app-intervention-list',
    standalone: true,
    imports: [
        CommonModule, ReactiveFormsModule, RouterModule, TableModule, ButtonModule,
        InputTextModule, InputTextareaModule, DropdownModule, TagModule,
        DialogModule, RippleModule, TooltipModule, HasRoleDirective
    ],
    templateUrl: './intervention-list.component.html',
    styleUrls: ['./intervention-list.component.scss']
})
export class InterventionListComponent implements OnInit, OnDestroy {
    readonly writeRoles = WRITE_ROLES;
    readonly statusOptions = INTERVENTION_STATUS_OPTIONS;
    readonly priorityOptions = INTERVENTION_PRIORITY_OPTIONS;
    readonly interventionStatusLabel = interventionStatusLabel;
    readonly interventionStatusSeverity = interventionStatusSeverity;
    readonly priorityLabel = priorityLabel;
    readonly prioritySeverity = prioritySeverity;

    items: Intervention[] = [];
    technicians: Technician[] = [];
    total = 0;
    loading = false;
    first = 0;
    rows = 10;
    sortField = 'createdAt';
    sortOrder = -1;

    filters: FormGroup;
    assignForm: FormGroup;
    completeForm: FormGroup;

    assignDialogVisible = false;
    completeDialogVisible = false;
    selectedIntervention: Intervention | null = null;
    submitting = false;

    private reload$ = new Subject<void>();
    private sub = new Subscription();

    constructor(
        fb: FormBuilder,
        private service: InterventionService,
        private userService: UserService,
        private messages: MessageService
    ) {
        this.filters = fb.group({q: [''], status: [null], priority: [null]});
        this.assignForm = fb.group({assignedTechnicianId: [null, Validators.required]});
        this.completeForm = fb.group({completionReport: ['', Validators.required]});
    }

    ngOnInit(): void {
        this.sub.add(
            this.reload$.pipe(
                tap(() => (this.loading = true)),
                switchMap(() => {
                    const f = this.filters.value;
                    return this.service.search({
                        q: f.q,
                        status: f.status,
                        priority: f.priority,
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

    resetFilters(): void {
        this.filters.reset({q: '', status: null, priority: null});
    }

    openAssignDialog(item: Intervention): void {
        this.selectedIntervention = item;
        this.assignForm.reset({assignedTechnicianId: item.assignedTechnicianId ?? null});
        this.assignDialogVisible = true;
        this.userService.technicians().pipe(catchError(() => EMPTY)).subscribe(list => (this.technicians = list));
    }

    submitAssign(): void {
        if (!this.selectedIntervention || this.assignForm.invalid) return;
        const techId = this.assignForm.value.assignedTechnicianId;
        const tech = this.technicians.find(t => t.id === techId);
        this.submitting = true;
        this.service.assign(this.selectedIntervention.id, {
            assignedTechnicianId: techId,
            assignedTechnicianName: tech?.fullName
        }).subscribe({
            next: () => {
                this.submitting = false;
                this.assignDialogVisible = false;
                this.messages.add({severity: 'success', summary: 'Technicien assigné'});
                this.reload$.next();
            },
            error: () => {
                this.submitting = false;
            }
        });
    }

    startIntervention(item: Intervention): void {
        this.service.start(item.id).subscribe(() => {
            this.messages.add({severity: 'info', summary: 'Intervention démarrée'});
            this.reload$.next();
        });
    }

    openCompleteDialog(item: Intervention): void {
        this.selectedIntervention = item;
        this.completeForm.reset({completionReport: ''});
        this.completeDialogVisible = true;
    }

    submitComplete(): void {
        if (!this.selectedIntervention || this.completeForm.invalid) {
            this.completeForm.markAllAsTouched();
            return;
        }
        this.submitting = true;
        this.service.complete(this.selectedIntervention.id, this.completeForm.value.completionReport).subscribe({
            next: () => {
                this.submitting = false;
                this.completeDialogVisible = false;
                this.messages.add({severity: 'success', summary: 'Intervention terminée'});
                this.reload$.next();
            },
            error: () => {
                this.submitting = false;
            }
        });
    }

    cancelIntervention(item: Intervention): void {
        this.service.cancel(item.id).subscribe(() => {
            this.messages.add({severity: 'warn', summary: 'Intervention annulée'});
            this.reload$.next();
        });
    }
}
