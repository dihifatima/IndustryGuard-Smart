import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from '../../../environments/environment';

export type AiModel = 'tcn' | 'cnn1d';
export type AiDataset = 'forda' | 'cwru_p1' | 'cwru_p2';

export interface AiPrediction {
    model: AiModel;
    classe: number;
    label: string;
    score: number;
    probabilities: number[];
    latence_ms: number;
}


@Injectable({providedIn: 'root'})
export class AiInferenceService {
    constructor(private http: HttpClient) {}

    predict(dataset: AiDataset, model: AiModel, sequence: number[]): Observable<AiPrediction> {
        return this.http.post<AiPrediction>(`${environment.aiApiUrl}/predict`, {dataset, model, sequence});
    }

    examples(): Observable<number[][]> {
        return this.http.get<number[][]>('assets/ai/exemples-forda.json');
    }
}
