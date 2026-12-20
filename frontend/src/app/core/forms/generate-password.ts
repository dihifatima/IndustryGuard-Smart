/** Mot de passe temporaire aléatoire (12 caractères : minuscules, majuscules, chiffres, symbole). */
export function generatePassword(length = 12): string {
    const sets = ['abcdefghijkmnopqrstuvwxyz', 'ABCDEFGHJKLMNPQRSTUVWXYZ', '23456789', '!@#$%&*?'];
    const all = sets.join('');
    const rnd = (max: number) => {
        const buf = new Uint32Array(1);
        crypto.getRandomValues(buf);
        return buf[0] % max;
    };
    // au moins un caractère de chaque famille, puis complété au hasard
    const chars = sets.map(s => s[rnd(s.length)]);
    while (chars.length < length) {
        chars.push(all[rnd(all.length)]);
    }
    // mélange Fisher-Yates
    for (let i = chars.length - 1; i > 0; i--) {
        const j = rnd(i + 1);
        [chars[i], chars[j]] = [chars[j], chars[i]];
    }
    return chars.join('');
}
