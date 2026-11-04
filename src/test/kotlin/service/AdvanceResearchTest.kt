
package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class AdvanceResearchTest {

    @Test
    fun testAdvanceResearchSuccessfully() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )

        faculty.handCards.add(card)
        game.faculties.add(faculty)
        rootService.currentGame = game

        rootService.playerActionService.advanceResearch(card)

        // Karte wurde aus der Hand entfernt.
        assertTrue(faculty.handCards.isEmpty())

        // Karte liegt auf dem richtigen Forschungsstapel.
        assertSame(
            card,
            faculty.researchActivity[ResearchArea.AI]?.peek()
        )

        // Genau 1 Aktionspunkt wurde abgezogen.
        assertEquals(1, faculty.actionPoints)
    }

    @Test
    fun testNotEnoughActionPoints() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.actionPoints = 0

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )

        faculty.handCards.add(card)
        game.faculties.add(faculty)
        rootService.currentGame = game

        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.advanceResearch(card)
        }

        // Spielzustand bleibt unverändert.
        assertEquals(0, faculty.actionPoints)
        assertTrue(card in faculty.handCards)
        assertTrue(
            faculty.researchActivity[ResearchArea.AI]!!.isEmpty()
        )
    }

    @Test
    fun testCardNotInHand() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )

        game.faculties.add(faculty)
        rootService.currentGame = game

        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.advanceResearch(card)
        }

        assertEquals(2, faculty.actionPoints)
        assertTrue(
            faculty.researchActivity[ResearchArea.AI]!!.isEmpty()
        )
    }

    @Test
    fun testNoGameStarted() {
        val rootService = RootService()

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )

        assertThrows(IllegalStateException::class.java) {
            rootService.playerActionService.advanceResearch(card)
        }
    }
}
