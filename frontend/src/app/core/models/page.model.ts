/** Réponse paginée de Spring Data (Page<T>). */
export interface Page<T> {
    content: T[];
    totalElements: number;
    totalPages: number;
    number: number;
    size: number;
}

/**
 * Accepte le format Spring classique (champs à la racine)
 * et le format "VIA_DTO" (métadonnées dans `page`).
 */
export function normalizePage<T>(raw: any): Page<T> {
    const meta = raw?.page ?? raw ?? {};
    return {
        content: raw?.content ?? [],
        totalElements: meta.totalElements ?? raw?.totalElements ?? 0,
        totalPages: meta.totalPages ?? raw?.totalPages ?? 0,
        number: meta.number ?? raw?.number ?? 0,
        size: meta.size ?? raw?.size ?? 0
    };
}
