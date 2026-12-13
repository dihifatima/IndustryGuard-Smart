import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {RouterModule} from '@angular/router';
import {RippleModule} from 'primeng/ripple';
import {AppLayoutComponent} from './app.layout.component';
import {AppTopBarComponent} from './app.topbar.component';
import {AppMenuComponent} from './app.menu.component';
import {AppMenuitemComponent} from './app.menuitem.component';

@NgModule({
    declarations: [AppLayoutComponent, AppTopBarComponent, AppMenuComponent, AppMenuitemComponent],
    imports: [CommonModule, RouterModule, RippleModule],
    exports: [AppLayoutComponent]
})
export class AppLayoutModule {}
