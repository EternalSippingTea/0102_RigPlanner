# RigPlanner (Aplikasi Android)

**RigPlanner** adalah aplikasi Android untuk merencanakan konfigurasi PC gaming. Pengguna memilih komponen, melihat total biaya terhadap anggaran, dan memeriksa kecocokan antarkomponen. Dibuat dengan **Kotlin** dan **Jetpack Compose** memakai arsitektur **MVVM**, serta terhubung ke backend REST API buatan sendiri. Proyek akhir mata kuliah **Pengembangan Aplikasi Mobile 2026**.

- **Mahasiswa:** Farhan Rasyid Mustaqim (NIM `20240140102`)
- **Repositori Mobile (Android):** [0102_RigPlanner](https://github.com/EternalSippingTea/0102_RigPlanner)
- **Repositori Backend:** [0102_API_RigPlanner](https://github.com/EternalSippingTea/0102_API_RigPlanner)

---

## 1. Ringkasan Fitur

| No | Fitur | Yang dapat dilakukan |
| :-: | :--- | :--- |
| 3.1 | Autentikasi | Daftar, masuk, dan keluar. Token diperbarui otomatis saat kedaluwarsa |
| 3.2 | Katalog Komponen (CRUDS) | Mencari dan menyaring komponen, serta mengelola komponen kustom |
| 3.3 | Konfigurasi PC (CRUDS) | Membuat dan mengelola rencana rakitan PC beserta anggarannya |
| 3.4 | Komponen pada Konfigurasi (CRUDS) | Memasang, mengganti, mengubah jumlah, dan melepas komponen |
| 3.5 | Kompatibilitas & Estimasi Biaya | Melihat total biaya, selisih anggaran, dan hasil aturan K-01 sampai K-04 |
| 3.6 | Wishlist (CRUDS) | Mencatat komponen incaran, target harga, dan prioritas |
| 3.7 | Catatan Upgrade (CRUDS) | Mencatat rencana upgrade dan menandainya selesai |
| 3.8 | Ekspor & File Lokal | Menyimpan ringkasan ke `.txt` atau `.csv`, lalu membacanya di aplikasi |

Nomor fitur mengikuti Bab 3 pada SRS.

### Teknologi

| Kebutuhan | Library |
| :--- | :--- |
| Antarmuka | Jetpack Compose, Material 3 |
| Navigasi | Navigation Compose |
| State | Lifecycle ViewModel |
| Koneksi API | Retrofit, OkHttp, Kotlinx Serialization |
| Penyimpanan token | DataStore Preferences |

---

## 2. Status Pengembangan

**Legenda:** ✅ Selesai | 🚧 Sedang dikerjakan | ⬜ Belum dimulai

| Modul / Komponen | Status | Catatan |
| :--- | :-: | :--- |
| Navigasi & bilah menu bawah | ✅ | `uicontroller/PetaNavigasi.kt`. |
| Koneksi API & token JWT | ✅ | `apiservice/`, `repositori/auth/`. |
| Autentikasi | ✅ | Login, register, dan logout. |
| Beranda | ✅ | Ringkasan jumlah data dan pintasan fitur. |
| Katalog Komponen | ✅ | Pencarian, filter, urutan harga, dan 20 item per halaman. |
| Konfigurasi PC & Pilih Komponen | ✅ | Satu komponen per kategori, jumlah 1–4 untuk RAM dan Storage. |
| Kompatibilitas & Estimasi Biaya | ✅ | Dihitung oleh backend, ditampilkan pada detail konfigurasi. |
| Wishlist | ✅ | Tambah dari menu Wishlist atau detail komponen, penanda "Di bawah target", dan ekspor. |
| Catatan Upgrade | ✅ | Filter konfigurasi, status, dan prioritas. |
| Ekspor & File Tersimpan | ✅ | Setiap akun memiliki folder berkas sendiri. |
| Profil & Bantuan | ✅ | Info akun, panduan singkat, dan batasan aplikasi. |
| Validasi formulir | ✅ | `viewmodel/Validasi.kt`, dengan 14 unit test bersama pesan galat. |
| Penanganan galat & sesi | ✅ | Aplikasi tetap berjalan saat backend mati, dan Login menampilkan pesan jika sesi berakhir. |
| Tema aplikasi | ✅ | Navy dan emas, tema terang dan gelap, orientasi portrait (`ui/theme/`). |

---

## 3. Progress Mingguan

Berikut progress pengembangan berdasarkan riwayat commit.

### 23 – 29 November 2026

**Senin, 23 November 2026**
- **Setup Proyek:** Proyek Android awal dengan Jetpack Compose ([`6e9efa3`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/6e9efa3)).

### 30 November – 6 Desember 2026

**Jumat, 4 Desember 2026**
- **Perancangan:** Revisi SRS ke versi 0.2 (minimal Android 7.0, backend lokal, dan 6 tabel database). Belum ada commit kode pada minggu ini.

### 7 – 13 Desember 2026

**Senin, 7 Desember 2026**
- **Dependensi:** Library jaringan, navigasi, DataStore, dan serialization ([`9280c80`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/9280c80)).
- **Dasar Navigasi:** Interface `DestinasiNavigasi` dan destinasi Login ([`7e81727`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/7e81727), [`0723d43`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/0723d43)).

### 14 – 20 Desember 2026

- Tidak ada perubahan pada aplikasi. Pengerjaan minggu ini ada di [backend](https://github.com/EternalSippingTea/0102_API_RigPlanner#3-progress-mingguan).

### 21 – 27 Desember 2026

**Kamis, 24 Desember 2026**
- **Rute Autentikasi & Beranda:** Destinasi Login, Register, dan Beranda ([`9bc3655`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/9bc3655), [`bc6a36d`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/bc6a36d), [`a9464f1`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/a9464f1), [`472a74e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/472a74e)).
- **Rute Catatan:** Destinasi daftar, form, dan detail catatan ([`3ff2a9e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/3ff2a9e), [`bab168f`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/bab168f), [`2d82f99`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/2d82f99)).

**Jumat, 25 Desember 2026**
- **Rute Lainnya:** Destinasi file, katalog, komponen, konfigurasi, wishlist, dan profil ([`c197f4e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/c197f4e), [`68dd389`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/68dd389), [`31f98fd`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/31f98fd), [`b2bc77d`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/b2bc77d), [`0f3ce9d`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/0f3ce9d), [`0bf68c8`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/0bf68c8), [`2673e10`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/2673e10), [`cc78f63`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/cc78f63), [`7bdb90c`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/7bdb90c), [`fd80723`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/fd80723), [`2e09fde`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/2e09fde), [`ad909b3`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/ad909b3), [`5f6f8d3`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/5f6f8d3)).
- **Model Data:** Format angka dan tanggal, serta model autentikasi, berkas, catatan, komponen, konfigurasi, dan wishlist ([`2fb7c70`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/2fb7c70), [`c9bd99b`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/c9bd99b), [`1d037d1`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/1d037d1), [`22ce422`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/22ce422), [`13400ed`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/13400ed), [`90c8b62`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/90c8b62), [`12bc56f`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/12bc56f), [`ab7b783`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/ab7b783)).
- **Koneksi API & Token:** Daftar endpoint Retrofit, penyimpanan token di DataStore, dan pembaruan token otomatis ([`c64f812`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/c64f812), [`2b55577`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/2b55577), [`2e86266`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/2e86266), [`5033be4`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/5033be4)).

### 28 Desember 2026 – 3 Januari 2027

**Selasa, 29 Desember 2026**
- **Repository:** Catatan, berkas, komponen, konfigurasi, dan wishlist, beserta `ContainerApp` ([`18fa394`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/18fa394), [`b904ba7`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/b904ba7), [`205538e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/205538e), [`81cf3ba`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/81cf3ba), [`d4aa969`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/d4aa969), [`f796c75`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/f796c75)).
- **Dasar ViewModel:** Status layar, pesan galat, dan validasi formulir ([`b8e8f53`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/b8e8f53), [`6c9673e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/6c9673e), [`a474b1d`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/a474b1d)).
- **ViewModel Autentikasi & Beranda:** Sesi, login, register, dan beranda ([`7f64723`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/7f64723), [`39e0fa2`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/39e0fa2), [`b187e8f`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/b187e8f), [`8ca9bc5`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/8ca9bc5)).
- **ViewModel Catatan, File & Katalog:** Daftar, form, dan detail catatan, berkas tersimpan, serta katalog ([`cf89048`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/cf89048), [`2859b12`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/2859b12), [`ced7c26`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/ced7c26), [`2364af1`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/2364af1), [`ca86f42`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/ca86f42), [`1ce05f4`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/1ce05f4)).

**Rabu, 30 Desember 2026**
- **ViewModel Komponen & Konfigurasi:** Form dan detail komponen, daftar, form, dan detail konfigurasi, serta pilih komponen ([`84d77fd`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/84d77fd), [`f249e9e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/f249e9e), [`24de587`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/24de587), [`8f0ac92`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/8f0ac92), [`01023c7`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/01023c7), [`c5b0ba0`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/c5b0ba0)).
- **ViewModel Wishlist & Profil:** Daftar, form, dan detail wishlist, profil, serta penyedia ViewModel ([`8c046f7`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/8c046f7), [`6ba7fff`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/6ba7fff), [`aec2839`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/aec2839), [`e1e8937`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/e1e8937), [`655a31b`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/655a31b)).
- **Unit Test & Komponen UI:** Pengujian validasi dan pesan galat, serta komponen antarmuka bersama ([`9c8a1d1`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/9c8a1d1), [`c3c1eb4`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/c3c1eb4), [`7159563`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/7159563), [`726a98d`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/726a98d), [`c83f579`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/c83f579)).
- **Halaman Autentikasi, Beranda & Profil:** Login, register, beranda, dan profil ([`d28fc01`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/d28fc01), [`9acdc98`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/9acdc98), [`3869358`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/3869358), [`a846a4a`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/a846a4a)).
- **Halaman Catatan & File:** Daftar, detail, dan form catatan, serta berkas tersimpan dan isinya ([`6d4e9ca`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/6d4e9ca), [`34f1bf6`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/34f1bf6), [`8727e7c`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/8727e7c), [`a4b9d5f`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/a4b9d5f)).
- **Halaman Katalog, Konfigurasi & Wishlist:** Katalog, komponen, konfigurasi, pilih komponen, dan wishlist ([`10fa648`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/10fa648), [`c71848b`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/c71848b), [`4c28c07`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/4c28c07), [`b9765ed`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/b9765ed), [`92781ac`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/92781ac), [`5693040`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/5693040)).
- **Integrasi Aplikasi:** Peta navigasi, teks dan izin jaringan, serta `MainActivity` ([`c853e92`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/c853e92), [`b678d16`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/b678d16), [`919eef7`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/919eef7), [`9943217`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/9943217), [`0e47304`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/0e47304)).
- **Tema & Orientasi:** Warna navy dan emas, ukuran huruf yang lebih kecil, dan orientasi portrait ([`e556133`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/e556133), [`b7ab599`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/b7ab599), [`f95fe2a`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/f95fe2a)).
- **README:** Dokumentasi repositori ([`86a303e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/86a303e)).

**Jumat, 1 Januari 2027**
- **Sesi Berakhir:** Status sesi berakhir disimpan dan ditampilkan di Login ([`1112af6`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/1112af6), [`238bd3c`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/238bd3c)).
- **Penanganan Galat:** Beranda tidak crash saat backend mati, pesan khusus ekspor gagal beserta unit test, dan ekspor wishlist kosong ditolak ([`61f25e4`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/61f25e4), [`47bc490`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/47bc490), [`76e1b6e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/76e1b6e)).
- **Filter & Catatan:** Filter kategori komponen terpasang, filter konfigurasi pada catatan, dan pesan jika belum ada konfigurasi ([`dc95788`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/dc95788), [`a34059c`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/a34059c), [`a9d8d38`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/a9d8d38), [`027bb58`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/027bb58)).
- **Tampilan Baru:** Kartu, filter, dan bilah atas yang seragam di semua halaman ([`7c5e6e4`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/7c5e6e4), [`7206716`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/7206716), [`c974c3e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/c974c3e), [`cbfcbd7`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/cbfcbd7), [`ecbe0a0`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/ecbe0a0), [`eda4d16`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/eda4d16), [`d312a32`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/d312a32), [`d7327a6`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/d7327a6), [`4d7ba78`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/4d7ba78), [`3919d06`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/3919d06)).
- **Navigasi Wishlist:** Tambah wishlist langsung dari menu Wishlist ([`b87c7ca`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/b87c7ca), [`3dd7025`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/3dd7025)).
- **Galat Formulir:** Galat jaringan dan server tampil sebagai snackbar di semua formulir ([`6c173c2`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/6c173c2), [`732e669`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/732e669), [`f4edad7`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/f4edad7), [`9b6856d`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/9b6856d), [`353118e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/353118e), [`0ea0dd4`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/0ea0dd4), [`23f857a`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/23f857a)).
- **Pesan Galat:** Jawaban server yang rusak mendapat pesan Bahasa Indonesia, dan format Rupiah pada pesan validasi ([`a152dd4`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/a152dd4), [`ba9088b`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/ba9088b)).
- **Ekspor & Katalog:** Ekspor memakai data terbaru dari backend, dan komponen tidak ganda saat memuat halaman berikutnya ([`4ed0c8e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/4ed0c8e), [`689756e`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/689756e), [`0c343bf`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/0c343bf)).
- **Android 17:** `targetSdk` menjadi 36 ([`825047a`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/825047a)).
- **Detail Catatan:** Catatan pada detail konfigurasi dapat dibuka ([`ae3ec34`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/ae3ec34), [`77123cb`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/77123cb)).
- **Berkas Ekspor:** Status kompatibilitas ditulis dengan teks yang mudah dibaca ([`00fa16d`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/00fa16d), [`8cfb9cc`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/8cfb9cc)).
- **Nama Tombol & Pesan:** Nama tombol mengikuti SRS, dan pesan angka spesifikasi sama dengan backend ([`b7b29fb`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/b7b29fb), [`5a6c062`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/5a6c062), [`42a67c0`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/42a67c0), [`f52e49d`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/f52e49d), [`c4fede3`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/c4fede3)).
- **README:** Pembaruan status fitur dan progres ([`54274a6`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/54274a6), [`833edc7`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/833edc7), [`625e9d9`](https://github.com/EternalSippingTea/0102_RigPlanner/commit/625e9d9)).

---

## 4. Cara Menjalankan

### Prasyarat

- Android Studio dengan Android SDK 37 dan JDK 17 atau lebih baru.
- Emulator atau HP dengan Android 7.0 (API 24) atau lebih baru.
- Backend [0102_API_RigPlanner](https://github.com/EternalSippingTea/0102_API_RigPlanner) yang sudah berjalan di laptop pada port 3000.

### Emulator atau HP dengan Kabel USB

1. Jalankan backend, lalu pastikan `http://localhost:3000/health` dapat dibuka di laptop.
2. Buka folder proyek ini di Android Studio dan tunggu Gradle Sync selesai.
3. Nyalakan emulator, atau sambungkan HP dengan **USB debugging** aktif.
4. Hubungkan port HP/emulator ke laptop. Ulangi setiap kali perangkat disambungkan kembali:

   ```bash
   adb reverse tcp:3000 tcp:3000
   ```

5. Tekan **Run** di Android Studio, daftar akun, lalu masuk.

### HP dengan Wi-Fi

1. Sambungkan HP dan laptop ke Wi-Fi yang sama.
2. Ubah `baseUrl` pada `repositori/ContainerApp.kt` menjadi alamat IP laptop, misalnya:

   ```kotlin
   private val baseUrl = "http://192.168.1.10:3000/api/v1/"
   ```

3. Tekan **Run**. Jika tidak terhubung, pastikan firewall laptop mengizinkan port 3000.

Aplikasi memakai `targetSdk 36` supaya HP Android 17 tetap dapat terhubung lewat Wi-Fi tanpa izin tambahan.

### Unit Test

Unit test tidak membutuhkan HP atau backend:

```bash
./gradlew testDebugUnitTest
```

Pada PowerShell, gunakan `.\gradlew testDebugUnitTest`.

---

## 5. Struktur Repositori

```text
0102_RigPlanner/
├── app/src/main/java/com/example/rigplanner_finalproject/
│   ├── apiservice/      # Daftar endpoint backend (Retrofit)
│   ├── modeldata/       # Model data dan state formulir
│   ├── repositori/      # Sumber data: API, token, dan berkas lokal
│   ├── ui/theme/        # Warna dan tipografi
│   ├── uicontroller/    # Rute dan peta navigasi
│   ├── view/            # Halaman Jetpack Compose
│   ├── viewmodel/       # State, validasi, dan logika tampilan
│   └── MainActivity.kt
├── app/src/main/res/    # Teks, tema, dan konfigurasi jaringan
├── app/src/test/        # Unit test
├── gradle/libs.versions.toml
└── README.md
```

Alur data: **View → ViewModel → Repository → API atau berkas lokal**.
