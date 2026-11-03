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
 * - The other players only show their hand face-down inside their own area.
 * - The published cards of ALL players are visible in their areas.
 * - When the turn changes ([setActivePlayer]) all areas jump to new seats.
 */
class HelloScene : BoardGameScene(), Refreshable {

    // Constants

    private companion object {
        const val SCENE_WIDTH = 1920

        //Size of every card.
        const val CARD_WIDTH = 100
        const val CARD_HEIGHT = 140

        //y position of the hand cards (at the bottom of the screen).
        const val HAND_POS_Y = 910.0
        //How far a selected hand card is lifted.
        const val SELECT_LIFT = 30

        //The title "Central Literature".
        const val LABEL_WIDTH = 600
        const val LABEL_HEIGHT = 60
        const val LABEL_POS_X = 660
        const val LABEL_POS_Y = 390
        const val LABEL_FONT_SIZE = 40

        //The row of cards in the middle.
        const val LITERATURE_CARD_GAP = 15
        const val LITERATURE_CARD_Y = 450
        const val MAX_LITERATURE_CARDS = 6
    }

    //Data

    //A test game; we only use its list of central literature cards.
    private val testFacultyGame = FacultyGame()
    private val literatureCards = testFacultyGame.centralLiterature

    //The players, in the order of the names from the menu.
    //TODO: later this comes from rootService.currentGame.faculties
    private val faculties = mutableListOf<Faculty>()

    // Things that are drawn on the screen
    private val cardImageLoader = CardImageLoader()

    private val centralLiteratureLabel = Label(
        width = LABEL_WIDTH,
        height = LABEL_HEIGHT,
        posX = LABEL_POS_X,
        posY = LABEL_POS_Y,
        text = "Central Literature",
        alignment = Alignment.CENTER,
        font = Font(size = LABEL_FONT_SIZE)
    )

    private val literatureCardview = mutableListOf<CardView>()

    // The card pictures of the ACTIVE player's hand.
    private val handCardViews = mutableListOf<CardView>()

    // The currently selected (lifted) hand card. null = none.
    private var selectedHandCard: CardView? = null

    /** The selected hand card as entity, or null. For the later "play a card" stories. */
    val selectedCard: ResearchCard?
        get() {
            val view = selectedHandCard ?: return null
            val index = handCardViews.indexOf(view)
            return faculties.getOrNull(activeIndex)?.handCards?.getOrNull(index)
        }

    //One PlayerAreaView per player, in the order of the names from the menu.
    private val playerAreaViews = mutableListOf<PlayerAreaView>()

    //Seat of each player when HE is active; the other seats follow clockwise.
    private var seatOrder = listOf<PlayerAreaPosition>()

    //Index of the active player (0 = first name from the menu).
    private var activeIndex = 0

    //An extra card area (from the class diagram) invisible and not used yet.
    val area = Area<CardView>(
        posX = 200,
        posY = 100,
        width = 400,
        height = 200
    )

    //TEST button: every click makes the next player active. Delete when the real turn logic exists.
    private val nextPlayerButton = Button(
        posX = 1650,
        posY = 900,
        width = 220,
        height = 60,
        text = "Next player (test)"
    ).apply {
        onMouseClicked = {
            if (playerAreaViews.isNotEmpty()) {
                setActivePlayer((activeIndex + 1) % playerAreaViews.size)
            }
        }
    }

    //TEMPORARY TEST button: adds a published card to the active player.
    //Delete when the real "publish" action exists.
    private val publishTestButton = Button(
        posX = 1650,
        posY = 820,
        width = 220,
        height = 60,
        text = "Publish (test)"
    ).apply {
        onMouseClicked = {
            faculties.getOrNull(activeIndex)?.publications?.add(
                ResearchCard(ResearchArea.entries.random(), ResearchTopic.entries.random())
            )
            refreshPlayerAreas()
        }
    }

    //Central literature (the row of cards in the middle)
    /** Puts six test cards into the middle. */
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
        require(literatureCards.size <= MAX_LITERATURE_CARDS) {
            "The central literature may contain at most six cards"
        }

        removeComponents(literatureCardview)
        literatureCardview.clear()

        val totalWidth =
            literatureCards.size * CARD_WIDTH +
                    (literatureCards.size - 1).coerceAtLeast(0) * LITERATURE_CARD_GAP

        var startX = (SCENE_WIDTH - totalWidth) / 2

        for (card in literatureCards) {
            val cardView = CardView(
                posX = startX,
                posY = LITERATURE_CARD_Y,
                width = CARD_WIDTH,
                height = CARD_HEIGHT,
                front = cardImageLoader.frontImageFor(card.suit, card.value)
            ).apply {
                isDraggable = true
            }

            literatureCardview.add(cardView)
            addComponents(cardView)

            startX += CARD_WIDTH + LITERATURE_CARD_GAP
        }
    }

    // Hand cards (bottom of the screen) = hand of the ACTIVE player

    /** Redraws the hand of the active player. Clicking a card lifts it; clicking again puts it back. */
    override fun refreshHandCardViews() {
        // Remove the old pictures. The old selection is gone with them.
        removeComponents(handCardViews)
        handCardViews.clear()
        selectedHandCard = null

        val handCards = faculties.getOrNull(activeIndex)?.handCards ?: emptyList()

        // x of the first card, so that the hand is centered.
        var cardPositionX = (SCENE_WIDTH - handCards.size * CARD_WIDTH) / 2

        for (card in handCards) {
            val cardView = CardView(
                posX = cardPositionX,
                posY = HAND_POS_Y,
                width = CARD_WIDTH,
                height = CARD_HEIGHT,
                front = cardImageLoader.frontImageFor(card.suit, card.value)
            )

            handCardViews.add(cardView)
            addComponents(cardView)

            cardView.onMouseClicked = {
                if (selectedHandCard == cardView) {
                    // Already selected -> put it back down.
                    cardView.posY = HAND_POS_Y
                    selectedHandCard = null
                } else {
                    //Put the other selected card down first, then lift this one.
                    selectedHandCard?.posY = HAND_POS_Y
                    selectedHandCard = cardView
                    cardView.posY = HAND_POS_Y - SELECT_LIFT
                }
            }

            cardPositionX += CARD_WIDTH
        }
    }

    // Player areas

    /**
     * Redraws the stacks and the published cards of ALL players.
     * Published cards are visible for everybody, so every area is redrawn (US-14).
     */
    fun refreshPlayerAreas() {
        playerAreaViews.forEach { it.refresh() }
    }

    /**
     * Publishing costs action points, so the services call this hook after a publish.
     * (The publish action must move the cards first and spend the action points afterwards.)
     */
    override fun refreshAfterActionPointsChanged() {
        refreshPlayerAreas()
    }

    /**
     * Called from the main menu with the entered names.
     * Creates one area per player. The first player starts as the active one (bottom).
     */
    fun setPlayerNames(names: List<String>) {
        if (names.size !in 2..4) return

        // Remove areas and players of an earlier game, if there are any.
        playerAreaViews.forEach { it.removeFrom(this) }
        playerAreaViews.clear()
        faculties.clear()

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

        activeIndex = 0

        names.forEachIndexed { index, name ->
            // TEMPORARY: later the service gives us the real Faculty objects.
            // The random cards are only here so you can see the GUI working.
            val faculty = Faculty(name).also { f ->
                repeat(5) {
                    f.handCards.add(
                        ResearchCard(ResearchArea.entries.random(), ResearchTopic.entries.random())
                    )
                }
                // TEMPORARY: test publications (US-14).
                repeat(3) {
                    f.publications.add(
                        ResearchCard(ResearchArea.entries.random(), ResearchTopic.entries.random())
                    )
                }
            }
            faculties.add(faculty)

            val playerAreaView = PlayerAreaView(
                faculty = faculty,
                position = seatOrder[index],
                initiallyActive = index == 0,
                loader = cardImageLoader
            )

            playerAreaViews.add(playerAreaView)
            playerAreaView.addTo(this)
        }

        // The areas were added AFTER the hand cards, so they would be drawn on top of them.
        // Redrawing the hand puts the cards back on top.
        refreshHandCardViews()
    }

    /**
     * Makes one player active. The seats rotate so that he sits at the bottom
     * Also shows his hand at the bottom and hides it (face-down) in the other areas
     *
     * @param index which player (0 = first name from the menu)
     */
    fun setActivePlayer(index: Int) {
        val playerCount = playerAreaViews.size
        if (playerCount == 0 || index !in 0 until playerCount) return

        activeIndex = index

        playerAreaViews.forEachIndexed { i, view ->
            val seat = seatOrder[(i - index + playerCount) % playerCount]
            val isActive = i == index

            //Border + "(active)" + redraw of the cards (face-down hand only if not active) ...
            view.updateActiveHighlight(isActive)
            //and seat + size.
            view.moveTo(seat, isActive)
        }

        //Show the hand of the new active player.
        refreshHandCardViews()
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

    // Start of the scene

    init {
        // Green table.
        background = ColorVisual(108, 168, 59)

        addComponents(centralLiteratureLabel)
        addComponents(nextPlayerButton)
        addComponents(publishTestButton)

        // The middle row with test cards (not part of US-14).
        createTestLiteratureCards()
        refreshLiteratureCards()

        addComponents(area)

        // No test hand here: hands are created in setPlayerNames.
    }
}