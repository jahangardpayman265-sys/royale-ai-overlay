package com.example.royaleoverlay.data

enum class CardRole {
    WIN_CONDITION,
    SUPPORT,
    SWARM,
    SPELL,
    BUILDING,
    CYCLE,
    CHAMPION
}

data class RoyaleCardDef(
    val id: String,
    val name: String,
    val elixirCost: Int,
    val role: CardRole,
    val hasEvolution: Boolean = false,
    val isChampion: Boolean = false,
    val abilityCost: Int = 0,
    val basePriority: Int = 50
)

object RoyaleCatalog {

    val allCards: List<RoyaleCardDef> = listOf(
        // 1-Elixir Cycle & Swarm
        RoyaleCardDef("skeletons", "Skeletons", 1, CardRole.CYCLE, hasEvolution = true, basePriority = 48),
        RoyaleCardDef("ice_spirit", "Ice Spirit", 1, CardRole.CYCLE, hasEvolution = true, basePriority = 52),
        RoyaleCardDef("fire_spirit", "Fire Spirit", 1, CardRole.CYCLE, basePriority = 50),
        RoyaleCardDef("electro_spirit", "Electro Spirit", 1, CardRole.CYCLE, basePriority = 51),
        RoyaleCardDef("heal_spirit", "Heal Spirit", 1, CardRole.CYCLE, basePriority = 46),

        // 2-Elixir Cards
        RoyaleCardDef("zap", "Zap", 2, CardRole.SPELL, hasEvolution = true, basePriority = 58),
        RoyaleCardDef("the_log", "The Log", 2, CardRole.SPELL, basePriority = 62),
        RoyaleCardDef("barbarian_barrel", "Barbarian Barrel", 2, CardRole.SPELL, basePriority = 56),
        RoyaleCardDef("giant_snowball", "Giant Snowball", 2, CardRole.SPELL, hasEvolution = true, basePriority = 54),
        RoyaleCardDef("rage", "Rage", 2, CardRole.SPELL, hasEvolution = true, basePriority = 53),
        RoyaleCardDef("ice_golem", "Ice Golem", 2, CardRole.CYCLE, basePriority = 57),
        RoyaleCardDef("bats", "Bats", 2, CardRole.SWARM, hasEvolution = true, basePriority = 59),
        RoyaleCardDef("goblins", "Goblins", 2, CardRole.SWARM, basePriority = 55),
        RoyaleCardDef("spear_goblins", "Spear Goblins", 2, CardRole.SWARM, basePriority = 53),
        RoyaleCardDef("wall_breakers", "Wall Breakers", 2, CardRole.WIN_CONDITION, hasEvolution = true, basePriority = 65),
        RoyaleCardDef("bomber", "Bomber", 2, CardRole.SUPPORT, hasEvolution = true, basePriority = 55),

        // 3-Elixir Cards & Champions
        RoyaleCardDef("knight", "Knight", 3, CardRole.SUPPORT, hasEvolution = true, basePriority = 66),
        RoyaleCardDef("archers", "Archers", 3, CardRole.SUPPORT, hasEvolution = true, basePriority = 64),
        RoyaleCardDef("minions", "Minions", 3, CardRole.SWARM, basePriority = 60),
        RoyaleCardDef("skeleton_army", "Skeleton Army", 3, CardRole.SWARM, basePriority = 58),
        RoyaleCardDef("goblin_gang", "Goblin Gang", 3, CardRole.SWARM, basePriority = 67),
        RoyaleCardDef("goblin_barrel", "Goblin Barrel", 3, CardRole.WIN_CONDITION, hasEvolution = true, basePriority = 72),
        RoyaleCardDef("skeleton_barrel", "Skeleton Barrel", 3, CardRole.WIN_CONDITION, hasEvolution = true, basePriority = 63),
        RoyaleCardDef("arrows", "Arrows", 3, CardRole.SPELL, basePriority = 65),
        RoyaleCardDef("earthquake", "Earthquake", 3, CardRole.SPELL, basePriority = 61),
        RoyaleCardDef("royal_delivery", "Royal Delivery", 3, CardRole.SPELL, basePriority = 64),
        RoyaleCardDef("tornado", "Tornado", 3, CardRole.SPELL, basePriority = 63),
        RoyaleCardDef("princess", "Princess", 3, CardRole.SUPPORT, basePriority = 68),
        RoyaleCardDef("miner", "Miner", 3, CardRole.WIN_CONDITION, basePriority = 70),
        RoyaleCardDef("dart_goblin", "Dart Goblin", 3, CardRole.SUPPORT, hasEvolution = true, basePriority = 66),
        RoyaleCardDef("firecracker", "Firecracker", 3, CardRole.SUPPORT, hasEvolution = true, basePriority = 69),
        RoyaleCardDef("mega_minion", "Mega Minion", 3, CardRole.SUPPORT, basePriority = 62),
        RoyaleCardDef("cannon", "Cannon", 3, CardRole.BUILDING, hasEvolution = true, basePriority = 64),
        RoyaleCardDef("tombstone", "Tombstone", 3, CardRole.BUILDING, basePriority = 60),
        RoyaleCardDef("golden_knight", "Golden Knight", 3, CardRole.CHAMPION, isChampion = true, abilityCost = 1, basePriority = 74),
        RoyaleCardDef("skeleton_king", "Skeleton King", 4, CardRole.CHAMPION, isChampion = true, abilityCost = 1, basePriority = 75),
        RoyaleCardDef("mighty_miner", "Mighty Miner", 4, CardRole.CHAMPION, isChampion = true, abilityCost = 1, basePriority = 76),
        RoyaleCardDef("little_prince", "Little Prince", 3, CardRole.CHAMPION, isChampion = true, abilityCost = 3, basePriority = 77),

        // 4-Elixir Cards & Champions
        RoyaleCardDef("hog_rider", "Hog Rider", 4, CardRole.WIN_CONDITION, basePriority = 82),
        RoyaleCardDef("battle_ram", "Battle Ram", 4, CardRole.WIN_CONDITION, hasEvolution = true, basePriority = 74),
        RoyaleCardDef("valkyrie", "Valkyrie", 4, CardRole.SUPPORT, hasEvolution = true, basePriority = 73),
        RoyaleCardDef("mini_pekka", "Mini P.E.K.K.A", 4, CardRole.SUPPORT, basePriority = 72),
        RoyaleCardDef("musketeer", "Musketeer", 4, CardRole.SUPPORT, hasEvolution = true, basePriority = 71),
        RoyaleCardDef("flying_machine", "Flying Machine", 4, CardRole.SUPPORT, basePriority = 66),
        RoyaleCardDef("phoenix", "Phoenix", 4, CardRole.SUPPORT, basePriority = 73),
        RoyaleCardDef("electro_wizard", "Electro Wizard", 4, CardRole.SUPPORT, basePriority = 72),
        RoyaleCardDef("lumberjack", "Lumberjack", 4, CardRole.SUPPORT, hasEvolution = true, basePriority = 74),
        RoyaleCardDef("hunter", "Hunter", 4, CardRole.SUPPORT, basePriority = 68),
        RoyaleCardDef("zappies", "Zappies", 4, CardRole.SUPPORT, basePriority = 65),
        RoyaleCardDef("dark_prince", "Dark Prince", 4, CardRole.SUPPORT, basePriority = 70),
        RoyaleCardDef("freeze", "Freeze", 4, CardRole.SPELL, basePriority = 62),
        RoyaleCardDef("poison", "Poison", 4, CardRole.SPELL, basePriority = 70),
        RoyaleCardDef("fireball", "Fireball", 4, CardRole.SPELL, basePriority = 72),
        RoyaleCardDef("tesla", "Tesla", 4, CardRole.BUILDING, hasEvolution = true, basePriority = 73),
        RoyaleCardDef("mortar", "Mortar", 4, CardRole.BUILDING, hasEvolution = true, basePriority = 74),
        RoyaleCardDef("bomb_tower", "Bomb Tower", 4, CardRole.BUILDING, basePriority = 67),
        RoyaleCardDef("goblin_cage", "Goblin Cage", 4, CardRole.BUILDING, hasEvolution = true, basePriority = 69),
        RoyaleCardDef("archer_queen", "Archer Queen", 5, CardRole.CHAMPION, isChampion = true, abilityCost = 1, basePriority = 80),
        RoyaleCardDef("monk", "Monk", 5, CardRole.CHAMPION, isChampion = true, abilityCost = 1, basePriority = 79),

        // 5-Elixir Cards
        RoyaleCardDef("balloon", "Balloon", 5, CardRole.WIN_CONDITION, basePriority = 80),
        RoyaleCardDef("giant", "Giant", 5, CardRole.WIN_CONDITION, basePriority = 79),
        RoyaleCardDef("graveyard", "Graveyard", 5, CardRole.WIN_CONDITION, basePriority = 81),
        RoyaleCardDef("ram_rider", "Ram Rider", 5, CardRole.WIN_CONDITION, basePriority = 80),
        RoyaleCardDef("royal_hogs", "Royal Hogs", 5, CardRole.WIN_CONDITION, basePriority = 81),
        RoyaleCardDef("wizard", "Wizard", 5, CardRole.SUPPORT, hasEvolution = true, basePriority = 70),
        RoyaleCardDef("witch", "Witch", 5, CardRole.SUPPORT, basePriority = 68),
        RoyaleCardDef("executioner", "Executioner", 5, CardRole.SUPPORT, basePriority = 71),
        RoyaleCardDef("bowler", "Bowler", 5, CardRole.SUPPORT, basePriority = 72),
        RoyaleCardDef("prince", "Prince", 5, CardRole.SUPPORT, basePriority = 75),
        RoyaleCardDef("minion_horde", "Minion Horde", 5, CardRole.SWARM, basePriority = 66),
        RoyaleCardDef("inferno_tower", "Inferno Tower", 5, CardRole.BUILDING, basePriority = 74),
        RoyaleCardDef("goblin_drill", "Goblin Drill", 4, CardRole.WIN_CONDITION, hasEvolution = true, basePriority = 77),
        RoyaleCardDef("elixir_collector", "Elixir Collector", 6, CardRole.BUILDING, basePriority = 65),

        // 6-Elixir Cards
        RoyaleCardDef("royal_giant", "Royal Giant", 6, CardRole.WIN_CONDITION, hasEvolution = true, basePriority = 85),
        RoyaleCardDef("x_bow", "X-Bow", 6, CardRole.WIN_CONDITION, basePriority = 76),
        RoyaleCardDef("rocket", "Rocket", 6, CardRole.SPELL, basePriority = 74),
        RoyaleCardDef("lightning", "Lightning", 6, CardRole.SPELL, basePriority = 76),
        RoyaleCardDef("elite_barbarians", "Elite Barbarians", 6, CardRole.SUPPORT, basePriority = 74),
        RoyaleCardDef("sparky", "Sparky", 6, CardRole.SUPPORT, basePriority = 75),

        // 7+ Elixir Cards
        RoyaleCardDef("pekka", "P.E.K.K.A", 7, CardRole.WIN_CONDITION, hasEvolution = true, basePriority = 86),
        RoyaleCardDef("mega_knight", "Mega Knight", 7, CardRole.WIN_CONDITION, hasEvolution = true, basePriority = 85),
        RoyaleCardDef("lava_hound", "Lava Hound", 7, CardRole.WIN_CONDITION, basePriority = 84),
        RoyaleCardDef("royal_recruits", "Royal Recruits", 7, CardRole.WIN_CONDITION, hasEvolution = true, basePriority = 84),
        RoyaleCardDef("golem", "Golem", 8, CardRole.WIN_CONDITION, basePriority = 87),
        RoyaleCardDef("electro_giant", "Electro Giant", 7, CardRole.WIN_CONDITION, basePriority = 83),
        RoyaleCardDef("three_musketeers", "Three Musketeers", 9, CardRole.WIN_CONDITION, basePriority = 78)
    )

    val defaultDeckIds: List<String> = listOf(
        "hog_rider",
        "fireball",
        "the_log",
        "ice_spirit",
        "skeletons",
        "cannon",
        "musketeer",
        "valkyrie"
    )

    fun byId(id: String): RoyaleCardDef? = allCards.firstOrNull { it.id == id }
}
