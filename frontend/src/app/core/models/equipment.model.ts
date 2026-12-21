import {Sensor, SensorRequest} from './sensor.model';

export type MachineState = 'RUNNING' | 'STOPPED' | 'MAINTENANCE' | 'FAULT';

export type TagSeverity = 'success' | 'info' | 'warning' | 'danger';

export const MACHINE_STATE_OPTIONS: { label: string; value: MachineState; severity: TagSeverity }[] = [
    {label: 'En marche', value: 'RUNNING', severity: 'success'},
    {label: 'Arrêté', value: 'STOPPED', severity: 'warning'},
    {label: 'Maintenance', value: 'MAINTENANCE', severity: 'info'},
    {label: 'En panne', value: 'FAULT', severity: 'danger'}
];

export function stateLabel(state?: MachineState | null): string {
    return MACHINE_STATE_OPTIONS.find(o => o.value === state)?.label ?? '—';
}

export function stateSeverity(state?: MachineState | null): TagSeverity {
    return MACHINE_STATE_OPTIONS.find(o => o.value === state)?.severity ?? 'info';
}

export interface EquipmentLocation {
    site: string | null;
    workshop: string | null;
    line: string | null;
    zone: string | null;
}

export interface MachineStatus {
    state: MachineState;
    reason: string | null;
    updatedAt?: string | null;
}

export interface Characteristic {
    id?: string;
    name: string;
    value: string | null;
    unit: string | null;
}

/** Version légère pour la liste. */
export interface EquipmentSummary {
    id: string;
    code: string;
    name: string;
    type: string | null;
    site: string | null;
    state: MachineState | null;
}

export interface Equipment {
    id: string;
    code: string;
    name: string;
    type: string | null;
    serialNumber: string | null;
    location: EquipmentLocation | null;
    machineStatus: MachineStatus | null;
    sensors: Sensor[];
    characteristics: Characteristic[];
}

export interface EquipmentRequest {
    code: string;
    name: string;
    type?: string | null;
    serialNumber?: string | null;
    location?: Partial<EquipmentLocation> | null;
    /** Création uniquement : ignoré à la modification (PUT /{id}/status). */
    machineStatus?: { state: MachineState; reason?: string | null } | null;
    /** Création uniquement : ignoré à la modification (endpoints capteurs). */
    sensors?: SensorRequest[];
    characteristics?: Characteristic[];
}

export interface EquipmentFilter {
    q?: string | null;
    type?: string | null;
    state?: MachineState | null;
    site?: string | null;
    page: number;
    size: number;
    /** ex. "name,asc" (champs triables côté backend : code, name, type, serialNumber) */
    sort?: string;
}
