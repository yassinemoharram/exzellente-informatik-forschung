

package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * Tests for the "Use Literature" action in PlayerActionService.
 * Verifies successful execution, action point requirements,
 * card selection, and preservation of the game state after invalid actions.
 */
class PlayerActionServiceTest {

    /**
     * Tests the successful execution of the "Use Literature" action.
     * Verifies that the selected card is removed from the central literature,
     * added to the corresponding research stack, and costs two action points.
     */
    @Test
    fun testUseLiterature() {
        val rootService = RootService()
        val game = FacultyGame()

        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()

        game.faculties.add(faculty)

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )

        game.centralLiterature.add(card)
        rootService.currentGame = game

        rootService.playerActionService.useLiterature(0)

        assertTrue(game.centralLiterature.isEmpty())
        assertEquals(0, faculty.actionPoints)
        assertEquals(card, faculty.researchActivity[ResearchArea.AI]?.peek())
    }

    /**
     * Tests that "Use Literature" is rejected when the player
     * has fewer than two action points.
     * Verifies that an IllegalArgumentException is thrown and
     * the game state remains unchanged.
     */
    @Test
    fun testNotEnoughActionPoints() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")

        faculty.actionPoints = 1
        game.faculties.add(faculty)

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )

        game.centralLiterature.add(card)
        rootService.currentGame = game

        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.useLiterature(0)
        }

        // Bei fehlgeschlagener Aktion darf sich nichts ändern.
        assertEquals(1, faculty.actionPoints)
        assertEquals(1, game.centralLiterature.size)
        assertTrue(faculty.researchActivity[ResearchArea.AI]!!.isEmpty())
    }

    /**
     * Tests that "Use Literature" cannot be performed
     * when the central literature is empty.
     * Verifies that the action throws an IllegalArgumentException
     * without changing the player's action points or research stacks.
     */
    @Test
    fun testEmptyCentralLiterature() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")

        faculty.resetActionPoints()
        game.faculties.add(faculty)
        rootService.currentGame = game

        // Die zentrale Literatur ist leer.
        assertTrue(game.centralLiterature.isEmpty())

        // Die Aktion darf nicht ausgeführt werden.
        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.useLiterature(0)
        }

        // Die Aktionspunkte bleiben unverändert.
        assertEquals(2, faculty.actionPoints)
        assertTrue(faculty.researchActivity.values.all { it.isEmpty() })
    }

    /**
     * Tests that remaining literature cards shift left
     * after a card is removed from the middle of the central literature.
     * Verifies that the order of the remaining cards is preserved
     * and the selected card is moved to the correct research stack.
     */
    @Test
    fun testRemainingLiteratureCardsShiftLeft() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()
        game.faculties.add(faculty)

        val card1 = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        val card2 = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        val card3 = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)

        game.centralLiterature.addAll(listOf(card1, card2, card3))
        rootService.currentGame = game

        // Die mittlere Karte verwenden.
        rootService.playerActionService.useLiterature(1)

        // Die übrigen Karten rücken nach links.
        assertEquals(2, game.centralLiterature.size)
        assertSame(card1, game.centralLiterature[0])
        assertSame(card3, game.centralLiterature[1])

        // Die ausgewählte Karte liegt auf dem Forschungsstapel.
        assertSame(card2, faculty.researchActivity[ResearchArea.AI]?.peek())
    }

    /**
     * Tests that an invalid central literature index is rejected.
     * Verifies that an IllegalArgumentException is thrown
     * and the player's action points, literature cards,
     * and research stacks remain unchanged.
     */
    @Test
    fun testInvalidLiteratureIndex() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()
        game.faculties.add(faculty)

        val card = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        game.centralLiterature.add(card)
        rootService.currentGame = game

        // Es gibt nur die Kartenposition 0, nicht 5.
        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.useLiterature(5)
        }

        // Der Spielzustand darf sich nicht verändern.
        assertEquals(2, faculty.actionPoints)
        assertEquals(1, game.centralLiterature.size)
        assertSame(card, game.centralLiterature[0])
        assertTrue(faculty.researchActivity.values.all { it.isEmpty() })
    }
}
