package gui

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
import tools.aqua.bgw.visual.ImageVisual

/**
 * Player setup screen for Exzellente Informatik-Forschung.
 *
 * The visual idea is the "Neon Lab" design:
 * - A full-screen dark card-themed background.
 * - A framed setup panel on the left.
 * - Player rows and button artwork loaded from PNG files.
 * - Live text fields and BGW buttons placed above the PNG artwork.
 *
 * PNGs provide the appearance. The text fields and buttons remain real BGW
 * components so players can type, reorder names, shuffle, add or remove players,
 * and start the game.
 *
 * This scene does not prepare or start the game service itself. After validation,
 * [onStartClicked] receives the player names in their chosen order.
 * SopraApplication handles game preparation and changes to the game scene.
 *
 * @param rootService retained for the existing application and Refreshable setup
 * @param onStartClicked callback that receives the validated names in turn order
 */
class MainMenuScene(
    private val rootService: RootService,
    private val onStartClicked: (List<String>) -> Unit
) : MenuScene(width = 1920, height = 1080), Refreshable {

    private companion object {
        const val MIN_PLAYERS = 2
        const val MAX_PLAYERS = 4
        const val MAX_NAME_LENGTH = 12

        /** Position and size of the setup panel on the 1920×1080 screen. */
        const val PANEL_WIDTH = 910
        const val PANEL_HEIGHT = 870
        const val PANEL_X = 140
        const val PANEL_Y = 110

        /** Player-row positions are relative to the setup panel. */
        const val ROW_START_Y = 292.0
        const val ROW_STEP = 88.0
        const val ROW_BACKGROUND_X = 45
        const val ROW_BACKGROUND_WIDTH = 810
        const val ROW_BACKGROUND_HEIGHT = 68

        /** Name fields sit inside the player-row art. */
        const val INPUT_X = 145
        const val INPUT_WIDTH = 475
        const val INPUT_HEIGHT = 52

        /** Reorder buttons sit on the right side of each row. */
        const val ARROW_UP_X = 665
        const val ARROW_DOWN_X = 730
        const val ARROW_WIDTH = 50
        const val ARROW_HEIGHT = 34


        val GOLD = Color(0xE6C779)
        val PINK = Color(0xFF8298)

        const val FONT_NAME = "JetBrains Mono ExtraBold"
    }

    /**
     * Panel background PNG.
     *
     * This pane contains only UIComponents such as labels, buttons, and text
     * fields. The row artwork is provided by image-backed buttons below.
     */
    private val contentPanel = Pane<UIComponent>(
        width = PANEL_WIDTH,
        height = PANEL_HEIGHT,
        posX = PANEL_X,
        posY = PANEL_Y,
        visual = ImageVisual("setup_panel.png")
    )


    /** Shows the allowed number of players. */
    private val playersLabel = Label(
        text = "PLAYERS  ·  2–4",
        width = 300,
        height = 35,
        posX = 40,
        posY = 200,
        font = Font(14, GOLD, FONT_NAME)
    )

    /**
     * Name fields stored in turn order.
     *
     * The player names are entered at runtime, so these remain real TextFields
     * rather than text baked into an image.
     */
    private val playerInputs = mutableListOf<TextField>()

    /**
     * One image-backed BGW button per possible player row.
     *
     * The Button acts as a drawable row background. It is added before the
     * fields and labels so those controls appear on top of the row artwork.
     */
    private val playerRowBackgrounds = List(MAX_PLAYERS) { row ->
        Button(
            text = "",
            posX = ROW_BACKGROUND_X,
            posY = ROW_START_Y + row * ROW_STEP,
            width = ROW_BACKGROUND_WIDTH,
            height = ROW_BACKGROUND_HEIGHT,
            visual = ImageVisual("player_row.png")
        )
    }

    /** Creates a real editable field for one player's name. */
    private fun createPlayerInput() = TextField(
        posX = INPUT_X,
        posY = ROW_START_Y + 8.0,
        width = INPUT_WIDTH,
        height = INPUT_HEIGHT,
        font = Font(20.0, Color(0x151927)),
        prompt = ""
    )

    /**
     * Creates an image-backed reorder button.
     *
     * The PNG contains the arrow artwork. This remains a real BGW Button so
     * its click can move the corresponding player name.
     *
     * @param imageName resource filename for the arrow PNG
     * @param x horizontal position within the panel
     * @param onClick operation to perform when clicked
     */
    private fun createArrowButton(
        imageName: String,
        x: Int,
        onClick: () -> Unit
    ) = Button(
        text = "",
        width = ARROW_WIDTH,
        height = ARROW_HEIGHT,
        posX = x,
        posY = ROW_START_Y + 17.0,
        visual = ImageVisual(imageName)
    ).apply {
        onMouseClicked = { onClick() }
    }

    /** Move the name in this row one position earlier in turn order. */
    private val moveUpButtons = List(MAX_PLAYERS) { row ->
        createArrowButton("button_arrow_up.png", ARROW_UP_X) {
            movePlayer(row, -1)
        }
    }

    /** Move the name in this row one position later in turn order. */
    private val moveDownButtons = List(MAX_PLAYERS) { row ->
        createArrowButton("button_arrow_down.png", ARROW_DOWN_X) {
            movePlayer(row, 1)
        }
    }

    /**
     * Add-player button. Its PNG includes the “ADD PLAYER” wording;
     * the BGW button itself stays clickable.
     */
    private val addButton = Button(
        text = "",
        width = 175,
        height = 48,
        posX = 545,
        posY = 180,
        visual = ImageVisual("button_add_player_labeled.png")
    ).apply {
        onMouseClicked = { addPlayer() }
    }

    /**
     * Remove-player button. Removes the last player, but never below two.
     */
    private val removeButton = Button(
        text = "",
        width = 125,
        height = 48,
        posX = 735,
        posY = 180,
        visual = ImageVisual("button_remove_labeled.png")
    ).apply {
        onMouseClicked = { removeLastPlayer() }
    }

    /** Button that randomizes the current player order. */
    private val shuffleButton = Button(
        text = "",
        width = 330,
        height = 55,
        posX = 55,
        posY = 670,
        visual = ImageVisual("button_shuffle_order_labeled.png")
    ).apply {
        onMouseClicked = { shufflePlayers() }
    }

    /** Displays validation messages when player names need correction. */
    private val errorLabel = Label(
        text = "",
        width = 440,
        height = 55,
        posX = 405,
        posY = 670,
        alignment = Alignment.CENTER,
        font = Font(14, PINK, FONT_NAME),
        isWrapText = true
    )

    /**
     * Public so SopraApplication can keep connecting this button to `exit()`.
     * Its visible “EXIT” wording is part of the PNG.
     */
    val exitButton = Button(
        text = "",
        width = 300,
        height = 60,
        posX = 55,
        posY = 770,
        visual = ImageVisual("button_exit_labeled.png")
    )

    /**
     * Starts the game setup after the player names pass validation.
     * The “START GAME” wording is part of the PNG.
     */
    private val startButton = Button(
        text = "",
        width = 470,
        height = 60,
        posX = 385,
        posY = 770,
        visual = ImageVisual("button_start_game_labeled.png")
    ).apply {
        onMouseClicked = { startGame() }
    }

    /** Player numbers displayed beside the editable name fields. */
    private val playerNumberLabels = List(MAX_PLAYERS) { row ->
        Label(
            text = "%02d".format(row + 1),
            width = 55,
            height = 40,
            posX = 58,
            posY = ROW_START_Y + row * ROW_STEP + 14.0,
            alignment = Alignment.CENTER,
            font = Font(14, GOLD, FONT_NAME)
        )
    }

    /**
     * Adds one player field, unless the four-player maximum has been reached.
     */
    fun addPlayer() {
        if (playerInputs.size >= MAX_PLAYERS) return

        val input = createPlayerInput()
        playerInputs.add(input)
        contentPanel.add(input)

        errorLabel.text = ""
        updateLayout()
    }

    /**
     * Removes the final player field, unless only the minimum two players remain.
     */
    fun removeLastPlayer() {
        if (playerInputs.size <= MIN_PLAYERS) return

        val input = playerInputs.removeAt(playerInputs.lastIndex)
        contentPanel.remove(input)

        errorLabel.text = ""
        updateLayout()
    }

    /**
     * Swaps the names in adjacent rows to change their turn order.
     * The fields remain in place; only their text is exchanged.
     *
     * @param index row of the player to move
     * @param direction -1 to move up, +1 to move down
     */
    private fun movePlayer(index: Int, direction: Int) {
        val otherIndex = index + direction
        if (index !in playerInputs.indices || otherIndex !in playerInputs.indices) return

        val currentName = playerInputs[index].text
        playerInputs[index].text = playerInputs[otherIndex].text
        playerInputs[otherIndex].text = currentName

        errorLabel.text = ""
    }

    /** Randomly rearranges the entered names while keeping the same player fields. */
    private fun shufflePlayers() {
        val shuffledNames = playerInputs.map { it.text }.shuffled()

        playerInputs.forEachIndexed { index, input ->
            input.text = shuffledNames[index]
        }

        errorLabel.text = ""
    }

    /**
     * Repositions fields and arrows, and shows only rows and controls
     * that correspond to existing players.
     */
    private fun updateLayout() {
        playerInputs.forEachIndexed { index, input ->
            input.posY = ROW_START_Y + ROW_STEP * index + 8.0
            input.prompt = "Enter player ${index + 1}"
        }

        for (row in 0 until MAX_PLAYERS) {
            val playerExists = row < playerInputs.size
            val rowY = ROW_START_Y + ROW_STEP * row

            playerRowBackgrounds[row].posY = rowY
            playerRowBackgrounds[row].isVisible = playerExists
            playerNumberLabels[row].isVisible = playerExists

            moveUpButtons[row].posY = rowY + 17.0
            moveUpButtons[row].isVisible = playerExists && row > 0

            moveDownButtons[row].posY = rowY + 17.0
            moveDownButtons[row].isVisible =
                playerExists && row < playerInputs.lastIndex
        }

        addButton.isVisible = playerInputs.size < MAX_PLAYERS
        removeButton.isVisible = playerInputs.size > MIN_PLAYERS
    }

    /**
     * Validates the names, then passes them in their displayed order to the
     * existing application callback. SopraApplication prepares the game and
     * switches to the game scene; this screen does not call game services itself.
     */
    private fun startGame() {
        val names = playerInputs.map { it.text.trim() }

        when {
            names.size !in MIN_PLAYERS..MAX_PLAYERS -> {
                errorLabel.text = "Choose between 2 and 4 players."
                return
            }

            names.any { it.isBlank() } -> {
                errorLabel.text = "Enter a name for every player."
                return
            }

            names.any { it.length > MAX_NAME_LENGTH } -> {
                errorLabel.text = "Names can have at most $MAX_NAME_LENGTH characters."
                return
            }

            names.map { it.lowercase() }.toSet().size != names.size -> {
                errorLabel.text = "Player names must be unique."
                return
            }
        }

        errorLabel.text = ""

        // Preserve the existing handoff to SopraApplication and the game setup.
        onStartClicked(names)
    }

    init {
        // Use the 1920×1080 PNG as the scene background.
        background = ImageVisual("menu_background.png")

        // Add the panel to the scene. Its PNG supplies the panel artwork.
        addComponents(contentPanel)

        // Add row artwork first so all labels, fields, and arrows appear above it.
        contentPanel.addAll(playerRowBackgrounds)

        // Add headings, actions, and feedback labels.
        contentPanel.addAll(

            playersLabel,
            addButton,
            removeButton,
            shuffleButton,
            errorLabel,
            exitButton,
            startButton
        )

        // Add row numbers and reorder buttons over their PNG row backgrounds.
        contentPanel.addAll(playerNumberLabels)
        contentPanel.addAll(moveUpButtons)
        contentPanel.addAll(moveDownButtons)

        // Begin with the required minimum of two editable player names.
        repeat(MIN_PLAYERS) {
            val input = createPlayerInput()
            playerInputs.add(input)
            contentPanel.add(input)
        }

        // Set initial field positions and hide controls for unused rows.
        updateLayout()
    }
}