import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormControl, FormsModule, ReactiveFormsModule, Validators} from '@angular/forms';
import {RouterModule} from '@angular/router';
import {ConfirmationService, MessageService} from 'primeng/api';
import {TableModule} from 'primeng/table';
import {ButtonModule} from 'primeng/button';
import {InputTextModule} from 'primeng/inputtext';
import {DropdownModule} from 'primeng/dropdown';
import {InputSwitchModule} from 'primeng/inputswitch';
import {DialogModule} from 'primeng/dialog';
import {TagModule} from 'primeng/tag';
import {RippleModule} from 'primeng/ripple';
import {UserService} from '../../../core/services/user.service';
import {AuthService, AppRole} from '../../../core/auth/auth.service';
import {fullName, ROLE_OPTIONS, roleLabel, roleSeverity, User} from '../../../core/models/user.model';
import {generatePassword} from '../../../core/forms/generate-password';

@Component({
    selector: 'app-user-list',
    standalone: true,
    imports: [CommonModule, FormsModule, ReactiveFormsModule, RouterModule, TableModule, ButtonModule,
        InputTextModule, DropdownModule, InputSwitchModule, DialogModule, TagModule, RippleModule],
    templateUrl: './user-list.component.html',
    styleUrls: ['./user-list.component.scss']
})
export class UserListComponent implements OnInit {
    readonly roleOptions = ROLE_OPTIONS;
    readonly roleLabel = roleLabel;
    readonly roleSeverity = roleSeverity;
    readonly fullName = fullName;

    users: User[] = [];
    loading = false;
    currentUsername = '';

    // Dialogue « Réinitialiser le mot de passe »
    resetDialog = false;
    resetTarget: User | null = null;
    resetting = false;
    password = new FormControl('', {nonNullable: true, validators: [Validators.required, Validators.minLength(8)]});

    constructor(private service: UserService, private auth: AuthService,
                private messages: MessageService, private confirmation: ConfirmationService) {}

    ngOnInit(): void {
        this.currentUsername = this.auth.getUser()?.username ?? '';
        this.load();
    }

    load(): void {
        this.loading = true;
        this.service.findAll().subscribe({
            next: users => { this.users = users; this.loading = false; },
            error: () => { this.loading = false; }
        });
    }

    /** Le backend refuse qu'un admin change son propre rôle ou se désactive : on masque l'action. */
    isSelf(u: User): boolean {
        return u.username === this.currentUsername;
    }

    /** Avertissement avant tout changement de rôle ; alerte renforcée pour l'attribution du rôle ADMIN. */
    requestRoleChange(u: User, role: AppRole): void {
        if (role === u.role) return;
        const toAdmin = role === 'ADMIN';
        const fromAdmin = u.role === 'ADMIN';
        this.confirmation.confirm({
            header: toAdmin ? 'Attribuer le rôle Administrateur' : 'Modifier le rôle',
            icon: 'pi pi-exclamation-triangle',
            message: toAdmin
                ? `« ${u.username} » aura un accès complet : gestion de tous les comptes et de tous les modules. `
                  + 'N\'attribuez ce rôle qu\'à une personne de confiance.'
                : fromAdmin
                    ? `« ${u.username} » perdra ses droits d'administration et passera à « ${roleLabel(role)} ».`
                    : `Passer « ${u.username} » de « ${roleLabel(u.role)} » à « ${roleLabel(role)} » modifie ses droits d'accès immédiatement.`,
            acceptLabel: toAdmin ? 'Attribuer' : 'Modifier',
            rejectLabel: 'Annuler',
            acceptButtonStyleClass: toAdmin ? 'p-button-danger' : 'p-button-warning',
            accept: () => this.changeRole(u, role),
            reject: () => this.load() // remet le menu déroulant sur le rôle actuel
        });
    }

    /** Désactiver un compte l'empêche de se connecter : on demande confirmation. L'activation est directe. */
    requestStatusChange(u: User, enabled: boolean): void {
        if (enabled) {
            this.changeStatus(u, true);
            return;
        }
        this.confirmation.confirm({
            header: 'Désactiver le compte',
            icon: 'pi pi-exclamation-triangle',
            message: `« ${u.username} » ne pourra plus se connecter tant que le compte ne sera pas réactivé.`
                + (u.role === 'ADMIN' ? ' Attention : il s\'agit d\'un compte administrateur.' : ''),
            acceptLabel: 'Désactiver',
            rejectLabel: 'Annuler',
            acceptButtonStyleClass: 'p-button-danger',
            accept: () => this.changeStatus(u, false),
            reject: () => this.load() // remet l'interrupteur sur « actif »
        });
    }

    private changeRole(u: User, role: AppRole): void {
        this.service.changeRole(u.id, role).subscribe({
            next: updated => {
                Object.assign(u, updated);
                this.messages.add({severity: 'success', summary: 'Rôle modifié', detail: `${u.username} : ${roleLabel(updated.role)}`});
            },
            error: () => this.load() // refus (ex. dernier admin) : on resynchronise l'affichage
        });
    }

    private changeStatus(u: User, enabled: boolean): void {
        this.service.changeStatus(u.id, enabled).subscribe({
            next: updated => {
                Object.assign(u, updated);
                this.messages.add({
                    severity: 'success',
                    summary: enabled ? 'Compte activé' : 'Compte désactivé',
                    detail: u.username
                });
            },
            error: () => this.load()
        });
    }

    openReset(u: User): void {
        this.resetTarget = u;
        this.password.reset('');
        this.resetDialog = true;
    }

    generate(): void {
        this.password.setValue(generatePassword());
        this.password.markAsDirty();
    }

    copyPassword(): void {
        navigator.clipboard?.writeText(this.password.value).then(() =>
            this.messages.add({severity: 'info', summary: 'Mot de passe copié', life: 2000}));
    }

    confirmReset(): void {
        if (this.password.invalid || !this.resetTarget) {
            this.password.markAsTouched();
            return;
        }
        const target = this.resetTarget;
        const pwd = this.password.value;
        this.resetting = true;
        this.service.resetPassword(target.id, pwd).subscribe({
            next: () => {
                this.resetting = false;
                this.resetDialog = false;
                // Le mot de passe n'est jamais renvoyé par le serveur : on l'affiche une seule fois.
                this.messages.add({
                    severity: 'success',
                    summary: `Mot de passe réinitialisé : ${target.username}`,
                    detail: `Mot de passe temporaire : ${pwd}`,
                    sticky: true
                });
            },
            error: () => { this.resetting = false; }
        });
    }

    passwordError(): string | null {
        const c = this.password;
        if (!c.invalid || !(c.touched || c.dirty)) return null;
        return c.errors?.['required'] ? 'Champ obligatoire' : 'Minimum 8 caractères';
    }
}
