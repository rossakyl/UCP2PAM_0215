# TernakKU — Sistem Manajemen Katalog Peternakan

**TernakKU** adalah aplikasi mobile berbasis Android (Kotlin & Jetpack Compose) yang terintegrasi dengan RESTful API (Node.js, Express, dan MySQL) untuk mengelola data katalog hewan ternak secara terautentikasi. Proyek ini disusun untuk memenuhi tugas **UCP 2 Pengembangan Aplikasi Mobile (PAM)**.

## Identitas Pengembang
* **Nama:** Rossa Kayla Isma Aziz
* **NIM:** 20240140215
* **Program Studi:** Teknologi Informasi — Universitas Muhammadiyah Yogyakarta

---

## Struktur Branch Repository
Repository **`UCP2PAM_0215`** dibagi menjadi dua branch utama:
* **`main`**: Berisi *source code* Aplikasi Mobile Android (Kotlin, Jetpack Compose, arsitektur MVVM, Navigation Compose, dan Retrofit).
* **`backend`**: Berisi *source code* RESTful API (Node.js, Express.js, Sequelize ORM, MySQL, dan autentikasi JWT).

---

## Fitur Utama & Arsitektur
* **Keamanan Dua Lapis (JWT):** Menerapkan *Authentication* (verifikasi kredensial saat Register & Login) serta *Authorization* melalui OkHttp `AuthInterceptor` untuk menyisipkan header `Authorization: Bearer <token>` pada setiap permintaan data.
* **Manajemen Katalog Ternak (CRUDS):**
  * **Create:** Menambahkan data hewan baru beserta validasi input.
  * **Read:** Menampilkan daftar katalog ternak dan halaman rincian per item.
  * **Update:** Memperbarui informasi maupun status ketersediaan ternak (`tersedia` / `terjual`).
  * **Delete:** Menghapus data ternak dengan dialog konfirmasi.
  * **Search & Filter:** Pencarian *real-time* berdasarkan nama atau jenis hewan serta filter status ketersediaan.
* **Arsitektur MVVM:** Pemisahan lapisan kode ke dalam package `model`, `network`, `repository`, `viewmodel`, `navigation`, dan `ui` (`screen` & `theme`) menggunakan `StateFlow`.

---

## Cara Menjalankan Proyek

### 1. Backend API (Branch `backend`)
1. Aktifkan layanan **MySQL** (via XAMPP/Laragon) dan pastikan database `ternak` tersedia.
2. Masuk ke folder backend, lalu jalankan:
   ```bash
   npm install
   npm start
