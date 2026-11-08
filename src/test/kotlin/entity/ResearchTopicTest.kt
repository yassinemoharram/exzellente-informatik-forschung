package entity
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Tests for [ResearchTopic], the enum of card ranks.
 */
class ResearchTopicTest {
    /**
     * Checks that every rank returns the label printed on the card.
     *
     * Number cards return their digit, face cards and the ace return a
     * single letter. If a string in [ResearchTopic.toString] has a typo,
     * this test fails.
     */
    @Test
    fun toStringReturnsCardLabel() {
        assertEquals("2", ResearchTopic.TWO.toString())
        assertEquals("3", ResearchTopic.THREE.toString())
        assertEquals("4", ResearchTopic.FOUR.toString())
        assertEquals("5", ResearchTopic.FIVE.toString())
        assertEquals("6", ResearchTopic.SIX.toString())
        assertEquals("7", ResearchTopic.SEVEN.toString())
        assertEquals("8", ResearchTopic.EIGHT.toString())
        assertEquals("9", ResearchTopic.NINE.toString())
        assertEquals("10", ResearchTopic.TEN.toString())
        assertEquals("J", ResearchTopic.JACK.toString())
        assertEquals("Q", ResearchTopic.QUEEN.toString())
        assertEquals("K", ResearchTopic.KING.toString())
        assertEquals("A", ResearchTopic.ACE.toString())
    }

    /**
     * Checks that a suit has exactly 13 ranks (2-10, J, Q, K, A).
     *
     * Fails if an entry is added or removed by accident.
     */
    @Test
    fun hasThirteenRanks() {
        assertEquals(13, ResearchTopic.entries.size)
    }
}