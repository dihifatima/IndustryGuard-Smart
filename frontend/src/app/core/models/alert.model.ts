import {Severity} from './anomaly.model';

export type AlertStatus = 'OPEN' | 'ACKNOWLEDGED' | 'ESCALATED' | 'CLOSED';
export type AlertAction = 'ACKNOWLEDGE' | 'ESCALATE' | 'CLOSE';

export interface Alert {
    id: string;
    anomalyId: string;
    equipmentId: string;
    equipmentName?: string;
    title: string;
    message?: string;
    severity: Severity;
    status: AlertStatus;
    reportSummary?: string;
    acknowledgedBy?: string;
    acknowledgedAt?: string;
    escalatedBy?: string;
    escalatedAt?: string;
    closedBy?: string;
    closedAt?: string;
    createdAt: string;
    updatedAt: string;
    anomalyType?: string;
    cnnScore?: number;
    tcnScore?: number;
    combinedScore?: number;
}

export interface AlertFilter {
    q?: string;
    status?: AlertStatus | null;
    severity?: Severity | null;
    page: number;
    size: number;
    sort?: string;
}

export const ALERT_STATUS_OPTIONS: {label: string; value: AlertStatus}[] = [
    {label: 'Ouverte', value: 'OPEN'},
    {label: 'Acquittée', value: 'ACKNOWLEDGED'},
    {label: 'Escaladée', value: 'ESCALATED'},
    {label: 'Clôturée', value: 'CLOSED'}
];

export function alertStatusLabel(status: AlertStatus): string {
    switch (status) {
        case 'OPEN': return 'Ouverte';
        case 'ACKNOWLEDGED': return 'Acquittée';
        case 'ESCALATED': return 'Escaladée';
        case 'CLOSED': return 'Clôturée';
    }
}

export function alertStatusSeverity(status: AlertStatus): 'danger' | 'info' | 'warning' | 'success' {
    switch (status) {
        case 'OPEN': return 'danger';
        case 'ACKNOWLEDGED': return 'info';
        case 'ESCALATED': return 'warning';
        case 'CLOSED': return 'success';
    }
}
