package com.zuno.brawl

data class ArenaObstacle(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val colorArgb: Long
)

data class ArenaMapSpec(
    val id: String,
    val name: String,
    val description: String,
    val floorArgb: Long,
    val gridArgb: Long,
    val obstacles: List<ArenaObstacle>
)

object ArenaMapCatalog {
    val all = listOf(
        ArenaMapSpec(
            id = "yard",
            name = "Turkuaz Avlu",
            description = "Dengeli siperler ve geniş hareket alanı.",
            floorArgb = 0xFF102326,
            gridArgb = 0xFF234044,
            obstacles = listOf(
                ArenaObstacle(185f, 245f, 145f, 80f, 0xFF31565A),
                ArenaObstacle(670f, 390f, 145f, 80f, 0xFF31565A),
                ArenaObstacle(375f, 690f, 250f, 75f, 0xFF31565A),
                ArenaObstacle(70f, 520f, 115f, 185f, 0xFF1F5552),
                ArenaObstacle(815f, 850f, 115f, 185f, 0xFF1F5552)
            )
        ),
        ArenaMapSpec(
            id = "foundry",
            name = "Paslı Fabrika",
            description = "Dar geçitler, uzun siperler ve yakın çatışmalar.",
            floorArgb = 0xFF211F1B,
            gridArgb = 0xFF514337,
            obstacles = listOf(
                ArenaObstacle(110f, 180f, 260f, 72f, 0xFF765C3D),
                ArenaObstacle(630f, 180f, 260f, 72f, 0xFF765C3D),
                ArenaObstacle(360f, 390f, 280f, 105f, 0xFF574638),
                ArenaObstacle(100f, 730f, 180f, 150f, 0xFF6A4A31),
                ArenaObstacle(720f, 730f, 180f, 150f, 0xFF6A4A31),
                ArenaObstacle(390f, 990f, 220f, 65f, 0xFF765C3D)
            )
        ),
        ArenaMapSpec(
            id = "rift",
            name = "Kristal Yarık",
            description = "Açık orta alan ve kenarlarda kristal siperler.",
            floorArgb = 0xFF171D2B,
            gridArgb = 0xFF303D5B,
            obstacles = listOf(
                ArenaObstacle(105f, 260f, 110f, 210f, 0xFF3E4B78),
                ArenaObstacle(785f, 260f, 110f, 210f, 0xFF3E4B78),
                ArenaObstacle(260f, 520f, 125f, 90f, 0xFF59669A),
                ArenaObstacle(615f, 520f, 125f, 90f, 0xFF59669A),
                ArenaObstacle(110f, 880f, 190f, 90f, 0xFF3E4B78),
                ArenaObstacle(700f, 880f, 190f, 90f, 0xFF3E4B78)
            )
        )
    )

    fun byId(id: String): ArenaMapSpec = all.firstOrNull { it.id == id } ?: all.first()
}
