# Kebijakan Privasi — [GANTI NAMA APP]

> Draf ini HARUS di-host di URL publik (mis. GitHub Pages, Google Sites, Notion
> publik) sebelum ditempel ke Play Console → App content → Privacy Policy.
> Ganti semua `[GANTI ...]` dan sesuaikan dengan kondisi nyata sebelum publish.

**Terakhir diperbarui:** [GANTI TANGGAL]

[GANTI NAMA APP] ("Aplikasi") dikembangkan oleh [GANTI NAMA PENGEMBANG / EMAIL
KONTAK]. Kebijakan ini menjelaskan bagaimana Aplikasi menangani data pengguna.

## Data yang Diakses

- **Lokasi (Location).** Aplikasi meminta izin lokasi (`ACCESS_FINE_LOCATION`,
  `ACCESS_COARSE_LOCATION`) untuk menampilkan peta dan memungkinkan pengguna
  memilih titik koordinat. Koordinat yang dipilih pengguna digunakan untuk
  membuat lokasi GPS simulasi (mock location) pada perangkat pengguna sendiri,
  melalui mekanisme resmi Android (`ACCESS_MOCK_LOCATION`) yang hanya aktif
  setelah pengguna secara eksplisit mengaktifkannya di Opsi Pengembang.
- **Pencarian alamat.** Kata kunci yang diketik pengguna di kotak pencarian
  dikirim ke layanan geocoding pihak ketiga OpenStreetMap Nominatim
  (nominatim.openstreetmap.org) untuk menghasilkan koordinat. Lihat kebijakan
  privasi OpenStreetMap Foundation untuk detail penanganan data di sisi
  mereka: https://osmfoundation.org/wiki/Privacy_Policy
- **Lokasi favorit.** Nama dan koordinat yang disimpan pengguna sebagai
  favorit disimpan **secara lokal** di perangkat (SharedPreferences) dan tidak
  dikirim ke server mana pun yang dikelola oleh [GANTI NAMA APP].

## Data yang TIDAK Dikumpulkan

Aplikasi tidak mengumpulkan, menyimpan, atau membagikan data pribadi pengguna
(nama, email, kontak, dsb.) ke server milik pengembang, karena Aplikasi tidak
memiliki server backend. [GANTI JIKA TIDAK SESUAI — misalnya jika kamu
menambahkan analytics/crash reporting nantinya, bagian ini WAJIB diperbarui.]

## Berbagi Data ke Pihak Ketiga

- Permintaan pencarian alamat diteruskan ke OpenStreetMap Nominatim sesuai
  kebutuhan fitur pencarian (lihat di atas).
- Aplikasi tidak menjual atau membagikan data lokasi ke pengiklan atau broker
  data.

## Keamanan

Data favorit disimpan lokal di perangkat pengguna dan terhapus otomatis jika
pengguna meng-uninstall Aplikasi atau menghapus datanya lewat pengaturan
sistem Android.

## Hak Pengguna

Pengguna dapat mencabut izin lokasi kapan saja melalui Pengaturan sistem
Android, dan dapat menghapus seluruh data lokal Aplikasi melalui
Pengaturan → Aplikasi → [GANTI NAMA APP] → Hapus data.

## Kontak

Pertanyaan terkait kebijakan privasi ini dapat dikirim ke:
**[GANTI EMAIL KONTAK]**

---
*Catatan: draf ini bersifat teknis berdasarkan permission dan fitur yang ada
di kode aplikasi saat draf ini dibuat. Ini bukan nasihat hukum — pertimbangkan
review oleh yang berkompeten jika app akan didistribusikan secara luas atau ke
wilayah dengan regulasi privasi ketat (mis. GDPR Eropa).*
