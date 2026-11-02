
package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * Displays the action log of the game.
 */
class ActionLogScene(
    private val rootService: RootService
) : BoardGameScene(), Refreshable {

    private val titleLabel = Label(
        width = 900,
        height = 60,
        posX = 50,
        posY = 40,
        text = "Spielprotokoll",
        font = Font(size = 32)
    )

    private val logLabels = mutableListOf<Label>()

    init {
        background = ColorVisual(245, 245, 245)

        addComponents(titleLabel)

        rootService.actionLogService.addRefreshable(this)

        refreshAfterLogEntry()
    }

    override fun refreshAfterLogEntry() {

        // Remove old labels
        logLabels.forEach { removeComponents(it) }
        logLabels.clear()

        val entries = rootService.actionLogService.getEntries()

        if (entries.isEmpty()) {
            addLogLabel("Noch keine Aktionen.", 0)
        } else {
            entries.forEachIndexed { index, entry ->
                addLogLabel("${index + 1}. $entry", index)
            }
        }
    }

    private fun addLogLabel(message: String, index: Int) {

        val label = Label(
            width = 1300,
            height = 40,
            posX = 50,
            posY = 130 + index * 45,
            text = message,
            font = Font(size = 22)
        )

        logLabels.add(label)
        addComponents(label)
    }
}
