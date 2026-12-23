import {NgModule} from '@angular/core';
import {RouterModule, Routes} from '@angular/router';
import {AppLayoutComponent} from './layout/app.layout.component';
import {NotfoundComponent} from './demo/components/notfound/notfound.component';
import {RoleGuard} from './core/auth/role.guard';

const routes: Routes = [
    {
        path: '',
        pathMatch: 'full',
        loadComponent: () => import('./features/home/home.component').then(m => m.HomeComponent)
    },
    {
        path: '',
        component: AppLayoutComponent,
        canActivate: [RoleGuard],
        children: [
            {
                path: 'dashboard',
                loadComponent: () => import('./features/dashboard/dashboard.component')
                    .then(m => m.DashboardComponent)
            },
            {
                path: 'profile',
                loadComponent: () => import('./features/profile/profile.component')
                    .then(m => m.ProfileComponent)
            },
            {
                path: 'help',
                loadComponent: () => import('./features/help/help.component')
                    .then(m => m.HelpComponent)
            },
            {
                path: 'equipments',
                loadChildren: () => import('./features/equipments/equipments.routes')
                    .then(m => m.EQUIPMENT_ROUTES)
            },
            {
                path: 'ai',
                loadChildren: () => import('./features/ai-inference/ai-inference.routes')
                    .then(m => m.AI_ROUTES)
            },
            {
                path: 'telemetry',
                loadChildren: () => import('./features/telemetry/telemetry.routes')
                    .then(m => m.TELEMETRY_ROUTES)
            },
            {
                path: 'users',
                loadChildren: () => import('./features/users/users.routes')
                    .then(m => m.USER_ROUTES)
            },
            {
                path: 'anomalies',
                loadChildren: () => import('./features/anomalies/anomalies.routes')
                    .then(m => m.ANOMALY_ROUTES)
            },
            {
                path: 'alerts',
                loadChildren: () => import('./features/alerts/alerts.routes')
                    .then(m => m.ALERT_ROUTES)
            },
            {
                path: 'interventions',
                loadChildren: () => import('./features/interventions/interventions.routes')
                    .then(m => m.INTERVENTION_ROUTES)
            }
        ]
    },
    {path: 'denied', loadChildren: () => import('./demo/components/auth/access/access.module').then(m => m.AccessModule)},
    {path: '**', component: NotfoundComponent}
];

@NgModule({
    imports: [RouterModule.forRoot(routes)],
    exports: [RouterModule]
})
export class AppRoutingModule {}
