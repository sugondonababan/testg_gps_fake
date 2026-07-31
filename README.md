# TestG — Fake GPS (Android)

Aplikasi Android untuk mensimulasikan lokasi GPS: pilih titik di peta, lalu
perangkat akan melaporkan lokasi tersebut ke sistem (termasuk ke aplikasi lain
seperti Google Maps) lewat mekanisme mock location resmi Android.

## Fitur

- Pilih lokasi lewat peta (OpenStreetMap via Stadia Maps)
- Cari alamat/tempat
- Simpan & pilih ulang lokasi favorit
- Status lokasi palsu real-time lewat notifikasi foreground service

## Cara kerja

Menggunakan `LocationManager` test provider (`ACCESS_MOCK_LOCATION`), yang
hanya aktif setelah aplikasi ini dipilih secara manual di perangkat lewat
**Opsi Pengembang → Select mock location app**. Tanpa langkah itu, aplikasi
tidak bisa maupun tidak akan mengubah lokasi apa pun.

## Menjalankan project ini

1. Clone repo, buka di Android Studio.
2. Daftar API key gratis di [stadiamaps.com](https://stadiamaps.com) (dipakai
   untuk tile peta — lihat catatan kebijakan di bawah).
3. Buat/edit `local.properties` di root project, tambahkan:
   ```
   stadiaMapsApiKey=API_KEY_KAMU
   ```
   (`local.properties` sudah di-gitignore, jangan pernah commit API key.)
4. Sync Gradle, lalu Run.

## Kenapa bukan tile OpenStreetMap langsung?

`tile.openstreetmap.org` secara resmi melarang penggunaan langsung di aplikasi
yang didistribusikan publik (lihat [tile usage
policy](https://operations.osmfoundation.org/policies/tiles/)). Project ini
pakai Stadia Maps sebagai gantinya — datanya tetap dari OpenStreetMap, cuma
lewat penyedia yang mengizinkan pemakaian di aplikasi mobile.

## Status Play Store

Materi untuk submit ke Play Store (icon, feature graphic, screenshot, draf
listing & privacy policy) ada di folder [`play_store/`](play_store/README.md).
