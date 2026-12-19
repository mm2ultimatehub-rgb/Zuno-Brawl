package com.zuno.brawl

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.sqrt
import kotlin.random.Random

data class ModSettings(
    val autoAim: Boolean = true,
    val showHitboxes: Boolean = false,
    val trainingInvulnerable: Boolean = false,
    val showFps: Boolean = true,
    val botDifficulty: Float = 1f,
    val alternateSkin: Boolean = false,
    val selectedBrawler: String = "nova",
    val selectedMode: String = "survival",
    val selectedMap: String = "yard"
)

data class BotSnapshot(val x: Float, val y: Float, val hp: Int, val maxHp: Int)
data class BulletSnapshot(val x: Float, val y: Float, val playerOwned: Boolean)
data class GameSnapshot(
    val playerX: Float = 500f,
    val playerY: Float = 860f,
    val playerHp: Int = 95,
    val maxPlayerHp: Int = 95,
    val score: Int = 0,
    val kills: Int = 0,
    val elapsedSeconds: Float = 0f,
    val matchId: Long = 0L,
    val abilityCooldown: Float = 0f,
    val abilityActive: Boolean = false,
    val paused: Boolean = false,
    val matchWon: Boolean = false,
    val bots: List<BotSnapshot> = emptyList(),
    val bullets: List<BulletSnapshot> = emptyList(),
    val gameOver: Boolean = false
)

class GameEngine {
    private data class Bot(
        var x: Float,
        var y: Float,
        var hp: Int = 60,
        var fireCooldown: Float = Random.nextFloat()
    )

    private data class Bullet(
        var x: Float,
        var y: Float,
        val vx: Float,
        val vy: Float,
        val playerOwned: Boolean,
        var life: Float = 2.2f
    )

    private val bots = mutableListOf<Bot>()
    private val bullets = mutableListOf<Bullet>()
    private val mutableState = MutableStateFlow(GameSnapshot())
    val state: StateFlow<GameSnapshot> = mutableState

    private var playerX = 500f
    private var playerY = 860f
    private var playerHp = BrawlerCatalog.byId("nova").maxHealth
    private var score = 0
    private var kills = 0
    private var elapsedSeconds = 0f
    private var matchId = System.nanoTime()
    private var playerCooldown = 0f
    private var abilityCooldown = 0f
    private var abilityActiveSeconds = 0f
    private var paused = false
    private var matchWon = false
    private var firing = false
    private var moveX = 0f
    private var moveY = 0f
    private var facingX = 0f
    private var facingY = -1f
    private var settings = ModSettings()

    private val brawler: BrawlerSpec
        get() = BrawlerCatalog.byId(settings.selectedBrawler)
    private val mode: GameModeSpec
        get() = GameModeCatalog.byId(settings.selectedMode)
    private val arena: ArenaMapSpec
        get() = ArenaMapCatalog.byId(settings.selectedMap)

    init {
        reset()
    }

    fun configure(value: ModSettings) {
        val previousBrawler = settings.selectedBrawler
        val previousMode = settings.selectedMode
        val previousMap = settings.selectedMap
        settings = value.copy(botDifficulty = value.botDifficulty.coerceIn(0.5f, 1.8f))
        if (previousMode != settings.selectedMode || previousMap != settings.selectedMap || previousBrawler != settings.selectedBrawler) {
            reset()
        }
    }

    fun setMove(x: Float, y: Float) {
        moveX = x.coerceIn(-1f, 1f)
        moveY = y.coerceIn(-1f, 1f)
        val magnitude = sqrt(moveX * moveX + moveY * moveY)
        if (magnitude > 0.12f) {
            facingX = moveX / magnitude
            facingY = moveY / magnitude
        }
    }

    fun setFiring(value: Boolean) {
        firing = value && !paused && !matchWon && playerHp > 0
    }

    fun setPaused(value: Boolean) {
        paused = value
        if (paused) {
            firing = false
            setMove(0f, 0f)
        }
        publish()
    }

    /**
     * Triggers the selected original character's ability in Zuno's local arena.
     * Returns false while the ability is cooling down or the round has ended.
     */
    fun triggerAbility(): Boolean {
        if (paused || matchWon || playerHp <= 0 || abilityCooldown > 0f) return false

        abilityCooldown = brawler.abilityCooldown
        abilityActiveSeconds = when (brawler.id) {
            "nova" -> {
                val length = sqrt(facingX * facingX + facingY * facingY).coerceAtLeast(1f)
                val directionX = facingX / length
                val directionY = facingY / length
                val dashSteps = 18
                for (step in 0 until dashSteps) {
                    val nextX = (playerX + directionX * 10f).coerceIn(65f, 935f)
                    val nextY = (playerY + directionY * 10f).coerceIn(65f, 1135f)
                    if (isBlocked(nextX, nextY, 28f)) break
                    playerX = nextX
                    playerY = nextY
                }
                0.48f
            }
            "bront" -> 1.45f
            else -> {
                val targets = bots.filter { distanceSquared(playerX, playerY, it.x, it.y) <= 190f * 190f }
                targets.forEach { it.hp -= 48 }
                val defeated = targets.filter { it.hp <= 0 }
                defeated.forEach { target ->
                    bots.remove(target)
                    kills += 1
                    score += 100
                }
                repeat(defeated.size) { if (bots.size < 4) spawnBot() }
                0.35f
            }
        }
        publish()
        return true
    }

    fun reset() {
        playerX = 500f
        playerY = 860f
        playerHp = brawler.maxHealth
        score = 0
        kills = 0
        elapsedSeconds = 0f
        matchId = System.nanoTime()
        playerCooldown = 0f
        abilityCooldown = 0f
        abilityActiveSeconds = 0f
        paused = false
        matchWon = false
        firing = false
        moveX = 0f
        moveY = 0f
        facingX = 0f
        facingY = -1f
        bullets.clear()
        bots.clear()
        repeat(4) { spawnBot() }
        publish()
    }

    fun update(deltaSeconds: Float) {
        val dt = deltaSeconds.coerceIn(0f, 0.05f)
        if (dt <= 0f || paused || playerHp <= 0 || matchWon) return

        elapsedSeconds += dt
        val timeLimit = mode.timeLimitSeconds
        if (timeLimit != null && elapsedSeconds >= timeLimit) {
            elapsedSeconds = timeLimit.toFloat()
            matchWon = true
            firing = false
            setMove(0f, 0f)
            publish()
            return
        }
        playerCooldown = (playerCooldown - dt).coerceAtLeast(0f)
        abilityCooldown = (abilityCooldown - dt).coerceAtLeast(0f)
        abilityActiveSeconds = (abilityActiveSeconds - dt).coerceAtLeast(0f)

        val movementLength = sqrt(moveX * moveX + moveY * moveY).coerceAtLeast(1f)
        val nextPlayerX = (playerX + moveX / movementLength * brawler.moveSpeed * dt).coerceIn(65f, 935f)
        val nextPlayerY = (playerY + moveY / movementLength * brawler.moveSpeed * dt).coerceIn(65f, 1135f)
        if (!isBlocked(nextPlayerX, playerY, 28f)) playerX = nextPlayerX
        if (!isBlocked(playerX, nextPlayerY, 28f)) playerY = nextPlayerY

        if (firing && playerCooldown <= 0f) {
            shootPlayerBullet()
            playerCooldown = brawler.fireInterval
        }

        val difficulty = settings.botDifficulty.coerceIn(0.5f, 1.8f)
        val iterator = bots.iterator()
        while (iterator.hasNext()) {
            val bot = iterator.next()
            val dx = playerX - bot.x
            val dy = playerY - bot.y
            val distance = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            if (distance > 145f) {
                val botSpeed = 74f * difficulty
                val nextBotX = (bot.x + dx / distance * botSpeed * dt).coerceIn(55f, 945f)
                val nextBotY = (bot.y + dy / distance * botSpeed * dt).coerceIn(55f, 1145f)
                if (!isBlocked(nextBotX, bot.y, 25f)) bot.x = nextBotX
                if (!isBlocked(bot.x, nextBotY, 25f)) bot.y = nextBotY
            }
            bot.fireCooldown -= dt
            if (mode.botsAttack && distance < 560f && bot.fireCooldown <= 0f) {
                bullets.add(Bullet(bot.x, bot.y, dx / distance * 250f, dy / distance * 250f, false))
                bot.fireCooldown = 1.65f / difficulty
            }
        }

        val bulletIterator = bullets.iterator()
        while (bulletIterator.hasNext()) {
            val bullet = bulletIterator.next()
            bullet.x += bullet.vx * dt
            bullet.y += bullet.vy * dt
            bullet.life -= dt
            if (bullet.life <= 0f || bullet.x < 0f || bullet.x > 1000f || bullet.y < 0f || bullet.y > 1200f || isBlocked(bullet.x, bullet.y, 5f)) {
                bulletIterator.remove()
                continue
            }

            if (bullet.playerOwned) {
                val target = bots.firstOrNull { distanceSquared(it.x, it.y, bullet.x, bullet.y) < 34f * 34f }
                if (target != null) {
                    target.hp -= brawler.projectileDamage
                    score += 5
                    bulletIterator.remove()
                    if (target.hp <= 0) {
                        bots.remove(target)
                        kills += 1
                        score += 100
                        if (bots.size < 4) spawnBot()
                    }
                }
            } else if (distanceSquared(playerX, playerY, bullet.x, bullet.y) < 31f * 31f) {
                if (mode.playerCanTakeDamage && !settings.trainingInvulnerable && abilityActiveSeconds <= 0f) {
                    playerHp = (playerHp - 12).coerceAtLeast(0)
                }
                bulletIterator.remove()
            }
        }

        publish()
    }

    private fun shootPlayerBullet() {
        val target = if (settings.autoAim) {
            bots.minByOrNull { distanceSquared(playerX, playerY, it.x, it.y) }
        } else {
            null
        }
        val rawX = if (target != null) target.x - playerX else facingX
        val rawY = if (target != null) target.y - playerY else facingY
        val length = sqrt(rawX * rawX + rawY * rawY).coerceAtLeast(1f)
        bullets.add(Bullet(playerX, playerY, rawX / length * brawler.projectileSpeed, rawY / length * brawler.projectileSpeed, true))
    }

    private fun spawnBot() {
        var spawn: Pair<Float, Float>? = null
        repeat(30) {
            if (spawn != null) return@repeat
            val edge = Random.nextInt(4)
            val x = when (edge) {
                0, 3 -> Random.nextFloat() * 800f + 100f
                1 -> 80f
                else -> 920f
            }
            val y = when (edge) {
                0 -> 90f
                1, 2 -> Random.nextFloat() * 850f + 160f
                else -> 1110f
            }
            if (!isBlocked(x, y, 28f) && distanceSquared(playerX, playerY, x, y) > 150f * 150f) {
                spawn = x to y
            }
        }
        val safeSpawn = spawn ?: listOf(80f to 90f, 920f to 90f, 80f to 1110f, 920f to 1110f)
            .firstOrNull { !isBlocked(it.first, it.second, 28f) } ?: (80f to 90f)
        bots.add(Bot(safeSpawn.first, safeSpawn.second))
    }

    private fun isBlocked(x: Float, y: Float, radius: Float): Boolean {
        return arena.obstacles.any { obstacle ->
            x + radius > obstacle.x &&
                x - radius < obstacle.x + obstacle.width &&
                y + radius > obstacle.y &&
                y - radius < obstacle.y + obstacle.height
        }
    }

    private fun distanceSquared(ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = ax - bx
        val dy = ay - by
        return dx * dx + dy * dy
    }

    private fun publish() {
        mutableState.value = GameSnapshot(
            playerX = playerX,
            playerY = playerY,
            playerHp = playerHp.coerceAtLeast(0),
            maxPlayerHp = brawler.maxHealth,
            score = score,
            kills = kills,
            elapsedSeconds = elapsedSeconds,
            matchId = matchId,
            abilityCooldown = abilityCooldown,
            abilityActive = abilityActiveSeconds > 0f,
            paused = paused,
            matchWon = matchWon,
            bots = bots.map { BotSnapshot(it.x, it.y, it.hp.coerceAtLeast(0), 60) },
            bullets = bullets.map { BulletSnapshot(it.x, it.y, it.playerOwned) },
            gameOver = playerHp <= 0 || matchWon
        )
    }
}
