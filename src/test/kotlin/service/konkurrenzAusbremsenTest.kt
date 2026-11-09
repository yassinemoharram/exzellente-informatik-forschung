package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.Stack

/**
 * Prüft die Regeln und Zustandsänderungen der Aktion „Konkurrenz ausbremsen“.
 */
class KonkurrenzAusbremsenTest {

    private lateinit var rootService: RootService
    private lateinit var game: FacultyGame
    private lateinit var opponent: Faculty
    private lateinit var researchStack: Stack<ResearchCard>

    private val area = ResearchArea.AI

    /** Erstellt vor jedem Test ein Spiel mit drei Fakultäten und zwei Aktionspunkten. */
    @BeforeEach
    fun setup() {
        rootService = RootService()
        game = FacultyGame()

        game.faculties.add(Faculty("Player 1"))
        game.faculties.add(Faculty("Player 2"))
        game.faculties.add(Faculty("Player 3"))

        game.facultyAtTurn = 0
        game.faculties[0].resetActionPoints()

        rootService.currentGame = game

        opponent = game.faculties[1]
        researchStack = opponent.researchActivity.getValue(area)
    }

    /**
     * Checks that only the top research card is removed.
     */
    @Test
    fun testRemovesTopCard() {
        rootService.addRefreshable(object : Refreshable {})
        val firstCard = ResearchCard(
            area,
            ResearchTopic.entries.first()
        )
        val topCard = ResearchCard(
            area,
            ResearchTopic.entries.last()
        )

        researchStack.push(firstCard)
        researchStack.push(topCard)

        rootService.playerActionService.konkurrenzAusbremsen(
            opponent,
            area
        )

        assertEquals(1, researchStack.size)
        assertSame(firstCard, researchStack.peek())
        assertSame(topCard, game.discardStack.peek())
    }

    /**
     * Checks that the action costs exactly 2 AP.
     */
    @Test
    fun testSpendsTwoActionPoints() {
        val card = ResearchCard(
            area,
            ResearchTopic.entries.first()
        )
        researchStack.push(card)

        rootService.playerActionService.konkurrenzAusbremsen(
            opponent,
            area
        )

        assertEquals(
            0,
            rootService.gameService.getRemainingActionPoints()
        )
    }

    /**
     * Checks that the action fails when no game is active.
     */
    @Test
    fun testNoActiveGame() {
        rootService.currentGame = null

        assertThrows(IllegalStateException::class.java) {
            rootService.playerActionService.konkurrenzAusbremsen(
                opponent,
                area
            )
        }
    }

    /**
     * Checks that an empty research stack is rejected.
     */
    @Test
    fun testEmptyResearchStack() {
        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.konkurrenzAusbremsen(
                opponent,
                area
            )
        }

        assertEquals(2, rootService.gameService.getRemainingActionPoints())
        assertTrue(game.discardStack.isEmpty())
    }

    /**
     * Checks that the action cannot be performed without 2 AP.
     */
    @Test
    fun testNotEnoughActionPoints() {
        val card = ResearchCard(
            area,
            ResearchTopic.entries.first()
        )
        researchStack.push(card)

        rootService.gameService.spendActionPoints(1)

        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.konkurrenzAusbremsen(
                opponent,
                area
            )
        }

        assertEquals(1, rootService.gameService.getRemainingActionPoints())
        assertEquals(1, researchStack.size)
        assertTrue(game.discardStack.isEmpty())
    }

    /**
     * Checks that a player cannot target themselves.
     */
    @Test
    fun testCannotTargetSelf() {
        val currentFaculty = game.faculties[0]

        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.konkurrenzAusbremsen(
                currentFaculty,
                area
            )
        }

        assertEquals(2, rootService.gameService.getRemainingActionPoints())
    }

    /**
     * Checks that the target belongs to the current game.
     */
    @Test
    fun testOpponentMustBelongToGame() {
        val outsider = Faculty("Outsider")

        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.konkurrenzAusbremsen(
                outsider,
                area
            )
        }

        assertEquals(2, rootService.gameService.getRemainingActionPoints())
    }

    /**
     * Checks that the GUI receives a refresh notification.
     */
    @Test
    fun testRefreshAfterKonkurrenzAusbremsen() {
        var notificationReceived = false

        val refreshable = object : Refreshable {
            override fun refreshAfterKonkurrenzAusbremsen() {
                notificationReceived = true
            }
        }

        rootService.addRefreshable(refreshable)

        val card = ResearchCard(
            area,
            ResearchTopic.entries.first()
        )
        researchStack.push(card)

        rootService.playerActionService.konkurrenzAusbremsen(
            opponent,
            area
        )

        assertTrue(notificationReceived)
    }
}
