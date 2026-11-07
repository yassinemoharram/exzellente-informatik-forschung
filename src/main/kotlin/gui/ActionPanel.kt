package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import entity.ResearchCard

/**
 * Zeigt das grüne Aktionsmenü links neben dem Spieler an
 *hier kann der Spieler auswählen, was er in seinem Zug machen möchte
 */
class ActionPanel(
    private val rootService: RootService,
    private val getSelectedCard: () -> ResearchCard?,
    private val zeigeStrategieKarten: (List<ResearchCard>) -> Unit,
    private val getSelectedLiteratureIndex: () -> Int?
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


    private val konkurrenzButton = Button(
        posX = 195,
        posY = 10,
        width = 175,
        height = 65,
        text = "Konkurrenz ausbremsen (2 AP)",
        font = Font(14),
        isWrapText = true
    ).apply {
        onMouseClicked = {
            konkurrenzAusbremsen()
        }
    }


    //3) Strategie anpassen (1 AP)
    private val button3 = Button(
        posX = 10,
        posY = 90,
        width = 175,
        height = 65,
        text = "Strategie anpassen (1 AP)",
        font = Font(14),
        isWrapText = true
    ).apply {
        onMouseClicked = {
            strategieAnpassen()
        }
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

    // 6) Literatur nutzen (2 AP)
    private val button6 = Button(
        posX = 195,
        posY = 170,
        width = 175,
        height = 65,
        text = "Literatur nutzen (2 AP)",
        font = Font(14),
        isWrapText = true
    ).apply {
        onMouseClicked = {
            literaturNutzen()
        }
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

    /**
     * Notifies HelloScene when the player requests
     * the Konkurrenz ausbremsen action.
     */
    var onKonkurrenzAusbremsenRequested: (() -> Unit)? = null


    init {
        // 6 Knöpfe + FehlerText auf unsere grüne Hauptfläche
        pane.addAll(
            neueIdeenButton,
            konkurrenzButton,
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
     * Starts the Konkurrenz ausbremsen action.
     * The player must select an opponent and a research area.
     */
    private fun konkurrenzAusbremsen() {
        fehlerLabel.text = ""
        onKonkurrenzAusbremsenRequested?.invoke()

    }



    /**
     * Startet Strategie anpassen mit der ausgewählten Handkarte
     */
    fun strategieAnpassen(): List<ResearchCard>? {
        //alte Fehlermeldung entfernen
        fehlerLabel.text = ""

        //ausgewählte Handkarte aus HelloScene holen
        val handkarte = getSelectedCard()

        //prüfen, ob der Spieler eine Karte ausgewählt hat
        if (handkarte == null) {
            fehlerLabel.text = "Bitte wähle eine Handkarte aus und drücke dann auf Strategie anpassen."
            return null
        }

        //handkarte abwerfen und 2 neue Karten ziehen
        val karten = rootService.playerActionService.starteStrategieAnpassen(handkarte)

        if (karten != null) {
            zeigeStrategieKarten(karten)
            fehlerLabel.text = "Wähle jetzt eine der beiden Karten zum *ABWERFEN* aus."
        }

        return karten
    }

    /**
     * Führt die Aktion "Literatur nutzen" mit der ausgewählten
     * Karte aus der zentralen Literatur aus.
     */
    fun literaturNutzen() {
        fehlerLabel.text = ""

        val index = getSelectedLiteratureIndex()

        if (index == null) {
            fehlerLabel.text =
                "Bitte wähle zuerst eine Karte aus der zentralen Literatur aus."
            return
        }

        // Während Strategie anpassen darf keine andere Aktion ausgeführt werden.
        if (rootService.playerActionService.istStrategieAnpassenAktiv()) {
            fehlerLabel.text = "Bitte zuerst Strategie anpassen beenden."
            return
        }

        try {
            rootService.playerActionService.useLiterature(index)
            fehlerLabel.text = "Literatur erfolgreich genutzt."
        } catch (e: IllegalArgumentException) {
            fehlerLabel.text = e.message ?: "Aktion nicht erlaubt."
        } catch (e: IllegalStateException) {
            fehlerLabel.text = e.message ?: "Kein Spiel gestartet."
        }
    }

    /**
     * Zeigt dem Spieler einen Hinweis im ActionPanel.
     */
    fun zeigeHinweis(message: String) {
        fehlerLabel.text = message
    }

    /**
     * Zeigt eine Fehlermeldung an und öffnet das Aktionsmenü,
     * damit der Spieler den Fehler sehen kann.
     */
    override fun meldeFehler(message: String) {
        fehlerLabel.text = message
        pane.isVisible = true
    }
}