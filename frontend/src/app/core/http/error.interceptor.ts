import {Injectable} from '@angular/core';
import {HttpErrorResponse, HttpEvent, HttpHandler, HttpInterceptor, HttpRequest} from '@angular/common/http';
import {MessageService} from 'primeng/api';
import {KeycloakService} from 'keycloak-angular';
import {Observable, throwError} from 'rxjs';
import {catchError} from 'rxjs/operators';

/**
 * Transforme les erreurs du gateway / des microservices (ProblemDetail RFC 7807) en toasts PrimeNG.
 * Le composant reçoit toujours l'erreur d'origine (ex. pour afficher les erreurs par champ).
 */
@Injectable()
export class ErrorInterceptor implements HttpInterceptor {
    constructor(private messages: MessageService, private keycloak: KeycloakService) {}

    intercept(req: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
        return next.handle(req).pipe(
            catchError((err: HttpErrorResponse) => {
                this.notify(err);
                return throwError(() => err);
            })
        );
    }

    private notify(err: HttpErrorResponse) {
        const problem = err.error ?? {};
        let summary = problem.title || 'Erreur';
        let detail: string = problem.detail || err.message;

        switch (err.status) {
            case 0:
                summary = 'Serveur injoignable';
                detail = 'Vérifiez votre connexion ou l\'état du gateway.';
                break;
            case 401:
                summary = 'Session expirée';
                detail = 'Reconnexion en cours…';
                this.keycloak.login({redirectUri: window.location.href});
                break;
            case 403:
                summary = 'Accès refusé';
                // 403 d'une règle métier (ProblemDetail du service, ex. dernier admin actif) : on affiche son message.
                // 403 du gateway (rôle insuffisant) : corps vide, message générique.
                detail = problem.detail || 'Vous n\'avez pas les droits nécessaires pour cette action.';
                break;
            case 502:
                summary = 'Authentification indisponible';
                detail = 'Service d\'authentification indisponible, réessayez.';
                break;
        }
        this.messages.add({severity: 'error', summary, detail, life: 6000});
    }
}
