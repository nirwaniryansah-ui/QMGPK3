import { Copy, Phone, Send, Siren } from 'lucide-react';
import { IMIP_DEPARTMENT_CONTACTS, IMIP_HOTLINE_24H } from '../emergencyDirectory';
import { buildWhatsAppUrl } from '../shareHelper';
import type { EmergencyContactGroup } from '../types';

interface Props {
  onToast: (msg: string) => void;
}

export function EmergencyView({ onToast }: Props) {
  const copy = async (phone: string) => {
    try {
      await navigator.clipboard.writeText(phone);
      onToast(`Nomor ${phone} disalin.`);
    } catch {
      onToast('Gagal menyalin nomor.');
    }
  };

  const renderGroup = (group: EmergencyContactGroup, isHotline: boolean) => (
    <div key={group.title} className="card" style={{ marginBottom: 12 }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 10 }}>
        <div>
          <h4 className="section-title" style={{ color: isHotline ? '#dc2626' : '#0e2238' }}>
            {group.title}
          </h4>
          <div style={{ fontSize: 12, color: '#64748b' }}>{group.subtitle}</div>
        </div>
        <span className={`badge ${isHotline ? 'critical' : 'cyan'}`}>{group.badge}</span>
      </div>
      <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
        {group.contacts.map((c) => (
          <div key={`${group.badge}-${c.name}-${c.phoneDisplay}`} className="contact-row">
            <div style={{ minWidth: 0 }}>
              <div className="contact-name">{c.name}</div>
              <div className="contact-meta">
                {c.role} • {c.note}
              </div>
              <div className="mono" style={{ fontSize: 13.5, fontWeight: 700, color: isHotline ? '#dc2626' : '#0891b2', marginTop: 2 }}>
                {c.phoneDisplay}
              </div>
            </div>
            <div className="contact-actions">
              <button className="icon-btn" title="Salin nomor" onClick={() => copy(c.phoneDisplay)}>
                <Copy size={17} color="#475569" />
              </button>
              <a
                className="icon-btn"
                title="WhatsApp"
                href={buildWhatsAppUrl(c.phoneDisplay, 'Halo, saya dari Divisi QM-GP PT. TTRI memerlukan bantuan K3.')}
                target="_blank"
                rel="noreferrer"
              >
                <Send size={17} color="#15803d" />
              </a>
              <a
                className="btn"
                style={{
                  background: isHotline ? '#dc2626' : '#0891b2',
                  color: '#fff',
                  padding: '8px 12px',
                  fontSize: 12.5,
                }}
                href={`tel:${c.phoneDisplay.replace(/[^0-9+]/g, '')}`}
              >
                <Phone size={15} />
                Panggil
              </a>
            </div>
          </div>
        ))}
      </div>
    </div>
  );

  return (
    <div>
      <div
        className="hero-card"
        style={{ background: 'linear-gradient(120deg, #991b1b 0%, #dc2626 100%)' }}
      >
        <div className="hero-inner" style={{ padding: 18 }}>
          <div>
            <span className="hero-pill">
              <Siren size={13} />
              HOTLINE DARURAT KAWASAN IMIP
            </span>
            <h3 style={{ fontSize: 20, marginTop: 8 }}>Siaga 24 Jam • PT. TTRI QM-GP</h3>
            <p>Ketuk Panggil untuk langsung menghubungi nomor darurat atau kirim pesan WhatsApp.</p>
          </div>
        </div>
        <div className="hazard-stripe" />
      </div>

      <h3 style={{ fontSize: 14, color: '#dc2626', margin: '14px 0 8px' }}>
        Layanan Darurat 24 Jam Kawasan IMIP
      </h3>
      {IMIP_HOTLINE_24H.map((g) => renderGroup(g, true))}

      <h3 style={{ fontSize: 14, color: '#0e2238', margin: '18px 0 8px' }}>
        Kontak Departemen &amp; Divisi QM-GP PT. TTRI
      </h3>
      {IMIP_DEPARTMENT_CONTACTS.map((g) => renderGroup(g, false))}
    </div>
  );
}
