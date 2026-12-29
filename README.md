# BalikLagi

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat&logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-1B5E20?style=flat)
![Backend](https://img.shields.io/badge/Backend-Express.js%20%2B%20Supabase%20PostgreSQL-009688?style=flat)

**Aplikasi Kartu Loyalitas Digital dan Pengelolaan Reward Pelanggan Multi-UMKM Berbasis Android.**

BalikLagi dirancang untuk membantu pelaku Usaha Mikro, Kecil, dan Menengah (UMKM) menjalankan program keanggotaan (*loyalty program*) berbasis poin secara digital tanpa memerlukan kartu cetak fisik maupun perangkat kasir khusus.

---

## Tautan Proyek & Live API

- **Repository Android (Frontend):** `https://github.com/Bintang-AF/0051_BalikLagi`
- **Repository REST API (Backend):** `https://github.com/Bintang-AF/0051_API_BalikLagi.git`
- **Base URL REST API (Vercel):** `https://0051-balik-lagi-pws.vercel.app/api/`
- **Dokumentasi Swagger UI:** `https://0051-balik-lagi-pws.vercel.app/api-docs`
- **Health Check Endpoint:** `https://0051-balik-lagi-pws.vercel.app/api/health`

---

## Latar Belakang & Solusi

Banyak UMKM masih mengandalkan kartu stempel kertas yang mudah hilang atau belum memiliki sistem loyalitas karena tingginya biaya perangkat kasir khusus. BalikLagi menyederhanakan alur tersebut menjadi dua peran dalam satu aplikasi Android:

- **Pemilik UMKM (`ADMIN_UMKM`):** Mendaftarkan dan mengelola toko beserta rasio konversi belanja ke poin, mengatur katalog hadiah/voucher, mendaftarkan dan mencari member cukup lewat **Nomor HP**, mencatat transaksi poin otomatis, memverifikasi tiket penukaran, serta menyimpan ringkasan transaksi ke file lokal.
- **Pelanggan (`CUSTOMER`):** Menggunakan satu akun untuk bergabung sebagai member di berbagai UMKM, memantau saldo poin (terpisah per toko) serta riwayat transaksi secara transparan, menukarkan poin dengan reward, membatalkan tiket `PENDING`, serta menyimpan dan membaca bukti tiket penukaran secara offline.

---

## Arsitektur Sistem

BalikLagi menggunakan arsitektur **Client-Server** dengan pola **MVVM** (*Model-View-ViewModel*) pada sisi Android dan **REST API** terpusat (Node.js / Express.js di Vercel) yang terhubung ke **Supabase PostgreSQL Cloud** (tanpa Room Database).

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
4. **`rewards`** — Katalog hadiah atau voucher diskon, poin dibutuhkan, stok, dan status aktif milik masing-masing toko.
5. **`point_transactions`** — Riwayat pencatatan transaksi belanja pelanggan dan poin yang diperoleh secara atomik.
6. **`reward_redemptions`** — Daftar tiket penukaran poin (`PENDING`, `COMPLETED`, `REJECTED`) beserta kode verifikasi.
7. **`refresh_tokens`** — Penyimpanan *refresh token* JWT di server untuk perpanjangan sesi otomatis dan pencabutan token saat logout.

---

## Tech Stack

| Lapisan | Teknologi | Keterangan |
| :--- | :--- | :--- |
| **Bahasa & UI** | Kotlin, Jetpack Compose (Material 3) | 100% deklaratif UI, tanpa layout XML |
| **Arsitektur & State** | MVVM, ViewModel, StateFlow, Coroutines | Pemisahan penuh antara UI, state, dan data |
| **Navigasi** | Navigation Compose | Multi-page routing dengan *Role-Based UI* |
| **Autentikasi** | JWT Access Token & Refresh Token | Auto-refresh via OkHttp `TokenAuthenticator` (30 menit / 7 hari) |
| **Komunikasi Data** | Retrofit 2, OkHttp, Gson | Pertukaran JSON `snake_case` + *debounced search* 400 ms |
| **Backend & Database** | Node.js, Express.js, Sequelize ORM, Supabase PostgreSQL | Database cloud & transaksi atomik (`sequelize.transaction()`) |
| **Deployment API** | Vercel Serverless | Online dengan dokumentasi interaktif OpenAPI/Swagger |
| **Penyimpanan Lokal** | Android Internal File Storage (`.txt`) | Simpan, baca, dan hapus arsip lokal offline tanpa Room Database |

---

## Struktur Proyek

```text
0051_BalikLagi/
├── docs/
│   └── BalikLagi_SRS_0051_v1.1.docx       # Dokumen SRS v1.1 (ERD, Use Case, Activity, Kamus Data)
└── app/src/main/java/com/example/baliklagi/
    ├── data/
    │   ├── local/
    │   │   ├── TokenManager.kt            # Penyimpanan sesi JWT & profil user
    │   │   └── LocalArchiveManager.kt     # Baca/tulis/hapus arsip file lokal (.txt) via Dispatchers.IO
    │   ├── remote/
    │   │   ├── RetrofitClient.kt          # Konfigurasi Retrofit + OkHttp client
    │   │   ├── AuthInterceptor.kt         # Header Bearer token & TokenAuthenticator (auto-refresh 401)
    │   │   ├── BalikLagiApiService.kt     # Definisi endpoint Auth & 5 modul CRUDS
    │   │   └── *Dtos.kt                   # DTO Request/Response JSON (Auth, Store, Reward, Member, Transaction, Redemption)
    │   └── repository/                    # Repository per modul (Auth, Store, Reward, MemberCard, Transaction, Redemption)
    ├── model/
    │   └── BalikLagiModels.kt             # 6 domain model & enum sesuai Kamus Data SRS v1.1
    ├── navigation/
    │   ├── Screen.kt                      # Daftar rute halaman terpusat
    │   └── AppNavGraph.kt                 # Konfigurasi NavHost & routing berbasis role
    ├── ui/
    │   ├── screens/
    │   │   ├── auth/                      # LoginScreen & RegisterScreen
    │   │   ├── admin/                     # AdminDashboardScreen (Bottom Navigation 5 tab)
    │   │   ├── customer/                  # CustomerDashboardScreen (Bottom Navigation 4 tab)
    │   │   ├── store/                     # StoreScreen (CRUDS Toko UMKM)
    │   │   ├── reward/                    # RewardScreen (CRUDS Katalog Reward + tombol Tukar Poin)
    │   │   ├── member/                    # MemberCardScreen (CRUDS Kartu Member)
    │   │   ├── transaction/               # TransactionScreen (CRUDS Transaksi & Poin Otomatis)
    │   │   ├── redemption/                # RedemptionScreen (CRUDS Redeem & Verifikasi Tiket)
    │   │   └── profile/                   # ProfileAndArchiveScreen (Profil, Logout, & Arsip File Lokal)
    │   └── theme/                         # Color.kt, Type.kt, Theme.kt (Material 3)
    ├── viewmodel/                         # ViewModel & Factory per modul (Auth, Store, Reward, MemberCard, Transaction, Redemption, Archive)
    └── MainActivity.kt                    # Entry point aplikasi
```

---

## Fitur Utama & Status Pengembangan

Seluruh fitur mengacu pada **SRS BalikLagi v1.1** (`docs/BalikLagi_SRS_0051_v1.1.docx`) dan memenuhi ketentuan Project Akhir PAM 2026:

| Modul / Fitur | Kode SRS | Operasi / Cakupan | Status |
| :--- | :--- | :--- | :---: |
| **Dokumentasi & Domain Model** | `Appendix B` | SRS v1.1 (ERD, Use Case, Activity, Kamus Data) & 6 model Kotlin | Done |
| **Backend REST API & Cloud DB** | `Bab 4.3` | Express.js + Sequelize + Supabase PostgreSQL (Vercel Serverless) | Done |
| **Auth & Role Authorization** | `REQ-AUTH` | Register, Login, Logout, Role-Based UI, JWT Access & Auto-Refresh Token | Done |
| **Manajemen Toko UMKM** | `REQ-UMKM` | Create, Read, Update, Delete, Search (CRUDS #1) | Done |
| **Manajemen Katalog Reward** | `REQ-RWD` | Create, Read, Update, Delete, Search (CRUDS #2) | Done |
| **Manajemen Kartu Member** | `REQ-MBR` | Create (Gabung/Daftar via HP), Read, Update status, Delete, Search (CRUDS #3) | Done |
| **Manajemen Transaksi Poin** | `REQ-TRX` | Create (hitung poin otomatis), Read, Update, Delete, Search (CRUDS #4) | Done |
| **Penukaran Reward (Redeem)** | `REQ-RDM` | Create tiket, Read, Update verifikasi (`COMPLETED`/`REJECTED`), Delete `PENDING`, Search (CRUDS #5) | Done |
| **Arsip File Lokal (Offline)** | `REQ-FILE` | Simpan tiket/ringkasan transaksi (`.txt`), baca daftar, tampilkan isi offline, hapus file | Done |

---

## Cara Menjalankan Proyek

### Prasyarat
- Android Studio (mendukung Gradle 9 & Kotlin DSL)
- JDK 17 atau lebih baru
- Android Emulator atau perangkat Android minimal **API 26 (Android 8.0)**
- Koneksi internet aktif untuk mengakses REST API BalikLagi di Vercel (kecuali fitur pembacaan Arsip File Lokal yang berjalan offline)

### Langkah Menjalankan
1. Clone repository ini:
   ```bash
   git clone [https://github.com/Bintang-AF/0051_BalikLagi.git](https://github.com/Bintang-AF/0051_BalikLagi.git)
   ```
2. Buka folder proyek di **Android Studio** dan tunggu proses **Gradle Sync** selesai.
3. Pastikan `BASE_URL` di `data/remote/RetrofitClient.kt` mengarah ke `https://0051-balik-lagi-pws.vercel.app/api/`.
4. Pilih emulator/perangkat lalu klik **Run** (atau build lewat terminal):
   ```powershell
   .\gradlew.bat assembleDebug
   ```

---

## Akun Uji Coba (Demo)

*(Isi dengan akun demo yang sudah kamu daftarkan di Supabase agar dosen bisa langsung mencoba tanpa registrasi ulang.)*

| Role | Email / Nomor HP | Password   |
| :--- |:-----------------|:-----------|
| **ADMIN_UMKM** | `1234567890`     | `12345678` |
| **CUSTOMER** | `123456789`      | `12345678` |

---

## Pratinjau Antarmuka

*(Tambahkan tangkapan layar aplikasi ke folder `docs/screenshots/` lalu sesuaikan nama filenya di tabel ini.)*

| Login | Toko UMKM | Kartu Member | Tiket Redeem & Arsip Lokal |
| :---: | :---: | :---: | :---: |
| *Screenshot 1* | *Screenshot 2* | *Screenshot 3* | *Screenshot 4* |

---

## Update Progress Mingguan

| Minggu | Tanggal | Ringkasan Progres |
| :--- | :--- | :--- |
| **Minggu 1** | 19–25 Nov 2026 | Inisialisasi proyek Android Studio, pembuatan repository `0051_BalikLagi`, penyusunan SRS v1.0, dan perancangan ERD 6 entitas. |
| **Minggu 2** | 26 Nov 2026 | Implementasi sistem warna & tema Material 3 (`Color.kt`, `Type.kt`, `Theme.kt`), setup **Navigation Compose** (`Screen.kt`, `AppNavGraph.kt`), serta layar `LoginScreen` dan `RegisterScreen`. |
| **Minggu 3** | 04 Des 2026 | Finalisasi SRS v1.1 (`docs/BalikLagi_SRS_0051_v1.1.docx`), pembuatan 6 domain model Kotlin (`BalikLagiModels.kt`), dan pembangunan kerangka Dashboard berbasis role (`AdminDashboardScreen` 5 tab & `CustomerDashboardScreen` 4 tab). |
| **Minggu 4** | 29 Des 2026 | Audit & sinkronisasi backend REST API (`Express.js` + `Sequelize` + `Supabase PostgreSQL` pada Vercel), integrasi Retrofit + JWT Access & Auto-Refresh Token, implementasi lengkap 5 modul CRUDS (`Stores`, `Rewards`, `MemberCards`, `PointTransactions`, `RewardRedemptions`), serta fitur Arsip File Lokal `.txt` offline. |

---

## Identitas Pengembang

- **Nama:** Bintang Aulia Farhantifka
- **NIM:** 20240140051
- **Kelas:** A
- **Mata Kuliah:** Pengembangan Aplikasi Mobile (PAM) 2026
- **Dosen Pengampu:** Haris Setyawan, S.T., M.Eng.