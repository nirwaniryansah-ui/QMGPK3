import { useState } from 'react';
import { signInWithPopup } from 'firebase/auth';
import { AlertTriangle, ShieldCheck } from 'lucide-react';
import { auth, googleProvider, isFirebaseConfigured } from '../firebase';
import { K3_DEFAULTS } from '../types';

export function AuthView() {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSignIn = async () => {
    if (!auth) return;
    setLoading(true);
    setError(null);
    try {
      await signInWithPopup(auth, googleProvider);
    } catch (err) {
      const message =
        err instanceof Error ? err.message : 'Gagal masuk dengan akun Google.';
      setError(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-hero">
          <img className="hero-bg" src="/steel-slab-hero.jpg" alt="Pemeriksaan slab baja PT. TTRI" />
          <div className="auth-hero-overlay">
            <div className="auth-logo-wrap">
              <img src="/pt-ttri-logo.png" alt="Logo PT. TTRI" />
            </div>
            <div className="auth-hero-text">
              <div className="eyebrow">
                {K3_DEFAULTS.COMPANY} • {K3_DEFAULTS.DIVISION}
              </div>
              <h1>K3 {K3_DEFAULTS.DIVISION} Web</h1>
            </div>
          </div>
        </div>
        <div className="hazard-stripe" />
        <div className="auth-body">
          <p>
            Portal web keselamatan &amp; kesehatan kerja Departemen{' '}
            <strong>{K3_DEFAULTS.DEPARTMENT}</strong> untuk identifikasi bahaya,
            pelaporan kondisi karyawan, dokumen K3, kontak darurat IMIP, dan analitik
            real-time.
          </p>

          {!isFirebaseConfigured ? (
            <div className="setup-box">
              <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontWeight: 800, marginBottom: 6 }}>
                <AlertTriangle size={16} />
                Konfigurasi Firebase Web Diperlukan
              </div>
              <div>
                Tambahkan Environment Variables di <strong>Vercel → Settings → Environment Variables</strong>:
                <ul style={{ margin: '8px 0 0', paddingLeft: 18 }}>
                  <li><code>VITE_FIREBASE_API_KEY</code></li>
                  <li><code>VITE_FIREBASE_APP_ID</code></li>
                  <li><code>VITE_FIREBASE_AUTH_DOMAIN</code></li>
                  <li><code>VITE_FIREBASE_PROJECT_ID</code></li>
                  <li><code>VITE_FIREBASE_DATABASE_ID</code></li>
                </ul>
                Lalu tambahkan domain Vercel Anda di <strong>Firebase Auth → Authorized domains</strong> dan lakukan <strong>Redeploy</strong>.
              </div>
            </div>
          ) : (
            <>
              {error && (
                <div className="info-banner danger" style={{ marginBottom: 14 }}>
                  <AlertTriangle size={16} />
                  <span>{error}</span>
                </div>
              )}
              <button
                className="btn btn-primary btn-full"
                style={{ padding: '12px 18px', fontSize: 14.5 }}
                onClick={handleSignIn}
                disabled={loading}
              >
                <ShieldCheck size={18} />
                {loading ? 'Menghubungkan ke Google...' : 'Masuk dengan Akun Google'}
              </button>
              <p style={{ marginTop: 14, marginBottom: 0, fontSize: 12, textAlign: 'center' }}>
                Terhubung langsung ke database Firestore divisi yang sama dengan aplikasi Android.
              </p>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
