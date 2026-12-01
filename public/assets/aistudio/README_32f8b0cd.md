# IRON FIGHT: Major Overhaul (Master Prompt & Roadmap)

> **Halo Gemini (AI Studio), ini adalah instruksi pembaruan (Roadmap) untuk proyek IRON FIGHT. Tolong implementasikan fitur-fitur di bawah ini SATU PER SATU, dan jangan merusak mekanik game yang sudah ada (seperti sistem combat dan LAN Co-op). Jika instruksi diberikan, fokus hanya pada bagian yang diminta terlebih dahulu.**

Versi dasar: **1.0.11**. Target versi hasil: **1.1.0**.

---

## 0. Aturan Kerja (WAJIB DIBACA SEBELUM CODING)

1. **Kerjakan satu fase per respons.** Setelah satu fase selesai, berhenti, tampilkan ringkasan perubahan, lalu tunggu perintah "lanjut" dari pengguna.
2. **Jangan mengubah mekanik yang sudah ada** (combat, damage, skill dasar, LAN Co-op, save lama) kecuali fase yang diminta memang menyentuhnya. Jika harus menyentuh, jelaskan dulu apa yang berubah.
3. **Jaga kompatibilitas save.** Save versi 1.0.11 harus tetap bisa dibuka. Tambahkan migrasi data bila ada field baru.
4. **Semua desain orisinal.** Jangan meniru karakter, logo, atau siluet dari game atau karya lain, termasuk karakter yang terlihat familiar di referensi visual. Ambil mood dan gaya, bukan desain persis.
5. **Gaya pixel art.** Gunakan nearest-neighbor, tanpa anti-aliasing, tanpa blur. Outline tegas dan shading bertingkat.
6. **HUD tanpa emoji dan tanpa teks polos sebagai tombol.** Setiap tombol harus berupa sprite atau gambar custom.
7. **Jangan menambah dependensi berbayar atau iklan.**
8. **Jika ada instruksi yang ambigu, pilih interpretasi paling sederhana, tulis asumsinya, lalu lanjutkan.**

---

## 1. Referensi Visual

Gunakan deskripsi berikut sebagai acuan gaya. Setiap gambar mewakili aspek tertentu.

### R1: Sprite Goblin/Orc Berotot (sprite sheet)
- Latar sheet abu-ungu gelap, sprite berdiri di tengah kotak.
- Tubuh hijau cerah dengan otot dada dan perut yang jelas, telinga runcing lebar.
- Pelindung bahu hitam dengan duri kecil, tali kuning dan magenta.
- Membawa gada kayu bergerigi cokelat-merah di tangan kanan, dengan shading tajam dan bayangan di bawah kaki.
- Ada 7 pose: menghadap depan, samping kiri dan kanan (memegang gada), belakang, dan pose serang.
- **Ambil untuk:** Goblin dan Orc di game. Proporsi tubuh lebih besar dari sprite sekarang, dengan otot dan aksesori.

### R2: Map Top-Down Tekstur Detail (tanah, rumput, air, pohon)
- Rumput hijau bergradasi lewat cluster pixel, dengan bunga kecil putih dan kuning.
- Tanah berdebu cokelat di jalur, dengan tepi bertekstur.
- Pohon bulat hijau rindang dengan batang cokelat dan bayangan kecil di bawahnya.
- Bebatuan abu-cokelat berkelompok.
- Air biru dengan pola ombak putih di tepi, membentuk garis pantai yang rapi.
- Dermaga kayu di sisi kanan bawah.
- Slime biru dan hijau sebagai monster di area terbuka.
- **Ambil untuk:** Tileset Ars, Hutan, dan Pantai.

### R3: HUD RPG Mobile (kota dengan bingkai melingkar)
- Potret karakter di pojok kiri atas dalam bingkai bulat emas-cokelat, dengan level kecil di bawahnya (contoh: 27).
- Bar HP merah, MP biru, dan ST kuning dalam bingkai logam gelap.
- Tombol pause berbentuk lingkaran logam dengan ikon.
- Joystick melingkar logam dengan titik tengah biru, di kiri bawah.
- Tombol serangan besar berbentuk lingkaran emas dengan ikon pedang.
- Skill berbentuk badge melingkar dengan ikon dan warna berbeda.
- Tombol chat berbentuk lingkaran bronze.
- Slot potion dengan angka jumlah (contoh: 23, 55, 1).
- Minimap kecil di pojok kanan atas, dalam bingkai.
- **Ambil untuk:** Seluruh HUD dan tombol. Bingkai logam atau kayu, bukan kotak datar.

### R4: Ilustrasi Epic Boss (artbook)
- Ksatria berzirah emas dengan wajah helm berbentuk paruh, mata merah menyala.
- Jubah merah panjang di belakang, pedang besar merah-putih di tangan kiri.
- Latar api oranye-kuning dan siluet gunung hitam.
- Gaya komik tebal: outline hitam tegas, shading bertingkat, warna hangat.
- **Ambil untuk:** Ilustrasi boss, cutscene, dan scan cerita. Resolusi tinggi, tetap bergaya artbook.
- **Catatan:** Buat desain orisinal dengan nama internal "Ksatria Tengkorak Emas". Jangan meniru karakter yang sudah ada.

### R5: Slime Pixel Art
- Slime hijau mint dengan outline hitam, bentuk kubah, dua mata kecil berbentuk lengkung.
- Shading tiga tingkat: highlight putih-mint, mid hijau, shadow hijau tua.
- Latar hijau pucat polos.
- **Ambil untuk:** Gaya monster Rank F. Gunakan pola yang sama untuk monster lain: outline hitam, tiga tone, highlight kecil.

### R6: Sprite Hero (sprite sheet 4 arah, 4 frame)
- Rambut biru pendek, jubah biru panjang, pelindung bulat emas di tangan.
- Pedang di pinggang, sepatu cokelat, sabuk emas.
- Sprite lengkap 4 arah: depan, belakang, kiri, kanan, dengan frame jalan.
- **Ambil untuk:** Karakter Ped dan preset. Jadikan desain orisinal: ganti warna rambut, jubah, dan pelindung agar tidak menyerupai karakter yang sudah ada.

---

## 2. Roadmap Bertahap

Setiap fase berdiri sendiri. Kerjakan berurutan dan jangan lompat fase.

### FASE 1: Fondasi (Kamera, Input, Pengaturan)

**Tujuan:** Dasar yang dipakai semua fase berikutnya.

**Langkah:**
1. Terapkan **Dynamic Camera** yang mengikuti pemain dengan lerp halus, dengan batas tepi map agar kamera tidak keluar dari area. Hindari gerakan kaku.
2. Buat **HUD yang bisa digeser (draggable)**. Setiap tombol menyimpan posisinya di penyimpanan lokal dan ada tombol "Reset Posisi" di menu Pengaturan.
3. Tambahkan dukungan input eksternal:
   - Mouse: klik kiri untuk serangan, klik kanan untuk dodge, klik tanah untuk jalan.
   - Keyboard: WASD atau panah untuk gerak, Spasi untuk serangan, Shift untuk dodge, angka 1-4 untuk skill, E untuk interaksi, Esc untuk pause.
   - Controller/Emulator: stik kiri untuk gerak, tombol A untuk serangan, B untuk dodge, bumper untuk skill.
4. Buat menu **Pengaturan Efek** dengan tiga pilihan: **High**, **Medium**, **Low**. Pilihan ini mengatur jumlah partikel, animasi latar, dan efek layar.

**Kriteria selesai:**
- Kamera mengikuti pemain tanpa jitter.
- HUD bisa digeser dan posisinya tersimpan setelah app ditutup.
- Ketiga jenis input bisa dipakai bersamaan tanpa konflik.
- Pengaturan efek mengubah tampilan secara langsung.

---

### FASE 2: Overhaul Map dan Bangunan Interior

**Tujuan:** Map terlihat hidup dan kota bisa dimasuki.

**Langkah:**
1. Ganti map polos dengan tileset bergaya R2: tanah berdebu, rumput bergradasi, pohon rindang, bebatuan, dan air.
2. Buat **air dengan animasi ombak** di tepi pantai, dengan frame 4-6 dan loop halus.
3. Buat **6 kota** dengan arsitektur unik. Setiap kota memiliki:
   - **1 Gerbang besar** sebagai pintu masuk antar area.
   - Area interior: pasar, rumah, dan bangunan utama.
   - Di luar gerbang: hamparan tanah luas berisi monster, pedagang, dan hutan kecil.
4. Buat **bangunan yang bisa dimasuki** dengan transisi interior: fade hitam 0,3 detik, lalu masuk ke ruang interior. Pintu keluar selalu di pintu masuk.
5. Tambahkan dua bioma baru:
   - **Hutan:** penuh Serigala, Goblin, dan Orc.
   - **Pantai:** dengan dermaga kayu dan monster air ringan.

**Kriteria selesai:**
- Ke-6 kota bisa diakses lewat gerbang.
- Setiap bangunan utama bisa dimasuki dan keluar tanpa glitch.
- Bioma Hutan dan Pantai bisa dijelajahi dengan monster yang sesuai.

---

### FASE 3: Upgrade Sprite Monster dan NPC

**Tujuan:** Monster dan NPC terlihat lebih hidup dan proporsional.

**Langkah:**
1. Tingkatkan resolusi sprite monster. Badan harus proporsional dan memiliki detail: contohnya Goblin berotot membawa gada kayu bergerigi dengan shading tajam dan bayangan di bawah kaki, seperti R1.
2. Tambahkan animasi untuk setiap monster: idle, jalan, serang (dengan anticipation), dan hit.
3. Upgrade sprite NPC dengan pola yang sama.
4. Gunakan gaya outline hitam tegas dan tiga tone shading, seperti R5.

**Kriteria selesai:**
- Semua monster Rank F sampai S memiliki sprite baru dengan proporsi konsisten.
- Animasi serangan terbaca jelas sebelum damage.

---

### FASE 4: Efek Serangan dan Skill

**Tujuan:** Setiap serangan terasa berbobot.

**Langkah:**
1. Tambahkan efek partikel detail untuk setiap serangan dan skill:
   - Api: percikan oranye, asap gelap, dan bara.
   - Air: percikan biru dan tetesan.
   - Angin: garis hijau tipis dan pusaran.
   - Tanah: debu cokelat dan pecahan batu.
   - Petir: kilatan kuning dan cabang listrik.
2. Efek dibuat dengan partikel, bukan blur. Jumlah partikel mengikuti Pengaturan Efek dari Fase 1.
3. Efek serangan dasar berupa percikan dan arc tebasan. Efek skill lebih besar dan lebih lama.

**Kriteria selesai:**
- Setiap serangan dan skill memiliki efek partikel yang berbeda.
- Mode Low tetap berjalan di HP kelas menengah tanpa drop FPS berat.

---

### FASE 5: HUD dan UI Bergaya RPG Mobile

**Tujuan:** Tampilan sesuai referensi R3, tanpa emoji dan tanpa teks polos sebagai tombol.

**Langkah:**
1. Ganti semua tombol dengan sprite custom berbentuk bulat dengan bingkai logam atau kayu.
2. Buat HUD utama:
   - Potret karakter di pojok kiri atas dalam bingkai bulat, dengan level di bawahnya.
   - Bar HP, MP, dan ST dengan warna sesuai referensi.
   - Minimap di pojok kanan atas dalam bingkai.
3. Buat badge skill berbentuk melingkar dengan ikon dan tier.
4. Buat tombol pause, chat, dan potion dalam bingkai logam.
5. Semua ikon harus berupa gambar custom, bukan emoji atau teks.

**Kriteria selesai:**
- Tidak ada emoji atau teks polos sebagai tombol di seluruh game.
- HUD tidak menutupi area pertarungan utama.

---

### FASE 6: Sistem Waktu (Day/Night Cycle)

**Tujuan:** Dunia terasa hidup dan berubah sepanjang hari.

**Langkah:**
1. Terapkan siklus: **Pagi -> Siang -> Sore -> Malam -> Tengah Malam -> Pagi**.
2. Satu fase berlangsung **1 jam waktu nyata**. Satu siklus penuh berarti 5 jam. Simpan waktu game di save data.
3. Terapkan **overlay lighting** untuk gelap dan terang: pagi kuning lembut, siang terang, sore oranye, malam biru gelap, tengah malam paling gelap.
4. NPC tertentu hanya muncul di fase waktu tertentu, misalnya pedagang yang tutup di malam hari.

**Kriteria selesai:**
- Transisi antar fase halus, tanpa lompatan warna.
- Waktu tetap berjalan saat game ditutup dan dihitung ulang saat dibuka kembali.

---

### FASE 7: NPC Deren, Ras NPC, dan Role Baru

**Tujuan:** Mengganti teleportasi instan dengan perjalanan, dan memperluas role.

**Langkah:**
1. **Hapus teleportasi instan** sepenuhnya.
2. Tambahkan NPC **Deren** (penunggang kuda). Pemain berbicara dengan Deren untuk diantar ke lokasi terdekat dari ibukota.
3. Animasi perjalanan: pemain naik kuda, layar menampilkan jalur perjalanan, lalu tiba di tujuan. Durasi 5-10 detik.
4. Buat ras NPC: **Manusia, Elf, Iblis, dan Beastman** (binatang campuran). Setiap ras memiliki ciri visual dan dialog yang berbeda.
5. Tambahkan role baru dan buat **draf statistik serta skill** untuk masing-masing:
   - **Assassin:** kecepatan dan serangan kritis tinggi.
   - **Pemanah:** serangan jarak jauh dan kiting.
   - **Bandit:** pencurian dan serangan cepat.
   - **Penjaga Kerajaan:** pertahanan tinggi dan aura pelindung.
6. Tulis draf dalam tabel: nama skill, tier, efek, cooldown, dan MP cost. Tunggu konfirmasi pengguna sebelum menerapkan angka final.

**Kriteria selesai:**
- Teleportasi instan sudah tidak ada.
- Deren bisa mengantar pemain ke kota terdekat.
- Empat role baru bisa dipilih dan memiliki skill dasar.

---

### FASE 8: Character Creation

**Tujuan:** Pemain membuat karakter sendiri di awal.

**Langkah:**
1. Layar awal dengan pilihan **Gender**.
2. Pilihan karakter **Pre-made** (beberapa sprite yang sudah jadi).
3. Pilihan karakter **Ped** (polos) yang bisa dikustomisasi:
   - Warna kulit (minimal 6 pilihan).
   - Gaya dan warna rambut.
   - Pakaian dan aksesori.
4. Preview karakter berputar di layar.
5. Nama karakter dan konfirmasi.

**Kriteria selesai:**
- Karakter baru tersimpan ke slot save.
- Kustomisasi terlihat langsung di sprite dan di HUD potret.

---

### FASE 9: Sistem Jual-Beli

**Tujuan:** Ekonomi dasar di kota.

**Langkah:**
1. Buat UI Toko di setiap kota dengan tab **Beli** dan **Jual**.
2. Beli: daftar item dengan harga dan stok, pilih jumlah, konfirmasi.
3. Jual: daftar item di tas, harga jual sesuai aturan (50% dari harga beli kecuali item quest).
4. Gold tampil di pojok atas dan berubah langsung.

**Kriteria selesai:**
- Transaksi tidak bisa membuat gold negatif.
- Item quest tidak bisa dijual.

---

### FASE 10: Dialog Bercabang, Misi, dan Cutscene

**Tujuan:** Cerita dan misi yang interaktif.

**Langkah:**
1. Dialog NPC bercabang dengan pilihan respons. Pilihan tersimpan dan memengaruhi misi berikutnya.
2. Tambahkan **Cutscene/Scan narasi** di awal setiap Chapter. Gunakan ilustrasi gaya R4 dengan teks narasi di bawah dan tombol Lanjut berbentuk bingkai logam.
3. Setiap Chapter memiliki misi utama dan misi sampingan.

**Kriteria selesai:**
- Pilihan dialog memengaruhi minimal satu hasil misi.
- Cutscene bisa dilewati dengan tombol skip.

---

### FASE 11: Easter Egg dan Endless Dungeon

**Tujuan:** Konten tersembunyi di hutan.

**Langkah:**
1. Tambahkan NPC **Pendekar Tengkorak** di hutan, di sebelah Goa atau Reruntuhan.
2. Buat **Endless Dungeon** dengan aturan:
   - Lantai terus bertambah tanpa batas.
   - Kesulitan naik setiap lantai: HP dan damage monster bertambah.
   - Loot bertambah setiap lantai: peluang item langka naik.
   - Simpan lantai tertinggi yang dicapai.
3. Bisa keluar kapan saja, dan progres lantai tersimpan.

**Kriteria selesai:**
- Dungeon bisa dimainkan tanpa batas lantai.
- Kesulitan dan loot bertambah sesuai aturan.

---

### FASE 12: Credits, About, dan Komunitas

**Tujuan:** Halaman informasi dan kontak di menu utama.

**Langkah:**
1. Tambahkan tombol **Credits/About** di menu utama.
2. Isi halaman dengan nama versi, pembuat, dan ucapan terima kasih.
3. Sertakan placeholder berikut yang bisa diganti pengguna:
   - `[LINK_SALURAN_KOMUNITAS]`: link saluran komunitas game.
   - `[NOMOR_WA_DONASI]`: nomor WhatsApp/Telp untuk donasi dan saran.
4. Tombol link membuka browser eksternal. Nomor WA membuka WhatsApp bila terpasang.

**Kriteria selesai:**
- Kedua placeholder bisa diganti dari satu file konfigurasi.

---

### FASE 13: QA Akhir dan Regresi

**Tujuan:** Memastikan tidak ada yang rusak.

**Langkah:**
1. Uji regresi combat: damage, skill dasar, dan status effect tetap seperti versi 1.0.11.
2. Uji LAN Co-op: host, join, dan sinkronisasi posisi.
3. Uji save lama dari versi 1.0.11: harus bisa dibuka.
4. Uji di layar kecil dan besar, dalam mode landscape.
5. Tulis daftar bug yang ditemukan beserta status perbaikannya.

**Kriteria selesai:**
- Semua uji regresi lulus.
- Versi 1.1.0 siap dirilis.

---

## 3. Format Laporan Setiap Fase

Setelah setiap fase, tampilkan laporan dengan format berikut:

```text
FASE [nomor]: [nama]
Status: selesai / sebagian / tertunda
File yang diubah: [daftar]
Asumsi yang dibuat: [daftar]
Hal yang perlu diputuskan pengguna: [daftar]
Ketik "lanjut" untuk fase berikutnya.
```

---

## 4. Catatan untuk Pengguna (bukan untuk AI Studio)

- Placeholder `[LINK_SALURAN_KOMUNITAS]` dan `[NOMOR_WA_DONASI]` harus diganti sebelum rilis.
- Draf statistik role di Fase 7 belum final dan perlu persetujuan.
- Referensi R6 dan R4 mirip dengan karakter dari karya lain. Pastikan desain final tetap orisinal sebelum rilis.
- Jika Fase 6 terasa terlalu lama (1 jam per fase), ubah rasionya di satu konstanta konfigurasi tanpa mengubah kode lain.
