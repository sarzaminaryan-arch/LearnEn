package ir.laxipatem.lexiflash.domain

import ir.laxipatem.lexiflash.domain.unlock.UnlockPolicy
import ir.laxipatem.lexiflash.domain.unlock.UnlockPolicy.PartAccess
import ir.laxipatem.lexiflash.domain.unlock.UnlockPolicy.PartStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnlockPolicyTest {
    private fun level(index: Int, seen: Int = 0, score: Int? = null) =
        PartStatus(partIndex = index, cardCount = 500, seenCount = seen, bestScorePercent = score)

    @Test fun `only first level starts open`() {
        assertEquals(listOf(PartAccess.OPEN, PartAccess.LOCKED), UnlockPolicy.compute(listOf(level(1), level(2))))
    }

    @Test fun `passing final exam opens next level without viewing every card`() {
        val access = UnlockPolicy.compute(listOf(level(1, seen = 0, score = 83), level(2)))
        assertEquals(PartAccess.COMPLETED, access[0])
        assertEquals(PartAccess.OPEN, access[1])
    }

    @Test fun `practice score below final exam threshold cannot unlock`() {
        val access = UnlockPolicy.compute(listOf(level(1, score = 82), level(2)))
        assertEquals(PartAccess.OPEN, access[0])
        assertEquals(PartAccess.LOCKED, access[1])
    }

    @Test fun `legacy unlock all flag never bypasses the exam`() {
        val access = UnlockPolicy.compute(listOf(level(1), level(2)), unlockAll = true)
        assertEquals(listOf(PartAccess.OPEN, PartAccess.LOCKED), access)
    }

    @Test fun `levels unlock sequentially`() {
        val access = UnlockPolicy.compute(listOf(level(1, score = 83), level(2, score = 83), level(3)))
        assertEquals(listOf(PartAccess.COMPLETED, PartAccess.COMPLETED, PartAccess.OPEN), access)
    }

    @Test fun `input order does not affect results`() {
        val expected = UnlockPolicy.compute(listOf(level(1, score = 83), level(2)))
        assertEquals(expected, UnlockPolicy.compute(listOf(level(2), level(1, score = 83))))
    }

    @Test fun `completion ratio remains an informational review metric`() {
        assertEquals(0f, UnlockPolicy.completionRatio(level(1, seen = 0).copy(cardCount = 0)), 0f)
        assertEquals(0.5f, UnlockPolicy.completionRatio(level(1, seen = 250)), 1e-6f)
    }

    @Test fun `final exam threshold represents twenty five of thirty`() {
        assertEquals(30, UnlockPolicy.FINAL_EXAM_QUESTION_COUNT)
        assertEquals(25, UnlockPolicy.FINAL_EXAM_PASS_COUNT)
        assertEquals(83, UnlockPolicy.PASS_PERCENT)
        assertFalse(UnlockPolicy.passed(level(1, score = 82)))
        assertTrue(UnlockPolicy.passed(level(1, score = 83)))
    }
}
