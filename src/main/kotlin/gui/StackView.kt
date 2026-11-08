package gui

import service.RootService
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.visual.ImageVisual

/**
 * Manages the visual representation of the draw and discard stacks.
 * Updates their thickness according to the number of cards.
 */
class StackView(
    private val rootService: RootService,
    private val cardImageLoader: CardImageLoader
) {

    /**
     * Creates the visual layers of the draw stack.
     */
    private val stackViews = listOf(0, 20, 40, 60, 80, 100).associateWith { level ->
        TokenView(
            posX = 1700,
            posY = 620,
            width = 120,
            height = 170,
            visual = ImageVisual("draw_stack_pngs/draw_stack_$level.png")
        ).apply {
            isVisible = false
        }
    }

    /** All visual layers of the draw stack. */
    val views: List<TokenView>
        get() = stackViews.values.toList()

    private var currentLevel = 100

    /**
     * Creates the visual layers of the discard stack.
     * Reuses the same images as the draw stack.
     */
    private val discardStackViews = listOf(0, 20, 40, 60, 80, 100).associateWith { level ->
        TokenView(
            posX = 1520,
            posY = 605,
            width = 120,
            height = 170,
            visual = ImageVisual("draw_stack_pngs/draw_stack_$level.png")
        ).apply {
            isVisible = false
        }
    }

    /** All visual layers of the discard stack. */
    val discardViews: List<TokenView>
        get() = discardStackViews.values.toList()

    private var currentDiscardLevel = 0

    /** Displays the most recently discarded card. */
    var discardCardView: CardView? = null
        private set

    /**
     * Calculates the image level based on the number of cards.
     */
    private fun calculateStackLevel(cardCount: Int): Int {
        val percentage = cardCount * 100.0 / 52

        return when {
            cardCount == 0 -> 0
            percentage <= 20 -> 20
            percentage <= 40 -> 40
            percentage <= 60 -> 60
            percentage <= 80 -> 80
            else -> 100
        }
    }

    /**
     * Updates the thickness of both stacks.
     * Displays new layers before hiding previous ones.
     */
    /**
     * Updates both stack images according to their card counts.
     * Shows the new image before hiding the previous one.
     */
    /**
     * Updates both stack images according to their card counts.
     * Shows the new image before hiding the previous one
     * to prevent flickering.
     */
    /**
     * Updates both stacks without recreating their images.
     * Shows the new image before hiding the previous one.
     */
    fun refresh() {
        refreshDrawStack()
        refreshDiscardStackLevel()
    }

    /** Updates the draw stack image according to its card count. */
    fun refreshDrawStack() {
        val game = rootService.currentGame ?: return

        val drawLevel = calculateStackLevel(game.drawStack.size)

        // Show the new draw stack image first.
        stackViews.getValue(drawLevel).isVisible = true

        // Hide the previous draw stack image only if it changed.
        if (drawLevel != currentLevel) {
            stackViews.getValue(currentLevel).isVisible = false
        }

        currentLevel = drawLevel
    }

    /** Updates the discard stack image according to its card count. */
    fun refreshDiscardStackLevel() {
        val game = rootService.currentGame ?: return

        val discardLevel = calculateStackLevel(game.discardStack.size)

        // Show the new discard stack image first.
        discardStackViews.getValue(discardLevel).isVisible = true

        // Hide the previous discard stack image only if it changed.
        if (discardLevel != currentDiscardLevel) {
            discardStackViews.getValue(currentDiscardLevel).isVisible = false
        }

        currentDiscardLevel = discardLevel
    }

    /** Updates the visual representation of the top discard card. */
    fun refreshDiscardStack() {
        val game = rootService.currentGame ?: return

        if (game.discardStack.isEmpty()) {
            discardCardView = null
            return
        }

        val card = game.discardStack.peek()
        val cardVisual = cardImageLoader.frontImageFor(card.suit, card.value)
        val currentView = discardCardView

        if (currentView == null) {
            discardCardView = CardView(
                posX = 1500,
                posY = 620,
                width = 110,
                height = 140,
                front = cardVisual
            ).apply {
                showFront()
            }
        } else {
            currentView.frontVisual = cardVisual
            currentView.backVisual = cardVisual
            currentView.showFront()
        }
    }
}