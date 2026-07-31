# Play Store submission assets — TestG

Status per 2026-07-26. Semua `[GANTI ...]` di file-file ini harus diisi sebelum submit.

## Sudah siap

| File | Keterangan |
|---|---|
| `icon-512.png` | Hi-res icon 512×512, upload di Play Console → Store listing → App icon |
| `feature-graphic-1024x500.png` | Feature graphic, upload di Play Console → Store listing |
| `listing-id.md` | Nama app, deskripsi singkat/lengkap, catatan kebijakan |
| `privacy-policy-draft.md` | Draf privacy policy — **wajib di-host di URL publik** sebelum ditempel ke Play Console |
| `data-safety-notes.md` | Panduan mengisi form "Data safety" di Play Console |
| `screenshots/01-map-pin.png` | Peta dengan pin lokasi, alamat, tombol Mulai |
| `screenshots/02-search.png` | Hasil pencarian alamat |
| `screenshots/03-running.png` | Status lokasi palsu aktif (pin biru, tombol Berhenti) |
| `screenshots/04-favorites-filled.png` | Bottom sheet lokasi favorit terisi |

Semua screenshot diambil langsung dari APK yang jalan di emulator dengan tile
Stadia Maps yang sudah terpasang API key asli — bukan mockup. Fitur mock
location juga sudah diverifikasi bekerja end-to-end (lihat `03-running.png`).

Icon di atas juga sudah dipakai sebagai launcher icon aplikasi yang sebenarnya
(`app/src/main/res/drawable/ic_launcher_foreground.xml` & `ic_launcher_background.xml`),
supaya ikon di listing Play Store konsisten dengan ikon yang muncul di HP pengguna
setelah install — Google mensyaratkan keduanya cocok.

## Yang masih perlu kamu lakukan

1. **Isi semua `[GANTI ...]`** di `listing-id.md` dan `privacy-policy-draft.md`
   — terutama nama aplikasi final (belum ditentukan, masih placeholder).

2. **Host privacy policy** dari `privacy-policy-draft.md` di URL publik (GitHub
   Pages / Google Sites / dsb), lalu tempel URL-nya di Play Console → App content
   → Privacy policy.

3. **Isi Content rating questionnaire** dan **Data safety form** di Play Console
   (panduan Data safety ada di `data-safety-notes.md`).

4. **Buat release keystore** untuk app bundle yang di-upload (belum dibuat sama
   sekali di project ini — build saat ini hanya pakai debug signing). Android
   Studio: Build → Generate Signed App Bundle / APK → Create new... Simpan
   keystore & password-nya baik-baik, hilang = tidak bisa update app selamanya.

5. **Baca ulang CATATAN KEBIJAKAN** di bagian bawah `listing-id.md` sebelum
   submit — kategori "fake GPS" termasuk yang sering ditindak Google Play.

6. **Jaga kerahasiaan API key Stadia Maps** di `local.properties` — sudah
   gitignored, tapi kalau kamu pindah project atau share source code, jangan
   ikut kirim file itu.
