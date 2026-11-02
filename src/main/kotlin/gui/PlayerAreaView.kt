package gui

import entity.Faculty
import entity.ResearchArea
import tools.aqua.bgw.components.ComponentView
import tools.aqua.bgw.components.container.CardStack
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.layoutviews.Pane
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
 * One player's area: name, four research stacks and the publish area.
 *
 * THE BIG IDEA (read this first :) )
 * ----------------------------------
 * 1. Every area is built in the SAME big size (1040 x 410, the original player-1 area).
 * 2. Everything (backgrounds, labels, stacks) is put into ONE invisible pane, the [container].
 * 3. Moving or scaling the container moves or scales the WHOLE area at once.
 *    - active player   -> scale 1.0 (full size) at the BOTTOM seat
 *    - inactive player -> scale 0.55 (small) at the TOP / LEFT / RIGHT seat
 * 4. When the turn changes, HelloScene calls [moveTo] for every area and they jump to
 *    their new seats (no animation).
 *
 * Class diagram name: "PlayerArea" (faculty, isActive, updateActiveHighlight).
 */
class PlayerAreaView(
    private val faculty: Faculty,       // the player this area belongs to (we use the name)
    position: PlayerAreaPosition,       // the seat where the area starts
    initiallyActive: Boolean            // is it this player's turn at the start?
) {

    // ------------------------------------------------------------------
    // Constants (numbers in one place, so they are easy to change)
    // ------------------------------------------------------------------
    private companion object {
        // Full size of one area (same as the original player 1 area).
        const val AREA_WIDTH = 1040
        const val AREA_HEIGHT = 410

        // How big the area is drawn: 1.0 = full size, 0.55 = a bit more than half.
        const val ACTIVE_SCALE = 1.0
        const val INACTIVE_SCALE = 0.55

        // Research stacks (same numbers as the original HelloScene).
        const val STACK_WIDTH = 130
        const val STACK_HEIGHT = 200
        const val STACK_GAP = 5
        const val STACKS_START_X = 30   // x of the first stack inside the area
        const val STACKS_Y = 50         // y of the stacks (and their labels) inside the area

        // Publish area (the wide stack on the right side of the area).
        const val PUBLISH_X = 638
        const val PUBLISH_WIDTH = 370

        // The CENTER point of every seat on the 1920 x 1080 screen.
        // We use centers because a pane grows/shrinks around its center,
        // so the center stays where it is, no matter the scale.
        val SEAT_CENTERS = mapOf(
            PlayerAreaPosition.BOTTOM to Pair(960.0, 855.0),
            PlayerAreaPosition.TOP to Pair(960.0, 127.0),
            PlayerAreaPosition.LEFT to Pair(295.0, 491.0),
            PlayerAreaPosition.RIGHT to Pair(1625.0, 491.0)
        )

        // Colors.
        val BORDER_INACTIVE = ColorVisual(75, 125, 45)    // dark green border
        val BORDER_ACTIVE = ColorVisual(255, 225, 50)     // yellow border
        val SLOT_VISUAL = ColorVisual(255, 255, 255, 50)  // see-through white for empty stacks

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
    }

    // ------------------------------------------------------------------
    // State
    // ------------------------------------------------------------------

    // The name we show. We keep our own copy so setName() can change it later.
    private var displayedName = faculty.name

    // Is it this player's turn right now?
    private var isActive = initiallyActive

    // ------------------------------------------------------------------
    // The container: everything below lives inside it
    // ------------------------------------------------------------------

    // An invisible pane (no visual). Its position/scale is the position/scale of the whole area.
    // Children use coordinates RELATIVE to its top-left corner: (0, 0) = top-left of the area.
    private val container = Pane<ComponentView>(
        posX = topLeft(position).first,
        posY = topLeft(position).second,
        width = AREA_WIDTH,
        height = AREA_HEIGHT
    )

    // ------------------------------------------------------------------
    // The pieces
    // ------------------------------------------------------------------

    // Outer background = the border. Yellow when active, dark green when not.
    private val background = Pane<CardView>(
        posX = 0,
        posY = 0,
        width = AREA_WIDTH,
        height = AREA_HEIGHT,
        visual = BORDER_INACTIVE
    )

    // Inner background, 6 px smaller on every side, so the outer one looks like a border.
    private val innerBackground = Pane<CardView>(
        posX = 6,
        posY = 6,
        width = AREA_WIDTH - 12,
        height = AREA_HEIGHT - 12,
        visual = ColorVisual(145, 210, 125)
    )

    // The player's name at the top of the area.
    private val nameLabel = Label(
        text = displayedName,
        width = AREA_WIDTH - 30,
        height = 40,
        posX = 15,
        posY = 8,
        font = Font(size = 30)
    )

    // One empty stack for every research area (AI, IT Security, SE, Theoretical).
    // "withIndex" gives us 0, 1, 2, 3 so we can put the stacks next to each other.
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

    // The small title above every stack ("AI", "IT Security", ...), same x as its stack.
    private val researchLabels: Map<ResearchArea, Label> =
        ResearchArea.entries.withIndex().associate { (index, area) ->
            area to Label(
                text = area.displayName(),
                width = STACK_WIDTH,
                height = 30,
                posX = STACKS_START_X + index * (STACK_WIDTH + STACK_GAP),
                posY = STACKS_Y,
                font = Font(size = 20)
            )
        }

    // The stack for published cards (wide, on the right side).
    val publishArea = CardStack<CardView>(
        posX = PUBLISH_X,
        posY = STACKS_Y,
        width = PUBLISH_WIDTH,
        height = STACK_HEIGHT,
        visual = SLOT_VISUAL
    )

    // Title of the publish stack.
    private val publishLabel = Label(
        text = "Publish Area",
        width = 300,
        height = 30,
        posX = PUBLISH_X + 12,
        posY = STACKS_Y,
        font = Font(size = 20)
    )

    // ------------------------------------------------------------------
    // Setup: put all pieces into the container
    // ------------------------------------------------------------------
    init {
        // The order matters: things added LATER are drawn ON TOP of earlier ones.
        container.add(background)
        container.add(innerBackground)
        container.add(nameLabel)
        researchAreas.values.forEach { container.add(it) }
        researchLabels.values.forEach { container.add(it) }
        container.add(publishArea)
        container.add(publishLabel)

        // Show the right border/name and the right size from the very beginning.
        updateActiveHighlight(initiallyActive)
        container.scale = scaleFor(initiallyActive)
    }

    // ------------------------------------------------------------------
    // Public functions (used by HelloScene)
    // ------------------------------------------------------------------

    /** Changes the player's name (e.g. after renaming). */
    fun setName(name: String) {
        displayedName = name
        updateNameLabel()
    }

    /** Updates the LOOK for active/inactive: yellow border + "(active)" in the name. */
    fun updateActiveHighlight(isActive: Boolean) {
        this.isActive = isActive
        background.visual = if (isActive) BORDER_ACTIVE else BORDER_INACTIVE
        updateNameLabel()
    }

    /** Puts the area on a seat with the right size (active = big, inactive = small). */
    fun moveTo(newPosition: PlayerAreaPosition, isActive: Boolean) {
        val (x, y) = topLeft(newPosition)
        container.posX = x
        container.posY = y
        container.scale = scaleFor(isActive)
    }

    /** Adds the whole area to a scene. */
    fun addTo(scene: BoardGameScene) {
        scene.addComponents(container)
    }

    /** Removes the whole area from a scene. */
    fun removeFrom(scene: BoardGameScene) {
        scene.removeComponents(container)
    }

    // ------------------------------------------------------------------
    // Private helpers
    // ------------------------------------------------------------------

    // Name + " (active)" while it's this player's turn.
    private fun updateNameLabel() {
        nameLabel.text = if (isActive) "$displayedName (active)" else displayedName
    }

    // Nice short names for the labels above the stacks.
    private fun ResearchArea.displayName(): String =
        when (this) {
            ResearchArea.AI -> "AI"
            ResearchArea.IT_SECURITY -> "IT Security"
            ResearchArea.SE -> "SE"
            ResearchArea.THEORETICAL -> "Theoretical"
        }
}