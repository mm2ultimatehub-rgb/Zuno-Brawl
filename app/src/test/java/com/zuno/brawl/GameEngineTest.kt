package com.zuno.brawl

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {
    @Test
    fun resetCreatesPlayableArena() {
        val engine = GameEngine()
        val state = engine.state.value
        assertEquals(95, state.playerHp)
        assertEquals(4, state.bots.size)
        assertFalse(state.gameOver)
    }

    @Test
    fun trainingInvulnerabilityPreventsHealthLoss() {
        val engine = GameEngine()
        engine.configure(ModSettings(trainingInvulnerable = true))
        repeat(180) {
            engine.setFiring(true)
            engine.update(0.033f)
        }
        assertTrue(engine.state.value.playerHp > 0)
    }

    @Test
    fun resetClearsScoreAndRestoresHealth() {
        val engine = GameEngine()
        engine.update(0.033f)
        engine.reset()
        assertEquals(95, engine.state.value.playerHp)
        assertEquals(0, engine.state.value.score)
        assertEquals(4, engine.state.value.bots.size)
    }

    @Test
    fun brawlerRosterHasUniqueOriginalCharacters() {
        assertEquals(3, BrawlerCatalog.all.map { it.id }.toSet().size)
        assertTrue(BrawlerCatalog.byId("nova").moveSpeed > BrawlerCatalog.byId("bront").moveSpeed)
        assertTrue(BrawlerCatalog.byId("bront").maxHealth > BrawlerCatalog.byId("nova").maxHealth)
    }

    @Test
    fun selectingBrontUpdatesArenaHealth() {
        val engine = GameEngine()
        engine.configure(ModSettings(selectedBrawler = "bront"))
        assertEquals(150, engine.state.value.maxPlayerHp)
        assertEquals(150, engine.state.value.playerHp)
        engine.reset()
        assertEquals(150, engine.state.value.playerHp)
    }

    @Test
    fun characterAbilityHasCooldownAndNovaMovesForward() {
        val engine = GameEngine()
        val startingY = engine.state.value.playerY
        assertTrue(engine.triggerAbility())
        assertTrue(engine.state.value.playerY < startingY)
        assertTrue(engine.state.value.abilityCooldown > 0f)
        assertFalse(engine.triggerAbility())
    }

    @Test
    fun pauseFreezesMatchClockUntilResumed() {
        val engine = GameEngine()
        engine.update(0.05f)
        val beforePause = engine.state.value.elapsedSeconds
        engine.setPaused(true)
        engine.update(0.05f)
        assertEquals(beforePause, engine.state.value.elapsedSeconds, 0.0001f)
        assertTrue(engine.state.value.paused)
        engine.setPaused(false)
        engine.update(0.05f)
        assertTrue(engine.state.value.elapsedSeconds > beforePause)
    }

    @Test
    fun brontShieldExpiresWhileCooldownRemains() {
        val engine = GameEngine()
        engine.configure(ModSettings(selectedBrawler = "bront"))
        assertTrue(engine.triggerAbility())
        assertTrue(engine.state.value.abilityActive)
        repeat(50) { engine.update(0.033f) }
        assertFalse(engine.state.value.abilityActive)
        assertTrue(engine.state.value.abilityCooldown > 0f)
    }

    @Test
    fun timedModeCompletesAtNinetySeconds() {
        val engine = GameEngine()
        engine.configure(ModSettings(selectedMode = "time_attack", trainingInvulnerable = true))
        repeat(1900) { engine.update(0.05f) }
        assertTrue(engine.state.value.gameOver)
        assertTrue(engine.state.value.matchWon)
        assertEquals(90f, engine.state.value.elapsedSeconds, 0.0001f)
    }

    @Test
    fun targetRangeSuppressesBotFireAndPlayerDamage() {
        val engine = GameEngine()
        engine.configure(ModSettings(selectedMode = "target_range"))
        repeat(160) { engine.update(0.05f) }
        assertFalse(engine.state.value.gameOver)
        assertTrue(engine.state.value.bullets.none { !it.playerOwned })
        assertEquals(95, engine.state.value.playerHp)
    }

    @Test
    fun changingPracticeModeStartsANewRound() {
        val engine = GameEngine()
        val previousMatch = engine.state.value.matchId
        engine.update(0.05f)
        engine.configure(ModSettings(selectedMode = "time_attack"))
        assertTrue(engine.state.value.matchId != previousMatch)
        assertEquals(0f, engine.state.value.elapsedSeconds, 0.0001f)
        assertFalse(engine.state.value.gameOver)
    }

    @Test
    fun gameModeCatalogHasThreeDistinctModes() {
        assertEquals(3, GameModeCatalog.all.map { it.id }.toSet().size)
        assertEquals(90, GameModeCatalog.byId("time_attack").timeLimitSeconds)
        assertFalse(GameModeCatalog.byId("target_range").botsAttack)
    }

    @Test
    fun changingArenaMapStartsANewRound() {
        val engine = GameEngine()
        val previousMatch = engine.state.value.matchId
        engine.update(0.05f)
        engine.configure(ModSettings(selectedMap = "rift"))
        assertTrue(engine.state.value.matchId != previousMatch)
        assertEquals(0f, engine.state.value.elapsedSeconds, 0.0001f)
        assertEquals(95, engine.state.value.playerHp)
    }

    @Test
    fun arenaCatalogHasThreeMapsWithObstacleData() {
        assertEquals(3, ArenaMapCatalog.all.map { it.id }.toSet().size)
        assertTrue(ArenaMapCatalog.all.all { it.obstacles.isNotEmpty() })
    }

    @Test
    fun novaDashStopsAtObstacleInsteadOfFailingCompletely() {
        val engine = GameEngine()
        val startY = engine.state.value.playerY
        assertTrue(engine.triggerAbility())
        assertTrue(engine.state.value.playerY < startY)
        assertTrue(engine.state.value.playerY > 650f)
    }

    @Test
    fun completedMatchRejectsFurtherAttacksAndAbilities() {
        val engine = GameEngine()
        engine.configure(ModSettings(selectedMode = "time_attack", trainingInvulnerable = true))
        repeat(1900) { engine.update(0.05f) }
        assertTrue(engine.state.value.matchWon)
        assertFalse(engine.triggerAbility())
        engine.setFiring(true)
        assertEquals(0, engine.state.value.bullets.count { it.playerOwned })
    }

}
