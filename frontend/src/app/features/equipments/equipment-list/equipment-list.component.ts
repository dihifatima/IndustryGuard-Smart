import {Component, OnDestroy, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, FormGroup, ReactiveFormsModule} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {ConfirmationService, MessageService} from 'primeng/api';
import {TableModule} from 'primeng/table';
import {ButtonModule} from 'primeng/button';
import {InputTextModule} from 'primeng/inputtext';
import {DropdownModule} from 'primeng/dropdown';
import {TagModule} from 'primeng/tag';
import {RippleModule} from 'primeng/ripple';
import {EMPTY, Subject, Subscription} from 'rxjs';
import {catchError, debounceTime, switchMap, tap} from 'rxjs/operators';
import {EquipmentService} from '../../../core/services/equipment.service';
import {EquipmentSummary, MACHINE_STATE_OPTIONS, stateLabel, stateSeverity} from '../../../core/models/equipment.model';
import {HasRoleDirective} from '../../../core/auth/has-role.directive';
import {DELETE_ROLES, WRITE_ROLES} from '../../../core/auth/permissions';

interface LazyEvent {
    first?: number;
    rows?: number;
    sortField?: string | string[] | null;
    sortOrder?: number | null;
}

@Component({
    selector: 'app-equipment-list',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterModule, TableModule, ButtonModule,
        InputTextModule, DropdownModule, TagModule, RippleModule, HasRoleDirective],
    templateUrl: './equipment-list.component.html',
    styleUrls: ['./equipment-list.component.scss']
})
export class EquipmentListComponent implements OnInit, OnDestroy {
    readonly writeRoles = WRITE_ROLES;
    readonly deleteRoles = DELETE_ROLES;
    readonly stateOptions = MACHINE_STATE_OPTIONS;
    readonly stateLabel = stateLabel;
    readonly stateSeverity = stateSeverity;

    items: EquipmentSummary[] = [];
    total = 0;
    loading = false;
    first = 0;
    rows = 10;
    sortField = 'name';
    sortOrder = 1;
    filters: FormGroup;

    private reload$ = new Subject<void>();
    private sub = new Subscription();

    constructor(
        fb: FormBuilder,
        private service: EquipmentService,
        private confirmation: ConfirmationService,
        private messages: MessageService
    ) {
        this.filters = fb.group({q: [''], type: [''], site: [''], state: [null]});
    }

    ngOnInit(): void {
        // switchMap : une réponse tardive ne remplace jamais une requête plus récente
        this.sub.add(
            this.reload$.pipe(
                tap(() => (this.loading = true)),
                switchMap(() => {
                    const f = this.filters.value;
                    return this.service.search({
                        q: f.q, type: f.type, site: f.site, state: f.state,
                        page: Math.floor(this.first / this.rows),
                        size: this.rows,
                        sort: `${this.sortField},${this.sortOrder === 1 ? 'asc' : 'desc'}`
                    }).pipe(catchError(() => { this.loading = false; return EMPTY; }));
                })
            ).subscribe(page => {
                this.items = page.content;
                this.total = page.totalElements;
                this.loading = false;
            })
        );

        this.sub.add(
            this.filters.valueChanges.pipe(debounceTime(400)).subscribe(() => {
                this.first = 0;
                this.reload$.next();
            })
        );
    }

    ngOnDestroy(): void {
        this.sub.unsubscribe();
    }

    /** Déclenché par p-table (chargement initial, pagination, tri). */
    onLazyLoad(e: LazyEvent): void {
        this.first = e.first ?? 0;
        this.rows = e.rows ?? this.rows;
        if (typeof e.sortField === 'string') {
            this.sortField = e.sortField;
            this.sortOrder = e.sortOrder ?? 1;
        }
        this.reload$.next();
    }

    resetFilters(): void {
        this.filters.reset({q: '', type: '', site: '', state: null});
    }

    confirmDelete(item: EquipmentSummary): void {
        this.confirmation.confirm({
            header: 'Supprimer l\'équipement',
            message: `Supprimer « ${item.name} » (${item.code}) ? Cette action est définitive.`,
            icon: 'pi pi-exclamation-triangle',
            acceptLabel: 'Supprimer',
            rejectLabel: 'Annuler',
            acceptButtonStyleClass: 'p-button-danger',
            accept: () => this.delete(item)
        });
    }

    private delete(item: EquipmentSummary): void {
        this.service.delete(item.id).subscribe(() => {
            this.messages.add({severity: 'success', summary: 'Équipement supprimé', detail: item.code});
            this.reload$.next();
        });
    }
}
