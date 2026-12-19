import { useEffect, useMemo, useRef, useState } from 'react';
import { onAuthStateChanged, signOut, type User } from 'firebase/auth';
import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  onSnapshot,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
  writeBatch,
  Timestamp,
} from 'firebase/firestore';
import {
  AlertTriangle,
  BarChart3,
  BellRing,
  FileText,
  HeartPulse,
  Siren,
  User as UserIcon,
} from 'lucide-react';
import { auth, db, isFirebaseConfigured } from './firebase';
import {
  K3_DEFAULTS,
  computeAnalytics,
  computeRiskLevel,
  type AppTab,
  type ConditionStatus,
  type EmployeeCondition,
  type ForwardReportPayload,
  type HazardCategory,
  type HazardReport,
  type HazardStatus,
  type HealthStatus,
  type K3DocCategory,
  type K3Document,
  type SafetyNotification,
  type UserProfile,
  type WorkShift,
} from './types';
import { conditionToPayload, hazardToPayload, notificationToPayload } from './shareHelper';
import { AuthView } from './components/AuthView';
import { DashboardView } from './components/DashboardView';
import { HazardsView } from './components/HazardsView';
import { ConditionsView } from './components/ConditionsView';
import { DocumentsView } from './components/DocumentsView';
import { EmergencyView } from './components/EmergencyView';
import { NotificationsView } from './components/NotificationsView';
import { ProfileView } from './components/ProfileView';
import { ForwardModal } from './components/ForwardModal';

export default function App() {
  const [user, setUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(!isFirebaseConfigured);
  const [tab, setTab] = useState<AppTab>('ANALYTICS');
  const [toast, setToast] = useState<string | null>(null);

  const [adminDocExists, setAdminDocExists] = useState(false);
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [hazards, setHazards] = useState<HazardReport[]>([]);
  const [conditions, setConditions] = useState<EmployeeCondition[]>([]);
  const [notifications, setNotifications] = useState<SafetyNotification[]>([]);
  const [documents, setDocuments] = useState<K3Document[]>([]);

  const [loadingHazards, setLoadingHazards] = useState(true);
  const [loadingConditions, setLoadingConditions] = useState(true);
  const [loadingNotifications, setLoadingNotifications] = useState(true);
  const [loadingDocs, setLoadingDocs] = useState(true);

  const [showHazardModal, setShowHazardModal] = useState(false);
  const [showConditionModal, setShowConditionModal] = useState(false);
  const [forwardPayload, setForwardPayload] = useState<ForwardReportPayload | null>(null);

  const seenNotifIds = useRef<Set<string>>(new Set());
  const notifInitialized = useRef(false);

  const showToast = (msg: string) => {
    setToast(msg);
    window.setTimeout(() => {
      setToast((prev) => (prev === msg ? null : prev));
    }, 3200);
  };

  useEffect(() => {
    if (!auth) return;
    return onAuthStateChanged(auth, (u) => {
      setUser(u);
      setAuthReady(true);
      seenNotifIds.current = new Set();
      notifInitialized.current = false;
      if (!u) {
        setAdminDocExists(false);
        setProfile(null);
        setHazards([]);
        setConditions([]);
        setNotifications([]);
        setDocuments([]);
      }
    });
  }, []);

  const isAdmin = useMemo(() => {
    if (!user) return false;
    const emailMatch =
      user.emailVerified &&
      user.email?.toLowerCase() === K3_DEFAULTS.ADMIN_EMAIL.toLowerCase();
    return adminDocExists || emailMatch;
  }, [user, adminDocExists]);

  // Admin doc + profile + shared documents listeners
  useEffect(() => {
    if (!user || !db) return;
    const unsubAdmin = onSnapshot(
      doc(db, 'admins', user.uid),
      (snap) => setAdminDocExists(snap.exists()),
      () => setAdminDocExists(false)
    );
    const unsubProfile = onSnapshot(
      doc(db, 'users', user.uid),
      (snap) => setProfile(snap.exists() ? (snap.data() as UserProfile) : null),
      () => setProfile(null)
    );
    const unsubDocs = onSnapshot(
      collection(db, 'k3_documents'),
      (snap) => {
        const list = snap.docs
          .map((d) => ({ id: d.id, ...(d.data() as Omit<K3Document, 'id'>) }))
          .sort(
            (a, b) =>
              ((b.updatedAt ?? b.createdAt)?.toMillis?.() ?? 0) -
              ((a.updatedAt ?? a.createdAt)?.toMillis?.() ?? 0)
          );
        setDocuments(list);
        setLoadingDocs(false);
      },
      () => setLoadingDocs(false)
    );
    return () => {
      unsubAdmin();
      unsubProfile();
      unsubDocs();
    };
  }, [user]);

  // Real-time division-wide feed for Admin, scoped feed for regular employees
  useEffect(() => {
    if (!user || !db) return;
    setLoadingHazards(true);
    setLoadingConditions(true);
    setLoadingNotifications(true);

    const hQuery = isAdmin
      ? collection(db, 'hazard_reports')
      : query(collection(db, 'hazard_reports'), where('participantUids', 'array-contains', user.uid));
    const cQuery = isAdmin
      ? collection(db, 'employee_conditions')
      : query(collection(db, 'employee_conditions'), where('participantUids', 'array-contains', user.uid));
    const nQuery = isAdmin
      ? collection(db, 'safety_notifications')
      : query(collection(db, 'safety_notifications'), where('participantUids', 'array-contains', user.uid));

    const unsubH = onSnapshot(
      hQuery,
      (snap) => {
        const list = snap.docs
          .map((d) => ({ id: d.id, ...(d.data() as Omit<HazardReport, 'id'>) }))
          .sort((a, b) => (b.createdAt?.toMillis?.() ?? 0) - (a.createdAt?.toMillis?.() ?? 0));
        setHazards(list);
        setLoadingHazards(false);
      },
      (err) => {
        showToast(`Gagal memuat laporan bahaya: ${err.message}`);
        setLoadingHazards(false);
      }
    );

    const unsubC = onSnapshot(
      cQuery,
      (snap) => {
        const list = snap.docs
          .map((d) => ({ id: d.id, ...(d.data() as Omit<EmployeeCondition, 'id'>) }))
          .sort((a, b) => (b.createdAt?.toMillis?.() ?? 0) - (a.createdAt?.toMillis?.() ?? 0));
        setConditions(list);
        setLoadingConditions(false);
      },
      (err) => {
        showToast(`Gagal memuat kondisi karyawan: ${err.message}`);
        setLoadingConditions(false);
      }
    );

    const unsubN = onSnapshot(
      nQuery,
      (snap) => {
        const list = snap.docs
          .map((d) => ({ id: d.id, ...(d.data() as Omit<SafetyNotification, 'id'>) }))
          .sort((a, b) => (b.createdAt?.toMillis?.() ?? 0) - (a.createdAt?.toMillis?.() ?? 0));
        setNotifications(list);
        setLoadingNotifications(false);

        if (!notifInitialized.current) {
          list.forEach((n) => seenNotifIds.current.add(n.id));
          notifInitialized.current = true;
        } else {
          list.forEach((n) => {
            if (!n.readFlag && !seenNotifIds.current.has(n.id)) {
              seenNotifIds.current.add(n.id);
              if (profile?.notificationsEnabled !== false) {
                showToast(`Alert Baru: ${n.title}`);
              }
            }
          });
        }
      },
      () => setLoadingNotifications(false)
    );

    return () => {
      unsubH();
      unsubC();
      unsubN();
    };
  }, [user, isAdmin, profile?.notificationsEnabled]);

  const analytics = useMemo(
    () => computeAnalytics(hazards, conditions),
    [hazards, conditions]
  );
  const unreadAlerts = useMemo(
    () => notifications.filter((n) => !n.readFlag).length,
    [notifications]
  );

  if (!authReady) {
    return (
      <div className="auth-page" style={{ color: '#fff', fontWeight: 700 }}>
        Memuat K3 QM-GP...
      </div>
    );
  }

  if (!isFirebaseConfigured || !user || !db || !auth) {
    return <AuthView />;
  }

  const displayName = profile?.fullName?.trim() || user.displayName || 'Petugas QM-GP';
  const employeeNik = profile?.employeeNik?.trim() || 'TTRI-QM';

  const handleSubmitHazard = async (data: {
    locationZone: string;
    specificSpot: string;
    category: HazardCategory;
    title: string;
    description: string;
    likelihood: number;
    severity: number;
    controlMeasure: string;
  }): Promise<boolean> => {
    try {
      const riskScore = data.likelihood * data.severity;
      const riskLevel = computeRiskLevel(data.likelihood, data.severity);
      const batch = writeBatch(db!);
      const hazardRef = doc(collection(db!, 'hazard_reports'));
      const notifRef = doc(collection(db!, 'safety_notifications'));

      batch.set(hazardRef, {
        userId: user.uid,
        participantUids: [user.uid],
        reporterName: displayName.slice(0, 80),
        reporterNik: employeeNik.slice(0, 30),
        division: K3_DEFAULTS.DIVISION,
        department: K3_DEFAULTS.DEPARTMENT,
        locationZone: data.locationZone,
        specificSpot: data.specificSpot.trim().slice(0, 120),
        hazardCategory: data.category,
        title: data.title.trim().slice(0, 120),
        description: data.description.trim().slice(0, 1000),
        likelihoodScore: data.likelihood,
        severityScore: data.severity,
        riskScore,
        riskLevel,
        controlMeasure: data.controlMeasure.trim().slice(0, 600),
        status: 'TERBUKA',
        hasPhotoEvidence: false,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });

      const sev =
        riskLevel === 'KRITIS' ? 'KRITIS' : riskLevel === 'TINGGI' ? 'PERINGATAN' : 'INFO';
      batch.set(notifRef, {
        userId: user.uid,
        participantUids: [user.uid],
        sourceType: 'BAHAYA',
        sourceId: hazardRef.id,
        severity: sev,
        title: `Bahaya ${riskLevel}: ${data.title.trim()}`.slice(0, 120),
        message: `Zona: ${data.locationZone} (${data.specificSpot.trim()}). Skor risiko ${riskScore} • Pelapor: ${displayName}.`.slice(0, 400),
        locationZone: data.locationZone,
        division: K3_DEFAULTS.DIVISION,
        department: K3_DEFAULTS.DEPARTMENT,
        readFlag: false,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });

      await batch.commit();
      const now = Timestamp.now();
      setForwardPayload(
        hazardToPayload(
          {
            id: hazardRef.id,
            userId: user.uid,
            participantUids: [user.uid],
            reporterName: displayName,
            reporterNik: employeeNik,
            division: K3_DEFAULTS.DIVISION,
            department: K3_DEFAULTS.DEPARTMENT,
            locationZone: data.locationZone,
            specificSpot: data.specificSpot.trim(),
            hazardCategory: data.category,
            title: data.title.trim(),
            description: data.description.trim(),
            likelihoodScore: data.likelihood,
            severityScore: data.severity,
            riskScore,
            riskLevel,
            controlMeasure: data.controlMeasure.trim(),
            status: 'TERBUKA',
            hasPhotoEvidence: false,
            createdAt: now,
            updatedAt: now,
          },
          true
        )
      );
      showToast('Laporan bahaya tersimpan & masuk ke panel Admin.');
      return true;
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Gagal mengirim laporan bahaya.');
      return false;
    }
  };

  const handleSubmitCondition = async (data: {
    employeeName: string;
    employeeNik: string;
    locationZone: string;
    shift: WorkShift;
    healthStatus: HealthStatus;
    fatigueLevel: number;
    apdCompliant: boolean;
    symptoms: string;
    actionTaken: string;
  }): Promise<boolean> => {
    try {
      const batch = writeBatch(db!);
      const reportRef = doc(collection(db!, 'employee_conditions'));
      batch.set(reportRef, {
        userId: user.uid,
        participantUids: [user.uid],
        employeeName: data.employeeName.trim().slice(0, 80),
        employeeNik: (data.employeeNik.trim() || 'TTRI-QM').slice(0, 30),
        division: K3_DEFAULTS.DIVISION,
        department: K3_DEFAULTS.DEPARTMENT,
        locationZone: data.locationZone,
        shift: data.shift,
        healthStatus: data.healthStatus,
        fatigueLevel: data.fatigueLevel,
        apdCompliant: data.apdCompliant,
        symptoms: data.symptoms.trim().slice(0, 500),
        actionTaken: data.actionTaken.trim().slice(0, 500),
        status: 'TERCATAT',
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });

      const shouldNotify =
        data.healthStatus !== 'FIT_BEKERJA' || data.fatigueLevel >= 4 || !data.apdCompliant;
      if (shouldNotify) {
        const notifRef = doc(collection(db!, 'safety_notifications'));
        const sev =
          data.healthStatus === 'INSIDEN_MEDIS' || data.healthStatus === 'TIDAK_FIT'
            ? 'KRITIS'
            : 'PERINGATAN';
        batch.set(notifRef, {
          userId: user.uid,
          participantUids: [user.uid],
          sourceType: 'KONDISI_KARYAWAN',
          sourceId: reportRef.id,
          severity: sev,
          title: `Kondisi ${data.healthStatus}: ${data.employeeName.trim()}`.slice(0, 120),
          message: `Zona: ${data.locationZone} • Kelelahan ${data.fatigueLevel}/5${!data.apdCompliant ? ' • APD tidak lengkap' : ''}.`.slice(0, 400),
          locationZone: data.locationZone,
          division: K3_DEFAULTS.DIVISION,
          department: K3_DEFAULTS.DEPARTMENT,
          readFlag: false,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp(),
        });
      }

      await batch.commit();
      const now = Timestamp.now();
      setForwardPayload(
        conditionToPayload(
          {
            id: reportRef.id,
            userId: user.uid,
            participantUids: [user.uid],
            employeeName: data.employeeName.trim(),
            employeeNik: data.employeeNik.trim() || 'TTRI-QM',
            division: K3_DEFAULTS.DIVISION,
            department: K3_DEFAULTS.DEPARTMENT,
            locationZone: data.locationZone,
            shift: data.shift,
            healthStatus: data.healthStatus,
            fatigueLevel: data.fatigueLevel,
            apdCompliant: data.apdCompliant,
            symptoms: data.symptoms.trim(),
            actionTaken: data.actionTaken.trim(),
            status: 'TERCATAT',
            createdAt: now,
            updatedAt: now,
          },
          true
        )
      );
      showToast('Kondisi karyawan tersimpan & masuk ke panel Admin.');
      return true;
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Gagal menyimpan laporan kondisi.');
      return false;
    }
  };

  const handleSaveProfile = async (data: {
    fullName: string;
    employeeNik: string;
    position: string;
    notificationsEnabled: boolean;
  }) => {
    try {
      const ref = doc(db!, 'users', user.uid);
      if (profile) {
        await updateDoc(ref, {
          fullName: data.fullName.trim().slice(0, 80),
          employeeNik: data.employeeNik.trim().slice(0, 30),
          division: K3_DEFAULTS.DIVISION,
          department: K3_DEFAULTS.DEPARTMENT,
          company: K3_DEFAULTS.COMPANY,
          position: data.position.trim().slice(0, 60),
          notificationsEnabled: data.notificationsEnabled,
          updatedAt: serverTimestamp(),
        });
      } else {
        await setDoc(ref, {
          userId: user.uid,
          fullName: data.fullName.trim().slice(0, 80),
          employeeNik: data.employeeNik.trim().slice(0, 30),
          division: K3_DEFAULTS.DIVISION,
          department: K3_DEFAULTS.DEPARTMENT,
          company: K3_DEFAULTS.COMPANY,
          position: data.position.trim().slice(0, 60),
          notificationsEnabled: data.notificationsEnabled,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp(),
        });
      }
      showToast('Profil divisi QM-GP tersimpan.');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Gagal menyimpan profil.');
    }
  };

  const handleSaveDocument = async (
    existingId: string | null,
    data: {
      docNumber: string;
      title: string;
      category: K3DocCategory;
      version: string;
      summary: string;
      content: string;
      effectiveDate: string;
      referenceUrl: string;
    }
  ): Promise<boolean> => {
    try {
      const payload: Record<string, unknown> = {
        docNumber: data.docNumber.trim().slice(0, 60),
        title: data.title.trim().slice(0, 140),
        category: data.category,
        version: data.version.trim().slice(0, 20),
        summary: data.summary.trim().slice(0, 400),
        content: data.content.trim().slice(0, 6000),
        effectiveDate: data.effectiveDate.trim().slice(0, 40),
        updatedByUid: user.uid,
        updatedByName: displayName.slice(0, 80),
        updatedAt: serverTimestamp(),
      };
      if (data.referenceUrl.trim()) {
        payload.referenceUrl = data.referenceUrl.trim().slice(0, 500);
      } else if (existingId) {
        payload.referenceUrl = '';
      }
      if (existingId) {
        await updateDoc(doc(db!, 'k3_documents', existingId), payload);
        showToast('Dokumen K3 berhasil diperbarui.');
      } else {
        payload.createdAt = serverTimestamp();
        await addDoc(collection(db!, 'k3_documents'), payload);
        showToast('Dokumen K3 berhasil dipublikasikan.');
      }
      return true;
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Gagal menyimpan dokumen (khusus Admin).');
      return false;
    }
  };

  const pageTitle: Record<AppTab, string> = {
    ANALYTICS: 'Dashboard Analitik',
    HAZARDS: 'Identifikasi Bahaya',
    CONDITIONS: 'Kondisi Karyawan',
    DOCUMENTS: 'Dokumen K3',
    EMERGENCY: 'Darurat IMIP',
    ALERTS: 'Notifikasi Real-Time',
    PROFILE: 'Profil & Divisi',
  };

  const navItems: { id: AppTab; label: string; icon: typeof BarChart3 }[] = [
    { id: 'ANALYTICS', label: 'Analitik', icon: BarChart3 },
    { id: 'HAZARDS', label: 'Bahaya', icon: AlertTriangle },
    { id: 'CONDITIONS', label: 'Kondisi', icon: HeartPulse },
    { id: 'DOCUMENTS', label: 'Dokumen', icon: FileText },
    { id: 'EMERGENCY', label: 'Darurat', icon: Siren },
  ];

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <div className="brand-logo">
            <img src="/pt-ttri-logo.png" alt="Logo PT. TTRI" />
          </div>
          <div>
            <div className="brand-title">K3 QM-GP</div>
            <div className="brand-sub">{K3_DEFAULTS.COMPANY} • Web Portal</div>
          </div>
        </div>
        <div className="hazard-stripe" style={{ height: 4 }} />
        <nav className="sidebar-nav">
          {navItems.map((item) => {
            const Icon = item.icon;
            return (
              <button
                key={item.id}
                className={`nav-btn ${tab === item.id ? 'active' : ''}`}
                onClick={() => setTab(item.id)}
              >
                <Icon size={18} />
                {item.label}
              </button>
            );
          })}
          <div style={{ height: 10 }} />
          <button
            className={`nav-btn ${tab === 'ALERTS' ? 'active' : ''}`}
            onClick={() => setTab('ALERTS')}
          >
            <BellRing size={18} />
            Notifikasi
            {unreadAlerts > 0 && <span className="nav-badge">{unreadAlerts > 9 ? '9+' : unreadAlerts}</span>}
          </button>
          <button
            className={`nav-btn ${tab === 'PROFILE' ? 'active' : ''}`}
            onClick={() => setTab('PROFILE')}
          >
            <UserIcon size={18} />
            Profil
          </button>
        </nav>
        <div className="sidebar-footer">
          <div style={{ fontWeight: 700, color: '#fff' }}>{displayName}</div>
          <div>{isAdmin ? 'Administrator K3' : 'Karyawan QM-GP'}</div>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <div className="mobile-logo">
              <img src="/pt-ttri-logo.png" alt="Logo PT. TTRI" />
            </div>
            <div>
              <h2>{pageTitle[tab]}</h2>
              <div className="topbar-sub">
                {K3_DEFAULTS.COMPANY} • {K3_DEFAULTS.DEPARTMENT}
              </div>
            </div>
          </div>
          <div className="topbar-actions">
            <button className="icon-btn" title="Notifikasi" onClick={() => setTab('ALERTS')}>
              <BellRing size={20} />
              {unreadAlerts > 0 && (
                <span className="icon-badge">{unreadAlerts > 9 ? '9+' : unreadAlerts}</span>
              )}
            </button>
            <button className="icon-btn" title="Profil" onClick={() => setTab('PROFILE')}>
              <UserIcon size={20} />
            </button>
          </div>
        </header>

        <main className="content">
          {tab === 'ANALYTICS' && (
            <DashboardView
              analytics={analytics}
              profile={profile}
              fallbackName={user.displayName || 'Tim K3 QM-GP'}
              isAdmin={isAdmin}
              unreadAlerts={unreadAlerts}
              onQuickAddHazard={() => {
                setTab('HAZARDS');
                setShowHazardModal(true);
              }}
              onQuickAddCondition={() => {
                setTab('CONDITIONS');
                setShowConditionModal(true);
              }}
              onOpenAlerts={() => setTab('ALERTS')}
              onOpenDocs={() => setTab('DOCUMENTS')}
              onOpenEmergency={() => setTab('EMERGENCY')}
            />
          )}

          {tab === 'HAZARDS' && (
            <HazardsView
              hazards={hazards}
              isAdmin={isAdmin}
              loading={loadingHazards}
              defaultReporterName={displayName}
              defaultReporterNik={employeeNik}
              showCreateModal={showHazardModal}
              onOpenCreate={() => setShowHazardModal(true)}
              onCloseCreate={() => setShowHazardModal(false)}
              onSubmitHazard={handleSubmitHazard}
              onUpdateStatus={async (id, status, controlMeasure) => {
                try {
                  await updateDoc(doc(db!, 'hazard_reports', id), {
                    status,
                    controlMeasure: controlMeasure.trim().slice(0, 600),
                    updatedAt: serverTimestamp(),
                  });
                  showToast('Status bahaya diperbarui.');
                } catch (err) {
                  showToast(err instanceof Error ? err.message : 'Gagal memperbarui status.');
                }
              }}
              onDelete={async (id) => {
                try {
                  await deleteDoc(doc(db!, 'hazard_reports', id));
                  showToast('Laporan bahaya dihapus.');
                } catch (err) {
                  showToast(err instanceof Error ? err.message : 'Gagal menghapus laporan.');
                }
              }}
              onForward={(r) => setForwardPayload(hazardToPayload(r))}
            />
          )}

          {tab === 'CONDITIONS' && (
            <ConditionsView
              conditions={conditions}
              isAdmin={isAdmin}
              loading={loadingConditions}
              defaultName={displayName}
              defaultNik={employeeNik}
              showCreateModal={showConditionModal}
              onOpenCreate={() => setShowConditionModal(true)}
              onCloseCreate={() => setShowConditionModal(false)}
              onSubmitCondition={handleSubmitCondition}
              onUpdateCondition={async (id, status, health, actionTaken) => {
                try {
                  await updateDoc(doc(db!, 'employee_conditions', id), {
                    status,
                    healthStatus: health,
                    actionTaken: actionTaken.trim().slice(0, 500),
                    updatedAt: serverTimestamp(),
                  });
                  showToast('Tindak lanjut kondisi diperbarui.');
                } catch (err) {
                  showToast(err instanceof Error ? err.message : 'Gagal memperbarui kondisi.');
                }
              }}
              onDelete={async (id) => {
                try {
                  await deleteDoc(doc(db!, 'employee_conditions', id));
                  showToast('Laporan kondisi dihapus.');
                } catch (err) {
                  showToast(err instanceof Error ? err.message : 'Gagal menghapus laporan.');
                }
              }}
              onForward={(r) => setForwardPayload(conditionToPayload(r))}
            />
          )}

          {tab === 'DOCUMENTS' && (
            <DocumentsView
              documents={documents}
              isAdmin={isAdmin}
              loading={loadingDocs}
              onSaveDocument={handleSaveDocument}
              onDelete={async (id) => {
                try {
                  await deleteDoc(doc(db!, 'k3_documents', id));
                  showToast('Dokumen K3 dihapus.');
                } catch (err) {
                  showToast(err instanceof Error ? err.message : 'Gagal menghapus dokumen.');
                }
              }}
            />
          )}

          {tab === 'EMERGENCY' && <EmergencyView onToast={showToast} />}

          {tab === 'ALERTS' && (
            <NotificationsView
              notifications={notifications}
              isAdmin={isAdmin}
              loading={loadingNotifications}
              onMarkRead={async (id) => {
                try {
                  await updateDoc(doc(db!, 'safety_notifications', id), {
                    readFlag: true,
                    updatedAt: serverTimestamp(),
                  });
                } catch {
                  showToast('Gagal menandai notifikasi.');
                }
              }}
              onMarkAllRead={async () => {
                try {
                  const batch = writeBatch(db!);
                  notifications
                    .filter((n) => !n.readFlag)
                    .slice(0, 400)
                    .forEach((n) => {
                      batch.update(doc(db!, 'safety_notifications', n.id), {
                        readFlag: true,
                        updatedAt: serverTimestamp(),
                      });
                    });
                  await batch.commit();
                  showToast('Semua notifikasi ditandai dibaca.');
                } catch {
                  showToast('Gagal memperbarui notifikasi.');
                }
              }}
              onForward={(n) => setForwardPayload(notificationToPayload(n))}
            />
          )}

          {tab === 'PROFILE' && (
            <ProfileView
              email={user.email}
              defaultDisplayName={user.displayName || 'Petugas QM-GP'}
              isAdmin={isAdmin}
              profile={profile}
              onSave={handleSaveProfile}
              onSignOut={() => signOut(auth!)}
            />
          )}
        </main>
      </div>

      <nav className="bottom-nav">
        {navItems.map((item) => {
          const Icon = item.icon;
          return (
            <button
              key={item.id}
              className={tab === item.id ? 'active' : ''}
              onClick={() => setTab(item.id)}
            >
              <Icon size={19} />
              {item.label}
            </button>
          );
        })}
      </nav>

      {forwardPayload && (
        <ForwardModal
          payload={forwardPayload}
          onClose={() => setForwardPayload(null)}
          onToast={showToast}
        />
      )}

      {toast && <div className="toast">{toast}</div>}
    </div>
  );
}
