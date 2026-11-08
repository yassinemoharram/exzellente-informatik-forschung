
package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests the endgame functionality of GameService.
 *
 * Verifies the initialization of the endgame, the remaining
 * turns for different player counts, and the behavior after
 * the game has finished.
 */
class GameServiceTest {

    /**
     * Sets the current player's remaining action points to zero.
     *
     * This prepares the test game for a valid turn transition.
     *
     * @param game the current test game
     */
    private fun useAllActionPoints(game: FacultyGame) {
        game.faculties[game.facultyAtTurn].actionPoints = 0
    }

    /**
     * Verifies that the endgame has not started in a newly created game.
     * The initial endgame turn counter must be -1.
     */
    @Test
    fun testEndgameNotStarted() {
        val game = FacultyGame()

        // Die letzte Runde hat noch nicht begonnen.
        assertEquals(-1, game.endgameTurnsLeft)
    }

    /**
     * Tests that the endgame starts when the draw stack is empty
     * in a game with four faculties.
     *
     * Verifies that three final turns remain.
     */
    @Test
    fun testEndgameStartsWithFourFaculties() {
        val rootService = RootService()
        val game = FacultyGame()

        // Vier Fakultäten erstellen.
        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))
        game.faculties.add(Faculty("Spieler 3"))
        game.faculties.add(Faculty("Spieler 4"))

        rootService.currentGame = game

        // Der Nachziehstapel ist leer.
        rootService.gameService.checkForEndgame()

        // Drei andere Fakultäten bekommen einen letzten Zug.
        assertEquals(3, game.endgameTurnsLeft)
    }

    /**
     * Tests that a three-player game ends after all remaining
     * final turns have been completed.
     */
    @Test
    fun testGameEndsAfterFinalTurns() {
        val rootService = RootService()
        val game = FacultyGame()

        repeat(3) {
            game.faculties.add(Faculty("Spieler ${it + 1}"))
        }

        rootService.currentGame = game

        // Spieler 1 hat die letzte Karte gezogen.
        rootService.gameService.checkForEndgame()
        assertEquals(2, game.endgameTurnsLeft)

        // Spieler 1 beendet seinen Zug.
        useAllActionPoints(game)
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 2 beendet seinen letzten Zug.
        useAllActionPoints(game)
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 3 beendet seinen letzten Zug.
        useAllActionPoints(game)
        assertTrue(rootService.gameService.finishTurn())
    }

    /**
     * Tests that a four-player game finishes after the current
     * player and all three remaining players end their turns.
     */
    @Test
    fun testGameEndsWithFourFaculties() {
        val rootService = RootService()
        val game = FacultyGame()

        repeat(4) {
            game.faculties.add(Faculty("Spieler ${it + 1}"))
        }

        rootService.currentGame = game

        // Spieler 1 leert den Nachziehstapel.
        rootService.gameService.checkForEndgame()
        assertEquals(3, game.endgameTurnsLeft)

        // Spieler 1 beendet seinen Zug.
        useAllActionPoints(game)
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 2 beendet seinen letzten Zug.
        useAllActionPoints(game)
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 3 beendet seinen letzten Zug.
        useAllActionPoints(game)
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 4 beendet seinen letzten Zug.
        useAllActionPoints(game)
        assertTrue(rootService.gameService.finishTurn())
    }

    /**
     * Verifies that the endgame does not start while cards
     * are still available in the draw stack.
     *
     * The game must continue normally.
     */
    @Test
    fun testEndgameDoesNotStartWhenDrawStackIsNotEmpty() {
        val rootService = RootService()
        val game = FacultyGame()

        // Drei Fakultäten erstellen.
        repeat(3) {
            game.faculties.add(Faculty("Spieler ${it + 1}"))
        }

        // Eine Karte in den Nachziehstapel legen.
        game.drawStack.push(
            ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        )

        rootService.currentGame = game

        // Prüfen, ob die Endphase beginnt.
        rootService.gameService.checkForEndgame()

        // Die letzte Runde darf noch nicht beginnen.
        assertEquals(-1, game.endgameTurnsLeft)

        // Der aktuelle Zug endet, das Spiel läuft weiter.
        useAllActionPoints(game)
        assertFalse(rootService.gameService.finishTurn())

        // Es bleibt beim normalen Spielablauf.
        assertEquals(-1, game.endgameTurnsLeft)
    }

    /**
     * Tests the endgame behavior in a two-player game.
     *
     * Verifies that only one additional turn remains and
     * no new turn starts after the game finishes.
     */
    @Test
    fun testGameEndsWithTwoFaculties() {
        val rootService = RootService()
        val game = FacultyGame()

        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))

        rootService.currentGame = game

        // Spieler 1 hat die letzte Karte gezogen.
        rootService.gameService.checkForEndgame()
        assertEquals(1, game.endgameTurnsLeft)

        // Spieler 1 beendet seinen Zug.
        useAllActionPoints(game)
        assertFalse(rootService.gameService.finishTurn())

        // Jetzt ist Spieler 2 am Zug.
        assertEquals(1, game.facultyAtTurn)

        // Spieler 2 beendet seinen letzten Zug.
        useAllActionPoints(game)
        assertTrue(rootService.gameService.finishTurn())

        // Es wird kein neuer Zug gestartet.
        assertEquals(1, game.facultyAtTurn)
    }

    /**
     * Verifies that no additional turns can be started
     * after the game has finished.
     *
     * The active player must remain unchanged.
     */
    @Test
    fun testNoMoreTurnsAfterGameFinished() {
        val rootService = RootService()
        val game = FacultyGame()

        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))

        rootService.currentGame = game

        // Spieler 1 leert den Nachziehstapel.
        rootService.gameService.checkForEndgame()

        // Spieler 1 beendet seinen Zug.
        useAllActionPoints(game)
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 2 beendet seinen letzten Zug.
        useAllActionPoints(game)
        assertTrue(rootService.gameService.finishTurn())

        // Das Spiel ist dauerhaft beendet.
        assertTrue(rootService.gameService.isGameFinished())

        // Spieler 2 bleibt der letzte Spieler.
        assertEquals(1, game.facultyAtTurn)

        // Auch ein weiterer Aufruf darf keinen Zug starten.
        assertTrue(rootService.gameService.finishTurn())
        assertEquals(1, game.facultyAtTurn)
    }

    /**
     * Tests that the finished game state can be reset.
     *
     * Verifies that isGameFinished returns false after resetting.
     */
    @Test
    fun testResetGameFinished() {
        val rootService = RootService()
        val game = FacultyGame()

        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))
        rootService.currentGame = game

        // Leerer Nachziehstapel: Endphase starten.
        rootService.gameService.checkForEndgame()

        // Spiel bis zum Ende durchführen.
        useAllActionPoints(game)
        assertFalse(rootService.gameService.finishTurn())

        useAllActionPoints(game)
        assertTrue(rootService.gameService.finishTurn())

        assertTrue(rootService.gameService.isGameFinished())

        // Spielende-Zustand zurücksetzen.
        rootService.gameService.resetGameFinished()

        assertFalse(rootService.gameService.isGameFinished())
    }

    /**
     * Verifies that the endgame is initialized only once.
     *
     * Calling checkForEndgame again must not reset
     * the remaining endgame turn counter.
     */
    @Test
    fun testEndgameStartsOnlyOnce() {
        val rootService = RootService()
        val game = FacultyGame()

        repeat(4) {
            game.faculties.add(Faculty("Spieler ${it + 1}"))
        }

        rootService.currentGame = game

        // Endphase starten.
        rootService.gameService.checkForEndgame()
        assertEquals(3, game.endgameTurnsLeft)

        // Zum nächsten Spieler wechseln.
        useAllActionPoints(game)
        assertFalse(rootService.gameService.finishTurn())
        assertEquals(2, game.endgameTurnsLeft)

        // Erneute Prüfung darf den Zähler nicht zurücksetzen.
        rootService.gameService.checkForEndgame()
        assertEquals(2, game.endgameTurnsLeft)
    }

    /**
     * Verifies that starting the endgame does not immediately
     * change the active player or their remaining action points.
     */
    @Test
    fun testEndgameDoesNotImmediatelyChangeFaculty() {
        val rootService = RootService()
        val game = FacultyGame()

        repeat(3) {
            game.faculties.add(Faculty("Spieler ${it + 1}"))
        }

        rootService.currentGame = game
        game.faculties[0].actionPoints = 1

        // Spieler 1 hat die letzte Karte gezogen.
        rootService.gameService.checkForEndgame()

        // Die Endphase wurde gestartet.
        assertEquals(2, game.endgameTurnsLeft)

        // Spieler 1 bleibt am Zug.
        assertEquals(0, game.facultyAtTurn)

        // Der verbleibende Aktionspunkt bleibt erhalten.
        assertEquals(1, game.faculties[0].actionPoints)

        // Das Spiel ist noch nicht beendet.
        assertFalse(rootService.gameService.isGameFinished())
    }
}
