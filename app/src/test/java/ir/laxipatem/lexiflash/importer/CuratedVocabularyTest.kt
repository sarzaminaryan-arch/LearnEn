package ir.laxipatem.lexiflash.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CuratedVocabularyTest {
    @Test
    fun `subtitle import receives only known translated keywords`() {
        val result = ImportService().importSingleFile(
            bytes = "1\n00:00:01,000 --> 00:00:03,000\nWe must find a way through space and time.\n".toByteArray(),
            fileName = "lesson.srt",
            fallbackTitle = "lesson"
        ).getOrThrow()

        assertEquals(1, result.cards.size)
        val keywords = result.cards.single().vocab.associate { it.word to it.meaning }
        assertEquals("باید؛ ناچار بودن", keywords["must"])
        assertEquals("پیدا کردن", keywords["find"])
        assertEquals("راه؛ روش", keywords["way"])
        assertEquals("فضا؛ جا", keywords["space"])
        assertEquals("زمان؛ بار (مرتبه)", keywords["time"])
        assertTrue("unlisted terms are never guessed", "through" !in keywords)
    }

    @Test
    fun `vocabulary limits repetitions and keeps original word order`() {
        val words = CuratedVocabulary.forSentence("Time, time, time. Find a way and remember it.")
        assertEquals(listOf("Time", "Find", "way", "remember"), words.map { it.word })
    }
}
