package ir.laxipatem.lexiflash.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Time-overlap pairing between an English and a Persian subtitle track. */
class BilingualPairerTest {

    private val pairer = BilingualPairer()

    @Test
    fun `identical timings pair one to one`() {
        val english = listOf(
            Cue(0L, 2_000L, "Good morning everyone."),
            Cue(2_000L, 4_000L, "The bus is late again.")
        )
        val persian = listOf(
            Cue(0L, 2_000L, "صبح بخیر به همه."),
            Cue(2_000L, 4_000L, "اتوبوس دوباره دیر است.")
        )
        val pairs = pairer.pair(english, persian)
        assertEquals(2, pairs.size)
        assertEquals("صبح بخیر به همه.", pairs[0].persianText)
        assertEquals("اتوبوس دوباره دیر است.", pairs[1].persianText)
    }

    @Test
    fun `overlap above thirty percent pairs`() {
        val english = listOf(Cue(0L, 10_000L, "A rather long English line here."))
        // 4s of the 4s Persian cue is 100% of the shorter cue; it is also 40% of
        // the English line, so either normalisation accepts the pair.
        val persian = listOf(Cue(6_000L, 10_000L, "یک جمله‌ی فارسی کوتاه."))
        val pairs = pairer.pair(english, persian)
        assertNotNull(pairs[0].persianText)
    }

    @Test
    fun `overlap below thirty percent does not pair`() {
        val english = listOf(Cue(0L, 10_000L, "A rather long English line here."))
        // 1s into a 5s Persian cue: 20% of the shorter cue, well below the rule.
        val persian = listOf(Cue(9_000L, 14_000L, "یک جمله‌ی فارسی کوتاه."))
        val pairs = pairer.pair(english, persian)
        assertNull(pairs[0].persianText)
    }

    @Test
    fun `a short persian cue inside a long english cue pairs`() {
        // The English line runs 12s and the Persian line covers only 1s of it.
        // Measured against the English duration that is 8%; measured against the
        // shorter (Persian) cue it is a complete translation, which is what
        // docs/DECISIONS.md specifies.
        val english = listOf(Cue(0L, 12_000L, "A long English sentence with a short translation."))
        val persian = listOf(Cue(1_000L, 2_000L, "ترجمه‌ی کوتاه."))
        val pairs = pairer.pair(english, persian)
        assertEquals("ترجمه‌ی کوتاه.", pairs[0].persianText)
    }

    @Test
    fun `a long persian cue is measured on the shorter english cue`() {
        // The Persian line runs 20s but only the last 0.5s of the 2s English
        // line overlaps: 25% of the shorter cue, so it must stay unpaired.
        val english = listOf(Cue(0L, 2_000L, "Short English line."))
        val persian = listOf(Cue(1_500L, 20_000L, "یک خط فارسی بسیار بلند."))
        assertNull(pairer.pair(english, persian)[0].persianText)
    }

    @Test
    fun `a persian cue covering the whole english cue pairs`() {
        // The Persian line is much longer than the English one but covers all of
        // it; the shorter cue is 100% covered, so the pair is accepted and the
        // reuse flag stops it from being written twice.
        val english = listOf(
            Cue(0L, 2_000L, "Short English line."),
            Cue(2_100L, 4_000L, "Another short line.")
        )
        val persian = listOf(Cue(0L, 20_000L, "یک خط فارسی بسیار بلند."))
        val pairs = pairer.pair(english, persian)
        assertEquals("یک خط فارسی بسیار بلند.", pairs[0].persianText)
        assertTrue(pairs[1].reused)
    }

    @Test
    fun `a persian cue already used is flagged as reused`() {
        val english = listOf(
            Cue(0L, 2_000L, "The first English line."),
            Cue(2_100L, 4_000L, "The second English line.")
        )
        val persian = listOf(Cue(0L, 4_000L, "یک خط فارسی برای هر دو."))
        val pairs = pairer.pair(english, persian)
        assertEquals(2, pairs.size)
        assertTrue("second pairing should be marked reused", pairs[1].reused)
    }

    @Test
    fun `an empty persian track leaves translations null`() {
        val pairs = pairer.pair(listOf(Cue(0L, 1_000L, "Only English here.")), emptyList())
        assertEquals(1, pairs.size)
        assertNull(pairs[0].persianText)
    }

    @Test
    fun `an empty english track yields nothing`() {
        assertTrue(pairer.pair(emptyList(), listOf(Cue(0L, 1_000L, "فقط فارسی"))).isEmpty())
    }

    @Test
    fun `positional pairing maps equal-length tracks`() {
        val english = listOf(Cue(null, null, "One."), Cue(null, null, "Two."))
        val persian = listOf(Cue(null, null, "یک."), Cue(null, null, "دو."))
        val pairs = pairer.pairByPosition(english, persian)
        assertEquals(2, pairs.size)
        assertEquals("یک.", pairs[0].persianText)
        assertEquals("دو.", pairs[1].persianText)
    }

    @Test
    fun `positional pairing keeps every english cue and nulls the extras`() {
        // One PairedCue per English line is what the rest of the pipeline expects;
        // unmatched lines stay in the deck as translation-pending cards.
        val english = listOf(Cue(null, null, "One."), Cue(null, null, "Two."))
        val persian = listOf(Cue(null, null, "یک."))
        val pairs = pairer.pairByPosition(english, persian)
        assertEquals(2, pairs.size)
        assertEquals("یک.", pairs[0].persianText)
        assertNull(pairs[1].persianText)
    }

    @Test
    fun `pairing preserves english order`() {
        val english = listOf(
            Cue(0L, 1_000L, "Alpha line is here."),
            Cue(1_000L, 2_000L, "Beta line is here."),
            Cue(2_000L, 3_000L, "Gamma line is here.")
        )
        val persian = listOf(
            Cue(2_000L, 3_000L, "خط گاما اینجاست."),
            Cue(0L, 1_000L, "خط آلفا اینجاست."),
            Cue(1_000L, 2_000L, "خط بتا اینجاست.")
        )
        val pairs = pairer.pair(english, persian)
        assertEquals(
            listOf("Alpha line is here.", "Beta line is here.", "Gamma line is here."),
            pairs.map { it.english.text }
        )
        assertEquals("خط آلفا اینجاست.", pairs[0].persianText)
    }

    @Test
    fun `overlap fraction is configurable`() {
        val strict = BilingualPairer(minOverlapFraction = 0.9)
        val english = listOf(Cue(0L, 10_000L, "A rather long English line here."))
        // Overlap 5s of a 10s shorter cue is 50%, below a 90% rule.
        val persian = listOf(Cue(5_000L, 25_000L, "یک جمله‌ی فارسی کوتاه."))
        assertNull("50 percent of the shorter cue should fail a 90 percent rule", strict.pair(english, persian)[0].persianText)
    }
}
