package service

import entity.Faculty
import entity.FacultyGame
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GameServiceTest {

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

    /** Checks that a newly started game is stored as the current game. */
    @Test
    fun testStartNewGameStoresCurrentGame() {
        val startedGame = gameService.startNewGame()

        assertSame(startedGame, rootService.currentGame)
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
     * Checks that a player cannot end their turn
     * while action points are still available.
     */
    @Test
    fun testCannotEndTurnWithActionPoints() {
        assertFalse(gameService.canEndTurn())

        assertThrows(IllegalArgumentException::class.java) {
            gameService.endTurn()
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
     * Checks that turns rotate through all players.
     * After the last player, the game returns to the first player.
     */
    @Test
    fun testPlayerRotation() {
        repeat(3) {
            gameService.spendActionPoints(2)
            gameService.endTurn()
        }

        assertEquals(0, game.facultyAtTurn)
        assertEquals("Player 1", gameService.getCurrentFaculty().name)
        assertEquals(2, gameService.getRemainingActionPoints())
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