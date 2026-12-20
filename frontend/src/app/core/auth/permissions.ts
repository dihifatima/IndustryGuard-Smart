import {AppRole} from './auth.service';

/**
 * Miroir de SecurityConfig (gateway) :
 *  - GET sur /api/equipment/** (donc aussi les capteurs) : ADMIN, MANAGER, TECHNICIAN
 *  - POST / PUT / DELETE : ADMIN, MANAGER
 * Le gateway reste l'autorité ; ces constantes servent à masquer ce que le serveur refuserait (403).
 */
export const READ_ROLES: AppRole[] = ['ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN'];
export const WRITE_ROLES: AppRole[] = ['ADMIN', 'MAINTENANCE_MANAGER'];

/**
 * Gestion des utilisateurs (/api/users/**) : ADMIN uniquement.
 * Exceptions côté gateway : GET /api/users/me (tout utilisateur connecté)
 * et GET /api/users/technicians (ADMIN, MAINTENANCE_MANAGER).
 */
export const ADMIN_ROLES: AppRole[] = ['ADMIN'];

/** Liste des techniciens (route /users/technicians, GET /api/users/technicians) : ADMIN + MAINTENANCE_MANAGER. */
export const TECHNICIAN_LIST_ROLES: AppRole[] = ['ADMIN', 'MAINTENANCE_MANAGER'];

/**
 * Suppression (équipements, capteurs) : ADMIN uniquement.
 * Le MAINTENANCE_MANAGER peut consulter, ajouter et modifier, mais pas supprimer.
 */
export const DELETE_ROLES: AppRole[] = ['ADMIN'];
