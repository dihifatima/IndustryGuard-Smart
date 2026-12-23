import {Component} from '@angular/core';
import {LayoutService} from './service/app.layout.service';

@Component({
    selector: 'app-topbar',
    template: `
        <div class="layout-topbar">
            <a class="layout-topbar-logo" routerLink="/">
                <img src="assets/layout/images/industryguard-logo-v2.svg" alt="IndustryGuard Smart">
            </a>
            <button type="button" class="p-link layout-menu-button layout-topbar-button" (click)="layoutService.onMenuToggle()">
                <i class="pi pi-bars"></i>
            </button>
        </div>`
})
export class AppTopBarComponent {
    constructor(public layoutService: LayoutService) {}
}
