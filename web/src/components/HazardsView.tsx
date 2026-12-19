import { useState } from 'react';
import {
  CheckCircle2,
  MapPin,
  Plus,
  Share2,
  Shield,
  Trash2,
  X,
} from 'lucide-react';
import {
  HAZARD_CATEGORIES,
  HAZARD_STATUSES,
  K3_DEFAULTS,
  computeRiskLevel,
  formatShortDate,
  hazardCategoryLabel,
  hazardStatusLabel,
  riskLabel,
  type HazardCategory,
  type HazardReport,
  type HazardStatus,
  type RiskLevel,
} from '../types';

function riskBadgeClass(level: RiskLevel): string {
  if (level === 'KRITIS') return 'critical';
  if (level === 'TINGGI') return 'high';
  if (level === 'SEDANG') return 'medium';
  return 'low';
}

interface Props {
  hazards: HazardReport[];
  isAdmin: boolean;
  loading: boolean;
  defaultReporterName: string;
  defaultReporterNik: string;
  showCreateModal: boolean;
  onOpenCreate: () => void;
  onCloseCreate: () => void;
  onSubmitHazard: (data: {
    locationZone: string;
    specificSpot: string;
    category: HazardCategory;
    title: string;
    description: string;
    likelihood: number;
    severity: number;
    controlMeasure: string;
  }) => Promise<boolean>;
  onUpdateStatus: (id: string, status: HazardStatus, controlMeasure: string) => Promise<void>;
  onDelete: (id: string) => Promise<void>;
  onForward: (report: HazardReport) => void;
}

export function HazardsView({
  hazards,
  isAdmin,
  loading,
  defaultReporterName,
  defaultReporterNik,
  showCreateModal,
  onOpenCreate,
  onCloseCreate,
  onSubmitHazard,
  onUpdateStatus,
  onDelete,
  onForward,
}: Props) {
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState<HazardStatus | null>(null);
  const [editing, setEditing] = useState<HazardReport | null>(null);
  const [editStatus, setEditStatus] = useState<HazardStatus>('DALAM_PENANGANAN');
  const [editControl, setEditControl] = useState('');

  // Form state
  const [loc, setLoc] = useState<string>(K3_DEFAULTS.WORK_LOCATIONS[0]);
  const [spot, setSpot] = useState('');
  const [category, setCategory] = useState<HazardCategory>('FISIK');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [likelihood, setLikelihood] = useState(3);
  const [severity, setSeverity] = useState(3);
  const [control, setControl] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const filtered = hazards.filter((h) => {
    const matchStatus = !statusFilter || h.status === statusFilter;
    const q = search.trim().toLowerCase();
    const matchSearch =
      !q ||
      h.title.toLowerCase().includes(q) ||
      h.locationZone.toLowerCase().includes(q) ||
      h.specificSpot.toLowerCase().includes(q) ||
      hazardCategoryLabel(h.hazardCategory).toLowerCase().includes(q);
    return matchStatus && matchSearch;
  });

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    const ok = await onSubmitHazard({
      locationZone: loc,
      specificSpot: spot,
      category,
      title,
      description,
      likelihood,
      severity,
      controlMeasure: control,
    });
    setSubmitting(false);
    if (ok) {
      setSpot('');
      setTitle('');
      setDescription('');
      setControl('');
      setLikelihood(3);
      setSeverity(3);
      onCloseCreate();
    }
  };

  const liveRiskLevel = computeRiskLevel(likelihood, severity);

  return (
    <div>
      <div className={`info-banner ${isAdmin ? 'admin' : 'employee'}`}>
        {isAdmin ? <Shield size={16} /> : <Share2 size={16} />}
        <span>
          {isAdmin
            ? 'Mode Pantau Admin • Menerima seluruh laporan sumber bahaya divisi QM-GP secara real-time'
            : 'Laporan otomatis masuk ke panel Admin K3. Gunakan tombol Teruskan untuk mengirim lewat WhatsApp.'}
        </span>
      </div>

      <div className="toolbar">
        <input
          className="search-input"
          placeholder="Cari bahaya, zona lokasi, atau kategori..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <button className="btn btn-amber" onClick={onOpenCreate}>
          <Plus size={17} />
          Lapor Bahaya
        </button>
      </div>

      <div className="chip-row">
        <button
          className={`chip ${statusFilter === null ? 'active' : ''}`}
          onClick={() => setStatusFilter(null)}
        >
          Semua ({hazards.length})
        </button>
        {HAZARD_STATUSES.map((st) => (
          <button
            key={st.value}
            className={`chip ${statusFilter === st.value ? 'active' : ''}`}
            onClick={() => setStatusFilter(statusFilter === st.value ? null : st.value)}
          >
            {st.label}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="empty-state">Memuat laporan bahaya...</div>
      ) : filtered.length === 0 ? (
        <div className="card empty-state">
          <h4>{hazards.length === 0 ? 'Belum Ada Temuan Bahaya' : 'Tidak Ada Hasil Filter'}</h4>
          <p>Laporkan potensi bahaya di zona kerja QM-GP agar segera dimitigasi.</p>
          {hazards.length === 0 && (
            <button className="btn btn-amber" onClick={onOpenCreate}>
              <Plus size={16} /> Laporkan Bahaya Pertama
            </button>
          )}
        </div>
      ) : (
        <div className="list-stack">
          {filtered.map((report) => (
            <div key={report.id} className="item-card">
              <div className="item-head">
                <span className={`badge ${riskBadgeClass(report.riskLevel)}`}>
                  {riskLabel(report.riskLevel).toUpperCase()} • SKOR {report.riskScore}
                </span>
                <span className={`badge ${report.status === 'SELESAI' ? 'low' : 'neutral'}`}>
                  {hazardStatusLabel(report.status)}
                </span>
              </div>
              <h4 className="item-title">{report.title}</h4>
              <p className="item-desc">{report.description}</p>
              <div className="item-meta">
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                  <MapPin size={14} color="#0891b2" />
                  {report.locationZone} • {report.specificSpot}
                </span>
                <span className="badge cyan">{hazardCategoryLabel(report.hazardCategory)}</span>
                <span>{formatShortDate(report.createdAt)}</span>
              </div>
              {isAdmin && (
                <div style={{ fontSize: 12, color: '#0e7490', fontWeight: 600 }}>
                  Pelapor: {report.reporterName} ({report.reporterNik})
                </div>
              )}
              {report.controlMeasure && (
                <div className="item-note">
                  <strong>Mitigasi:</strong> {report.controlMeasure}
                </div>
              )}
              <div className="item-foot">
                {report.status !== 'SELESAI' || isAdmin ? (
                  <button
                    className="btn btn-ghost"
                    onClick={() => {
                      setEditing(report);
                      setEditStatus(
                        report.status === 'TERBUKA' ? 'DALAM_PENANGANAN' : 'SELESAI'
                      );
                      setEditControl(report.controlMeasure);
                    }}
                  >
                    <CheckCircle2 size={16} />
                    Tindak Lanjut
                  </button>
                ) : (
                  <span style={{ fontSize: 12, color: '#64748b' }}>Mitigasi selesai &amp; terkunci</span>
                )}
                <div style={{ display: 'flex', gap: 4 }}>
                  <button className="icon-btn" title="Teruskan via WhatsApp" onClick={() => onForward(report)}>
                    <Share2 size={17} color="#0891b2" />
                  </button>
                  <button
                    className="icon-btn"
                    title="Hapus laporan"
                    onClick={() => {
                      if (window.confirm(`Hapus laporan "${report.title}"?`)) {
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
              <h3>Laporkan Sumber Bahaya</h3>
              <button type="button" className="icon-btn" onClick={onCloseCreate}>
                <X size={20} />
              </button>
            </div>
            <div className="modal-body">
              <div style={{ fontSize: 12, color: '#64748b' }}>
                Pelapor: <strong>{defaultReporterName}</strong> ({defaultReporterNik || 'TTRI-QM'})
              </div>
              <div className="form-grid-2">
                <div className="field">
                  <label>Zona Lokasi Kerja</label>
                  <select value={loc} onChange={(e) => setLoc(e.target.value)}>
                    {K3_DEFAULTS.WORK_LOCATIONS.map((z) => (
                      <option key={z} value={z}>
                        {z}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="field">
                  <label>Kategori Bahaya</label>
                  <select
                    value={category}
                    onChange={(e) => setCategory(e.target.value as HazardCategory)}
                  >
                    {HAZARD_CATEGORIES.map((c) => (
                      <option key={c.value} value={c.value}>
                        {c.label}
                      </option>
                    ))}
                  </select>
                </div>
              </div>
              <div className="field">
                <label>Titik Lokasi Spesifik</label>
                <input
                  required
                  minLength={2}
                  maxLength={120}
                  value={spot}
                  onChange={(e) => setSpot(e.target.value)}
                  placeholder="Contoh: Jalur crane bay 2, dekat grinding table"
                />
              </div>
              <div className="field">
                <label>Judul Temuan Bahaya</label>
                <input
                  required
                  minLength={3}
                  maxLength={120}
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder="Contoh: Kabel power terkelupas dekat genangan air"
                />
              </div>
              <div className="field">
                <label>Deskripsi Bahaya</label>
                <textarea
                  required
                  minLength={5}
                  maxLength={1000}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Jelaskan kondisi tidak aman atau tindakan berbahaya yang ditemukan..."
                />
              </div>
              <div className="form-grid-2">
                <div className="field">
                  <label>Kemungkinan (L): {likelihood}</label>
                  <input
                    type="range"
                    min={1}
                    max={5}
                    value={likelihood}
                    onChange={(e) => setLikelihood(Number(e.target.value))}
                  />
                </div>
                <div className="field">
                  <label>Keparahan (S): {severity}</label>
                  <input
                    type="range"
                    min={1}
                    max={5}
                    value={severity}
                    onChange={(e) => setSeverity(Number(e.target.value))}
                  />
                </div>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <span style={{ fontSize: 12.5, fontWeight: 600 }}>Estimasi Risiko Otomatis (L × S)</span>
                <span className={`badge ${riskBadgeClass(liveRiskLevel)}`}>
                  {riskLabel(liveRiskLevel).toUpperCase()} • SKOR {likelihood * severity}
                </span>
              </div>
              <div className="field">
                <label>Usulan Pengendalian / Mitigasi Awal (Opsional)</label>
                <textarea
                  maxLength={600}
                  value={control}
                  onChange={(e) => setControl(e.target.value)}
                  placeholder="Pasang barikade, matikan panel sementara, lapor teknisi..."
                />
              </div>
            </div>
            <div className="modal-footer">
              <button type="button" className="btn btn-outline" onClick={onCloseCreate}>
                Batal
              </button>
              <button type="submit" className="btn btn-amber" disabled={submitting}>
                {submitting ? 'Mengirim...' : 'Kirim Laporan'}
              </button>
            </div>
          </form>
        </div>
      )}

      {editing && (
        <div className="modal-backdrop" onClick={() => setEditing(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>Perbarui Status Mitigasi</h3>
              <button className="icon-btn" onClick={() => setEditing(null)}>
                <X size={20} />
              </button>
            </div>
            <div className="modal-body">
              <div style={{ fontWeight: 700 }}>{editing.title}</div>
              <div className="chip-row" style={{ marginBottom: 0 }}>
                {(['DALAM_PENANGANAN', 'SELESAI'] as HazardStatus[]).map((st) => (
                  <button
                    key={st}
                    type="button"
                    className={`chip ${editStatus === st ? 'active' : ''}`}
                    onClick={() => setEditStatus(st)}
                  >
                    {hazardStatusLabel(st)}
                  </button>
                ))}
              </div>
              <div className="field">
                <label>Tindakan Pengendalian / Hasil</label>
                <textarea
                  value={editControl}
                  onChange={(e) => setEditControl(e.target.value.slice(0, 600))}
                />
              </div>
            </div>
            <div className="modal-footer">
              <button className="btn btn-outline" onClick={() => setEditing(null)}>
                Batal
              </button>
              <button
                className="btn btn-primary"
                onClick={async () => {
                  await onUpdateStatus(editing.id, editStatus, editControl);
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
