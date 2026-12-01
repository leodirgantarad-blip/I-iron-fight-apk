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
        GameItem("teleport_scroll", "Wayfarer Ration", "Bekal Pengelana", ItemCategory.CONSUMABLE, Rarity.RARE,
            "Spiced trail provisions restoring 55 HP and 70 Stamina.", "Bekal perjalanan berbumbu pulihkan 55 HP & 70 Stamina.", 80, healHp = 55, restoreSta = 70),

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

    // Draft starter skills for the 4 new Fase 7 roles (awaiting final balance confirmation)
    val roleStarterSkills: List<SkillNode> = listOf(
        SkillNode("as_shadow_step", 0, 0, "Shadow Lunge", "Tusukan Bayangan",
            "[Draft] High-crit shadow strike dealing 1.9x swift damage.",
            "[Draf] Serangan bayangan cepat dengan 1.9x daya serang & kritis tinggi.",
            SkillTier.BEGINNER, ElementType.DARK, 10, 3.0f, 1.9f),
        SkillNode("ar_pierce_shot", 0, 1, "Piercing Arrow", "Panah Penembus",
            "[Draft] Long-range wind arrow projectile for kiting at 1.75x damage.",
            "[Draf] Tembakan panah angin jarak jauh 1.75x untuk menjaga jarak.",
            SkillTier.BEGINNER, ElementType.WIND, 9, 2.8f, 1.75f),
        SkillNode("bd_pilfer_strike", 0, 2, "Pilfer Strike", "Sabetan Rampok",
            "[Draft] Swift 1.65x slash that steals bonus Gold from struck enemies.",
            "[Draf] Tebasan cepat 1.65x yang mencuri Gold tambahan dari musuh.",
            SkillTier.BEGINNER, ElementType.PHYSICAL, 8, 3.2f, 1.65f),
        SkillNode("rg_aegis_bastion", 0, 3, "Royal Aegis", "Perisai Kerajaan",
            "[Draft] Shield slam (1.2x) + protective aura & +45 HP recovery.",
            "[Draf] Hantaman perisai (1.2x) + aura pelindung & pulih +45 HP.",
            SkillTier.BEGINNER, ElementType.HOLY, 12, 7.0f, 1.2f, healAmount = 45, buffDurationSec = 10f)
    )

    val skillMap: Map<String, SkillNode> = (skills + roleStarterSkills).associateBy { it.id }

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
    // 4. MONSTER BESTIARY (16 MONSTERS + 2 BOSSES)
    // =====================================================
    val monsters: List<MonsterSpec> = listOf(
        MonsterSpec("slime", "Green Slime", "Slime Hijau", MonsterRank.F, 36, 36, 42, 6, 48f, 170f, 34f, 18, 12,
            listOf("slime_gel", "herb"), ElementType.WIND,
            loreEn = "Gelatinous blob roaming the outskirts of Ars.",
            loreId = "Gumpalan gel kenyal di pinggiran Desa Ars."),
        MonsterSpec("water_slime", "Aqua Slime", "Slime Air Biru", MonsterRank.F, 36, 36, 46, 7, 50f, 175f, 34f, 20, 14,
            listOf("slime_gel", "herb"), ElementType.WATER,
            loreEn = "Refreshing azure slime bouncing along Azure Coast shores.",
            loreId = "Slime biru menyegarkan yang melompat di tepi Pantai Biru."),
        MonsterSpec("forest_wolf", "Forest Wolf", "Serigala Hutan", MonsterRank.E, 54, 42, 78, 12, 92f, 225f, 40f, 34, 22,
            listOf("fang", "leather"), ElementType.WIND,
            loreEn = "Swift silver-furred pack hunter prowling Whispering Forest.",
            loreId = "Pemburu lincah berbulu perak yang berpatroli di Hutan Rimba."),
        MonsterSpec("giant_bat", "Giant Bat", "Kelelawar Raksasa", MonsterRank.F, 40, 36, 48, 8, 72f, 190f, 36f, 22, 15,
            listOf("bat_wing", "herb"), ElementType.DARK,
            loreEn = "Nocturnal flyer lurking inside caves and ruins.",
            loreId = "Pemburu malam bersayap ungu di dalam gua."),
        MonsterSpec("assault_dog", "Assault Dog", "Anjing Penyerang", MonsterRank.F, 44, 38, 58, 10, 88f, 210f, 38f, 26, 18,
            listOf("fang", "leather"), ElementType.EARTH,
            loreEn = "Swift desert hound with razor fangs.",
            loreId = "Anjing gurun cepat bertaring tajam."),
        MonsterSpec("goblin", "Goblin Raider", "Perampok Goblin", MonsterRank.E, 48, 54, 85, 13, 66f, 210f, 44f, 38, 25,
            listOf("goblin_ear", "iron_ore", "bread"), ElementType.WIND,
            loreEn = "Muscular cunning goblin wielding a notched wooden club.",
            loreId = "Goblin berotot pembawa gada kayu bergerigi."),
        MonsterSpec("wild_boar", "Wild Boar", "Babi Hutan", MonsterRank.E, 54, 42, 105, 15, 76f, 200f, 44f, 44, 28,
            listOf("boar_meat", "boar_tusk"), ElementType.EARTH,
            loreEn = "Aggressive beast that charges through tall grass.",
            loreId = "Babi hutan agresif yang menerjang rumput."),
        MonsterSpec("terminate_boar", "Terminate Boar", "Babi Raksasa", MonsterRank.D, 72, 54, 175, 22, 74f, 220f, 52f, 75, 48,
            listOf("boar_tusk", "boar_meat", "leather"), ElementType.EARTH,
            loreEn = "Horned colossal boar covered in natural armor.",
            loreId = "Babi raksasa bertanduk dengan zirah alami."),
        MonsterSpec("orc_warrior", "Orc Warrior", "Prajurit Orc", MonsterRank.D, 64, 72, 210, 26, 60f, 220f, 56f, 92, 60,
            listOf("iron_ore", "steel_ingot", "health_potion"), ElementType.EARTH,
            loreEn = "Muscular spiked-pauldron brute wielding a heavy jagged war-club.",
            loreId = "Orc kekar berzirah bahu berduri pembawa gada perang besar."),
        MonsterSpec("poison_spider", "Poison Spider", "Laba-Laba Racun", MonsterRank.C, 54, 54, 240, 29, 75f, 230f, 50f, 115, 72,
            listOf("poison_sac", "fang", "antidote"), ElementType.DARK,
            loreEn = "Venomous arachnid weaving traps in Ratakia.",
            loreId = "Laba-laba beracun penghuni lorong Ratakia."),
        MonsterSpec("red_leaf_tiger", "Red Leaf Tiger", "Macan Daun Merah", MonsterRank.C, 72, 54, 290, 34, 96f, 250f, 56f, 145, 90,
            listOf("tiger_pelt", "fang", "magic_herb"), ElementType.FIRE,
            loreEn = "Crimson predator marked with emerald leaf crests.",
            loreId = "Pemangsa merah cepat berpola daun hijau."),
        MonsterSpec("dark_mage", "Dark Mage", "Penyihir Gelap", MonsterRank.B, 56, 72, 340, 38, 56f, 270f, 175f, 180, 115,
            listOf("magic_stone", "mana_potion", "magic_herb"), ElementType.DARK,
            loreEn = "Hooded caster firing dark arcane bolts from afar.",
            loreId = "Penyihir berjubah gelap penembak sihir jarak jauh."),
        MonsterSpec("karentosaurus", "Karentosaurus", "Karentosaurus", MonsterRank.B, 104, 72, 460, 44, 72f, 250f, 68f, 235, 150,
            listOf("dino_scale", "fang", "boar_meat"), ElementType.FIRE,
            loreEn = "Massive crimson reptile dominating Rapan sands.",
            loreId = "Reptil raksasa penguasa gurun Rapan."),
        MonsterSpec("iron_golem", "Iron Golem", "Golem Besi", MonsterRank.A, 72, 102, 650, 52, 48f, 240f, 66f, 340, 220,
            listOf("iron_core", "steel_ingot", "iron_ore"), ElementType.EARTH,
            loreEn = "Ancient automaton powered by a glowing core.",
            loreId = "Konstruk batu-besi kuno bertenaga inti sihir."),
        MonsterSpec("red_dragon", "Red Dragon", "Naga Merah", MonsterRank.A, 132, 102, 820, 62, 74f, 280f, 165f, 460, 310,
            listOf("dragon_scale", "magic_stone", "elixir"), ElementType.FIRE,
            loreEn = "Winged drake raining scorching fire breath.",
            loreId = "Naga bersayap lebar penyembur napas api."),
        MonsterSpec("ancient_wyrm", "Ancient Wyrm", "Naga Kuno Emas", MonsterRank.S, 184, 136, 1250, 76, 68f, 300f, 180f, 750, 520,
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
    // 5. QUESTS (CHAPTER 1-4 MAIN & SIDE QUESTS)
    // =====================================================
    val quests: List<QuestData> = listOf(
        // Chapter 1
        QuestData("q_ars_slimes", "Clear the Outskirts", "Bersihkan Pinggiran Ars",
            "Defeat 4 Green Slimes threatening Ars Village crops.",
            "Kalahkan 4 Slime Hijau yang mengganggu ladang Desa Ars.",
            "slime", 4, 120, 90, "iron_sword", chapter = 1, isMainQuest = true),
        QuestData("q_ars_wolves", "Whispering Wolf Threat", "Ancaman Serigala Rimba",
            "Defeat 3 Forest Wolves stalking caravans outside Ars Grand Gate.",
            "Kalahkan 3 Serigala Hutan yang mengintai karavan di luar Gerbang Ars.",
            "forest_wolf", 3, 160, 130, "hunters_bow", chapter = 1, isMainQuest = false),
        QuestData("q_beach_slimes", "Azure Pier Watch", "Penjaga Dermaga Pantai Biru",
            "Clear 3 Aqua Slimes crowding Azure Coast pier for Marlon.",
            "Kalahkan 3 Slime Air Biru di sekitar dermaga Pantai Biru untuk Marlon.",
            "water_slime", 3, 140, 110, "fish_soup", chapter = 1, isMainQuest = false),

        // Chapter 2
        QuestData("q_sharia_goblins", "Road to Sharia", "Jalur Menuju Sharia",
            "Defeat 4 Goblin Raiders patrolling the wild roads.",
            "Kalahkan 4 Perampok Goblin di jalan liar.",
            "goblin", 4, 220, 180, "ring_of_str", chapter = 2, isMainQuest = true),
        QuestData("q_sharia_orcs", "Alchemist's Orc Study", "Riset Orc Rimba",
            "Defeat 3 Orc Warriors in Whispering Forest for Lyra's elixir study.",
            "Kalahkan 3 Prajurit Orc di Hutan Rimba untuk penelitian ramuan Lyra.",
            "orc_warrior", 3, 280, 220, "mana_potion", chapter = 2, isMainQuest = false),

        // Chapter 3
        QuestData("q_ratakia_boss", "Trial of the Sword Champion", "Ujian Juara Pedang",
            "Defeat Gal Farion (Ksatria Tengkorak Emas) in Ratakia Citadel.",
            "Kalahkan Bos Gal Farion (Ksatria Tengkorak Emas) di Benteng Ratakia.",
            "gal_farion", 1, 900, 1000, "sword_god_fragment", chapter = 3, isMainQuest = true),
        QuestData("q_rapan_beasts", "Desert Predators", "Pemangsa Gurun",
            "Defeat 3 Red Leaf Tigers in Rapan Desert.",
            "Kalahkan 3 Macan Daun Merah di Gurun Rapan.",
            "red_leaf_tiger", 3, 450, 400, "amulet_of_health", chapter = 3, isMainQuest = false),

        // Chapter 4
        QuestData("q_roa_finale", "Shatter the Fragment", "Hancurkan Pecahan Gelap",
            "Defeat Laplace Fragment at Roa Fortress.",
            "Kalahkan Bos Akhir Laplace Fragment di Benteng Roa.",
            "laplace_fragment", 1, 2000, 2500, "crown", chapter = 4, isMainQuest = true),
        QuestData("q_rikarisu_dragons", "Rikarisu Dragon Hunt", "Pemburu Naga Rikarisu",
            "Defeat 2 Red Dragons circling Rikarisu Obsidian Keep for Vex.",
            "Kalahkan 2 Naga Merah di luar Menara Obsidian Rikarisu untuk Vex.",
            "red_dragon", 2, 1200, 1300, "flame_sword", chapter = 4, isMainQuest = false)
    )

    val questMap: Map<String, QuestData> = quests.associateBy { it.id }

    // =====================================================
    // 6. IMPORTANT NPCs (OUTDOOR, OUTSIDE-GATE & INTERIOR)
    // =====================================================
    val npcs: List<NpcSpec> = listOf(
        // --- ARS ---
        NpcSpec(
            id = "village_girl",
            nameEn = "Elin", nameId = "Elin",
            roleEn = "Village Girl", roleId = "Gadis Desa",
            zoneId = ZoneId.ARS, tileX = 11, tileY = 9,
            dialogueEn = listOf(
                "Welcome to Ars Village! Walk into any door to visit our buildings, or pass the Grand Gate east for adventure.",
                "Green Slimes crept outside the eastern gate. Could you help clear 4 of them?"
            ),
            dialogueId = listOf(
                "Selamat datang di Desa Ars! Masuklah ke pintu bangunan untuk melihat interiornya, atau lewati Gerbang Besar ke timur.",
                "Slime Hijau berkeliaran di luar gerbang timur. Bisakah kau kalahkan 4 Slime untuk kami?"
            ),
            questId = "q_ars_slimes"
        ),
        NpcSpec(
            id = "blacksmith",
            nameEn = "Bram the Smith", nameId = "Bram Pandai Besi",
            roleEn = "Blacksmith", roleId = "Pandai Besi",
            zoneId = ZoneId.ARS, tileX = 6, tileY = 4,
            dialogueEn = listOf(
                "Welcome inside my Smithy! Bring me Iron Ore or Steel Ingots and I'll forge a blade worthy of a champion.",
                "Open the Forge Station or browse my starter gear!"
            ),
            dialogueId = listOf(
                "Selamat datang di Bengkelku! Bawa Bijih Besi atau Batangan Baja untuk kutempa jadi senjata hebat!",
                "Gunakan Stasiun Tempa atau beli perlengkapan awal dariku!"
            ),
            shopItemIds = listOf("wooden_sword", "iron_sword", "steel_sword", "leather_vest", "iron_armor", "iron_helm", "iron_boots"),
            station = CraftingStation.BLACKSMITH,
            interiorId = "ars_smithy"
        ),
        NpcSpec(
            id = "cook",
            nameEn = "Chef Torin", nameId = "Koki Torin",
            roleEn = "Beastman Tavern Chef", roleId = "Koki Beastman",
            zoneId = ZoneId.ARS, tileX = 7, tileY = 4,
            dialogueEn = listOf(
                "*Sniff-sniff!* My bear-kin nose never lies—fresh boar roast sizzles in Torin's Tavern!",
                "Take a look at my kitchen or grab warm rations for the road."
            ),
            dialogueId = listOf(
                "*Hendus-hendus!* Hidung Beastman-ku tak pernah bohong—daging babi panggang segar sudah siap di Kedai Torin!",
                "Coba masak di dapurku atau beli bekal hangat sebelum jalan!"
            ),
            shopItemIds = listOf("bread", "grilled_meat", "fish_soup", "stamina_potion"),
            station = CraftingStation.COOK,
            interiorId = "ars_tavern",
            race = NpcRace.BEASTMAN
        ),
        NpcSpec(
            id = "citizen_01",
            nameEn = "Townsman Kai", nameId = "Warga Kai",
            roleEn = "Village Elder Aide", roleId = "Tetua Balai",
            zoneId = ZoneId.ARS, tileX = 7, tileY = 4,
            dialogueEn = listOf("Ars Village Hall preserves records of the Whispering Forest to the north and Azure Coast to the south."),
            dialogueId = listOf("Balai Desa Ars mencatat jalur menuju Hutan Rimba di utara dan Pantai Biru di selatan."),
            isCitizen = true,
            interiorId = "ars_main_hall",
            activePhases = setOf(TimePhase.PAGI, TimePhase.SIANG, TimePhase.SORE)
        ),
        NpcSpec(
            id = "merchant_ars_out",
            nameEn = "Peddler Jonas", nameId = "Pedagang Jonas",
            roleEn = "Gate Merchant", roleId = "Pedagang Gerbang",
            zoneId = ZoneId.ARS, tileX = 22, tileY = 10,
            dialogueEn = listOf("Heading beyond the Grand Gate? Stock up on potions and travel rations before entering Whispering Forest!"),
            dialogueId = listOf("Mau bertualang di luar Gerbang Besar? Siapkan ramuan dan roti sebelum masuk ke Hutan Rimba!"),
            shopItemIds = listOf("health_potion", "bread", "wooden_bow", "traveler_boots"),
            questId = "q_ars_wolves",
            activePhases = setOf(TimePhase.PAGI, TimePhase.SIANG, TimePhase.SORE)
        ),
        NpcSpec(
            id = "deren_ars",
            nameEn = "Deren", nameId = "Deren",
            roleEn = "Royal Horse Courier", roleId = "Penunggang Kuda",
            zoneId = ZoneId.ARS, tileX = 15, tileY = 11,
            dialogueEn = listOf(
                "Whoa there, steady! I am Deren, royal courier rider of Sharia.",
                "Instant warps are gone—climb onto the saddle and I will ride you straight to Sharia Capital or nearby regions!"
            ),
            dialogueId = listOf(
                "Tenang, kuda! Aku Deren, penunggang kuda kurir resmi Kerajaan Sharia.",
                "Sihir teleportasi instan sudah tiada—naiklah ke pelana, kuantar kau ke Ibukota Sharia atau wilayah terdekat!"
            ),
            race = NpcRace.HUMAN
        ),

        // --- SHARIA ---
        NpcSpec(
            id = "guild_master",
            nameEn = "Commander Vance", nameId = "Komandan Vance",
            roleEn = "Guild Master", roleId = "Master Guild",
            zoneId = ZoneId.SHARIA, tileX = 7, tileY = 4,
            dialogueEn = listOf(
                "Sharia Guild Hall salutes your courage. Goblins have been raiding outside the gate, and Ratakia Citadel stirs.",
                "Clear the Goblin Raiders, then challenge the Golden Knight Gal Farion in Ratakia!"
            ),
            dialogueId = listOf(
                "Aula Guild Sharia menghormati keberanianmu. Goblin menjarah di luar gerbang, dan Kota Benteng Ratakia mulai bergolak.",
                "Bersihkan Perampok Goblin, lalu tantang Gal Farion di Ratakia!"
            ),
            questId = "q_sharia_goblins",
            interiorId = "sharia_guild_hall"
        ),
        NpcSpec(
            id = "alchemist",
            nameEn = "Lyra", nameId = "Lyra",
            roleEn = "High Elf Alchemist", roleId = "Alkemis Elf",
            zoneId = ZoneId.SHARIA, tileX = 7, tileY = 4,
            dialogueEn = listOf(
                "May the ancient starlight guide you, traveler. As an Elf of Sharia, I read the mana flowing inside every leaf.",
                "Let's brew elixirs or attune arcane staves within this quiet library."
            ),
            dialogueId = listOf(
                "Semoga cahaya bintang kuno membimbingmu, pengelana. Sebagai Elf Sharia, aku mendengar aliran mana di setiap dedaunan.",
                "Mari meracik ramuan atau menempa tongkat sihir di perpustakaan ini."
            ),
            shopItemIds = listOf("health_potion", "mana_potion", "antidote", "elixir", "apprentice_staff", "magic_staff", "mage_hat"),
            station = CraftingStation.ALCHEMIST,
            questId = "q_sharia_orcs",
            interiorId = "sharia_library",
            race = NpcRace.ELF
        ),
        NpcSpec(
            id = "merchant",
            nameEn = "Gideon", nameId = "Gideon",
            roleEn = "Master Merchant", roleId = "Saudagar",
            zoneId = ZoneId.SHARIA, tileX = 14, tileY = 9,
            dialogueEn = listOf(
                "Finest wares in Sharia Market! Rings, robes, enchanted daggers, and stamina tonics—all in stock.",
                "Need fast travel between cities? Speak with Deren the horse rider down in the plaza!"
            ),
            dialogueId = listOf(
                "Barang terbaik di Pasar Sharia! Cincin, jubah sihir, belati petir, dan ramuan stamina tersedia.",
                "Butuh perjalanan ke kota terdekat? Bicaralah dengan Deren si penunggang kuda di alun-alun!"
            ),
            shopItemIds = listOf("enchanted_dagger", "enchanted_robe", "chain_mail", "ring_of_str", "ring_of_int", "ring_of_agi", "boots_of_speed", "stamina_potion"),
            activePhases = setOf(TimePhase.PAGI, TimePhase.SIANG, TimePhase.SORE)
        ),
        NpcSpec(
            id = "king_noble",
            nameEn = "Lord Aldous", nameId = "Raja Aldous",
            roleEn = "Kingdom Noble", roleId = "Bangsawan Kerajaan",
            zoneId = ZoneId.SHARIA, tileX = 11, tileY = 10,
            dialogueEn = listOf(
                "Darkness gathers beyond Rapan Oasis into Rikarisu and Roa Fortress.",
                "Brave adventurer, vanquish Gal Farion in Ratakia and shatter Laplace Fragment atop Roa!"
            ),
            dialogueId = listOf(
                "Kegelapan berkumpul melewati Oasis Rapan menuju Rikarisu dan Benteng Roa.",
                "Pahlawan pemberani, taklukkan Gal Farion di Ratakia dan hancurkan Pecahan Laplace di Benteng Roa!"
            ),
            questId = "q_ratakia_boss"
        ),
        NpcSpec(
            id = "citizen_02",
            nameEn = "Scholar Mira", nameId = "Pelajar Elf Mira",
            roleEn = "Wood Elf Outskirts Trader", roleId = "Pelajar Elf",
            zoneId = ZoneId.SHARIA, tileX = 21, tileY = 10,
            dialogueEn = listOf("Elven eyes spot Goblin ambushes miles away beyond Sharia's gate. Keep mana potions ready!"),
            dialogueId = listOf("Mata Elf mampu melihat penyergapan Goblin dari jauh di luar gerbang Sharia. Siapkan ramuan mana!"),
            shopItemIds = listOf("mana_potion", "health_potion", "mage_sandals"),
            isCitizen = true,
            activePhases = setOf(TimePhase.PAGI, TimePhase.SIANG, TimePhase.SORE),
            race = NpcRace.ELF
        ),
        NpcSpec(
            id = "deren_sharia",
            nameEn = "Deren", nameId = "Deren",
            roleEn = "Capital Horse Courier", roleId = "Penunggang Kuda",
            zoneId = ZoneId.SHARIA, tileX = 13, tileY = 12,
            dialogueEn = listOf(
                "My steed is saddled and ready at Sharia Capital plaza! Pick a nearby destination from the capital and we ride!"
            ),
            dialogueId = listOf(
                "Kudaku sudah siap berlari di Alun-Alun Ibukota Sharia! Pilih lokasi terdekat dari ibukota dan kita berangkat berkuda!"
            ),
            race = NpcRace.HUMAN
        ),

        // --- RATAKIA ---
        NpcSpec(
            id = "ratakia_keeper",
            nameEn = "Warden Korin", nameId = "Penjaga Iblis Korin",
            roleEn = "Demon-Kin Sanctum Keeper", roleId = "Penjaga Kuil",
            zoneId = ZoneId.RATAKIA, tileX = 7, tileY = 4,
            dialogueEn = listOf("Not all Demon-kin serve the abyss. My horns swear oath to guard Ratakia Sanctum from Gal Farion!"),
            dialogueId = listOf("Tak semua bangsa Iblis mengabdi pada kegelapan. Tanduk ini bersumpah menjaga Kuil Ratakia dari Gal Farion!"),
            shopItemIds = listOf("antidote", "health_potion", "steel_sword", "chain_mail"),
            interiorId = "ratakia_sanctum",
            race = NpcRace.DEMON
        ),
        NpcSpec(
            id = "merchant_ratakia_out",
            nameEn = "Relic Broker Fenn", nameId = "Pedagang Elf Fenn",
            roleEn = "Moon Elf Ruins Broker", roleId = "Pedagang Relik Elf",
            zoneId = ZoneId.RATAKIA, tileX = 20, tileY = 13,
            dialogueEn = listOf("These ancient stones remember my Elf ancestors. Take antidotes before braving the ruins!"),
            dialogueId = listOf("Batu kuno ini mengingat leluhur Elf-ku. Belilah penawar racun sebelum menantang reruntuhan!"),
            shopItemIds = listOf("antidote", "elixir", "magic_scroll"),
            activePhases = setOf(TimePhase.PAGI, TimePhase.SIANG, TimePhase.SORE),
            race = NpcRace.ELF
        ),

        // --- RAPAN ---
        NpcSpec(
            id = "rapan_trader",
            nameEn = "Sariq of Rapan", nameId = "Sariq dari Rapan",
            roleEn = "Lion-Kin Bazaar Master", roleId = "Saudagar Beastman",
            zoneId = ZoneId.RAPAN, tileX = 7, tileY = 4,
            dialogueEn = listOf("*Rrr-welcome!* Only the sharpest claws survive Rapan Bazaar! Hunt Red Leaf Tigers outside the gate!"),
            dialogueId = listOf("*Grrr-selamat datang!* Hanya cakar terkuat yang bertahan di Bazar Rapan! Buru Macan Daun Merah di luar gerbang!"),
            shopItemIds = listOf("hunters_bow", "traveler_cloak", "ranger_boots", "elixir"),
            questId = "q_rapan_beasts",
            interiorId = "rapan_bazaar",
            race = NpcRace.BEASTMAN
        ),
        NpcSpec(
            id = "merchant_rapan_out",
            nameEn = "Nomad Kael", nameId = "Pengelana Kael",
            roleEn = "Lynx-Kin Oasis Peddler", roleId = "Pedagang Beastman",
            zoneId = ZoneId.RAPAN, tileX = 21, tileY = 10,
            dialogueEn = listOf("My lynx ears twitch at every sandstorm—restock your HP and stamina before crossing the dunes!"),
            dialogueId = listOf("Telinga lynx-ku mendengar setiap badai pasir—isi ulang HP dan staminamu sebelum melintasi gurun!"),
            shopItemIds = listOf("stamina_potion", "health_potion", "grilled_meat"),
            activePhases = setOf(TimePhase.PAGI, TimePhase.SIANG, TimePhase.SORE),
            race = NpcRace.BEASTMAN
        ),

        // --- RIKARISU ---
        NpcSpec(
            id = "rikarisu_broker",
            nameEn = "Vex the Hunter", nameId = "Pemburu Iblis Vex",
            roleEn = "Demon-Kin Hunter", roleId = "Pemburu Iblis",
            zoneId = ZoneId.RIKARISU, tileX = 7, tileY = 4,
            dialogueEn = listOf("Horn and claw, flame against flame—Rikarisu Obsidian Keep holds back the Red Dragons outside."),
            dialogueId = listOf("Tanduk dan cakar, api lawan api—Menara Obsidian Rikarisu menahan Naga Merah di luar gerbang."),
            shopItemIds = listOf("flame_sword", "mask", "elixir", "iron_greaves"),
            questId = "q_rikarisu_dragons",
            interiorId = "rikarisu_tower",
            race = NpcRace.DEMON
        ),
        NpcSpec(
            id = "merchant_rikarisu_out",
            nameEn = "Ashen Peddler", nameId = "Pedagang Iblis Abu",
            roleEn = "Demon Border Merchant", roleId = "Pedagang Iblis",
            zoneId = ZoneId.RIKARISU, tileX = 20, tileY = 13,
            dialogueEn = listOf("Even in demon borderlands, iron and gold speak louder than brimstone. Gear up well!"),
            dialogueId = listOf("Bahkan di tanah Iblis, baja dan emas lebih berkuasa daripada bara neraka. Siapkan bekalmu!"),
            shopItemIds = listOf("elixir", "mana_potion", "antidote"),
            race = NpcRace.DEMON
        ),

        // --- ROA ---
        NpcSpec(
            id = "roa_quartermaster",
            nameEn = "Marshal Dain", nameId = "Marsekal Dain",
            roleEn = "Royal Quartermaster", roleId = "Komandan Logistik",
            zoneId = ZoneId.ROA, tileX = 7, tileY = 4,
            dialogueEn = listOf("Beyond Roa Iron Gate awaits Laplace Fragment. Take our finest royal armor and victory!"),
            dialogueId = listOf("Di balik Gerbang Besi Roa menanti Pecahan Laplace. Gunakan zirah terbaik kerajaan dan menangkan!"),
            shopItemIds = listOf("plate_armor", "fire_staff", "crown", "elixir"),
            questId = "q_roa_finale",
            interiorId = "roa_citadel"
        ),
        NpcSpec(
            id = "merchant_roa_out",
            nameEn = "Siege Supplier", nameId = "Pemasok Pengepungan",
            roleEn = "Frontline Merchant", roleId = "Pedagang Garis Depan",
            zoneId = ZoneId.ROA, tileX = 20, tileY = 13,
            dialogueEn = listOf("Final push ahead! Grab Elixirs before challenging Laplace Fragment."),
            dialogueId = listOf("Pertempuran terakhir di depan mata! Ambil Eliksir sebelum menantang Pecahan Laplace."),
            shopItemIds = listOf("elixir", "health_potion", "mana_potion")
        ),

        // --- BEACH ---
        NpcSpec(
            id = "beach_angler",
            nameEn = "Old Fisher Marlon", nameId = "Nelayan Marlon",
            roleEn = "Pier Angler", roleId = "Pemancing Dermaga",
            zoneId = ZoneId.BEACH, tileX = 18, tileY = 12,
            dialogueEn = listOf("Watch the calm ocean waves roll onto Azure Coast! Gentle Aqua Slimes bounce near the wooden pier."),
            dialogueId = listOf("Nikmati ombak biru di Pantai Biru! Slime Air Biru bermain di sekitar dermaga kayu ini."),
            shopItemIds = listOf("fish_soup", "health_potion", "stamina_potion", "bread"),
            questId = "q_beach_slimes",
            activePhases = setOf(TimePhase.PAGI, TimePhase.SIANG, TimePhase.SORE)
        ),

        // --- EASTER EGG: WHISPERING FOREST CAVE / RUINS ---
        NpcSpec(
            id = "pendekar_tengkorak",
            nameEn = "Skull Swordsman", nameId = "Pendekar Tengkorak",
            roleEn = "Guardian of the Abyssal Ruins", roleId = "Penjaga Goa Reruntuhan",
            zoneId = ZoneId.FOREST, tileX = 28, tileY = 5,
            dialogueEn = listOf(
                "Hmph... A living traveler found the hidden Cave Ruins in Whispering Forest.",
                "Beyond this stone seal lies the Endless Dungeon—every floor breeds fiercer foes and richer relics. Enter at your peril!"
            ),
            dialogueId = listOf(
                "Hmph... Seorang pengelana menemukan Goa Reruntuhan tersembunyi di Hutan Rimba.",
                "Di balik segel batu ini terbentang Dungeon Tanpa Batas—tiap lantai melahirkan monster lebih ganas dan harta lebih langka!"
            ),
            race = NpcRace.DEMON
        )
    )

    fun getDerenDestinations(fromZone: ZoneId): List<DerenDestination> = when (fromZone) {
        ZoneId.SHARIA -> listOf(
            DerenDestination(ZoneId.ARS, 14, 11, 5.5f, "Quiet starting village", "Desa awal yang tenang"),
            DerenDestination(ZoneId.FOREST, 11, 12, 6.0f, "Wild forest outskirts", "Pinggiran hutan liar"),
            DerenDestination(ZoneId.RATAKIA, 9, 12, 7.5f, "Ancient stone citadel", "Kota benteng batu kuno"),
            DerenDestination(ZoneId.RAPAN, 7, 11, 8.5f, "Desert bazaar oasis", "Bazar oasis gurun")
        )
        ZoneId.ARS -> listOf(
            DerenDestination(ZoneId.SHARIA, 12, 12, 5.5f, "Royal capital of Sharia", "Ibukota Kerajaan Sharia"),
            DerenDestination(ZoneId.FOREST, 11, 12, 6.0f, "Whispering Forest trail", "Jalur Hutan Rimba"),
            DerenDestination(ZoneId.BEACH, 11, 11, 6.0f, "Azure Coast wooden pier", "Dermaga Pantai Biru")
        )
        else -> listOf(
            DerenDestination(ZoneId.SHARIA, 12, 12, 6.5f, "Royal capital of Sharia", "Ibukota Kerajaan Sharia")
        )
    }

    val premadePresets: List<PremadeHeroPreset> = listOf(
        PremadeHeroPreset(
            id = "preset_kestrel",
            nameEn = "Kestrel (Wanderer)",
            nameId = "Kestrel (Pengelana)",
            defaultHeroName = "Kestrel",
            path = HeroPath.SWORD,
            skin = SkinTone.SKIN_1,
            hair = HairColor.AZURE,
            appearance = CharacterAppearance(
                gender = CharacterGender.MALE,
                hairStyle = HairStyle.SHORT,
                outfitStyle = OutfitStyle.AZURE_COAT,
                accessory = HeroAccessory.SHOULDER_GUARD
            ),
            descEn = "Azure-haired blade wanderer with golden shoulder guard.",
            descId = "Pendekar berambut biru dengan pelindung bahu emas."
        ),
        PremadeHeroPreset(
            id = "preset_aria",
            nameEn = "Aria (Arcanist)",
            nameId = "Aria (Penyihir)",
            defaultHeroName = "Aria",
            path = HeroPath.MAGIC,
            skin = SkinTone.SKIN_4,
            hair = HairColor.WHITE,
            appearance = CharacterAppearance(
                gender = CharacterGender.FEMALE,
                hairStyle = HairStyle.LONG,
                outfitStyle = OutfitStyle.ROYAL_GOLD,
                accessory = HeroAccessory.HEADBAND
            ),
            descEn = "Silver-haired mage of Sharia Academy wearing golden circlet.",
            descId = "Penyihir berambut perak Akademi Sharia berikat kepala emas."
        ),
        PremadeHeroPreset(
            id = "preset_varyn",
            nameEn = "Varyn (Nightblade)",
            nameId = "Varyn (Bayangan)",
            defaultHeroName = "Varyn",
            path = HeroPath.ASSASSIN,
            skin = SkinTone.SKIN_5,
            hair = HairColor.BLACK,
            appearance = CharacterAppearance(
                gender = CharacterGender.MALE,
                hairStyle = HairStyle.SPIKY,
                outfitStyle = OutfitStyle.SHADOW_GARB,
                accessory = HeroAccessory.SCARF
            ),
            descEn = "Swift shadow assassin wrapped in a traveler's crimson scarf.",
            descId = "Assassin bayangan gesit bersyal merah petualang."
        ),
        PremadeHeroPreset(
            id = "preset_sera",
            nameEn = "Sera (Windbow)",
            nameId = "Sera (Pemanah)",
            defaultHeroName = "Sera",
            path = HeroPath.ARCHER,
            skin = SkinTone.SKIN_2,
            hair = HairColor.RED,
            appearance = CharacterAppearance(
                gender = CharacterGender.FEMALE,
                hairStyle = HairStyle.PONYTAIL,
                outfitStyle = OutfitStyle.FOREST_RANGER,
                accessory = HeroAccessory.CAPE
            ),
            descEn = "Crimson-haired forest ranger clad in a emerald mantle & cape.",
            descId = "Pemanah rimba berambut merah berjubah hijau petualang."
        )
    )

    // =====================================================
    // 7. ZONE MAPS (6 UNIQUE 34x24 CITIES + 2 NEW BIOMES)
    // =====================================================
    val zones: Map<ZoneId, ZoneMap> by lazy {
        mapOf(
            ZoneId.ARS to buildArsMap(),
            ZoneId.SHARIA to buildShariaMap(),
            ZoneId.RATAKIA to buildRatakiaMap(),
            ZoneId.RAPAN to buildRapanMap(),
            ZoneId.RIKARISU to buildRikarisuMap(),
            ZoneId.ROA to buildRoaMap(),
            ZoneId.FOREST to buildForestMap(),
            ZoneId.BEACH to buildBeachMap(),
            ZoneId.ENDLESS_DUNGEON to buildEndlessDungeonMap()
        )
    }

    val interiors: Map<String, InteriorMap> by lazy {
        buildAllInteriors()
    }

    fun isSolidTile(t: TileType): Boolean = when (t) {
        TileType.TREE, TileType.ROCK, TileType.WATER, TileType.SHORELINE_WATER,
        TileType.HOUSE_WALL, TileType.HOUSE_ROOF, TileType.FENCE, TileType.CITY_BRICK,
        TileType.MAGIC_PILLAR, TileType.BOOKSHELF, TileType.SHOP_COUNTER,
        TileType.DUNGEON_WALL, TileType.CACTUS, TileType.OASIS, TileType.DESERT_TENT,
        TileType.OBSIDIAN_WALL, TileType.DEMON_ALTAR, TileType.FORTRESS_WALL,
        TileType.CANNON, TileType.MARKET_STALL, TileType.INTERIOR_WALL,
        TileType.TABLE_CHAIR, TileType.BED, TileType.ANVIL_FORGE -> true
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

    private fun buildHouse(
        grid: Array<Array<TileType>>,
        startX: Int,
        startY: Int,
        width: Int,
        doorOffsetX: Int
    ) {
        for (x in startX until startX + width) {
            grid[startY][x] = TileType.HOUSE_ROOF
            grid[startY + 1][x] = TileType.HOUSE_WALL
        }
        grid[startY + 1][startX + doorOffsetX] = TileType.HOUSE_DOOR
    }

    // -----------------------------------------------------
    // CITY 1: ARS VILLAGE (Timber Haven + East Grand Gate + River + Wilds)
    // -----------------------------------------------------
    private fun buildArsMap(): ZoneMap {
        val w = 34; val h = 24
        val g = buildGrid(w, h, TileType.GRASS)
        border(g, TileType.TREE)

        // Flowers across village & meadow
        listOf(3 to 4, 8 to 3, 14 to 4, 15 to 17, 4 to 18, 23 to 6, 26 to 18, 29 to 15)
            .forEach { (x, y) -> g[y][x] = TileType.GRASS_FLOWER }

        // Main dirt roads inside city and outside gate
        for (x in 2..31) {
            g[11][x] = TileType.DIRT_PATH
            g[10][x] = TileType.DIRT_PATH
        }
        for (y in 2..21) {
            g[y][11] = TileType.DIRT_PATH
        }

        // City wooden palisade wall dividing City District (x<=17) from Outside Gate Wilds (x>=19)
        for (y in 1 until h - 1) g[y][18] = TileType.FENCE
        // 1 Grand Gate in the wall
        g[10][18] = TileType.GRAND_GATE
        g[11][18] = TileType.GRAND_GATE

        // Enterable Buildings inside Ars:
        // 1) Bram's Smithy (top-left)
        buildHouse(g, 4, 5, 4, 2)
        g[7][4] = TileType.FENCE; g[7][7] = TileType.SIGNPOST
        // 2) Ars Main Village Hall (top-center)
        buildHouse(g, 9, 5, 5, 2)
        // 3) Torin's Tavern (bottom-center-right)
        buildHouse(g, 13, 14, 4, 1)
        g[16][12] = TileType.TABLE_CHAIR; g[17][12] = TileType.TABLE_CHAIR

        // Market stalls (Pasar Ars)
        g[14][5] = TileType.MARKET_STALL; g[14][6] = TileType.MARKET_STALL; g[14][7] = TileType.MARKET_STALL
        g[15][5] = TileType.TABLE_CHAIR; g[15][7] = TileType.TABLE_CHAIR

        // River & wooden bridge outside the gate at x=25
        for (y in 1 until h - 1) g[y][25] = TileType.WATER
        g[10][25] = TileType.BRIDGE; g[11][25] = TileType.BRIDGE

        // Small forest grove outside the gate
        listOf(21 to 4, 22 to 4, 21 to 5, 28 to 5, 29 to 5, 29 to 6, 27 to 18, 28 to 19)
            .forEach { (x, y) -> g[y][x] = TileType.TREE }
        listOf(23 to 17, 29 to 8).forEach { (x, y) -> g[y][x] = TileType.ROCK }

        // Grand Gate Portals to Sharia, Forest, Beach
        g[10][32] = TileType.PORTAL; g[10][31] = TileType.GRAND_GATE
        g[1][11] = TileType.PORTAL; g[2][11] = TileType.GRAND_GATE
        g[22][11] = TileType.PORTAL; g[21][11] = TileType.GRAND_GATE

        g[19][29] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.ARS,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(32, 10, ZoneId.SHARIA, 3, 11, "Gate to Sharia City", "Gerbang ke Kota Sharia"),
                ZonePortal(11, 1, ZoneId.FOREST, 11, 20, "Gate to Whispering Forest", "Gerbang ke Hutan Rimba"),
                ZonePortal(11, 22, ZoneId.BEACH, 11, 3, "Gate to Azure Coast", "Gerbang ke Pantai Biru")
            ),
            chests = listOf(ZoneChest("ars_chest_1", 29, 19, "health_potion", 75)),
            monsterSpawns = listOf(
                Triple("slime", 21, 7),
                Triple("slime", 23, 15),
                Triple("slime", 28, 8),
                Triple("slime", 30, 14),
                Triple("wild_boar", 28, 17)
            ),
            doors = listOf(
                BuildingDoor("ars_smithy", 6, 6, "Bram's Smithy", "Bengkel Pandai Besi"),
                BuildingDoor("ars_main_hall", 11, 6, "Ars Village Hall", "Balai Desa Ars"),
                BuildingDoor("ars_tavern", 14, 15, "Torin's Tavern", "Kedai Koki Torin")
            )
        )
    }

    // -----------------------------------------------------
    // CITY 2: SHARIA CITY (Arcane Marble & Market + Grand Gate)
    // -----------------------------------------------------
    private fun buildShariaMap(): ZoneMap {
        val w = 34; val h = 24
        val g = buildGrid(w, h, TileType.CITY_PLAZA)
        border(g, TileType.CITY_BRICK)

        // Outside the east Grand Gate (x>=20): grassy wilds
        for (y in 1 until h - 1) {
            for (x in 19 until w - 1) g[y][x] = TileType.GRASS
        }
        // Stone paths inside & dirt road outside
        for (x in 2..18) { g[11][x] = TileType.STONE_PATH; g[15][x] = TileType.STONE_PATH }
        for (x in 19..31) g[11][x] = TileType.DIRT_PATH
        for (y in 2..21) g[y][11] = TileType.STONE_PATH

        // City brick wall with 1 Grand Gate at x=18
        for (y in 1 until h - 1) g[y][18] = TileType.CITY_BRICK
        g[11][18] = TileType.GRAND_GATE; g[12][18] = TileType.GRAND_GATE

        // Enterable Buildings inside Sharia:
        buildHouse(g, 3, 5, 5, 2) // Lyra's Library
        buildHouse(g, 9, 5, 5, 2) // Sharia Guild Hall
        g[4][10] = TileType.GUILD_EMBLEM; g[4][12] = TileType.GUILD_EMBLEM
        g[7][9] = TileType.MAGIC_PILLAR; g[7][13] = TileType.MAGIC_PILLAR

        // Market district (Pasar Sharia)
        g[9][14] = TileType.MARKET_STALL; g[9][15] = TileType.MARKET_STALL; g[9][16] = TileType.MARKET_STALL
        g[13][5] = TileType.TABLE_CHAIR; g[13][7] = TileType.TABLE_CHAIR

        // Small forest grove & rocks outside gate
        listOf(22 to 4, 23 to 4, 24 to 5, 29 to 17, 30 to 17, 30 to 18).forEach { (x, y) -> g[y][x] = TileType.TREE }
        listOf(25 to 18, 28 to 6).forEach { (x, y) -> g[y][x] = TileType.ROCK }

        // Grand Gate Portals
        g[11][1] = TileType.PORTAL; g[11][2] = TileType.GRAND_GATE
        g[15][1] = TileType.PORTAL; g[15][2] = TileType.GRAND_GATE
        g[1][11] = TileType.PORTAL; g[2][11] = TileType.GRAND_GATE
        g[11][32] = TileType.PORTAL; g[11][31] = TileType.GRAND_GATE

        g[19][27] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.SHARIA,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(1, 11, ZoneId.ARS, 30, 10, "Gate to Ars Village", "Gerbang ke Desa Ars"),
                ZonePortal(1, 15, ZoneId.FOREST, 30, 11, "Gate to Whispering Forest", "Gerbang ke Hutan Rimba"),
                ZonePortal(11, 1, ZoneId.RATAKIA, 11, 20, "Gate to Ratakia Citadel", "Gerbang ke Ratakia"),
                ZonePortal(32, 11, ZoneId.RAPAN, 3, 11, "Gate to Rapan Oasis", "Gerbang ke Kota Rapan")
            ),
            chests = listOf(ZoneChest("sharia_chest_1", 27, 19, "mana_potion", 120)),
            monsterSpawns = listOf(
                Triple("goblin", 22, 7),
                Triple("goblin", 24, 15),
                Triple("goblin", 29, 8),
                Triple("forest_wolf", 27, 15)
            ),
            doors = listOf(
                BuildingDoor("sharia_library", 5, 6, "Arcane Library", "Perpustakaan Sihir"),
                BuildingDoor("sharia_guild_hall", 11, 6, "Sharia Guild Hall", "Aula Utama Guild Sharia")
            )
        )
    }

    // -----------------------------------------------------
    // CITY 3: RATAKIA CITADEL (Sunken Keep Town + Ruins Beyond Gate)
    // -----------------------------------------------------
    private fun buildRatakiaMap(): ZoneMap {
        val w = 34; val h = 24
        val g = buildGrid(w, h, TileType.DUNGEON_FLOOR)
        border(g, TileType.DUNGEON_WALL)

        // Stone town plaza inside west wall (x<=16)
        for (y in 2 until h - 2) for (x in 2..16) g[y][x] = TileType.STONE_PATH
        for (x in 2..31) g[11][x] = TileType.DUNGEON_FLOOR
        for (y in 2..21) g[y][11] = TileType.STONE_PATH

        // Citadel wall + 1 Grand Gate at x=17
        for (y in 1 until h - 1) g[y][17] = TileType.DUNGEON_WALL
        g[11][17] = TileType.GRAND_GATE; g[12][17] = TileType.GRAND_GATE

        // Enterable Buildings inside Ratakia Keep:
        buildHouse(g, 6, 5, 5, 2)  // Ratakia Sanctum (main building)
        buildHouse(g, 11, 14, 4, 2) // Supply House
        g[14][5] = TileType.MARKET_STALL; g[14][6] = TileType.MARKET_STALL

        // Torches, pillars, spikes outside the gate
        listOf(21 to 5, 28 to 5, 21 to 17, 28 to 17, 24 to 9).forEach { (x, y) -> g[y][x] = TileType.MAGIC_PILLAR }
        listOf(19 to 8, 19 to 14, 26 to 4, 26 to 19).forEach { (x, y) -> g[y][x] = TileType.TORCH }
        listOf(23 to 13, 27 to 12).forEach { (x, y) -> g[y][x] = TileType.SPIKE_TRAP }
        listOf(22 to 18, 23 to 19).forEach { (x, y) -> g[y][x] = TileType.ROCK }

        g[22][11] = TileType.PORTAL; g[21][11] = TileType.GRAND_GATE
        g[15][32] = TileType.PORTAL; g[15][31] = TileType.GRAND_GATE

        g[4][29] = TileType.CHEST_CLOSED
        g[19][29] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.RATAKIA,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(11, 22, ZoneId.SHARIA, 11, 3, "Gate to Sharia City", "Gerbang ke Kota Sharia"),
                ZonePortal(32, 15, ZoneId.RAPAN, 3, 15, "Gate to Rapan Oasis", "Gerbang ke Kota Rapan")
            ),
            chests = listOf(
                ZoneChest("ratakia_chest_1", 29, 4, "ancient_key", 250),
                ZoneChest("ratakia_chest_2", 29, 19, "elixir", 180)
            ),
            monsterSpawns = listOf(
                Triple("giant_bat", 21, 7),
                Triple("goblin", 22, 16),
                Triple("poison_spider", 25, 8),
                Triple("dark_mage", 28, 15),
                Triple("gal_farion", 29, 11)
            ),
            doors = listOf(
                BuildingDoor("ratakia_sanctum", 8, 6, "Ratakia Main Sanctum", "Kuil Utama Ratakia"),
                BuildingDoor("ratakia_outpost", 13, 15, "Ratakia Supply House", "Pos Bekal Ratakia")
            )
        )
    }

    // -----------------------------------------------------
    // CITY 4: RAPAN OASIS CITY (Sandstone Bazaar + Oasis + Dunes)
    // -----------------------------------------------------
    private fun buildRapanMap(): ZoneMap {
        val w = 34; val h = 24
        val g = buildGrid(w, h, TileType.SAND)
        border(g, TileType.DUNE)

        // Sandstone bazaar plaza inside gate (x<=17)
        for (y in 3..20) for (x in 3..16) g[y][x] = TileType.CITY_PLAZA
        for (x in 2..31) g[11][x] = TileType.DIRT_PATH
        for (y in 2..21) g[y][11] = TileType.STONE_PATH

        // City sandstone wall + 1 Grand Gate at x=18
        for (y in 1 until h - 1) g[y][18] = TileType.DUNE
        g[11][18] = TileType.GRAND_GATE; g[12][18] = TileType.GRAND_GATE

        // Enterable Buildings inside Rapan:
        buildHouse(g, 7, 5, 5, 2)  // Rapan Grand Bazaar Hall
        buildHouse(g, 4, 13, 4, 1) // Oasis Healer House
        g[14][13] = TileType.MARKET_STALL; g[14][14] = TileType.MARKET_STALL
        // Oasis pool + wooden pier inside/near Rapan
        for (y in 16..18) for (x in 11..15) g[y][x] = TileType.OASIS
        g[16][12] = TileType.WOODEN_DOCK; g[16][13] = TileType.WOODEN_DOCK

        // Outside the gate: desert grove (cacti/palm trees), bones, dunes
        listOf(22 to 5, 25 to 17, 29 to 6, 30 to 16).forEach { (x, y) -> g[y][x] = TileType.CACTUS }
        listOf(21 to 4, 22 to 4, 28 to 18).forEach { (x, y) -> g[y][x] = TileType.TREE }
        listOf(24 to 8, 27 to 14).forEach { (x, y) -> g[y][x] = TileType.BONES }

        g[11][1] = TileType.PORTAL; g[11][2] = TileType.GRAND_GATE
        g[15][1] = TileType.PORTAL; g[15][2] = TileType.GRAND_GATE
        g[1][11] = TileType.PORTAL; g[2][11] = TileType.GRAND_GATE
        g[11][32] = TileType.PORTAL; g[11][31] = TileType.GRAND_GATE
        g[4][29] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.RAPAN,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(1, 11, ZoneId.SHARIA, 30, 11, "Gate to Sharia City", "Gerbang ke Kota Sharia"),
                ZonePortal(1, 15, ZoneId.RATAKIA, 30, 15, "Gate to Ratakia Citadel", "Gerbang ke Ratakia"),
                ZonePortal(11, 1, ZoneId.BEACH, 24, 13, "Gate to Azure Coast", "Gerbang ke Pantai Biru"),
                ZonePortal(32, 11, ZoneId.RIKARISU, 3, 11, "Gate to Rikarisu Bastion", "Gerbang ke Rikarisu")
            ),
            chests = listOf(ZoneChest("rapan_chest_1", 29, 4, "amulet_of_speed", 300)),
            monsterSpawns = listOf(
                Triple("assault_dog", 21, 7),
                Triple("terminate_boar", 24, 15),
                Triple("red_leaf_tiger", 27, 8),
                Triple("red_leaf_tiger", 29, 16),
                Triple("karentosaurus", 30, 12)
            ),
            doors = listOf(
                BuildingDoor("rapan_bazaar", 9, 6, "Rapan Grand Bazaar", "Gedung Bazar Rapan"),
                BuildingDoor("rapan_healer", 5, 14, "Oasis Healer House", "Rumah Tabib Oasis")
            )
        )
    }

    // -----------------------------------------------------
    // CITY 5: RIKARISU BASTION (Obsidian Keep + Demon Wastes)
    // -----------------------------------------------------
    private fun buildRikarisuMap(): ZoneMap {
        val w = 34; val h = 24
        val g = buildGrid(w, h, TileType.DEMON_GROUND)
        border(g, TileType.OBSIDIAN_WALL)

        // Bastion paved area inside gate (x<=16)
        for (y in 3..20) for (x in 3..16) g[y][x] = TileType.FORTRESS_FLOOR
        for (x in 2..31) g[11][x] = TileType.STONE_PATH

        // Obsidian wall + 1 Grand Gate at x=17
        for (y in 1 until h - 1) g[y][17] = TileType.OBSIDIAN_WALL
        g[11][17] = TileType.GRAND_GATE; g[12][17] = TileType.GRAND_GATE

        // Enterable Buildings inside Rikarisu:
        buildHouse(g, 7, 5, 5, 2)  // Rikarisu Obsidian Keep
        buildHouse(g, 4, 13, 4, 1) // Demon Hunter Barracks
        g[14][12] = TileType.MARKET_STALL; g[14][13] = TileType.MARKET_STALL
        g[5][4] = TileType.BANNER; g[5][14] = TileType.BANNER

        // Outside the gate: volcanic demon wilds
        listOf(21 to 6, 21 to 17, 27 to 6, 27 to 17).forEach { (x, y) -> g[y][x] = TileType.FIRE_CRACK }
        listOf(25 to 4, 26 to 4).forEach { (x, y) -> g[y][x] = TileType.DEMON_ALTAR }
        listOf(23 to 18, 24 to 18, 29 to 7).forEach { (x, y) -> g[y][x] = TileType.ROCK }

        g[11][1] = TileType.PORTAL; g[11][2] = TileType.GRAND_GATE
        g[11][32] = TileType.PORTAL; g[11][31] = TileType.GRAND_GATE
        g[4][29] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.RIKARISU,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(1, 11, ZoneId.RAPAN, 30, 11, "Gate to Rapan Oasis", "Gerbang ke Kota Rapan"),
                ZonePortal(32, 11, ZoneId.ROA, 3, 11, "Gate to Roa Fortress", "Gerbang ke Benteng Roa")
            ),
            chests = listOf(ZoneChest("rikarisu_chest_1", 29, 4, "demon_fragment", 450)),
            monsterSpawns = listOf(
                Triple("orc_warrior", 21, 8),
                Triple("dark_mage", 24, 15),
                Triple("iron_golem", 27, 8),
                Triple("red_dragon", 29, 14)
            ),
            doors = listOf(
                BuildingDoor("rikarisu_tower", 9, 6, "Rikarisu Obsidian Keep", "Menara Utama Rikarisu"),
                BuildingDoor("rikarisu_barracks", 5, 14, "Hunter Barracks", "Barak Pemburu Iblis")
            )
        )
    }

    // -----------------------------------------------------
    // CITY 6: ROA FORTRESS (Imperial Citadel + Final Battlefield)
    // -----------------------------------------------------
    private fun buildRoaMap(): ZoneMap {
        val w = 34; val h = 24
        val g = buildGrid(w, h, TileType.FORTRESS_FLOOR)
        border(g, TileType.FORTRESS_WALL)

        for (x in 2..31) g[11][x] = TileType.STONE_PATH
        for (y in 2..21) g[y][11] = TileType.STONE_PATH

        // Fortress Iron Wall + 1 Grand Gate at x=17
        for (y in 1 until h - 1) g[y][17] = TileType.FORTRESS_WALL
        g[11][17] = TileType.GRAND_GATE; g[12][17] = TileType.GRAND_GATE

        // Enterable Buildings inside Roa Fortress:
        buildHouse(g, 7, 5, 5, 2)  // Roa Throne Hall
        buildHouse(g, 4, 13, 4, 1) // Royal Armory
        g[14][12] = TileType.MARKET_STALL; g[14][13] = TileType.MARKET_STALL
        listOf(4 to 4, 14 to 4, 14 to 18, 20 to 4, 20 to 19).forEach { (x, y) -> g[y][x] = TileType.BANNER }
        listOf(16 to 6, 16 to 16, 22 to 5, 22 to 18).forEach { (x, y) -> g[y][x] = TileType.CANNON }

        g[11][1] = TileType.PORTAL; g[11][2] = TileType.GRAND_GATE
        g[4][29] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.ROA,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(1, 11, ZoneId.RIKARISU, 30, 11, "Gate to Rikarisu", "Gerbang ke Rikarisu")
            ),
            chests = listOf(ZoneChest("roa_chest_1", 29, 4, "holy_water", 600)),
            monsterSpawns = listOf(
                Triple("iron_golem", 22, 7),
                Triple("ancient_wyrm", 24, 16),
                Triple("laplace_fragment", 28, 11)
            ),
            doors = listOf(
                BuildingDoor("roa_citadel", 9, 6, "Roa Throne Hall", "Aula Takhta Roa"),
                BuildingDoor("roa_armory", 5, 14, "Royal Armory", "Gudang Senjata Kerajaan")
            )
        )
    }

    // -----------------------------------------------------
    // NEW BIOME 1: WHISPERING FOREST (Wolves, Goblins, Orcs)
    // -----------------------------------------------------
    private fun buildForestMap(): ZoneMap {
        val w = 34; val h = 24
        val g = buildGrid(w, h, TileType.FOREST_FLOOR)
        border(g, TileType.TREE)

        // Winding dirt trail across forest (including East branch to hidden Cave Ruins)
        for (x in 2..31) g[11][x] = TileType.DIRT_PATH
        for (y in 2..21) g[y][11] = TileType.DIRT_PATH
        for (x in 11..29) g[6][x] = TileType.DIRT_PATH
        for (y in 6..17) g[y][24] = TileType.DIRT_PATH

        // Forest stream & wooden bridge
        for (y in 1 until h - 1) g[y][17] = TileType.WATER
        g[11][17] = TileType.BRIDGE
        g[6][17] = TileType.BRIDGE

        // Tree groves, flowers, & boulder clusters
        listOf(
            4 to 4, 5 to 4, 6 to 5, 4 to 6, 8 to 8, 9 to 8,
            4 to 16, 5 to 17, 7 to 18, 14 to 14, 15 to 14, 14 to 15,
            20 to 3, 21 to 4, 25 to 19, 26 to 20, 30 to 18,
            20 to 16, 21 to 17, 27 to 18, 28 to 18, 29 to 17
        ).forEach { (x, y) -> g[y][x] = TileType.TREE }

        listOf(7 to 4, 13 to 9, 22 to 13, 26 to 8, 8 to 15).forEach { (x, y) -> g[y][x] = TileType.ROCK }
        listOf(9 to 13, 14 to 4, 21 to 9, 26 to 15).forEach { (x, y) -> g[y][x] = TileType.GRASS_FLOWER }

        // Hidden Ancient Cave & Ruins landmark (North-East Forest, guarded by Pendekar Tengkorak at 28,5)
        for (x in 27..31) g[2][x] = TileType.DUNGEON_WALL
        for (y in 3..4) {
            g[y][27] = TileType.DUNGEON_WALL
            g[y][31] = TileType.DUNGEON_WALL
            for (x in 28..30) g[y][x] = TileType.DUNGEON_FLOOR
        }
        for (x in 28..30) g[5][x] = TileType.DUNGEON_FLOOR
        g[5][27] = TileType.TORCH
        g[5][31] = TileType.TORCH
        g[3][29] = TileType.PORTAL

        // Grand Gates connecting Forest <-> Ars, Sharia, Beach
        g[22][11] = TileType.PORTAL; g[21][11] = TileType.GRAND_GATE
        g[11][32] = TileType.PORTAL; g[11][31] = TileType.GRAND_GATE
        g[11][1] = TileType.PORTAL; g[11][2] = TileType.GRAND_GATE

        g[4][26] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.FOREST,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(11, 22, ZoneId.ARS, 11, 3, "Gate to Ars Village", "Gerbang ke Desa Ars"),
                ZonePortal(32, 11, ZoneId.SHARIA, 3, 15, "Gate to Sharia City", "Gerbang ke Kota Sharia"),
                ZonePortal(1, 11, ZoneId.BEACH, 30, 11, "Gate to Azure Coast", "Gerbang ke Pantai Biru"),
                ZonePortal(29, 3, ZoneId.ENDLESS_DUNGEON, 4, 11, "Cave Ruins: Endless Dungeon", "Goa Reruntuhan: Endless Dungeon")
            ),
            chests = listOf(ZoneChest("forest_chest_1", 26, 4, "hunters_bow", 160)),
            monsterSpawns = listOf(
                Triple("forest_wolf", 7, 6),
                Triple("forest_wolf", 14, 18),
                Triple("goblin", 20, 8),
                Triple("goblin", 22, 15),
                Triple("orc_warrior", 27, 10),
                Triple("orc_warrior", 28, 15)
            )
        )
    }

    // -----------------------------------------------------
    // FASE 11: ENDLESS DUNGEON (INFINITE SCALING LABYRINTH)
    // -----------------------------------------------------
    private fun buildEndlessDungeonMap(): ZoneMap {
        val w = 34; val h = 24
        val g = buildGrid(w, h, TileType.DUNGEON_FLOOR)
        border(g, TileType.DUNGEON_WALL)

        // Four symmetric stone chamber pillars with flanking torches
        listOf(
            9 to 6, 9 to 7, 9 to 16, 9 to 17,
            24 to 6, 24 to 7, 24 to 16, 24 to 17
        ).forEach { (x, y) -> g[y][x] = TileType.DUNGEON_WALL }

        listOf(
            3 to 9, 3 to 13, 10 to 6, 10 to 17,
            23 to 6, 23 to 17, 30 to 9, 30 to 13,
            16 to 2, 16 to 21
        ).forEach { (x, y) -> g[y][x] = TileType.TORCH }

        listOf(6 to 4, 27 to 4, 6 to 19, 27 to 19).forEach { (x, y) -> g[y][x] = TileType.BONES }
        listOf(14 to 9, 14 to 14, 20 to 9, 20 to 14).forEach { (x, y) -> g[y][x] = TileType.SPIKE_TRAP }

        // West Exit Portal back to Whispering Forest & East Ascent Stairs to Next Floor
        g[11][2] = TileType.PORTAL
        g[11][31] = TileType.STAIRS

        return ZoneMap(
            zoneId = ZoneId.ENDLESS_DUNGEON,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(2, 11, ZoneId.FOREST, 29, 5, "Exit to Whispering Forest", "Keluar ke Hutan Rimba")
            ),
            chests = emptyList(),
            monsterSpawns = emptyList()
        )
    }

    // -----------------------------------------------------
    // NEW BIOME 2: AZURE COAST / BEACH (Shoreline waves, Wooden Dock, Water Slimes)
    // -----------------------------------------------------
    private fun buildBeachMap(): ZoneMap {
        val w = 34; val h = 24
        val g = buildGrid(w, h, TileType.BEACH_SAND)
        // North & West borders: palm trees/grass
        for (x in 0 until w) g[0][x] = TileType.TREE
        for (y in 0 until h) g[y][0] = TileType.TREE

        // Grassy coastal bluff on north-west
        for (y in 1..10) {
            for (x in 1..16) g[y][x] = if ((x + y) % 5 == 0) TileType.GRASS_FLOWER else TileType.GRASS
        }
        // Dirt path from North Gate down to Wooden Dock
        for (y in 2..15) g[y][11] = TileType.DIRT_PATH
        for (x in 2..31) g[11][x] = TileType.DIRT_PATH

        // R2-style animated ocean waves on bottom & east shoreline!
        for (x in 1 until w) {
            g[16][x] = TileType.SHORELINE_WATER
            for (y in 17 until h) g[y][x] = TileType.WATER
        }
        for (y in 13..16) {
            g[y][33] = TileType.WATER
            g[y][32] = TileType.SHORELINE_WATER
        }

        // Wooden Pier / Dock extending into ocean (like R2 bottom-right!)
        for (y in 15..20) {
            g[y][16] = TileType.WOODEN_DOCK
            g[y][17] = TileType.WOODEN_DOCK
        }
        // Seaside camp table & stools (like R2 left side!)
        g[12][7] = TileType.TABLE_CHAIR
        listOf(4 to 4, 6 to 5, 14 to 4, 21 to 4, 28 to 5).forEach { (x, y) -> g[y][x] = TileType.TREE }
        listOf(8 to 14, 23 to 13, 27 to 8).forEach { (x, y) -> g[y][x] = TileType.ROCK }

        // Grand Gates connecting Beach <-> Ars, Forest, Rapan
        g[1][11] = TileType.PORTAL; g[2][11] = TileType.GRAND_GATE
        g[11][32] = TileType.PORTAL; g[11][31] = TileType.GRAND_GATE
        g[15][24] = TileType.PORTAL; g[14][24] = TileType.GRAND_GATE

        g[4][29] = TileType.CHEST_CLOSED

        return ZoneMap(
            zoneId = ZoneId.BEACH,
            width = w, height = h, tiles = g,
            portals = listOf(
                ZonePortal(11, 1, ZoneId.ARS, 11, 20, "Gate to Ars Village", "Gerbang ke Desa Ars"),
                ZonePortal(32, 11, ZoneId.FOREST, 3, 11, "Gate to Whispering Forest", "Gerbang ke Hutan Rimba"),
                ZonePortal(24, 15, ZoneId.RAPAN, 11, 3, "Gate to Rapan Oasis", "Gerbang ke Kota Rapan")
            ),
            chests = listOf(ZoneChest("beach_chest_1", 29, 4, "fish_soup", 140)),
            monsterSpawns = listOf(
                Triple("water_slime", 19, 14),
                Triple("water_slime", 23, 15),
                Triple("water_slime", 28, 14),
                Triple("water_slime", 14, 14),
                Triple("slime", 7, 7),
                Triple("slime", 24, 7)
            )
        )
    }

    // -----------------------------------------------------
    // 13 ENTERABLE BUILDING INTERIORS (Exit door always at entrance!)
    // -----------------------------------------------------
    private fun makeInteriorBase(w: Int = 15, h: Int = 11): Array<Array<TileType>> {
        val g = buildGrid(w, h, TileType.INTERIOR_FLOOR)
        border(g, TileType.INTERIOR_WALL)
        // Central rug runner leading to exit door at bottom center (7, 9)
        for (y in 4..8) {
            g[y][6] = TileType.INTERIOR_RUG
            g[y][7] = TileType.INTERIOR_RUG
            g[y][8] = TileType.INTERIOR_RUG
        }
        g[h - 2][w / 2] = TileType.HOUSE_DOOR
        return g
    }

    private fun buildAllInteriors(): Map<String, InteriorMap> {
        val list = mutableListOf<InteriorMap>()

        // 1. Ars Smithy
        run {
            val g = makeInteriorBase()
            g[2][3] = TileType.ANVIL_FORGE; g[2][4] = TileType.ANVIL_FORGE
            g[5][2] = TileType.SHOP_COUNTER; g[5][3] = TileType.SHOP_COUNTER
            g[2][11] = TileType.TORCH; g[7][2] = TileType.TABLE_CHAIR
            list.add(InteriorMap("ars_smithy", "Bram's Smithy", "Bengkel Pandai Besi", 15, 11, g, 7, 9, 7, 8))
        }
        // 2. Ars Main Village Hall
        run {
            val g = makeInteriorBase()
            g[2][3] = TileType.BOOKSHELF; g[2][4] = TileType.BOOKSHELF; g[2][10] = TileType.BOOKSHELF; g[2][11] = TileType.BOOKSHELF
            g[2][7] = TileType.GUILD_EMBLEM
            g[5][3] = TileType.TABLE_CHAIR; g[5][11] = TileType.TABLE_CHAIR
            g[3][12] = TileType.CHEST_CLOSED
            list.add(InteriorMap("ars_main_hall", "Ars Village Hall", "Balai Desa Ars", 15, 11, g, 7, 9, 7, 8,
                chests = listOf(ZoneChest("ars_hall_chest", 12, 3, "iron_ore", 60))))
        }
        // 3. Ars Tavern
        run {
            val g = makeInteriorBase()
            g[3][3] = TileType.TABLE_CHAIR; g[3][11] = TileType.TABLE_CHAIR
            g[6][3] = TileType.TABLE_CHAIR; g[6][11] = TileType.BED
            g[2][6] = TileType.SHOP_COUNTER; g[2][8] = TileType.SHOP_COUNTER
            list.add(InteriorMap("ars_tavern", "Torin's Tavern", "Kedai Koki Torin", 15, 11, g, 7, 9, 7, 8))
        }
        // 4. Sharia Arcane Library
        run {
            val g = makeInteriorBase()
            for (x in 2..5) g[2][x] = TileType.BOOKSHELF
            for (x in 9..12) g[2][x] = TileType.BOOKSHELF
            g[4][3] = TileType.MAGIC_PILLAR; g[4][11] = TileType.MAGIC_PILLAR
            g[6][11] = TileType.SHOP_COUNTER
            list.add(InteriorMap("sharia_library", "Sharia Arcane Library", "Perpustakaan Sihir Sharia", 15, 11, g, 7, 9, 7, 8))
        }
        // 5. Sharia Main Guild Hall
        run {
            val g = makeInteriorBase()
            g[2][7] = TileType.GUILD_EMBLEM; g[2][6] = TileType.BANNER; g[2][8] = TileType.BANNER
            g[3][3] = TileType.MAGIC_PILLAR; g[3][11] = TileType.MAGIC_PILLAR
            g[5][3] = TileType.TABLE_CHAIR; g[3][12] = TileType.CHEST_CLOSED
            list.add(InteriorMap("sharia_guild_hall", "Sharia Guild Hall", "Aula Utama Guild Sharia", 15, 11, g, 7, 9, 7, 8,
                chests = listOf(ZoneChest("sharia_hall_chest", 12, 3, "magic_scroll", 100))))
        }
        // 6. Ratakia Main Sanctum
        run {
            val g = makeInteriorBase()
            g[2][3] = TileType.TORCH; g[2][11] = TileType.TORCH
            g[4][4] = TileType.MAGIC_PILLAR; g[4][10] = TileType.MAGIC_PILLAR
            g[3][12] = TileType.CHEST_CLOSED
            list.add(InteriorMap("ratakia_sanctum", "Ratakia Sanctum", "Kuil Utama Ratakia", 15, 11, g, 7, 9, 7, 8,
                chests = listOf(ZoneChest("ratakia_hall_chest", 12, 3, "antidote", 110))))
        }
        // 7. Ratakia Supply Outpost
        run {
            val g = makeInteriorBase()
            g[2][3] = TileType.BED; g[2][4] = TileType.BED; g[5][11] = TileType.TABLE_CHAIR
            g[3][12] = TileType.CHEST_CLOSED
            list.add(InteriorMap("ratakia_outpost", "Ratakia Supply House", "Pos Bekal Ratakia", 15, 11, g, 7, 9, 7, 8,
                chests = listOf(ZoneChest("ratakia_supply_chest", 12, 3, "health_potion", 90))))
        }
        // 8. Rapan Grand Bazaar Hall
        run {
            val g = makeInteriorBase()
            g[2][3] = TileType.SHOP_COUNTER; g[2][4] = TileType.SHOP_COUNTER
            g[2][10] = TileType.SHOP_COUNTER; g[2][11] = TileType.SHOP_COUNTER
            g[5][3] = TileType.TABLE_CHAIR; g[3][12] = TileType.CHEST_CLOSED
            list.add(InteriorMap("rapan_bazaar", "Rapan Grand Bazaar", "Gedung Bazar Rapan", 15, 11, g, 7, 9, 7, 8,
                chests = listOf(ZoneChest("rapan_hall_chest", 12, 3, "stamina_potion", 140))))
        }
        // 9. Rapan Oasis Healer House
        run {
            val g = makeInteriorBase()
            g[2][3] = TileType.BED; g[2][11] = TileType.BED; g[5][4] = TileType.TABLE_CHAIR
            g[3][12] = TileType.CHEST_CLOSED
            list.add(InteriorMap("rapan_healer", "Oasis Healer House", "Rumah Tabib Oasis", 15, 11, g, 7, 9, 7, 8,
                chests = listOf(ZoneChest("rapan_healer_chest", 12, 3, "elixir", 120))))
        }
        // 10. Rikarisu Obsidian Keep
        run {
            val g = makeInteriorBase()
            g[2][7] = TileType.DEMON_ALTAR; g[2][3] = TileType.BOOKSHELF; g[2][11] = TileType.BOOKSHELF
            g[3][12] = TileType.CHEST_CLOSED
            list.add(InteriorMap("rikarisu_tower", "Rikarisu Keep", "Menara Utama Rikarisu", 15, 11, g, 7, 9, 7, 8,
                chests = listOf(ZoneChest("rikarisu_keep_chest", 12, 3, "magic_stone", 200))))
        }
        // 11. Rikarisu Hunter Barracks
        run {
            val g = makeInteriorBase()
            g[2][3] = TileType.BED; g[2][11] = TileType.ANVIL_FORGE; g[5][3] = TileType.TABLE_CHAIR
            list.add(InteriorMap("rikarisu_barracks", "Hunter Barracks", "Barak Pemburu Iblis", 15, 11, g, 7, 9, 7, 8))
        }
        // 12. Roa Citadel Throne Hall
        run {
            val g = makeInteriorBase()
            g[2][6] = TileType.BANNER; g[2][7] = TileType.GUILD_EMBLEM; g[2][8] = TileType.BANNER
            g[4][3] = TileType.MAGIC_PILLAR; g[4][11] = TileType.MAGIC_PILLAR
            g[3][12] = TileType.CHEST_CLOSED
            list.add(InteriorMap("roa_citadel", "Roa Throne Hall", "Aula Takhta Roa", 15, 11, g, 7, 9, 7, 8,
                chests = listOf(ZoneChest("roa_throne_chest", 12, 3, "elixir", 300))))
        }
        // 13. Roa Royal Armory
        run {
            val g = makeInteriorBase()
            g[2][3] = TileType.ANVIL_FORGE; g[2][11] = TileType.ANVIL_FORGE
            g[5][3] = TileType.SHOP_COUNTER; g[3][12] = TileType.CHEST_CLOSED
            list.add(InteriorMap("roa_armory", "Royal Armory", "Gudang Senjata Kerajaan", 15, 11, g, 7, 9, 7, 8,
                chests = listOf(ZoneChest("roa_armory_chest", 12, 3, "steel_ingot", 240))))
        }

        return list.associateBy { it.buildingId }
    }
}
