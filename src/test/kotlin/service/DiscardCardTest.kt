package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.*
/**
 *Tests um zu checken, ob das Abwerfen von Karten klappt
 */
class DiscardCardTest {

    private lateinit var rootService: RootService
    private lateinit var game: FacultyGame

    /**
     * Wird vor jedem Test neu ausgeführt( Baut ein neues Spiel mit 2 Spielern auf)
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
     * Prüft ob eine einzelne Karte aus der Hand verschwindet und auf dem Ablagestapel landet
     */
    @Test
    fun testDiscardCard() {

        val card = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        var discardStackRefreshes = 0
        rootService.addRefreshable(object : Refreshable {
            override fun refreshAfterDiscardStackChanged() {
                discardStackRefreshes++
            }
        })
        game.faculties[0].handCards.add(card)

        rootService.playerActionService.discardCard(card)

        // Hand muss leer sein, Stapel hat 1 Karte ( unsere Testkarte)
        assertTrue(game.faculties[0].handCards.isEmpty())
        assertEquals(1, game.discardStack.size)
        assertEquals(card, game.discardStack.peek())
        assertEquals(1, discardStackRefreshes)
    }

    /**
     * prüft bei mehreren Handkarten, ob wirklich nur die gewählte Karte abgeworfen wird
     */
    @Test
    fun testDiscardCardWith3Cards()
    {
        val card1 = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        val card2 = ResearchCard(ResearchArea.SE, ResearchTopic.TWO)
        val card3 = ResearchCard(ResearchArea.AI, ResearchTopic.KING)

        //wir geben dem Spieler 3 verschiedene Karten auf die Hand
        game.faculties[0].handCards.add(card1)
        game.faculties[0].handCards.add(card2)
        game.faculties[0].handCards.add(card3)

        //wir werfen gezielt nur die zweite Karte ab
        rootService.playerActionService.discardCard(card2)

        //checkt ob noch genau 2 Karten da sind (card1 und card3mit der alten Reihenfolge )
        assertEquals(2, game.faculties[0].handCards.size)
        assertEquals(card1, game.faculties[0].handCards[0])
        assertEquals(card3, game.faculties[0].handCards[1])

        // card2 muss jetzt ganz oben auf dem Ablagestapel liegen
        assertEquals(card2, game.discardStack.peek())
    }

}