package gui

import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.animation.DelayAnimation

/**
 * Displays the title-screen image and a clickable area over its PLAY graphic.
 *
 * @param onStart called when the player clicks PLAY
 */
class TitleScene(
    private val onStart: () -> Unit
) : MenuScene(width = 1920, height = 1080) {

    /** Full-screen image containing the title and PLAY artwork. */
    private val titleBackground = Pane<UIComponent>(
        posX = 0,
        posY = 0,
        width = 1920,
        height = 1080,
        visual = ImageVisual("titleScreen.png")
    )

    /**
     * Transparent hit area placed over the PLAY graphic in the image.
     * The background image supplies the visible PLAY text and outline.
     */
    private val playButton = Button(
        posX = 238,
        posY = 704,
        width = 238,
        height = 60,
        text = "",
        visual = ColorVisual(255, 255, 255, 0)
    ).apply {
        onMouseClicked = { proceed() }
    }

    /** Prevents multiple clicks from opening the next screen more than once. */
    private var waitingForClick = true

    /** Opens the main menu once. */
    private fun proceed() {
        if (!waitingForClick) return

        waitingForClick = false
        onStart()
    }

    init {
        titleBackground.add(playButton)
        addComponents(titleBackground)
    }
}