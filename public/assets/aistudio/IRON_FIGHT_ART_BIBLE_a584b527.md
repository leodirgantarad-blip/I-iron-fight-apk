# IRON FIGHT — COMPLETE ART BIBLE

**Dokumen:** Visual Production Bible  
**Versi:** 1.0 — Foundation Draft  
**Target:** Android & iOS, landscape  
**Genre:** 2D Mobile Action RPG — Offline + LAN Co-op  
**Rendering:** Pixel art 16-bit / SNES-inspired, top-down 3/4  
**Unit dasar:** 32 × 32 px  
**Status:** Art direction dan asset specification; siap dijadikan production brief.

---

## 0. Arah seni dan prinsip produksi

### 0.1 Visual identity

IRON FIGHT adalah fantasy action RPG dengan dunia yang terasa luas, hangat, dan penuh petualangan, tetapi memiliki ancaman monster dan konflik kerajaan. Visual harus menggabungkan:

- **Charm dan keterbacaan:** bentuk sederhana, siluet kuat, warna lingkungan yang hidup.
- **Combat yang tegas:** senjata, monster, hit effect, dan telegraph serangan langsung terbaca pada layar ponsel.
- **Nuansa fantasi klasik:** kota batu dan kayu, guild, toko, perpustakaan sihir, dungeon, gurun, benteng, dan wilayah iblis.
- **Pixel craft:** setiap pixel disengaja; tidak ada blur, anti-alias, atau garis subpixel.

Inspirasi genre dan suasana boleh diambil dari JRPG/fantasy klasik. Semua karakter, monster, lambang, kostum, lingkungan, dan logo IRON FIGHT harus memiliki desain orisinal; jangan menyalin siluet, ilustrasi, kostum khas, logo, atau lokasi dari karya lain.

### 0.2 Hirarki keterbacaan

Urutan prioritas saat asset tampil di layar kecil:

1. Siluet dan arah hadap.
2. Kontras karakter terhadap ground.
3. Arah serangan / area bahaya.
4. Identitas warna dan detail utama.
5. Ornamen kecil.

Detail dekoratif harus dikurangi sebelum mengorbankan siluet atau keterbacaan. Pemain dan monster aktif harus lebih kontras daripada dekorasi latar.

### 0.3 Aturan kamera

- Proyeksi: top-down 3/4 dengan tampilan orthographic.
- Sudut visual: sekitar 26,57° sesuai brief.
- Tile grid: 32 × 32 px; gunakan grid konsisten.
- Untuk lingkungan isometric 2:1, bentuk lantai/diamond memakai rasio lebar:tinggi 2:1. Tile 32 × 32 adalah cell atlas; diamond visual dapat memakai area 32 × 16 di dalam cell 32 × 32.
- Hindari perspektif satu titik dan garis horizon realistis.
- Objek tinggi (pohon, bangunan, pilar) boleh melewati cell dasar, tetapi pivot/anchor tetap di titik kontak kaki dengan tanah.

### 0.4 Pixel rules wajib

| Aspek | Standar |
|---|---|
| Tile | 32 × 32 px per cell |
| Player / NPC | 32 × 48 px |
| Boss | 192 × 192 atau 256 × 256 px |
| Outline | 1 px; gunakan outline selektif bila siluet gelap |
| Shading | 3 tone utama: light, mid, shadow |
| Anti-aliasing | Tidak boleh |
| Smoothing / blur | Tidak boleh |
| Gradient halus | Tidak boleh; gunakan cluster pixel / dithering terkontrol |
| Transparansi | Tidak untuk pixel karakter/tileset; boleh untuk VFX lembut bila benar-benar diperlukan |
| Filtering | Nearest-neighbor / point sampling |
| Padding atlas | 0 px antar-frame dalam strip; beri padding atlas terpisah saat packing engine bila dibutuhkan |
| Bleed | 0 px |
| Anchor karakter | Bottom-center |
| Anchor objek lingkungan | Titik kontak dengan tanah / bottom-center |

**Catatan import:** sprite sheet tanpa padding cocok untuk strip frame, tetapi saat atlas digabung untuk texture sampling, gunakan extrusion/padding di proses packing engine bila diperlukan. Jangan menambahkan bleed ke gambar sumber.

### 0.5 Skala dan readability mobile

- Rancang karakter pada resolusi native, jangan menggambar besar lalu mengecilkan dengan smoothing.
- Detail wajah dibatasi pada mata, rambut, dan satu ciri pembeda.
- Icon item harus tetap dikenali pada 32 × 32 px.
- Tombol sentuh memakai area hitbox lebih besar daripada ikon visual bila diperlukan.
- HUD tidak boleh menutupi area pertarungan utama; gunakan opacity panel secukupnya dan jaga teks tetap kontras.

---

## 1. Master palette

### 1.1 UI / interface palette

| Token | Hex | Penggunaan |
|---|---|---|
| UI_DARK_BROWN | `#3A2A1A` | Panel background |
| UI_MEDIUM_BROWN | `#5C4030` | Border/panel midtone |
| UI_GOLD | `#C9A94A` | Accent, selected, highlight |
| UI_CREAM | `#E8D4A2` | Primary text |
| UI_BLOOD_RED | `#8B2E2E` | Danger, warning, HP low |
| UI_SHADOW | `#1A0F05` | Deep shadow |
| UI_WHITE | `#F5F0E5` | Highlight / brightest text |

### 1.2 Element palette

| Element | Light | Mid | Shadow |
|---|---|---|---|
| Fire | `#FFB347` | `#FF6B2B` | `#C43A1A` |
| Water | `#7DD8F0` | `#3DA5D9` | `#1F5F8B` |
| Wind | `#B0F0B0` | `#7DD87D` | `#3A8C3A` |
| Earth | `#D4A574` | `#A67C52` | `#6B4A2E` |
| Lightning | `#FFF28A` | `#FFD93D` | `#B8951A` |
| Dark | `#7B4DA8` | `#4A2C6B` | `#2A1A3D` |
| Holy | `#FFFFFF` | `#FFE9B0` | `#C9A94A` |

### 1.3 Rarity palette

| Rarity | Hex | Penggunaan |
|---|---|---|
| Common | `#B0B0B0` | Border item dasar |
| Uncommon | `#4CAF50` | Border item tidak umum |
| Rare | `#2196F3` | Border item langka |
| Epic | `#9C27B0` | Border item epik |
| Legendary | `#FF9800` | Border item legendaris |

### 1.4 Character skin palette

| Skin set | Light | Mid | Shadow |
|---|---|---|---|
| Skin 1 | `#F5D5B0` | `#D4A574` | `#A67C52` |
| Skin 2 | `#E8C9A0` | `#B8935E` | `#8B6A3E` |
| Skin 3 | `#8B6B4A` | `#5C4030` | `#3A2A1A` |

Skin set adalah pilihan palet visual karakter fiksi, bukan penanda identitas atau kategori manusia.

### 1.5 Hair palette

| Warna | Light / highlight | Shadow |
|---|---|---|
| Brown | `#6B4A2E` | `#4A2F1A` |
| Black | `#2A2018` | `#1A0F05` |
| Blonde | `#E8D4A2` | `#B8951A` |
| Red | `#C43A1A` | `#8B2E2E` |
| White | `#F5F0E5` | `#B0B0B0` |

### 1.6 Aturan batas palette

- Maksimal 32 warna aktif per kota/scene palette, termasuk warna outline dan highlight.
- Global palette master boleh memuat seluruh warna yang tercantum di atas; setiap tileset mengambil subset yang relevan.
- Reuse warna antar-asset sejauh mungkin agar sprite, item, dan environment terasa satu dunia.
- Jangan menambahkan warna baru hanya untuk detail satu pixel. Cari warna terdekat dari master palette terlebih dahulu.
- VFX boleh memakai kombinasi terang dari elemen, tetapi tetap memakai hard pixel edges.

---

## 2. Struktur file dan naming convention

### 2.1 Folder produksi yang disarankan

```text
IRON_FIGHT_ASSETS/
├── bible/
│   └── IRON_FIGHT_ART_BIBLE.md
├── palette/
│   ├── iron_fight_master_palette.png
│   └── palette_reference.aseprite
├── characters/
│   ├── player/
│   │   ├── sword/
│   │   ├── magic/
│   │   └── support/
│   ├── npcs_important/
│   └── npcs_citizens/
├── monsters/
│   ├── rank_f/ ... rank_s/
├── bosses/
├── tilesets/
│   ├── grassland_ars/
│   ├── city_sharia/
│   ├── dungeon_ratakia/
│   ├── desert_rapan/
│   ├── demon_rikarisu/
│   └── fortress_roa/
├── vfx/
├── ui/
│   ├── menu/
│   ├── hud/
│   ├── inventory/
│   ├── skill_tree/
│   ├── crafting/
│   ├── settings/
│   └── dialogue/
└── items/
    ├── weapons/ armor/ helmets/ boots/
    ├── accessories/ consumables/ materials/ quest/
```

### 2.2 Nama file sprite

Pola utama:

```text
[entity]_[action]_[direction].png
```

Contoh:

```text
player_idle_down.png
player_walk_left.png
player_attack_up.png
goblin_walk_right.png
red_leaf_tiger_charge_down.png
```

Aturan tambahan:

- Gunakan lowercase `snake_case`.
- Nama arah baku: `down`, `up`, `left`, `right`.
- Tambahkan nomor variasi jika ada: `citizen_01_idle_down.png`.
- Tambahkan fase boss: `gal_farion_phase_01.png`, `laplace_fragment_phase_03.png`.
- Tambahkan versi bila revisi tidak kompatibel: `_v02`; jangan menimpa asset produksi tanpa versioning.

### 2.3 Format dan metadata

| Asset | Format | Catatan |
|---|---|---|
| Sprite karakter | PNG RGBA | Transparan, native pixel grid |
| Tileset | PNG RGBA | Atlas grid 32 × 32 |
| VFX | PNG RGBA | Frame strip / grid, additive blend di engine |
| UI mockup | PNG | 1920 × 1080 landscape |
| Palette | PNG / GPL / ASE | Simpan swatch bernama |
| Source kerja | Aseprite `.aseprite` | Simpan layer dan frame untuk edit |

PNG adalah format export. Simpan file sumber editable (misalnya Aseprite) agar pixel dapat diperbaiki tanpa menggambar ulang.

### 2.4 Sprite sheet layout

- Default: horizontal strip, kiri ke kanan, urutan frame `00` sampai `NN`.
- Padding antar-frame: 0 px; bleed: 0 px.
- Setiap frame memiliki ukuran canvas yang sama untuk satu animasi.
- Anchor/pivot konsisten di semua frame. Untuk karakter, bottom-center berada pada koordinat canvas yang sama.
- Jangan crop otomatis berdasarkan alpha jika crop akan menggeser pivot.
- Nama strip dapat memakai nama animasi lengkap, misalnya `player_idle_down.png`.
- Jika engine memerlukan metadata, sertakan `.json` terpisah berisi `frame_width`, `frame_height`, `frame_count`, `fps`, `loop`, dan `anchor_x/anchor_y`.

---

## 3. Karakter pemain

### 3.1 Base design

**Canvas:** 32 × 48 px.  
**Anchor:** bottom-center pada titik kaki menyentuh ground.  
**Konsep:** petualang muda, tunik sederhana, ikat pinggang, rambut pendek sederhana, sepatu perjalanan. Bentuk kepala dibuat sedikit besar agar ekspresi terbaca pada layar mobile.

Detail siluet:

- Kepala dan rambut: sekitar 14–18 px dari tinggi sprite, tanpa detail rambut berlebihan.
- Torso: tunik dengan satu aksen belt yang jelas.
- Lengan: jangan menyatu dengan torso pada semua arah; sisakan 1 px pembeda jika memungkinkan.
- Kaki: dua bentuk terpisah pada frame walk.
- Peralatan tangan dapat muncul pada frame attack/cast, tetapi tidak boleh mengubah anchor.

### 3.2 Class/path palette swaps

Gunakan base anatomy dan animasi sama; ganti hanya outfit, weapon, dan beberapa aksen warna.

| Path | Warna identitas | Outfit / equipment |
|---|---|---|
| Sword Path | Merah gelap, perak | Tunik merah gelap, pedang perak |
| Magic Path | Biru, kayu | Jubah biru, tongkat kayu |
| Support Path | Coklat, kulit | Apron coklat, tas kulit |

### 3.3 Animasi per arah

Semua animasi dibuat untuk `down`, `up`, `left`, dan `right`.

| Animasi | Frame | FPS | Mode | Durasi kira-kira |
|---|---:|---:|---|---:|
| Idle | 4 | 6 | Loop | 0,67 s / loop |
| Walk | 8 | 10 | Loop | 0,80 s / loop |
| Attack | 6 | 12 | One-shot | 0,50 s |
| Cast | 5 | 10 | One-shot | 0,50 s |
| Hurt | 2 | 15 | One-shot | 0,13 s |
| Death | 6 | 8 | One-shot | 0,75 s |

### 3.4 Catatan pose

- `down`: wajah dan torso menghadap kamera; senjata terlihat di sisi tangan.
- `up`: bagian belakang kepala/jubah terlihat; jangan menampilkan fitur wajah.
- `left` dan `right`: profil konsisten; tentukan satu sisi sebagai dasar lalu mirror hanya bila desain senjata/kostum simetris.
- Idle: gerakan kecil berupa breathing, rambut, atau ujung tunik; jangan menggeser kaki.
- Walk: kontak kaki bergantian dan bob tubuh ringan; kaki tidak boleh meluncur.
- Attack: anticipation → wind-up → strike → follow-through → recovery. Arah weapon arc mengikuti arah hadap.
- Cast: tangan/staff naik, rune kecil, pose release; VFX dipisahkan dari sprite tubuh.
- Hurt: recoil singkat; hindari efek luka grafis.
- Death: jatuh/berlutut lalu fade tidak perlu tertanam dalam sprite; state visual harus tetap terbaca.

### 3.5 Prompt kategori player

**Deskripsi:** sprite petualang orisinal 32 × 48 px, kepala sedikit besar, tunik sederhana, belt, boots, empat arah, outline 1 px, tiga tone, frame seragam, anchor kaki tetap.

**Prompt siap pakai:** lihat bagian 14.1.

---

## 4. NPC

### 4.1 NPC penting (7 karakter)

Semua 32 × 48 px, bottom-center anchor, idle 4 frame, 6 fps loop sebagai default. Setiap NPC harus dikenali dari siluet + satu prop utama.

| ID | Karakter | Desain / prop pembeda | Warna utama |
|---|---|---|---|
| `blacksmith` | Pria tua, brewok, apron kulit, palu | Coklat kulit, abu besi, amber |
| `alchemist` | Wanita muda, jubah hijau, kacamata | Hijau, krem, botol kecil |
| `cook` | Pria gemuk, celemek putih, topi chef | Putih, coklat, merah tomat |
| `merchant` | Pria kurus, jubah ungu, koin | Ungu, emas, coklat |
| `guild_master` | Pria tegap, zirah, papan misi | Baja, biru tua, kayu |
| `king_noble` | Pria paruh baya, jubah emas, mahkota | Emas, merah marun, krem |
| `village_girl` | Anak muda, gaun simpel | Warna pastel dari palette kota |

Jangan membuat detail wajah realistis. Ekspresi cukup melalui bentuk rambut, mata, kumis/brewok, dan postur.

### 4.2 NPC warga (6 variasi)

- Enam base variation: pria muda, wanita muda, pria tua, wanita tua, pekerja, traveler.
- Canvas 32 × 48 px; idle 4 frame; walk 6 frame.
- Gunakan variasi rambut, pakaian, warna apron, tas, scarf, dan topi.
- Hindari NPC warga yang terlalu mirip siluetnya dengan player atau NPC penting.
- Randomization memakai palet terbatas: maksimal 2–3 outfit variant per base agar kota tetap konsisten.

### 4.3 Naming

```text
blacksmith_idle_down.png
alchemist_idle_down.png
cook_idle_down.png
guild_master_idle_down.png
citizen_01_idle_down.png
citizen_01_walk_left.png
```

### 4.4 Prompt kategori NPC

**Deskripsi:** fantasy town NPC sprite 32 × 48, satu ciri profesi sangat jelas, idle 4-frame, empat arah bila diperlukan, palet lokal maksimal 32 warna.

---

## 5. Monster bestiary (14 entitas)

### 5.1 Aturan umum monster

- Siluet harus terbaca dari ukuran asli sebelum detail ditambahkan.
- Rank lebih tinggi berarti bentuk lebih kompleks dan ukuran lebih besar, bukan sekadar warna lebih terang.
- Mata, tanduk, senjata, punggung, atau pola tubuh dipakai sebagai ciri utama.
- Tiap monster mempunyai 3 tone shading dan outline 1 px.
- Animasi serang perlu anticipation agar pemain bisa membaca bahaya.
- VFX serangan disimpan terpisah agar sprite monster dapat dipakai ulang.

### 5.2 Registry monster

| Rank | ID | Ukuran | Animasi / frame | Deskripsi visual |
|---|---|---:|---|---|
| F | `slime` | 32 × 32 | Bounce 8 frame | Blob hijau, mata sederhana, bentuk lucu tetapi berbahaya; transparansi cukup disimulasikan dengan cluster highlight, bukan alpha |
| F | `giant_bat` | 32 × 32 | Fly + attack 12 frame | Kelelawar ungu, sayap kontras, mata kecil terang |
| F | `assault_dog` | 32 × 32 | Run + bite 12 frame | Anjing liar coklat, telinga tajam, postur rendah |
| E | `goblin` | 32 × 48 | Walk + attack 16 frame | Humanoid hijau kecil, telinga runcing, perlengkapan sederhana |
| E | `wild_boar` | 48 × 32 | Run + charge 16 frame | Babi hutan, taring jelas, badan rendah |
| D | `terminate_boar` | 64 × 48 | 20 frame | Babi raksasa bertanduk, bahu besar, bekas armor alami |
| D | `orc_warrior` | 48 × 64 | 20 frame | Orc berotot membawa kapak; siluet bahu dan kapak menonjol |
| C | `poison_spider` | 48 × 48 | 20 frame | Laba-laba ungu, pola racun pada abdomen, kaki terpisah jelas |
| C | `red_leaf_tiger` | 64 × 48 | 24 frame | Macan merah, daun di punggung, garis tubuh terbaca |
| B | `dark_mage` | 48 × 64 | 20 frame cast | Humanoid berjubah gelap dan hood, staff/rune ungu |
| B | `karentosaurus` | 96 × 64 | 24 frame | Dinosaurus merah besar, ekor dan rahang kuat, profil jelas |
| A | `iron_golem` | 64 × 96 | 24 frame | Golem batu-besi, sendi blok, core bercahaya |
| A | `red_dragon` | 128 × 96 | 32 frame | Naga merah, sayap lebar, kepala dan ekor jelas; fly + fire breath |
| S | `ancient_wyrm` | 192 × 128 | 40 frame | Naga emas kuno, tubuh panjang, tanduk/crest, pola rune sederhana |

### 5.3 Animasi monster — pembagian frame default

Jika brief hanya memberi total frame tanpa daftar subaksi, gunakan pembagian awal berikut dan sesuaikan setelah gameplay test:

| Entity | Pembagian awal |
|---|---|
| Slime (8) | 4 bounce idle + 4 squash/jump landing |
| Giant Bat (12) | 6 fly loop + 6 attack swoop |
| Assault Dog (12) | 6 run loop + 6 bite |
| Goblin (16) | 8 walk loop + 8 attack |
| Wild Boar (16) | 8 run loop + 8 charge |
| Terminate Boar (20) | 8 idle/move + 6 wind-up + 6 charge |
| Orc Warrior (20) | 8 walk + 6 axe wind-up + 6 strike/recovery |
| Poison Spider (20) | 8 crawl + 6 raise legs + 6 venom attack |
| Red Leaf Tiger (24) | 8 prowl + 8 run + 8 pounce |
| Dark Mage (20) | 8 idle/cast prep + 6 charge rune + 6 release |
| Karentosaurus (24) | 8 walk + 8 run + 8 bite/stomp |
| Iron Golem (24) | 8 heavy walk + 8 slam + 8 recoil/recovery |
| Red Dragon (32) | 8 fly loop + 8 turn/hover + 8 breath prep + 8 fire breath |
| Ancient Wyrm (40) | 10 hover/coil + 10 turn + 10 breath/beam prep + 10 attack/recovery |

Pembagian ini adalah baseline produksi; semua frame dalam satu action strip harus memiliki pivot yang sama. Untuk multi-aksi yang perlu event timing, ekspor strip terpisah.

### 5.4 Monster color notes

| Monster | Warna utama |
|---|---|
| Slime | Wind greens `#B0F0B0`, `#7DD87D`, `#3A8C3A` |
| Giant Bat | Dark purples `#7B4DA8`, `#4A2C6B`, `#2A1A3D` |
| Assault Dog | Earth browns `#D4A574`, `#A67C52`, `#6B4A2E` |
| Goblin | Wind/earth greens + brown gear |
| Wild / Terminate Boar | Earth browns + tusk cream |
| Orc Warrior | Earth + UI dark brown, weapon steel gray |
| Poison Spider | Dark purple + poison green accent |
| Red Leaf Tiger | Fire red + leaf green |
| Dark Mage | Dark palette + violet rune |
| Karentosaurus / Red Dragon | Fire palette |
| Iron Golem | Earth/steel neutral, core elemental accent |
| Ancient Wyrm | Holy gold + earth shadow |

### 5.5 Prompt kategori monster

**Deskripsi:** monster sprite sheet dengan ukuran canvas yang ditentukan registry, top-down 3/4, siluet kuat, 3-tone, outline 1 px, frame konsisten, action pose yang terbaca.

---

## 6. Boss design

> Nama boss di bawah dipakai sebagai label kerja proyek. Desain visual harus tetap berupa interpretasi orisinal berdasarkan brief bentuk dan warna, bukan tiruan desain karakter dari karya lain.

### 6.1 Boss 01 — Gal Farion

- Canvas: 192 × 192 px.
- Archetype: sword champion / knight boss.
- Siluet: ksatria berarmor emas, pedang besar, cape merah.
- Fase 1: pose normal; armor emas, pedang terbaca, cape jatuh ke belakang.
- Fase 2: aura biru muncul pada tepi armor/pedang; tubuh dan pose tetap dikenali.
- Fase 3: aura merah, mata bercahaya; kontras meningkat tetapi outline tetap jelas.
- Anchor: bottom-center di titik kaki.
- Fase sebaiknya berupa sprite/overlay terpisah agar dapat berubah tanpa menggambar ulang semua animasi.

**Warna:** Holy `#FFFFFF`, `#FFE9B0`, `#C9A94A`; Fire accent `#FF6B2B`; UI shadow `#1A0F05`; aura biru dari Water palette.

**Asset minimum:** `gal_farion_phase_01.png`, `gal_farion_phase_02_aura.png`, `gal_farion_phase_03_aura.png`, plus action sprite terpisah bila diperlukan.

### 6.2 Boss 02 — Laplace Fragment

- Canvas: 256 × 256 px.
- Archetype: dark four-armed magical entity.
- Siluet: entitas humanoid gelap dengan empat tangan, wajah minim ekspresi, crystal ungu di dada.
- Fase 1: humanoid gelap, empat lengan mudah dihitung dan tidak saling menumpuk.
- Fase 2: sayap muncul sebagai layer/pose baru; outline sayap harus terpisah dari tangan.
- Fase 3: proporsi membesar secara visual dan glow ungu intens; crystal dada menjadi focal point.
- Anchor: bottom-center / ground contact.
- Gunakan Dark palette sebagai dasar; crystal memakai highlight violet dan sedikit white pixel.

**Warna:** Dark `#7B4DA8`, `#4A2C6B`, `#2A1A3D`; UI shadow `#1A0F05`; crystal highlight `#F5F0E5`.

**Asset minimum:** `laplace_fragment_phase_01.png`, `laplace_fragment_phase_02_wings.png`, `laplace_fragment_phase_03_ascended.png`.

### 6.3 Boss readability

- Jangan biarkan aura menghilangkan outline badan.
- Efek fase harus berada pada layer tersendiri bila engine mendukung.
- Crystal, pedang, mata, dan cape adalah focal points; jangan menambah ornamen yang bersaing.
- Telegraph serangan diletakkan pada VFX/ground decal, bukan hanya perubahan pose kecil.

---

## 7. Tilesets dan environment

### 7.1 Aturan tileset umum

- Cell atlas: 32 × 32 px.
- Gunakan grid ketat; setiap tile punya indeks tetap dan label di file metadata.
- Lantai harus seamless pada empat sisi kecuali tile edge/corner khusus.
- Objek besar dapat memakai multi-cell footprint, tetapi origin tetap mengacu ke ground cell.
- Tile collision, decorative overlay, dan foreground canopy dipisahkan bila memungkinkan.
- Setiap kota/biome dibatasi maksimal 32 warna aktif.

### 7.2 Grassland / Ars — 40 tile

| Kelompok | Jumlah | Konten |
|---|---:|---|
| Grass basic | 5 | Rumput hijau polos, variasi cluster pixel |
| Grass + flowers | 3 | Bunga kecil warna berbeda |
| Dirt path | 5 | Lurus, tepi, sudut, persimpangan / variasi aus |
| Stone path | 3 | Batu rapi, retak ringan, variasi tepi |
| Trees | 5 | Kecil, sedang, besar, gugur, mati |
| Rocks | 3 | Batu kecil/sedang/kelompok |
| Water | 4 | Shallow, deep, edge, waterfall |
| House | 5 | Dinding, atap, pintu, jendela, papan nama |
| Fence | 3 | Lurus, sudut, rusak |
| Bridge | 2 | Horizontal/vertical atau dua orientasi sesuai grid |
| Decoration | 2 | Pot bunga, rambu |
| **Total** | **40** | |

**Deskripsi:** padang rumput hijau hangat dengan jalur tanah, batu, rumah kayu, pepohonan dan air biru. Ars adalah area awal yang aman dan ramah.

**Palet:** Wind greens, Earth browns, Water blues, UI cream untuk highlight. Maksimum 32 warna aktif.

**Prompt kategori:** top-down 3/4 32px tile atlas, seamless grassland village environment, cell grid yang konsisten.

### 7.3 City / Sharia — 80 tile

Tema: kota sihir dan perdagangan, bangunan bata, atap genteng, pintu kayu, jendela kaca. Konten minimal:

- Arsitektur umum: dinding bata, sudut dinding, atap genteng, pintu, jendela, tiang, tangga, trim, lantai plaza.
- Magic theme: pilar sihir, orb, rak buku, kuali, rune panel, lampu kristal.
- Perpustakaan: rak, meja baca, buku, tangga kecil, dekorasi gulungan.
- Toko: counter, etalase, peti, signage, rak barang.
- Guild hall: emblem orisinal, papan misi, kursi, meja, banner.

**Pembagian 80 tile yang disarankan:** 24 arsitektur umum + 16 magic props + 14 library + 14 shop + 12 guild hall. Pembagian ini menjaga jumlah total tepat 80 dan boleh diubah melalui atlas manifest.

**Palet:** UI browns, gold, cream, Dark purple, Water blue; maksimum 32 warna aktif.

### 7.4 Dungeon / Ratakia — 60 tile

Konten:

- Dinding batu gelap, corner, wall cap, lantai batu, lantai retak.
- Obor 4 frame animated.
- Tangga naik dan turun.
- Chest closed dan open; animasi membuka 6 frame.
- Pilar utuh dan rusak.
- Blood stain non-grafis berupa noda merah gelap dekoratif.
- Trap spike 4 frame.
- Portal animated 8 frame.

**Pembagian 60 tile yang disarankan:** 20 floor/wall + 8 torch/stair + 8 chest/pillar + 8 stain/trap + 8 portal parts + 8 corner/transition variants.

**Palet:** UI shadow, dark brown, stone gray netral dari common gray, Dark purple, Fire orange untuk obor.

### 7.5 Desert / Rapan — 40 tile

Konten: pasir dasar dan variasi, dune edge, kaktus, batu gurun, tenda, tulang, oasis, air dangkal, reruntuhan kecil, jejak dan dekorasi kering.

**Pembagian yang disarankan:** 12 sand/terrain + 6 cactus + 6 rocks + 5 tent parts + 4 bone props + 5 oasis/water + 2 accents = 40.

**Palet:** Earth light/mid/shadow, Fire highlight untuk senja, Water palette untuk oasis.

### 7.6 Demon / Rikarisu — 40 tile

Konten: tanah gelap, tulang, api, portal ungu, dinding obsidian, retakan energi, batu hitam, altar/obelisk.

**Pembagian yang disarankan:** 10 ground + 6 bone + 6 fire + 8 portal + 6 obsidian wall + 4 altar/rock = 40.

**Palet:** Dark element palette, UI shadow, Fire palette untuk api, aksen Holy putih hanya untuk kontras langka.

### 7.7 Fortress / Roa — 40 tile

Konten: bata benteng, lantai batu, jeruji, bendera, menara, meriam, gerbang, parapet, sudut benteng.

**Pembagian yang disarankan:** 12 fortress masonry + 6 bars/gate + 6 flags + 6 tower parts + 4 cannon parts + 6 battlement details = 40.

**Palet:** UI browns, common gray, gold accent, blood red untuk bendera.

### 7.8 Tile naming

```text
ars_grass_00.png
ars_grass_flower_01.png
ars_dirt_path_straight.png
sharia_magic_pillar_01.png
ratakia_torch_anim.png
rapan_oasis_water_00.png
rikarisu_obsidian_wall_01.png
roa_fortress_gate_00.png
```

### 7.9 Tileset prompt notes

Selalu minta atlas grid dengan setiap tile berada tepat di cell 32 × 32, tanpa perspektif campur, tanpa teks, tanpa garis grid tercetak, dan tanpa tile terpotong. Untuk tile seamless, sebutkan tepi kiri/kanan/atas/bawah harus dapat disambung.

---

## 8. VFX library

### 8.1 Aturan VFX

- Efek dibuat sebagai sprite sheet terpisah dari karakter.
- Hard edges; pixel glow dibuat dengan cluster warna terang, bukan blur.
- Engine blend mode: additive untuk efek energi/cahaya yang memang memerlukannya.
- Efek fisik seperti debu dapat memakai alpha terbatas; hindari transparansi kabur berlebihan.
- Titik asal efek dan pivot harus konsisten.

### 8.2 Daftar VFX

| ID | Ukuran canvas per frame | Frame | Timing | Deskripsi |
|---|---:|---:|---|---|
| `slash` | 96 × 96 | 6 × 4 rotasi | 12 fps | Arc tebasan; versi up/down/left/right |
| `fireball_projectile` | 48 × 48 | 8 | Loop | Bola api + trail |
| `fireball_impact` | 96 × 96 | 10 | 15 fps, one-shot | Ledakan api |
| `water_splash` | 64 × 64 | 8 | Default 10 fps | Percikan air |
| `lightning_bolt` | 128 × 64 | 6 | Default 12 fps | Beam petir |
| `earth_spike` | 64 × 64 | 8 | Default 10 fps | Duri tanah naik |
| `wind_slash` | 96 × 96 | 6 | Default 12 fps | Arc angin |
| `heal_aura` | 64 × 64 | 8 | 10 fps, loop | Aura heal + sparkle hijau |
| `buff_aura` | 64 × 64 | 6 | Loop | Aura emas |
| `level_up` | 128 × 128 | 12 | 12 fps, one-shot | Burst + rays |
| `blood_impact` | 48 × 48 | 6 | Default 12 fps | Hit marker merah abstrak, non-grafis |
| `dodge_dust` | 48 × 32 | 6 | Default 12 fps | Debu dodge |
| `chest_open` | 64 × 64 | 8 | Default 10 fps | Sparkle pembuka peti |
| `quest_complete` | 96 × 96 | 12 | Default 12 fps | Emblem quest + sparkle |
| `portal` | 96 × 96 | 8 | Loop | Portal energi |
| `summon_circle` | 128 × 128 | 10 | Default 10 fps | Lingkaran summon |

### 8.3 VFX palette

- Fire: `#FFB347`, `#FF6B2B`, `#C43A1A`.
- Water: `#7DD8F0`, `#3DA5D9`, `#1F5F8B`.
- Wind: `#B0F0B0`, `#7DD87D`, `#3A8C3A`.
- Earth: `#D4A574`, `#A67C52`, `#6B4A2E`.
- Lightning: `#FFF28A`, `#FFD93D`, `#B8951A`.
- Dark: `#7B4DA8`, `#4A2C6B`, `#2A1A3D`.
- Holy: `#FFFFFF`, `#FFE9B0`, `#C9A94A`.

### 8.4 VFX naming

```text
vfx_slash_down.png
vfx_slash_up.png
vfx_slash_left.png
vfx_slash_right.png
vfx_fireball_projectile.png
vfx_fireball_impact.png
vfx_heal_aura.png
vfx_summon_circle.png
```

---

## 9. UI / UX visual system

### 9.1 Global UI style

- Fantasy classic, thick readable pixel UI.
- Base panel: `#3A2A1A`.
- Border: `#5C4030` dengan highlight gold `#C9A94A`.
- Text: cream `#E8D4A2`; high emphasis `#F5F0E5`.
- Danger: `#8B2E2E`.
- Font target: PixelOperator Bold (TMP) atau font pixel yang memiliki lisensi sesuai distribusi game.
- Gunakan 9-slice panel agar UI dapat di-resize tanpa merusak sudut pixel.
- Teks penting tidak boleh lebih kecil dari ukuran yang masih terbaca pada resolusi perangkat target; uji pada layar fisik.

### 9.2 Main menu

**Canvas mockup:** 1920 × 1080 landscape.

- Background: kota Ars saat senja, tiga layer parallax (langit, bangunan/pepohonan tengah, foreground).
- Title: `IRON FIGHT`, logo pixel emas dengan outline coklat.
- Tombol center vertical: New Game, Continue, Host LAN, Join LAN, Settings, Exit.
- Tombol: panel brown 9-slice, gold border, cream text.
- Corner: versi game dan emblem kecil.
- State tombol: idle, focus/selected, pressed, disabled.
- Transisi: fade 0,2 s; slide 0,3 s; pressed scale 0,95 selama 0,1 s.

### 9.3 In-game HUD

**Landscape.**

| Posisi | Elemen | Ukuran / catatan |
|---|---|---|
| Top-left | Pause | 44 × 44 px |
| Top-left | HP | 200 × 16 px, red fill |
| Top-left | MP | 200 × 16 px, blue fill |
| Top-left | STA | 160 × 12 px, yellow fill |
| Top-right | Minimap | 192 × 192 px, gold 9-slice |
| Top-right | Room info | Hanya saat LAN |
| Bottom-left | Joystick | 96 × 96 px, semi-transparent |
| Bottom-left | Chat | 44 × 44 px |
| Bottom-right | Attack | 120 × 120 px, round, sword icon |
| Bottom-right | Dodge | 72 × 72 px, round, run icon |
| Above attack | Skill slots | 4 × 60 × 60 px, arc layout |
| Bottom-right | Potion | 44 × 44 px |
| Top-center | Zone name | Fade in/out 2 s |
| Under minimap | Quest tracker | Sekitar 25% lebar layar × 15% tinggi, semi-transparent |

**UX notes:**

- Letakkan joystick dan action buttons di safe zone ibu jari.
- Attack adalah tombol paling dominan; skill slot tetap terpisah dan tidak terlalu rapat.
- HP/MP/STA harus memiliki fill dan outline yang kontras.
- Quest tracker dapat collapse untuk memperluas area pandang.
- Room info LAN hanya muncul saat multiplayer aktif.
- Minimap tidak boleh menutupi notifikasi quest atau indikator boss.

### 9.4 Inventory

- Layout: 8 × 5 grid = 40 slot.
- Slot: 72 × 72 px.
- Kiri: Weapon, Armor, Helm, Boots, Ring1, Ring2, Amulet.
- Tengah: preview karakter dan stats.
- Atas kanan: gold display.
- Bawah: Sort, Filter, Close.
- Item rarity border mengikuti rarity palette.
- Selected slot diberi outline gold dan tooltip.
- Item icon berada di tengah slot; jangan mengubah aspect ratio.

### 9.5 Skill tree

- Grid: 6 × 4 = 24 skill icons.
- Icon: 64 × 64 px.
- Tier border: Beginner bronze sampai God rainbow.
- Locked: grayscale + lock icon; jangan mengandalkan grayscale saja, sertakan ikon lock.
- Selected: gold outline.
- Long-press mobile membuka tooltip; tap dapat memilih node.
- Node connection line harus cukup tebal untuk terlihat pada layar kecil.

### 9.6 Crafting

- Kiri: recipe list scrollable.
- Tengah: item preview dan ingredient list.
- Kanan: Craft button dan quality preview.
- Station icon di bagian atas.
- Ingredient yang kurang harus memiliki state disabled yang jelas.
- Hasil crafting preview memperlihatkan rarity/quality sebelum konfirmasi.

### 9.7 Settings

- Tab: Audio, Control, Graphics, Language.
- Slider: BGM 0–100, SFX 0–100.
- Toggle: Auto-attack, Show FPS, Vibration.
- Radio: Joystick / Tap-to-Move.
- Dropdown language: ID / EN.
- Selected tab memakai highlight gold; disabled setting memakai kontras lebih rendah tetapi tetap terbaca.

### 9.8 NPC dialogue

- Panel bottom 30% layar.
- Portrait NPC 128 × 128 px di kiri.
- Name di atas portrait.
- Text area scrollable.
- Next button kanan bawah.
- Panel 9-slice brown + gold border.
- Nama NPC dan teks dialog memiliki kontras terpisah.
- Saat co-op, dialog NPC harus menampilkan state pemain yang sedang berinteraksi tanpa memenuhi layar pemain lain.

### 9.9 UI asset naming

```text
ui_panel_brown_9slice.png
ui_button_primary.png
ui_button_pressed.png
ui_icon_pause.png
ui_icon_attack_sword.png
ui_icon_dodge.png
ui_hp_frame.png
ui_mp_frame.png
ui_sta_frame.png
ui_inventory_slot.png
ui_rarity_legendary.png
ui_dialog_panel.png
```

---

## 10. Item icon library

### 10.1 Aturan icon

- Ukuran setiap icon: 32 × 32 px.
- Outline 1 px, 3-tone shading.
- Siluet mudah dikenali pada ukuran asli.
- Satu focal object per icon; hindari latar dekoratif.
- Transparan di luar siluet.
- Rarity ditangani oleh UI slot border, bukan dengan mengubah semua icon dasar.

### 10.2 Weapon (12)

1. Wooden Sword
2. Iron Sword
3. Steel Sword
4. Flame Sword
5. Wooden Staff
6. Apprentice Staff
7. Magic Staff
8. Fire Staff
9. Wooden Bow
10. Hunter's Bow
11. Dagger
12. Enchanted Dagger

**Deskripsi kategori:** senjata ditampilkan diagonal 3/4, gagang dan ujung senjata harus berbeda value/warna. Api atau enchantment cukup berupa 2–4 cluster pixel agar tidak mengaburkan bentuk dasar.

**Palet:** Earth wood `#A67C52` / `#6B4A2E`; metal gray/common gray; Fire palette; Dark/Holy accent sesuai enchantment.

### 10.3 Armor (brief menyebut 10; daftar saat ini berisi 8)

1. Leather Vest
2. Iron Armor
3. Mage Robe
4. Enchanted Robe
5. Chain Mail
6. Plate Armor
7. Leather Pants
8. Iron Greaves

Dua slot tambahan belum ditentukan. Rekomendasi kandidat yang konsisten: `Traveler Cloak` dan `Reinforced Tunic`; jangan dianggap final sampai diputuskan.

**Palet:** Earth browns, common gray, Water blue, Dark purple, gold accent.

### 10.4 Helm (6)

1. Leather Cap
2. Iron Helm
3. Mage Hat
4. Ranger Hood
5. Crown
6. Mask

**Palet:** Earth browns, steel gray, Mage/Dark purple, gold.

### 10.5 Boots (brief menyebut 6; daftar saat ini berisi 4)

1. Leather Boots
2. Traveler Boots
3. Iron Boots
4. Boots of Speed

Dua slot tambahan belum ditentukan. Rekomendasi kandidat: `Mage Sandals` dan `Ranger Boots`; tunggu keputusan desain sebelum produksi final.

### 10.6 Accessory (8)

1. Ring of STR
2. Ring of AGI
3. Ring of INT
4. Amulet of Health
5. Amulet of Mana
6. Ring of Protection
7. Amulet of Speed
8. Lucky Charm

**Palet:** Gold `#C9A94A`, Holy, Water, Wind, dan Dark accent berdasarkan efek.

### 10.7 Consumables (10)

1. Health Potion (merah)
2. Mana Potion (biru)
3. Stamina Potion (kuning)
4. Antidote (hijau)
5. Elixir (ungu)
6. Grilled Meat
7. Fish Soup
8. Bread
9. Magic Scroll
10. Teleport Scroll

**Palet:** warna elemen/efek; makanan memakai Earth palette dan highlight warm cream.

### 10.8 Materials (18)

1. Iron Ore
2. Steel Ingot
3. Wood Log
4. Leather
5. Herb
6. Magic Herb
7. Poison Sac
8. Slime Gel
9. Bat Wing
10. Fang
11. Goblin Ear
12. Boar Meat
13. Boar Tusk
14. Tiger Pelt
15. Magic Stone
16. Dino Scale
17. Dragon Scale
18. Iron Core

**Palet:** Earth neutrals untuk material mentah; Wind green untuk herb; Dark purple untuk poison; elemental accent untuk magic stone/core.

### 10.9 Quest items (5)

1. Letter
2. Ancient Key
3. Holy Water
4. Demon Fragment
5. Sword God Fragment

**Palet:** UI Cream/Gold, Water, Dark purple, Holy. Quest item dapat memakai outline gold tipis untuk membedakannya dari material biasa.

### 10.10 Naming item

```text
item_weapon_wooden_sword.png
item_weapon_flame_sword.png
item_armor_iron_armor.png
item_helm_mage_hat.png
item_boots_traveler_boots.png
item_accessory_ring_of_int.png
item_consumable_health_potion.png
item_material_iron_ore.png
item_quest_ancient_key.png
```

---

## 11. Animation, transition, and timing standard

### 11.1 Player timing

| State | Frame | FPS | Loop | Durasi |
|---|---:|---:|---|---:|
| Idle | 4 | 6 | Ya | 0,67 s |
| Walk | 8 | 10 | Ya | 0,80 s |
| Attack | 6 | 12 | Tidak | 0,50 s |
| Cast | 5 | 10 | Tidak | 0,50 s |
| Hurt | 2 | 15 | Tidak | 0,13 s |
| Death | 6 | 8 | Tidak | 0,75 s |

### 11.2 VFX timing

| Efek | Frame | FPS | Mode |
|---|---:|---:|---|
| Slash | 6 | 12 | One-shot |
| Impact | 10 | 15 | One-shot |
| Heal | 8 | 10 | Loop |
| Level up | 12 | 12 | One-shot |

Efek lain mengikuti tabel VFX; bila FPS tidak ditentukan, gunakan 10–12 fps sebagai baseline dan sesuaikan berdasarkan rasa gerak.

### 11.3 UI transitions

| Interaksi | Durasi / nilai |
|---|---|
| Fade | 0,2 s |
| Slide | 0,3 s |
| Button press | Scale 0,95 selama 0,1 s |
| Zone title | Fade in/out dalam total sekitar 2 s |

Animasi UI tidak boleh menghambat respons sentuhan atau menahan pemain terlalu lama.

---

## 12. Asset QA checklist

### 12.1 Pixel integrity

- [ ] Semua dimensi sesuai spesifikasi.
- [ ] Tidak ada anti-aliasing, blur, atau pixel semi-transparent tak disengaja.
- [ ] Outline mayoritas 1 px dan konsisten.
- [ ] Shading maksimal 3 tone per material utama kecuali VFX.
- [ ] Tidak ada pixel stray di luar siluet.
- [ ] PNG memakai nearest-neighbor saat preview/import.

### 12.2 Sprite / animation

- [ ] Jumlah frame sesuai registry.
- [ ] Semua frame memiliki ukuran sama.
- [ ] Anchor bottom-center tidak bergeser.
- [ ] Arah hadap terbaca.
- [ ] Loop idle/walk tidak meloncat.
- [ ] Attack memiliki anticipation dan recovery.
- [ ] Transparansi bersih.

### 12.3 Tileset

- [ ] Grid 32 × 32 tepat.
- [ ] Tile seamless benar-benar seamless.
- [ ] Tidak ada gap/overlap antar-cell.
- [ ] Collision footprint dicatat terpisah.
- [ ] Palette tiap kota maksimal 32 warna aktif.
- [ ] Objek tinggi memiliki ground anchor yang benar.

### 12.4 UI / mobile

- [ ] Mockup 1920 × 1080 landscape.
- [ ] Tombol utama punya tap target yang cukup.
- [ ] Teks terbaca pada layar ponsel.
- [ ] Safe area dan area ibu jari diperhitungkan.
- [ ] State normal, selected, pressed, disabled tersedia.
- [ ] HUD tidak menutupi karakter/serangan penting.

### 12.5 Palette / consistency

- [ ] Warna berasal dari master palette atau subset biome yang disetujui.
- [ ] Tidak ada warna hampir sama yang tidak sengaja menggandakan swatch.
- [ ] Rarity border sesuai token rarity.
- [ ] Focal color monster/boss tidak tertukar dengan UI utama.

---

## 13. AI generation workflow dan batas teknis

### 13.1 Cara memakai AI dengan aman untuk produksi pixel art

AI image generator dapat membantu menghasilkan konsep, siluet, komposisi, dan variasi visual. Namun, generator gambar tidak selalu menjaga ukuran pixel persis, jumlah frame, pivot identik, transparansi alpha bersih, atau palette yang benar-benar terkunci. Karena itu, setiap hasil AI harus dianggap **draft visual**, lalu diperiksa dan dirapikan di Aseprite sebelum masuk game.

Pipeline yang disarankan:

1. Generate satu asset atau satu kelompok kecil dengan prompt yang spesifik.
2. Periksa siluet, arah kamera, dan konsistensi desain.
3. Crop menjadi frame terpisah; jangan resize dengan bilinear/bicubic.
4. Scale/correct ke resolusi target menggunakan nearest-neighbor.
5. Kurangi warna ke master palette dan rapikan cluster pixel.
6. Bersihkan alpha, stray pixels, outline, dan pivot.
7. Uji animasi dengan playback pada FPS target.
8. Export PNG + simpan source editable.

**Penting:** jangan meminta generator membuat seluruh game asset sekaligus. Buat per entity/per biome agar desain dan warna mudah dikontrol.

### 13.2 Prompt template umum

```text
Pixel art game asset, native canvas [WIDTH]x[HEIGHT] pixels,
[ENTITY DESCRIPTION], 16-bit SNES-era pixel art, top-down 3/4 view,
orthographic camera, [PALETTE / HEX COLORS], crisp hard pixel edges,
1-pixel outline, three-tone shading, deliberate pixel clusters,
no anti-aliasing, no blur, no gradients, no texture noise,
transparent background, [FRAME COUNT] equally sized animation frames
in a perfectly aligned horizontal sprite strip, [ACTION] animation,
consistent bottom-center anchor, consistent scale and proportions,
no text, no watermark, no extra objects, game-ready sprite reference.
```

Untuk tileset, ganti bagian sprite strip dengan: `a clean 32x32 tile atlas, each tile aligned exactly to a regular grid, seamless edges where appropriate, no printed grid lines`.

### 13.3 Negative prompt umum

```text
anti-aliasing, blurry pixels, smooth gradients, vector art, 3D render,
photorealism, painterly texture, subpixel details, inconsistent frame size,
uneven spacing, cropped limbs, changing character proportions,
misaligned pivot, text, labels, watermark, background scenery,
extra characters, duplicate objects, checkerboard transparency pattern
```

Checkerboard transparency pattern tidak boleh tercetak sebagai bagian gambar; background harus benar-benar transparan saat diekspor.

---

## 14. Lima prompt AI siap salin

### 14.1 Player base sprite — empat arah idle + walk

```text
Create an original 16-bit SNES-era pixel art character sprite sheet for a
mobile fantasy action RPG named IRON FIGHT. Native frame canvas exactly
32x48 pixels. A young original adventurer with a slightly oversized readable
head, simple short brown hair, a plain travel tunic, visible belt, simple
trousers and boots. Top-down 3/4 orthographic view, designed to read clearly
at mobile size. Use only these character colors where applicable:
skin #F5D5B0 #D4A574 #A67C52, brown hair #6B4A2E #4A2F1A,
cloth #E8D4A2 #5C4030 #3A2A1A, outline #1A0F05.
Make a clean sprite-sheet reference with separate, equally sized frames:
4 idle frames facing down, 4 idle frames facing up, 4 idle frames facing left,
4 idle frames facing right, then 8 walk frames for each of those four
directions. Keep the feet on the exact same bottom-center anchor in every
frame. Use a 1-pixel outline, three-tone shading, deliberate pixel clusters,
crisp hard edges, no anti-aliasing, no blur, no gradients, no painterly
texture, no text, no watermark, transparent background. Keep all poses
consistent in body proportions and scale. This is an original game asset,
not a copy of an existing character.
```

**Catatan produksi:** prompt ini meminta banyak frame sekaligus; generator mungkin mengubah urutan atau ukuran. Untuk hasil paling stabil, generate satu arah dan satu action per gambar, lalu susun strip di Aseprite.

### 14.2 Slime — Rank F

```text
Create an original cute-but-dangerous slime monster sprite sheet for IRON
FIGHT, a 16-bit SNES-inspired mobile fantasy ARPG. Each frame canvas exactly
32x32 pixels, top-down 3/4 orthographic view. The monster is a small rounded
green gelatin blob with two simple dark eyes, a strong readable silhouette,
a tiny darker underside shadow and bright pixel highlights that suggest
jelly without using semi-transparent blur. Use only the Wind palette:
light #B0F0B0, mid #7DD87D, shadow #3A8C3A, with outline #1A0F05.
Create 8 equally sized horizontal frames showing a smooth bounce loop:
compressed anticipation, rising, peak, falling, soft landing, squash,
rebound and settle. Keep the center and ground contact consistent.
1-pixel outline, three-tone shading, crisp hard pixel edges, no anti-aliasing,
no blur, no smooth gradient, no painterly texture, no text, no watermark,
transparent background. Original monster design; no scenery or extra objects.
```

### 14.3 Goblin — Rank E

```text
Create an original goblin enemy sprite sheet for IRON FIGHT, a 16-bit
SNES-inspired fantasy action RPG. Each frame canvas exactly 32x48 pixels,
top-down 3/4 orthographic view. Small green humanoid goblin with pointed ears,
a compact hunched posture, simple leather scraps and a short crude dagger.
Make the ears, head shape and weapon readable at native size. Use a restricted
palette: Wind greens #B0F0B0 #7DD87D #3A8C3A, leather browns
#D4A574 #A67C52 #6B4A2E, outline #1A0F05. Create 16 equally sized frames
in a horizontal sprite strip: 8 walk-cycle frames followed by 8 attack
frames with clear anticipation, forward strike and recovery. Keep the
bottom-center foot anchor fixed across every frame. Use a 1-pixel outline,
three-tone shading, crisp pixel clusters, hard edges, no anti-aliasing,
no blur, no gradients, no gore, no text, no watermark, transparent background.
Original creature design, no environment.
```

### 14.4 Gal Farion — boss concept sprite

```text
Create an original fantasy sword-champion boss concept sprite for IRON FIGHT.
Canvas exactly 192x192 pixels, top-down 3/4 orthographic view, 16-bit SNES
pixel art. A powerful golden-armored knight with a large clearly readable
silver-gold greatsword and a deep red cape. The pose is confident and
front-facing toward the player, with a strong silhouette, broad shoulders,
compact readable armor plates and a visible bottom-center ground anchor.
Use the Holy palette #FFFFFF #FFE9B0 #C9A94A, cape red #8B2E2E,
metal shadow #5C4030 and deep outline #1A0F05. Show three separate visual
phase variations as clearly separated concept panels or layers:
Phase 1 normal golden knight; Phase 2 the same knight with a restrained blue
aura around armor and sword; Phase 3 the same knight with a red aura and
bright eyes. Keep the character design identical between phases; only the
aura and eye glow change. One-pixel outline, three-tone shading, deliberate
pixel clusters, crisp hard edges, no anti-aliasing, no blur, no gradients,
no photorealism, no text, no watermark, transparent background.
This must be an original boss design and must not resemble any existing
anime, game, manga or copyrighted character.
```

### 14.5 Grassland / Ars tileset

```text
Create a 2D top-down 3/4 fantasy grassland tileset atlas for IRON FIGHT,
16-bit SNES-era pixel art. The atlas uses a strict 32x32 pixel cell grid.
Every tile must align exactly to its cell with no overlaps and no printed
grid lines. Include 40 distinct tiles: 5 basic grass variations, 3 grass
with tiny flowers, 5 dirt-path pieces, 3 stone-path pieces, 5 trees
(small, medium, large, autumn, dead), 3 rocks, 4 water tiles
(shallow, deep, edge, waterfall), 5 house parts (wall, roof, door,
window, sign), 3 fence pieces, 2 bridge pieces and 2 decorations
(flower pot and signpost). Ground tiles must be seamless on matching edges;
clearly separate objects from ground tiles. Use a limited palette drawn from
Wind greens #B0F0B0 #7DD87D #3A8C3A, Earth browns #D4A574 #A67C52
#6B4A2E, Water blues #7DD8F0 #3DA5D9 #1F5F8B, and outline #1A0F05.
Crisp hard pixel edges, 1-pixel outlines, three-tone shading, deliberate
pixel clusters, no anti-aliasing, no blur, no gradients, no 3D, no text,
no labels, no watermark. Output a clean, evenly aligned game tileset atlas
on transparent background. Do not add scenery outside the requested tiles.
```

---

## 15. Production manifest dan daftar output

### 15.1 Batch produksi yang direkomendasikan

**Batch A — Style lock**
- Master palette swatches.
- Player base down idle/walk.
- Slime, Goblin, Red Leaf Tiger concept.
- Ars mini tileset.
- Satu UI panel sample.

**Batch B — Character set**
- Semua arah player + path swaps.
- 7 NPC penting.
- 6 citizen variants.

**Batch C — Bestiary**
- Monster Rank F sampai S, satu entity per task.
- Boss phase concept dan action sheets.

**Batch D — Environment**
- Semua biome tilesets dan transition tiles.

**Batch E — VFX, items, UI**
- VFX library.
- 75+ item icon sesuai daftar (catatan jumlah kategori lihat 15.2).
- Main menu/HUD/inventory/skill/crafting/settings/dialogue mockups.

### 15.2 Jumlah item dari daftar saat ini

| Kategori | Jumlah yang disebut | Jumlah item terdaftar |
|---|---:|---:|
| Weapon | 12 | 12 |
| Armor | 10 | 8 |
| Helm | 6 | 6 |
| Boots | 6 | 4 |
| Accessory | 8 | 8 |
| Consumable | 10 | 10 |
| Material | 18 | 18 |
| Quest item | 5 | 5 |
| **Total** | **75** | **71** |

Terdapat 4 slot item yang belum memiliki nama: 2 armor dan 2 boots. Kandidat sudah ditulis di bagian item, tetapi belum dihitung sebagai asset final.

### 15.3 Daftar mockup UI yang diminta

1. `mockup_main_menu_1920x1080.png`
2. `mockup_hud_landscape.png`
3. `mockup_inventory.png`
4. `mockup_skill_tree.png`
5. `mockup_crafting.png`
6. `mockup_settings.png`
7. `mockup_npc_dialogue.png`

### 15.4 Daftar concept art awal

1. Player base sprite — 4 arah idle + walk.
2. Slime — 8-frame bounce.
3. Goblin — 16-frame walk + attack.
4. Red Leaf Tiger — 24-frame concept/action reference.
5. Gal Farion — 3 phase concept.
6. Ars grassland tileset — 40 tile.
7. Main menu mockup.
8. HUD mockup.
9. Inventory mockup.

Daftar ini menjadi target batch gambar setelah style lock disetujui.

---

## 16. Keputusan yang perlu dikunci sebelum produksi massal

1. **Jumlah item armor dan boots:** brief menyebut 10 armor/6 boots, tetapi baru mencantumkan 8 armor/4 boots. Dua item tambahan per kategori masih kandidat.
2. **NPC arah animasi:** NPC penting disebut idle 4 frame; perlu diputuskan apakah 4 arah dibuat sejak awal atau hanya arah yang diperlukan pada dialog.
3. **Monster arah:** tentukan apakah monster perlu 4 arah penuh atau 4 arah hanya untuk monster yang dapat mengejar pemain dari segala sisi.
4. **Tileset city/dungeon/desert/demon/fortress:** pembagian subkategori dalam dokumen adalah rekomendasi agar target tile count dapat diproduksi dan di-audit.
5. **Boss animation:** ukuran boss dan fase visual telah ditentukan, tetapi jumlah frame action boss belum ditetapkan.
6. **UI font licensing:** pastikan font yang dipakai memiliki lisensi yang cocok untuk distribusi komersial/non-komersial proyek.

---

## 17. Final acceptance standard

Asset dapat dianggap siap masuk game setelah:

- Dimensi, frame count, palette, dan anchor lolos checklist.
- Sprite terlihat benar pada 100% zoom dan pada ukuran tampil sebenarnya.
- Animasi tidak menggeser kaki/pivot secara tidak sengaja.
- Sprite tidak memiliki background palsu atau alpha fringe.
- Tiles dapat tersambung dan collision footprint terdokumentasi.
- UI diuji dalam landscape pada perangkat kecil dan besar.
- File PNG dan file sumber editable disimpan bersama.
- Nama file sesuai convention dan tercatat di manifest.

**Prinsip akhir:** IRON FIGHT harus terlihat seperti satu game yang utuh. Detail tiap asset boleh bervariasi, tetapi kamera, outline, skala pixel, 3-tone shading, anchor, palette, dan hirarki keterbacaan harus tetap konsisten.
