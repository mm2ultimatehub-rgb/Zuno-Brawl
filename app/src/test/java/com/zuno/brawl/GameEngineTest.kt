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
        assertEquals(100, state.playerHp)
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
        assertEquals(100, engine.state.value.playerHp)
        assertEquals(0, engine.state.value.score)
        assertEquals(4, engine.state.value.bots.size)
    }
}
