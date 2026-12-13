import {Component} from '@angular/core';

@Component({
    selector: 'app-menu',
    template: `
        <ul class="layout-menu">
            <li app-menuitem *ngFor="let item of model; let i = index" [item]="item" [index]="i" [root]="true"></li>
        </ul>`
})
export class AppMenuComponent {
    model = [{
        label: 'Menu',
        items: [
            {label: 'Tableau de bord', icon: 'pi pi-chart-bar', routerLink: ['/dashboard']},
            {label: 'Équipements', icon: 'pi pi-cog', routerLink: ['/equipments']},
            {label: 'Télémétrie', icon: 'pi pi-wave-pulse', routerLink: ['/telemetry']},
            {label: 'Anomalies', icon: 'pi pi-search', routerLink: ['/anomalies']},
            {label: 'Alertes', icon: 'pi pi-bell', routerLink: ['/alerts']},
            {label: 'Interventions', icon: 'pi pi-wrench', routerLink: ['/interventions']}
        ]
    }];
}
