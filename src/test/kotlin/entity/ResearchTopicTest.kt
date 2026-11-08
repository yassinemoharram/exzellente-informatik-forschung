package entity
import kotlin.test.Test
import kotlin.test.assertEquals

class ResearchTopicTest {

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

    @Test
    fun hasThirteenRanks() {
        assertEquals(13, ResearchTopic.entries.size)
    }
}