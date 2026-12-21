export type InterventionStatus = 'PLANNED' | 'ASSIGNED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
export type InterventionPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export interface Intervention {
    id: string;
    anomalyId?: string;
    alertId?: string;
    equipmentId: string;
    equipmentName?: string;
    title: string;
    description?: string;
    priority: InterventionPriority;
    status: InterventionStatus;
    assignedTechnicianId?: string;
    assignedTechnicianName?: string;
    scheduledAt?: string;
    startedAt?: string;
    completedAt?: string;
    cancelledAt?: string;
    completionReport?: string;
    createdBy?: string;
    createdAt: string;
    updatedAt: string;
}

export interface CreateInterventionRequest {
    anomalyId?: string;
    alertId?: string;
    equipmentId: string;
    equipmentName?: string;
    title: string;
    description?: string;
    priority?: InterventionPriority;
    assignedTechnicianId?: string;
    assignedTechnicianName?: string;
    scheduledAt?: string;
}

export interface AssignInterventionRequest {
    assignedTechnicianId: string;
    assignedTechnicianName?: string;
    scheduledAt?: string;
    priority?: InterventionPriority;
}

export interface InterventionFilter {
    q?: string;
    status?: InterventionStatus | null;
    priority?: InterventionPriority | null;
    page: number;
    size: number;
    sort?: string;
}

export const INTERVENTION_STATUS_OPTIONS: {label: string; value: InterventionStatus}[] = [
    {label: 'Planifiée', value: 'PLANNED'},
    {label: 'Assignée', value: 'ASSIGNED'},
    {label: 'En cours', value: 'IN_PROGRESS'},
    {label: 'Terminée', value: 'COMPLETED'},
    {label: 'Annulée', value: 'CANCELLED'}
];

export const INTERVENTION_PRIORITY_OPTIONS: {label: string; value: InterventionPriority}[] = [
    {label: 'Basse', value: 'LOW'},
    {label: 'Moyenne', value: 'MEDIUM'},
    {label: 'Haute', value: 'HIGH'},
    {label: 'Urgente', value: 'URGENT'}
];

export function interventionStatusLabel(status: InterventionStatus): string {
    switch (status) {
        case 'PLANNED': return 'Planifiée';
        case 'ASSIGNED': return 'Assignée';
        case 'IN_PROGRESS': return 'En cours';
        case 'COMPLETED': return 'Terminée';
        case 'CANCELLED': return 'Annulée';
    }
}

export function interventionStatusSeverity(status: InterventionStatus): 'info' | 'warning' | 'success' | 'danger' {
    switch (status) {
        case 'PLANNED': return 'info';
        case 'ASSIGNED': return 'info';
        case 'IN_PROGRESS': return 'warning';
        case 'COMPLETED': return 'success';
        case 'CANCELLED': return 'danger';
    }
}

export function priorityLabel(priority: InterventionPriority): string {
    switch (priority) {
        case 'LOW': return 'Basse';
        case 'MEDIUM': return 'Moyenne';
        case 'HIGH': return 'Haute';
        case 'URGENT': return 'Urgente';
    }
}

export function prioritySeverity(priority: InterventionPriority): 'success' | 'info' | 'warning' | 'danger' {
    switch (priority) {
        case 'LOW': return 'success';
        case 'MEDIUM': return 'info';
        case 'HIGH': return 'warning';
        case 'URGENT': return 'danger';
    }
}
