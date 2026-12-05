package ir.laxipatem.lexiflash.domain.unlock

/**
 * Course progression policy for the eight sequential levels.
 *
 * A level is completed only by passing its 30-question final exam with at least
 * 25 correct answers. Card exposure and practice quizzes never affect access.
 */
object UnlockPolicy {

    const val FINAL_EXAM_QUESTION_COUNT: Int = 30
    const val FINAL_EXAM_PASS_COUNT: Int = 25
    /** Integer percentage equivalent of 25/30 (the stored score is an integer). */
    const val PASS_PERCENT: Int = FINAL_EXAM_PASS_COUNT * 100 / FINAL_EXAM_QUESTION_COUNT

    data class PartStatus(
        val partIndex: Int,
        val cardCount: Int,
        val seenCount: Int,
        /** Best score percentage from 30-question final exams only. */
        val bestScorePercent: Int?
    )

    enum class PartAccess { LOCKED, OPEN, COMPLETED }

    /**
     * Returns access states in level order. [unlockAll] is retained for source
     * compatibility with older callers, but deliberately ignored: there is no
     * bypass path in the course.
     */
    fun compute(parts: List<PartStatus>, unlockAll: Boolean = false): List<PartAccess> {
        @Suppress("UNUSED_VARIABLE")
        val ignoredLegacyBypass = unlockAll
        if (parts.isEmpty()) return emptyList()

        val sorted = parts.sortedBy { it.partIndex }
        return sorted.mapIndexed { position, part ->
            val reachable = position == 0 || passed(sorted[position - 1])
            when {
                !reachable -> PartAccess.LOCKED
                passed(part) -> PartAccess.COMPLETED
                else -> PartAccess.OPEN
            }
        }
    }

    fun passed(part: PartStatus): Boolean =
        part.bestScorePercent?.let { it >= PASS_PERCENT } == true

    fun isUnlockedBy(part: PartStatus): Boolean = passed(part)

    /** Progress still reflects review exposure; it is informational, not a gate. */
    fun completionRatio(part: PartStatus): Float {
        if (part.cardCount <= 0) return 0f
        val seen = part.seenCount.coerceIn(0, part.cardCount)
        return seen.toFloat() / part.cardCount.toFloat()
    }
}
