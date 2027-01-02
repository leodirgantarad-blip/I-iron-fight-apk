# IRON FIGHT — VISI MMORPG (acuan jangka panjang)

## Visi World Server (target akhir)
- Ratusan desa (100–300)
- Puluhan kota (20–40)
- 12 kerajaan besar + 1 kerajaan utama
- 14 dungeon / goa
- 2 ibukota perdagangan
- Banyak fasilitas: guild hall, serikat, blacksmith, alchemy lab, bank, market, stable, tavern, kuil

## Struktur Zona
- Setiap kota/desa dipisah zona buffer (hutan, padang, bioma lain)
- Zona antar-kota berpeluang punya dungeon/goa sebagai jeda
- Zona selalu per chunk (bukan map raksasa): VILLAGE 50x50, TOWN 80x80,
  CAPITAL 100x100, WILDERNESS 90x90–100x100, DUNGEON 30x40–50x50,
  EVENT_ARENA 40x40, TRADE_HUB 80x80
- Dunia = graph zona, nyambung lewat portal/gerbang
- Collision grid tetap 32px

## Fitur MMORPG (wajib ada di target akhir)
1. Sistem barter / trade / market (direct trade, barter board, NPC shop)
2. Nametag + level bar di samping nama pemain
3. Item drop (auto-pickup atau drop on ground)
4. Ekonomi seimbang (faucets + sinks: quest, mob drop, NPC shop, market tax,
   teleport fee, guild creation fee, event fee)
5. Role system: FOUNDER, ADMIN, MODERATOR, STAFF, PLAYER (+ role guild terpisah)
6. Title system (achievement, event, role)
7. Area khusus event: PVP arena, hunting event
8. Chat channels: GLOBAL, LOCAL, GUILD, ADMIN, FRIEND (PM)
9. Guild/serikat + guild bank (audit log)
10. Kerajaan (kepemilikan wilayah, pajak, klaim guild)

## Arsitektur Multiplayer
- Offline mode 100% lokal, tidak pernah menyentuh server
- Tab MULTIPLAYER terpisah (paket com.example.multiplayer)
- Akun: global auth + karakter per region
- Region: ASIA, US, UK, NA (1 codebase, config REGION)
- Backend: Ktor + PostgreSQL + Redis, deploy via Pterodactyl (egg custom)
- DB & Redis di luar container panel (Neon/Upstash eksternal, atau volume persistent)
- Server-authoritative untuk: posisi, damage, trade escrow, guild bank,
  market, loot dungeon, PvP, klaim wilayah, chat rate limit
- Zona world data: JSON asset, dipakai klien & server (single source of truth)
- Map definition pindah dari Kotlin hardcoded ke JSON asset
- Seeded generator (LCG) untuk desa/kota/dungeon dari template (M7+)

## Roadmap tahapan
- Fase A (sekarang): World Preview offline — JSON zona + preview screen (client only)
- M2 (sekarang, paralel): Backend Ktor auth — register/login/refresh/regions
- M2b (setelah keduanya): Client auth wiring — Ktor Client + kotlinx-serialization
- M3: World sync WebSocket — 1 zona, presence, chat LOCAL+GLOBAL, nametag+level
- M3.5: Roles + moderation + titles dasar
- M4: Ekonomi + guild + drop + trade escrow + market/barter + chat GUILD/ADMIN/FRIEND
- M5: Event area (PVP arena, hunting event) + dungeon instance + PvP server-authoritative
- M6: 4 region deploy (Asia/US/UK/NA), auth global + karakter per region
- M7+: World Expansion via template + seed (12 kerajaan, puluhan kota, ratusan desa)

## Aturan tetap
- Offline tidak pernah tersentuh perubahan multiplayer
- LAN co-op tetap ada sebagai LAN lokal
- Collision grid 32px tidak berubah
- Format map JSON backward-compatible dengan zona lama
- Tidak ada drawCircle/ellipse baru di sprite/tile
- Semua perubahan besar via branch + commit kecil

## Wishlist Update (dari pemain, 2026-01-02)

### Dungeon overhaul
- Bioma dungeon (bukan cuma dark)
- Monster khas per bioma
- Bos setiap 10 lantai
- Max floor 100-200, dungeon khusus bisa infinite
- Bos berbeda per lantai (bukan repeat)
- Mob baru massal
- Trap system (memorizable, deadly/non-deadly)

### Job system (server)
- Messenger (teleport 10dtk setelah ambil surat di mail facility)
- Blacksmith, Farmer, Petani, Medic, dll
- Mail facility di kota/serikat
- Skill khusus per job

### Currency
- Gold (patokan), Silver, Copper (3-tier)
- Diamond coin (event/top-up only)
- Skill book (rare, >3 gold = 1300 silver = 4000 copper)

### Age + Academy + Role system
- Age 1 saat spawn pertama, tanpa basic skill
- Akademi kota (staff admin, kadang user jadi guru)
- Study sampai age 5 → exam → pilih role
- Role tanpa akademi (Messenger, dll) — just pick job
- Extra role: berserker, dll
- Settings menu: penjelasan game
- Raja + bandit role (kompleks)

### Skill tree rework
- Skill tree per role (no cross-role)
- Skill book untuk unlock outside-role

### House + Inn + Tax
- Inn setiap kota/desa (multi-lantai)
- Player house permanent
- Tax 16 hari, 2x unpaid → evict
- House tax < inn tax
- TCOTT job: 60% inn discount lifetime + gerobak

### Item + NPC + Cosmetics
- Special items + normal items
- NPC walking, dating, side quest, shop
- HD clothing purchase
- Horse shop (mounts only)
- TCOTT (The Carrier of the Traveler) job
- Character quality update (HD)
- Abandoned huts (rest spots)
- Persistent position (keluar game → spawn tetap di posisi terakhir)

### Mystery chunks
- Cracked earth, corpses, monsters
- Story + mystery

### Iron City (Knight of Iron)
- Megacity AoT-scale
- Shops, facilities, kingdom, military, hospital, inn, adventure guild
- Mail center, associations, empty houses, inns, bars
- Dark alleys (gambling), homeless NPCs, church
- Isekai anime themes in one giant chunk

### Kota ENVY (Ancient Gods' Feast)
- Ruined fortresses, skulls, strong monsters + small
- Center castle → enter → Pecahan Laplace super buffed (atk/speed/mp/hp, 50 players not enough)
- Portal entry warning "Return to your origin if you want to live" (2x)
- After enter: must kill 100 monsters to escape
- Server locked; die = spawn in city with gold/equipment lost, start from zero
- Win = return home

### Marriage
- Wedding venue + player-to-player marriage

### Race system
- Dwarf, Human, Demon, Elf, Beast
- Different passive skills, can level

### PK (Player Kill)
- Kill/steal other player
- Required: forest chunk or biome far from village/city

### Supporter role
- Like mage; buff self+team, heal team
- 1 attack: element magic shot (fire, water, earth, rock)
- Sometimes strong, sometimes weak

### Leaderboard
- City board, top 50-1 displayed
- Dungeon completion / boss kill / achievement speed

### Abandoned huts
- Rest spots in forest/near village/city/dungeon
- Persistent position (player position saved on exit)
