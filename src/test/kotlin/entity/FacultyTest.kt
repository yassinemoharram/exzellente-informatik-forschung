package entity

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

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
        val stack = faculty.researchActivity[card.suit]!!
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
        val stack = faculty.researchActivity[card.suit]!!
        assertEquals(1, stack.size)
    }
}