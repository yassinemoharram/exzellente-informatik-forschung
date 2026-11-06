
package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.*

class UnerlaubteAktionTest {

    private fun createGame(): Pair<RootService, FacultyGame> {
        val rootService = RootService()
        val game = FacultyGame()

        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))
        rootService.currentGame = game

        return Pair(rootService, game)
    }

    private class ErrorRecorder : Refreshable {
        var message: String? = null

        override fun meldeFehler(message: String) {
            this.message = message
        }
    }

    /**
     * Prüft, dass eine Aktion bei fehlenden Aktionspunkten
     * abgelehnt wird und der Spielzustand unverändert bleibt.
     */
    @Test
    fun testNotEnoughActionPoints() {
        val (rootService, game) = createGame()
        val faculty = game.faculties[0]
        faculty.actionPoints = 0

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )
        game.drawStack.push(card)

        val recorder = ErrorRecorder()
        rootService.addRefreshable(recorder)

        rootService.playerActionService.neueIdeenGewinnen()

        assertEquals("Nicht genug AP vorhanden.", recorder.message)
        assertEquals(0, faculty.actionPoints)
        assertTrue(faculty.handCards.isEmpty())
        assertEquals(1, game.drawStack.size)
        assertSame(card, game.drawStack.peek())
    }

    /**
     * Prüft, dass ein Spieler nach einer unerlaubten Aktion
     * weiterspielen kann, sobald genügend Aktionspunkte vorhanden sind.
     */
    @Test
    fun testPlayerCanContinueAfterError() {
        val (rootService, game) = createGame()
        val faculty = game.faculties[0]
        faculty.actionPoints = 0

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )
        game.drawStack.push(card)

        val recorder = ErrorRecorder()
        rootService.addRefreshable(recorder)

        // Erste Aktion ist nicht erlaubt.
        rootService.playerActionService.neueIdeenGewinnen()

        assertNotNull(recorder.message)
        assertTrue(faculty.handCards.isEmpty())

        // Spieler erhält wieder einen Aktionspunkt.
        faculty.actionPoints = 1

        // Jetzt darf er dieselbe Aktion ausführen.
        rootService.playerActionService.neueIdeenGewinnen()

        assertEquals(0, faculty.actionPoints)
        assertEquals(1, faculty.handCards.size)
        assertSame(card, faculty.handCards[0])
    }

    /**
     * Prüft, dass eine Karte, die sich nicht auf der Hand befindet,
     * nicht abgeworfen werden kann und der Spielzustand unverändert bleibt.
     */
    @Test
    fun testDiscardCardNotInHand() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()

        game.faculties.add(faculty)
        rootService.currentGame = game

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )

        // Die Karte befindet sich nicht auf der Hand.
        assertTrue(faculty.handCards.isEmpty())

        // Die Aktion muss abgelehnt werden.
        val exception = assertFailsWith<IllegalArgumentException> {
            rootService.playerActionService.discardCard(card)
        }

        assertEquals(
            "Diese Karte befindet sich nicht auf deiner Hand.",
            exception.message
        )

        // Der Spielzustand bleibt unverändert.
        assertTrue(faculty.handCards.isEmpty())
        assertTrue(game.discardStack.isEmpty())
        assertEquals(2, faculty.actionPoints)
    }

}
