package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * Zeigt das grüne Aktionsmenü links neben dem Spieler an
 *hier kann der Spieler auswählen, was er in seinem Zug machen möchte
 */
class ActionPanel(
    private val rootService: RootService
) : Refreshable {

    //Panel für das Menü
    val pane = Pane<UIComponent>(
        posX = 25,
        posY = 690,
        width = 390,
        height = 330,
        visual = ColorVisual(255, 255, 255,50)
    )

    //Erste Aktion: 1) Neue Ideen gewinnen 1AP
    private val neueIdeenButton = Button(
        posX = 10,
        posY = 10,
        width = 175,
        height = 65,
        text = "Neue Ideen gewinnen (1 AP)",
        font = Font(14),
        isWrapText = true //falls der Text zu lang ist, wird er automatisch in die nächste Zeile umgebrochen
    ).apply {
        //beim klicken =>Methode aufrufen
        onMouseClicked = {
            neueIdeenGewinnen()
        }
    }

    //die anderen 5 Plätze sidn für die anderen 5 Aktion(bleiben erstmal frei)
    private val button2 = Button(
        posX = 195,
        posY = 10,
        width = 175,
        height = 65,
        text = "Noch frei"
    ).apply {
        isDisabled = true
    }

    private val button3 = Button(
        posX = 10,
        posY = 90,
        width = 175,
        height = 65,
        text = "Noch frei"
    ).apply {
        isDisabled = true
    }

    private val button4 = Button(
        posX = 195,
        posY = 90,
        width = 175,
        height = 65,
        text = "Noch frei"
    ).apply {
        isDisabled = true
    }

    private val button5 = Button(
        posX = 10,
        posY = 170,
        width = 175,
        height = 65,
        text = "Noch frei"
    ).apply {
        isDisabled = true
    }

    private val button6 = Button(
        posX = 195,
        posY = 170,
        width = 175,
        height = 65,
        text = "Noch frei"
    ).apply {
        isDisabled = true
    }

    //warnungen, wenn der Spieler nicht genug AP hat oder sonstiges( am Anfang ist kein text)
    private val fehlerLabel = Label(
        posX = 10,
        posY = 250,
        width = 370,
        height = 60,
        text = "",
        font = Font(16),
        isWrapText = true
    )

    init {
        // 6 Knöpfe + FehlerText auf unsere grüne Hauptfläche
        pane.addAll(
            neueIdeenButton,
            button2,
            button3,
            button4,
            button5,
            button6,
            fehlerLabel
        )

        //Panel vertekt im Knopf
        pane.isVisible = false

        // Das Panel bekommt Meldungen vom Service um Fehlermeldungen richtig zu schicken
        rootService.addRefreshable(this)
    }

    /**
     *wird ausgeführt, wenn man auf den ersten Button klickt
     */
    fun neueIdeenGewinnen() {
        //alte Fehlermeldungen weg
        fehlerLabel.text = ""

        //die eigentliche Aktion macht der Service
        rootService.playerActionService.neueIdeenGewinnen()
    }

    /**
     *Zeigt eine Fehlermeldung im Panel an(aus dem Refreshable Interface)
     */
    override fun meldeFehler(message: String) {
        fehlerLabel.text = message
    }
}