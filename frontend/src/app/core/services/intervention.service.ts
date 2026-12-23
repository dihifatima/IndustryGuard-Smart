import {Injectable} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';
import {map} from 'rxjs/operators';
import {environment} from '../../../environments/environment';
import {
    AssignInterventionRequest,
    CreateInterventionRequest,
    Intervention,
    InterventionFilter
} from '../models/intervention.model';
import {normalizePage, Page} from '../models/page.model';

@Injectable({providedIn: 'root'})
export class InterventionService {
    private readonly baseUrl = `${environment.anomalyApiUrl}/interventions`;

    constructor(private http: HttpClient) {}

    search(filter: InterventionFilter): Observable<Page<Intervention>> {
        let params = new HttpParams().set('page', filter.page).set('size', filter.size);
        if (filter.q?.trim()) params = params.set('q', filter.q.trim());
        if (filter.status) params = params.set('status', filter.status);
        if (filter.priority) params = params.set('priority', filter.priority);
        if (filter.sort) params = params.set('sort', filter.sort);
        return this.http.get<unknown>(this.baseUrl, {params}).pipe(map(r => normalizePage<Intervention>(r)));
    }

    getById(id: string): Observable<Intervention> {
        return this.http.get<Intervention>(`${this.baseUrl}/${id}`);
    }

    create(request: CreateInterventionRequest): Observable<Intervention> {
        return this.http.post<Intervention>(this.baseUrl, request);
    }

    assign(id: string, request: AssignInterventionRequest): Observable<Intervention> {
        return this.http.put<Intervention>(`${this.baseUrl}/${id}`, request);
    }

    start(id: string): Observable<Intervention> {
        return this.http.patch<Intervention>(`${this.baseUrl}/${id}/start`, {});
    }

    complete(id: string, completionReport: string): Observable<Intervention> {
        return this.http.patch<Intervention>(`${this.baseUrl}/${id}/complete`, {completionReport});
    }

    cancel(id: string): Observable<Intervention> {
        return this.http.patch<Intervention>(`${this.baseUrl}/${id}/cancel`, {});
    }
}
