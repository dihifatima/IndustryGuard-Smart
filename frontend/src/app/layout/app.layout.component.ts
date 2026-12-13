import {Component} from '@angular/core';
import {LayoutService} from './service/app.layout.service';

@Component({selector: 'app-layout', templateUrl: './app.layout.component.html'})
export class AppLayoutComponent {
    constructor(public layoutService: LayoutService) {}

    get containerClass() {
        const desktop = window.innerWidth > 991;
        return {
            'layout-static': true,
            'layout-static-inactive': desktop && this.layoutService.menuHidden,
            'layout-mobile-active': !desktop && this.layoutService.menuHidden
        };
    }
}
