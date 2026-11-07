
package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.*

/**
 * Tests für den Spielerwechsel (für 2,3 und 4 Spielern)
 */
class SpielerwechselTest {

    private lateinit var rootService: RootService
    private lateinit var game: FacultyGame

    /**
     * Erstellt vor jedem Test ein neues Spiel mit 2 Spielern
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        game = FacultyGame()

        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))

        //Spieler 1 beginnt mit 2 AP
        game.faculties[0].resetActionPoints()

        //Eine Karte auf den Nachziehstapel legen(damit die Endrunde nicht beginnt )
        game.drawStack.push(
            ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        )

        rootService.currentGame = game
    }

    /**
     * Prüft den Spielerwechsel mit 2 Spielern
     */
    @Test
    fun testZweiSpieler() {

        //Spieler 1 verbraucht seine 2 AP
        rootService.gameService.spendActionPoints(2)
        assertEquals(0, game.faculties[0].actionPoints)

        //==>Spieler 2 ist jetzt dran
        rootService.gameService.finishTurn()
        assertEquals(1, game.facultyAtTurn)
        assertEquals(2, game.faculties[1].actionPoints)

        //Spieler 2 beendet seinen Zug
        rootService.gameService.spendActionPoints(2)
        rootService.gameService.finishTurn()

        //Spieler 1 ist wieder dran
        assertEquals(0, game.facultyAtTurn)
        assertEquals(2, game.faculties[0].actionPoints)
    }

    /**
     * Prüft den Spielerwechsel mit 3 Spielern
     */
    @Test
    fun testDreiSpieler() {

        //dritten Spieler hinzufügen
        game.faculties.add(Faculty("Spieler 3"))

        //von Spieler 1 zu Spieler 2
        rootService.gameService.spendActionPoints(2)
        rootService.gameService.finishTurn()
        assertEquals(1, game.facultyAtTurn)
        assertEquals(2, game.faculties[1].actionPoints)

        //von Spieler 2 zu Spieler 3
        rootService.gameService.spendActionPoints(2)
        rootService.gameService.finishTurn()
        assertEquals(2, game.facultyAtTurn)
        assertEquals(2, game.faculties[2].actionPoints)

        //von Spieler 3 zurück zu Spieler 1
        rootService.gameService.spendActionPoints(2)
        rootService.gameService.finishTurn()
        assertEquals(0, game.facultyAtTurn)
        assertEquals(2, game.faculties[0].actionPoints)
    }

    /**
     *prüft den Spielerwechsel mit 4 Spielern
     */
    @Test
    fun testVierSpieler() {

        //2 weitere Spieler hinzufügen
        game.faculties.add(Faculty("Spieler 3"))
        game.faculties.add(Faculty("Spieler 4"))

        //von Spieler 1 zu Spieler 2
        rootService.gameService.spendActionPoints(2)
        rootService.gameService.finishTurn()
        assertEquals(1, game.facultyAtTurn)
        assertEquals(2, game.faculties[1].actionPoints)

        //von Spieler 2 zu Spieler 3
        rootService.gameService.spendActionPoints(2)
        rootService.gameService.finishTurn()
        assertEquals(2, game.facultyAtTurn)
        assertEquals(2, game.faculties[2].actionPoints)

        //on Spieler 3 zu Spieler 4
        rootService.gameService.spendActionPoints(2)
        rootService.gameService.finishTurn()
        assertEquals(3, game.facultyAtTurn)
        assertEquals(2, game.faculties[3].actionPoints)

        //von Spieler 4 zurück zu Spieler 1
        rootService.gameService.spendActionPoints(2)
        rootService.gameService.finishTurn()
        assertEquals(0, game.facultyAtTurn)
        assertEquals(2, game.faculties[0].actionPoints)
    }
}
