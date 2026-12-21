import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {RouterModule} from '@angular/router';
import {RippleModule} from 'primeng/ripple';
import {ToastModule} from 'primeng/toast';
import {ConfirmDialogModule} from 'primeng/confirmdialog';
import {AppLayoutComponent} from './app.layout.component';
import {AppTopBarComponent} from './app.topbar.component';
import {AppMenuComponent} from './app.menu.component';
import {AppMenuitemComponent} from './app.menuitem.component';

@NgModule({
    declarations: [AppLayoutComponent, AppTopBarComponent, AppMenuComponent, AppMenuitemComponent],
    imports: [CommonModule, RouterModule, RippleModule, ToastModule, ConfirmDialogModule],
    exports: [AppLayoutComponent]
})
export class AppLayoutModule {}
