# Panduan Deploy Backend IRON FIGHT (Pterodactyl)

Panduan ini untuk M2 (autentikasi + region). Server ini stateless kecuali database dan Redis eksternal.

## 1. Layanan eksternal
- **PostgreSQL 15+**: contoh Neon. Pakai JDBC URL dengan SSL:
  `jdbc:postgresql://<host>/<db>?sslmode=require`
- **Redis 7+**: contoh Upstash. Pakai skema TLS `rediss://`:
  `rediss://default:<password>@<host>:6379`
- Buat satu database per region (contoh `ironfight_asia`).

## 2. Egg Pterodactyl (JDK 21)
Buat egg custom atau pakai image Java 21 yang tersedia:
- Image: `eclipse-temurin:21-jre-jammy` (atau image Java 21 Pterodactyl).
- Startup: `java -Xms128M -Xmx${JAVA_HEAP}M -jar server.jar`
- File yang diunggah: `server-all.jar` (hasil `./gradlew buildFatJar`) ke direktori server.
- Port: alokasikan satu port, set `PORT` ke port itu.

## 3. Environment variables
Isi di tab Startup/Variables Pterodactyl (jangan di file yang di-commit):

| Variabel | Wajib | Contoh |
|---|---|---|
| `PORT` | tidak (default 8080) | `8080` |
| `REGION` | ya | `asia` |
| `DATABASE_URL` | ya | `jdbc:postgresql://host/ironfight_asia?sslmode=require` |
| `DATABASE_USER` | ya | `ironfight` |
| `DATABASE_PASSWORD` | ya | (rahasia) |
| `REDIS_URL` | ya | `rediss://default:...@host:6379` |
| `JWT_SECRET` | ya, min 32 byte | `openssl rand -base64 32` |
| `JWT_ACCESS_TTL_MINUTES` | tidak | `15` |
| `JWT_REFRESH_TTL_DAYS` | tidak | `30` |
| `ARGON2_ITERATIONS` | tidak | `3` |
| `TRUST_PROXY` | tidak | `true` jika di belakang Nginx |
| `JAVA_HEAP` | tidak | `1536` (MB) |

Server menolak start jika variabel wajib kosong atau `JWT_SECRET` kurang dari 32 byte.

## 4. Reverse proxy Nginx dengan TLS (untuk WebSocket M3)
Client mobile harus memakai HTTPS. Contoh blok server:

```nginx
server {
    listen 443 ssl http2;
    server_name api-asia.example.com;

    ssl_certificate     /etc/letsencrypt/live/api-asia.example.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/api-asia.example.com/privkey.pem;

    location / {
        proxy_pass http://127.0.0.1:<PORT_PTERODACTYL>;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header Upgrade $http_upgrade;      # dipakai M3 (WebSocket)
        proxy_set_header Connection "upgrade";
        proxy_read_timeout 3600s;
    }
}
```
Set `TRUST_PROXY=true` hanya jika Nginx berada di depan server dan menimpa `X-Forwarded-For`. Tanpa itu, klien bisa memalsukan IP.

## 5. Migrasi database
Flyway berjalan otomatis saat start (`db/migration/V1__init.sql`). Pastikan user database punya hak CREATE pada schema.

## 6. Verifikasi
```bash
curl -s https://api-asia.example.com/health
# {"status":"ok","region":"ASIA"}
```

## 7. Rotasi secret
Mengganti `JWT_SECRET` membuat semua access token lama tidak valid (klien menerima 401). Refresh token tetap bisa dipakai di `/auth/refresh` untuk mendapat access token baru dengan secret baru. Ganti secret hanya saat diperlukan.
