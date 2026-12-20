# EXO Fanbook

Aplikasi Android (Kotlin, Jetpack Compose) untuk mengelola katalog member EXO lewat REST API.

## Arsitektur
Aplikasi Android (Retrofit) -> REST API (Next.js di Vercel) -> Database Supabase (PostgreSQL)

- Backend dan API: https://github.com/nabilabintan664-dot/exo-api
- API online: https://exo-api-gj2x.vercel.app/api/member

## Endpoint REST API
- GET /api/member : daftar semua member
- POST /api/member : tambah member
- PUT /api/member/{id} : ubah member
- DELETE /api/member/{id} : hapus member

## Fitur
- Lihat, tambah, ubah, dan hapus member
- Kondisi layar Loading, Success, dan Error dengan tombol Coba Lagi

## Cara Menjalankan
1. Clone repository ini dan buka di Android Studio.
2. Tunggu Gradle Sync selesai.
3. Sambungkan HP atau emulator (harus ada internet), lalu klik Run.
