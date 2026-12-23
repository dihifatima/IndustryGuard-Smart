import {TagSeverity} from './equipment.model';

export type BatchStatus = 'IN_PROGRESS' | 'COMPLETED' | 'COMPLETED_WITH_ERRORS' | 'FAILED' | 'DELETING';
export type ValueType = 'NUMERIC' | 'TEXT';
export type HistoryBucket = '1m' | '5m' | '1h' | '1d';

export const BATCH_STATUS_OPTIONS: { label: string; value: BatchStatus; severity: TagSeverity }[] = [
    {label: 'En cours', value: 'IN_PROGRESS', severity: 'info'},
    {label: 'Terminé', value: 'COMPLETED', severity: 'success'},
    {label: 'Terminé avec erreurs', value: 'COMPLETED_WITH_ERRORS', severity: 'warning'},
    {label: 'Échec', value: 'FAILED', severity: 'danger'},
    {label: 'Suppression…', value: 'DELETING', severity: 'warning'}
];

export function batchStatusLabel(status: BatchStatus): string {
    return BATCH_STATUS_OPTIONS.find(o => o.value === status)?.label ?? status;
}

export function batchStatusSeverity(status: BatchStatus): TagSeverity {
    return BATCH_STATUS_OPTIONS.find(o => o.value === status)?.severity ?? 'info';
}

export const BUCKET_OPTIONS: { label: string; value: HistoryBucket }[] = [
    {label: '1 minute', value: '1m'},
    {label: '5 minutes', value: '5m'},
    {label: '1 heure', value: '1h'},
    {label: '1 jour', value: '1d'}
];

export interface Signal {
    id: string;
    equipmentId: string;
    sensorId: string | null;
    name: string;
    valueType: ValueType;
    unit: string | null;
}

export interface Measurement {
    id: number;
    signalId: string;
    signalName: string;
    measuredAt: string;
    valueNum: number | null;
    valueText: string | null;
    unit: string | null;
    batchId: string | null;
}

/** Le backend omet les champs nuls : brut => valueNum/valueText, agrégé => avg/min/max. */
export interface HistoryPoint {
    measuredAt: string;
    valueNum?: number;
    valueText?: string;
    avg?: number;
    min?: number;
    max?: number;
}

export interface TelemetryBatch {
    id: string;
    equipmentId: string;
    fileName: string;
    importedBy: string;
    importedByName: string | null;
    status: BatchStatus;
    rowCount: number;
    rejectedRows: number;
    errorMessage: string | null;
    createdAt: string;
    finishedAt: string | null;
}

export interface ImportResponse {
    batchId: string;
    status: BatchStatus;
}

export interface MeasurementFilter {
    equipmentId?: string | null;
    signalId?: string | null;
    batchId?: string | null;
    from?: Date | null;
    to?: Date | null;
    page: number;
    size: number;
}

export interface BatchFilter {
    status?: BatchStatus | null;
    equipmentId?: string | null;
    page: number;
    size: number;
}
