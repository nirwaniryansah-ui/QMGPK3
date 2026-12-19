# K3 QM-GP — Versi Web (Vercel)

Aplikasi web terpisah untuk **Divisi QM-GP, Departemen Quality Management, PT. TTRI** yang terhubung langsung ke database **Firebase Firestore** yang sama dengan aplikasi Android.

## Cara Deploy di Vercel

1. Sinkronkan repositori ini ke **GitHub**.
2. Di **Vercel** → buka proyek Anda (`qmgpk3`) → **Settings** → **General** → **Root Directory**, isi:
   ```
   web
   ```
   lalu simpan. (Framework preset akan terdeteksi otomatis sebagai **Vite**.)
3. Buat **Web App** di **Firebase Console** (`gen-lang-client-0464259358` → Project Settings → Your apps → ikon `</>`) bila belum ada, lalu salin nilai konfigurasinya ke **Vercel → Settings → Environment Variables**:
   - `VITE_FIREBASE_API_KEY`
   - `VITE_FIREBASE_AUTH_DOMAIN` (`gen-lang-client-0464259358.firebaseapp.com`)
   - `VITE_FIREBASE_PROJECT_ID` (`gen-lang-client-0464259358`)
   - `VITE_FIREBASE_STORAGE_BUCKET` (`gen-lang-client-0464259358.firebasestorage.app`)
   - `VITE_FIREBASE_MESSAGING_SENDER_ID` (`710214227391`)
   - `VITE_FIREBASE_APP_ID`
   - `VITE_FIREBASE_DATABASE_ID` (`ai-studio-android-k3qmgp-fa21f642-5a50-4857-8e17-04df93da96fb`)
4. Di **Firebase Console → Authentication → Settings → Authorized domains**, tambahkan domain Vercel Anda (contoh: `qmgpk3.vercel.app`) agar Login Google berfungsi.
5. Di Vercel, klik **Redeploy**.

## Jalankan Secara Lokal

```bash
cd web
cp .env.example .env
# Lengkapi nilai VITE_FIREBASE_API_KEY dan VITE_FIREBASE_APP_ID di .env
npm install
npm run dev
```
