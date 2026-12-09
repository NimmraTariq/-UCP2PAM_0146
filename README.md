# TernakKU — Livestock Management Android App

Aplikasi mobile Android berbasis **Kotlin** dan **Jetpack Compose** untuk mengelola katalog peternakan **TernakKU**, terintegrasi dengan RESTful API Node.js/Express + MySQL (Sequelize) yang diamankan menggunakan **JSON Web Token (JWT)**.

## Tech Stack
- **UI**: Jetpack Compose + Material 3 (tema hijau peternakan)
- **Architecture**: MVVM (Model-View-ViewModel) dengan `StateFlow`, `SharedFlow`, dan sealed `UiState`
- **Navigation**: Navigation Compose (`NavHost` + auth-aware start destination)
- **Networking**: Retrofit 2 + OkHttp 4 (`AuthInterceptor` untuk header `Authorization: Bearer <token>`) + Gson
- **Local Storage**: Jetpack DataStore Preferences (menyimpan JWT & info sesi pengguna)
- **Async**: Kotlin Coroutines & Flow

## Struktur Proyek
```
app/src/main/java/com/example/ucp2_ternakku/
├── data/
│   ├── local/         # TokenManager (DataStore Preferences)
│   ├── remote/        # ApiConfig, ApiService, AuthInterceptor, RetrofitClient, model/
│   └── repository/    # Resource, ApiErrorParser, AuthRepository, HewanRepository
├── di/                # AppContainer (manual dependency container)
├── navigation/        # Screen routes & TernakNavGraph
├── ui/
│   ├── components/    # StatusBadge, ErrorBanner, Empty/Error states, HewanFormFields
│   ├── screen/        # LoginScreen, RegisterScreen, CatalogScreen, AddHewanScreen, DetailEditHewanScreen
│   ├── theme/         # Color, Type, Theme (Material 3 farm palette)
│   └── viewmodel/     # LoginViewModel, RegisterViewModel, CatalogViewModel, AddHewanViewModel, DetailEditHewanViewModel
└── util/              # FormatUtils (Rupiah & tanggal)
```

## Fitur Utama
1. **Autentikasi & Otorisasi JWT**:
   - Login (`POST /api/v1/auth/login`) dan registrasi akun baru (`POST /api/v1/auth/register`).
   - Setiap endpoint katalog (`/api/v1/hewan`) otomatis menyertakan header `Authorization: Bearer <token>` melalui `AuthInterceptor`.
   - Jika server mengembalikan `401` atau `403` (token tidak valid/kadaluarsa), sesi lokal dihapus dan pengguna otomatis diarahkan kembali ke halaman Login.
2. **CRUDS Katalog Hewan Ternak**:
   - **Read**: Daftar katalog dengan ringkasan jumlah (Total, Tersedia, Terjual), pull-to-refresh, empty state, dan error state dengan tombol coba lagi.
   - **Search & Filter**: Pencarian real-time berdasarkan nama/jenis dan filter status (`Semua`, `Tersedia`, `Terjual`).
   - **Create**: Form tambah hewan lengkap dengan validasi, saran jenis hewan, pemilih tanggal lahir (DatePicker), dan pilihan status.
   - **Update**: Halaman detail & mode edit untuk memperbarui informasi hewan.
   - **Delete**: Hapus hewan dengan dialog konfirmasi.
3. **Logout**: Menghapus token dari DataStore dan mengosongkan back stack kembali ke layar Login.

## Cara Menjalankan Proyek

### 1. Jalankan Backend (Branch `backend`)
1. Aktifkan **Apache** & **MySQL** di XAMPP (port default `3306`, user `root`, password kosong).
2. Pastikan database `ternak` sudah dibuat di MySQL:
   ```sql
   CREATE DATABASE IF NOT EXISTS ternak;
   ```
3. Pada folder backend, salin `.env.example` menjadi `.env`, install dependencies, lalu jalankan server:
   ```bash
   npm install
   npm start
   ```
   Backend berjalan pada `http://0.0.0.0:3000`.

### 2. Konfigurasi Base URL & ADB Reverse (Perangkat Fisik)
Base URL diatur di satu tempat pada `app/build.gradle.kts` (`buildConfigField("String", "BASE_URL", "\"http://localhost:3000/\"")`).

Untuk menjalankan pada HP Android via kabel USB (tanpa IP LAN):
```bash
adb devices
adb reverse tcp:3000 tcp:3000
adb reverse --list
```
*(Ulangi `adb reverse tcp:3000 tcp:3000` jika kabel USB dilepas atau server adb di-restart.)*

### 3. Akun Uji Coba (Test Login)
- **Email**: `admin@ternakku.com`
- **Password**: `password123`
- *(Atau buat akun baru melalui tombol **Daftar Sekarang** di halaman Login)*

## Struktur Branch Repository
- `main`: Source code aplikasi Android Kotlin (Jetpack Compose).
- `backend`: Source code RESTful API Node.js/Express + Sequelize.
