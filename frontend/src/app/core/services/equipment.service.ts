import {Injectable} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';
import {map} from 'rxjs/operators';
import {environment} from '../../../environments/environment';
import {Equipment, EquipmentFilter, EquipmentLocation, EquipmentRequest, EquipmentSummary, MachineStatus} from '../models/equipment.model';
import {normalizePage, Page} from '../models/page.model';

@Injectable({providedIn: 'root'})
export class EquipmentService {
    private readonly baseUrl = `${environment.equipmentApiUrl}/equipment`;

    constructor(private http: HttpClient) {}

    /** GET /api/equipment?q=&type=&state=&site=&page=&size=&sort= */
    search(filter: EquipmentFilter): Observable<Page<EquipmentSummary>> {
        let params = new HttpParams().set('page', filter.page).set('size', filter.size);
        if (filter.q?.trim()) params = params.set('q', filter.q.trim());
        if (filter.type?.trim()) params = params.set('type', filter.type.trim());
        if (filter.site?.trim()) params = params.set('site', filter.site.trim());
        if (filter.state) params = params.set('state', filter.state);
        if (filter.sort) params = params.set('sort', filter.sort);
        return this.http.get<unknown>(this.baseUrl, {params}).pipe(map(r => normalizePage<EquipmentSummary>(r)));
    }

    getById(id: string): Observable<Equipment> {
        return this.http.get<Equipment>(`${this.baseUrl}/${id}`);
    }

    create(request: EquipmentRequest): Observable<Equipment> {
        return this.http.post<Equipment>(this.baseUrl, request);
    }

    update(id: string, request: EquipmentRequest): Observable<Equipment> {
        return this.http.put<Equipment>(`${this.baseUrl}/${id}`, request);
    }

    delete(id: string): Observable<void> {
        return this.http.delete<void>(`${this.baseUrl}/${id}`);
    }

    getStatus(id: string): Observable<MachineStatus> {
        return this.http.get<MachineStatus>(`${this.baseUrl}/${id}/status`);
    }

    updateStatus(id: string, status: {state: string; reason?: string | null}): Observable<MachineStatus> {
        return this.http.put<MachineStatus>(`${this.baseUrl}/${id}/status`, status);
    }

    getLocation(id: string): Observable<EquipmentLocation> {
        return this.http.get<EquipmentLocation>(`${this.baseUrl}/${id}/location`);
    }

    updateLocation(id: string, location: Partial<EquipmentLocation>): Observable<EquipmentLocation> {
        return this.http.put<EquipmentLocation>(`${this.baseUrl}/${id}/location`, location);
    }
}
