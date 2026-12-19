import { CheckCircle2, Copy, Phone, Send, Share2, X } from 'lucide-react';
import { IMIP_DEPARTMENT_CONTACTS, IMIP_HOTLINE_24H } from '../emergencyDirectory';
import { buildWhatsAppPickerUrl, buildWhatsAppUrl } from '../shareHelper';
import type { ForwardReportPayload } from '../types';

interface Props {
  payload: ForwardReportPayload;
  onClose: () => void;
  onToast: (msg: string) => void;
}

export function ForwardModal({ payload, onClose, onToast }: Props) {
  const orderedGroups = payload.isEmergencyPriority
    ? [...IMIP_HOTLINE_24H, ...IMIP_DEPARTMENT_CONTACTS]
    : [
        ...IMIP_DEPARTMENT_CONTACTS.filter((g) => g.badge === 'QM-GP'),
        ...IMIP_DEPARTMENT_CONTACTS.filter((g) => g.badge !== 'QM-GP'),
        ...IMIP_HOTLINE_24H,
      ];

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(payload.messageBody);
      onToast('Ringkasan laporan disalin.');
    } catch {
      onToast('Gagal menyalin teks.');
    }
  };

  const handleNativeShare = async () => {
    if (navigator.share) {
      try {
        await navigator.share({ title: payload.title, text: payload.messageBody });
      } catch {
        // cancelled
      }
    } else {
      await handleCopy();
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <div>
            <h3>Teruskan ke Pihak Terkait</h3>
            <div style={{ fontSize: 12, color: '#64748b' }}>
              {payload.title} • {payload.subtitle}
            </div>
          </div>
          <button className="icon-btn" onClick={onClose}>
            <X size={20} />
          </button>
        </div>
        <div className="modal-body">
          {payload.wasJustSubmitted && (
            <div className="info-banner success" style={{ marginBottom: 0 }}>
              <CheckCircle2 size={18} />
              <span>
                Tersimpan di database &amp; masuk ke panel Admin. Teruskan lewat WhatsApp/Telepon agar segera ditindaklanjuti.
              </span>
            </div>
          )}

          {payload.isEmergencyPriority && (
            <div className="info-banner danger" style={{ marginBottom: 0 }}>
              Prioritas Tinggi/Kritis — disarankan segera menghubungi Hotline Darurat 24 Jam atau Supervisor QM-GP.
            </div>
          )}

          <div className="quick-grid" style={{ marginBottom: 0 }}>
            <a
              className="btn btn-wa"
              href={buildWhatsAppPickerUrl(payload.messageBody)}
              target="_blank"
              rel="noreferrer"
            >
              <Send size={16} />
              WhatsApp / Grup
            </a>
            <button className="btn btn-outline" onClick={handleNativeShare}>
              <Share2 size={16} />
              Bagikan Lainnya
            </button>
          </div>

          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 6 }}>
              <strong style={{ fontSize: 12.5 }}>Ringkasan Pesan</strong>
              <button className="btn btn-ghost" style={{ padding: '4px 8px', fontSize: 12 }} onClick={handleCopy}>
                <Copy size={14} /> Salin
              </button>
            </div>
            <pre className="pre-box">{payload.messageBody}</pre>
          </div>

          <div style={{ fontSize: 13.5, fontWeight: 800, color: '#0e2238' }}>
            Kirim Langsung ke Kontak Resmi
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
            {orderedGroups.map((group) => (
              <div key={group.title}>
                <div
                  style={{
                    fontSize: 11.5,
                    fontWeight: 800,
                    color: group.badge.includes('24') || group.badge.includes('GAS') ? '#dc2626' : '#0891b2',
                    marginBottom: 5,
                  }}
                >
                  {group.badge} • {group.title}
                </div>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                  {group.contacts.map((c) => (
                    <div key={`${group.badge}-${c.name}-${c.phoneDisplay}`} className="contact-row">
                      <div style={{ minWidth: 0 }}>
                        <div className="contact-name">{c.name}</div>
                        <div className="contact-meta">
                          {c.role} • {c.phoneDisplay}
                        </div>
                      </div>
                      <div className="contact-actions">
                        <a
                          className="icon-btn"
                          title="Kirim WhatsApp"
                          href={buildWhatsAppUrl(c.phoneDisplay, payload.messageBody)}
                          target="_blank"
                          rel="noreferrer"
                        >
                          <Send size={17} color="#15803d" />
                        </a>
                        <a
                          className="icon-btn"
                          title="Telepon"
                          href={`tel:${c.phoneDisplay.replace(/[^0-9+]/g, '')}`}
                        >
                          <Phone size={17} color="#0891b2" />
                        </a>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            ))}
          </div>
        </div>
        <div className="modal-footer">
          <button className="btn btn-outline" onClick={onClose}>Selesai</button>
        </div>
      </div>
    </div>
  );
}
