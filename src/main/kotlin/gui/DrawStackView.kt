package gui

import service.RootService
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.visual.ImageVisual

/**
 * Displays the draw stack using six predefined images.
 * Only the image matching the current stack level is visible.
 */
class DrawStackView(
    private val rootService: RootService
) {

    /** Create one view for each stack level. */
    private val stackViews = listOf(0, 20, 40, 60, 80, 100)
        .associateWith { level ->
            TokenView(
                posX = 1700,
                posY = 620,
                width = 120,
                height = 170,
                visual = ImageVisual(
                    "draw_stack_pngs/draw_stack_$level.png"
                )
            ).apply {
                isVisible = level == 100
            }
        }

    /** All stack images to be added to the game scene. */
    val views: List<TokenView>
        get() = stackViews.values.toList()

    /** Remember the currently displayed level. */
    private var currentLevel = 100

    /**
     * Updates the visible image according to
     * the actual number of remaining cards.
     */
    fun refresh() {
        val game = rootService.currentGame ?: return
        val cardCount = game.drawStack.size

        val percentage = cardCount * 100.0 / 52

        val level = when {
            cardCount == 0 -> 0
            percentage <= 20 -> 20
            percentage <= 40 -> 40
            percentage <= 60 -> 60
            percentage <= 80 -> 80
            else -> 100
        }

        // Do nothing if the displayed level is already correct.
        if (level == currentLevel) return

        // Show the new stack image before hiding the previous one.
        stackViews.getValue(level).isVisible = true
        stackViews.getValue(currentLevel).isVisible = false

        currentLevel = level
    }
}