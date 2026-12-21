import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from '../../../environments/environment';
import {Sensor, SensorRequest} from '../models/sensor.model';

@Injectable({providedIn: 'root'})
export class SensorService {
    constructor(private http: HttpClient) {}

    private url(equipmentId: string, sensorId?: string, action?: string): string {
        let u = `${environment.equipmentApiUrl}/equipment/${equipmentId}/sensors`;
        if (sensorId) u += `/${sensorId}`;
        if (action) u += `/${action}`;
        return u;
    }

    list(equipmentId: string): Observable<Sensor[]> {
        return this.http.get<Sensor[]>(this.url(equipmentId));
    }

    get(equipmentId: string, sensorId: string): Observable<Sensor> {
        return this.http.get<Sensor>(this.url(equipmentId, sensorId));
    }

    create(equipmentId: string, request: SensorRequest): Observable<Sensor> {
        return this.http.post<Sensor>(this.url(equipmentId), request);
    }

    update(equipmentId: string, sensorId: string, request: SensorRequest): Observable<Sensor> {
        return this.http.put<Sensor>(this.url(equipmentId, sensorId), request);
    }

    delete(equipmentId: string, sensorId: string): Observable<void> {
        return this.http.delete<void>(this.url(equipmentId, sensorId));
    }

    activate(equipmentId: string, sensorId: string): Observable<Sensor> {
        return this.http.post<Sensor>(this.url(equipmentId, sensorId, 'activate'), {});
    }

    deactivate(equipmentId: string, sensorId: string): Observable<Sensor> {
        return this.http.post<Sensor>(this.url(equipmentId, sensorId, 'deactivate'), {});
    }

    calibrate(equipmentId: string, sensorId: string): Observable<Sensor> {
        return this.http.post<Sensor>(this.url(equipmentId, sensorId, 'calibrate'), {});
    }
}
