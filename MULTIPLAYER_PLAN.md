# IRON FIGHT — Rencana Tab MULTIPLAYER

## Keputusan
- Offline mode TETAP 100% lokal. Tidak ada network call saat startup offline.
- Tab MULTIPLAYER di paket terpisah: com.example.multiplayer.
- Backend: Ktor + PostgreSQL + Redis.
- Deploy: Pterodactyl (panel). DB & Redis WAJIB di luar container panel (Postgres/Redis eksternal atau volume persistent + backup).
- Akun: global auth + karakter per region.
- Region: ASIA, US, UK, NA (1 codebase, config REGION).
- LAN co-op tetap ada sebagai LAN lokal.
- Map server: zonasi portal, zona lebih besar dari offline.
  - Hub/kota: 80x80 tile
  - Desa: 50x60 tile
  - Hutan/padang: 100x100 tile
  - Dungeon: 30x40 - 50x50 (instance)
- Collision grid tetap 32px. Wajib visible-range culling sebelum zona besar.
- Map definition pindah ke JSON/asset (dipakai klien & server).

## Database
### Auth DB (global)
- accounts(id, username, password_hash, created_at, last_login_at)
- refresh_tokens(token_hash, account_id, expires_at, revoked_at)
- account_bans(account_id, reason, expires_at)

### Region DB (per region)
- characters(id, account_id, name, class, level, xp, stats_json, appearance_json, created_at, updated_at, last_seen_at)
- character_inventory(character_id, slot, item_id, qty)
- character_equipment(character_id, slot, item_id)
- wallets(character_id, gold)
- guilds(id, name, tag, leader_character_id, created_at)
- guild_members(guild_id, character_id, role, joined_at)
- guild_bank(guild_id, slot, item_id, qty)
- guild_bank_log(id, guild_id, character_id, action, item_id, qty, created_at)
- trades(id, from_character_id, to_character_id, status, created_at, resolved_at)
- trade_items(trade_id, side, item_id, qty, gold)
- market_listings(id, seller_character_id, item_id, qty, price_gold, expires_at)
- dungeon_runs(id, leader_character_id, dungeon_type, floor, status, created_at)
- dungeon_members(run_id, character_id)
- kingdom_territories(id, zone_id, controlling_guild_id, tax_rate, claimed_at)
- chat_messages(id, zone_id, channel, character_id, message, created_at)

### Redis
- presence:{region}:{zone} -> set character_id (TTL)
- position:{character_id} -> x, y, facing
- chat:pubsub:{region}:{zone}
- rate_limit:{account_id}:{endpoint}
- session:{account_id}

## Kontrak API
REST (global auth):
- POST /auth/register {username, password}
- POST /auth/login {username, password}
- POST /auth/refresh {refreshToken}
- GET /regions

REST region:
- GET /characters
- POST /characters {name, class, appearance}
- DELETE /characters/{id}

WebSocket /world?zone=ars&characterId=...:
- server -> client: player_joined, player_left, state_batch, chat, trade_offer, guild_event, dungeon_event, zone_change
- client -> server: move_intent, chat, interact, attack, trade_response, guild_command, claim_territory

Anti-cheat minimal:
- Validasi kecepatan dari move_intent (server hitung posisi)
- Cooldown skill di server
- Rate limit
- Trade/guild/market = transaksi DB atomik
- Loot dungeon roll di server
- Klaim wilayah hanya lewat guild leader + event server

## Roadmap
- M1: UI tab MULTIPLAYER (Login/Register/pilih region) tanpa network.
- M2: Backend Ktor + auth global + DB account.
- M3: Region DB + characters + WebSocket 1 zone + chat + presence.
- M4: Trade escrow + guild + guild bank + audit log.
- M5: Dungeon instance + PvP + kerajaan.
- M6: 4 region + config REGION.
- M7: Zona besar (JSON map + visible-range culling) sebelum rilis MMO.

## M7+ — WORLD EXPANSION (target jangka panjang, di luar M1-M6)
Target pemain (visi):
- Ratusan desa (100-300)
- Puluhan kota (20-40)
- 12 kerajaan besar + 1 kerajaan utama
- 14 dungeon/goa
- 2 ibukota perdagangan
- Fasilitas: guild hall, serikat/blacksmith, alchemy lab, bank, market, stable, tavern, kuil

REALITAS SCOPE (rilis awal MMO-lite):
- 3-5 kota, 8-12 desa, 1-2 kerajaan, 2-3 dungeon, 1 trade hub.
- Angka target besar dicapai lewat PROCEDURAL + TEMPLATE + SEED, bukan hardcode.
- Zona tetap per chunk (40x40 s/d 80x80), bukan satu map raksasa.

Strategi teknis:
- Format map JSON/aset (klien & server pakai sama), tidak lagi buildArsMap hardcoded.
- Seeded generator (LCG) untuk desa/kota/dungeon dari template.
- Server-side zone state (Postgres/Redis): presence, musuh, quest, kepemilikan kerajaan.
- Viewport culling wajib (cuma gambar tile dalam viewport + buffer).
- Content pipeline: template kerajaan/desa/dungeon + seed -> generate data deterministic.
- Handcrafted: 1 kerajaan utama, 2 ibukota perdagangan, dungeon kunci cerita.
- Sisa kerajaan/desa/kota: generated dari template + seed (banner, palet, musuh, ekonomi beda).

Aturan:
- Offline mode tetap 100% lokal (tidak berubah).
- Dunia server besar TIDAK dibawa ke offline; hanya untuk tab MULTIPLAYER.
- Collision grid tetap 32px. Format peta baru wajib backward-compatible untuk zona lama.
