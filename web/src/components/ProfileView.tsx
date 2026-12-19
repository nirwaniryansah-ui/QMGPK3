import { useEffect, useState } from 'react';
import { LogOut, Save, Shield } from 'lucide-react';
import { K3_DEFAULTS, type UserProfile } from '../types';

interface Props {
  email: string | null;
  defaultDisplayName: string;
  isAdmin: boolean;
  profile: UserProfile | null;
  onSave: (data: {
    fullName: string;
    employeeNik: string;
    position: string;
    notificationsEnabled: boolean;
  }) => Promise<void>;
  onSignOut: () => void;
}

export function ProfileView({
  email,
  defaultDisplayName,
  isAdmin,
  profile,
  onSave,
  onSignOut,
}: Props) {
  const [fullName, setFullName] = useState(profile?.fullName || defaultDisplayName);
  const [nik, setNik] = useState(profile?.employeeNik || '');
  const [position, setPosition] = useState(profile?.position || '');
  const [notifEnabled, setNotifEnabled] = useState(profile?.notificationsEnabled ?? true);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    setFullName(profile?.fullName || defaultDisplayName);
    setNik(profile?.employeeNik || '');
    setPosition(profile?.position || '');
    setNotifEnabled(profile?.notificationsEnabled ?? true);
  }, [profile, defaultDisplayName]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    await onSave({
      fullName,
      employeeNik: nik,
      position,
      notificationsEnabled: notifEnabled,
    });
    setSaving(false);
  };

  return (
    <div style={{ maxWidth: 600 }}>
      <div className="card" style={{ marginBottom: 14 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 14 }}>
          <div
            style={{
              width: 56,
              height: 56,
              borderRadius: 14,
              background: '#fff',
              border: '1px solid #e2e8f0',
              padding: 6,
              flexShrink: 0,
            }}
          >
            <img
              src="/pt-ttri-logo.png"
              alt="Logo PT. TTRI"
              style={{ width: '100%', height: '100%', objectFit: 'contain' }}
            />
          </div>
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
              <h3 style={{ margin: 0, fontSize: 18, color: '#0e2238' }}>
                {profile?.fullName || defaultDisplayName}
              </h3>
              {isAdmin && (
                <span className="badge navy">
                  <Shield size={11} /> ADMIN
                </span>
              )}
            </div>
            <div style={{ fontSize: 13, color: '#64748b', marginTop: 2 }}>{email || '-'}</div>
            <div style={{ fontSize: 12, color: '#0891b2', fontWeight: 700, marginTop: 3 }}>
              {K3_DEFAULTS.COMPANY} • {K3_DEFAULTS.DIVISION} • {K3_DEFAULTS.DEPARTMENT}
            </div>
          </div>
        </div>
      </div>

      <form className="card" onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <h4 className="section-title">Data Karyawan</h4>
        <div className="field">
          <label>Nama Lengkap</label>
          <input required minLength={2} value={fullName} onChange={(e) => setFullName(e.target.value)} />
        </div>
        <div className="form-grid-2">
          <div className="field">
            <label>NIK Karyawan</label>
            <input required minLength={2} value={nik} onChange={(e) => setNik(e.target.value)} placeholder="Contoh: TTRI-1024" />
          </div>
          <div className="field">
            <label>Jabatan</label>
            <input required minLength={2} value={position} onChange={(e) => setPosition(e.target.value)} placeholder="Contoh: Inspector Slab" />
          </div>
        </div>
        <label style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 13.5, fontWeight: 600, cursor: 'pointer' }}>
          <input
            type="checkbox"
            checked={notifEnabled}
            onChange={(e) => setNotifEnabled(e.target.checked)}
            style={{ width: 18, height: 18 }}
          />
          Aktifkan peringatan real-time K3 di browser
        </label>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', paddingTop: 6 }}>
          <button type="button" className="btn btn-outline" onClick={onSignOut}>
            <LogOut size={16} />
            Keluar
          </button>
          <button type="submit" className="btn btn-primary" disabled={saving}>
            <Save size={16} />
            {saving ? 'Menyimpan...' : 'Simpan Profil'}
          </button>
        </div>
      </form>
    </div>
  );
}
