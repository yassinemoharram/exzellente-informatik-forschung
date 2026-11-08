
package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.*

/**
 * Tests the handling of invalid player actions.
 *
 * Verifies that invalid actions are rejected, appropriate error
 * messages are displayed, and the game state remains unchanged.
 * Also checks that players can continue after an invalid action.
 */
class UnerlaubteAktionTest {

    /**
     * Creates a test game with two players.
     *
     * Registers the game in RootService.
     *
     * @return a pair containing the root service and the created game
     */
    private fun createGame(): Pair<RootService, FacultyGame> {
        val rootService = RootService()
        val game = FacultyGame()

        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))
        rootService.currentGame = game

        return Pair(rootService, game)
    }

    /**
     * Records error messages sent through the Refreshable interface.
     *
     * Used to verify that invalid actions notify the GUI
     * with an appropriate error message.
     */
    private class ErrorRecorder : Refreshable {
        var message: String? = null

        /**
         * Stores the received error message for verification.
         *
         * @param message the error message reported by the service
         */
        override fun meldeFehler(message: String) {
            this.message = message
        }
    }

    /**
     * Tests that an action is rejected when the player
     * has insufficient action points.
     *
     * Verifies that an error message is generated and
     * the player's hand, action points, and draw stack remain unchanged.
     */
    @Test
    fun testNotEnoughActionPoints() {
        val (rootService, game) = createGame()
        val faculty = game.faculties[0]
        faculty.actionPoints = 0

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )
        game.drawStack.push(card)

        val recorder = ErrorRecorder()
        rootService.addRefreshable(recorder)

        rootService.playerActionService.neueIdeenGewinnen()

        assertEquals("Nicht genug AP vorhanden.", recorder.message)
        assertEquals(0, faculty.actionPoints)
        assertTrue(faculty.handCards.isEmpty())
        assertEquals(1, game.drawStack.size)
        assertSame(card, game.drawStack.peek())
    }

    /**
     * Tests that a player can perform an action successfully
     * after a previous attempt was rejected.
     *
     * Verifies that the action succeeds once sufficient
     * action points become available.
     */
    @Test
    fun testPlayerCanContinueAfterError() {
        val (rootService, game) = createGame()
        val faculty = game.faculties[0]
        faculty.actionPoints = 0

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )
        game.drawStack.push(card)

        val recorder = ErrorRecorder()
        rootService.addRefreshable(recorder)

        // Erste Aktion ist nicht erlaubt.
        rootService.playerActionService.neueIdeenGewinnen()

        assertNotNull(recorder.message)
        assertTrue(faculty.handCards.isEmpty())

        // Spieler erhält wieder einen Aktionspunkt.
        faculty.actionPoints = 1

        // Jetzt darf er dieselbe Aktion ausführen.
        rootService.playerActionService.neueIdeenGewinnen()

        assertEquals(0, faculty.actionPoints)
        assertEquals(1, faculty.handCards.size)
        assertSame(card, faculty.handCards[0])
    }

    /**
     * Tests that a card cannot be discarded if it is not
     * present in the current player's hand.
     *
     * Verifies that an IllegalArgumentException is thrown
     * and the game state remains unchanged.
     */
    @Test
    fun testDiscardCardNotInHand() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()

        game.faculties.add(faculty)
        rootService.currentGame = game

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )

        // Die Karte befindet sich nicht auf der Hand.
        assertTrue(faculty.handCards.isEmpty())

        // Die Aktion muss abgelehnt werden.
        val exception = assertFailsWith<IllegalArgumentException> {
            rootService.playerActionService.discardCard(card)
        }

        assertEquals(
            "Diese Karte befindet sich nicht auf deiner Hand.",
            exception.message
        )

        // Der Spielzustand bleibt unverändert.
        assertTrue(faculty.handCards.isEmpty())
        assertTrue(game.discardStack.isEmpty())
        assertEquals(2, faculty.actionPoints)
    }
}
