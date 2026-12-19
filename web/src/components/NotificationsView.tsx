import { useState } from 'react';
import { BellRing, CheckCheck, MapPin, Share2, Shield } from 'lucide-react';
import { formatTimestamp, type NotificationSeverity, type SafetyNotification } from '../types';

interface Props {
  notifications: SafetyNotification[];
  isAdmin: boolean;
  loading: boolean;
  onMarkRead: (id: string) => Promise<void>;
  onMarkAllRead: () => Promise<void>;
  onForward: (n: SafetyNotification) => void;
}

export function NotificationsView({
  notifications,
  isAdmin,
  loading,
  onMarkRead,
  onMarkAllRead,
  onForward,
}: Props) {
  const [unreadOnly, setUnreadOnly] = useState(false);
  const [severityFilter, setSeverityFilter] = useState<NotificationSeverity | null>(null);

  const unreadCount = notifications.filter((n) => !n.readFlag).length;
  const filtered = notifications.filter((n) => {
    const matchUnread = !unreadOnly || !n.readFlag;
    const matchSev = !severityFilter || n.severity === severityFilter;
    return matchUnread && matchSev;
  });

  const sevClass = (s: NotificationSeverity) =>
    s === 'KRITIS' ? 'critical' : s === 'PERINGATAN' ? 'high' : 'cyan';

  return (
    <div>
      {isAdmin && (
        <div className="info-banner admin">
          <Shield size={16} />
          <span>Kotak Masuk Admin • Menerima notifikasi real-time seluruh karyawan QM-GP</span>
        </div>
      )}

      <div className="toolbar">
        <div className="chip-row" style={{ marginBottom: 0 }}>
          <button
            className={`chip ${unreadOnly ? 'active' : ''}`}
            onClick={() => setUnreadOnly(!unreadOnly)}
          >
            Belum Dibaca ({unreadCount})
          </button>
          {(['KRITIS', 'PERINGATAN', 'INFO'] as NotificationSeverity[]).map((s) => (
            <button
              key={s}
              className={`chip ${severityFilter === s ? 'active' : ''}`}
              onClick={() => setSeverityFilter(severityFilter === s ? null : s)}
            >
              {s}
            </button>
          ))}
        </div>
        {unreadCount > 0 && (
          <button className="btn btn-outline" onClick={onMarkAllRead}>
            <CheckCheck size={16} />
            Tandai Semua Dibaca
          </button>
        )}
      </div>

      {loading ? (
        <div className="empty-state">Memuat notifikasi...</div>
      ) : filtered.length === 0 ? (
        <div className="card empty-state">
          <BellRing size={32} color="#94a3b8" />
          <h4>Tidak Ada Notifikasi</h4>
          <p>Semua peringatan real-time sumber bahaya dan kondisi karyawan akan muncul di sini.</p>
        </div>
      ) : (
        <div className="list-stack">
          {filtered.map((n) => (
            <div
              key={n.id}
              className="item-card"
              style={{
                opacity: n.readFlag ? 0.78 : 1,
                borderLeft: !n.readFlag ? '4px solid #0891b2' : undefined,
                cursor: !n.readFlag ? 'pointer' : 'default',
              }}
              onClick={() => {
                if (!n.readFlag) onMarkRead(n.id);
              }}
            >
              <div className="item-head">
                <span className={`badge ${sevClass(n.severity)}`}>
                  {n.severity} • {n.sourceType.replace('_', ' ')}
                </span>
                <button
                  className="icon-btn"
                  title="Teruskan via WhatsApp"
                  onClick={(e) => {
                    e.stopPropagation();
                    onForward(n);
                  }}
                >
                  <Share2 size={16} color="#0891b2" />
                </button>
              </div>
              <h4 className="item-title">{n.title}</h4>
              <p className="item-desc">{n.message}</p>
              <div className="item-meta">
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                  <MapPin size={13} />
                  {n.locationZone}
                </span>
                <span>{formatTimestamp(n.createdAt)}</span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
