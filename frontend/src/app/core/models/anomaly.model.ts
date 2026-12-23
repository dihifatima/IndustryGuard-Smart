export type Severity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type QualificationStatus = 'PENDING' | 'CONFIRMED' | 'FALSE_POSITIVE' | 'UNDER_INVESTIGATION';

export interface Anomaly {
    id: string;
    equipmentId: string;
    equipmentCode?: string;
    equipmentName?: string;
    sensorId: string;
    sensorCode?: string;
    detectedAt: string;
    anomalyType: string;
    severity: Severity;
    cnnScore: number;
    tcnScore: number;
    combinedScore: number;
    cnnPrediction: string;
    tcnPrediction: string;
    modelAgreement: boolean;
    windowSize?: number;
    qualification: QualificationStatus;
    qualificationComment?: string;
    qualifiedBy?: string;
    qualifiedAt?: string;
    description?: string;
    createdAt: string;
}

export interface AnomalyStats {
    totalAnomalies: number;
    criticalCount: number;
    highCount: number;
    mediumCount: number;
    lowCount: number;
    pendingCount: number;
    confirmedCount: number;
    falsePositiveCount: number;
    underInvestigationCount: number;
    modelAgreementRate: number;
    averageCombinedScore: number;
    openAlertsCount: number;
    escalatedAlertsCount: number;
    plannedInterventionsCount: number;
    inProgressInterventionsCount: number;
}

export interface AnalyzeAnomalyRequest {
    equipmentId: string;
    equipmentCode?: string;
    equipmentName?: string;
    sensorId: string;
    sensorCode?: string;
    windowSize?: number;
    anomalyType?: string;
    description?: string;
}

export interface QualifyAnomalyRequest {
    qualification: QualificationStatus;
    comment?: string;
}

export interface AnomalyFilter {
    q?: string;
    severity?: Severity | null;
    qualification?: QualificationStatus | null;
    equipmentId?: string | null;
    page: number;
    size: number;
    sort?: string;
}

export const SEVERITY_OPTIONS: {label: string; value: Severity}[] = [
    {label: 'Critique', value: 'CRITICAL'},
    {label: 'Haute', value: 'HIGH'},
    {label: 'Moyenne', value: 'MEDIUM'},
    {label: 'Faible', value: 'LOW'}
];

export const QUALIFICATION_OPTIONS: {label: string; value: QualificationStatus}[] = [
    {label: 'En attente', value: 'PENDING'},
    {label: 'Confirmée', value: 'CONFIRMED'},
    {label: 'Faux positif', value: 'FALSE_POSITIVE'},
    {label: 'En investigation', value: 'UNDER_INVESTIGATION'}
];

export function severityLabel(severity: Severity): string {
    switch (severity) {
        case 'CRITICAL': return 'Critique';
        case 'HIGH': return 'Haute';
        case 'MEDIUM': return 'Moyenne';
        case 'LOW': return 'Faible';
    }
}

export function severityTag(severity: Severity): 'danger' | 'warning' | 'info' | 'success' {
    switch (severity) {
        case 'CRITICAL': return 'danger';
        case 'HIGH': return 'warning';
        case 'MEDIUM': return 'info';
        case 'LOW': return 'success';
    }
}

export function qualificationLabel(status: QualificationStatus): string {
    switch (status) {
        case 'PENDING': return 'En attente';
        case 'CONFIRMED': return 'Confirmée';
        case 'FALSE_POSITIVE': return 'Faux positif';
        case 'UNDER_INVESTIGATION': return 'En investigation';
    }
}

export function qualificationSeverity(status: QualificationStatus): 'warning' | 'danger' | 'success' | 'info' {
    switch (status) {
        case 'PENDING': return 'warning';
        case 'CONFIRMED': return 'danger';
        case 'FALSE_POSITIVE': return 'success';
        case 'UNDER_INVESTIGATION': return 'info';
    }
}
