import { useState } from 'react';
import { ExternalLink, FileText, Pencil, Plus, Shield, Trash2, X } from 'lucide-react';
import {
  K3_DOC_CATEGORIES,
  docCategoryLabel,
  formatShortDate,
  type K3DocCategory,
  type K3Document,
} from '../types';

interface Props {
  documents: K3Document[];
  isAdmin: boolean;
  loading: boolean;
  onSaveDocument: (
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
  ) => Promise<boolean>;
  onDelete: (id: string) => Promise<void>;
}

export function DocumentsView({
  documents,
  isAdmin,
  loading,
  onSaveDocument,
  onDelete,
}: Props) {
  const [search, setSearch] = useState('');
  const [catFilter, setCatFilter] = useState<K3DocCategory | null>(null);
  const [reading, setReading] = useState<K3Document | null>(null);
  const [editing, setEditing] = useState<K3Document | null>(null);
  const [showEditor, setShowEditor] = useState(false);

  const [docNumber, setDocNumber] = useState('');
  const [title, setTitle] = useState('');
  const [category, setCategory] = useState<K3DocCategory>('SOP');
  const [version, setVersion] = useState('Rev. 1.0');
  const [summary, setSummary] = useState('');
  const [content, setContent] = useState('');
  const [effectiveDate, setEffectiveDate] = useState('');
  const [referenceUrl, setReferenceUrl] = useState('');
  const [saving, setSaving] = useState(false);

  const openNew = () => {
    setEditing(null);
    setDocNumber('');
    setTitle('');
    setCategory('SOP');
    setVersion('Rev. 1.0');
    setSummary('');
    setContent('');
    setEffectiveDate(new Date().toISOString().slice(0, 10));
    setReferenceUrl('');
    setShowEditor(true);
  };

  const openEdit = (doc: K3Document) => {
    setEditing(doc);
    setDocNumber(doc.docNumber);
    setTitle(doc.title);
    setCategory(doc.category);
    setVersion(doc.version);
    setSummary(doc.summary);
    setContent(doc.content);
    setEffectiveDate(doc.effectiveDate);
    setReferenceUrl(doc.referenceUrl ?? '');
    setShowEditor(true);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    const ok = await onSaveDocument(editing?.id ?? null, {
      docNumber,
      title,
      category,
      version,
      summary,
      content,
      effectiveDate,
      referenceUrl,
    });
    setSaving(false);
    if (ok) {
      setShowEditor(false);
      setEditing(null);
    }
  };

  const filtered = documents.filter((d) => {
    const matchCat = !catFilter || d.category === catFilter;
    const q = search.trim().toLowerCase();
    const matchSearch =
      !q ||
      d.title.toLowerCase().includes(q) ||
      d.docNumber.toLowerCase().includes(q) ||
      d.summary.toLowerCase().includes(q);
    return matchCat && matchSearch;
  });

  const safeHref = (url?: string) => {
    if (!url) return null;
    if (url.startsWith('https://') || url.startsWith('http://')) return url;
    return null;
  };

  return (
    <div>
      {isAdmin && (
        <div className="info-banner admin">
          <Shield size={16} />
          <span>Mode Administrator — Anda dapat menambah, memperbarui, dan menghapus dokumen K3.</span>
        </div>
      )}

      <div className="toolbar">
        <input
          className="search-input"
          placeholder="Cari SOP, nomor dokumen, atau kata kunci..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        {isAdmin && (
          <button className="btn btn-primary" onClick={openNew}>
            <Plus size={17} />
            Tambah Dokumen
          </button>
        )}
      </div>

      <div className="chip-row">
        <button className={`chip ${catFilter === null ? 'active' : ''}`} onClick={() => setCatFilter(null)}>
          Semua ({documents.length})
        </button>
        {K3_DOC_CATEGORIES.map((c) => (
          <button
            key={c.value}
            className={`chip ${catFilter === c.value ? 'active' : ''}`}
            onClick={() => setCatFilter(catFilter === c.value ? null : c.value)}
          >
            {c.label}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="empty-state">Memuat pustaka dokumen K3...</div>
      ) : filtered.length === 0 ? (
        <div className="card empty-state">
          <FileText size={32} color="#94a3b8" />
          <h4>Belum Ada Dokumen K3</h4>
          <p>
            {isAdmin
              ? 'Publikasikan SOP, Instruksi Kerja, JSA, atau standar APD untuk seluruh karyawan.'
              : 'Administrator K3 belum mempublikasikan dokumen pada kategori ini.'}
          </p>
        </div>
      ) : (
        <div className="list-stack">
          {filtered.map((doc) => (
            <div key={doc.id} className="item-card">
              <div className="item-head">
                <span className="badge cyan">{docCategoryLabel(doc.category)}</span>
                <span className="badge neutral mono">{doc.version}</span>
              </div>
              <div className="mono" style={{ fontSize: 12, color: '#64748b' }}>
                {doc.docNumber} • Berlaku {doc.effectiveDate}
              </div>
              <h4 className="item-title">{doc.title}</h4>
              <p className="item-desc">{doc.summary}</p>
              <div className="item-foot">
                <button className="btn btn-ghost" onClick={() => setReading(doc)}>
                  <FileText size={16} />
                  Baca Dokumen
                </button>
                <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
                  <span style={{ fontSize: 11.5, color: '#64748b', marginRight: 4 }}>
                    {formatShortDate(doc.updatedAt ?? doc.createdAt)}
                  </span>
                  {isAdmin && (
                    <>
                      <button className="icon-btn" title="Edit dokumen" onClick={() => openEdit(doc)}>
                        <Pencil size={16} color="#0891b2" />
                      </button>
                      <button
                        className="icon-btn"
                        title="Hapus dokumen"
                        onClick={() => {
                          if (window.confirm(`Hapus dokumen "${doc.title}"?`)) {
                            onDelete(doc.id);
                          }
                        }}
                      >
                        <Trash2 size={16} color="#dc2626" />
                      </button>
                    </>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {reading && (
        <div className="modal-backdrop" onClick={() => setReading(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <div>
                <div className="mono" style={{ fontSize: 11.5, color: '#0891b2' }}>
                  {reading.docNumber} • {reading.version}
                </div>
                <h3>{reading.title}</h3>
              </div>
              <button className="icon-btn" onClick={() => setReading(null)}>
                <X size={20} />
              </button>
            </div>
            <div className="modal-body">
              <div className="item-meta">
                <span className="badge cyan">{docCategoryLabel(reading.category)}</span>
                <span>Berlaku: {reading.effectiveDate}</span>
                <span>Diperbarui oleh: {reading.updatedByName}</span>
              </div>
              <div className="item-note">{reading.summary}</div>
              <div style={{ whiteSpace: 'pre-wrap', fontSize: 14, lineHeight: 1.65, color: '#0f172a' }}>
                {reading.content}
              </div>
              {safeHref(reading.referenceUrl) && (
                <a
                  className="btn btn-outline"
                  href={safeHref(reading.referenceUrl)!}
                  target="_blank"
                  rel="noreferrer"
                >
                  <ExternalLink size={16} />
                  Buka Tautan Referensi
                </a>
              )}
            </div>
            <div className="modal-footer">
              <button className="btn btn-primary" onClick={() => setReading(null)}>Tutup</button>
            </div>
          </div>
        </div>
      )}

      {showEditor && (
        <div className="modal-backdrop" onClick={() => setShowEditor(false)}>
          <form className="modal" onClick={(e) => e.stopPropagation()} onSubmit={handleSave}>
            <div className="modal-header">
              <h3>{editing ? 'Edit Dokumen K3' : 'Tambah Dokumen K3'}</h3>
              <button type="button" className="icon-btn" onClick={() => setShowEditor(false)}>
                <X size={20} />
              </button>
            </div>
            <div className="modal-body">
              <div className="form-grid-2">
                <div className="field">
                  <label>Nomor Dokumen</label>
                  <input required minLength={2} value={docNumber} onChange={(e) => setDocNumber(e.target.value)} placeholder="SOP/QM-GP/001" />
                </div>
                <div className="field">
                  <label>Kategori</label>
                  <select value={category} onChange={(e) => setCategory(e.target.value as K3DocCategory)}>
                    {K3_DOC_CATEGORIES.map((c) => (
                      <option key={c.value} value={c.value}>{c.label}</option>
                    ))}
                  </select>
                </div>
              </div>
              <div className="field">
                <label>Judul Dokumen</label>
                <input required minLength={3} value={title} onChange={(e) => setTitle(e.target.value)} />
              </div>
              <div className="form-grid-2">
                <div className="field">
                  <label>Versi / Revisi</label>
                  <input required value={version} onChange={(e) => setVersion(e.target.value)} placeholder="Rev. 1.0" />
                </div>
                <div className="field">
                  <label>Tanggal Berlaku</label>
                  <input required value={effectiveDate} onChange={(e) => setEffectiveDate(e.target.value)} placeholder="2026-12-19" />
                </div>
              </div>
              <div className="field">
                <label>Ringkasan</label>
                <textarea required minLength={5} value={summary} onChange={(e) => setSummary(e.target.value)} />
              </div>
              <div className="field">
                <label>Isi Dokumen Lengkap</label>
                <textarea required minLength={10} style={{ minHeight: 130 }} value={content} onChange={(e) => setContent(e.target.value)} />
              </div>
              <div className="field">
                <label>Tautan Referensi (Opsional, https://...)</label>
                <input value={referenceUrl} onChange={(e) => setReferenceUrl(e.target.value)} placeholder="https://..." />
              </div>
            </div>
            <div className="modal-footer">
              <button type="button" className="btn btn-outline" onClick={() => setShowEditor(false)}>Batal</button>
              <button type="submit" className="btn btn-primary" disabled={saving}>
                {saving ? 'Menyimpan...' : editing ? 'Simpan Perubahan' : 'Publikasikan'}
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
