package com.zuno.brawl

data class GameModeSpec(
    val id: String,
    val name: String,
    val label: String,
    val description: String,
    val timeLimitSeconds: Int?,
    val botsAttack: Boolean,
    val playerCanTakeDamage: Boolean
)

object GameModeCatalog {
    val all = listOf(
        GameModeSpec(
            id = "survival",
            name = "Hayatta Kal",
            label = "KLASİK",
            description = "Botlara karşı mümkün olduğunca uzun süre dayan.",
            timeLimitSeconds = null,
            botsAttack = true,
            playerCanTakeDamage = true
        ),
        GameModeSpec(
            id = "time_attack",
            name = "Süre Saldırısı",
            label = "90 SANİYE",
            description = "Süre dolana kadar hayatta kal ve en yüksek skoru yap.",
            timeLimitSeconds = 90,
            botsAttack = true,
            playerCanTakeDamage = true
        ),
        GameModeSpec(
            id = "target_range",
            name = "Hedef Poligonu",
            label = "ANTRENMAN",
            description = "Saldırı yapmayı ve hedef almayı risksiz şekilde çalış.",
            timeLimitSeconds = null,
            botsAttack = false,
            playerCanTakeDamage = false
        )
    )

    fun byId(id: String): GameModeSpec = all.firstOrNull { it.id == id } ?: all.first()
}
