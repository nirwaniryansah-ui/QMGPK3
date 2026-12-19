import {
  K3_DEFAULTS,
  formatTimestamp,
  hazardCategoryLabel,
  hazardStatusLabel,
  healthLabel,
  riskLabel,
  shiftLabel,
  conditionStatusLabel,
  type EmployeeCondition,
  type ForwardReportPayload,
  type HazardReport,
  type SafetyNotification,
} from './types';

export function toWhatsAppNumber(phoneDisplay: string): string {
  const digits = phoneDisplay.replace(/[^0-9]/g, '');
  if (digits.startsWith('62')) return digits;
  if (digits.startsWith('0')) return `62${digits.slice(1)}`;
  return digits;
}

export function buildWhatsAppUrl(phoneDisplay: string, message: string): string {
  return `https://wa.me/${toWhatsAppNumber(phoneDisplay)}?text=${encodeURIComponent(message)}`;
}

export function buildWhatsAppPickerUrl(message: string): string {
  return `https://wa.me/?text=${encodeURIComponent(message)}`;
}

export function hazardToPayload(
  report: HazardReport,
  wasJustSubmitted = false
): ForwardReportPayload {
  const isUrgent = report.riskLevel === 'KRITIS' || report.riskLevel === 'TINGGI';
  const lines = [
    '*LAPORAN SUMBER BAHAYA K3 QM-GP*',
    `${K3_DEFAULTS.COMPANY} • ${K3_DEFAULTS.DEPARTMENT}`,
    '────────────────────',
    `Judul: ${report.title}`,
    `Tingkat Risiko: ${riskLabel(report.riskLevel).toUpperCase()} (Skor ${report.riskScore})`,
    `Status: ${hazardStatusLabel(report.status)}`,
    `Kategori: ${hazardCategoryLabel(report.hazardCategory)}`,
    `Zona Kerja: ${report.locationZone}`,
    `Titik Spesifik: ${report.specificSpot}`,
    `Pelapor: ${report.reporterName} (${report.reporterNik})`,
    `Waktu: ${formatTimestamp(report.createdAt)}`,
    '',
    'Deskripsi:',
    report.description,
  ];
  if (report.controlMeasure.trim()) {
    lines.push('', 'Mitigasi / Pengendalian:', report.controlMeasure);
  }
  lines.push('────────────────────', 'Dikirim melalui K3 QM-GP Web');
  return {
    title: report.title,
    subtitle: `${riskLabel(report.riskLevel)} • ${report.locationZone}`,
    messageBody: lines.join('\n'),
    isEmergencyPriority: isUrgent,
    wasJustSubmitted,
  };
}

export function conditionToPayload(
  report: EmployeeCondition,
  wasJustSubmitted = false
): ForwardReportPayload {
  const isUrgent =
    report.healthStatus === 'INSIDEN_MEDIS' || report.healthStatus === 'TIDAK_FIT';
  const lines = [
    '*LAPORAN KONDISI KARYAWAN K3 QM-GP*',
    `${K3_DEFAULTS.COMPANY} • ${K3_DEFAULTS.DEPARTMENT}`,
    '────────────────────',
    `Nama: ${report.employeeName} (${report.employeeNik})`,
    `Status Kesehatan: ${healthLabel(report.healthStatus).toUpperCase()}`,
    `Status Tindak Lanjut: ${conditionStatusLabel(report.status)}`,
    `Zona Kerja: ${report.locationZone}`,
    `Shift: ${shiftLabel(report.shift)}`,
    `Tingkat Kelelahan: ${report.fatigueLevel}/5`,
    `Kepatuhan APD: ${report.apdCompliant ? 'Lengkap' : 'TIDAK LENGKAP'}`,
    `Waktu: ${formatTimestamp(report.createdAt)}`,
  ];
  if (report.symptoms.trim()) {
    lines.push('', 'Keluhan / Gejala:', report.symptoms);
  }
  if (report.actionTaken.trim()) {
    lines.push('', 'Tindakan yang Diambil:', report.actionTaken);
  }
  lines.push('────────────────────', 'Dikirim melalui K3 QM-GP Web');
  return {
    title: `${report.employeeName} (${healthLabel(report.healthStatus)})`,
    subtitle: `${report.locationZone} • ${shiftLabel(report.shift)}`,
    messageBody: lines.join('\n'),
    isEmergencyPriority: isUrgent,
    wasJustSubmitted,
  };
}

export function notificationToPayload(n: SafetyNotification): ForwardReportPayload {
  const lines = [
    `*PERINGATAN K3 QM-GP (${n.severity})*`,
    `${K3_DEFAULTS.COMPANY} • ${K3_DEFAULTS.DEPARTMENT}`,
    '────────────────────',
    n.title,
    n.message,
    `Zona: ${n.locationZone}`,
    `Waktu: ${formatTimestamp(n.createdAt)}`,
    '────────────────────',
    'Dikirim melalui K3 QM-GP Web',
  ];
  return {
    title: n.title,
    subtitle: `${n.severity} • ${n.locationZone}`,
    messageBody: lines.join('\n'),
    isEmergencyPriority: n.severity === 'KRITIS',
    wasJustSubmitted: false,
  };
}
