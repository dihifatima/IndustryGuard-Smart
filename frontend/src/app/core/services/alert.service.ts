import {Injectable} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';
import {map} from 'rxjs/operators';
import {environment} from '../../../environments/environment';
import {Alert, AlertAction, AlertFilter} from '../models/alert.model';
import {normalizePage, Page} from '../models/page.model';

@Injectable({providedIn: 'root'})
export class AlertService {
    private readonly baseUrl = `${environment.anomalyApiUrl}/alerts`;

    constructor(private http: HttpClient) {}

    search(filter: AlertFilter): Observable<Page<Alert>> {
        let params = new HttpParams().set('page', filter.page).set('size', filter.size);
        if (filter.q?.trim()) params = params.set('q', filter.q.trim());
        if (filter.status) params = params.set('status', filter.status);
        if (filter.severity) params = params.set('severity', filter.severity);
        if (filter.sort) params = params.set('sort', filter.sort);
        return this.http.get<unknown>(this.baseUrl, {params}).pipe(map(r => normalizePage<Alert>(r)));
    }

    getById(id: string): Observable<Alert> {
        return this.http.get<Alert>(`${this.baseUrl}/${id}`);
    }

    processAction(id: string, action: AlertAction, reportSummary?: string): Observable<Alert> {
        const params = new HttpParams().set('action', action);
        return this.http.put<Alert>(`${this.baseUrl}/${id}`, {action, reportSummary}, {params});
    }
}
