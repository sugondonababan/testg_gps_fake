# Catatan untuk Play Console → App content → Data safety

Isi form "Data safety" di Play Console berdasarkan apa yang benar-benar
dilakukan kode saat draf ini ditulis. Update draf ini jika kamu menambah
fitur baru (mis. analytics, login, iklan).

## Location

- **Approximate location** & **Precise location**: Collected = Ya (via
  `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`), Shared = Tidak.
  Tujuan: "App functionality" (memilih titik di peta & mensimulasikan lokasi).
  Data diproses di perangkat, tidak dikirim ke server milik pengembang.
  Opsional untuk dihapus pengguna: ya, lewat uninstall / clear app data.

## Search terms yang dikirim ke pihak ketiga

- Kata kunci pencarian alamat dikirim ke **OpenStreetMap Nominatim** (server
  pihak ketiga, bukan dikendalikan pengembang) untuk fitur pencarian tempat.
  Ini sebaiknya dicatat di bagian "Data shared with third parties" jika Play
  Console meminta rincian endpoint pihak ketiga yang dipanggil aplikasi.

## Data yang TIDAK dikumpulkan

- Personal info (nama, email, nomor telepon)
- Financial info
- Contacts, SMS, foto, file
- Analytics / advertising ID
- App activity di luar penggunaan lokasi itu sendiri

[GANTI jika kamu menambahkan SDK analytics/iklan apa pun — form ini harus
selalu cocok dengan kode yang sebenarnya di-ship, karena Google memverifikasi
dan aplikasi bisa ditolak/disuspend jika deklarasi tidak sesuai kenyataan.]

## Security practices yang bisa dicentang

- Data dienkripsi saat transit: **Ya** (semua request pakai HTTPS — lihat
  `NominatimClient.kt` dan endpoint Stadia Maps yang keduanya `https://`).
- Pengguna bisa meminta penghapusan data: **Ya**, karena satu-satunya data
  tersimpan (favorit) hanya ada lokal di perangkat pengguna sendiri.
