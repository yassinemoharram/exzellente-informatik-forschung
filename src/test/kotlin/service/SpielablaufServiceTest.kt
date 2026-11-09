package service

import entity.Faculty
import entity.FacultyGame
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Prüft die Aktionspunkte, Zugwechsel und Endbedingungen des Spielablaufs.
 */
class SpielablaufServiceTest {

    private lateinit var rootService: RootService
    private lateinit var gameService: GameService
    private lateinit var game: FacultyGame

    /**
     * Creates a new game with three players before each test.
     * The first player starts with 2 action points.
     */
    @BeforeEach
    fun setup() {
        rootService = RootService()
        gameService = rootService.gameService

        game = FacultyGame()

        game.faculties.add(Faculty("Player 1"))
        game.faculties.add(Faculty("Player 2"))
        game.faculties.add(Faculty("Player 3"))

        game.facultyAtTurn = 0
        game.faculties[0].resetActionPoints()

        rootService.currentGame = game
    }

    /**
     * Checks that the first player starts with 2 action points.
     */
    @Test
    fun testInitialActionPoints() {
        assertEquals(2, gameService.getRemainingActionPoints())
    }

    /**
     * Checks that spending 1 action point leaves 1 remaining.
     */
    @Test
    fun testSpendActionPoints() {
        gameService.spendActionPoints(1)

        assertEquals(1, gameService.getRemainingActionPoints())
    }

    /**
     * Checks that a player cannot spend more action points
     * than they currently have.
     */
    @Test
    fun testNotEnoughActionPoints() {
        assertThrows(IllegalArgumentException::class.java) {
            gameService.spendActionPoints(3)
        }
    }


    /**
     * Checks that ending a turn switches to the next player.
     * The next player must receive 2 action points.
     */
    @Test
    fun testNextPlayer() {
        gameService.spendActionPoints(2)
        gameService.endTurn()

        assertEquals(1, game.facultyAtTurn)
        assertEquals("Player 2", gameService.getCurrentFaculty().name)
        assertEquals(2, gameService.getRemainingActionPoints())
    }

    /**
     * Checks that accessing the current player fails
     * when the game contains no players.
     */
    @Test
    fun testGetCurrentFacultyWithNoPlayers() {
        game.faculties.clear()

        assertThrows(IllegalArgumentException::class.java) {
            gameService.getCurrentFaculty()
        }
    }

    /**
     * Checks that action costs must be positive.
     */
    @Test
    fun testCanPerformActionWithInvalidCost() {
        assertThrows(IllegalArgumentException::class.java) {
            gameService.canPerformAction(0)
        }

        assertThrows(IllegalArgumentException::class.java) {
            gameService.canPerformAction(-1)
        }
    }

    /**
     * Checks that an action cannot be performed
     * when the player has insufficient action points.
     */
    @Test
    fun testCanPerformActionWithInsufficientPoints() {
        assertFalse(gameService.canPerformAction(3))
    }

    /**
     * Checks that spending zero or negative
     * action points is not allowed.
     */
    @Test
    fun testSpendActionPointsWithInvalidCost() {
        assertThrows(IllegalArgumentException::class.java) {
            gameService.spendActionPoints(0)
        }

        assertThrows(IllegalArgumentException::class.java) {
            gameService.spendActionPoints(-1)
        }
    }

    /**
     * Checks that turns rotate through all players
     * when the final round has not started.
     */
    @Test
    fun testPlayerRotationNormal() {
        game.endgameTurnsLeft = -1

        repeat(3) {
            gameService.spendActionPoints(2)
            game.nextFaculty()
        }

        assertEquals(0, game.facultyAtTurn)
        assertEquals("Player 1", gameService.getCurrentFaculty().name)
        assertEquals(2, gameService.getRemainingActionPoints())
    }

    /**
     * Checks that the game ends after the final round
     * without returning to the first player.
     */
    @Test
    fun testPlayerRotationFinalRound() {
        gameService.spendActionPoints(2)
        assertFalse(gameService.endTurn())

        assertEquals(1, game.facultyAtTurn)
        assertEquals(1, game.endgameTurnsLeft)

        gameService.spendActionPoints(2)
        assertFalse(gameService.endTurn())

        assertEquals(2, game.facultyAtTurn)
        assertEquals(0, game.endgameTurnsLeft)

        gameService.spendActionPoints(2)
        assertTrue(gameService.endTurn())

        assertEquals(2, game.facultyAtTurn)
        assertTrue(gameService.isGameFinished())
    }

    /**
     * Checks that the GUI is notified when action points change.
     */
    @Test
    fun testRefreshAfterActionPointsChanged() {
        var notificationReceived = false

        val refreshable = object : Refreshable {
            override fun refreshAfterActionPointsChanged() {
                notificationReceived = true
            }
        }

        gameService.addRefreshable(refreshable)

        gameService.spendActionPoints(1)

        assertTrue(notificationReceived)
    }

    /**
     * Checks that the GUI is notified when the current player changes.
     */
    @Test
    fun testRefreshAfterTurnChanged() {
        var notificationReceived = false

        val refreshable = object : Refreshable {
            override fun refreshAfterTurnChanged() {
                notificationReceived = true
            }
        }

        gameService.addRefreshable(refreshable)

        gameService.spendActionPoints(2)
        gameService.endTurn()

        assertTrue(notificationReceived)
    }
}
