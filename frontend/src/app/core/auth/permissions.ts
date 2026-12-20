import {AppRole} from './auth.service';

/**
 * Miroir de SecurityConfig (gateway) :
 *  - GET sur /api/equipment/** (donc aussi les capteurs) : ADMIN, MANAGER, TECHNICIAN
 *  - POST / PUT / DELETE : ADMIN, MANAGER
 * Le gateway reste l'autorité ; ces constantes servent à masquer ce que le serveur refuserait (403).
 */
export const READ_ROLES: AppRole[] = ['ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN'];
export const WRITE_ROLES: AppRole[] = ['ADMIN', 'MAINTENANCE_MANAGER'];
