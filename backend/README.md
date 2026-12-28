# IRON FIGHT Backend (M2)

Server Ktor 3 (Netty) untuk autentikasi dan daftar region IRON FIGHT. Client offline dan LAN tidak bergantung pada server ini.
WebSocket realtime (M3) belum termasuk: lihat `TODO M3` di `plugins/Routing.kt`.

## Prasyarat
- JDK 21
- PostgreSQL 15+
- Redis 7+

## Konfigurasi
Semua rahasia dibaca dari environment variable. Salin contoh lalu isi:
```bash
cp .env.example .env
```
Variabel wajib: `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`, `REGION`, `JWT_SECRET` (minimal 32 byte), `REDIS_URL`.
Server gagal start jika salah satunya kosong atau `JWT_SECRET` terlalu pendek.

Buat JWT_SECRET:
```bash
openssl rand -base64 32
```

## Menjalankan
Gradle wrapper belum disertakan dalam paket ini. Buat sekali dengan `gradle wrapper` (Gradle 8.x terpasang lokal), lalu:
```bash
./gradlew run                 # jalankan lokal (env dari shell)
./gradlew buildFatJar         # hasil: build/libs/server-all.jar
```
Tanpa wrapper, ganti `./gradlew` dengan `gradle`.

## Docker
Jalankan dari folder `backend/`:
```bash
docker build -f docker/Dockerfile -t ironfight-backend .
docker run --env-file .env -p 8080:8080 ironfight-backend
```

## Endpoint
| Method | Path | Auth | Respons |
|---|---|---|---|
| GET | `/health` | - | 200 `{"status":"ok","region":"ASIA"}` |
| GET | `/regions` | - | 200 daftar region |
| POST | `/auth/register` | - | 201 `{accountId, accessToken, refreshToken}` |
| POST | `/auth/login` | - | 200 `{accountId, accessToken, refreshToken}`; 401 salah; 403 banned; 429 terkunci |
| POST | `/auth/refresh` | - | 200 `{accessToken, refreshToken}`; 401 token tidak valid |
| POST | `/auth/logout` | Bearer | 204 |
| GET | `/me` | Bearer | 200 `{accountId, username, createdAt}` |

Error selalu berbentuk `{"error":"<kode>","message":"<pesan>"}`.

Contoh:
```bash
curl -s localhost:8080/health
curl -s -X POST localhost:8080/auth/register -H 'Content-Type: application/json' \
  -d '{"username":"player_01","password":"rahasia123"}'
curl -s localhost:8080/me -H "Authorization: Bearer $ACCESS"
curl -s -X POST localhost:8080/auth/refresh -H 'Content-Type: application/json' -d "{\"refreshToken\":\"$REFRESH\"}"
```

## Aturan utama
- Username 3–24 karakter `[a-zA-Z0-9_]`, unik tanpa memandang huruf besar/kecil.
- Password minimal 6 karakter, hash Argon2id.
- Access token HS256, 15 menit. Refresh token opaque 32 byte, disimpan sebagai SHA-256, 30 hari, sekali pakai (rotasi).
- Login: 5 kegagalan per username dalam 15 menit memicu 429.
- Rate limit per IP 60 detik lewat Redis (`rate_limit:{endpoint}:{ip}`).

## Skema database
Migrasi Flyway: `src/main/resources/db/migration/V1__init.sql` (tabel `accounts`, `refresh_tokens`, `account_bans`).

## Deploy
Panduan Pterodactyl, database dan Redis eksternal, serta Nginx untuk TLS: `docs/SERVER_SETUP.md`.
