package ir.laxipatem.lexiflash.domain

import ir.laxipatem.lexiflash.domain.quiz.QuizCard
import ir.laxipatem.lexiflash.domain.quiz.QuizGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizModeTest {
    private val topics = (1..16).map { "topic-$it" }.toSet()
    private val cards = (0 until 160).map { index ->
        val topic = "topic-${index % 16 + 1}"
        QuizCard(
            id = "card-$index",
            english = "I visit the language museum number $index every week.",
            persian = "ترجمه‌ی یکتای شماره‌ی $index",
            ipa = null,
            vocab = emptyList(),
            translatePending = false,
            topicId = topic
        )
    }

    @Test fun `final exam has thirty questions and covers every topic`() {
        val quiz = QuizGenerator().generate(
            deckId = "course",
            partIndex = 1,
            partCards = cards,
            seed = 42L,
            questionCount = 30,
            requiredTopicIds = topics
        )
        assertEquals(30, quiz.total)
        val topicById = cards.associate { it.id to it.topicId }
        val covered = quiz.questions.mapNotNull { topicById[it.cardId] }.toSet()
        assertTrue(covered.containsAll(topics))
    }

    @Test fun `practice can be configured for ten questions without topic requirements`() {
        val quiz = QuizGenerator().generate(
            deckId = "course",
            partIndex = 1,
            partCards = cards,
            seed = 7L,
            questionCount = 10
        )
        assertEquals(10, quiz.total)
    }

    @Test fun `difficulty-weighted practice favors harder cards`() {
        val difficultyCards = (0 until 40).map { index ->
            QuizCard(
                id = "weighted-$index",
                english = "I read the book number $index today.",
                persian = "ترجمه‌ی شماره‌ی $index",
                ipa = null,
                vocab = emptyList(),
                translatePending = false,
                difficulty = if (index < 20) 1.0 else 0.0
            )
        }
        val quiz = QuizGenerator().generate(
            deckId = "course",
            partIndex = 1,
            partCards = difficultyCards,
            seed = 1234L,
            questionCount = 10,
            difficultyWeighted = true
        )
        val harderCount = quiz.questions.count { it.cardId.removePrefix("weighted-").toInt() < 20 }
        assertTrue(harderCount > 5)
    }
}
