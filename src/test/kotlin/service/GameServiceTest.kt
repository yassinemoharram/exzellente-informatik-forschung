
package service

import entity.ResearchCard
import entity.ResearchArea
import entity.ResearchTopic
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import entity.Faculty
import entity.FacultyGame
import kotlin.test.Test
import kotlin.test.assertEquals

class GameServiceTest {

    @Test
    fun testEndgameNotStarted() {
        val game = FacultyGame()

        // Die letzte Runde hat noch nicht begonnen.
        assertEquals(-1, game.endgameTurnsLeft)
    }


    @Test
    fun testEndgameStartsWithFourFaculties() {
        val rootService = RootService()
        val game = FacultyGame()

        // Vier Fakultäten erstellen
        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))
        game.faculties.add(Faculty("Spieler 3"))
        game.faculties.add(Faculty("Spieler 4"))

        // Das aktuelle Spiel festlegen
        rootService.currentGame = game

        // Der Nachziehstapel ist leer
        rootService.gameService.checkForEndgame()

        // Drei andere Fakultäten bekommen einen letzten Zug
        assertEquals(3, game.endgameTurnsLeft)
    }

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
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 2 beendet seinen letzten Zug.
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 3 beendet seinen letzten Zug.
        assertTrue(rootService.gameService.finishTurn())
    }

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
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 2 beendet seinen letzten Zug.
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 3 beendet seinen letzten Zug.
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 4 beendet seinen letzten Zug.
        assertTrue(rootService.gameService.finishTurn())
    }

    @Test
    fun testEndgameDoesNotStartWhenDrawStackIsNotEmpty() {
        val rootService = RootService()
        val game = FacultyGame()

        // Drei Fakultäten erstellen
        repeat(3) {
            game.faculties.add(Faculty("Spieler ${it + 1}"))
        }

        // Eine Karte in den Nachziehstapel legen
        game.drawStack.push(
            ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        )

        rootService.currentGame = game

        // Prüfen, ob die Endphase beginnt
        rootService.gameService.checkForEndgame()

        // Die letzte Runde darf noch nicht beginnen
        assertEquals(-1, game.endgameTurnsLeft)

        // Der aktuelle Zug endet, das Spiel läuft weiter
        assertFalse(rootService.gameService.finishTurn())

        // Es bleibt beim normalen Spielablauf
        assertEquals(-1, game.endgameTurnsLeft)
    }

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
        assertFalse(rootService.gameService.finishTurn())

        // Jetzt ist Spieler 2 am Zug.
        assertEquals(1, game.facultyAtTurn)

        // Spieler 2 beendet seinen letzten Zug.
        assertTrue(rootService.gameService.finishTurn())

        // Es wird kein neuer Zug gestartet.
        assertEquals(1, game.facultyAtTurn)
    }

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
        assertFalse(rootService.gameService.finishTurn())

        // Spieler 2 beendet seinen letzten Zug.
        assertTrue(rootService.gameService.finishTurn())

        // Das Spiel ist dauerhaft beendet.
        assertTrue(rootService.gameService.isGameFinished())

        // Spieler 2 bleibt der letzte Spieler.
        assertEquals(1, game.facultyAtTurn)

        // Auch ein weiterer Aufruf darf keinen Zug starten.
        assertTrue(rootService.gameService.finishTurn())
        assertEquals(1, game.facultyAtTurn)
    }

    @Test
    fun testResetGameFinished() {
        val rootService = RootService()
        val game = FacultyGame()

        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))
        rootService.currentGame = game

        // Spiel bis zum Ende durchführen.
        assertFalse(rootService.gameService.finishTurn())
        assertTrue(rootService.gameService.finishTurn())
        assertTrue(rootService.gameService.isGameFinished())

        // Spielende-Zustand zurücksetzen.
        rootService.gameService.resetGameFinished()

        assertFalse(rootService.gameService.isGameFinished())
    }

    @Test
    fun testEndgameStartsOnlyOnce() {
        val rootService = RootService()
        val game = FacultyGame()

        repeat(4) {
            game.faculties.add(Faculty("Spieler ${it + 1}"))
        }

        rootService.currentGame = game

        // Endphase starten
        rootService.gameService.checkForEndgame()
        assertEquals(3, game.endgameTurnsLeft)

        // Zum nächsten Spieler wechseln
        assertFalse(rootService.gameService.finishTurn())
        assertEquals(2, game.endgameTurnsLeft)

        // Erneute Prüfung darf den Zähler nicht zurücksetzen
        rootService.gameService.checkForEndgame()
        assertEquals(2, game.endgameTurnsLeft)
    }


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
