import {Injectable} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';
import {map} from 'rxjs/operators';
import {environment} from '../../../environments/environment';
import {
    AnalyzeAnomalyRequest,
    Anomaly,
    AnomalyFilter,
    AnomalyStats,
    QualifyAnomalyRequest
} from '../models/anomaly.model';
import {normalizePage, Page} from '../models/page.model';

@Injectable({providedIn: 'root'})
export class AnomalyService {
    private readonly baseUrl = `${environment.anomalyApiUrl}/anomalies`;

    constructor(private http: HttpClient) {}

    search(filter: AnomalyFilter): Observable<Page<Anomaly>> {
        let params = new HttpParams().set('page', filter.page).set('size', filter.size);
        if (filter.q?.trim()) params = params.set('q', filter.q.trim());
        if (filter.anomaly != null) params = params.set('anomaly', filter.anomaly);
        if (filter.sensorId) params = params.set('sensorId', filter.sensorId);
        if (filter.severity) params = params.set('severity', filter.severity);
        if (filter.qualification) params = params.set('qualification', filter.qualification);
        if (filter.equipmentId) params = params.set('equipmentId', filter.equipmentId);
        if (filter.sort) params = params.set('sort', filter.sort);
        return this.http.get<unknown>(this.baseUrl, {params}).pipe(map(r => normalizePage<Anomaly>(r)));
    }

    getById(id: string): Observable<Anomaly> {
        return this.http.get<Anomaly>(`${this.baseUrl}/${id}`);
    }

    getStats(): Observable<AnomalyStats> {
        return this.http.get<AnomalyStats>(`${this.baseUrl}/stats`);
    }

    analyze(request: AnalyzeAnomalyRequest): Observable<Anomaly> {
        return this.http.post<Anomaly>(`${this.baseUrl}/analyze`, request);
    }

    qualify(id: string, request: QualifyAnomalyRequest): Observable<Anomaly> {
        return this.http.patch<Anomaly>(`${this.baseUrl}/${id}/qualification`, request);
    }
}
