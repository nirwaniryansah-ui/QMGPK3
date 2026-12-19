import {
  AlertTriangle,
  BellRing,
  CheckCircle2,
  FileText,
  HeartPulse,
  MapPin,
  ShieldAlert,
  ShieldCheck,
  Siren,
} from 'lucide-react';
import {
  HAZARD_CATEGORIES,
  K3_DEFAULTS,
  type AnalyticsSummary,
  type UserProfile,
} from '../types';

interface Props {
  analytics: AnalyticsSummary;
  profile: UserProfile | null;
  fallbackName: string;
  isAdmin: boolean;
  unreadAlerts: number;
  onQuickAddHazard: () => void;
  onQuickAddCondition: () => void;
  onOpenAlerts: () => void;
  onOpenDocs: () => void;
  onOpenEmergency: () => void;
}

function matrixColor(score: number): { bg: string; color: string } {
  if (score >= 16) return { bg: '#fecaca', color: '#991b1b' };
  if (score >= 10) return { bg: '#fed7aa', color: '#9a3412' };
  if (score >= 5) return { bg: '#fef08a', color: '#854d0e' };
  return { bg: '#bbf7d0', color: '#166534' };
}

function ReadinessGauge({ score }: { score: number }) {
  const r = 42;
  const c = 2 * Math.PI * r;
  const pct = Math.max(0, Math.min(100, score));
  const stroke = pct >= 80 ? '#4ade80' : pct >= 60 ? '#fbbf24' : '#f87171';
  return (
    <div style={{ position: 'relative', width: 108, height: 108, flexShrink: 0 }}>
      <svg width="108" height="108" viewBox="0 0 108 108">
        <circle cx="54" cy="54" r={r} fill="none" stroke="rgba(255,255,255,0.18)" strokeWidth="10" />
        <circle
          cx="54"
          cy="54"
          r={r}
          fill="none"
          stroke={stroke}
          strokeWidth="10"
          strokeLinecap="round"
          strokeDasharray={c}
          strokeDashoffset={c * (1 - pct / 100)}
          transform="rotate(-90 54 54)"
        />
      </svg>
      <div
        style={{
          position: 'absolute',
          inset: 0,
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
        }}
      >
        <span className="mono" style={{ fontSize: 22, fontWeight: 800, color: '#fff' }}>
          {pct}
        </span>
        <span style={{ fontSize: 10, color: 'rgba(255,255,255,0.8)', fontWeight: 600 }}>
          SKOR K3
        </span>
      </div>
    </div>
  );
}

export function DashboardView({
  analytics,
  profile,
  fallbackName,
  isAdmin,
  unreadAlerts,
  onQuickAddHazard,
  onQuickAddCondition,
  onOpenAlerts,
  onOpenDocs,
  onOpenEmergency,
}: Props) {
  const displayName = profile?.fullName?.trim() || fallbackName || 'Tim K3 QM-GP';
  const statusText =
    analytics.readinessScore >= 80
      ? 'Status K3: Terkendali & Aman'
      : analytics.readinessScore >= 60
      ? 'Status K3: Perlu Pengawasan'
      : 'Status K3: Prioritas Mitigasi';

  const maxCat = Math.max(1, ...Object.values(analytics.hazardByCategory));
  const healthTotal =
    analytics.fitCount + analytics.attentionCount + analytics.unfitCount + analytics.incidentCount;
  const donutSegments = [
    { label: 'Fit Bekerja', count: analytics.fitCount, color: '#15803d' },
    { label: 'Perlu Perhatian', count: analytics.attentionCount, color: '#d97706' },
    { label: 'Tidak Fit', count: analytics.unfitCount, color: '#ea580c' },
    { label: 'Insiden Medis', count: analytics.incidentCount, color: '#dc2626' },
  ];

  let offset = 0;
  const donutR = 38;
  const donutC = 2 * Math.PI * donutR;

  return (
    <div>
      <div className="hero-card">
        <div className="hero-inner">
          <div>
            <span className="hero-pill">
              <ShieldCheck size={13} />
              {K3_DEFAULTS.COMPANY} • {K3_DEFAULTS.DIVISION} •{' '}
              {isAdmin ? 'PANTAU ADMIN' : 'SLAB BAJA'}
            </span>
            <h3>Halo, {displayName}</h3>
            <p>{K3_DEFAULTS.DEPARTMENT} • Kawasan IMIP</p>
            <div className="hero-status">{statusText}</div>
          </div>
          <ReadinessGauge score={analytics.readinessScore} />
        </div>
        <div className="hazard-stripe" />
      </div>

      <div className="quick-grid">
        <button className="btn btn-amber" style={{ padding: '13px 14px' }} onClick={onQuickAddHazard}>
          <AlertTriangle size={18} />
          Lapor Bahaya
        </button>
        <button className="btn btn-outline" style={{ padding: '13px 14px' }} onClick={onQuickAddCondition}>
          <HeartPulse size={18} />
          Cek Kondisi
        </button>
      </div>

      <div className="quick-banner-grid">
        <button className="quick-tile emergency" onClick={onOpenEmergency}>
          <Siren size={22} />
          <div>
            <div style={{ fontWeight: 800, fontSize: 13.5 }}>Darurat IMIP</div>
            <div style={{ fontSize: 11.5, opacity: 0.85 }}>Hotline 24 Jam</div>
          </div>
        </button>
        <button className="quick-tile docs" onClick={onOpenDocs}>
          <FileText size={22} />
          <div>
            <div style={{ fontWeight: 800, fontSize: 13.5 }}>Dokumen K3</div>
            <div style={{ fontSize: 11.5, opacity: 0.85 }}>SOP, JSA &amp; APD</div>
          </div>
        </button>
      </div>

      {unreadAlerts > 0 && (
        <div className="info-banner alert" onClick={onOpenAlerts}>
          <BellRing size={17} />
          <span style={{ flex: 1 }}>
            {unreadAlerts} notifikasi K3 real-time belum dibaca
          </span>
          <span style={{ fontWeight: 800 }}>Lihat →</span>
        </div>
      )}

      <div className="kpi-grid">
        <div className="kpi-card">
          <div className="kpi-label">
            <AlertTriangle size={15} color="#ea580c" />
            Temuan Bahaya
          </div>
          <div className="kpi-value">{analytics.totalHazards}</div>
          <div className="kpi-foot">
            {analytics.openHazards} terbuka • {analytics.resolvedHazards} selesai
          </div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">
            <ShieldAlert size={15} color="#dc2626" />
            Tinggi / Kritis
          </div>
          <div className="kpi-value">{analytics.criticalHighHazards}</div>
          <div className="kpi-foot">Aktif perlu mitigasi</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">
            <CheckCircle2 size={15} color="#15803d" />
            Kepatuhan APD
          </div>
          <div className="kpi-value">{analytics.apdCompliancePercent}%</div>
          <div className="kpi-foot">{analytics.totalConditions} laporan kondisi</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">
            <HeartPulse size={15} color="#0891b2" />
            Kelelahan
          </div>
          <div className="kpi-value">
            {analytics.totalConditions === 0 ? '-' : `${analytics.averageFatigue.toFixed(1)}/5`}
          </div>
          <div className="kpi-foot">{analytics.fitCount} karyawan fit</div>
        </div>
      </div>

      <div className="charts-grid">
        <div className="card">
          <h4 className="section-title">Matriks Risiko 5×5 (L × S)</h4>
          <p className="section-sub">Distribusi bahaya berdasarkan kemungkinan (L) dan keparahan (S).</p>
          <div className="matrix-grid">
            {[5, 4, 3, 2, 1].map((l) => (
              <div key={l} style={{ display: 'contents' }}>
                <div className="matrix-axis">L{l}</div>
                {[1, 2, 3, 4, 5].map((s) => {
                  const score = l * s;
                  const count = analytics.riskMatrixCounts[`${l}-${s}`] ?? 0;
                  const style = matrixColor(score);
                  return (
                    <div
                      key={`${l}-${s}`}
                      className="matrix-cell"
                      style={{
                        background: style.bg,
                        color: style.color,
                        opacity: count > 0 ? 1 : 0.45,
                        border: count > 0 ? `2px solid ${style.color}` : '1px solid transparent',
                      }}
                      title={`L${l} × S${s} = ${score} (${count} temuan)`}
                    >
                      {count > 0 ? count : ''}
                    </div>
                  );
                })}
              </div>
            ))}
            <div />
            {[1, 2, 3, 4, 5].map((s) => (
              <div key={s} className="matrix-axis">
                S{s}
              </div>
            ))}
          </div>
        </div>

        <div className="card">
          <h4 className="section-title">Kesehatan &amp; Kesiapan Karyawan</h4>
          <p className="section-sub">Ringkasan laporan kondisi harian lintas shift divisi QM-GP.</p>
          <div style={{ display: 'flex', alignItems: 'center', gap: 18, flexWrap: 'wrap' }}>
            <svg width="104" height="104" viewBox="0 0 104 104">
              <circle cx="52" cy="52" r={donutR} fill="none" stroke="#e2e8f0" strokeWidth="16" />
              {healthTotal > 0 &&
                donutSegments.map((seg) => {
                  if (seg.count === 0) return null;
                  const frac = seg.count / healthTotal;
                  const dash = frac * donutC;
                  const curOffset = offset;
                  offset += dash;
                  return (
                    <circle
                      key={seg.label}
                      cx="52"
                      cy="52"
                      r={donutR}
                      fill="none"
                      stroke={seg.color}
                      strokeWidth="16"
                      strokeDasharray={`${dash} ${donutC - dash}`}
                      strokeDashoffset={-curOffset}
                      transform="rotate(-90 52 52)"
                    />
                  );
                })}
              <text x="52" y="57" textAnchor="middle" fontSize="18" fontWeight="800" fill="#0e2238">
                {healthTotal}
              </text>
            </svg>
            <div style={{ flex: 1, display: 'flex', flexDirection: 'column', gap: 7, minWidth: 140 }}>
              {donutSegments.map((seg) => (
                <div key={seg.label} style={{ display: 'flex', alignItems: 'center', fontSize: 12.5 }}>
                  <span
                    style={{
                      width: 10,
                      height: 10,
                      borderRadius: 3,
                      background: seg.color,
                      marginRight: 8,
                    }}
                  />
                  <span style={{ flex: 1, color: '#334155' }}>{seg.label}</span>
                  <strong className="mono">{seg.count}</strong>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>

      <div className="charts-grid">
        <div className="card">
          <h4 className="section-title">Kategori Sumber Bahaya</h4>
          <p className="section-sub">Klasifikasi faktor bahaya di area pemeriksaan slab baja.</p>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 9 }}>
            {HAZARD_CATEGORIES.map((cat) => {
              const count = analytics.hazardByCategory[cat.value] ?? 0;
              return (
                <div key={cat.value} className="bar-row">
                  <div className="bar-label">{cat.label}</div>
                  <div className="bar-track">
                    <div
                      className="bar-fill"
                      style={{ width: `${count > 0 ? Math.max(6, (count / maxCat) * 100) : 0}%` }}
                    />
                  </div>
                  <strong className="mono" style={{ width: 24, textAlign: 'right' }}>
                    {count}
                  </strong>
                </div>
              );
            })}
          </div>
        </div>

        <div className="card">
          <h4 className="section-title">Lokasi Temuan Terbanyak</h4>
          <p className="section-sub">Prioritas inspeksi K3 berdasarkan jumlah laporan per zona.</p>
          {analytics.hazardByLocation.length === 0 ? (
            <p style={{ fontSize: 13, color: '#64748b', margin: 0 }}>
              Belum ada data lokasi temuan bahaya. Kirim laporan pertama untuk memantau zona risiko.
            </p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              {analytics.hazardByLocation.slice(0, 6).map(([zone, count], idx) => (
                <div
                  key={zone}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 8,
                    background: '#f8fafc',
                    padding: '9px 11px',
                    borderRadius: 8,
                  }}
                >
                  <MapPin size={16} color={idx === 0 ? '#ea580c' : '#0891b2'} />
                  <span style={{ flex: 1, fontSize: 13, fontWeight: 600 }}>{zone}</span>
                  <span className="badge cyan mono">{count}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
