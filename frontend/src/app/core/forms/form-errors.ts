import {AbstractControl} from '@angular/forms';

/** Message d'erreur (français) du champ `path`, ou null s'il est valide / non touché. */
export function fieldError(form: AbstractControl, path: string): string | null {
    const ctrl = form.get(path);
    if (!ctrl || !ctrl.invalid || !(ctrl.touched || ctrl.dirty)) {
        return null;
    }
    const e = ctrl.errors ?? {};
    if (e['server']) return e['server'];
    if (e['required']) return 'Champ obligatoire';
    if (e['maxlength']) return `Maximum ${e['maxlength'].requiredLength} caractères`;
    if (e['email']) return 'Adresse e-mail invalide';
    if (e['minlength']) return `Minimum ${e['minlength'].requiredLength} caractères`;
    if (e['min']) return 'La valeur doit être strictement positive';
    return 'Valeur invalide';
}

/** Répercute les erreurs de validation du backend ({errors: {"sensors[0].code": "..."}}) sur le formulaire. */
export function applyServerErrors(form: AbstractControl, errors?: Record<string, string>) {
    if (!errors) return;
    Object.entries(errors).forEach(([path, message]) => {
        const ctrl = form.get(path.replace(/\[(\d+)\]/g, '.$1'));
        if (ctrl) {
            ctrl.setErrors({server: message});
            ctrl.markAsTouched();
        }
    });
}

/** '' -> null (évite les doublons '' sur les colonnes UNIQUE comme serial_number). */
export function emptyToNull(value: string | null | undefined): string | null {
    const v = (value ?? '').trim();
    return v === '' ? null : v;
}
