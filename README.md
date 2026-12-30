# GowesKuy — Aplikasi Peminjaman Sepeda Kampus

**GowesKuy** adalah aplikasi mobile Android berbasis **Jetpack Compose** yang terintegrasi dengan **REST API PHP & MySQL** untuk mempermudah operasional peminjaman, pengembalian, pengelolaan armada, serta pelaporan kendala sepeda di lingkungan kampus.

## 1. Fitur Utama

### Autentikasi & Manajemen Sesi

* **Login Multi-Peran:** Mendukung masuk sebagai **Mahasiswa** (menggunakan NIM) maupun **Petugas / Satpam** (menggunakan Kode Petugas).
* **Registrasi Mahasiswa:** Pendaftaran mandiri khusus mahasiswa dengan validasi ketat (NIM wajib berupa angka minimal 5 digit, pengecekan duplikasi, dan konfirmasi kata sandi).
* **Persistensi Sesi & Profil:** Penyimpanan token sesi otomatis menggunakan `SharedPreferences`, halaman profil lengkap dengan inisial avatar, serta konfirmasi aman saat keluar (*logout*).

### Fitur Mahasiswa

* **Pantau Stasiun & Armada:** Melihat daftar stasiun kampus, status operasional (`Buka`/`Tutup`), sisa slot parkir, dan jumlah unit sepeda yang tersedia secara *real-time*.
* **Pemesanan & Pengembalian:** Memesan unit sepeda yang tersedia, membatalkan pesanan yang belum diambil, serta mengajukan pengembalian ke stasiun tujuan yang masih memiliki slot kosong.
* **Bukti Sewa Luring (`.txt`):** Menyimpan dan menampilkan pratinjau struk transaksi yang telah selesai dalam format teks (`.txt`) langsung di penyimpanan lokal perangkat.
* **Laporan Kendala:** Mengirim laporan kerusakan atau kendala unit sepeda dengan opsi menautkan riwayat penyewaan terkait.

### Fitur Petugas (Satpam)

* **Kelola Armada (CRUD Stasiun & Sepeda):** Menambah, mengubah, dan menghapus data stasiun maupun unit sepeda dengan proteksi integritas data (penolakan kode duplikat, batas kapasitas di bawah jumlah unit terparkir, slot penuh, dan larangan menghapus stasiun yang masih berisi unit).
* **Ubah Status & Relokasi Cepat:** Mengubah kondisi unit (`Tersedia`/`Perbaikan`) dan memindahkan lokasi stasiun, dengan penguncian otomatis apabila unit sedang terikat transaksi aktif (`Dipesan`/`Dipinjam`).
* **Verifikasi Transaksi:** Menyetujui penyerahan sepeda (`Serahkan`), menolak pesanan (`Tolak`), serta memverifikasi pengembalian beserta pemeriksaan kondisi fisik sepeda (`Layak`/`Perbaikan`).
* **Tindak Lanjut Laporan:** Memantau laporan kendala dari mahasiswa dan memperbarui status penanganannya (`Baru` $\rightarrow$ `Ditindaklanjuti` $\rightarrow$ `Selesai`).

## 2. Teknologi yang Digunakan

* **Aplikasi Android:**
  * Bahasa: Kotlin
  * UI Toolkit: Jetpack Compose (Material 3)
  * Arsitektur: MVVM (*Model-View-ViewModel*)
  * Jaringan: Retrofit, OkHttp, & Kotlinx Serialization
* **Backend & Basis Data:**
  * Bahasa: PHP 8.x (REST API)
  * Database: MySQL / MariaDB
  * Server Lokal: Laragon (Apache + MySQL)
  * Autentikasi: Bearer Token (JWT) & Password Hashing (`PASSWORD_BCRYPT`)

## 3. Panduan Instalasi & Menjalankan Proyek

### Konfigurasi Backend (PHP & MySQL)

1. Pastikan **Laragon** (Apache & MySQL) sudah terpasang dan berjalan.
2. Letakkan folder repositori API (`0174_API_GowesKuy`) di dalam direktori `www` Laragon (contoh: `C:\laragon\www\0174_API_GowesKuy`).
3. Buat basis data baru bernama `goweskuy_db` melalui **HeidiSQL** atau **phpMyAdmin**.
4. Impor berkas skema dan data awal `goweskuy.sql` ke dalam database `goweskuy_db`.
5. Pastikan endpoint lokal dapat diakses melalui peramban atau terminal pada alamat:
   ```
   http://localhost/0174_API_GowesKuy/api/v1/
   ```

### Konfigurasi Aplikasi Android

1. Buka proyek Android menggunakan **Android Studio**.
2. Lakukan **Gradle Sync** hingga seluruh dependensi terunduh sempurna.
3. Periksa konfigurasi `baseUrl` pada berkas `ContainerApp.kt`:
   * Untuk **Android Emulator**:
     ```
     http://10.0.2.2/0174_API_GowesKuy/api/v1/
     ```
   * Untuk **Perangkat Fisik (HP)** dalam satu jaringan Wi-Fi yang sama, ganti `10.0.2.2` dengan alamat IPv4 lokal komputer server.
4. Jalankan aplikasi (**Run**) ke Emulator atau perangkat Android.

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek GowesKuy yang direkonstruksi secara riil berdasarkan riwayat git commit pada cabang `master`:

📅 **Minggu 1 (25 November 2026)**

* **Inisialisasi Repositori** (`072e214`): Melakukan *initial commit* struktur proyek Android sebagai titik awal pengembangan aplikasi GowesKuy.

📅 **Minggu 2 (6 Desember 2026)**

* **Setup Dependensi & Manifest** (`28ccbc6`, `305b9e7`): Mengonfigurasi dependensi MVVM, Navigation Compose, Retrofit, OkHttp, dan Kotlinx Serialization pada Gradle, serta menambahkan izin internet, `cleartextTraffic` untuk koneksi HTTP lokal, dan penguncian orientasi layar potret pada `AndroidManifest.xml`.
* **Pondasi Resource & Desain Awal** (`14cc136`, `42efd59`, `2c68d7b`, `d7de17d`, `3b62a4e`, `4a6431d`): Mendefinisikan ukuran *padding* pada `dimens.xml`, melengkapi teks antarmuka pada `strings.xml` (autentikasi, aksi umum, dan judul layar Mahasiswa maupun Satpam), menambahkan ikon galat koneksi `ic_connection_error.xml`, serta menyiapkan daftar warna utama dan indikator status pada `colors.xml`.

📅 **Minggu 3 (13 Desember 2026)**

* **Manajemen Sesi Lokal** (`d01e41e`): Membangun kelas `SessionManager` berbasis `SharedPreferences` untuk menyimpan, membaca, dan menghapus token JWT serta data sesi pengguna.

📅 **Minggu 4 (20 Desember 2026)**

* **Penyimpanan Bukti Luring & Model Data** (`fe68dbc`, `f22da9d`, `4beaff6`, `faedd60`, `91f19c9`, `07ffe3e`, `6e825e0`): Membuat `BuktiSewaStorage` untuk menyimpan dan membaca struk transaksi `.txt` secara luring, serta menyusun seluruh model data, respons API, dan UI state formulir (`ResponseApi`, `DataPengguna`, `DataStasiun`, `DataSepeda`, `DataPenyewaan` beserta format durasi, dan `DataLaporan`).
* **Lapisan Jaringan, Repositori, & Injeksi Dependensi** (`5f19ddb`, `ac17608`, `ad4dcbe`, `9c0e6a1`, `4283630`): Mengimplementasikan `AuthInterceptor` untuk menyisipkan header Bearer JWT otomatis, kontrak endpoint `ServiceApiGowesKuy`, pembungkus `HasilApi`, `RepositoryGowesKuy` beserta penanganan *refresh token*, serta `ContainerApp` dan `AplikasiGowesKuy` untuk injeksi dependensi.

📅 **Minggu 5 (23 Desember 2026 - 26 Desember 2026)**

* **Penyelarasan Tema & Rute Navigasi** (`f5d4588`, `6c2d51d`, `4a40ac0`, `8506b2a`, `2271d23`, `bdcf3ff`): Memperbarui palet warna Material 3 (merah marun, kuning emas, hijau, latar krem) pada `colors.xml`, menambahkan string navigasi tambahan, serta mendefinisikan kontrak `DestinasiNavigasi` beserta rute `DestinasiAuth`, `DestinasiMahasiswa`, dan `DestinasiSatpam`.
* **Implementasi Seluruh ViewModel & Komponen UI Bersama** (`eda6b82`, `c41ccf4`, `7bae3c7`, `c16e7f3`, `e58cec7`, `0d20d1c`, `8dbad07`, `68e1ae6`, `cc640e8`, `445836e`, `d863108`): Membangun seluruh ViewModel untuk autentikasi, fitur Mahasiswa, dan operasional Satpam, merakit `PenyediaViewModel` sebagai factory, serta membuat komponen antarmuka reusable pada `KomponenGowesKuy.kt` (termasuk `BannerErrorGowesKuy` dan `warnaFieldGowesKuy`).
* **Antarmuka Lengkap & Perakitan Aplikasi** (`7e44623`, `f7983dd`, `a7c87fc`, `d7a2867`, `1114406`, `19727ed`, `a541e14`, `77e67c8`, `590d3e8`, `4e6f183`, `77dcdda`, `0e9d423`, `a05a61c`, `41a2fce`, `dbcfc00`): Membangun seluruh layar Compose untuk Autentikasi (`HalamanLogin`, `HalamanRegister`, `HalamanProfil`), Mahasiswa (`HalamanBerandaMahasiswa`, `HalamanDetailStasiun`, `HalamanRiwayatMahasiswa`, `HalamanLaporanMahasiswa`, `HalamanBuatLaporan`), dan Satpam (`HalamanArmadaSatpam`, `HalamanFormStasiun`, `HalamanFormSepeda`, `HalamanTransaksiSatpam`, `HalamanLaporanSatpam`), lalu merakitnya dalam `PetaNavigasi` dan `MainActivity`.
* **Integrasi REST API Laragon & Penyelarasan Fitur Bisnis** (`822c19b`, `42ece32`, `09a76d4`, `45f8c85`, `21249bc`, `5df18a9`, `43eef7d`, `c184f7b`, `39c4ff9`, `00c7828`, `cd49ccb`, `e88be84`, `55628d6`, `8be0caf`, `b815941`, `2a2195c`, `fd15ae3`, `e6e4797`, `854a866`, `4153624`, `b5c7e28`, `6ffb9ef`, `8c0cb47`, `9807bbc`, `cf23125`, `abc879e`, `d0f6eb7`, `db41f22`): Mengarahkan `baseUrl` Retrofit ke layanan REST API PHP Laragon, mengganti string status *hardcoded* dengan konstanta `StatusGowesKuy`, menambahkan helper `formatWaktuWib`, serta melengkapi fitur bisnis lintas lapisan (tolak pesanan, ajukan pengembalian dengan pilihan stasiun tujuan, pilihan kondisi sepeda saat kembali, indikator `slotKosong`, pencarian unit sepeda, dan validasi panjang deskripsi laporan).

📅 **Minggu 6 (30 Desember 2026)**

* **Peningkatan UX Penutupan Keyboard Global** (`0bd6011`, `39e17ae`, `073d6c1`, `5b85db8`, `1e26868`, `15df548`, `e679a20`, `5cba68a`, `0c9180a`, `99f911a`, `fb8850c`): Menambahkan ekstensi modifier `tutupKeyboardSaatSentuhLuar` pada `KomponenGowesKuy` dan menerapkannya bersama pembersihan fokus pada seluruh layar formulir, pencarian, serta dialog interaktif di sisi Autentikasi, Mahasiswa, maupun Satpam.
* **Pengetatan Validasi Registrasi & Perbaikan Bug Profil** (`a11426c`, `df0d136`, `2705927`): Memperketat validasi NIM khusus angka (minimal 5 digit dengan papan ketik numerik) pada `HalamanRegister` dan `AuthViewModel`, serta memperbaiki fungsi pembacaan inisial avatar pada `HalamanProfil` agar mengabaikan teks keterangan di dalam tanda kurung.