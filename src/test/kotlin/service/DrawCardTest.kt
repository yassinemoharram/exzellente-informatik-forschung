package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.*

/**
 * Tests für Karten Ziehen (DrawCard)
 */
class DrawCardTest {

    private lateinit var rootService: RootService
    private lateinit var game: FacultyGame

    /**
     * vor jedem Test ein Spiel mit 2 Spielern bauen
     */

    @BeforeTest
    fun setUp() {
        rootService = RootService()
        game = FacultyGame()

        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))

        rootService.currentGame = game

    }

    /**
     * prüft, dass bei einem leeren Stapel einfach nichts passiert
     * Die Hand bleibt leer und die letzte Runde startet nicht (weil, Nachziehstapel leer)
      */
    @Test
    fun testEmptyStack() {
        rootService.gameService.drawCard()

        assertTrue(game.drawStack.isEmpty())
        assertTrue(game.faculties[0].handCards.isEmpty())
        // -1 heißt hier die letzte Runde hat noch nicht begonnen
        assertEquals(-1, game.endgameTurnsLeft)
    }

    /**
     * es liegen 2 Karten bereit (Die oberste wird gezogen)
     * aber da noch eine übrig ist, startet die letzte Runde noch nicht
      */
    @Test
    fun testDrawCard() {
        val card1 = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        val card2 = ResearchCard(ResearchArea.SE, ResearchTopic.TWO)

        game.drawStack.push(card1)
        game.drawStack.push(card2)

        rootService.gameService.drawCard()

        assertEquals(1, game.drawStack.size)
        assertEquals(1, game.faculties[0].handCards.size)
        // card2 lag zuletzt auf dem Stapel (ganz oben ) und muss jetzt auf der Hand sein
        assertEquals(card2, game.faculties[0].handCards[0])
        assertEquals(-1, game.endgameTurnsLeft)
    }

    /**
     * hier liegt nur eine einzige Karte auf dem Stapel
     *sobald die gezogen wird, ist der Stapel leer und die letzte Runde muss starten
      */
    @Test
    fun testLastCard() {
        val card = ResearchCard(ResearchArea.AI, ResearchTopic.KING)
        game.drawStack.push(card)

        rootService.gameService.drawCard()

        assertTrue(game.drawStack.isEmpty())
        assertEquals(1, game.faculties[0].handCards.size)
        assertEquals(card, game.faculties[0].handCards[0])
        //bei 2 Spielern hat nur der andere Spieler noch einen Zug
        assertEquals(1, game.endgameTurnsLeft)
    }

}