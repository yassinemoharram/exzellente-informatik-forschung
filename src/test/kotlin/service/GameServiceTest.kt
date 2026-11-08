
package service

import kotlin.test.BeforeTest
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

    private lateinit var rootService: RootService
    private lateinit var game: FacultyGame
    private fun card() = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
    /** Runs before every test, so each test starts with a fresh game. */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        game = FacultyGame()
    }

    /**
     * Creates a game with two faculties, sets it as the current game
     * and gives the first faculty the given action points.
     */
    private fun setupGame(rootService: RootService, game: FacultyGame, actionPoints: Int): Faculty {
        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))
        rootService.currentGame = game
        game.faculties[0].actionPoints = actionPoints
        return game.faculties[0]
    }

    /** With 0 AP the turn can always be ended, even if cards are available. */
    @Test
    fun canEndTurnWithZeroActionPoints() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = setupGame(rootService, game, 0)
        faculty.handCards.add(card())
        game.drawStack.push(card())

        assertTrue(rootService.gameService.canEndTurn())
    }
    /** With 1 AP, an empty hand and a non-empty draw stack the faculty can still draw. */
    @Test
    fun cannotEndTurnWhenDrawIsPossible() {
        val rootService = RootService()
        val game = FacultyGame()
        setupGame(rootService, game, 1)
        game.drawStack.push(card())

        assertFalse(rootService.gameService.canEndTurn())
    }
    /** With 1 AP and a card in hand the faculty can still research or use strategy. */
    @Test
    fun cannotEndTurnWhenHandCardCanBePlayed() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = setupGame(rootService, game, 1)
        faculty.handCards.add(card())

        assertFalse(rootService.gameService.canEndTurn())
    }
    /** With 1 AP, no hand cards and an empty draw stack nothing is possible. */
    @Test
    fun canEndTurnWhenNothingIsPossibleWithOneActionPoint() {
        val rootService = RootService()
        val game = FacultyGame()
        setupGame(rootService, game, 1)

        assertTrue(rootService.gameService.canEndTurn())
    }
    /** Literature costs 2 AP, so with only 1 AP it does not block ending the turn. */
    @Test
    fun literatureNeedsTwoActionPoints() {
        val rootService = RootService()
        val game = FacultyGame()
        setupGame(rootService, game, 1)
        game.centralLiterature.add(card())

        assertTrue(rootService.gameService.canEndTurn())
    }
    /** With 2 AP and central literature available the faculty can still use literature. */
    @Test
    fun cannotEndTurnWhenLiteratureCanBeUsed() {
        val rootService = RootService()
        val game = FacultyGame()
        setupGame(rootService, game, 2)
        game.centralLiterature.add(card())

        assertFalse(rootService.gameService.canEndTurn())
    }
    /** With 2 AP and an opponent that has research activity the faculty can still slow it down. */
    @Test
    fun cannotEndTurnWhenOpponentCanBeSlowedDown() {
        val rootService = RootService()
        val game = FacultyGame()
        setupGame(rootService, game, 2)
        game.faculties[1].researchActivity.getValue(ResearchArea.AI).add(card())

        assertFalse(rootService.gameService.canEndTurn())
    }
    /** Slowing down costs 2 AP, so with only 1 AP it does not block ending the turn. */
    @Test
    fun slowingDownNeedsTwoActionPoints() {
        val rootService = RootService()
        val game = FacultyGame()
        setupGame(rootService, game, 1)
        game.faculties[1].researchActivity.getValue(ResearchArea.AI).add(card())

        assertTrue(rootService.gameService.canEndTurn())
    }
    /** Only opponents count: the faculty's own research activity cannot be slowed down. */
    @Test
    fun ownResearchActivityDoesNotBlockEndingTurn() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = setupGame(rootService, game, 2)
        faculty.researchActivity.getValue(ResearchArea.AI).add(card())

        assertTrue(rootService.gameService.canEndTurn())
    }

    /** With 2 AP and no possible action at all the turn can be ended. */
    @Test
    fun canEndTurnWhenNoActionIsPossibleWithTwoActionPoints() {
        val rootService = RootService()
        val game = FacultyGame()
        setupGame(rootService, game, 2)

        assertTrue(rootService.gameService.canEndTurn())
    }
    /** With more than 1 AP a card in hand still lets the faculty play. */
    @Test
    fun cannotEndTurnWithHandCardAndTwoActionPoints() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = setupGame(rootService, game, 2)
        faculty.handCards.add(card())

        assertFalse(rootService.gameService.canEndTurn())
    }

    /** With more than 1 AP the faculty can still draw. */
    @Test
    fun cannotEndTurnWhenDrawIsPossibleWithTwoActionPoints() {
        val rootService = RootService()
        val game = FacultyGame()
        setupGame(rootService, game, 2)
        game.drawStack.push(card())

        assertFalse(rootService.gameService.canEndTurn())
    }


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
