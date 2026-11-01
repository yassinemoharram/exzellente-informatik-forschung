package gui

import service.RootService
import service.Refreshable
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.core.Scene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.core.BoardGameApplication
/**
 * Main menu where the player names are entered.
 *
 * - The "+" button is fixed at the top of the panel and never moves.
 * - There is exactly one "-" button. It always sits next to the last player's
 *   text field and removes that last player.
 * - Between MIN_PLAYERS and MAX_PLAYERS players are allowed.
 */
// for Arken of the future the idea is for u to use the start clicked in the sopraApplication place so that u click start then u go to helloscene

/**
 * TODO : map every playerInput to an ID so it can be used in the service part with ease
 */


class MainMenuScene(private val rootService: RootService,private val onStartClicked: (List<String>) -> Unit )  :
    MenuScene(width = 1920, height = 1080), Refreshable {

    private companion object {
        const val MIN_PLAYERS = 2
        const val MAX_PLAYERS = 4

        const val PANEL_WIDTH = 700
        const val PANEL_HEIGHT = 900

        const val ROW_START_Y = 150.0
        const val ROW_STEP = 100.0
        const val INPUT_X = 50
        const val INPUT_WIDTH = 500
        const val SIDE_BUTTON_X = 575
        const val ROW_HEIGHT = 75
    }

    private val contentPanel = Pane<UIComponent>(
        width = PANEL_WIDTH,
        height = PANEL_HEIGHT,
        posX = 1920 / 2 - PANEL_WIDTH / 2,
        posY = 1080 / 2 - PANEL_HEIGHT / 2,
        visual = ColorVisual(Color(0x0C2027))
    )

    private val titleLabel = Label(
        text = "ENTER PLAYER NAMES",
        width = PANEL_WIDTH,
        height = 100,
        posX = 0,
        posY = 30,
        alignment = Alignment.CENTER,
        font = Font(30, Color(0xFFFFFF), "JetBrains Mono ExtraBold")
    )

    /** Public so the application can wire it, e.g. `exitButton.onMouseClicked = { exit() }`. */
    val exitButton = Button(
        text = "EXIT",
        width = 280,
        height = 60,
        posX = 50,
        posY = 790,
        font = Font(22, Color(0xFFFFFF), "JetBrains Mono ExtraBold"),
        visual = ColorVisual(Color(0x49585D))
    )

    private val startButton = Button(
        text = "START GAME",
        width = 280,
        height = 60,
        posX = 370,
        posY = 790,
        font = Font(22, Color(0xFFFFFF), "JetBrains Mono ExtraBold"),
        visual = ColorVisual(Color(0x49585D))
    ).apply {
        onMouseClicked = { startGame() }
    }

    private val errorLabel = Label(
        text = "",
        width = 600,
        height = 60,
        posX = 50,
        posY = 700,
        alignment = Alignment.CENTER,
        font = Font(20, Color(0xFF7777), "JetBrains Mono ExtraBold")
    )

    /** Fixed at the top right of the panel (same column as the "-" button). Never moves. */
    private val addButton = Button(
        text = "+",
        width = ROW_HEIGHT,
        height = ROW_HEIGHT,
        posX = SIDE_BUTTON_X,
        posY = 42,
        font = Font(35, Color(0xFFFFFF), "JetBrains Mono ExtraBold"),
        visual = ColorVisual(Color(0x49585D))
    ).apply {
        onMouseClicked = { addPlayer() }
    }

    /** The one and only "-" button. Its position follows the last player. */
    private val removeButton = Button(
        text = "-",
        width = ROW_HEIGHT,
        height = ROW_HEIGHT,
        posX = SIDE_BUTTON_X,
        posY = ROW_START_Y,
        font = Font(35, Color(0xFFFFFF), "JetBrains Mono ExtraBold"),
        visual = ColorVisual(Color(0x49585D))
    ).apply {
        onMouseClicked = { removeLastPlayer() }
    }

    /** Name fields of all current players, in display order. */
    private val playerInputs = mutableListOf<TextField>()

    private fun createPlayerInput() = TextField(
        posX = INPUT_X,
        posY = ROW_START_Y,
        width = INPUT_WIDTH,
        height = ROW_HEIGHT,
        font = Font(20.0, Color(0x0f141f)),
        prompt = ""
    )

    //Done by Berke
    private fun addPlayer() {
        if (playerInputs.size >= MAX_PLAYERS) return

        val input = createPlayerInput()
        playerInputs.add(input)
        contentPanel.add(input)

        errorLabel.text = ""
        updateLayout()
    }

    private fun removeLastPlayer() {
        if (playerInputs.size <= MIN_PLAYERS) return

        val input = playerInputs.removeAt(playerInputs.lastIndex)
        contentPanel.remove(input)

        errorLabel.text = ""
        updateLayout()
    }

    /**
     * Puts everything in place after any change: field positions, prompts,
     * the "-" button next to the last field, and visibility of "+" / "-".
     */
    private fun updateLayout() {
        playerInputs.forEachIndexed { i, input ->
            input.posY = ROW_START_Y + ROW_STEP * i
            input.prompt = "Enter player ${i + 1}"
        }
        removeButton.posY = ROW_START_Y + ROW_STEP * (playerInputs.size - 1)
        removeButton.isVisible = playerInputs.size > MIN_PLAYERS
        addButton.isVisible = playerInputs.size < MAX_PLAYERS
    }

    private fun startGame() {
        val names = playerInputs.map { it.text.trim() }

        when {
            names.size < MIN_PLAYERS -> {
                errorLabel.text = "At least $MIN_PLAYERS players are needed."
                return
            }

            names.any { it.isBlank() } -> {
                errorLabel.text = "Enter a name for every player."
                return
            }

            names.map { it.lowercase() }.toSet().size != names.size -> {
                errorLabel.text = "Player names must be unique."
                return
            }
        }

        errorLabel.text = ""

        onStartClicked(names)


        // The game service should create the Faculty(name) objects from this list.
        // rootService.gameService.startNewGame(names)
    }

    init {
        contentPanel.addAll(titleLabel, addButton, removeButton, exitButton, startButton, errorLabel)

        repeat(MIN_PLAYERS) {
            val input = createPlayerInput()
            playerInputs.add(input)
            contentPanel.add(input)
        }
        updateLayout()

        addComponents(contentPanel)
    }
}
