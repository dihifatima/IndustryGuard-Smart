import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, Router, RouterModule} from '@angular/router';
import {HttpErrorResponse} from '@angular/common/http';
import {MessageService} from 'primeng/api';
import {ButtonModule} from 'primeng/button';
import {InputTextModule} from 'primeng/inputtext';
import {DropdownModule} from 'primeng/dropdown';
import {RippleModule} from 'primeng/ripple';
import {UserService} from '../../../core/services/user.service';
import {CreateUserRequest, ROLE_OPTIONS, UpdateUserRequest} from '../../../core/models/user.model';
import {applyServerErrors, fieldError} from '../../../core/forms/form-errors';
import {generatePassword} from '../../../core/forms/generate-password';

@Component({
    selector: 'app-user-form',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, RouterModule, ButtonModule, InputTextModule, DropdownModule, RippleModule],
    templateUrl: './user-form.component.html'
})
export class UserFormComponent implements OnInit {
    readonly roleOptions = ROLE_OPTIONS;

    id: string | null = null;
    loading = false;
    saving = false;
    form: FormGroup;

    constructor(
        private fb: FormBuilder,
        private route: ActivatedRoute,
        private router: Router,
        private service: UserService,
        private messages: MessageService
    ) {
        // Mêmes contraintes que CreateUserRequest / UpdateUserRequest côté Spring
        this.form = this.fb.group({
            username: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(50)]],
            email: ['', [Validators.required, Validators.email]],
            firstName: ['', [Validators.required]],
            lastName: ['', [Validators.required]],
            role: [null, [Validators.required]],
            temporaryPassword: ['', [Validators.required, Validators.minLength(8)]]
        });
    }

    get isEdit(): boolean { return this.id !== null; }
    error(path: string): string | null { return fieldError(this.form, path); }

    ngOnInit(): void {
        this.id = this.route.snapshot.paramMap.get('id');
        if (!this.id) return;

        // En modification : le username est affiché mais figé ; ni rôle ni mot de passe (routes dédiées).
        this.form.get('username')!.disable();
        this.form.get('role')!.disable();
        this.form.get('temporaryPassword')!.disable();

        this.loading = true;
        this.service.getById(this.id).subscribe({
            next: u => {
                this.form.patchValue({username: u.username, email: u.email, firstName: u.firstName, lastName: u.lastName});
                this.loading = false;
            },
            error: () => this.router.navigate(['/users']) // 404 : toast déjà affiché, retour à la liste
        });
    }

    generate(): void {
        this.form.patchValue({temporaryPassword: generatePassword()});
        this.form.get('temporaryPassword')!.markAsDirty();
    }

    save(): void {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            return;
        }
        const v = this.form.getRawValue();
        this.saving = true;

        if (this.isEdit) {
            const request: UpdateUserRequest = {
                email: v.email.trim(), firstName: v.firstName.trim(), lastName: v.lastName.trim()
            };
            this.service.update(this.id!, request).subscribe({
                next: u => {
                    this.saving = false;
                    this.messages.add({severity: 'success', summary: 'Utilisateur modifié', detail: u.username});
                    this.router.navigate(['/users']);
                },
                error: (err: HttpErrorResponse) => this.onError(err)
            });
            return;
        }

        const request: CreateUserRequest = {
            username: v.username.trim(), email: v.email.trim(),
            firstName: v.firstName.trim(), lastName: v.lastName.trim(),
            role: v.role, temporaryPassword: v.temporaryPassword
        };
        this.service.create(request).subscribe({
            next: u => {
                this.saving = false;
                // Le mot de passe n'est jamais renvoyé : on l'affiche une seule fois ici.
                this.messages.add({
                    severity: 'success',
                    summary: `Utilisateur créé : ${u.username}`,
                    detail: `Mot de passe temporaire : ${request.temporaryPassword}`,
                    sticky: true
                });
                this.router.navigate(['/users']);
            },
            error: (err: HttpErrorResponse) => this.onError(err)
        });
    }

    private onError(err: HttpErrorResponse): void {
        this.saving = false;
        if (err.status === 400) {
            applyServerErrors(this.form, err.error?.errors);
        } else if (err.status === 409) {
            // Le backend renvoie un seul message ; on le rattache au champ cité (e-mail, sinon identifiant).
            const detail: string = err.error?.detail ?? 'Valeur déjà utilisée';
            const field = /e-?mail/i.test(detail) || this.isEdit ? 'email' : 'username';
            const ctrl = this.form.get(field)!;
            ctrl.setErrors({server: detail});
            ctrl.markAsTouched();
        }
    }
}
