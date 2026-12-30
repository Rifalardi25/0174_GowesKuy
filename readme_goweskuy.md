# GowesKuy — Aplikasi Peminjaman Sepeda Kampus

**GowesKuy** adalah aplikasi mobile Android berbasis **Jetpack Compose** yang terintegrasi dengan **REST API PHP & MySQL** untuk mempermudah operasional peminjaman, pengembalian, pengelolaan armada, serta pelaporan kendala sepeda di lingkungan kampus.

## 1. Fitur Utama

### Autentikasi & Manajemen Sesi
* **Login Multi-Peran:** Mendukung masuk sebagai **Mahasiswa** (menggunakan NIM) maupun **Petugas / Satpam** (menggunakan Kode Petugas).
* **Registrasi Mahasiswa:** Pendaftaran mandiri khusus mahasiswa dengan validasi ketat (NIM wajib berupa angka, pengecekan duplikasi, dan konfirmasi kata sandi).
* **Persistensi Sesi & Profil:** Penyimpanan token sesi otomatis, halaman profil lengkap dengan inisial avatar, serta konfirmasi aman saat keluar (*logout*).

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
  * Jaringan: Retrofit & OkHttp
* **Backend & Basis Data:**
  * Bahasa: PHP 8.x (REST API)
  * Database: MySQL / MariaDB
  * Server Lokal: Laragon (Apache + MySQL)
  * Autentikasi: Bearer Token & Password Hashing (`PASSWORD_BCRYPT`)

## 3. Panduan Instalasi & Menjalankan Proyek

### Konfigurasi Backend (PHP & MySQL)
1. Pastikan **Laragon** (Apache & MySQL) sudah terpasang dan berjalan.
2. Letakkan folder repositori API (`0174_API_GowesKuy`) di dalam direktori `www` Laragon (contoh: `C:\laragon\www\0174_API_GowesKuy`).
3. Buat basis data baru bernama `goweskuy_db` melalui **HeidiSQL** atau **phpMyAdmin**.
4. Impor berkas skema dan data awal `goweskuy.sql` ke dalam database `goweskuy_db`.
5. Pastikan endpoint lokal dapat diakses melalui peramban atau terminal pada alamat:
   ```text
   http://localhost/0174_API_GowesKuy/api/v1/
   ```

### Konfigurasi Aplikasi Android
1. Buka proyek Android menggunakan **Android Studio**.
2. Lakukan **Gradle Sync** hingga seluruh dependensi terunduh sempurna.
3. Periksa konfigurasi `baseUrl` pada berkas `ContainerApp.kt`:
   * Untuk **Android Emulator**:
     ```text
     http://10.0.2.2/0174_API_GowesKuy/api/v1/
     ```
   * Untuk **Perangkat Fisik (HP)** dalam satu jaringan Wi-Fi yang sama, ganti `10.0.2.2` dengan alamat IPv4 lokal komputer server.
4. Jalankan aplikasi (**Run**) ke Emulator atau perangkat Android.

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek GowesKuy yang direkonstruksi secara riil berdasarkan riwayat git commit:

📅 **Minggu 1 (Tanggal - Tanggal)**
* **Inisialisasi & Setup Lingkungan** (`hash01`, `hash02`): *(Menunggu daftar commit)*
* **Sistem Autentikasi & Profil** (`hash03`, `hash04`): *(Menunggu daftar commit)*

📅 **Minggu 2 (Tanggal - Tanggal)**
* **Manajemen Armada & Transaksi** (`hash05`, `hash06`): *(Menunggu daftar commit)*
* **Finalisasi UX, Validasi, & Pengujian** (`hash07`, `hash08`): *(Menunggu daftar commit)*