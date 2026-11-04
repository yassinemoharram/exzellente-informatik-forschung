package gui

import entity.FacultyGame
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * Main menu where the player names are entered.
 *
 * - The "+" button is fixed at the top of the panel and never moves.
 * - There is exactly one "-" button. It always sits next to the last player's
 *   text field and removes that last player.
 * - Every row has a "▲" and a "▼" button to move that player up or down.
 * - "SHUFFLE ORDER" randomizes the order of the entered names.
 * - Between MIN_PLAYERS and MAX_PLAYERS players are allowed.
 *
 * [onStartClicked] receives the validated names in display order
 * (SopraApplication passes them on to HelloScene). The first name starts.
 *
 * TODO: map every player input to an ID so the service layer can use it easily
 * (later: PlayerSetup(name, position)).
 */
class MainMenuScene(
    private val rootService: RootService,
    private val onStartClicked: (List<String>) -> Unit
) : MenuScene(width = 1920, height = 1080), Refreshable {

    private companion object {
        const val MIN_PLAYERS = 2
        const val MAX_PLAYERS = 4
        const val MAX_NAME_LENGTH = 12

        const val PANEL_WIDTH = 700
        const val PANEL_HEIGHT = 900

        const val ROW_START_Y = 150.0
        const val ROW_STEP = 100.0
        const val INPUT_X = 50
        const val INPUT_WIDTH = 400          // was 500, makes room for the arrow buttons
        const val SIDE_BUTTON_X = 575
        const val ROW_HEIGHT = 75

        // Arrow buttons: two small buttons stacked next to every text field.
        const val ARROW_X = 465
        const val ARROW_WIDTH = 90
        const val ARROW_HEIGHT = 35
        const val ARROW_GAP = 5

        val FONT_COLOR = Color(0xFFFFFF)
        const val FONT_NAME = "JetBrains Mono ExtraBold"
        val BUTTON_COLOR = Color(0x49585D)
        val START_COLOR = Color(0x3E7D4F)
        val EXIT_COLOR = Color(0x8A4A4A)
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
        font = Font(30, FONT_COLOR, FONT_NAME)
    )

    /** Public so the application can wire it, e.g. `exitButton.onMouseClicked = { exit() }`. */
    val exitButton = Button(
        text = "EXIT",
        width = 280,
        height = 60,
        posX = 50,
        posY = 790,
        font = Font(22, FONT_COLOR, FONT_NAME),
        visual = ColorVisual(EXIT_COLOR)
    )

    private val startButton = Button(
        text = "START GAME",
        width = 280,
        height = 60,
        posX = 370,
        posY = 790,
        font = Font(22, FONT_COLOR, FONT_NAME),
        visual = ColorVisual(START_COLOR)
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
        font = Font(20, Color(0xFF7777), FONT_NAME)
    )

    /** Randomizes the order of the entered names. */
    private val shuffleButton = Button(
        text = "SHUFFLE ORDER",
        width = 600,
        height = 60,
        posX = 50,
        posY = 620,
        font = Font(22, FONT_COLOR, FONT_NAME),
        visual = ColorVisual(BUTTON_COLOR)
    ).apply {
        onMouseClicked = { shufflePlayers() }
    }

    /** Fixed at the top right of the panel (same column as the "-" button). Never moves. */
    private val addButton = Button(
        text = "+",
        width = ROW_HEIGHT,
        height = ROW_HEIGHT,
        posX = SIDE_BUTTON_X,
        posY = 42,
        font = Font(35, FONT_COLOR, FONT_NAME),
        visual = ColorVisual(BUTTON_COLOR)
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
        font = Font(35, FONT_COLOR, FONT_NAME),
        visual = ColorVisual(BUTTON_COLOR)
    ).apply {
        onMouseClicked = { removeLastPlayer() }
    }

    /** Name fields of all current players, in display order. */
    private val playerInputs = mutableListOf<TextField>()

    /** "▲" buttons, one per possible row (index = row). Only the needed ones are visible. */
    private val moveUpButtons = List(MAX_PLAYERS) { row ->
        createArrowButton("▲") { movePlayer(row, -1) }
    }

    /** "▼" buttons, one per possible row (index = row). Only the needed ones are visible. */
    private val moveDownButtons = List(MAX_PLAYERS) { row ->
        createArrowButton("▼") { movePlayer(row, +1) }
    }

    private fun createArrowButton(symbol: String, onClick: () -> Unit) = Button(
        text = symbol,
        width = ARROW_WIDTH,
        height = ARROW_HEIGHT,
        posX = ARROW_X,
        posY = ROW_START_Y,
        font = Font(16, FONT_COLOR, FONT_NAME),
        visual = ColorVisual(BUTTON_COLOR)
    ).apply {
        onMouseClicked = { onClick() }
    }

    private fun createPlayerInput() = TextField(
        posX = INPUT_X,
        posY = ROW_START_Y,
        width = INPUT_WIDTH,
        height = ROW_HEIGHT,
        font = Font(20.0, Color(0x0f141f)),
        prompt = ""
    )

    // Done by Berke
    fun addPlayer() {
        if (playerInputs.size>=MAX_PLAYERS) return

        val input = createPlayerInput()
        playerInputs.add(input)
        contentPanel.add(input)

        errorLabel.text =""
        updateLayout()
    }

    fun removeLastPlayer() {
        if (playerInputs.size <= MIN_PLAYERS) return

        val input =playerInputs.removeAt(playerInputs.lastIndex)
        contentPanel.remove(input)

        errorLabel.text =""
        updateLayout()
    }

    /**
     * Moves the player in row [index] one row up ([direction] = -1) or down ([direction] = +1).
     * We swap the TEXTS of the two fields, so the fields themselves stay where they are.
     */
    private fun movePlayer(index: Int, direction: Int) {
        val other = index + direction
        if (index !in playerInputs.indices || other !in playerInputs.indices) return

        val first = playerInputs[index]
        val second = playerInputs[other]
        val temp = first.text
        first.text = second.text
        second.text = temp

        errorLabel.text = ""
    }

    /** Puts the entered names in a random order. */
    private fun shufflePlayers() {
        val shuffled = playerInputs.map { it.text }.shuffled()
        playerInputs.forEachIndexed { i, input -> input.text = shuffled[i] }

        errorLabel.text = ""
    }

    /**
     * Puts everything in place after any change: field positions, prompts,
     * the arrow buttons, the "-" button next to the last field,
     * and visibility of "+" / "-".
     */
    private fun updateLayout() {
        playerInputs.forEachIndexed { i, input ->
            input.posY = ROW_START_Y + ROW_STEP * i
            input.prompt = "Enter player ${i + 1}"
        }

        // Arrow buttons: only for existing rows; the first has no "▲", the last no "▼".
        for (row in 0 until MAX_PLAYERS) {
            val rowY = ROW_START_Y + ROW_STEP * row
            val exists = row < playerInputs.size

            moveUpButtons[row].posY = rowY
            moveUpButtons[row].isVisible = exists && row > 0

            moveDownButtons[row].posY = rowY + ARROW_HEIGHT + ARROW_GAP
            moveDownButtons[row].isVisible = exists && row < playerInputs.size - 1
        }

        removeButton.posY = ROW_START_Y + ROW_STEP * (playerInputs.size - 1)
        removeButton.isVisible = playerInputs.size > MIN_PLAYERS
        addButton.isVisible = playerInputs.size < MAX_PLAYERS
    }

    /**
     * added the check suggested by berke : Names can have at most MAX_NAME_LENGTH characters (i chose 12)
     * the rest are just usual checks
     */
    private fun startGame() {
        val names = playerInputs.map { it.text.trim() }

        when {
            names.any { it.length > MAX_NAME_LENGTH } -> {
                errorLabel.text = "Names can have at most $MAX_NAME_LENGTH characters."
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
        // Later the game service creates the Faculty objects from this list:
        // rootService.gameService.startNewGame(names)


    }

    init {
        contentPanel.addAll(
            titleLabel,
            addButton,
            removeButton,
            shuffleButton,
            exitButton,
            startButton,
            errorLabel
        )
        contentPanel.addAll(moveUpButtons)
        contentPanel.addAll(moveDownButtons)

        repeat(MIN_PLAYERS) {
            val input = createPlayerInput()
            playerInputs.add(input)
            contentPanel.add(input)
        }

        updateLayout()
        addComponents(contentPanel)

    }
}