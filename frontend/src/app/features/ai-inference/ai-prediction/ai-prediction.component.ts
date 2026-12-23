import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {ButtonModule} from 'primeng/button';
import {ChartModule} from 'primeng/chart';
import {DropdownModule} from 'primeng/dropdown';
import {InputTextareaModule} from 'primeng/inputtextarea';
import {RippleModule} from 'primeng/ripple';
import {TableModule} from 'primeng/table';
import {TagModule} from 'primeng/tag';
import {forkJoin} from 'rxjs';
import {finalize} from 'rxjs/operators';
import {AiDataset, AiInferenceService, AiModel, AiPrediction} from '../../../core/services/ai-inference.service';
import {HasRoleDirective} from '../../../core/auth/has-role.directive';
import {WRITE_ROLES} from '../../../core/auth/permissions';


@Component({
    selector: 'app-ai-prediction',
    standalone: true,
    imports: [CommonModule, FormsModule, ButtonModule, ChartModule, DropdownModule,
        InputTextareaModule, RippleModule, TableModule, TagModule, HasRoleDirective],
    templateUrl: './ai-prediction.component.html'
})
export class AiPredictionComponent {
    readonly writeRoles = WRITE_ROLES;
    readonly datasetOptions = [
        {label: 'FordA (moteur)', value: 'forda'},
        {label: 'CWRU, protocole P1', value: 'cwru_p1'},
        {label: 'CWRU, protocole P2', value: 'cwru_p2'}
    ];
    readonly modelOptions = [{label: 'TCN', value: 'tcn'}, {label: 'CNN 1D', value: 'cnn1d'}];
    readonly chartOptions = {

        maintainAspectRatio: false,
        plugins: {legend: {display: false}},
        elements: {point: {radius: 0}},
        scales: {x: {ticks: {maxTicksLimit: 10}}}
    };

    dataset: AiDataset = 'forda';
    model: AiModel = 'tcn';
    text = '';
    values: number[] = [];
    chart: any = null;
    results: AiPrediction[] = [];
    loading = false;

    constructor(private service: AiInferenceService) {}


    get length(): number {
        return this.dataset === 'forda' ? 500 : 1024;
    }

    get valid(): boolean {
        return this.values.length === this.length && this.values.every(Number.isFinite);
    }

    onText(text: string): void {
        this.text = text;
        this.values = text.split(/[\s,;]+/).filter(v => v !== '').map(Number);
        this.results = [];
        this.chart = this.values.length ? {
            labels: this.values.map((_, i) => i + 1),
            datasets: [{data: this.values, borderColor: '#3B82F6', borderWidth: 1}]
        } : null;

    }

    onFile(event: Event): void {
        const input = event.target as HTMLInputElement;
        input.files?.[0]?.text().then(t => this.onText(t.trim()));
        input.value = '';
    }

    loadExample(index: number): void {
        this.service.examples().subscribe(series => this.onText(series[index].join(', ')));
    }

    run(models: AiModel[]): void {
        this.loading = true;
        this.results = [];
        forkJoin(models.map(m => this.service.predict(this.dataset, m, this.values)))

            .pipe(finalize(() => (this.loading = false)))
            // les erreurs HTTP sont affichées par l'intercepteur global
            .subscribe({next: r => (this.results = r), error: () => {}});
    }
}
