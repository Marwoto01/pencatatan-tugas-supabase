# Catatan Tugas Kuliah (Android + Supabase)

Aplikasi pencatatan tugas kuliah (Kotlin, Jetpack Compose) — lanjutan dengan **Supabase**:
autentikasi, otorisasi per-user, dan token JWT di setiap request ke endpoint.

## Fitur
- **Authentication**: daftar & login email/password (`/auth/v1/signup`, `/auth/v1/token`), logout (`/auth/v1/logout`).
- **Token**: `access_token` (JWT) disimpan di `SessionManager`, dikirim otomatis sebagai
  `Authorization: Bearer <token>` + header `apikey` lewat OkHttp Interceptor (`ApiClient.kt`).
  Jika server balas 401 (token kedaluwarsa), Authenticator memakai `refresh_token` lalu mengulang request.
- **Authorization**: Row Level Security di Postgres (`supabase/schema.sql`). Policy `auth.uid() = user_id`
  membuat setiap user hanya bisa membaca/ubah/hapus data miliknya; role `anon` tidak punya akses.
- **CRUD 2 tabel**: `courses` (mata kuliah) dan `tasks` (tugas, relasi ke courses).

## Struktur
```
supabase/schema.sql              tabel + RLS policy
app/.../data/ApiClient.kt        Retrofit + interceptor Bearer token + auto refresh
app/.../data/SessionManager.kt   simpan/refresh token
app/.../data/Api.kt              endpoint Auth & REST (PostgREST)
app/.../ui/AppViewModel.kt       logika login/register/CRUD
app/.../ui/Screens.kt            layar Login & Home (tab Tugas / Mata Kuliah)
```

## Cara menjalankan
1. Buat project di https://supabase.com, lalu jalankan isi `supabase/schema.sql` di **SQL Editor**.
2. Supabase Dashboard > Authentication > Providers > Email: matikan **Confirm email** (agar bisa langsung login saat development).
3. Salin `local.properties.example` menjadi `local.properties`, isi `SUPABASE_URL` dan `SUPABASE_ANON_KEY`
   (Project Settings > API). Jangan memakai `service_role` key di aplikasi.
4. Buka folder ini di Android Studio, tunggu Gradle sync, jalankan di emulator/HP.

## Alur token
```
Login  -> POST /auth/v1/token?grant_type=password  -> access_token + refresh_token (disimpan)
Request -> GET /rest/v1/tasks   Header: apikey: <anon>, Authorization: Bearer <access_token>
401     -> POST /auth/v1/token?grant_type=refresh_token -> token baru -> request diulang
Logout  -> POST /auth/v1/logout, token dihapus
```
