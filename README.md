# BalikLagi

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat&logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-1B5E20?style=flat)
![Backend](https://img.shields.io/badge/Backend-Express.js%20%2B%20Supabase%20PostgreSQL-009688?style=flat)

**Aplikasi Kartu Loyalitas Digital dan Pengelolaan Reward Pelanggan Multi-UMKM Berbasis Android.**

BalikLagi dirancang untuk membantu pelaku Usaha Mikro, Kecil, dan Menengah (UMKM) menjalankan program keanggotaan (*loyalty program*) berbasis poin secara digital tanpa memerlukan kartu cetak fisik maupun mesin pemindai khusus.

---

## Latar Belakang & Solusi

Banyak UMKM masih mengandalkan kartu stempel kertas yang mudah hilang atau belum memiliki sistem loyalitas karena tingginya biaya perangkat kasir khusus. BalikLagi menyederhanakan alur tersebut menjadi dua sisi dalam satu aplikasi Android:

- **Untuk Pemilik UMKM (`ADMIN_UMKM`):** Dapat mendaftarkan tokonya sendiri, menentukan rasio konversi belanja ke poin, mengelola katalog hadiah/diskon, mencatat transaksi cukup dengan **Nomor HP pelanggan**, serta memverifikasi penukaran hadiah.
- **Untuk Pelanggan (`CUSTOMER`):** Cukup memakai satu akun untuk bergabung sebagai member di berbagai toko UMKM, memantau saldo poin (terpisah per toko) serta riwayat transaksi secara transparan, menukarkan poin dengan reward, dan menyimpan bukti tiket penukaran secara offline di perangkat.

---

## Arsitektur Sistem

BalikLagi menggunakan arsitektur **Client-Server** dengan pola **MVVM** (*Model-View-ViewModel*) pada sisi Android dan **REST API** terpusat (Node.js / Express.js di-deploy pada Vercel) yang terhubung ke **Supabase PostgreSQL Cloud** (tanpa Room Database).

```text
+-----------------------------------------------------+
|        Android Client (Kotlin + Compose + MVVM)     |
|   UI (Material 3) -> ViewModel -> Repository        |
+--------------------------+--------------------------+
                           |
         +-----------------+------------------+
         | HTTPS (JSON + JWT Bearer)          | Local I/O (Dispatchers.IO)
         v                                    v
+----------------------+         +----------------------------------+
|  Backend REST API    |         |  App-Specific Local File Storage |
|  (Express.js/Vercel) |         |  (.txt Arsip Tiket & Transaksi)  |
+----------+-----------+         +----------------------------------+
           |
           v
+----------------------+
|  PostgreSQL Cloud    |
| (Supabase - 7 Tabel) |
+----------------------+
```

### Entitas Basis Data (6 Entitas Utama SRS + 1 Tabel Sesi)
1. **`users`** — Data akun pengguna (`ADMIN_UMKM` dan `CUSTOMER`) dengan `email` dan `phone_number` unik.
2. **`umkm_stores`** — Profil toko UMKM beserta aturan perolehan poin (`min_spend_amount`, `points_per_spend`).
3. **`member_cards`** — Kartu keanggotaan pelanggan per toko yang mengisolasi saldo poin (`points_balance`) antar-UMKM.
4. **`rewards`** — Katalog hadiah atau voucher diskon, biaya poin, dan ketersediaan stok milik masing-masing toko.
5. **`point_transactions`** — Riwayat pencatatan transaksi belanja pelanggan dan poin yang diperoleh.
6. **`reward_redemptions`** — Daftar tiket penukaran poin (`PENDING`, `COMPLETED`, `REJECTED`) beserta kode verifikasi.
7. **`refresh_tokens`** — Penyimpanan *refresh token* JWT di server untuk perpanjangan sesi otomatis dan pencabutan token saat logout.

---

## Tech Stack

| Lapisan | Teknologi | Keterangan |
| :--- | :--- | :--- |
| **Bahasa & UI** | Kotlin, Jetpack Compose (Material 3) | 100% deklaratif UI, tanpa layout XML |
| **Arsitektur & State** | MVVM, ViewModel, StateFlow, Coroutines | Pemisahan penuh antara tampilan dan logika bisnis |
| **Navigasi** | Navigation Compose | Multi-page routing dengan *Role-Based UI* |
| **Autentikasi** | JWT Access Token & Refresh Token | Masa berlaku 30 menit (Access) & 7 hari (Refresh) |
| **Komunikasi Data** | REST API (JSON) via Retrofit + OkHttp + Gson | Pertukaran data client-server & auto-refresh token |
| **Backend & Database** | Node.js, Express.js, Sequelize ORM, Supabase PostgreSQL | Database relasional cloud & transaksi atomik (tanpa Room Database) |
| **Deployment API** | Vercel Serverless (`https://0051-balik-lagi-pws.vercel.app/`) | Dokumentasi interaktif Swagger UI tersedia di `/api-docs` |
| **Penyimpanan Lokal** | Android Local File Storage (`.txt`) | Simpan dan baca bukti tiket/ringkasan secara offline |

---

## Struktur Proyek

```text
0051_BalikLagi/
├── docs/
│   └── BalikLagi_SRS_0051_v1.1.docx       # Dokumen SRS v1.1 (ERD, Use Case, Activity, Kamus Data)
└── app/src/main/java/com/example/baliklagi/
    ├── data/                              # (In Progress) local (.txt & TokenManager), remote (API/DTO), repository
    ├── model/
    │   └── BalikLagiModels.kt             # 6 domain model & enum sesuai Kamus Data SRS v1.1
    ├── navigation/
    │   ├── Screen.kt                      # Daftar rute halaman terpusat
    │   └── AppNavGraph.kt                 # Konfigurasi NavHost & navigasi berbasis role
    ├── ui/
    │   ├── components/                    # (Planned) komponen Compose reusable
    │   ├── screens/
    │   │   ├── auth/
    │   │   │   ├── LoginScreen.kt         # Layar login & validasi input
    │   │   │   └── RegisterScreen.kt      # Layar registrasi & pilihan role
    │   │   ├── admin/
    │   │   │   └── AdminDashboardScreen.kt     # Kerangka Dashboard ADMIN_UMKM (5 tab)
    │   │   └── customer/
    │   │       └── CustomerDashboardScreen.kt  # Kerangka Dashboard CUSTOMER (4 tab)
    │   └── theme/
    │       ├── Color.kt                   # Palet warna Emerald & Amber
    │       ├── Type.kt                    # Tipografi Material 3
    │       └── Theme.kt                   # Konfigurasi BalikLagiTheme
    ├── viewmodel/                         # (In Progress) pengelola state UI per fitur
    └── MainActivity.kt                    # Entry point aplikasi
```

---

## Fitur Utama & Status Pengembangan

Seluruh fitur mengacu langsung pada dokumen **SRS BalikLagi v1.1** (`docs/BalikLagi_SRS_0051_v1.1.docx`) dan memenuhi persyaratan Project Akhir PAM 2026:

| Modul / Fitur | Kode SRS | Operasi / Cakupan | Status |
| :--- | :--- | :--- | :---: |
| **Dokumentasi & Domain Model** | `Appendix B` | SRS v1.1 (ERD, Use Case, Activity, Kamus Data) & 6 model Kotlin (`BalikLagiModels.kt`) | Done |
| **Backend REST API & Cloud DB** | `Bab 4.3` | Express.js + Sequelize + Supabase PostgreSQL (JWT, 5 CRUDS + Search, atomic transaction, deploy Vercel) | Done |
| **Setup & Desain UI/UX** | - | Skema warna Material 3, tema, dan kerangka *Role-Based Dashboard* (Bottom Navigation) | Done |
| **Auth & Role Authorization** | `REQ-AUTH` | UI Login, Register, & routing role (Done); integrasi Retrofit + JWT Access & Refresh Token (In Progress) | In Progress |
| **Manajemen Toko UMKM** | `REQ-UMKM` | Create, Read, Update, Delete, Search (CRUDS #1) | Planned |
| **Manajemen Katalog Reward** | `REQ-RWD` | Create, Read, Update, Delete, Search (CRUDS #2) | Planned |
| **Manajemen Kartu Member** | `REQ-MBR` | Create, Read, Update, Delete, Search by No. HP/Nama (CRUDS #3) | Planned |
| **Manajemen Transaksi Poin** | `REQ-TRX` | Create (hitung poin otomatis), Read, Update, Delete, Search (CRUDS #4) | Planned |
| **Penukaran Reward (Redeem)** | `REQ-RDM` | Create tiket, Read, Update status verifikasi, Delete `PENDING`, Search (CRUDS #5) | Planned |
| **Arsip File Lokal** | `REQ-FILE` | Simpan, baca daftar, buka isi file offline (`.txt`), dan hapus arsip lokal | Planned |

---

## Cara Menjalankan Proyek

### Prasyarat
- Android Studio (versi terbaru yang mendukung Gradle 9 & Kotlin DSL)
- JDK 17 atau lebih baru
- Android Emulator atau perangkat fisik Android minimal **API 26 (Android 8.0)**
- Koneksi internet aktif untuk mengakses backend REST API BalikLagi di Vercel

### Langkah Instalasi
1. Clone repository ini:
   ```bash
   git clone [https://github.com/Bintang-AF/0051_BalikLagi.git](https://github.com/Bintang-AF/0051_BalikLagi.git)
   ```
2. Buka folder proyek menggunakan **Android Studio** dan tunggu proses **Gradle Sync** selesai.
3. Pastikan URL backend produksi tersedia pada konfigurasi proyek (`BASE_URL = https://<production-url-vercel-kamu>/api/`).
4. Pilih perangkat/emulator lalu klik **Run** (atau jalankan lewat terminal Windows):
   ```powershell
   .\gradlew.bat assembleDebug
   ```

---

## Pratinjau Antarmuka

*(Tangkapan layar antarmuka akan ditambahkan secara bertahap seiring selesainya setiap modul fitur.)*

| Login | Register | Dashboard UMKM | Kartu Member |
| :---: | :---: | :---: | :---: |
| *Coming Soon* | *Coming Soon* | *Coming Soon* | *Coming Soon* |

---

## Update Progress Mingguan

| Minggu | Tanggal | Ringkasan Progres |
| :--- | :--- | :--- |
| **Minggu 1** | 19–25 Nov 2026 | Inisialisasi proyek Android Studio, pembuatan repository `0051_BalikLagi`, penyusunan SRS v1.0, dan perancangan ERD 6 entitas. |
| **Minggu 2** | 26 Nov 2026 | Implementasi sistem warna & tema Material 3 (`Color.kt`, `Type.kt`, `Theme.kt`), setup **Navigation Compose** (`Screen.kt`, `AppNavGraph.kt`), serta pembangunan layar `LoginScreen` dan `RegisterScreen` lengkap dengan validasi input dasar. |
| **Minggu 3** | 04 Des 2026 | Finalisasi SRS v1.1 (`docs/BalikLagi_SRS_0051_v1.1.docx`), implementasi 6 domain model Kotlin (`model/BalikLagiModels.kt`), serta pembangunan kerangka Dashboard berbasis role (`AdminDashboardScreen` 5 tab & `CustomerDashboardScreen` 4 tab). |
| **Minggu 4** | 29 Des 2026 | Audit & penyelarasan backend REST API (`Express.js` + `Sequelize` + `Supabase PostgreSQL` pada Vercel), perbaikan transaksi database `FOR UPDATE`, serta sinkronisasi dokumentasi arsitektur sebelum integrasi Retrofit & JWT di Android. |

---

## Identitas Pengembang

- **Nama:** Bintang Aulia Farhantifka
- **NIM:** 20240140051
- **Kelas:** A
- **Mata Kuliah:** Pengembangan Aplikasi Mobile (PAM) 2026
- **Dosen Pengampu:** Haris Setyawan, S.T., M.Eng.