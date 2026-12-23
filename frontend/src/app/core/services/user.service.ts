import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from '../../../environments/environment';
import {AppRole} from '../auth/auth.service';
import {CreateUserRequest, Technician, UpdateUserRequest, User} from '../models/user.model';

@Injectable({providedIn: 'root'})
export class UserService {
    private readonly baseUrl = `${environment.userApiUrl}/users`;

    constructor(private http: HttpClient) {}

    /** GET /api/users/me : tout utilisateur connecté. */
    me(): Observable<User> {
        return this.http.get<User>(`${this.baseUrl}/me`);
    }

    /** GET /api/users/technicians : ADMIN, MAINTENANCE_MANAGER. */
    technicians(): Observable<Technician[]> {
        return this.http.get<Technician[]>(`${this.baseUrl}/technicians`);
    }

    /** GET /api/users : ADMIN. */
    findAll(): Observable<User[]> {
        return this.http.get<User[]>(this.baseUrl);
    }

    getById(id: string): Observable<User> {
        return this.http.get<User>(`${this.baseUrl}/${id}`);
    }

    /** POST /api/users -> 201 + User. */
    create(request: CreateUserRequest): Observable<User> {
        return this.http.post<User>(this.baseUrl, request);
    }

    update(id: string, request: UpdateUserRequest): Observable<User> {
        return this.http.put<User>(`${this.baseUrl}/${id}`, request);
    }

    changeRole(id: string, role: AppRole): Observable<User> {
        return this.http.patch<User>(`${this.baseUrl}/${id}/role`, {role});
    }

    changeStatus(id: string, enabled: boolean): Observable<User> {
        return this.http.patch<User>(`${this.baseUrl}/${id}/status`, {enabled});
    }

    /** POST /api/users/{id}/reset-password -> 204. */
    resetPassword(id: string, temporaryPassword: string): Observable<void> {
        return this.http.post<void>(`${this.baseUrl}/${id}/reset-password`, {temporaryPassword});
    }
}
