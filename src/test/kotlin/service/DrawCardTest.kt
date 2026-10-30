package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.*

class DrawCardTest {

    private lateinit var rootService: RootService
    private lateinit var game: FacultyGame

    // Vor jedem Test bauen wir ein frisches Spiel mit genau zwei Spielern auf
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        game = FacultyGame()

        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))

        rootService.currentGame = game

    }

    // testEmptyStack(): Prüft, dass bei einem leeren Stapel einfach nichts passiert
    // Die Hand bleibt leer und die letzte Runde startet nicht (weil, Nachziehstapel leer)
    @Test
    fun testEmptyStack() {
        rootService.gameService.drawCard()

        assertTrue(game.drawStack.isEmpty())
        assertTrue(game.faculties[0].handCards.isEmpty())
        // -1 heißt hier die letzte Runde hat noch nicht begonnen
        assertEquals(-1, game.endgameTurnsLeft)
    }

    // testDrawCard(): es liegen 2 Karten bereit (Die oberste wird gezogen),aber da noch eine übrig ist, startet die letzte Runde noch nicht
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

    // testLastCard(): hier liegt nur eine einzige Karte auf dem Stapel
    // Sobald die gezogen wird, ist der Stapel leer und die letzte Runde muss starten
    @Test
    fun testLastCard() {
        val card = ResearchCard(ResearchArea.AI, ResearchTopic.KING)
        game.drawStack.push(card)

        rootService.gameService.drawCard()

        assertTrue(game.drawStack.isEmpty())
        assertEquals(1, game.faculties[0].handCards.size)
        assertEquals(card, game.faculties[0].handCards[0])
        // Die 2 steht für 2 Spiler (weil wir oben genau 2 Spieler (Fakultäten) erstellt haben)
        assertEquals(2, game.endgameTurnsLeft)
    }

}