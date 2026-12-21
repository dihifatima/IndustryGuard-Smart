import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, FormGroup, ReactiveFormsModule} from '@angular/forms';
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
import {AlertService} from '../../../core/services/alert.service';
import {
    Alert,
    ALERT_STATUS_OPTIONS,
    AlertAction,
    alertStatusLabel,
    alertStatusSeverity
} from '../../../core/models/alert.model';
import {SEVERITY_OPTIONS, severityLabel, severityTag} from '../../../core/models/anomaly.model';
import {HasRoleDirective} from '../../../core/auth/has-role.directive';
import {WRITE_ROLES} from '../../../core/auth/permissions';

interface LazyEvent {
    first?: number;
    rows?: number;
    sortField?: string | string[] | null;
    sortOrder?: number | null;
}

@Component({
    selector: 'app-alert-list',
    standalone: true,
    imports: [
        CommonModule, ReactiveFormsModule, RouterModule, TableModule, ButtonModule,
        InputTextModule, InputTextareaModule, DropdownModule, TagModule,
        DialogModule, RippleModule, TooltipModule, HasRoleDirective
    ],
    templateUrl: './alert-list.component.html',
    styleUrls: ['./alert-list.component.scss']
})
export class AlertListComponent implements OnInit, OnDestroy {
    readonly writeRoles = WRITE_ROLES;
    readonly statusOptions = ALERT_STATUS_OPTIONS;
    readonly severityOptions = SEVERITY_OPTIONS;
    readonly alertStatusLabel = alertStatusLabel;
    readonly alertStatusSeverity = alertStatusSeverity;
    readonly severityLabel = severityLabel;
    readonly severityTag = severityTag;

    items: Alert[] = [];
    total = 0;
    loading = false;
    first = 0;
    rows = 10;
    sortField = 'createdAt';
    sortOrder = -1;
    filters: FormGroup;

    detailDialogVisible = false;
    selectedAlert: Alert | null = null;
    reportSummary = '';
    actionForm: FormGroup;

    private reload$ = new Subject<void>();
    private sub = new Subscription();

    constructor(
        fb: FormBuilder,
        private service: AlertService,
        private messages: MessageService
    ) {
        this.filters = fb.group({q: [''], status: [null], severity: [null]});
        this.actionForm = fb.group({reportSummary: ['']});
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
                        severity: f.severity,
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
        this.filters.reset({q: '', status: null, severity: null});
    }

    openDetail(alert: Alert): void {
        this.selectedAlert = alert;
        this.actionForm.reset({reportSummary: alert.reportSummary ?? ''});
        this.detailDialogVisible = true;
    }

    runAction(alert: Alert, action: AlertAction): void {
        const summary = this.detailDialogVisible ? this.actionForm.value.reportSummary : undefined;
        this.service.processAction(alert.id, action, summary).subscribe(() => {
            this.messages.add({
                severity: 'success',
                summary: 'Alerte mise à jour',
                detail: `Action ${action} effectuée.`
            });
            this.detailDialogVisible = false;
            this.reload$.next();
        });
    }
}
