export interface Sensor {
    id: string;
    code: string;
    sensorType: string;
    samplingRateHz: number | null;
    unit: string | null;
    active: boolean;
    lastCalibratedAt: string | null;
    equipmentId: string;
}

export interface SensorRequest {
    code: string;
    sensorType: string;
    samplingRateHz?: number | null;
    unit?: string | null;
    /** null => true à la création, inchangé à la modification */
    active?: boolean | null;
}
