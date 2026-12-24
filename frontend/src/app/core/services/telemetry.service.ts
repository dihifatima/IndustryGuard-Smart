import {Injectable} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';
import {map} from 'rxjs/operators';
import {environment} from '../../../environments/environment';
import {normalizePage, Page} from '../models/page.model';
import {
    BatchFilter,
    HistoryBucket,
    HistoryPoint,
    ImportResponse,
    Measurement,
    MeasurementFilter,
    Signal,
    TelemetryBatch
} from '../models/telemetry.model';

@Injectable({providedIn: 'root'})
export class TelemetryService {
    private readonly baseUrl = `${environment.telemetryApiUrl}/telemetry`;

    constructor(private http: HttpClient) {}

    /** POST /api/telemetry/import (multipart : file, equipmentId) : ADMIN, MANAGER */
    importCsv(equipmentId: string, file: File): Observable<ImportResponse> {
        const body = new FormData();
        body.append('file', file);
        body.append('equipmentId', equipmentId);
        return this.http.post<ImportResponse>(`${this.baseUrl}/import`, body);
    }

    /** GET /api/telemetry/batches/{batchId} */
    getBatch(batchId: string): Observable<TelemetryBatch> {
        return this.http.get<TelemetryBatch>(`${this.baseUrl}/batches/${batchId}`);
    }

    search(filter: MeasurementFilter): Observable<Page<Measurement>> {
        let params = new HttpParams().set('page', filter.page).set('size', filter.size);
        if (filter.equipmentId) params = params.set('equipmentId', filter.equipmentId);
        if (filter.signalId) params = params.set('signalId', filter.signalId);
        if (filter.batchId) params = params.set('batchId', filter.batchId);
        if (filter.from) params = params.set('from', filter.from.toISOString());
        if (filter.to) params = params.set('to', filter.to.toISOString());
        return this.http.get<unknown>(this.baseUrl, {params}).pipe(map(r => normalizePage<Measurement>(r)));
    }

    signals(equipmentId: string): Observable<Signal[]> {
        const params = new HttpParams().set('equipmentId', equipmentId);
        return this.http.get<Signal[]>(`${this.baseUrl}/signals`, {params});
    }

    history(signalId: string, from: Date, to: Date, bucket?: HistoryBucket | null): Observable<HistoryPoint[]> {
        let params = new HttpParams()
            .set('signalId', signalId)
            .set('from', from.toISOString())
            .set('to', to.toISOString());
        if (bucket) params = params.set('bucket', bucket);
        return this.http.get<HistoryPoint[]>(`${this.baseUrl}/history`, {params});
    }

    /** GET /api/telemetry/batches : ADMIN, MANAGER */
    batches(filter: BatchFilter): Observable<Page<TelemetryBatch>> {
        let params = new HttpParams().set('page', filter.page).set('size', filter.size);
        if (filter.status) params = params.set('status', filter.status);
        if (filter.equipmentId) params = params.set('equipmentId', filter.equipmentId);
        return this.http.get<unknown>(`${this.baseUrl}/batches`, {params})
            .pipe(map(r => normalizePage<TelemetryBatch>(r)));
    }

    /** DELETE /api/telemetry/batches/{id} : ADMIN (202, suppression asynchrone) */
    deleteBatch(id: string): Observable<void> {
        return this.http.delete<void>(`${this.baseUrl}/batches/${id}`);
    }
}
