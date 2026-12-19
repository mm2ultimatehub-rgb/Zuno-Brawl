package com.zuno.brawl

/**
 * Original Zuno characters. Their stats are used only by Zuno Brawl's own
 * offline arena prototype until an independently operated online backend exists.
 */
data class BrawlerSpec(
    val id: String,
    val name: String,
    val role: String,
    val description: String,
    val abilityName: String,
    val abilityDescription: String,
    val maxHealth: Int,
    val moveSpeed: Float,
    val projectileDamage: Int,
    val fireInterval: Float,
    val projectileSpeed: Float,
    val abilityCooldown: Float,
    val accentArgb: Long
)

object BrawlerCatalog {
    val all = listOf(
        BrawlerSpec(
            id = "nova",
            name = "NOVA",
            role = "KÂŞİF",
            description = "Hızlı hareket eder ve mesafeyi aniden kapatır.",
            abilityName = "FAZ ATILIMI",
            abilityDescription = "Bakış yönünde ileri atılır ve kısa süre hasar almaz.",
            maxHealth = 95,
            moveSpeed = 295f,
            projectileDamage = 24,
            fireInterval = 0.24f,
            projectileSpeed = 560f,
            abilityCooldown = 4.5f,
            accentArgb = 0xFF9CF3E8
        ),
        BrawlerSpec(
            id = "bront",
            name = "BRONT",
            role = "MUHAFIZ",
            description = "Yüksek dayanıklılığıyla baskıyı üzerinde tutar.",
            abilityName = "ENERJİ KALKANI",
            abilityDescription = "Kısa süre gelen hasarı engelleyen bir kalkan açar.",
            maxHealth = 150,
            moveSpeed = 205f,
            projectileDamage = 38,
            fireInterval = 0.43f,
            projectileSpeed = 445f,
            abilityCooldown = 7f,
            accentArgb = 0xFFFFC078
        ),
        BrawlerSpec(
            id = "pulse",
            name = "PULSE",
            role = "KONTROL",
            description = "Dengeli hareket eder ve yakındaki rakiplere alan hasarı verir.",
            abilityName = "ŞOK DALGASI",
            abilityDescription = "Yakın çevredeki antrenman botlarına hasar verir.",
            maxHealth = 110,
            moveSpeed = 250f,
            projectileDamage = 30,
            fireInterval = 0.30f,
            projectileSpeed = 510f,
            abilityCooldown = 6f,
            accentArgb = 0xFFB9A5FF
        )
    )

    fun byId(id: String): BrawlerSpec = all.firstOrNull { it.id == id } ?: all.first()
}
