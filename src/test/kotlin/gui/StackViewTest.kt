package gui

import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import service.RootService
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.visual.ImageVisual
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Prüft die Darstellung und Aktualisierung des Ablagestapels.
 */
class StackViewTest {

    private lateinit var game: FacultyGame
    private lateinit var stackView: StackView

    /** Erstellt vor jedem Test ein neues Spiel und die zugehörige Stapelansicht. */
    @BeforeTest
    fun setUp() {
        val rootService = RootService()
        game = FacultyGame()
        rootService.currentGame = game
        stackView = StackView(rootService, CardImageLoader())
    }

    /** Die oberste Ablagekarte wird angezeigt und ihre Ansicht bei Änderungen wiederverwendet. */
    @Test
    fun refreshDiscardStackShowsTopCardAndReusesCardView() {
        /* Beim Aktualisieren auf eine neue oberste Karte bleibt die angezeigte Ansicht erhalten. */
        game.discardStack.push(ResearchCard(ResearchArea.AI, ResearchTopic.ACE))
        stackView.refreshDiscardStack()

        val cardView = assertNotNull(stackView.discardCardView)
        assertEquals(CardView.CardSide.FRONT, cardView.currentSide)
        assertEquals(0, (cardView.frontVisual as ImageVisual).offsetX)
        assertEquals(600, (cardView.frontVisual as ImageVisual).offsetY)

        game.discardStack.push(ResearchCard(ResearchArea.SE, ResearchTopic.TWO))
        stackView.refreshDiscardStack()

        assertSame(cardView, stackView.discardCardView)
        assertEquals(130, (cardView.frontVisual as ImageVisual).offsetX)
        assertEquals(200, (cardView.frontVisual as ImageVisual).offsetY)
    }

    /** Eine zuvor sichtbare Karte wird entfernt, sobald der Ablagestapel leer ist. */
    @Test
    fun refreshDiscardStackRemovesDisplayedCardWhenStackIsEmpty() {
        /* Bei einem leeren Ablagestapel darf die vorherige Karte nicht sichtbar bleiben. */
        game.discardStack.push(ResearchCard(ResearchArea.AI, ResearchTopic.ACE))
        stackView.refreshDiscardStack()
        assertNotNull(stackView.discardCardView)

        game.discardStack.pop()
        stackView.refreshDiscardStack()

        assertNull(stackView.discardCardView)
    }

    /** Die Stapelansicht wechselt nur bei geänderter Stapeldicke zur passenden Ebene. */
    @Test
    fun refreshDiscardStackLevelUpdatesOnlyWhenStackThicknessChanges() {
        /* Ab elf Karten wechselt die Stapeldicke von der 20er- zur 40er-Ebene. */
        stackView.refreshDiscardStackLevel()
        assertTrue(stackView.discardViews[0].isVisible)

        repeat(11) {
            game.discardStack.push(ResearchCard(ResearchArea.AI, ResearchTopic.ACE))
        }
        stackView.refreshDiscardStackLevel()

        assertFalse(stackView.discardViews[0].isVisible)
        assertTrue(stackView.discardViews[2].isVisible)
        assertEquals(1, stackView.discardViews.count { it.isVisible })
    }
}
