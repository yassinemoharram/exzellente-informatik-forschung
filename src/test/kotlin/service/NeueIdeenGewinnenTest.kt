package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.*

/**
 * Tests für die "Neue Ideen gewinnen"
 */
class NeueIdeenGewinnenTest {

    private lateinit var rootService: RootService
    private lateinit var game: FacultyGame

    /**
     * Erstellt vor jedem Test ein neues Spiel mit 2 Spielern(erste Spieler mit 2AP)
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        game = FacultyGame()

        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))
        // Der erste Spieler bekommt 2 AP
        game.faculties[0].resetActionPoints()

        rootService.currentGame = game
    }

    /**
     * Prüft, ob der Spieler eine Karte bekommt und 1 AP verliert + Stapel wird kleiner
     */
    @Test
    fun testNeueIdeenGewinnen() {
        val card = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        var drawStackRefreshes = 0
        var discardStackRefreshes = 0
        rootService.addRefreshable(object : Refreshable {
            override fun refreshAfterDrawStackChanged() {
                drawStackRefreshes++
            }

            override fun refreshAfterDiscardStackChanged() {
                discardStackRefreshes++
            }
        })

        //Eine Testkarte auf den Nachziehstapel legen
        game.drawStack.push(card)

        //Aktion ausführen
        rootService.playerActionService.neueIdeenGewinnen()
        val faculty = game.faculties[0]

        // Kontrolliert, ob die Karte vom Stapel auf die Hand gewandert (vorher 0 => jetzt 1 Handkarte)
        assertEquals(1, faculty.handCards.size)
        assertEquals(card, faculty.handCards[0])

        // Kontrolliert, ob 1 AP abgezogen wurde
        assertEquals(1, faculty.actionPoints)

        // Kontrolliert ob eine Karte vom Nachziehstapel genommen wurde(vorher 1 Karte=> jetzt 0)
        assertTrue(game.drawStack.isEmpty())
        assertEquals(1, drawStackRefreshes)
        assertEquals(0, discardStackRefreshes)

        //Prüfen, ob die erfolgreiche Aktion im Textprotokoll steht
        assertEquals(
            listOf("Spieler 1 hat eine neue Idee gewonnen (1 AP)."),
            rootService.actionLogService.getEntries()
        )
    }

    /**
     * Prüft, dass der Spieler mit 6 Handkarten keine neue Karte ziehen darf
     */
    @Test
    fun testHandkartenLimit() {
        val faculty = game.faculties[0]

        //6 Karten auf die Hand legen (das Max)
        val werte = listOf(
            ResearchTopic.TWO,
            ResearchTopic.THREE,
            ResearchTopic.FOUR,
            ResearchTopic.FIVE,
            ResearchTopic.SIX,
            ResearchTopic.SEVEN
        )
        for (wert in werte) {
            faculty.handCards.add(ResearchCard(ResearchArea.AI, wert))
        }

        //wir legen eine Testkarte auf den Nachziehstapel
        val card = ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.ACE)
        game.drawStack.push(card)

        // Hilfsklasse benutzen um Fehlermeldung zu speichern
        val testRefreshable = FehlerTestRefreshable()
        rootService.addRefreshable(testRefreshable)

        //Aktion ausführen
        rootService.playerActionService.neueIdeenGewinnen()

        //Handkarten und AP bleiben gleich
        assertEquals(6, faculty.handCards.size)
        assertEquals(2, faculty.actionPoints)

        //Nachziehstapel bleibt unverändert (Testkarte noch da)
        assertEquals(1, game.drawStack.size)
        assertEquals(card, game.drawStack.peek())

        //die richtige Fehlermeldung wird zurückgegeben
        assertEquals("Du hast schon 6 Handkarten.", testRefreshable.fehlermeldung)

        //ohne erfolgreiche Aktion darf kein Protokolleintrag entstehen
        assertTrue(rootService.actionLogService.getEntries().isEmpty())

    }

    /**
     * prüft, dass wenn der Nachziehstapel leer ist, keine Karte gezogen wird
     */
    @Test
    fun testLeererNachziehstapel() {
        val faculty = game.faculties[0]

        // Fehlermeldung speichern
        val testRefreshable = FehlerTestRefreshable()
        rootService.addRefreshable(testRefreshable)

        // Aktion mit leerem Nachziehstapel ausführen
        rootService.playerActionService.neueIdeenGewinnen()

        // Spieler bekommt keine Karte und verliert keine AP
        assertTrue(faculty.handCards.isEmpty())
        assertEquals(2, faculty.actionPoints)

        //die richtige Fehlermeldung prüfen
        assertEquals("Der Nachziehstapel ist leer.", testRefreshable.fehlermeldung)

    }

    /**
     * Prüft, dass ohne AP keine Karte gezogen werden darf
     */
    @Test
    fun testOhneAktionspunkte() {
        val faculty = game.faculties[0]

        // Spieler ist ohne AP
        faculty.actionPoints = 0

        //nur eiine Karte auf den Nachziehstapel legen
        val card = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        game.drawStack.push(card)

        // Fehlermeldung speichern
        val testRefreshable = FehlerTestRefreshable()
        rootService.addRefreshable(testRefreshable)

        // Aktion ausführen
        rootService.playerActionService.neueIdeenGewinnen()

        // keine Karte gezogen und AP=0
        assertTrue(faculty.handCards.isEmpty())
        assertEquals(0, faculty.actionPoints)

        // Karte bleibt auf dem Nachziehstapel
        assertEquals(1, game.drawStack.size)
        assertEquals(card, game.drawStack.peek())

        //die richtige Fehlermeldung prüfen
        assertEquals("Nicht genug AP vorhanden.", testRefreshable.fehlermeldung)

    }

    /**
     *Hilfsklasse für die tests, speichert die Fehlermeldung für unsere Tests
     */
    class FehlerTestRefreshable : Refreshable {

        var fehlermeldung: String? = null

        override fun meldeFehler(message: String) {
            fehlermeldung = message
        }
    }
}