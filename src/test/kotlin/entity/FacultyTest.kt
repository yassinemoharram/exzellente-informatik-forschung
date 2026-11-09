package entity

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Prüft das Hinzufügen von Forschungskarten und das Zurücksetzen der Aktionspunkte.
 */
class FacultyTest {
    private lateinit var faculty: Faculty
    private lateinit var card : ResearchCard

    /**
     * Vorbereitung der Lehrkräfte und der Prüfungsunterlagen für die Tests
     */
    @BeforeTest
    fun setUp(){
        faculty = Faculty("informatik")
        card = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
    }

    /**
     *
     *Dies testet, ob das Hinzufügen einer Karte tatsächlich richtig funktioniert
     *
     */
    @Test
    fun addResearchTest() {
        faculty.addResearch(card)
        val stack = faculty.researchActivity.getValue(card.suit)
        assertEquals(card,stack.peek() )
    }
    /**
     *
     *Das testet, ob das Zurücksetzen der Aktionspunkte tatsächlich richtig funktioniert
     *
     */
    @Test
    fun testResetActionPoints() {
        faculty.actionPoints = 0

        faculty.resetActionPoints()

        assertEquals(2, faculty.actionPoints)
    }
    /**
     * Tests whether adding a research card increases the stack size.
     */
    @Test
    fun testResearchStackSize() {
        faculty.addResearch(card)
        val stack = faculty.researchActivity.getValue(card.suit)
        assertEquals(1, stack.size)
    }
    /**
     * A second card of the same area is put on top of the first one,
     * so the stack grows and the newest card is on top.
     */
    @Test
    fun addResearchPutsNewCardOnTop() {
        val second = ResearchCard(ResearchArea.AI, ResearchTopic.TWO)
        faculty.addResearch(card)
        faculty.addResearch(second)

        val stack = faculty.researchActivity.getValue(ResearchArea.AI)

        assertEquals(second, stack.peek())
        assertEquals(2, stack.size)
    }

    /**
     * A card only goes onto the stack of its own research area.
     * The stacks of the other three areas stay empty.
     */
    @Test
    fun addResearchOnlyChangesStackOfItsArea() {
        faculty.addResearch(card)

        ResearchArea.entries
            .filter { it != card.suit }
            .forEach { assertTrue(faculty.researchActivity.getValue(it).isEmpty()) }
    }
}