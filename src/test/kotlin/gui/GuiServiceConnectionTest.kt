package gui

import entity.FacultyGame
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import service.BrettVorbereitung
import service.Refreshable
import service.RootService

/**
 * Prüft die Verbindung zwischen vorbereiteten Spieldaten, Services und GUI-Callbacks.
 */
class GuiServiceConnectionTest {

    /**
     * Tests that the prepared game is correctly connected
     * to the RootService.
     */
    @Test
    fun testGameConnection() {
        val rootService = RootService()
        val preparation = BrettVorbereitung()

        preparation.prepareBoard(listOf("Mohamed", "Berke"))
        rootService.currentGame = preparation.facultyGame

        assertSame(preparation.facultyGame, rootService.currentGame)
        assertEquals(2, rootService.currentGame!!.faculties.size)
    }

    /**
     * Tests that real game data contains five hand cards
     * per player and six central literature cards.
     */
    @Test
    fun testRealGameData() {
        val preparation = BrettVorbereitung()
        preparation.prepareBoard(listOf("Mohamed", "Berke"))

        val game = preparation.facultyGame

        assertEquals(5, game.faculties[0].handCards.size)
        assertEquals(5, game.faculties[1].handCards.size)
        assertEquals(6, game.centralLiterature.size)
    }

    /**
     * Tests that a registered Refreshable receives
     * notifications when the active player changes.
     */
    @Test
    fun testRefreshAfterTurnChanged() {
        val rootService = RootService()
        val game = FacultyGame()
        rootService.currentGame = game
        rootService.addRefreshable(object : Refreshable {})

        game.faculties.add(entity.Faculty("Mohamed"))
        game.faculties.add(entity.Faculty("Berke"))

        var refreshCalled = false

        val refreshable = object : Refreshable {
            override fun refreshAfterTurnChanged() {
                refreshCalled = true
            }
        }

        rootService.addRefreshable(refreshable)

        game.faculties[0].actionPoints = 0
        rootService.gameService.endTurn()

        assertTrue(refreshCalled)
        assertEquals(1, game.facultyAtTurn)
    }
}