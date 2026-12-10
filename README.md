# TernakKU Backend API

RESTful API untuk sistem manajemen peternakan **TernakKU** menggunakan Node.js, Express, Sequelize, MySQL, dan autentikasi JSON Web Token (JWT).

## Fitur Utama
- **Autentikasi & Otorisasi JWT**: Registrasi akun (`/api/v1/auth/register`), login (`/api/v1/auth/login`), dan middleware validasi `Authorization: Bearer <token>` untuk semua endpoint katalog hewan.
- **CRUDS Katalog Hewan (`/api/v1/hewan`)**: Ambil semua data, ambil berdasarkan ID, tambah data, perbarui data, dan hapus data.
- **Health Check (`/health`)**: Cek status server dan koneksi database MySQL.

## Persyaratan
- Node.js (v18+ disarankan)
- MySQL (mis. melalui XAMPP pada port `3306`)

## Cara Menjalankan
1. Pastikan MySQL (XAMPP) berjalan dan buat database `ternak`:
   ```sql
   CREATE DATABASE IF NOT EXISTS ternak;
   ```
2. Salin `.env.example` menjadi `.env` lalu sesuaikan konfigurasi:
   ```bash
   cp .env.example .env
   ```
3. Install dependencies:
   ```bash
   npm install
   ```
4. Jalankan server:
   ```bash
   npm start
   ```
   Server akan berjalan pada `http://0.0.0.0:3000` (dapat diakses melalui `http://localhost:3000`, `http://10.0.2.2:3000` dari Android Emulator, atau `http://<IP_LAN_LAPTOP>:3000` dari perangkat fisik).
   Sequelize otomatis menyinkronkan tabel `Accounts` dan `Hewans` saat server dijalankan.

## Endpoint API
| Method | Endpoint | Auth | Deskripsi |
| ------ | -------- | ---- | --------- |
| GET | `/health` | Tidak | Cek status server & database |
| POST | `/api/v1/auth/register` | Tidak | Daftar akun baru (`username`, `email`, `password`) |
| POST | `/api/v1/auth/login` | Tidak | Login (`email`, `password`) -> mengembalikan JWT |
| GET | `/api/v1/hewan` | Bearer JWT | Ambil semua data katalog hewan |
| GET | `/api/v1/hewan/:id` | Bearer JWT | Ambil detail hewan berdasarkan ID |
| POST | `/api/v1/hewan` | Bearer JWT | Tambah data hewan baru |
| PUT | `/api/v1/hewan/:id` | Bearer JWT | Perbarui data hewan |
| DELETE | `/api/v1/hewan/:id` | Bearer JWT | Hapus data hewan |

## Dokumentasi Pengujian API (Postman)

### Create Data (`POST /api/v1/hewan`)
![Postman POST API Test](docs/postman-post.png)

### Read Data (`GET /api/v1/hewan`)
![Postman GET API Test](docs/postman-get.png)

### Update Data (`PUT /api/v1/hewan/:id`)
![Postman PUT API Test](docs/postman-put.png)

### Delete Data (`DELETE /api/v1/hewan/:id`)
![Postman DELETE API Test](docs/postman-delete.png)


