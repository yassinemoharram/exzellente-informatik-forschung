package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.*

/**
 * Tests für "trategie anpassen"
 */
class StrategieAnpassenTest {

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

        //der erste Spieler bekommt 2 AP
        game.faculties[0].resetActionPoints()

        rootService.currentGame = game
    }

    /**
     * Prüfen wir die funktionalität
     */
    @Test
    fun testStrategieAnpassen() {
        val faculty = game.faculties[0]

        //2 Karten auf die Hand legen
        val handkarte1 = ResearchCard(ResearchArea.AI, ResearchTopic.TWO)
        val handkarte2 = ResearchCard(ResearchArea.SE, ResearchTopic.FIVE)

        faculty.handCards.add(handkarte1)
        faculty.handCards.add(handkarte2)

        //3 Karten auf den Nachziehstapel legen
        val karte1 = ResearchCard(ResearchArea.AI, ResearchTopic.SEVEN)
        val karte2 = ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.JACK)
        val karte3 = ResearchCard(ResearchArea.SE, ResearchTopic.ACE)

        game.drawStack.push(karte1)
        game.drawStack.push(karte2)
        game.drawStack.push(karte3)

        //Erste Handkarte abwerfen und 2 Karten ziehen
        val gezogeneKarten =
            rootService.playerActionService.starteStrategieAnpassen(handkarte1)

        //Prüfen, ob die richtigen Karten gezogen wurden
        assertEquals(listOf(karte3, karte2), gezogeneKarten)

        //die erste Handkarte liegt auf dem Ablagestapel
        assertEquals(handkarte1, game.discardStack.peek())

        //bis zur Auswahl wurden noch keine AP abgezogen
        assertEquals(2, faculty.actionPoints)

        //der Spieler möchte karte3 abwerfen und karte2 behalten
        rootService.playerActionService.beendeStrategieAnpassen(karte3)

        //die Hand enthält weiterhin 2 Karten
        assertEquals(2, faculty.handCards.size)
        assertTrue(faculty.handCards.contains(handkarte2))
        assertTrue(faculty.handCards.contains(karte2))

        //die alte Handkarte wurde wirklich entfernt
        assertFalse(faculty.handCards.contains(handkarte1))
        //Die ausgewählte gezogene Karte wurde nicht behalten
        assertFalse(faculty.handCards.contains(karte3))

        //beide abgeworfenen Karten liegen auf dem Ablagestapel
        assertEquals(2, game.discardStack.size)
        assertEquals(handkarte1, game.discardStack[0])
        assertEquals(karte3, game.discardStack[1])

        //2 Karten wurden vom Nachziehstapel genommen
        assertEquals(1, game.drawStack.size)
        assertEquals(karte1, game.drawStack.peek())

        //die Aktion kostet genau 1 AP
        assertEquals(1, faculty.actionPoints)

        //Prüfen, ob die Aktion im Textprotokoll steht
        assertEquals(
            listOf("Spieler 1 hat Strategie anpassen ausgeführt (1 AP)."),
            rootService.actionLogService.getEntries()
        )
    }


    /**
     * Prüft, dass Strategie anpassen ohne AP nicht erlaubt ist
     */
    @Test
    fun testStrategieAnpassenOhneAP() {
        val faculty = game.faculties[0]

        //Spieler hat eine Handkarte, aber keine AP
        val handkarte = ResearchCard(ResearchArea.AI, ResearchTopic.TWO)
        faculty.handCards.add(handkarte)
        faculty.actionPoints = 0

        //2 Karten auf den Nachziehstapel legen
        val karte1 = ResearchCard(ResearchArea.SE, ResearchTopic.FIVE)
        val karte2 = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        game.drawStack.push(karte1)
        game.drawStack.push(karte2)

        //Fehlermeldung für den Test speichern
        var fehlermeldung: String? = null
        rootService.addRefreshable(object : Refreshable {
            override fun meldeFehler(message: String) {
                fehlermeldung = message
            }
        })

        //Aktion versuchen
        val karten = rootService.playerActionService.starteStrategieAnpassen(handkarte)

        //Die Aktion wurde nicht gestartet
        assertNull(karten)
        assertEquals("Nicht genug AP vorhanden.", fehlermeldung)

        //Handkarte, Stapel und AP bleiben unverändert
        assertEquals(listOf(handkarte), faculty.handCards)
        assertEquals(2, game.drawStack.size)
        assertEquals(karte2, game.drawStack.peek())
        assertTrue(game.discardStack.isEmpty())
        assertEquals(0, faculty.actionPoints)

        //ohne AP darf kein Protokolleintrag entstehen
        assertTrue(rootService.actionLogService.getEntries().isEmpty())
    }

}
