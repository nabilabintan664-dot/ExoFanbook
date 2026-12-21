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

![Uploading image.png…]()


## Autentikasi dan Authorize
- Login dan daftar akun lewat endpoint /api/auth/login dan /api/auth/register (Supabase Auth)
- Backend mengembalikan JWT. Aplikasi menyimpannya di EncryptedSharedPreferences (AES-256)
- AuthInterceptor (OkHttp) memasang header "Authorization: Bearer <token>" di setiap request
- Backend memeriksa token. Tanpa token atau token salah, server membalas 401
- Authorize: data member bawaan hanya bisa dibaca. Ubah dan hapus hanya oleh pemiliknya, selain itu server membalas 403
- Jika token kedaluwarsa (401), aplikasi menghapus sesi dan kembali ke layar login
- Backend: https://github.com/nabilabintan664-dot/exo-api
