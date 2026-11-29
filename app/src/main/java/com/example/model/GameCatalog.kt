package com.example.model

object GameCatalog {

    // =====================================================
    // 1. ITEM LIBRARY (75 ITEMS MATCHING ART BIBLE SEC 10)
    // =====================================================
    val items: List<GameItem> = listOf(
        // --- WEAPONS (12) ---
        GameItem("wooden_sword", "Wooden Sword", "Pedang Kayu", ItemCategory.WEAPON, Rarity.COMMON,
            "Simple oak training blade.", "Pedang latihan kayu ek sederhana.", 25, atkBonus = 6),
        GameItem("iron_sword", "Iron Sword", "Pedang Besi", ItemCategory.WEAPON, Rarity.UNCOMMON,
            "Forged iron blade for adventurers.", "Pedang besi tempa untuk petualang.", 110, atkBonus = 14),
        GameItem("steel_sword", "Steel Sword", "Pedang Baja", ItemCategory.WEAPON, Rarity.RARE,
            "Balanced steel edge with sharp bevel.", "Bilah baja seimbang yang tajam.", 280, atkBonus = 24, spdBonus = 2),
        GameItem("flame_sword", "Flame Sword", "Pedang Api", ItemCategory.WEAPON, Rarity.EPIC,
            "Embers dance along this crimson blade.", "Bara api menari di sepanjang bilahnya.", 680, atkBonus = 38, magBonus = 10, element = ElementType.FIRE),
        GameItem("wooden_staff", "Wooden Staff", "Tongkat Kayu", ItemCategory.WEAPON, Rarity.COMMON,
            "Carved apprentice branch.", "Tongkat ranting ukiran pemula.", 25, atkBonus = 2, magBonus = 8),
        GameItem("apprentice_staff", "Apprentice Staff", "Tongkat Magang", ItemCategory.WEAPON, Rarity.UNCOMMON,
            "Crowned with a faint mana shard.", "Dimahkotai pecahan mana redup.", 120, atkBonus = 4, magBonus = 16, mpBonus = 15),
        GameItem("magic_staff", "Magic Staff", "Tongkat Sihir", ItemCategory.WEAPON, Rarity.RARE,
            "Resonates with Sharia arcane ley lines.", "Beresonansi dengan sihir kota Sharia.", 300, atkBonus = 6, magBonus = 28, mpBonus = 30, element = ElementType.WATER),
        GameItem("fire_staff", "Fire Staff", "Tongkat Api", ItemCategory.WEAPON, Rarity.LEGENDARY,
            "Channels blazing inferno orbs.", "Menyalurkan bola api neraka.", 820, atkBonus = 10, magBonus = 45, mpBonus = 45, element = ElementType.FIRE),
        GameItem("wooden_bow", "Wooden Bow", "Busur Kayu", ItemCategory.WEAPON, Rarity.COMMON,
            "Light bow for forest hunting.", "Busur ringan untuk berburu di hutan.", 40, atkBonus = 7, spdBonus = 3),
        GameItem("hunters_bow", "Hunter's Bow", "Busur Pemburu", ItemCategory.WEAPON, Rarity.RARE,
            "Recurve bow strung with tough sinew.", "Busur lentur bertali urat kuat.", 260, atkBonus = 22, spdBonus = 6, element = ElementType.WIND),
        GameItem("dagger", "Dagger", "Belati", ItemCategory.WEAPON, Rarity.UNCOMMON,
            "Quick close-range steel dirk.", "Belati baja cepat jarak dekat.", 95, atkBonus = 12, spdBonus = 5),
        GameItem("enchanted_dagger", "Enchanted Dagger", "Belati Sihir", ItemCategory.WEAPON, Rarity.EPIC,
            "Infused with dark lightning strikes.", "Dialiri kilat gelap mematikan.", 590, atkBonus = 30, magBonus = 14, spdBonus = 8, element = ElementType.LIGHTNING),

        // --- ARMOR (10) ---
        GameItem("leather_vest", "Leather Vest", "Rompi Kulit", ItemCategory.ARMOR, Rarity.COMMON,
            "Tanned hide vest for light travel.", "Rompi kulit samak untuk perjalanan.", 30, defBonus = 4, hpBonus = 15),
        GameItem("iron_armor", "Iron Armor", "Zirah Besi", ItemCategory.ARMOR, Rarity.UNCOMMON,
            "Sturdy iron chestplate.", "Pelindung dada besi yang kokoh.", 140, defBonus = 12, hpBonus = 35),
        GameItem("mage_robe", "Mage Robe", "Jubah Penyihir", ItemCategory.ARMOR, Rarity.UNCOMMON,
            "Woven cloth stitched with runes.", "Kain tenun bersulam rune sihir.", 135, defBonus = 6, magBonus = 10, mpBonus = 25),
        GameItem("enchanted_robe", "Enchanted Robe", "Jubah Terpesona", ItemCategory.ARMOR, Rarity.EPIC,
            "Arcane vestments from Sharia library.", "Jubah sihir agung perpustakaan Sharia.", 520, defBonus = 14, magBonus = 24, mpBonus = 50),
        GameItem("chain_mail", "Chain Mail", "Zirah Rantai", ItemCategory.ARMOR, Rarity.RARE,
            "Interlinked steel rings resist slashes.", "Cincin baja saling kait tahan tebasan.", 290, defBonus = 20, hpBonus = 50),
        GameItem("plate_armor", "Plate Armor", "Zirah Pelat", ItemCategory.ARMOR, Rarity.LEGENDARY,
            "Royal golden-trimmed fortress plate.", "Zirah pelat kerajaan berbingkai emas.", 880, defBonus = 34, hpBonus = 110),
        GameItem("leather_pants", "Leather Pants", "Celana Kulit", ItemCategory.ARMOR, Rarity.COMMON,
            "Durable reinforced leather legwear.", "Celana kulit tahan banting.", 35, defBonus = 3, spdBonus = 2),
        GameItem("iron_greaves", "Iron Greaves", "Pelindung Kaki Besi", ItemCategory.ARMOR, Rarity.RARE,
            "Heavy shin guards for frontline knights.", "Pelindung tulang kering baja ksatria.", 240, defBonus = 16, hpBonus = 30),
        GameItem("traveler_cloak", "Traveler Cloak", "Jubah Pengelana", ItemCategory.ARMOR, Rarity.UNCOMMON,
            "Weathered cloak shielding wind and dust.", "Jubah penahan angin gurun.", 120, defBonus = 8, spdBonus = 4, hpBonus = 20),
        GameItem("reinforced_tunic", "Reinforced Tunic", "Tunik Diperkuat", ItemCategory.ARMOR, Rarity.RARE,
            "Guild standard padded combat tunic.", "Tunik tempur standar Guild Sharia.", 260, defBonus = 15, atkBonus = 4, hpBonus = 45),

        // --- HELMS (6) ---
        GameItem("leather_cap", "Leather Cap", "Topi Kulit", ItemCategory.HELM, Rarity.COMMON,
            "Simple stitched explorer cap.", "Topi kulit penjelajah sederhana.", 20, defBonus = 2, hpBonus = 10),
        GameItem("iron_helm", "Iron Helm", "Helm Besi", ItemCategory.HELM, Rarity.UNCOMMON,
            "Open-faced soldier helmet.", "Helm prajurit besi terbuka.", 110, defBonus = 8, hpBonus = 25),
        GameItem("mage_hat", "Mage Hat", "Topi Penyihir", ItemCategory.HELM, Rarity.RARE,
            "Pointed hat amplifying focus.", "Topi runcing penambah fokus mana.", 220, defBonus = 5, magBonus = 12, mpBonus = 25),
        GameItem("ranger_hood", "Ranger Hood", "Kerudung Penjaga", ItemCategory.HELM, Rarity.RARE,
            "Forest-dyed hood aiding agility.", "Kerudung hijau penambah kelincahan.", 210, defBonus = 7, spdBonus = 5, atkBonus = 4),
        GameItem("crown", "Royal Crown", "Mahkota Kerajaan", ItemCategory.HELM, Rarity.LEGENDARY,
            "Blessed gold circlet of the realm.", "Mahkota emas pemberkatan kerajaan.", 900, defBonus = 18, atkBonus = 12, magBonus = 18, hpBonus = 60),
        GameItem("mask", "Shadow Mask", "Topeng Bayangan", ItemCategory.HELM, Rarity.EPIC,
            "Obsidian mask worn by demon hunters.", "Topeng obsidian pemburu iblis.", 480, defBonus = 12, atkBonus = 14, spdBonus = 6),

        // --- BOOTS (6) ---
        GameItem("leather_boots", "Leather Boots", "Sepatu Kulit", ItemCategory.BOOTS, Rarity.COMMON,
            "Sturdy walking boots.", "Sepatu jalan kulit yang kokoh.", 25, defBonus = 2, spdBonus = 2),
        GameItem("traveler_boots", "Traveler Boots", "Sepatu Pengembara", ItemCategory.BOOTS, Rarity.UNCOMMON,
            "Cushioned soles for long roads.", "Sol empuk untuk perjalanan jauh.", 95, defBonus = 4, spdBonus = 6),
        GameItem("iron_boots", "Iron Boots", "Sepatu Besi", ItemCategory.BOOTS, Rarity.RARE,
            "Plated sabatons built for sieges.", "Sepatu tempur pelat baja.", 230, defBonus = 12, hpBonus = 30),
        GameItem("boots_of_speed", "Boots of Speed", "Sepatu Kilat", ItemCategory.BOOTS, Rarity.EPIC,
            "Wind-blessed boots increasing dash speed.", "Sepatu berkat angin penambah gerak.", 540, defBonus = 8, spdBonus = 14),
        GameItem("mage_sandals", "Mage Sandals", "Sandal Penyihir", ItemCategory.BOOTS, Rarity.UNCOMMON,
            "Light footwear inscribed with mana sigils.", "Sandal ringan bersigil mana.", 115, defBonus = 3, magBonus = 6, mpBonus = 20),
        GameItem("ranger_boots", "Ranger Boots", "Sepatu Penjaga", ItemCategory.BOOTS, Rarity.RARE,
            "Silent boots crafted from tiger pelt.", "Sepatu senyap dari kulit macan.", 275, defBonus = 7, spdBonus = 10, atkBonus = 4),

        // --- ACCESSORIES (8) ---
        GameItem("ring_of_str", "Ring of STR", "Cincin Kekuatan", ItemCategory.ACCESSORY, Rarity.UNCOMMON,
            "Raises physical attack power.", "Meningkatkan serangan fisik.", 180, atkBonus = 10),
        GameItem("ring_of_agi", "Ring of AGI", "Cincin Kelincahan", ItemCategory.ACCESSORY, Rarity.UNCOMMON,
            "Boosts movement and strike speed.", "Meningkatkan kecepatan gerak.", 180, spdBonus = 8, atkBonus = 4),
        GameItem("ring_of_int", "Ring of INT", "Cincin Kecerdasan", ItemCategory.ACCESSORY, Rarity.UNCOMMON,
            "Enhances arcane spell power.", "Memperkuat daya sihir.", 180, magBonus = 12, mpBonus = 15),
        GameItem("amulet_of_health", "Amulet of Health", "Jimat Kesehatan", ItemCategory.ACCESSORY, Rarity.RARE,
            "Infused with vital forest energy.", "Diisi energi kehidupan hutan.", 310, hpBonus = 85, defBonus = 4),
        GameItem("amulet_of_mana", "Amulet of Mana", "Jimat Mana", ItemCategory.ACCESSORY, Rarity.RARE,
            "Deep sapphire gem overflowing with MP.", "Permata safir penuh energi MP.", 310, mpBonus = 65, magBonus = 8),
        GameItem("ring_of_protection", "Ring of Protection", "Cincin Pelindung", ItemCategory.ACCESSORY, Rarity.RARE,
            "Creates a faint ward around the wearer.", "Membentuk perisai pelindung.", 290, defBonus = 14),
        GameItem("amulet_of_speed", "Amulet of Speed", "Jimat Kecepatan", ItemCategory.ACCESSORY, Rarity.EPIC,
            "Wind crystal accelerating reflexes.", "Kristal angin pemercepat refleks.", 500, spdBonus = 14, atkBonus = 6),
        GameItem("lucky_charm", "Lucky Charm", "Jimat Keberuntungan", ItemCategory.ACCESSORY, Rarity.LEGENDARY,
            "Golden four-leaf relic favoring crits.", "Relik emas penambah peluang kritis.", 750, atkBonus = 10, magBonus = 10, spdBonus = 8, hpBonus = 40),

        // --- CONSUMABLES (10) ---
        GameItem("health_potion", "Health Potion", "Ramuan Darah", ItemCategory.CONSUMABLE, Rarity.COMMON,
            "Restores 80 HP immediately.", "Memulihkan 80 HP seketika.", 25, healHp = 80),
        GameItem("mana_potion", "Mana Potion", "Ramuan Mana", ItemCategory.CONSUMABLE, Rarity.COMMON,
            "Restores 50 MP immediately.", "Memulihkan 50 MP seketika.", 30, restoreMp = 50),
        GameItem("stamina_potion", "Stamina Potion", "Ramuan Stamina", ItemCategory.CONSUMABLE, Rarity.COMMON,
            "Restores 60 Stamina immediately.", "Memulihkan 60 Stamina seketika.", 20, restoreSta = 60),
        GameItem("antidote", "Antidote", "Penawar Racun", ItemCategory.CONSUMABLE, Rarity.UNCOMMON,
            "Cures poison and restores 30 HP.", "Menawarkan racun dan pulih 30 HP.", 35, healHp = 30),
        GameItem("elixir", "Elixir", "Eliksir Agung", ItemCategory.CONSUMABLE, Rarity.EPIC,
            "Fully restores 250 HP, 150 MP, and 100 STA.", "Memulihkan 250 HP, 150 MP, 100 STA.", 180, healHp = 250, restoreMp = 150, restoreSta = 100),
        GameItem("grilled_meat", "Grilled Meat", "Daging Panggang", ItemCategory.CONSUMABLE, Rarity.COMMON,
            "Savory boar roast restoring 110 HP.", "Daging babi panggang pulihkan 110 HP.", 40, healHp = 110),
        GameItem("fish_soup", "Fish Soup", "Sup Ikan", ItemCategory.CONSUMABLE, Rarity.UNCOMMON,
            "Warm Ars soup restoring 90 HP & 40 MP.", "Sup hangat Ars pulihkan 90 HP & 40 MP.", 55, healHp = 90, restoreMp = 40),
        GameItem("bread", "Bread", "Roti Gandum", ItemCategory.CONSUMABLE, Rarity.COMMON,
            "Fresh village loaf restoring 45 HP.", "Roti desa segar pulihkan 45 HP.", 15, healHp = 45),
        GameItem("magic_scroll", "Magic Scroll", "Gulungan Sihir", ItemCategory.CONSUMABLE, Rarity.RARE,
            "Restores 100 MP with arcane surge.", "Memulihkan 100 MP secara instan.", 95, restoreMp = 100),
        GameItem("teleport_scroll", "Teleport Scroll", "Gulungan Teleport", ItemCategory.CONSUMABLE, Rarity.RARE,
            "Warps hero back to Ars Village.", "Membawa pahlawan kembali ke Desa Ars.", 80),

        // --- MATERIALS (18) ---
        GameItem("iron_ore", "Iron Ore", "Bijih Besi", ItemCategory.MATERIAL, Rarity.COMMON,
            "Raw metallic ore mined near Ratakia.", "Bijih besi mentah dari gua Ratakia.", 15),
        GameItem("steel_ingot", "Steel Ingot", "Batangan Baja", ItemCategory.MATERIAL, Rarity.UNCOMMON,
            "Refined high-grade forging metal.", "Logam baja murni hasil tempaan.", 45),
        GameItem("wood_log", "Wood Log", "Kayu Gelondong", ItemCategory.MATERIAL, Rarity.COMMON,
            "Sturdy Ars timber for crafting.", "Kayu kokoh dari hutan Ars.", 10),
        GameItem("leather", "Leather", "Kulit", ItemCategory.MATERIAL, Rarity.COMMON,
            "Treated hide for armor and boots.", "Kulit olahan untuk zirah dan sepatu.", 18),
        GameItem("herb", "Herb", "Tanaman Obat", ItemCategory.MATERIAL, Rarity.COMMON,
            "Fragrant green healing leaf.", "Daun penyembuh hijau segar.", 12),
        GameItem("magic_herb", "Magic Herb", "Herba Sihir", ItemCategory.MATERIAL, Rarity.UNCOMMON,
            "Luminescent herb rich in mana.", "Herba bercahaya kaya energi mana.", 35),
        GameItem("poison_sac", "Poison Sac", "Kantung Racun", ItemCategory.MATERIAL, Rarity.UNCOMMON,
            "Venom gland dropped by spiders.", "Kelenjar racun laba-laba gua.", 40),
        GameItem("slime_gel", "Slime Gel", "Gel Slime", ItemCategory.MATERIAL, Rarity.COMMON,
            "Bouncy emerald gel used in alchemy.", "Gel hijau kenyal bahan alkimia.", 10),
        GameItem("bat_wing", "Bat Wing", "Sayap Kelelawar", ItemCategory.MATERIAL, Rarity.COMMON,
            "Leathery cave bat membrane.", "Sayap tipis kelelawar raksasa.", 14),
        GameItem("fang", "Fang", "Taring Tajam", ItemCategory.MATERIAL, Rarity.COMMON,
            "Sharp beast canine tooth.", "Taring tajam binatang buas.", 16),
        GameItem("goblin_ear", "Goblin Ear", "Telinga Goblin", ItemCategory.MATERIAL, Rarity.COMMON,
            "Proof of defeating goblin raiders.", "Bukti mengalahkan perampok goblin.", 15),
        GameItem("boar_meat", "Boar Meat", "Daging Babi Hutan", ItemCategory.MATERIAL, Rarity.COMMON,
            "Fresh cut ready for the campfire.", "Daging segar siap dimasak.", 20),
        GameItem("boar_tusk", "Boar Tusk", "Gading Babi Hutan", ItemCategory.MATERIAL, Rarity.UNCOMMON,
            "Curved ivory tusk.", "Gading melengkung keras.", 32),
        GameItem("tiger_pelt", "Tiger Pelt", "Kulit Macan Daun", ItemCategory.MATERIAL, Rarity.RARE,
            "Crimson striped fur with leaf crest.", "Bulu loreng merah bermotif daun.", 75),
        GameItem("magic_stone", "Magic Stone", "Batu Sihir", ItemCategory.MATERIAL, Rarity.RARE,
            "Condensed crystalline mana core.", "Inti kristal mana terkondensasi.", 90),
        GameItem("dino_scale", "Dino Scale", "Sisik Dinosaurus", ItemCategory.MATERIAL, Rarity.EPIC,
            "Thick crimson plate from Rapan beasts.", "Sisik tebal dari Karentosaurus.", 150),
        GameItem("dragon_scale", "Dragon Scale", "Sisik Naga", ItemCategory.MATERIAL, Rarity.LEGENDARY,
            "Virtually indestructible wyrm scale.", "Sisik naga nyaris tak terhancurkan.", 320),
        GameItem("iron_core", "Iron Core", "Inti Besi", ItemCategory.MATERIAL, Rarity.EPIC,
            "Glowing construct heart from Iron Golems.", "Inti bercahaya milik Iron Golem.", 210),

        // --- QUEST ITEMS (5) ---
        GameItem("quest_letter", "Guild Dispatch Letter", "Surat Tugas Guild", ItemCategory.QUEST, Rarity.UNCOMMON,
            "Sealed parchment from Sharia Guild Master.", "Surat bersegel dari Master Guild Sharia.", 0),
        GameItem("ancient_key", "Ancient Key", "Kunci Kuno", ItemCategory.QUEST, Rarity.RARE,
            "Unlocks the deeper seals of Ratakia.", "Membuka segel terdalam Ratakia.", 0),
        GameItem("holy_water", "Holy Water", "Air Suci", ItemCategory.QUEST, Rarity.RARE,
            "Purified water blessed by the Sharia temple.", "Air suci berkah kuil Sharia.", 0),
        GameItem("demon_fragment", "Demon Fragment", "Pecahan Iblis", ItemCategory.QUEST, Rarity.EPIC,
            "Dark shard pulsing from Rikarisu.", "Serpihan gelap berdenyut dari Rikarisu.", 0),
        GameItem("sword_god_fragment", "Sword God Fragment", "Pecahan Dewa Pedang", ItemCategory.QUEST, Rarity.LEGENDARY,
            "Radiant crest left by Gal Farion.", "Lambang cahaya warisan Gal Farion.", 0)
    )

    val itemMap: Map<String, GameItem> = items.associateBy { it.id }

    fun getItem(id: String): GameItem? = itemMap[id]

    // =====================================================
    // 2. SKILL TREE (6 x 4 = 24 SKILLS, ART BIBLE SEC 9.5)
    // =====================================================
    val skills: List<SkillNode> = listOf(
        // Row 0: Sword / Physical Branch (col 0..5)
        SkillNode("sw_slash", 0, 0, "Heavy Slash", "Tebasan Berat",
            "Wide 1.6x physical cleave ahead.", "Tebasan lebar 1.6x daya serang.",
            SkillTier.BEGINNER, ElementType.PHYSICAL, 8, 2.5f, 1.6f),
        SkillNode("sw_whirl", 1, 0, "Whirlwind Edge", "Putaran Pedang",
            "360° spinning slash hitting nearby foes.", "Putaran 360° mengenai semua musuh dekat.",
            SkillTier.INTERMEDIATE, ElementType.WIND, 14, 4.5f, 2.0f, prereqIds = listOf("sw_slash")),
        SkillNode("sw_flame_arc", 2, 0, "Flame Crescent", "Sabit Api",
            "Launches a blazing fire wave forward.", "Melepas gelombang api ke depan.",
            SkillTier.ADVANCED, ElementType.FIRE, 20, 5.5f, 2.5f, prereqIds = listOf("sw_whirl")),
        SkillNode("sw_earth_shatter", 3, 0, "Earth Shatter", "Hantaman Bumi",
            "Slams ground summoning Earth Spikes.", "Menghantam tanah memanggil Duri Bumi.",
            SkillTier.MASTER, ElementType.EARTH, 26, 7.0f, 3.1f, prereqIds = listOf("sw_flame_arc")),
        SkillNode("sw_thunder_rush", 4, 0, "Lightning Thrust", "Tusukan Petir",
            "High-speed electric lunge piercing lines.", "Serbuan kilat berkecepatan tinggi.",
            SkillTier.SAINT, ElementType.LIGHTNING, 32, 8.0f, 3.8f, prereqIds = listOf("sw_earth_shatter")),
        SkillNode("sw_sword_god", 5, 0, "Sword God Finale", "Akhir Dewa Pedang",
            "Holy golden nova dealing massive 5x damage.", "Ledakan suci emas berdaya 5x lipat.",
            SkillTier.GOD, ElementType.HOLY, 48, 12.0f, 5.2f, prereqIds = listOf("sw_thunder_rush")),

        // Row 1: Magic / Elemental Branch
        SkillNode("mg_fireball", 0, 1, "Fireball", "Bola Api",
            "Hurls an explosive Fireball projectile.", "Menembakkan Bola Api meledak.",
            SkillTier.BEGINNER, ElementType.FIRE, 10, 2.0f, 1.7f),
        SkillNode("mg_aqua_burst", 1, 1, "Water Surge", "Semburan Air",
            "Cooling splash damaging and knocking back.", "Semburan air deras mendorong musuh.",
            SkillTier.INTERMEDIATE, ElementType.WATER, 15, 4.0f, 2.1f, prereqIds = listOf("mg_fireball")),
        SkillNode("mg_gale_blade", 2, 1, "Wind Cutter", "Pemotong Angin",
            "Piercing emerald wind blades.", "Bilah angin zamrud menembus musuh.",
            SkillTier.ADVANCED, ElementType.WIND, 18, 4.5f, 2.5f, prereqIds = listOf("mg_aqua_burst")),
        SkillNode("mg_lightning", 3, 1, "Thunder Bolt", "Sambaran Petir",
            "Calls down a crackling lightning bolt.", "Menyambar musuh dengan petir dahsyat.",
            SkillTier.MASTER, ElementType.LIGHTNING, 28, 6.5f, 3.3f, prereqIds = listOf("mg_gale_blade")),
        SkillNode("mg_void_nova", 4, 1, "Dark Singularity", "Singularitas Gelap",
            "Summons dark violet arcane crush.", "Memanggil tekanan sihir gelap ungu.",
            SkillTier.SAINT, ElementType.DARK, 35, 8.5f, 4.0f, prereqIds = listOf("mg_lightning")),
        SkillNode("mg_starfall", 5, 1, "Celestial Judgment", "Penghakiman Langit",
            "Ultimate Holy beam obliterating bosses.", "Sinar suci pamungkas penghancur bos.",
            SkillTier.GOD, ElementType.HOLY, 50, 13.0f, 5.6f, prereqIds = listOf("mg_void_nova")),

        // Row 2: Support / Recovery Branch
        SkillNode("sp_heal", 0, 2, "Minor Heal", "Penyembuh Ringan",
            "Restores 75 HP with green aura.", "Memulihkan 75 HP dengan aura hijau.",
            SkillTier.BEGINNER, ElementType.WIND, 12, 5.0f, 0f, healAmount = 75),
        SkillNode("sp_valor", 1, 2, "Valor Aura", "Aura Keberanian",
            "Boosts ATK & MAG by 30% for 12s.", "Naikkan ATK & MAG 30% selama 12 dtk.",
            SkillTier.INTERMEDIATE, ElementType.HOLY, 16, 12.0f, 0f, buffDurationSec = 12f, prereqIds = listOf("sp_heal")),
        SkillNode("sp_stone_skin", 2, 2, "Earth Barrier", "Perisai Bumi",
            "Creates stone ward & heals 120 HP.", "Perisai batu sekaligus pulih 120 HP.",
            SkillTier.ADVANCED, ElementType.EARTH, 22, 9.0f, 0f, healAmount = 120, buffDurationSec = 10f, prereqIds = listOf("sp_valor")),
        SkillNode("sp_sanctuary", 3, 2, "Holy Sanctuary", "Suaka Suci",
            "Large burst heal +220 HP & damages foes.", "Pulih +220 HP dan serang musuh sekitar.",
            SkillTier.MASTER, ElementType.HOLY, 30, 10.0f, 2.2f, healAmount = 220, prereqIds = listOf("sp_stone_skin")),
        SkillNode("sp_mana_spring", 4, 2, "Arcane Fountain", "Mata Air Mana",
            "Restores 160 HP and bursts lightning.", "Pulih 160 HP & ledakan petir pelindung.",
            SkillTier.SAINT, ElementType.WATER, 20, 11.0f, 2.6f, healAmount = 160, prereqIds = listOf("sp_sanctuary")),
        SkillNode("sp_revival", 5, 2, "Divine Blessing", "Berkat Ilahi",
            "Full +400 HP recovery & golden radiance.", "Pulih +400 HP dan pancaran cahaya suci.",
            SkillTier.GOD, ElementType.HOLY, 45, 16.0f, 3.5f, healAmount = 400, buffDurationSec = 15f, prereqIds = listOf("sp_mana_spring")),

        // Row 3: Mastery Passives
        SkillNode("ps_vitality", 0, 3, "Iron Vitality", "Vitalitas Besi",
            "Passive: +50 Max HP permanently.", "Pasif: +50 Max HP permanen.",
            SkillTier.BEGINNER, ElementType.EARTH, 0, 0f, 0f, isPassive = true),
        SkillNode("ps_wisdom", 1, 3, "Sharia Wisdom", "Kebijaksanaan Sharia",
            "Passive: +35 Max MP permanently.", "Pasif: +35 Max MP permanen.",
            SkillTier.INTERMEDIATE, ElementType.WATER, 0, 0f, 0f, prereqIds = listOf("ps_vitality"), isPassive = true),
        SkillNode("ps_swiftness", 2, 3, "Wind Stride", "Langkah Angin",
            "Passive: +12 Speed & faster dodge.", "Pasif: +12 Kecepatan & hindaran cepat.",
            SkillTier.ADVANCED, ElementType.WIND, 0, 0f, 0f, prereqIds = listOf("ps_wisdom"), isPassive = true),
        SkillNode("ps_crit", 3, 3, "Keen Focus", "Fokus Tajam",
            "Passive: +15% Critical Hit Chance.", "Pasif: +15% Peluang Serangan Kritis.",
            SkillTier.MASTER, ElementType.LIGHTNING, 0, 0f, 0f, prereqIds = listOf("ps_swiftness"), isPassive = true),
        SkillNode("ps_steel_body", 4, 3, "Golem Plating", "Lapisan Golem",
            "Passive: +18 Defense & +80 Max HP.", "Pasif: +18 Pertahanan & +80 Max HP.",
            SkillTier.SAINT, ElementType.EARTH, 0, 0f, 0f, prereqIds = listOf("ps_crit"), isPassive = true),
        SkillNode("ps_ascension", 5, 3, "Legend Ascension", "Kebangkitan Legenda",
            "Passive: +25 ATK, +25 MAG, +100 HP.", "Pasif: +25 ATK, +25 MAG, +100 HP.",
            SkillTier.GOD, ElementType.HOLY, 0, 0f, 0f, prereqIds = listOf("ps_steel_body"), isPassive = true)
    )

    val skillMap: Map<String, SkillNode> = skills.associateBy { it.id }

    // =====================================================
    // 3. CRAFTING RECIPES
    // =====================================================
    val recipes: List<CraftingRecipe> = listOf(
        CraftingRecipe("rc_iron_sword", CraftingStation.BLACKSMITH, "iron_sword", 1, 40,
            listOf(RecipeIngredient("iron_ore", 3), RecipeIngredient("wood_log", 1))),
        CraftingRecipe("rc_steel_sword", CraftingStation.BLACKSMITH, "steel_sword", 1, 90,
            listOf(RecipeIngredient("steel_ingot", 3), RecipeIngredient("iron_ore", 2))),
        CraftingRecipe("rc_flame_sword", CraftingStation.BLACKSMITH, "flame_sword", 1, 200,
            listOf(RecipeIngredient("steel_ingot", 3), RecipeIngredient("magic_stone", 2), RecipeIngredient("dragon_scale", 1))),
        CraftingRecipe("rc_iron_armor", CraftingStation.BLACKSMITH, "iron_armor", 1, 60,
            listOf(RecipeIngredient("iron_ore", 4), RecipeIngredient("leather", 2))),
        CraftingRecipe("rc_plate_armor", CraftingStation.BLACKSMITH, "plate_armor", 1, 280,
            listOf(RecipeIngredient("steel_ingot", 4), RecipeIngredient("iron_core", 2), RecipeIngredient("dino_scale", 2))),
        CraftingRecipe("rc_steel_ingot", CraftingStation.BLACKSMITH, "steel_ingot", 1, 15,
            listOf(RecipeIngredient("iron_ore", 2))),
        CraftingRecipe("rc_ranger_boots", CraftingStation.BLACKSMITH, "ranger_boots", 1, 80,
            listOf(RecipeIngredient("leather", 2), RecipeIngredient("tiger_pelt", 2))),

        CraftingRecipe("rc_hp_pot", CraftingStation.ALCHEMIST, "health_potion", 2, 10,
            listOf(RecipeIngredient("herb", 2), RecipeIngredient("slime_gel", 1))),
        CraftingRecipe("rc_mp_pot", CraftingStation.ALCHEMIST, "mana_potion", 2, 12,
            listOf(RecipeIngredient("magic_herb", 2), RecipeIngredient("slime_gel", 1))),
        CraftingRecipe("rc_elixir", CraftingStation.ALCHEMIST, "elixir", 1, 75,
            listOf(RecipeIngredient("magic_herb", 3), RecipeIngredient("magic_stone", 1), RecipeIngredient("bat_wing", 2))),
        CraftingRecipe("rc_magic_staff", CraftingStation.ALCHEMIST, "magic_staff", 1, 110,
            listOf(RecipeIngredient("wood_log", 2), RecipeIngredient("magic_stone", 2))),
        CraftingRecipe("rc_fire_staff", CraftingStation.ALCHEMIST, "fire_staff", 1, 260,
            listOf(RecipeIngredient("magic_stone", 3), RecipeIngredient("dragon_scale", 2))),

        CraftingRecipe("rc_grilled_meat", CraftingStation.COOK, "grilled_meat", 2, 8,
            listOf(RecipeIngredient("boar_meat", 2))),
        CraftingRecipe("rc_fish_soup", CraftingStation.COOK, "fish_soup", 2, 12,
            listOf(RecipeIngredient("herb", 1), RecipeIngredient("slime_gel", 1), RecipeIngredient("boar_meat", 1))),
        CraftingRecipe("rc_bread", CraftingStation.COOK, "bread", 2, 5,
            listOf(RecipeIngredient("herb", 1)))
    )

    // =====================================================
    // 4. MONSTER BESTIARY (14 MONSTERS + 2 BOSSES)
    // =====================================================
    val monsters: List<MonsterSpec> = listOf(
        MonsterSpec("slime", "Green Slime", "Slime Hijau", MonsterRank.F, 32, 32, 42, 6, 48f, 170f, 34f, 18, 12,
            listOf("slime_gel", "herb"), ElementType.WIND,
            loreEn = "Gelatinous blob roaming the outskirts of Ars.",
            loreId = "Gumpalan gel kenyal di pinggiran Desa Ars."),
        MonsterSpec("giant_bat", "Giant Bat", "Kelelawar Raksasa", MonsterRank.F, 32, 32, 48, 8, 72f, 190f, 36f, 22, 15,
            listOf("bat_wing", "herb"), ElementType.DARK,
            loreEn = "Nocturnal flyer lurking inside caves and ruins.",
            loreId = "Pemburu malam bersayap ungu di dalam gua."),
        MonsterSpec("assault_dog", "Assault Dog", "Anjing Penyerang", MonsterRank.F, 32, 32, 58, 10, 88f, 210f, 38f, 26, 18,
            listOf("fang", "leather"), ElementType.EARTH,
            loreEn = "Swift desert hound with razor fangs.",
            loreId = "Anjing gurun cepat bertaring tajam."),
        MonsterSpec("goblin", "Goblin Raider", "Perampok Goblin", MonsterRank.E, 32, 48, 85, 13, 66f, 210f, 42f, 38, 25,
            listOf("goblin_ear", "iron_ore", "bread"), ElementType.WIND,
            loreEn = "Small cunning humanoid wielding a crude dagger.",
            loreId = "Goblin licik bersenjata belati kasar."),
        MonsterSpec("wild_boar", "Wild Boar", "Babi Hutan", MonsterRank.E, 48, 32, 105, 15, 76f, 200f, 44f, 44, 28,
            listOf("boar_meat", "boar_tusk"), ElementType.EARTH,
            loreEn = "Aggressive beast that charges through tall grass.",
            loreId = "Babi hutan agresif yang menerjang rumput."),
        MonsterSpec("terminate_boar", "Terminate Boar", "Babi Raksasa", MonsterRank.D, 64, 48, 175, 22, 74f, 220f, 52f, 75, 48,
            listOf("boar_tusk", "boar_meat", "leather"), ElementType.EARTH,
            loreEn = "Horned colossal boar covered in natural armor.",
            loreId = "Babi raksasa bertanduk dengan zirah alami."),
        MonsterSpec("orc_warrior", "Orc Warrior", "Prajurit Orc", MonsterRank.D, 48, 64, 210, 26, 60f, 220f, 54f, 92, 60,
            listOf("iron_ore", "steel_ingot", "health_potion"), ElementType.EARTH,
            loreEn = "Muscular axe-wielding brute from demon borderlands.",
            loreId = "Orc kekar pembawa kapak dari perbatasan iblis."),
        MonsterSpec("poison_spider", "Poison Spider", "Laba-Laba Racun", MonsterRank.C, 48, 48, 240, 29, 75f, 230f, 50f, 115, 72,
            listOf("poison_sac", "fang", "antidote"), ElementType.DARK,
            loreEn = "Venomous arachnid weaving traps in Ratakia.",
            loreId = "Laba-laba beracun penghuni lorong Ratakia."),
        MonsterSpec("red_leaf_tiger", "Red Leaf Tiger", "Macan Daun Merah", MonsterRank.C, 64, 48, 290, 34, 96f, 250f, 56f, 145, 90,
            listOf("tiger_pelt", "fang", "magic_herb"), ElementType.FIRE,
            loreEn = "Crimson predator marked with emerald leaf crests.",
            loreId = "Pemangsa merah cepat berpola daun hijau."),
        MonsterSpec("dark_mage", "Dark Mage", "Penyihir Gelap", MonsterRank.B, 48, 64, 340, 38, 56f, 270f, 175f, 180, 115,
            listOf("magic_stone", "mana_potion", "magic_herb"), ElementType.DARK,
            loreEn = "Hooded caster firing dark arcane bolts from afar.",
            loreId = "Penyihir berjubah gelap penembak sihir jarak jauh."),
        MonsterSpec("karentosaurus", "Karentosaurus", "Karentosaurus", MonsterRank.B, 96, 64, 460, 44, 72f, 250f, 68f, 235, 150,
            listOf("dino_scale", "fang", "boar_meat"), ElementType.FIRE,
            loreEn = "Massive crimson reptile dominating Rapan sands.",
            loreId = "Reptil raksasa penguasa gurun Rapan."),
        MonsterSpec("iron_golem", "Iron Golem", "Golem Besi", MonsterRank.A, 64, 96, 650, 52, 48f, 240f, 66f, 340, 220,
            listOf("iron_core", "steel_ingot", "iron_ore"), ElementType.EARTH,
            loreEn = "Ancient automaton powered by a glowing core.",
            loreId = "Konstruk batu-besi kuno bertenaga inti sihir."),
        MonsterSpec("red_dragon", "Red Dragon", "Naga Merah", MonsterRank.A, 128, 96, 820, 62, 74f, 280f, 165f, 460, 310,
            listOf("dragon_scale", "magic_stone", "elixir"), ElementType.FIRE,
            loreEn = "Winged drake raining scorching fire breath.",
            loreId = "Naga bersayap lebar penyembur napas api."),
        MonsterSpec("ancient_wyrm", "Ancient Wyrm", "Naga Kuno Emas", MonsterRank.S, 192, 128, 1250, 76, 68f, 300f, 180f, 750, 520,
            listOf("dragon_scale", "magic_stone", "elixir"), ElementType.HOLY,
            loreEn = "S-Rank golden dragon etched with ancient runes.",
            loreId = "Naga emas peringkat S bertatahkan rune kuno."),

        // --- BOSSES (2) ---
        MonsterSpec("gal_farion", "Gal Farion", "Gal Farion", MonsterRank.BOSS, 192, 192, 1650, 58, 68f, 340f, 84f, 1200, 900,
            listOf("sword_god_fragment", "flame_sword", "elixir"), ElementType.HOLY, isBoss = true,
            loreEn = "Golden Sword Champion guarding the depths of Ratakia.",
            loreId = "Ksatria Pedang Emas penjaga kedalaman Ratakia."),
        MonsterSpec("laplace_fragment", "Laplace Fragment", "Pecahan Laplace", MonsterRank.BOSS, 256, 256, 2600, 78, 64f, 380f, 170f, 2500, 1800,
            listOf("demon_fragment", "crown", "plate_armor"), ElementType.DARK, isBoss = true,
            loreEn = "Four-armed dark entity ascending atop Roa Fortress.",
            loreId = "Entitas gelap empat lengan di puncak Benteng Roa.")
    )

    val monsterMap: Map<String, MonsterSpec> = monsters.associateBy { it.id }

    // =====================================================
    // 5. QUESTS
    // =====================================================
    val quests: List<QuestData> = listOf(
        QuestData("q_ars_slimes", "Clear the Outskirts", "Bersihkan Pinggiran Ars",
            "Defeat 4 Green Slimes threatening Ars Village crops.",
            "Kalahkan 4 Slime Hijau yang mengganggu ladang Desa Ars.",
            "slime", 4, 120, 90, "iron_sword"),
        QuestData("q_sharia_goblins", "Road to Sharia", "Jalur Menuju Sharia",
            "Defeat 4 Goblin Raiders patrolling the wild roads.",
            "Kalahkan 4 Perampok Goblin di jalan liar.",
            "goblin", 4, 220, 180, "ring_of_str"),
        QuestData("q_ratakia_boss", "Trial of the Sword Champion", "Ujian Juara Pedang",
            "Defeat Gal Farion in Ratakia Dungeon.",
            "Kalahkan Bos Gal Farion di Dungeon Ratakia.",
            "gal_farion", 1, 900, 1000, "sword_god_fragment"),
        QuestData("q_rapan_beasts", "Desert Predators", "Pemangsa Gurun",
            "Defeat 3 Red Leaf Tigers in Rapan Desert.",
            "Kalahkan 3 Macan Daun Merah di Gurun Rapan.",
            "red_leaf_tiger", 3, 450, 400, "amulet_of_health"),
        QuestData("q_roa_finale", "Shatter the Fragment", "Hancurkan Pecahan Gelap",
            "Defeat Laplace Fragment at Roa Fortress.",
            "Kalahkan Bos Akhir Laplace Fragment di Benteng Roa.",
            "laplace_fragment", 1, 2000, 2500, "crown")
    )

    val questMap: Map<String, QuestData> = quests.associateBy { it.id }

    // =====================================================
    // 6. IMPORTANT NPCs (7) + CITIZENS
    // =====================================================
    val npcs: List<NpcSpec> = listOf(
        NpcSpec(
            id = "village_girl",
            nameEn = "Elin", nameId = "Elin",
            roleEn = "Village Girl", roleId = "Gadis Desa",
            zoneId = ZoneId.ARS, tileX = 11, tileY = 9,
            dialogueEn = listOf(
                "Welcome to Ars Village, traveler! The meadow has been restless lately.",
                "Green Slimes crept near the eastern river bridge. Could you help clear 4 of them?"
            ),
            dialogueId = listOf(
                "Selamat datang di Desa Ars, petualang! Padang rumput sedang gelisah belakangan ini.",
                "Slime Hijau mendekati jembatan sungai timur. Bisakah kau kalahkan 4 Slime untuk kami?"
            ),
            questId = "q_ars_slimes"
        ),
        NpcSpec(
            id = "blacksmith",
            nameEn = "Bram the Smith", nameId = "Bram Pandai Besi",
            roleEn = "Blacksmith", roleId = "Pandai Besi",
            zoneId = ZoneId.ARS, tileX = 6, tileY = 8,
            dialogueEn = listOf(
                "Need sharper steel? Bring me Iron Ore or Steel Ingots and I'll forge a blade worthy of a champion.",
                "Open the Forge Station or browse my starter gear!"
            ),
            dialogueId = listOf(
                "Butuh bilah lebih tajam? Bawa Bijih Besi atau Batangan Baja untuk kutempa jadi senjata hebat!",
                "Gunakan Stasiun Tempa atau beli perlengkapan awal dariku!"
            ),
            shopItemIds = listOf("wooden_sword", "iron_sword", "steel_sword", "leather_vest", "iron_armor", "iron_helm", "iron_boots"),
            station = CraftingStation.BLACKSMITH
        ),
        NpcSpec(
            id = "cook",
            nameEn = "Chef Torin", nameId = "Koki Torin",
            roleEn = "Village Cook", roleId = "Koki Desa",
            zoneId = ZoneId.ARS, tileX = 15, tileY = 12,
            dialogueEn = listOf(
                "An empty stomach makes a slow sword! Warm soup and grilled boar meat keep adventurers alive.",
                "Take a look at my campfire kitchen or grab fresh rations."
            ),
            dialogueId = listOf(
                "Perut kosong membuat ayunan pedang lambat! Sup hangat dan daging panggang menyelamatkan nyawa.",
                "Coba masak di dapurku atau beli bekal segar!"
            ),
            shopItemIds = listOf("bread", "grilled_meat", "fish_soup", "stamina_potion"),
            station = CraftingStation.COOK
        ),
        NpcSpec(
            id = "guild_master",
            nameEn = "Commander Vance", nameId = "Komandan Vance",
            roleEn = "Guild Master", roleId = "Master Guild",
            zoneId = ZoneId.SHARIA, tileX = 11, tileY = 7,
            dialogueEn = listOf(
                "Sharia Guild salutes your courage. Goblins have been raiding caravans, and Ratakia Dungeon stirs.",
                "Clear the Goblin Raiders, then challenge the Golden Knight Gal Farion deep in Ratakia!"
            ),
            dialogueId = listOf(
                "Guild Sharia menghormati keberanianmu. Goblin menjarah kafilah, dan Dungeon Ratakia mulai bergolak.",
                "Bersihkan Perampok Goblin, lalu tantang Gal Farion di dasar Dungeon Ratakia!"
            ),
            questId = "q_sharia_goblins"
        ),
        NpcSpec(
            id = "alchemist",
            nameEn = "Lyra", nameId = "Lyra",
            roleEn = "Alchemist", roleId = "Ahli Alkimia",
            zoneId = ZoneId.SHARIA, tileX = 5, tileY = 11,
            dialogueEn = listOf(
                "Herbs, slime gel, and magic stones hold remarkable power when distilled properly.",
                "Let's brew potions or enchant arcane staves together!"
            ),
            dialogueId = listOf(
                "Herba, gel slime, dan batu sihir menyimpan kekuatan luar biasa bila diracik dengan tepat.",
                "Ayo racik ramuan atau tempa tongkat sihir bersama!"
            ),
            shopItemIds = listOf("health_potion", "mana_potion", "antidote", "elixir", "apprentice_staff", "magic_staff", "mage_hat"),
            station = CraftingStation.ALCHEMIST
        ),
        NpcSpec(
            id = "merchant",
            nameEn = "Gideon", nameId = "Gideon",
            roleEn = "Master Merchant", roleId = "Saudagar",
            zoneId = ZoneId.SHARIA, tileX = 17, tileY = 11,
            dialogueEn = listOf(
                "Finest wares from Rapan to Sharia! Rings, robes, enchanted daggers, and teleport scrolls—all in stock.",
                "Browse my caravan collection anytime."
            ),
            dialogueId = listOf(
                "Barang terbaik dari Rapan hingga Sharia! Cincin, jubah sihir, belati petir, dan gulungan teleport tersedia.",
                "Lihat koleksi daganganku kapan saja!"
            ),
            shopItemIds = listOf("enchanted_dagger", "enchanted_robe", "chain_mail", "ring_of_str", "ring_of_int", "ring_of_agi", "boots_of_speed", "teleport_scroll")
        ),
        NpcSpec(
            id = "king_noble",
            nameEn = "Lord Aldous", nameId = "Raja Aldous",
            roleEn = "Kingdom Noble", roleId = "Bangsawan Kerajaan",
            zoneId = ZoneId.SHARIA, tileX = 11, tileY = 13,
            dialogueEn = listOf(
                "Darkness gathers beyond Rapan Desert into Rikarisu and Roa Fortress.",
                "Brave adventurer, vanquish Gal Farion in Ratakia and shatter Laplace Fragment atop Roa!"
            ),
            dialogueId = listOf(
                "Kegelapan berkumpul melewati Gurun Rapan menuju Rikarisu dan Benteng Roa.",
                "Pahlawan pemberani, taklukkan Gal Farion di Ratakia dan hancurkan Pecahan Laplace di Benteng Roa!"
            ),
            questId = "q_ratakia_boss"
        ),
        NpcSpec(
            id = "citizen_01",
            nameEn = "Townsman Kai", nameId = "Warga Kai",
            roleEn = "Citizen", roleId = "Warga Kota",
            zoneId = ZoneId.ARS, tileX = 9, tileY = 13,
            dialogueEn = listOf("Have you tried LAN Co-op from the Main Menu? Exploring dungeons with an ally is twice as thrilling!"),
            dialogueId = listOf("Sudah coba LAN Co-op di Menu Utama? Menjelajah dungeon bersama teman jauh lebih seru!"),
            isCitizen = true
        ),
        NpcSpec(
            id = "citizen_02",
            nameEn = "Scholar Mira", nameId = "Pelajar Mira",
            roleEn = "Citizen", roleId = "Warga Kota",
            zoneId = ZoneId.SHARIA, tileX = 14, tileY = 8,
            dialogueEn = listOf("Every skill in your 6x4 Skill Tree unlocks stronger elemental combos. Don't forget to assign them to your 4 HUD slots!"),
            dialogueId = listOf("Setiap skill di Pohon Skill 6x4 membuka kombo elemen lebih kuat. Jangan lupa pasang ke 4 slot HUD!"),
            isCitizen = true
        )
    )

    // =====================================================
    // 7. ZONE MAPS (6 INTERCONNECTED BIOMES, 26 x 18 TILES)
    // =====================================================
    val zones: Map<ZoneId, ZoneMap> by lazy {
        mapOf(
            ZoneId.ARS to buildArsMap(),
            ZoneId.SHARIA to buildShariaMap(),
            ZoneId.RATAKIA to buildRatakiaMap(),
            ZoneId.RAPAN to buildRapanMap(),
            ZoneId.RIKARISU to buildRikarisuMap(),
            ZoneId.ROA to buildRoaMap()
        )
    }

    fun isSolidTile(t: TileType): Boolean = when (t) {
        TileType.TREE, TileType.ROCK, TileType.WATER, TileType.HOUSE_WALL, TileType.HOUSE_ROOF,
        TileType.FENCE, TileType.CITY_BRICK, TileType.MAGIC_PILLAR, TileType.BOOKSHELF,
        TileType.SHOP_COUNTER, TileType.DUNGEON_WALL, TileType.CACTUS, TileType.OASIS,
        TileType.DESERT_TENT, TileType.OBSIDIAN_WALL, TileType.DEMON_ALTAR, TileType.FORTRESS_WALL,
        TileType.CANNON -> true
        else -> false
    }

    private fun buildGrid(w: Int, h: Int, base: TileType): Array<Array<TileType>> =
        Array(h) { Array(w) { base } }

    private fun border(grid: Array<Array<TileType>>, wall: TileType) {
        val h = grid.size
        val w = grid[0].size
        for (x in 0 until w) {
            grid[0][x] = wall
            grid[h - 1][x] = wall
        }
        for (y in 0 until h) {
            grid[y][0] = wall
            grid[y][w - 1] = wall
        }
    }

    private fun buildArsMap(): ZoneMap {
        val w = 26; val h = 18
        val g = buildGrid(w, h, TileType.GRASS)
        border(g, TileType.TREE)

        // Scatter flowers
        listOf(3 to 4, 8 to 3, 14 to 5, 19 to 13, 5 to 14, 16 to 4).forEach { (x, y) ->
            g[y][x] = TileType.GRASS_FLOWER
        }

        // Dirt path crossroad
        for (x in 2..23) g[10][x] = TileType.DIRT_PATH
        for (y in 2..15) g[y][11] = TileType.DIRT_PATH

        // River on east side with wooden bridge at y=10
        for (y in 1 until h - 1) {
            g[y][19] = TileType.WATER
        }
        g[10][19] = TileType.BRIDGE
        g[9][19] = TileType.BRIDGE

        // Blacksmith house (top-left)
        for (x in 4..7) {
            g[5][x] = TileType.HOUSE_ROOF
            g[6][x] = TileType.HOUSE_WALL
        }
        g[6][6] = TileType.HOUSE_DOOR
        g[7][4] = TileType.FENCE; g[7][5] = TileType.FENCE; g[7][7] = TileType.SIGNPOST

        // Cook inn house (bottom-right before river)
        for (x in 13..16) {
            g[13][x] = TileType.HOUSE_ROOF
            g[14][x] = TileType.HOUSE_WALL
        }
        g[14][15] = TileType.HOUSE_DOOR

        // Portals
        g[10][24] = TileType.PORTAL // East to Sharia City
        g[2][11] = TileType.PORTAL  // North shortcut to Ratakia Dungeon

        // Chest in meadow corner
        g[15][22] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.ARS,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(24, 10, ZoneId.SHARIA, 2, 10, "To Sharia City", "Ke Kota Sharia"),
                ZonePortal(11, 2, ZoneId.RATAKIA, 13, 15, "To Ratakia Dungeon", "Ke Dungeon Ratakia")
            ),
            chests = listOf(
                ZoneChest("ars_chest_1", 22, 15, "health_potion", 75)
            ),
            monsterSpawns = listOf(
                Triple("slime", 21, 5),
                Triple("slime", 23, 7),
                Triple("slime", 22, 13),
                Triple("slime", 24, 15),
                Triple("wild_boar", 16, 4)
            )
        )
    }

    private fun buildShariaMap(): ZoneMap {
        val w = 26; val h = 18
        val g = buildGrid(w, h, TileType.CITY_PLAZA)
        border(g, TileType.CITY_BRICK)

        // Stone paths
        for (x in 2..23) g[10][x] = TileType.STONE_PATH
        for (y in 2..15) g[y][11] = TileType.STONE_PATH

        // Magic Library wing (left)
        for (x in 3..7) {
            g[4][x] = TileType.BOOKSHELF
            g[6][x] = TileType.MAGIC_PILLAR
        }
        g[9][4] = TileType.SHOP_COUNTER; g[9][5] = TileType.SHOP_COUNTER

        // Guild Hall center
        g[4][10] = TileType.GUILD_EMBLEM; g[4][12] = TileType.GUILD_EMBLEM
        g[5][9] = TileType.MAGIC_PILLAR; g[5][13] = TileType.MAGIC_PILLAR

        // Merchant market wing (right)
        g[9][16] = TileType.SHOP_COUNTER; g[9][17] = TileType.SHOP_COUNTER; g[9][18] = TileType.SHOP_COUNTER

        // Portals
        g[10][1] = TileType.PORTAL   // Back West to Ars
        g[10][24] = TileType.PORTAL  // East to Rapan Desert
        g[2][11] = TileType.PORTAL   // North to Ratakia Dungeon

        g[15][22] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.SHARIA,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(1, 10, ZoneId.ARS, 23, 10, "To Ars Village", "Ke Desa Ars"),
                ZonePortal(11, 2, ZoneId.RATAKIA, 13, 15, "To Ratakia Dungeon", "Ke Dungeon Ratakia"),
                ZonePortal(24, 10, ZoneId.RAPAN, 2, 10, "To Rapan Desert", "Ke Gurun Rapan")
            ),
            chests = listOf(
                ZoneChest("sharia_chest_1", 22, 15, "mana_potion", 120)
            ),
            monsterSpawns = listOf(
                Triple("goblin", 21, 5),
                Triple("goblin", 22, 13),
                Triple("goblin", 4, 15)
            )
        )
    }

    private fun buildRatakiaMap(): ZoneMap {
        val w = 26; val h = 18
        val g = buildGrid(w, h, TileType.DUNGEON_FLOOR)
        border(g, TileType.DUNGEON_WALL)

        // Pillars & Torches
        listOf(5 to 5, 5 to 12, 20 to 5, 20 to 12, 10 to 8, 16 to 8).forEach { (x, y) ->
            g[y][x] = TileType.MAGIC_PILLAR
        }
        listOf(3 to 3, 22 to 3, 3 to 14, 22 to 14, 11 to 4, 15 to 4).forEach { (x, y) ->
            g[y][x] = TileType.TORCH
        }
        // Spike traps
        listOf(9 to 11, 16 to 11, 13 to 9).forEach { (x, y) ->
            g[y][x] = TileType.SPIKE_TRAP
        }

        g[16][13] = TileType.STAIRS
        g[16][12] = TileType.PORTAL // Back to Sharia
        g[2][13] = TileType.PORTAL  // Forward to Rapan Desert
        g[3][22] = TileType.CHEST_CLOSED
        g[14][4] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.RATAKIA,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(12, 16, ZoneId.SHARIA, 11, 3, "To Sharia City", "Ke Kota Sharia"),
                ZonePortal(13, 2, ZoneId.RAPAN, 2, 10, "To Rapan Desert", "Ke Gurun Rapan")
            ),
            chests = listOf(
                ZoneChest("ratakia_chest_1", 22, 3, "ancient_key", 250),
                ZoneChest("ratakia_chest_2", 4, 14, "elixir", 180)
            ),
            monsterSpawns = listOf(
                Triple("giant_bat", 7, 11),
                Triple("goblin", 18, 12),
                Triple("poison_spider", 7, 6),
                Triple("dark_mage", 19, 7),
                Triple("gal_farion", 13, 5)
            )
        )
    }

    private fun buildRapanMap(): ZoneMap {
        val w = 26; val h = 18
        val g = buildGrid(w, h, TileType.SAND)
        border(g, TileType.DUNE)

        // Oasis pool
        for (y in 4..6) for (x in 18..21) g[y][x] = TileType.OASIS
        // Cacti & Bones
        listOf(5 to 4, 8 to 14, 15 to 3, 22 to 13, 12 to 15).forEach { (x, y) -> g[y][x] = TileType.CACTUS }
        listOf(9 to 7, 14 to 12, 19 to 10).forEach { (x, y) -> g[y][x] = TileType.BONES }
        g[12][5] = TileType.DESERT_TENT; g[12][6] = TileType.DESERT_TENT

        g[10][1] = TileType.PORTAL
        g[10][24] = TileType.PORTAL
        g[3][22] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.RAPAN,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(1, 10, ZoneId.SHARIA, 23, 10, "To Sharia City", "Ke Kota Sharia"),
                ZonePortal(24, 10, ZoneId.RIKARISU, 2, 10, "To Rikarisu Realm", "Ke Wilayah Rikarisu")
            ),
            chests = listOf(
                ZoneChest("rapan_chest_1", 22, 3, "amulet_of_speed", 300)
            ),
            monsterSpawns = listOf(
                Triple("assault_dog", 7, 9),
                Triple("terminate_boar", 11, 5),
                Triple("red_leaf_tiger", 15, 13),
                Triple("red_leaf_tiger", 19, 8),
                Triple("karentosaurus", 20, 14)
            )
        )
    }

    private fun buildRikarisuMap(): ZoneMap {
        val w = 26; val h = 18
        val g = buildGrid(w, h, TileType.DEMON_GROUND)
        border(g, TileType.OBSIDIAN_WALL)

        listOf(6 to 5, 6 to 12, 18 to 5, 18 to 12).forEach { (x, y) -> g[y][x] = TileType.FIRE_CRACK }
        listOf(12 to 4, 13 to 4).forEach { (x, y) -> g[y][x] = TileType.DEMON_ALTAR }
        listOf(9 to 8, 16 to 9, 10 to 14).forEach { (x, y) -> g[y][x] = TileType.BONES }

        g[10][1] = TileType.PORTAL
        g[10][24] = TileType.PORTAL
        g[3][22] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.RIKARISU,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(1, 10, ZoneId.RAPAN, 23, 10, "To Rapan Desert", "Ke Gurun Rapan"),
                ZonePortal(24, 10, ZoneId.ROA, 2, 10, "To Roa Fortress", "Ke Benteng Roa")
            ),
            chests = listOf(
                ZoneChest("rikarisu_chest_1", 22, 3, "demon_fragment", 450)
            ),
            monsterSpawns = listOf(
                Triple("orc_warrior", 7, 7),
                Triple("dark_mage", 11, 13),
                Triple("iron_golem", 15, 6),
                Triple("red_dragon", 20, 11)
            )
        )
    }

    private fun buildRoaMap(): ZoneMap {
        val w = 26; val h = 18
        val g = buildGrid(w, h, TileType.FORTRESS_FLOOR)
        border(g, TileType.FORTRESS_WALL)

        listOf(4 to 4, 4 to 13, 21 to 4, 21 to 13).forEach { (x, y) -> g[y][x] = TileType.BANNER }
        listOf(7 to 3, 18 to 3, 7 to 14, 18 to 14).forEach { (x, y) -> g[y][x] = TileType.CANNON }
        g[10][4] = TileType.IRON_GATE

        g[10][1] = TileType.PORTAL
        g[3][22] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.ROA,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(1, 10, ZoneId.RIKARISU, 23, 10, "To Rikarisu Realm", "Ke Wilayah Rikarisu")
            ),
            chests = listOf(
                ZoneChest("roa_chest_1", 22, 3, "holy_water", 600)
            ),
            monsterSpawns = listOf(
                Triple("iron_golem", 8, 6),
                Triple("ancient_wyrm", 12, 13),
                Triple("laplace_fragment", 18, 9)
            )
        )
    }
}
