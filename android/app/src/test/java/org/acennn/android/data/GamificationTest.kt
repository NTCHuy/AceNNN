package org.acennn.android.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GamificationTest {

    @Test
    fun `ranks and sanctuary stages progress monotonically without resetting`() {
        assertEquals(1, getRankForXp(0).level)
        assertEquals(2, getRankForXp(150).level)
        assertEquals(4, getRankForXp(620).level)
        assertEquals(6, getRankForXp(1800).level)

        assertEquals(0, getSanctuaryStage(0).stage)
        assertEquals(1, getSanctuaryStage(60).stage)
        assertEquals(6, getSanctuaryStage(1400).stage)
    }

    @Test
    fun `daily quests award bonus once and mystery drop unlocks cute animal rewards`() {
        val rng = Random(42)
        val dayMillis = 1796574000000L
        var state = createDefaultState("en")

        state = awardRescueXp(state, XpRules.WAVE_CAUGHT, questFlag = "caughtWave", nowMillis = dayMillis).nextState
        state = awardRescueXp(state, XpRules.BLOCK_FIT_DONE, questFlag = "clearedBlocks", nowMillis = dayMillis).nextState
        val completeRes = awardRescueXp(
            state = state,
            amount = XpRules.MICRO_ACTION_DONE,
            questFlag = "completedRescue",
            isRescueComplete = true,
            nowMillis = dayMillis,
            random = rng,
        )

        assertTrue(completeRes.dailyBonusAwarded)
        assertEquals(
            XpRules.WAVE_CAUGHT + XpRules.BLOCK_FIT_DONE + XpRules.MICRO_ACTION_DONE + XpRules.DAILY_QUEST_BONUS,
            completeRes.nextState.gamification.xp,
        )
        assertTrue(completeRes.drop?.isNew == true)
        assertEquals(RewardKind.ANIMAL, completeRes.drop?.reward?.kind)

        val repeat = awardRescueXp(completeRes.nextState, XpRules.WAVE_CAUGHT, questFlag = "caughtWave", nowMillis = dayMillis)
        assertFalse(repeat.dailyBonusAwarded)
    }

    @Test
    fun `buildMemePool automatically includes unlocked cute animals and rare memes`() {
        val base = createDefaultState("en")
        val updated = base.copy(
            gamification = base.gamification.copy(
                unlockedRewards = listOf("palette_sage_forest", "animal_otter", "rare_meme_star_whale"),
            ),
        )
        val pool = buildMemePool(updated, MemeCacheState())
        assertTrue(pool.any { it.id == "animal_otter" })
        assertTrue(pool.any { it.id == "rare_meme_star_whale" })
        assertFalse(base.gamification.blockFitTutorialSeen)
        assertTrue(base.gamification.soundEnabled)
    }
}
