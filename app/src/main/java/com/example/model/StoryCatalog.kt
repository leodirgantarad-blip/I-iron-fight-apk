package com.example.model

/**
 * FASE 10: Chapter Cutscenes (R4 Narrative Scans) & Branching NPC Dialogue Trees.
 * Saved storyFlags modify both NPC follow-up dialogues and subsequent quest outcomes.
 */
object StoryCatalog {

    val chapterCutscenes: Map<Int, ChapterCutscene> = mapOf(
        1 to ChapterCutscene(
            chapter = 1,
            titleEn = "CHAPTER 1: DAWN OVER ARS VALLEY",
            titleId = "BAB 1: FAJAR DI LEMBAH ARS",
            subtitleEn = "The Calm Before the Golden Blade",
            subtitleId = "Ketenangan Sebelum Pedang Emas",
            slides = listOf(
                CutsceneSlide(
                    sceneKey = "ch1_dawn",
                    speakerEn = "Chronicle of Sharia",
                    speakerId = "Kronik Kerajaan Sharia",
                    narrationEn = "For ten peaceful summers, Ars Village stood beneath warm golden skies—yet beyond Whispering Forest, ancient embers stir.",
                    narrationId = "Selama sepuluh musim damai, Desa Ars berdiri di bawah langit emas—namun di balik Hutan Rimba, bara kuno mulai menyala."
                ),
                CutsceneSlide(
                    sceneKey = "ch1_knight",
                    speakerEn = "Rumors on the Wind",
                    speakerId = "Kabar dari Timur",
                    narrationEn = "Scouts speak of Ksatria Tengkorak Emas—a towering golden-armored champion whose crimson blade casts shadows toward Sharia.",
                    narrationId = "Para pengintai membicarakan Ksatria Tengkorak Emas—ksatria berzirah emas dengan jubah merah dan pedang raksasa yang membayangi Sharia."
                ),
                CutsceneSlide(
                    sceneKey = "ch1_call",
                    speakerEn = "Your Journey Begins",
                    speakerId = "Langkah Pertama Pahlawan",
                    narrationEn = "Monsters creep toward the Grand Gate of Ars. Speak with Elin and the villagers—every choice you make echoes through the war ahead.",
                    narrationId = "Monster mulai mendekati Gerbang Besar Ars. Temui Elin dan warga desa—setiap pilihanmu akan memengaruhi misi di depan."
                )
            )
        ),
        2 to ChapterCutscene(
            chapter = 2,
            titleEn = "CHAPTER 2: WALLS OF SHARIA CAPITAL",
            titleId = "BAB 2: GERBANG IBUKOTA SHARIA",
            subtitleEn = "Steel, Starlight, and Whispered Schemes",
            subtitleId = "Baja, Cahaya Bintang, dan Bisikan Perang",
            slides = listOf(
                CutsceneSlide(
                    sceneKey = "ch2_capital",
                    speakerEn = "Royal Envoy",
                    speakerId = "Utusan Ibukota",
                    narrationEn = "Sharia rises in marble and arcane runes, yet Goblin raiders and Orc patrols tighten their grip on the outer trade roads.",
                    narrationId = "Ibukota Sharia berdiri megah dengan menara sihir, namun Perampok Goblin dan Orc mulai mengepung jalur dagang di luar gerbang."
                ),
                CutsceneSlide(
                    sceneKey = "ch2_council",
                    speakerEn = "Guild Council",
                    speakerId = "Dewan Guild Sharia",
                    narrationEn = "Commander Vance awaits your tactical counsel at the Guild Hall, while Elf Alchemist Lyra seeks fierce Orc specimens.",
                    narrationId = "Komandan Vance menantikan pilihan strategimu di Aula Guild, sementara Alkemis Elf Lyra meneliti ancaman Orc Rimba."
                )
            )
        ),
        3 to ChapterCutscene(
            chapter = 3,
            titleEn = "CHAPTER 3: THE GOLDEN SKULL KNIGHT",
            titleId = "BAB 3: KSATRIA TENGKORAK EMAS",
            subtitleEn = "Gal Farion atop Ratakia Sanctum",
            subtitleId = "Gal Farion di Puncak Kuil Ratakia",
            slides = listOf(
                CutsceneSlide(
                    sceneKey = "ch3_boss_r4",
                    speakerEn = "Ksatria Tengkorak Emas",
                    speakerId = "Ksatria Tengkorak Emas",
                    narrationEn = "Amid roaring orange flames and black mountain ridges, Gal Farion turns his glowing crimson gaze behind a golden beaked helm.",
                    narrationId = "Di tengah kobaran api oranye dan siluet gunung hitam, Ksatria Tengkorak Emas menatap tajam dengan mata merah menyala di balik helm paruh emas."
                ),
                CutsceneSlide(
                    sceneKey = "ch3_trial",
                    speakerEn = "Warden Korin",
                    speakerId = "Penjaga Iblis Korin",
                    narrationEn = "To pierce Ratakia Citadel and cross Rapan Dunes, forge alliances carefully—trust or caution decides the aid you receive.",
                    narrationId = "Untuk menembus Benteng Ratakia dan Gurun Rapan, tentukan sikapmu terhadap para penjaga kuno—aliansi menentukan hadiah misimu."
                )
            )
        ),
        4 to ChapterCutscene(
            chapter = 4,
            titleEn = "CHAPTER 4: ASHES OF RIKARISU & ROA",
            titleId = "BAB 4: BARA RIKARISU & BENTENG ROA",
            subtitleEn = "The Shattered Horizon",
            subtitleId = "Cakrawala yang Retak",
            slides = listOf(
                CutsceneSlide(
                    sceneKey = "ch4_horizon",
                    speakerEn = "Frontline Chronicle",
                    speakerId = "Kronik Garis Depan",
                    narrationEn = "Obsidian fractures split the sky above Rikarisu and Roa Fortress. Red Dragons wheel overhead as Laplace Fragment awakens.",
                    narrationId = "Retakan obsidian membelah langit di atas Rikarisu dan Benteng Roa. Naga Merah berputar mengawal kebangkitan Pecahan Laplace."
                ),
                CutsceneSlide(
                    sceneKey = "ch4_finale",
                    speakerEn = "Marshal Dain",
                    speakerId = "Marsekal Dain",
                    narrationEn = "Every promise made since Ars Village now converges. Hunt the dragons of Rikarisu or strike straight at Roa Citadel!",
                    narrationId = "Seluruh janji sejak Desa Ars kini bermuara di sini. Tumbangkan Naga Merah atau hantam Pecahan Laplace di Benteng Roa!"
                )
            )
        )
    )

    val dialogueTrees: Map<String, NpcDialogueTree> = mapOf(
        // 1. Elin (Ars Main Quest + Stance Choice affecting q_ars_slimes & q_roa_finale)
        "village_girl" to NpcDialogueTree(
            npcId = "village_girl",
            entryResolver = { flags, quests ->
                val q = quests["q_ars_slimes"]
                when {
                    q?.completed == true -> "completed"
                    q != null && q.accepted && q.kills >= (GameCatalog.questMap["q_ars_slimes"]?.targetCount ?: 4) -> "ready_turnin"
                    q != null && q.accepted -> if (flags["ars_stance"] == "mercenary") "active_mercenary" else "active_heroic"
                    else -> "intro"
                }
            },
            nodes = mapOf(
                "intro" to DialogueNode(
                    id = "intro",
                    textEn = "Welcome to Ars Village! Green Slimes crept past the eastern Grand Gate toward our crops. Why will you step up to fight them?",
                    textId = "Selamat datang di Desa Ars! Slime Hijau merayap melewati Gerbang Timur ke ladang kami. Bagaimana sikapmu menghadapi tugas ini?",
                    choices = listOf(
                        DialogueChoice(
                            id = "elin_heroic",
                            labelEn = "\"I will protect Ars with honor!\" (Heroic Oath: +XP & Potion reward)",
                            labelId = "\"Aku lindungi Ars demi kehormatan!\" (Janji Pahlawan: Bonus XP & Ramuan)",
                            nextNodeId = "accepted_heroic",
                            setFlagKey = "ars_stance",
                            setFlagValue = "heroic",
                            acceptQuestId = "q_ars_slimes",
                            grantItemId = "bread"
                        ),
                        DialogueChoice(
                            id = "elin_mercenary",
                            labelEn = "\"Raise the bounty Gold first.\" (Mercenary Pact: +80 Gold reward)",
                            labelId = "\"Tambahkan bayaran Gold dulu.\" (Kesepakatan Bayaran: Bonus +80 Gold)",
                            nextNodeId = "accepted_mercenary",
                            setFlagKey = "ars_stance",
                            setFlagValue = "mercenary",
                            acceptQuestId = "q_ars_slimes"
                        ),
                        DialogueChoice(
                            id = "elin_clue",
                            labelEn = "\"Wait—where are the Slimes coming from?\"",
                            labelId = "\"Tunggu—dari mana asal Slime itu?\"",
                            nextNodeId = "clue_forest",
                            setFlagKey = "ars_clue",
                            setFlagValue = "forest_source"
                        )
                    )
                ),
                "clue_forest" to DialogueNode(
                    id = "clue_forest",
                    textEn = "Travelers say a chill wind blows from Whispering Forest north of the gate. Still, clearing 4 Slimes first will keep the gate road safe!",
                    textId = "Para pengelana bilang angin aneh bertiup dari Hutan Rimba di utara gerbang. Membersihkan 4 Slime di luar gerbang akan mengamankan jalur!",
                    choices = listOf(
                        DialogueChoice(
                            id = "elin_clue_heroic",
                            labelEn = "\"Count on me—for Ars!\" (Heroic Oath: +XP & Potion)",
                            labelId = "\"Serahkan padaku demi Ars!\" (Janji Pahlawan: Bonus XP & Ramuan)",
                            nextNodeId = "accepted_heroic",
                            setFlagKey = "ars_stance",
                            setFlagValue = "heroic",
                            acceptQuestId = "q_ars_slimes",
                            grantItemId = "bread"
                        ),
                        DialogueChoice(
                            id = "elin_clue_merc",
                            labelEn = "\"Then pay me extra for the risk.\" (+80 Gold on clear)",
                            labelId = "\"Kalau berbahaya, naikkan bayarannya.\" (+80 Gold saat selesai)",
                            nextNodeId = "accepted_mercenary",
                            setFlagKey = "ars_stance",
                            setFlagValue = "mercenary",
                            acceptQuestId = "q_ars_slimes"
                        )
                    )
                ),
                "accepted_heroic" to DialogueNode(
                    id = "accepted_heroic",
                    textEn = "Thank you! Take this warm bread for the road. Defeat 4 Green Slimes beyond the eastern Grand Gate, and Ars will honor your oath!",
                    textId = "Terima kasih! Bawa roti hangat ini sebagai bekal. Kalahkan 4 Slime Hijau di luar Gerbang Timur, dan Ars akan mengenang jasamu!"
                ),
                "accepted_mercenary" to DialogueNode(
                    id = "accepted_mercenary",
                    textEn = "Fair enough—our elders pledged an extra 80 Gold pouch from the harvest fund once you clear 4 Green Slimes outside the gate.",
                    textId = "Baiklah—tetua desa sepakat menambah 80 Gold dari dana panen begitu kau mengalahkan 4 Slime Hijau di luar gerbang."
                ),
                "active_heroic" to DialogueNode(
                    id = "active_heroic",
                    textEn = "We believe in your oath! Defeat 4 Green Slimes beyond the eastern Grand Gate, or talk to Peddler Jonas there for Wolf hunts too.",
                    textId = "Kami percaya pada janjimu! Kalahkan 4 Slime Hijau di luar Gerbang Timur, atau temui Pedagang Jonas di dekat gerbang untuk misi sampingan."
                ),
                "active_mercenary" to DialogueNode(
                    id = "active_mercenary",
                    textEn = "The 80 Gold bonus pouch is sealed and waiting—finish off those 4 Green Slimes outside the Grand Gate!",
                    textId = "Kantung bonus 80 Gold sudah disiapkan—selesaikan 4 Slime Hijau di luar Gerbang Besar!"
                ),
                "ready_turnin" to DialogueNode(
                    id = "ready_turnin",
                    textEn = "You cleared all 4 Green Slimes! Our crops are safe—thank you, brave warrior!"
                    ,
                    textId = "Kau mengalahkan 4 Slime Hijau! Ladang desa kembali aman—terima kasih banyak!"
                ),
                "completed" to DialogueNode(
                    id = "completed",
                    textEn = "Ars shines brighter thanks to you. Speak with Deren at the plaza whenever you're ready to ride toward Sharia Capital!",
                    textId = "Desa Ars lebih tenang berkat dirimu. Bicaralah dengan Deren di alun-alun bila kau siap berkuda ke Ibukota Sharia!"
                )
            )
        ),

        // 2. Peddler Jonas (Ch.1 Side Quest: q_ars_wolves + Shop branch)
        "merchant_ars_out" to NpcDialogueTree(
            npcId = "merchant_ars_out",
            entryResolver = { flags, quests ->
                val q = quests["q_ars_wolves"]
                when {
                    q?.completed == true -> "completed"
                    q?.accepted == true -> "active"
                    flags["ars_clue"] == "forest_source" -> "intro_clue"
                    else -> "intro"
                }
            },
            nodes = mapOf(
                "intro" to DialogueNode(
                    id = "intro",
                    textEn = "Heading beyond the Grand Gate? Forest Wolves have been stalking caravans along the Whispering Forest road!",
                    textId = "Mau melangkah keluar Gerbang Besar? Serigala Hutan mulai mengintai karavan di jalur Hutan Rimba!",
                    choices = listOf(
                        DialogueChoice(
                            id = "jonas_accept_side",
                            labelEn = "Accept Side Quest: Hunt 3 Forest Wolves",
                            labelId = "Terima Misi Sampingan: Buru 3 Serigala Hutan",
                            nextNodeId = "accepted",
                            acceptQuestId = "q_ars_wolves"
                        ),
                        DialogueChoice(
                            id = "jonas_shop",
                            labelEn = "Browse Gate Shop",
                            labelId = "Buka Toko Gerbang",
                            openShop = true
                        )
                    )
                ),
                "intro_clue" to DialogueNode(
                    id = "intro_clue",
                    textEn = "So Elin told you about the wind from Whispering Forest? Forest Wolves are howling louder every hour—care to thin their pack?",
                    textId = "Elin sudah cerita soal angin dari Hutan Rimba? Kawanan Serigala Hutan makin beringas—mau bantu mengurangi jumlahnya?",
                    choices = listOf(
                        DialogueChoice(
                            id = "jonas_clue_accept",
                            labelEn = "Accept Side Quest (+15G Trail Tip & Wolf Hunt)",
                            labelId = "Terima Misi Sampingan (+15G Bekal & Buru Serigala)",
                            nextNodeId = "accepted",
                            acceptQuestId = "q_ars_wolves",
                            grantGold = 15
                        ),
                        DialogueChoice(
                            id = "jonas_clue_shop",
                            labelEn = "Open Shop",
                            labelId = "Buka Toko",
                            openShop = true
                        )
                    )
                ),
                "accepted" to DialogueNode(
                    id = "accepted",
                    textEn = "Good hunting! Defeat 3 Forest Wolves in Whispering Forest or Ars outskirts and return to me for your Hunter's Bow reward.",
                    textId = "Selamat berburu! Kalahkan 3 Serigala Hutan di Hutan Rimba atau pinggiran Ars lalu lapor padaku untuk hadiah Busur Pemburu."
                ),
                "active" to DialogueNode(
                    id = "active",
                    textEn = "Track down 3 Forest Wolves along the northern trail—check my supplies anytime if you run low on potions!",
                    textId = "Kejar 3 Serigala Hutan di jalur utara—mampir ke tokoku kapan saja bila butuh ramuan!"
                ),
                "completed" to DialogueNode(
                    id = "completed",
                    textEn = "The trade caravan can breathe easily now. May that Hunter's Bow serve you well!",
                    textId = "Karavan dagang kini bisa lewat dengan tenang. Semoga Busur Pemburu itu berguna!"
                )
            )
        ),

        // 3. Old Fisher Marlon (Ch.1 Beach Side Quest + Shop)
        "beach_angler" to NpcDialogueTree(
            npcId = "beach_angler",
            entryResolver = { _, quests ->
                val q = quests["q_beach_slimes"]
                when {
                    q?.completed == true -> "completed"
                    q?.accepted == true -> "active"
                    else -> "intro"
                }
            },
            nodes = mapOf(
                "intro" to DialogueNode(
                    id = "intro",
                    textEn = "Azure Coast used to be quiet, yet Aqua Slimes have crowded my wooden pier! Help clear 3 of them?",
                    textId = "Pantai Biru biasanya tenang, tapi Slime Air Biru mulai memadati dermagaku! Mau bantu bersihkan 3 ekor?",
                    choices = listOf(
                        DialogueChoice(
                            id = "marlon_accept",
                            labelEn = "Accept Side Quest: Clear 3 Aqua Slimes",
                            labelId = "Terima Misi Sampingan: Kalahkan 3 Slime Air Biru",
                            nextNodeId = "accepted",
                            acceptQuestId = "q_beach_slimes"
                        ),
                        DialogueChoice(
                            id = "marlon_shop",
                            labelEn = "Open Pier Shop",
                            labelId = "Buka Toko Dermaga",
                            openShop = true
                        )
                    )
                ),
                "accepted" to DialogueNode(
                    id = "accepted",
                    textEn = "Splendid! Clear 3 Aqua Slimes along the shoreline and I'll treat you to hot Fish Soup and Gold!",
                    textId = "Mantap! Kalahkan 3 Slime Air Biru di garis pantai, nanti kuberi Sup Ikan hangat dan Gold!"
                ),
                "active" to DialogueNode(
                    id = "active",
                    textEn = "Watch the waves near the pier—3 Aqua Slimes shouldn't take long!",
                    textId = "Amati ombak di sekitar dermaga—3 Slime Air Biru cepat sekali dibereskan!"
                ),
                "completed" to DialogueNode(
                    id = "completed",
                    textEn = "Calm waves once more! Grab fresh Fish Soup anytime before dusk.",
                    textId = "Ombak kembali tenang! Mampir beli Sup Ikan kapan saja sebelum malam tiba."
                )
            )
        ),

        // 4. Commander Vance (Ch.2 Main Quest: Choice affects q_sharia_goblins AND q_ratakia_boss!)
        "guild_master" to NpcDialogueTree(
            npcId = "guild_master",
            entryResolver = { flags, quests ->
                val q = quests["q_sharia_goblins"]
                when {
                    q?.completed == true -> "completed"
                    q?.accepted == true -> "active"
                    flags["ars_stance"] == "heroic" -> "intro_heroic"
                    else -> "intro"
                }
            },
            nodes = mapOf(
                "intro_heroic" to DialogueNode(
                    id = "intro_heroic",
                    textEn = "Word of your selfless defense of Ars reached Sharia Guild Hall! Goblin Raiders block the eastern roads—which strategy do we adopt?",
                    textId = "Kabar pengabdianmu menjaga Desa Ars sudah sampai di Aula Guild Sharia! Perampok Goblin memblokir jalan timur—strategi apa yang kita ambil?",
                    choices = listOf(
                        DialogueChoice(
                            id = "vance_stealth_h",
                            labelEn = "Scout secret flank routes (Unlocks +100G & Agility Ring; +150G in Ch.3)",
                            labelId = "Intai jalur rahasia sayap (Bonus +100G & Cincin Kelincahan; +150G di Bab 3)",
                            nextNodeId = "accepted_stealth",
                            setFlagKey = "sharia_strategy",
                            setFlagValue = "stealth",
                            acceptQuestId = "q_sharia_goblins"
                        ),
                        DialogueChoice(
                            id = "vance_vanguard_h",
                            labelEn = "Lead a direct vanguard charge (Unlocks +120 XP & Tonic; +250 XP in Ch.3)",
                            labelId = "Pimpin serbuan garda depan (Bonus +120 XP & Ramuan; +250 XP di Bab 3)",
                            nextNodeId = "accepted_vanguard",
                            setFlagKey = "sharia_strategy",
                            setFlagValue = "vanguard",
                            acceptQuestId = "q_sharia_goblins",
                            grantItemId = "stamina_potion"
                        )
                    )
                ),
                "intro" to DialogueNode(
                    id = "intro",
                    textEn = "Sharia Guild Hall needs sharp blades. Goblin Raiders ambush travelers outside the gate—choose how we strike back:",
                    textId = "Aula Guild Sharia membutuhkan petualang tangguh. Perampok Goblin menghadang di luar gerbang—pilih taktik kita:",
                    choices = listOf(
                        DialogueChoice(
                            id = "vance_stealth",
                            labelEn = "Recon & flank ambushes (+100G & Agility Ring; +150G in Ch.3)",
                            labelId = "Pengintaian jalur rahasia (+100G & Cincin Kelincahan; +150G di Bab 3)",
                            nextNodeId = "accepted_stealth",
                            setFlagKey = "sharia_strategy",
                            setFlagValue = "stealth",
                            acceptQuestId = "q_sharia_goblins"
                        ),
                        DialogueChoice(
                            id = "vance_vanguard",
                            labelEn = "Frontline vanguard assault (+120 XP & Stamina Tonic; +250 XP in Ch.3)",
                            labelId = "Serbuan langsung garda depan (+120 XP & Stamina; +250 XP di Bab 3)",
                            nextNodeId = "accepted_vanguard",
                            setFlagKey = "sharia_strategy",
                            setFlagValue = "vanguard",
                            acceptQuestId = "q_sharia_goblins",
                            grantItemId = "stamina_potion"
                        )
                    )
                ),
                "accepted_stealth" to DialogueNode(
                    id = "accepted_stealth",
                    textEn = "Smart move. Strike 4 Goblin Raiders from cover—Lord Aldous will reward your scout intelligence in Ratakia as well.",
                    textId = "Pilihan cerdas. Kalahkan 4 Perampok Goblin—Raja Aldous juga akan menghargai laporan pengintaianmu saat menuju Ratakia."
                ),
                "accepted_vanguard" to DialogueNode(
                    id = "accepted_vanguard",
                    textEn = "Spoken like a true knight! Take that Stamina Tonic, crush 4 Goblin Raiders, and claim vanguard honors!",
                    textId = "Jiwa ksatria sejati! Bawa Ramuan Stamina ini, tumbangkan 4 Perampok Goblin, dan raih kehormatan garda depan!"
                ),
                "active" to DialogueNode(
                    id = "active",
                    textEn = "4 Goblin Raiders lurk outside Sharia Gate and in Whispering Forest. Clear them and report back!",
                    textId = "4 Perampok Goblin berkeliaran di luar Gerbang Sharia dan Hutan Rimba. Kalahkan mereka lalu kembali ke sini!"
                ),
                "completed" to DialogueNode(
                    id = "completed",
                    textEn = "The trade roads around Sharia are secure! Speak with Lord Aldous in the plaza for the Ratakia expedition.",
                    textId = "Jalur di sekitar Sharia kini aman! Temui Raja Aldous di alun-alun untuk misi menuju Ratakia."
                )
            )
        ),

        // 5. Lyra (Ch.2 Side Quest: Orc Warrior + Alchemy Shop & Craft)
        "alchemist" to NpcDialogueTree(
            npcId = "alchemist",
            entryResolver = { _, quests ->
                val q = quests["q_sharia_orcs"]
                when {
                    q?.completed == true -> "completed"
                    q?.accepted == true -> "active"
                    else -> "intro"
                }
            },
            nodes = mapOf(
                "intro" to DialogueNode(
                    id = "intro",
                    textEn = "Starlight bless you, traveler. Orc Warriors in Whispering Forest carry corrupted cores—defeat 3 so I can refine purer elixirs.",
                    textId = "Cahaya bintang menyertaimu. Prajurit Orc di Hutan Rimba membawa energi gelap—kalahkan 3 Orc agar aku bisa meneliti penawarnya.",
                    choices = listOf(
                        DialogueChoice(
                            id = "lyra_accept_side",
                            labelEn = "Accept Side Quest: Defeat 3 Orc Warriors",
                            labelId = "Terima Misi Sampingan: Kalahkan 3 Prajurit Orc",
                            nextNodeId = "accepted",
                            acceptQuestId = "q_sharia_orcs"
                        ),
                        DialogueChoice(
                            id = "lyra_shop",
                            labelEn = "Browse Alchemy Shop",
                            labelId = "Buka Toko Alkimia",
                            openShop = true
                        ),
                        DialogueChoice(
                            id = "lyra_craft",
                            labelEn = "Use Alchemy Lab",
                            labelId = "Gunakan Lab Alkimia",
                            openCrafting = true
                        )
                    )
                ),
                "accepted" to DialogueNode(
                    id = "accepted",
                    textEn = "Elven gratitude upon you! Clear 3 Orc Warriors in Whispering Forest and return for mana rewards.",
                    textId = "Terima kasih dari bangsa Elf! Kalahkan 3 Prajurit Orc di Hutan Rimba lalu kembali kemari."
                ),
                "active" to DialogueNode(
                    id = "active",
                    textEn = "Orc Warriors roam deep inside Whispering Forest. Feel free to brew potions or browse my shelves anytime.",
                    textId = "Prajurit Orc berkeliaran di bagian dalam Hutan Rimba. Gunakan Lab Alkimia atau tokoku kapan saja."
                ),
                "completed" to DialogueNode(
                    id = "completed",
                    textEn = "Splendid mana purity! My Alchemy Lab and shelves remain open whenever you need potions.",
                    textId = "Kemurnian mana yang luar biasa! Lab Alkimia dan tokoku selalu terbuka untukmu."
                )
            )
        ),

        // 6. Warden Korin (Ratakia Sanctum — Demon Trust Choice affecting q_ratakia_boss & q_roa_finale!)
        "ratakia_keeper" to NpcDialogueTree(
            npcId = "ratakia_keeper",
            entryResolver = { flags, _ ->
                when (flags["korin_trust"]) {
                    "allied" -> "allied_done"
                    "cautious" -> "cautious_done"
                    else -> "intro"
                }
            },
            nodes = mapOf(
                "intro" to DialogueNode(
                    id = "intro",
                    textEn = "Not all Demon-kin serve darkness. My horns swear oath to seal Gal Farion—Ksatria Tengkorak Emas. Do you trust a Demon guardian beside you?",
                    textId = "Tak semua bangsa Iblis mengabdi pada kegelapan. Aku bersumpah menahan Ksatria Tengkorak Emas Gal Farion. Apakah kau percaya pada penjaga Iblis?",
                    choices = listOf(
                        DialogueChoice(
                            id = "korin_trust_yes",
                            labelEn = "\"Honor knows no race. Let's ally!\" (+1 Elixir & +200G Ch.3 Boss bonus)",
                            labelId = "\"Kehormatan tak memandang ras. Mari bersekutu!\" (+1 Eliksir & Bonus +200G Bab 3)",
                            nextNodeId = "allied_done",
                            setFlagKey = "korin_trust",
                            setFlagValue = "allied",
                            grantItemId = "elixir"
                        ),
                        DialogueChoice(
                            id = "korin_trust_no",
                            labelEn = "\"Stay back—I fight alone first.\" (+1 Antidote)",
                            labelId = "\"Tetap jaga jarak—aku bertarung sendiri dulu.\" (+1 Penawar Racun)",
                            nextNodeId = "cautious_done",
                            setFlagKey = "korin_trust",
                            setFlagValue = "cautious",
                            grantItemId = "antidote"
                        ),
                        DialogueChoice(
                            id = "korin_shop",
                            labelEn = "Browse Sanctum Armory",
                            labelId = "Buka Toko Kuil",
                            openShop = true
                        )
                    )
                ),
                "allied_done" to DialogueNode(
                    id = "allied_done",
                    textEn = "Our pact stands firm! When Gal Farion falls, Ratakia's treasury unlocks an extra 200 Gold and Elixir—and Roa will honor true unity.",
                    textId = "Aliansi kita kokoh! Bila Gal Farion tumbang, Kuil Ratakia menambah 200 Gold & Eliksir—dan Benteng Roa kelak membalas kesetiaanmu."
                ),
                "cautious_done" to DialogueNode(
                    id = "cautious_done",
                    textEn = "I respect caution in battle. Guard yourself against Gal Farion's crimson greatsword outside the Sanctum.",
                    textId = "Aku menghargai kewaspadaanmu. Waspadai pedang besar merah Ksatria Tengkorak Emas di luar Kuil."
                )
            )
        ),

        // 7. Vex the Hunter (Ch.4 Rikarisu Side Quest: q_rikarisu_dragons)
        "rikarisu_broker" to NpcDialogueTree(
            npcId = "rikarisu_broker",
            entryResolver = { _, quests ->
                val q = quests["q_rikarisu_dragons"]
                when {
                    q?.completed == true -> "completed"
                    q?.accepted == true -> "active"
                    else -> "intro"
                }
            },
            nodes = mapOf(
                "intro" to DialogueNode(
                    id = "intro",
                    textEn = "Horn and claw, flame against flame! Red Dragons circle Obsidian Keep—slay 2 to break their siege before marching to Roa.",
                    textId = "Tanduk dan cakar, api lawan api! Naga Merah mengitari Menara Obsidian—tumbangkan 2 ekor sebelum kau menyerbu Benteng Roa.",
                    choices = listOf(
                        DialogueChoice(
                            id = "vex_accept_side",
                            labelEn = "Accept Side Quest: Slay 2 Red Dragons",
                            labelId = "Terima Misi Sampingan: Kalahkan 2 Naga Merah",
                            nextNodeId = "accepted",
                            acceptQuestId = "q_rikarisu_dragons"
                        ),
                        DialogueChoice(
                            id = "vex_shop",
                            labelEn = "Browse Obsidian Armory",
                            labelId = "Buka Toko Obsidian",
                            openShop = true
                        )
                    )
                ),
                "accepted" to DialogueNode(
                    id = "accepted",
                    textEn = "True Demon-hunter grit! Bring down 2 Red Dragons outside Rikarisu Keep for a Flame Sword prize.",
                    textId = "Semangat pemburu sejati! Tumbangkan 2 Naga Merah di luar Menara Rikarisu untuk hadiah Pedang Api."
                ),
                "active" to DialogueNode(
                    id = "active",
                    textEn = "Watch the dragon's fire windup before dodging! Clear 2 Red Dragons and return.",
                    textId = "Amati ancang-ancang napas api Naga Merah sebelum dodge! Kalahkan 2 Naga lalu kembali."
                ),
                "completed" to DialogueNode(
                    id = "completed",
                    textEn = "The Obsidian skies belong to the bold now. Carry that Flame Sword into Roa Fortress!",
                    textId = "Langit Obsidian kini takluk padamu. Bawa Pedang Api itu menembus Benteng Roa!"
                )
            )
        ),

        // 8. Easter Egg NPC: Pendekar Tengkorak (Whispering Forest Cave Ruins)
        "pendekar_tengkorak" to NpcDialogueTree(
            npcId = "pendekar_tengkorak",
            entryResolver = { _, _ -> "intro" },
            nodes = mapOf(
                "intro" to DialogueNode(
                    id = "intro",
                    textEn = "Clack... You stepped off the forest trail to find my hidden Cave Ruins. Beyond lies the Endless Dungeon—each floor grows deadlier yet drops rarer relics. You may retreat anytime!",
                    textId = "Klak... Pengelana pemberani telah menemukan Goa Reruntuhan tersembunyi di Hutan Rimba! Di balik portal ini ada Endless Dungeon: tiap lantai makin sulit, peluang loot langka makin tinggi, dan kau bisa keluar kapan saja.",
                    choices = listOf(
                        DialogueChoice(
                            id = "skull_resume_dungeon",
                            labelEn = "Resume Endless Dungeon",
                            labelId = "Lanjutkan Endless Dungeon",
                            dungeonAction = EndlessDungeonHelper.ACTION_RESUME_FLOOR
                        ),
                        DialogueChoice(
                            id = "skull_enter_floor1",
                            labelEn = "Challenge From Floor 1",
                            labelId = "Mulai dari Lantai 1",
                            dungeonAction = EndlessDungeonHelper.ACTION_ENTER_FLOOR_1
                        ),
                        DialogueChoice(
                            id = "skull_lore",
                            labelEn = "Ask About These Ruins",
                            labelId = "Tanya Soal Goa Reruntuhan",
                            nextNodeId = "lore",
                            setFlagKey = "met_pendekar_tengkorak",
                            setFlagValue = "true"
                        )
                    )
                ),
                "lore" to DialogueNode(
                    id = "lore",
                    textEn = "Once I guarded Sharia's forbidden vaults before the Calamity shattered my flesh. Now my bones test warriors in this infinite labyrinth—reach deeper floors to claim Mythic steel and eternal glory!",
                    textId = "Dahulu aku penjaga brankas rahasia Kerajaan Sharia sebelum Malapetaka menghancurkan ragaku. Kini tulangku menguji petualang di labirin tak berujung ini—capai lantai terdalam demi pusaka langka!",
                    choices = listOf(
                        DialogueChoice(
                            id = "skull_lore_resume",
                            labelEn = "Enter / Resume Dungeon",
                            labelId = "Masuk / Lanjutkan Dungeon",
                            dungeonAction = EndlessDungeonHelper.ACTION_RESUME_FLOOR
                        ),
                        DialogueChoice(
                            id = "skull_lore_floor1",
                            labelEn = "Start Fresh (Floor 1)",
                            labelId = "Ulang dari Lantai 1",
                            dungeonAction = EndlessDungeonHelper.ACTION_ENTER_FLOOR_1
                        )
                    )
                )
            )
        )
    )
}
