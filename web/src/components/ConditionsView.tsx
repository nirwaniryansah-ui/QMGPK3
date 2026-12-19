import { useState } from 'react';
import {
  CheckCircle2,
  Clock,
  MapPin,
  Plus,
  Share2,
  Shield,
  ShieldCheck,
  Trash2,
  X,
} from 'lucide-react';
import {
  CONDITION_STATUSES,
  HEALTH_STATUSES,
  K3_DEFAULTS,
  WORK_SHIFTS,
  conditionStatusLabel,
  formatShortDate,
  healthLabel,
  shiftLabel,
  type ConditionStatus,
  type EmployeeCondition,
  type HealthStatus,
  type WorkShift,
} from '../types';

function healthBadgeClass(health: HealthStatus): string {
  if (health === 'INSIDEN_MEDIS') return 'critical';
  if (health === 'TIDAK_FIT') return 'high';
  if (health === 'PERLU_PERHATIAN') return 'medium';
  return 'low';
}

interface Props {
  conditions: EmployeeCondition[];
  isAdmin: boolean;
  loading: boolean;
  defaultName: string;
  defaultNik: string;
  showCreateModal: boolean;
  onOpenCreate: () => void;
  onCloseCreate: () => void;
  onSubmitCondition: (data: {
    employeeName: string;
    employeeNik: string;
    locationZone: string;
    shift: WorkShift;
    healthStatus: HealthStatus;
    fatigueLevel: number;
    apdCompliant: boolean;
    symptoms: string;
    actionTaken: string;
  }) => Promise<boolean>;
  onUpdateCondition: (
    id: string,
    status: ConditionStatus,
    health: HealthStatus,
    actionTaken: string
  ) => Promise<void>;
  onDelete: (id: string) => Promise<void>;
  onForward: (report: EmployeeCondition) => void;
}

export function ConditionsView({
  conditions,
  isAdmin,
  loading,
  defaultName,
  defaultNik,
  showCreateModal,
  onOpenCreate,
  onCloseCreate,
  onSubmitCondition,
  onUpdateCondition,
  onDelete,
  onForward,
}: Props) {
  const [filter, setFilter] = useState<HealthStatus | null>(null);
  const [editing, setEditing] = useState<EmployeeCondition | null>(null);
  const [editStatus, setEditStatus] = useState<ConditionStatus>('DITINDAKLANJUTI');
  const [editHealth, setEditHealth] = useState<HealthStatus>('FIT_BEKERJA');
  const [editAction, setEditAction] = useState('');

  // Form
  const [name, setName] = useState(defaultName);
  const [nik, setNik] = useState(defaultNik);
  const [loc, setLoc] = useState<string>(K3_DEFAULTS.WORK_LOCATIONS[0]);
  const [shift, setShift] = useState<WorkShift>('SHIFT_1');
  const [health, setHealth] = useState<HealthStatus>('FIT_BEKERJA');
  const [fatigue, setFatigue] = useState(2);
  const [apd, setApd] = useState(true);
  const [symptoms, setSymptoms] = useState('');
  const [actionTaken, setActionTaken] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const filtered = conditions.filter((c) => !filter || c.healthStatus === filter);

  const handleOpenCreate = () => {
    setName(defaultName);
    setNik(defaultNik);
    onOpenCreate();
  };

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    const ok = await onSubmitCondition({
      employeeName: name,
      employeeNik: nik || 'TTRI-QM',
      locationZone: loc,
      shift,
      healthStatus: health,
      fatigueLevel: fatigue,
      apdCompliant: apd,
      symptoms,
      actionTaken,
    });
    setSubmitting(false);
    if (ok) {
      setSymptoms('');
      setActionTaken('');
      setFatigue(2);
      setApd(true);
      setHealth('FIT_BEKERJA');
      onCloseCreate();
    }
  };

  return (
    <div>
      <div className={`info-banner ${isAdmin ? 'admin' : 'employee'}`}>
        {isAdmin ? <Shield size={16} /> : <Share2 size={16} />}
        <span>
          {isAdmin
            ? 'Mode Pantau Admin • Menerima seluruh laporan kondisi karyawan QM-GP'
            : 'Data otomatis masuk ke panel Admin K3. Gunakan tombol Teruskan untuk kirim via WhatsApp.'}
        </span>
      </div>

      <div className="toolbar">
        <div className="chip-row" style={{ marginBottom: 0 }}>
          <button className={`chip ${filter === null ? 'active' : ''}`} onClick={() => setFilter(null)}>
            Semua ({conditions.length})
          </button>
          {HEALTH_STATUSES.map((h) => (
            <button
              key={h.value}
              className={`chip ${filter === h.value ? 'active' : ''}`}
              onClick={() => setFilter(filter === h.value ? null : h.value)}
            >
              {h.label}
            </button>
          ))}
        </div>
        <button className="btn btn-primary" onClick={handleOpenCreate}>
          <Plus size={17} />
          Cek Kondisi
        </button>
      </div>

      {loading ? (
        <div className="empty-state">Memuat laporan kondisi...</div>
      ) : filtered.length === 0 ? (
        <div className="card empty-state">
          <h4>Belum Ada Laporan Kondisi</h4>
          <p>Catat kesiapan kerja, tingkat kelelahan, dan kepatuhan APD karyawan di setiap shift.</p>
          <button className="btn btn-primary" onClick={handleOpenCreate}>
            <Plus size={16} /> Laporkan Kondisi
          </button>
        </div>
      ) : (
        <div className="list-stack">
          {filtered.map((report) => (
            <div key={report.id} className="item-card">
              <div className="item-head">
                <span className={`badge ${healthBadgeClass(report.healthStatus)}`}>
                  {healthLabel(report.healthStatus).toUpperCase()}
                </span>
                <span className={`badge ${report.status === 'SELESAI' ? 'low' : 'neutral'}`}>
                  {conditionStatusLabel(report.status)}
                </span>
              </div>
              <div>
                <h4 className="item-title">{report.employeeName}</h4>
                <div style={{ fontSize: 12, color: '#64748b' }}>NIK: {report.employeeNik}</div>
              </div>
              <div className="item-meta">
                <span className={`badge ${report.apdCompliant ? 'low' : 'high'}`}>
                  <ShieldCheck size={12} />
                  {report.apdCompliant ? 'APD Lengkap' : 'APD Kurang'}
                </span>
                <span>Kelelahan: <strong>{report.fatigueLevel}/5</strong></span>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                  <MapPin size={14} color="#0891b2" />
                  {report.locationZone}
                </span>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                  <Clock size={14} />
                  {shiftLabel(report.shift)}
                </span>
                <span>{formatShortDate(report.createdAt)}</span>
              </div>
              {report.symptoms && (
                <p className="item-desc">
                  <strong>Keluhan:</strong> {report.symptoms}
                </p>
              )}
              {report.actionTaken && (
                <div className="item-note">
                  <strong>Tindak lanjut:</strong> {report.actionTaken}
                </div>
              )}
              <div className="item-foot">
                {report.status !== 'SELESAI' || isAdmin ? (
                  <button
                    className="btn btn-ghost"
                    onClick={() => {
                      setEditing(report);
                      setEditStatus(
                        report.status === 'TERCATAT' ? 'DITINDAKLANJUTI' : 'SELESAI'
                      );
                      setEditHealth(report.healthStatus);
                      setEditAction(report.actionTaken);
                    }}
                  >
                    <CheckCircle2 size={16} />
                    Update Status
                  </button>
                ) : (
                  <span style={{ fontSize: 12, color: '#64748b' }}>Selesai &amp; terverifikasi</span>
                )}
                <div style={{ display: 'flex', gap: 4 }}>
                  <button className="icon-btn" title="Teruskan via WhatsApp" onClick={() => onForward(report)}>
                    <Share2 size={17} color="#0891b2" />
                  </button>
                  <button
                    className="icon-btn"
                    title="Hapus laporan"
                    onClick={() => {
                      if (window.confirm(`Hapus laporan atas nama ${report.employeeName}?`)) {
                        onDelete(report.id);
                      }
                    }}
                  >
                    <Trash2 size={17} color="#dc2626" />
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {showCreateModal && (
        <div className="modal-backdrop" onClick={onCloseCreate}>
          <form className="modal" onClick={(e) => e.stopPropagation()} onSubmit={handleCreate}>
            <div className="modal-header">
              <h3>Laporan Kondisi Karyawan</h3>
              <button type="button" className="icon-btn" onClick={onCloseCreate}>
                <X size={20} />
              </button>
            </div>
            <div className="modal-body">
              <div className="form-grid-2">
                <div className="field">
                  <label>Nama Karyawan</label>
                  <input required minLength={2} value={name} onChange={(e) => setName(e.target.value)} />
                </div>
                <div className="field">
                  <label>NIK</label>
                  <input value={nik} onChange={(e) => setNik(e.target.value)} placeholder="TTRI-QM" />
                </div>
              </div>
              <div className="form-grid-2">
                <div className="field">
                  <label>Zona Lokasi Kerja</label>
                  <select value={loc} onChange={(e) => setLoc(e.target.value)}>
                    {K3_DEFAULTS.WORK_LOCATIONS.map((z) => (
                      <option key={z} value={z}>{z}</option>
                    ))}
                  </select>
                </div>
                <div className="field">
                  <label>Shift Kerja</label>
                  <select value={shift} onChange={(e) => setShift(e.target.value as WorkShift)}>
                    {WORK_SHIFTS.map((s) => (
                      <option key={s.value} value={s.value}>{s.label}</option>
                    ))}
                  </select>
                </div>
              </div>
              <div className="field">
                <label>Status Kesehatan</label>
                <select value={health} onChange={(e) => setHealth(e.target.value as HealthStatus)}>
                  {HEALTH_STATUSES.map((h) => (
                    <option key={h.value} value={h.value}>{h.label}</option>
                  ))}
                </select>
              </div>
              <div className="form-grid-2" style={{ alignItems: 'center' }}>
                <div className="field">
                  <label>Tingkat Kelelahan: {fatigue}/5</label>
                  <input
                    type="range"
                    min={1}
                    max={5}
                    value={fatigue}
                    onChange={(e) => setFatigue(Number(e.target.value))}
                  />
                </div>
                <label style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 13.5, fontWeight: 700, cursor: 'pointer', marginTop: 14 }}>
                  <input
                    type="checkbox"
                    checked={apd}
                    onChange={(e) => setApd(e.target.checked)}
                    style={{ width: 18, height: 18 }}
                  />
                  APD Lengkap &amp; Sesuai
                </label>
              </div>
              <div className="field">
                <label>Keluhan / Gejala (Opsional)</label>
                <textarea value={symptoms} onChange={(e) => setSymptoms(e.target.value.slice(0, 500))} />
              </div>
              <div className="field">
                <label>Tindakan yang Diambil (Opsional)</label>
                <textarea value={actionTaken} onChange={(e) => setActionTaken(e.target.value.slice(0, 500))} />
              </div>
            </div>
            <div className="modal-footer">
              <button type="button" className="btn btn-outline" onClick={onCloseCreate}>Batal</button>
              <button type="submit" className="btn btn-primary" disabled={submitting}>
                {submitting ? 'Menyimpan...' : 'Simpan Laporan'}
              </button>
            </div>
          </form>
        </div>
      )}

      {editing && (
        <div className="modal-backdrop" onClick={() => setEditing(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>Tindak Lanjut Kondisi</h3>
              <button className="icon-btn" onClick={() => setEditing(null)}><X size={20} /></button>
            </div>
            <div className="modal-body">
              <div style={{ fontWeight: 700 }}>{editing.employeeName} ({editing.employeeNik})</div>
              <div className="chip-row" style={{ marginBottom: 0 }}>
                {CONDITION_STATUSES.filter((c) => c.value !== 'TERCATAT').map((st) => (
                  <button
                    key={st.value}
                    className={`chip ${editStatus === st.value ? 'active' : ''}`}
                    onClick={() => setEditStatus(st.value)}
                  >
                    {st.label}
                  </button>
                ))}
              </div>
              <div className="field">
                <label>Status Kesehatan Terbaru</label>
                <select value={editHealth} onChange={(e) => setEditHealth(e.target.value as HealthStatus)}>
                  {HEALTH_STATUSES.map((h) => (
                    <option key={h.value} value={h.value}>{h.label}</option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Catatan Penanganan</label>
                <textarea value={editAction} onChange={(e) => setEditAction(e.target.value.slice(0, 500))} />
              </div>
            </div>
            <div className="modal-footer">
              <button className="btn btn-outline" onClick={() => setEditing(null)}>Batal</button>
              <button
                className="btn btn-primary"
                onClick={async () => {
                  await onUpdateCondition(editing.id, editStatus, editHealth, editAction);
                  setEditing(null);
                }}
              >
                Simpan
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
