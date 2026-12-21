import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {TableModule} from 'primeng/table';
import {ButtonModule} from 'primeng/button';
import {InputTextModule} from 'primeng/inputtext';
import {RippleModule} from 'primeng/ripple';
import {UserService} from '../../../core/services/user.service';
import {Technician} from '../../../core/models/user.model';

/** Liste en lecture seule des techniciens actifs (GET /api/users/technicians : ADMIN, MAINTENANCE_MANAGER). */
@Component({
    selector: 'app-technician-list',
    standalone: true,
    imports: [CommonModule, TableModule, ButtonModule, InputTextModule, RippleModule],
    templateUrl: './technician-list.component.html'
})
export class TechnicianListComponent implements OnInit {
    technicians: Technician[] = [];
    loading = false;

    constructor(private service: UserService) {}

    ngOnInit(): void {
        this.load();
    }

    load(): void {
        this.loading = true;
        this.service.technicians().subscribe({
            next: list => { this.technicians = list; this.loading = false; },
            error: () => { this.loading = false; }
        });
    }
}
