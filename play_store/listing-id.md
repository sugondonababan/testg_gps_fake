# Play Store Listing — Bahasa Indonesia

> Ganti semua `[GANTI ...]` sebelum submit. Framing di bawah sengaja diposisikan
> sebagai alat testing developer/QA — JANGAN diubah ke bahasa "ubah lokasi GPS
> kamu untuk main game/dating app", karena itu meningkatkan risiko ditolak/
> di-suspend oleh Google Play (lihat CATATAN KEBIJAKAN di bagian bawah).

## Nama aplikasi (maks 30 karakter)
`[GANTI NAMA APP]`

## Deskripsi singkat (maks 80 karakter)
```
Simulasikan lokasi GPS untuk testing & debugging aplikasi berbasis lokasi
```
(80 karakter — sesuaikan jika nama app menambah panjang)

## Deskripsi lengkap (maks 4000 karakter)
```
[GANTI NAMA APP] adalah alat bantu developer dan QA engineer untuk menguji
aplikasi berbasis lokasi tanpa harus berpindah tempat secara fisik.

Dengan [GANTI NAMA APP], kamu bisa:
• Memilih titik koordinat di peta dan menjadikannya lokasi GPS simulasi
• Mencari alamat/tempat langsung dari kotak pencarian
• Menyimpan beberapa lokasi favorit untuk diuji ulang dengan cepat
• Melihat status lokasi simulasi secara real-time lewat notifikasi

CARA KERJA
Aplikasi ini menggunakan mekanisme resmi Android untuk aplikasi mock location
(android.permission.ACCESS_MOCK_LOCATION). Fitur ini HANYA aktif setelah kamu
memilih aplikasi ini secara eksplisit di menu Opsi Pengembang → "Select mock
location app" pada perangkat Android kamu sendiri. Tanpa langkah ini, aplikasi
tidak dapat maupun tidak akan mengubah lokasi apa pun.

UNTUK SIAPA APLIKASI INI
[GANTI NAMA APP] ditujukan untuk developer, QA engineer, dan tester yang
membutuhkan cara cepat mensimulasikan berbagai lokasi geografis saat menguji
aplikasi navigasi, logistik, atau fitur berbasis lokasi lainnya — di perangkat
sungguhan maupun emulator.

[GANTI: tambahkan detail lain sesuai kebutuhan, mis. dukungan bahasa, rentang
Android yang didukung, dsb.]
```

## Grafis
- Ikon: `icon-512.png` (512×512)
- Feature graphic: `feature-graphic-1024x500.png` (1024×500)
- Screenshot: folder `screenshots/` (minimal 2, disarankan 4–8)

## Kategori
Alat (Tools) — atau Produktivitas, tergantung kebijakan terbaru Play Console saat submit.

## Tag konten / Data safety
Lihat `data-safety-notes.md`.

---

## CATATAN KEBIJAKAN (baca sebelum submit)

Google Play memiliki riwayat menindak aplikasi "fake GPS" yang dianggap
memfasilitasi kecurangan pada aplikasi lain (game berbasis lokasi, aplikasi
kencan, dsb.) di bawah kebijakan **Deceptive Behavior** dan **Location**.
Untuk memperbesar peluang lolos review:

1. **Jangan** menyebut nama aplikasi pihak ketiga (mis. nama game atau aplikasi
   kencan tertentu) di listing, screenshot, atau deskripsi — walau hanya
   sebagai contoh.
2. **Selalu** posisikan sebagai alat testing/QA untuk developer, bukan untuk
   "mengelabui" aplikasi lain.
3. Jelaskan secara eksplisit di deskripsi bahwa fitur ini butuh Opsi Pengembang
   diaktifkan secara manual — ini bukti bahwa app tidak menyembunyikan
   perilakunya dari pengguna maupun dari Google.
4. Siapkan **Privacy Policy** yang bisa diakses publik (URL) — wajib karena
   aplikasi meminta izin lokasi. Draf tersedia di `privacy-policy-draft.md`,
   tapi kamu harus meng-host-nya sendiri (mis. GitHub Pages, Google Sites)
   dan menempelkan URL-nya di Play Console.
5. Isi **Data Safety form** di Play Console sesuai `data-safety-notes.md`.
6. Google tetap berhak menolak/menangguhkan aplikasi kategori ini kapan saja
   sesuai kebijakan yang berlaku saat submission — tidak ada jaminan lolos
   walau semua langkah di atas diikuti.
