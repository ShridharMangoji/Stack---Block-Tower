package com.example

import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.game.StackEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StackEngineTest {
    @Test
    fun perfectStack_awardsFivePointsAndComboBonuses() {
        val engine = StackEngine()
        var state = engine.createInitialState(GameMode.CLASSIC, "classic_pop")

        // 1st perfect
        state = state.copy(activeBlockX = 0f)
        val (s1, r1) = engine.dropActiveBlock(state, "sparkles")
        assertTrue(r1.landed)
        assertTrue(r1.perfect)
        assertEquals(5, r1.pointsAwarded)
        assertEquals(1, r1.combo)

        // 2nd perfect
        val (s2, r2) = engine.dropActiveBlock(s1.copy(activeBlockX = 0f), "sparkles")
        assertEquals(5, r2.pointsAwarded)
        assertEquals(2, r2.combo)

        // 3rd consecutive perfect -> +5 + 10 bonus = 15
        val (_, r3) = engine.dropActiveBlock(s2.copy(activeBlockX = 0f), "sparkles")
        assertEquals(15, r3.pointsAwarded)
        assertEquals(3, r3.combo)
    }

    @Test
    fun partialOverlap_trimsBlockWidthAndSpawnsFallingSlice() {
        val engine = StackEngine()
        val initial = engine.createInitialState(GameMode.CLASSIC, "classic_pop")
        val topWidth = initial.stack.last().width

        val (after, result) = engine.dropActiveBlock(initial.copy(activeBlockX = 0.18f), "sparkles")
        assertTrue(result.landed)
        assertFalse(result.perfect)
        assertEquals(1, result.pointsAwarded)
        assertTrue(after.activeBlockWidth < topWidth)
        assertEquals(1, after.fallingPieces.size)
    }

    @Test
    fun completeMiss_triggersGameOverAndReviveRestoresPlay() {
        val engine = StackEngine()
        val initial = engine.createInitialState(GameMode.CLASSIC, "classic_pop")
        val (over, result) = engine.dropActiveBlock(initial.copy(activeBlockX = 0.99f), "sparkles")
        assertFalse(result.landed)
        assertTrue(over.isGameOver)

        val revived = engine.revive(over)
        assertFalse(revived.isGameOver)
        assertFalse(revived.canRevive)
    }

    @Test
    fun levelTarget_completesLevelAndAwardsStars() {
        val engine = StackEngine()
        val level1 = GameCatalog.levels.first()
        var state = engine.createInitialState(GameMode.LEVEL, "classic_pop", level1)
        repeat(level1.targetBlocks) {
            state = engine.dropActiveBlock(state.copy(activeBlockX = 0f), "sparkles").first
        }
        assertTrue(state.isLevelComplete)
        assertEquals(3, state.starsEarned)
    }
}
