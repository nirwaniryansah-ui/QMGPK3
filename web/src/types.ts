import type { Timestamp } from 'firebase/firestore';

export const K3_DEFAULTS = {
  COMPANY: 'PT. TTRI',
  DIVISION: 'QM-GP',
  DEPARTMENT: 'Quality Management',
  ADMIN_EMAIL: 'nirwaniryansah@gmail.com',
  WORK_LOCATIONS: [
    'KM2',
    'G9',
    'G8',
    'G7',
    'G6',
    'Q1 GRINDING TRANSFER',
    'KANTOR DIVISI QM-GP',
    'K5-6',
  ] as const,
};

export type HazardCategory =
  | 'FISIK'
  | 'KIMIA'
  | 'BIOLOGI'
  | 'ERGONOMI'
  | 'MEKANIK_LISTRIK'
  | 'PSIKOSOSIAL';

export const HAZARD_CATEGORIES: { value: HazardCategory; label: string }[] = [
  { value: 'FISIK', label: 'Fisik' },
  { value: 'KIMIA', label: 'Kimia' },
  { value: 'BIOLOGI', label: 'Biologi' },
  { value: 'ERGONOMI', label: 'Ergonomi' },
  { value: 'MEKANIK_LISTRIK', label: 'Mekanik/Listrik' },
  { value: 'PSIKOSOSIAL', label: 'Psikososial' },
];

export type RiskLevel = 'RENDAH' | 'SEDANG' | 'TINGGI' | 'KRITIS';

export type HazardStatus = 'TERBUKA' | 'DALAM_PENANGANAN' | 'SELESAI';

export const HAZARD_STATUSES: { value: HazardStatus; label: string }[] = [
  { value: 'TERBUKA', label: 'Terbuka' },
  { value: 'DALAM_PENANGANAN', label: 'Penanganan' },
  { value: 'SELESAI', label: 'Selesai' },
];

export type WorkShift = 'SHIFT_1' | 'SHIFT_2' | 'SHIFT_3' | 'NON_SHIFT';

export const WORK_SHIFTS: { value: WorkShift; label: string }[] = [
  { value: 'SHIFT_1', label: 'Shift 1 (Pagi)' },
  { value: 'SHIFT_2', label: 'Shift 2 (Siang)' },
  { value: 'SHIFT_3', label: 'Shift 3 (Malam)' },
  { value: 'NON_SHIFT', label: 'Non-Shift' },
];

export type HealthStatus =
  | 'FIT_BEKERJA'
  | 'PERLU_PERHATIAN'
  | 'TIDAK_FIT'
  | 'INSIDEN_MEDIS';

export const HEALTH_STATUSES: { value: HealthStatus; label: string }[] = [
  { value: 'FIT_BEKERJA', label: 'Fit Bekerja' },
  { value: 'PERLU_PERHATIAN', label: 'Perlu Perhatian' },
  { value: 'TIDAK_FIT', label: 'Tidak Fit' },
  { value: 'INSIDEN_MEDIS', label: 'Insiden Medis' },
];

export type ConditionStatus = 'TERCATAT' | 'DITINDAKLANJUTI' | 'SELESAI';

export const CONDITION_STATUSES: { value: ConditionStatus; label: string }[] = [
  { value: 'TERCATAT', label: 'Tercatat' },
  { value: 'DITINDAKLANJUTI', label: 'Ditindaklanjuti' },
  { value: 'SELESAI', label: 'Selesai' },
];

export type NotificationSeverity = 'INFO' | 'PERINGATAN' | 'KRITIS';
export type NotificationSourceType = 'BAHAYA' | 'KONDISI_KARYAWAN' | 'SISTEM_K3';

export type K3DocCategory = 'SOP' | 'IK' | 'JSA' | 'KEBIJAKAN' | 'DARURAT' | 'APD';

export const K3_DOC_CATEGORIES: { value: K3DocCategory; label: string }[] = [
  { value: 'SOP', label: 'SOP' },
  { value: 'IK', label: 'Instruksi Kerja' },
  { value: 'JSA', label: 'JSA' },
  { value: 'KEBIJAKAN', label: 'Kebijakan K3' },
  { value: 'DARURAT', label: 'Tanggap Darurat' },
  { value: 'APD', label: 'Standar APD' },
];

export interface UserProfile {
  userId: string;
  fullName: string;
  employeeNik: string;
  division: string;
  department: string;
  company: string;
  position: string;
  notificationsEnabled: boolean;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface HazardReport {
  id: string;
  userId: string;
  participantUids: string[];
  reporterName: string;
  reporterNik: string;
  division: string;
  department: string;
  locationZone: string;
  specificSpot: string;
  hazardCategory: HazardCategory;
  title: string;
  description: string;
  likelihoodScore: number;
  severityScore: number;
  riskScore: number;
  riskLevel: RiskLevel;
  controlMeasure: string;
  status: HazardStatus;
  hasPhotoEvidence: boolean;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface EmployeeCondition {
  id: string;
  userId: string;
  participantUids: string[];
  employeeName: string;
  employeeNik: string;
  division: string;
  department: string;
  locationZone: string;
  shift: WorkShift;
  healthStatus: HealthStatus;
  fatigueLevel: number;
  apdCompliant: boolean;
  symptoms: string;
  actionTaken: string;
  status: ConditionStatus;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface SafetyNotification {
  id: string;
  userId: string;
  participantUids: string[];
  sourceType: NotificationSourceType;
  sourceId: string;
  severity: NotificationSeverity;
  title: string;
  message: string;
  locationZone: string;
  division: string;
  department: string;
  readFlag: boolean;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface K3Document {
  id: string;
  docNumber: string;
  title: string;
  category: K3DocCategory;
  version: string;
  summary: string;
  content: string;
  effectiveDate: string;
  referenceUrl?: string;
  updatedByUid: string;
  updatedByName: string;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface EmergencyContactEntry {
  name: string;
  phoneDisplay: string;
  role: string;
  note: string;
  isPriority?: boolean;
}

export interface EmergencyContactGroup {
  title: string;
  subtitle: string;
  badge: string;
  contacts: EmergencyContactEntry[];
}

export interface ForwardReportPayload {
  title: string;
  subtitle: string;
  messageBody: string;
  isEmergencyPriority: boolean;
  wasJustSubmitted?: boolean;
}

export type AppTab =
  | 'ANALYTICS'
  | 'HAZARDS'
  | 'CONDITIONS'
  | 'DOCUMENTS'
  | 'EMERGENCY'
  | 'ALERTS'
  | 'PROFILE';

export function computeRiskLevel(likelihood: number, severity: number): RiskLevel {
  const score = likelihood * severity;
  if (score >= 16) return 'KRITIS';
  if (score >= 10) return 'TINGGI';
  if (score >= 5) return 'SEDANG';
  return 'RENDAH';
}

export function riskLabel(level: RiskLevel): string {
  switch (level) {
    case 'KRITIS': return 'Kritis';
    case 'TINGGI': return 'Tinggi';
    case 'SEDANG': return 'Sedang';
    default: return 'Rendah';
  }
}

export function hazardStatusLabel(status: HazardStatus): string {
  return HAZARD_STATUSES.find((s) => s.value === status)?.label ?? status;
}

export function hazardCategoryLabel(category: HazardCategory): string {
  return HAZARD_CATEGORIES.find((c) => c.value === category)?.label ?? category;
}

export function shiftLabel(shift: WorkShift): string {
  return WORK_SHIFTS.find((s) => s.value === shift)?.label ?? shift;
}

export function healthLabel(health: HealthStatus): string {
  return HEALTH_STATUSES.find((h) => h.value === health)?.label ?? health;
}

export function conditionStatusLabel(status: ConditionStatus): string {
  return CONDITION_STATUSES.find((s) => s.value === status)?.label ?? status;
}

export function docCategoryLabel(category: K3DocCategory): string {
  return K3_DOC_CATEGORIES.find((c) => c.value === category)?.label ?? category;
}

export function formatTimestamp(ts?: Timestamp | null): string {
  if (!ts) return 'Baru saja';
  try {
    return new Intl.DateTimeFormat('id-ID', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    }).format(ts.toDate());
  } catch {
    return 'Baru saja';
  }
}

export function formatShortDate(ts?: Timestamp | null): string {
  if (!ts) return 'Baru saja';
  try {
    return new Intl.DateTimeFormat('id-ID', {
      day: '2-digit',
      month: 'short',
      hour: '2-digit',
      minute: '2-digit',
    }).format(ts.toDate());
  } catch {
    return 'Baru saja';
  }
}

export interface AnalyticsSummary {
  totalHazards: number;
  openHazards: number;
  inProgressHazards: number;
  resolvedHazards: number;
  criticalHighHazards: number;
  hazardByCategory: Record<HazardCategory, number>;
  hazardByLocation: [string, number][];
  riskMatrixCounts: Record<string, number>;
  totalConditions: number;
  fitCount: number;
  attentionCount: number;
  unfitCount: number;
  incidentCount: number;
  apdCompliancePercent: number;
  averageFatigue: number;
  readinessScore: number;
}

export function computeAnalytics(
  hazards: HazardReport[],
  conditions: EmployeeCondition[]
): AnalyticsSummary {
  const openCount = hazards.filter((h) => h.status === 'TERBUKA').length;
  const inProgressCount = hazards.filter((h) => h.status === 'DALAM_PENANGANAN').length;
  const resolvedCount = hazards.filter((h) => h.status === 'SELESAI').length;
  const criticalHighCount = hazards.filter(
    (h) => h.status !== 'SELESAI' && (h.riskLevel === 'KRITIS' || h.riskLevel === 'TINGGI')
  ).length;

  const byCategory: Record<HazardCategory, number> = {
    FISIK: 0,
    KIMIA: 0,
    BIOLOGI: 0,
    ERGONOMI: 0,
    MEKANIK_LISTRIK: 0,
    PSIKOSOSIAL: 0,
  };
  hazards.forEach((h) => {
    if (h.hazardCategory in byCategory) byCategory[h.hazardCategory] += 1;
  });

  const locMap = new Map<string, number>();
  hazards.forEach((h) => {
    const key = h.locationZone || 'Tidak ditentukan';
    locMap.set(key, (locMap.get(key) ?? 0) + 1);
  });
  const byLocation = Array.from(locMap.entries()).sort((a, b) => b[1] - a[1]);

  const matrixCounts: Record<string, number> = {};
  hazards.forEach((h) => {
    const l = Math.min(5, Math.max(1, Number(h.likelihoodScore) || 1));
    const s = Math.min(5, Math.max(1, Number(h.severityScore) || 1));
    const key = `${l}-${s}`;
    matrixCounts[key] = (matrixCounts[key] ?? 0) + 1;
  });

  const fitCount = conditions.filter((c) => c.healthStatus === 'FIT_BEKERJA').length;
  const attentionCount = conditions.filter((c) => c.healthStatus === 'PERLU_PERHATIAN').length;
  const unfitCount = conditions.filter((c) => c.healthStatus === 'TIDAK_FIT').length;
  const incidentCount = conditions.filter((c) => c.healthStatus === 'INSIDEN_MEDIS').length;

  const apdCount = conditions.filter((c) => c.apdCompliant).length;
  const apdPercent = conditions.length === 0 ? 100 : Math.floor((apdCount * 100) / conditions.length);
  const avgFatigue =
    conditions.length === 0
      ? 0
      : conditions.reduce((sum, c) => sum + (Number(c.fatigueLevel) || 0), 0) / conditions.length;

  const penalty =
    openCount * 4 +
    criticalHighCount * 10 +
    unfitCount * 8 +
    incidentCount * 14 +
    Math.floor((100 - apdPercent) / 5);
  const readiness = Math.max(15, Math.min(100, 100 - penalty));

  return {
    totalHazards: hazards.length,
    openHazards: openCount,
    inProgressHazards: inProgressCount,
    resolvedHazards: resolvedCount,
    criticalHighHazards: criticalHighCount,
    hazardByCategory: byCategory,
    hazardByLocation: byLocation,
    riskMatrixCounts: matrixCounts,
    totalConditions: conditions.length,
    fitCount,
    attentionCount,
    unfitCount,
    incidentCount,
    apdCompliancePercent: apdPercent,
    averageFatigue: avgFatigue,
    readinessScore: readiness,
  };
}
