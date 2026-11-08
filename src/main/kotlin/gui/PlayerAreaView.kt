package gui

import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import entity.Faculty
import entity.ResearchArea
import entity.ResearchCard
import tools.aqua.bgw.components.ComponentView
import tools.aqua.bgw.components.container.CardStack
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * The four seats at the table.
 * The ACTIVE player always sits at BOTTOM; the others are shown at the other seats.
 */
enum class PlayerAreaPosition {
    BOTTOM,
    TOP,
    LEFT,
    RIGHT
}

/**
 * One player's area: name, four research stacks, the publish area and
 * (for inactive players) the face-down hand.
 *
 * Everything lives in ONE invisible pane, the [container]. Moving or scaling the container
 * moves or scales the whole area at once:
 *  - active player   -> scale 1.0 at the BOTTOM seat
 *  - inactive player -> scale 0.55 at the TOP / LEFT / RIGHT seat
 *
 * Published cards are drawn in a row, overlapping, so every published card stays visible
 * for all players (US-14).
 *
 * Class diagram name: "PlayerArea" (faculty, isActive, updateActiveHighlight).
 */
class PlayerAreaView(
    private val faculty: Faculty,           //the player this area belongs to
    position: PlayerAreaPosition,           //the seat where the area starts
    initiallyActive: Boolean,               //is it this player's turn at the start?
    private val loader: CardImageLoader     //gives us the card pictures
) {

    /** Constants*/



    private val displayedName = faculty.name
    private var isActive = initiallyActive

    //The container: everything below lives inside it

    private val container = Pane<ComponentView>(
        posX = topLeft(position).first,
        posY = topLeft(position).second,
        width = AREA_WIDTH,
        height = AREA_HEIGHT
    )

    private val background = Pane<CardView>(
        posX = 0,
        posY = 0,
        width = AREA_WIDTH,
        height = AREA_HEIGHT,
        visual = BORDER_INACTIVE
    )

    private val innerBackground = Pane<CardView>(
        posX = 6,
        posY = 6,
        width = AREA_WIDTH - 12,
        height = AREA_HEIGHT - 12,
        visual = INNER_PANEL
    )

    private val nameLabel = Label(
        text = displayedName,
        width = AREA_WIDTH - 30,
        height = 40,
        posX = 15,
        posY = 8,
        font = Font(20, LABEL_GOLD)
    )

    /** One stack for every research area (AI, IT Security, SE, Theoretical). */
    val researchAreas: Map<ResearchArea, CardStack<CardView>> =
        ResearchArea.entries.withIndex().associate { (index, area) ->
            area to CardStack<CardView>(
                posX = STACKS_START_X + index * (STACK_WIDTH + STACK_GAP),
                posY = STACKS_Y,
                width = STACK_WIDTH,
                height = STACK_HEIGHT,
                visual = SLOT_VISUAL
            )
        }
    /**
     * Notifies HelloScene when a research area is clicked.
     * The scene decides whether an action should be executed.
     */
    var onResearchAreaSelected: ((Faculty, ResearchArea) -> Unit)? = null

    /** Meldet der Szene, welchen Forschungsbereich der aktive Spieler publizieren möchte. */
    var onPublicationSuitSelected: ((ResearchArea) -> Unit)? = null

    /** Auswahlknöpfe, die während der Publikationsauswahl über den Forschungsstapeln erscheinen. */
    private val publicationSuitButtons: Map<ResearchArea, Button> =
        ResearchArea.entries.withIndex().associate { (index, area) ->
            area to Button(
                posX = STACKS_START_X + index * (STACK_WIDTH + STACK_GAP),
                posY = STACKS_Y + (STACK_HEIGHT - 50) / 2,
                width = STACK_WIDTH,
                height = 50,
                text = area.displayName(),
                font = Font(16),
                isWrapText = true
            ).apply {
                isVisible = false
                onMouseClicked = {
                    onPublicationSuitSelected?.invoke(area)
                }
            }
        }

    private val researchLabels: Map<ResearchArea, Label> =
        ResearchArea.entries.withIndex().associate { (index, area) ->
            area to Label(
                text = area.displayName(),
                width = STACK_WIDTH,
                height = 30,
                posX = STACKS_START_X + index * (STACK_WIDTH + STACK_GAP),
                posY = STACKS_Y,
                font = Font(size = 20,LABEL_GOLD)
            )
        }
    /** Small badge in the top-right corner of every research stack with its card count. */
    private val researchCountLabels: Map<ResearchArea, Label> =
        ResearchArea.entries.withIndex().associate { (index, area) ->
            area to Label(
                text = "",
                width = COUNT_LABEL_WIDTH,
                height = COUNT_LABEL_HEIGHT,
                posX = STACKS_START_X + index * (STACK_WIDTH + STACK_GAP) +
                        STACK_WIDTH - COUNT_LABEL_WIDTH,
                posY = STACKS_Y + COUNT_LABEL_OFFSET_Y,
                alignment = Alignment.CENTER,
                font = Font(14, LABEL_GOLD)
            ).apply {
                visual = COUNT_BACKGROUND
            }
        }
    /** The empty see-through slot behind the published cards (wide, on the right side). */
    val publishArea = CardStack<CardView>(
        posX = PUBLISH_X,
        posY = STACKS_Y,
        width = PUBLISH_WIDTH,
        height = STACK_HEIGHT,
        visual = SLOT_VISUAL
    )

    private val publishLabel = Label(
        text = "Publish Area",
        width = 300,
        height = 30,
        posX = PUBLISH_X + 12,
        posY = STACKS_Y,
        font = Font(20, LABEL_GOLD)
    )

    /** The face-up published cards of this player (all of them, in a row). */
    private val publishedViews = mutableListOf<CardView>()

    /** The face-down hand cards (only filled while this player is NOT active). */
    private val hiddenHandViews = mutableListOf<CardView>()

    init {
        // Things added LATER are drawn ON TOP of earlier ones.
        container.add(background)
        container.add(innerBackground)
        container.add(nameLabel)
        researchAreas.values.forEach { container.add(it) }
        researchAreas.forEach { (area, stack) ->
            stack.onMouseClicked = {
                if (!isActive) {
                    onResearchAreaSelected?.invoke(faculty, area)
                }
            }
        }
        researchLabels.values.forEach { container.add(it) }
        researchCountLabels.values.forEach { container.add(it) }
        publicationSuitButtons.values.forEach { container.add(it) }
        container.add(publishArea)
        container.add(publishLabel)

        // Right border/name from the very beginning (this also draws the cards).
        updateActiveHighlight(initiallyActive)
        container.scale = scaleFor(initiallyActive)
    }



    /**
     * Updates the LOOK for active/inactive: yellow border + "(active)" in the name.
     * Also redraws the cards, because the face-down hand depends on being active.
     */
    fun updateActiveHighlight(isActive: Boolean) {
        this.isActive = isActive
        background.visual = if (isActive) BORDER_ACTIVE else BORDER_INACTIVE
        updateNameLabel()
        refresh()
    }

    /** Puts the area on a seat with the right size (active = big, inactive = small). */
    fun moveTo(newPosition: PlayerAreaPosition, isActive: Boolean) {
        val (x, y) = topLeft(newPosition)
        container.posX = x
        container.posY = y
        container.scale = scaleFor(isActive)
    }

    /** Blendet die Auswahlknöpfe für den Publikationsbereich ein oder aus. */
    fun showPublicationSuitSelection(show: Boolean) {
        publicationSuitButtons.values.forEach { it.isVisible = show }
    }

    /** Adds the whole area to a scene. */
    fun addTo(scene: BoardGameScene) {
        scene.addComponents(container)
    }

    /** Removes the whole area from a scene. */
    fun removeFrom(scene: BoardGameScene) {
        scene.removeComponents(container)
    }

    /** Redraws research stacks, published cards and (if inactive) the face-down hand. */
    fun refresh() {
        researchAreas.forEach { (area, stack) ->
            stack.clear()
            faculty.researchActivity.getValue(area).forEach { stack.add(faceUp(it)) }
        }
        updateResearchCounts()
        refreshPublished()
        refreshHiddenHand()
    }

    // ------------------------------------------------------------------
    // Private helpers
    // ------------------------------------------------------------------
    /** Writes the number of cards of every research stack into its count label. */
    private fun updateResearchCounts() {
        researchCountLabels.forEach { (area, label) ->
            val count = faculty.researchActivity.getValue(area).size
            label.text = if (count == 1) "1" else "$count"
        }
    }
    /** A card lying face up, as big as a stack. */
    private fun faceUp(card: ResearchCard) = CardView(
        width = STACK_WIDTH,
        height = STACK_HEIGHT,
        front = loader.frontImageFor(card.suit, card.value)
    )

    /** Draws all published cards in a row. The more cards, the closer they sit together. */
    private fun refreshPublished() {
        publishedViews.forEach { container.remove(it) }
        publishedViews.clear()

        val cards = faculty.publications
        if (cards.isEmpty()) return

        // Space left for moving cards to the right (the first card takes one card width).
        val freeWidth = PUBLISH_WIDTH - PUBLISH_CARD_WIDTH
        val step =
            if (cards.size > 1) minOf(PUBLISH_MAX_STEP, freeWidth / (cards.size - 1)) else 0

        cards.forEachIndexed { i, card ->
            val view = CardView(
                posX = PUBLISH_X + i * step,
                posY = STACKS_Y,
                width = PUBLISH_CARD_WIDTH,
                height = PUBLISH_CARD_HEIGHT,
                front = loader.frontImageFor(card.suit, card.value)
            )
            publishedViews.add(view)
            container.add(view)
        }
    }

    /** Shows the hand as small card backs. The active player's hand is drawn by HelloScene. */
    private fun refreshHiddenHand() {
        hiddenHandViews.forEach { container.remove(it) }
        hiddenHandViews.clear()

        if (isActive) return

        faculty.handCards.forEachIndexed { i, _ ->
            val back = CardView(
                posX = STACKS_START_X + i * HIDDEN_CARD_STEP,
                posY = HIDDEN_HAND_Y,
                width = HIDDEN_CARD_WIDTH,
                height = HIDDEN_CARD_HEIGHT,
                front = loader.backImage
            )
            hiddenHandViews.add(back)
            container.add(back)
        }
    }

    private fun updateNameLabel() {
        nameLabel.text = if (isActive) "$displayedName (active)" else displayedName
    }

    private fun ResearchArea.displayName(): String =
        when (this) {
            ResearchArea.AI -> "AI"
            ResearchArea.IT_SECURITY -> "IT Security"
            ResearchArea.SE -> "SE"
            ResearchArea.THEORETICAL -> "Theoretical"
        }
    private companion object {
        const val AREA_WIDTH = 1040
        const val AREA_HEIGHT = 410

        const val ACTIVE_SCALE = 1.0
        const val INACTIVE_SCALE = 0.55

        val LABEL_GOLD = Color(0xE6C779)

        //Research stacks
        const val STACK_WIDTH = 130
        const val STACK_HEIGHT = 200
        const val STACK_GAP = 5
        const val STACKS_START_X = 30
        const val STACKS_Y = 50

        //Publish area
        const val PUBLISH_X = 638
        const val PUBLISH_WIDTH = 370

        //Published cards: laid out in a row, overlapping, so every card stays visible
        const val PUBLISH_CARD_WIDTH = 130
        const val PUBLISH_CARD_HEIGHT = 200
        const val PUBLISH_MAX_STEP = 40

        //Face down hand of inactive players (small backs in a row below the stacks)
        const val HIDDEN_CARD_WIDTH = 65
        const val HIDDEN_CARD_HEIGHT = 100
        const val HIDDEN_CARD_STEP = 60
        const val HIDDEN_HAND_Y = 270

        //CENTER point of every seat on the 1920 x 1080 screen.
        val SEAT_CENTERS = mapOf(
            PlayerAreaPosition.BOTTOM to Pair(960.0, 855.0),
            PlayerAreaPosition.TOP to Pair(960.0, 127.0),
            PlayerAreaPosition.LEFT to Pair(295.0, 380.0),
            PlayerAreaPosition.RIGHT to Pair(1625.0, 380.0)
        )

        //Colors
        val BORDER_INACTIVE = ColorVisual(36, 47, 73)
        val BORDER_ACTIVE = ColorVisual(255, 142, 76)
        val SLOT_VISUAL = ColorVisual(255, 255, 255, 40)
        val INNER_PANEL = ColorVisual(14, 22, 40, 225)

        /** Where the top-left corner of the (unscaled) pane must be so its CENTER is on the seat. */
        fun topLeft(seat: PlayerAreaPosition): Pair<Double, Double> {
            val center = SEAT_CENTERS.getValue(seat)
            return Pair(
                center.first - AREA_WIDTH / 2.0,
                center.second - AREA_HEIGHT / 2.0
            )
        }

        /** Big when active, small when not. */
        fun scaleFor(isActive: Boolean): Double =
            if (isActive) ACTIVE_SCALE else INACTIVE_SCALE

        /**Card counter badge on every research stack */
        const val COUNT_LABEL_WIDTH = 36
        const val COUNT_LABEL_HEIGHT = 22
        const val COUNT_LABEL_OFFSET_Y = 30
        val COUNT_BACKGROUND = ColorVisual(14, 22, 40, 220)
    }
}