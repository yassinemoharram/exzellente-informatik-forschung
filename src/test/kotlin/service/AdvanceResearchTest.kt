
package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * Tests for the "Advance Research" action.
 *
 * Verifies successful research actions, invalid operations,
 * central literature updates, action logging, and endgame behavior.
 */
class AdvanceResearchTest {

    /**
     * Tests that a research card is successfully moved from the
     * player's hand to the corresponding research stack.
     * Verifies that exactly one action point is deducted.
     */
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

    /**
     * Tests that advancing research is rejected when the player
     * has no action points remaining.
     * Verifies that an IllegalArgumentException is thrown and
     * the player's hand and research stacks remain unchanged.
     */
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
            faculty.researchActivity.getValue(ResearchArea.AI).isEmpty()
        )
    }

    /**
     * Tests that a player cannot advance research using a card
     * that is not present in their hand.
     * Verifies that the action is rejected without changing
     * the player's action points or research stacks.
     */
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
            faculty.researchActivity.getValue(ResearchArea.AI).isEmpty()
        )
    }

    /**
     * Tests that advancing research without an active game
     * throws an IllegalStateException.
     */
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

    /**
     * Tests that advancing research draws a new card from
     * the draw stack and adds it to the central literature.
     * Verifies that the drawn card is removed from the draw stack.
     */
    @Test
    fun testCentralLiteratureGetsNewCard() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()

        val handCard = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )
        val newCard = ResearchCard(
            ResearchArea.SE,
            ResearchTopic.TWO
        )

        faculty.handCards.add(handCard)
        game.faculties.add(faculty)
        game.drawStack.push(newCard)
        rootService.currentGame = game

        rootService.playerActionService.advanceResearch(handCard)

        assertTrue(game.drawStack.isEmpty())
        assertEquals(1, game.centralLiterature.size)
        assertSame(newCard, game.centralLiterature[0])
    }

    /**
     * Tests that the central literature contains at most six cards.
     * Verifies that the oldest card is removed when a new card
     * is added to an already full central literature.
     * The remaining cards must preserve their original order.
     */
    @Test
    fun testCentralLiteratureMaximumSixCards() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()

        val handCard = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )
        faculty.handCards.add(handCard)
        game.faculties.add(faculty)

        val oldCards = (1..6).map {
            ResearchCard(ResearchArea.AI, ResearchTopic.TWO)
        }
        game.centralLiterature.addAll(oldCards)

        val newCard = ResearchCard(
            ResearchArea.SE,
            ResearchTopic.THREE
        )
        game.drawStack.push(newCard)
        rootService.currentGame = game

        rootService.playerActionService.advanceResearch(handCard)

        // Die zentrale Literatur enthält weiterhin maximal sechs Karten.
        assertEquals(6, game.centralLiterature.size)

        // Das ursprüngliche erste Kartenobjekt wurde entfernt.
        assertFalse(game.centralLiterature.any { it === oldCards[0] })
        assertSame(oldCards[0], game.discardStack.peek())
        assertEquals(1, game.discardStack.size)

        // Die bisherige zweite Karte ist jetzt die erste.
        assertSame(oldCards[1], game.centralLiterature[0])

        // Die neue Karte wurde am Ende eingefügt.
        assertSame(newCard, game.centralLiterature.last())
    }

    /**
     * Tests that successfully advancing research creates
     * an entry in the action log.
     * Verifies that the entry contains the player's name
     * and the performed action.
     */
    @Test
    fun testActionIsLogged() {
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

        val entries = rootService.actionLogService.getEntries()

        assertEquals(1, entries.size)
        assertTrue(entries[0].contains("Spieler 1"))
        assertTrue(entries[0].contains("Forschung vorangetrieben"))
    }

    /**
     * Tests that drawing the last card starts the endgame.
     * Verifies that the last card is added to the central literature
     * and that one additional turn remains in a two-player game.
     */
    @Test
    fun testLastDrawCardStartsEndgame() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty1 = Faculty("Spieler 1")
        val faculty2 = Faculty("Spieler 2")

        faculty1.resetActionPoints()
        faculty1.handCards.add(
            ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        )

        game.faculties.addAll(listOf(faculty1, faculty2))

        val lastCard = ResearchCard(
            ResearchArea.SE,
            ResearchTopic.TWO
        )
        game.drawStack.push(lastCard)
        rootService.currentGame = game

        rootService.playerActionService.advanceResearch(
            faculty1.handCards.first()
        )

        // Die letzte Karte wurde gezogen.
        assertTrue(game.drawStack.isEmpty())

        // Sie wurde der zentralen Literatur hinzugefügt.
        assertSame(lastCard, game.centralLiterature.last())

        // Bei zwei Spielern bleibt nur ein weiterer Zug.
        assertEquals(1, game.endgameTurnsLeft)
    }
}
