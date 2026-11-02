package gui

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import service.Refreshable
import tools.aqua.bgw.components.container.Area
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * The game scene: central literature, the player areas and the hand cards.
 *
 * HOW THE TABLE WORKS (hotseat)
 * -----------------------------
 * - All players use the same screen and take turns.
 * - The ACTIVE player's area is always at the bottom, big, with his hand cards below it.
 * - When the turn changes ([setActivePlayer]) all areas jump to new seats
 *   (the others move one seat further around the table) and grow/shrink.
 */
class HelloScene : BoardGameScene(), Refreshable {

    // ------------------------------------------------------------------
    // Constants used in several places of this scene
    // ------------------------------------------------------------------
    private companion object {
        const val SCENE_WIDTH = 1920

        // Size of every card.
        const val CARD_WIDTH = 100
        const val CARD_HEIGHT = 140

        // y position of the hand cards (at the bottom of the screen).
        const val HAND_POS_Y = 910.0

        // The title "Central Literature".
        const val LABEL_WIDTH = 600
        const val LABEL_HEIGHT = 60
        const val LABEL_POS_X = 660
        const val LABEL_POS_Y = 320
        const val LABEL_FONT_SIZE = 40

        // The row of cards in the middle.
        const val LITERATURE_CARD_GAP = 15
        const val LITERATURE_CARD_Y = 400
        const val MAX_LITERATURE_CARDS = 6

        // The hand card that is currently selected (lifted up). null = none.
        var selectedHandCard: CardView? = null
    }

    // ------------------------------------------------------------------
    // Test data (later the services will provide the real data)
    // ------------------------------------------------------------------

    // A test game; we only use its list of central literature cards.
    private val testFacultyGame = FacultyGame()
    private val literatureCards = testFacultyGame.centralLiterature

    // A test player; we only use his hand cards.
    private val testFaculty = Faculty("player1")
    private val handCards = testFaculty.handCards

    // ------------------------------------------------------------------
    // Things that are drawn on the screen
    // ------------------------------------------------------------------

    // Loads the card pictures (front side) for us.
    private val cardImageLoader = CardImageLoader()

    // The title above the middle cards.
    private val centralLiteratureLabel = Label(
        width = LABEL_WIDTH,
        height = LABEL_HEIGHT,
        posX = LABEL_POS_X,
        posY = LABEL_POS_Y,
        text = "Central Literature",
        alignment = Alignment.CENTER,
        font = Font(size = LABEL_FONT_SIZE)
    )

    // The card pictures of the middle row. We remember them so we can remove them later.
    private val literatureCardview = mutableListOf<CardView>()

    // The card pictures of the hand.
    private val handCardViews = mutableListOf<CardView>()

    // One PlayerAreaView per player, in the order of the names from the menu.
    private val playerAreaViews = mutableListOf<PlayerAreaView>()

    // Which seat each player has when HE is active; the other seats follow clockwise.
    // Example with 4 players: [BOTTOM, LEFT, TOP, RIGHT].
    private var seatOrder = listOf<PlayerAreaPosition>()

    // Index of the active player (0 = first name from the menu). Used by the test button.
    private var activeIndex = 0

    // An extra card area (from the class diagram). It is invisible and not used yet.
    val area = Area<CardView>(
        posX = 200,
        posY = 100,
        width = 400,
        height = 200
    )

    // A TEST button: every click makes the next player active, so you can see the animation.
    // Delete it when the real game logic ends the turns.
    private val nextPlayerButton = Button(
        posX = 1650,
        posY = 900,
        width = 220,
        height = 60,
        text = "Next player (test)"
    ).apply {
        onMouseClicked = {
            if (playerAreaViews.isNotEmpty()) {
                // go to the next player; the "%" makes it jump back to 0 after the last one
                setActivePlayer((activeIndex + 1) % playerAreaViews.size)
            }
        }
    }

    // ------------------------------------------------------------------
    // Central literature (the row of cards in the middle)
    // ------------------------------------------------------------------

    /** Puts six test cards into the middle. Old cards are removed first, so there are no doubles. */
    private fun createTestLiteratureCards() {
        literatureCards.clear()

        literatureCards.add(ResearchCard(ResearchArea.SE, ResearchTopic.ACE))
        literatureCards.add(ResearchCard(ResearchArea.AI, ResearchTopic.JACK))
        literatureCards.add(ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.ACE))
        literatureCards.add(ResearchCard(ResearchArea.THEORETICAL, ResearchTopic.THREE))
        literatureCards.add(ResearchCard(ResearchArea.THEORETICAL, ResearchTopic.SIX))
        literatureCards.add(ResearchCard(ResearchArea.SE, ResearchTopic.NINE))
    }

    /** Redraws the middle row: old pictures out, new pictures in. */
    override fun refreshLiteratureCards() {
        // The rules allow at most six cards in the middle.
        require(literatureCards.size <= MAX_LITERATURE_CARDS) {
            "The central literature may contain at most six cards"
        }

        // Remove the old pictures from the screen and from our list.
        removeComponents(literatureCardview)
        literatureCardview.clear()

        // Width of the whole row = all cards + the gaps between them.
        val totalWidth =
            literatureCards.size * CARD_WIDTH +
                    (literatureCards.size - 1).coerceAtLeast(0) * LITERATURE_CARD_GAP

        // x of the first card, so that the row is centered on the screen.
        var startX = (SCENE_WIDTH - totalWidth) / 2

        for (card in literatureCards) {
            // Make the picture for this card.
            val cardView = CardView(
                posX = startX,
                posY = LITERATURE_CARD_Y,
                width = CARD_WIDTH,
                height = CARD_HEIGHT,
                front = cardImageLoader.frontImageFor(card.suit, card.value)
            ).apply {
                isDraggable = true   // the card can be moved with the mouse
            }

            // Remember it and show it.
            literatureCardview.add(cardView)
            addComponents(cardView)

            // The next card goes to the right of this one.
            startX += CARD_WIDTH + LITERATURE_CARD_GAP
        }
    }

    // ------------------------------------------------------------------
    // Hand cards (bottom of the screen)
    // ------------------------------------------------------------------

    /** Puts four test cards into the hand. */
    private fun createTestHandCards() {
        handCards.clear()

        handCards.add(ResearchCard(ResearchArea.SE, ResearchTopic.SEVEN))
        handCards.add(ResearchCard(ResearchArea.AI, ResearchTopic.ACE))
        handCards.add(ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.FOUR))
        handCards.add(ResearchCard(ResearchArea.THEORETICAL, ResearchTopic.TWO))
    }

    /** Redraws the hand. Clicking a card lifts it a bit; clicking it again puts it back. */
    override fun refreshHandCardViews() {
        // Remove the old pictures. The old selection is gone with them.
        removeComponents(handCardViews)
        handCardViews.clear()
        selectedHandCard = null

        // x of the first card, so that the hand is centered.
        var cardPositionX = (SCENE_WIDTH - handCards.size * CARD_WIDTH) / 2

        for (card in handCards) {
            val cardView = CardView(
                posX = cardPositionX,
                posY = HAND_POS_Y,
                width = CARD_WIDTH,
                height = CARD_HEIGHT,
                front = cardImageLoader.frontImageFor(card.suit, card.value)
            ).apply {
                isDraggable = true
            }

            handCardViews.add(cardView)
            addComponents(cardView)

            // What happens when the card is clicked:
            cardView.onMouseClicked = {
                if (selectedHandCard == cardView) {
                    // It was already selected -> put it back down.
                    cardView.posY = HAND_POS_Y
                    selectedHandCard = null
                } else {
                    // Put another selected card back down first ...
                    selectedHandCard?.posY = HAND_POS_Y
                    // ... then lift this one by 30 px.
                    selectedHandCard = cardView
                    cardView.posY = HAND_POS_Y - 30
                }
            }

            // The next card goes right next to this one.
            cardPositionX += CARD_WIDTH
        }
    }

    // ------------------------------------------------------------------
    // Player areas
    // ------------------------------------------------------------------

    /**
     * Called from the main menu with the entered names.
     * Creates one area per player. The first player starts as the active one (bottom).
     */
    fun setPlayerNames(names: List<String>) {
        // Only 2 to 4 players are allowed.
        if (names.size !in 2..4) return

        // Remove areas of an earlier game, if there are any.
        playerAreaViews.forEach { it.removeFrom(this) }
        playerAreaViews.clear()

        // Which seats are used depends on how many players there are.
        seatOrder = when (names.size) {
            2 -> listOf(PlayerAreaPosition.BOTTOM, PlayerAreaPosition.TOP)

            3 -> listOf(
                PlayerAreaPosition.BOTTOM,
                PlayerAreaPosition.LEFT,
                PlayerAreaPosition.TOP
            )

            else -> listOf(
                PlayerAreaPosition.BOTTOM,
                PlayerAreaPosition.LEFT,
                PlayerAreaPosition.TOP,
                PlayerAreaPosition.RIGHT
            )
        }

        // Player 1 (index 0) is active at the start.
        activeIndex = 0

        names.forEachIndexed { index, name ->
            // Temporary: later the service gives us the real Faculty objects.
            val faculty = Faculty(name)

            val playerAreaView = PlayerAreaView(
                faculty = faculty,
                position = seatOrder[index],
                initiallyActive = index == 0
            )

            playerAreaViews.add(playerAreaView)
            playerAreaView.addTo(this)
        }

        // The areas were added AFTER the hand cards, so they would be drawn on top of them.
        // Redrawing the hand puts the cards back on top.
        refreshHandCardViews()
    }

    /**
     * Makes one player active. The seats rotate so that he sits at the bottom:
     * he gets the big bottom seat, the next player the next seat, and so on.
     *
     * @param index which player (0 = first name from the menu)
     */
    fun setActivePlayer(index: Int) {
        val playerCount = playerAreaViews.size
        if (playerCount == 0 || index !in 0 until playerCount) return

        // Remember who is active now.
        activeIndex = index

        playerAreaViews.forEachIndexed { i, view ->
            // The active player gets seat 0 (bottom). The next player gets seat 1, and so on.
            val seat = seatOrder[(i - index + playerCount) % playerCount]
            val isActive = i == index

            // Border color + "(active)" ...
            view.updateActiveHighlight(isActive)
            // ... and seat + size (big when active, small when not).
            view.moveTo(seat, isActive)
        }
    }

    /**
     * From the class diagram: only changes the highlight of player 1 (no moving).
     * For the real turn change use [setActivePlayer].
     */
    fun setPlayer1Active(isActive: Boolean) {
        playerAreaViews.forEachIndexed { index, view ->
            view.updateActiveHighlight(index == 0 && isActive)
        }
    }

    // ------------------------------------------------------------------
    // Start of the scene
    // ------------------------------------------------------------------
    init {
        // Green table.
        background = ColorVisual(108, 168, 59)

        // The title above the middle cards.
        addComponents(centralLiteratureLabel)

        // The test button for switching players.
        addComponents(nextPlayerButton)

        // The middle row with test cards.
        createTestLiteratureCards()
        refreshLiteratureCards()

        // The extra (invisible) area from the diagram.
        addComponents(area)

        // The hand with test cards.
        createTestHandCards()
        refreshHandCardViews()
    }
}