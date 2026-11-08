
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
 * Displays the action menu for the current player.
 *
 * Provides buttons for performing game actions and displays
 * feedback messages when an action succeeds or fails.
 *
 * @param rootService provides access to the game services
 * @param getSelectedCard returns the currently selected hand card
 * @param zeigeStrategieKarten displays the cards for the strategy adjustment action
 * @param getSelectedLiteratureIndex returns the selected central literature index
 */
class ActionPanel(
    private val rootService: RootService,
    private val getSelectedCard: () -> ResearchCard?,
    private val zeigeStrategieKarten: (List<ResearchCard>) -> Unit,
    private val getSelectedLiteratureIndex: () -> Int?
) : Refreshable {

    // Panel für das Aktionsmenü
    val pane = Pane<UIComponent>(
        posX = 25,
        posY = 690,
        width = 390,
        height = 330,
        visual = ColorVisual(255, 255, 255, 50)
    )

    // 1) Neue Ideen gewinnen (1 AP)
    private val neueIdeenButton = Button(
        posX = 10,
        posY = 10,
        width = 175,
        height = 65,
        text = "Neue Ideen gewinnen (1 AP)",
        font = Font(14),
        isWrapText = true
    ).apply {
        onMouseClicked = {
            neueIdeenGewinnen()
        }
    }

    // 2) Konkurrenz ausbremsen (2 AP)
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

    // 3) Strategie anpassen (1 AP)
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

    // 4) Forschung vorantreiben (1 AP)
    private val button4 = Button(
        posX = 195,
        posY = 90,
        width = 175,
        height = 65,
        text = "Forschung vorantreiben (1 AP)",
        font = Font(14),
        isWrapText = true
    ).apply {
        onMouseClicked = {
            forschungVorantreiben()
        }
    }

    /** Der fünfte Button startet die Auswahl des zu publizierenden Forschungsbereichs. */
    private val publizierenButton = Button(
        posX = 10,
        posY = 170,
        width = 175,
        height = 65,
        text = "publizieren (2 AP)",
        font = Font(14)
    ).apply {
        onMouseClicked = {
            startePublizieren()
        }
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

    // Anzeige von Hinweisen und Fehlermeldungen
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
     * Benachrichtigt HelloScene, wenn der Spieler
     * die Aktion "Konkurrenz ausbremsen" auswählt.
     */
    var onKonkurrenzAusbremsenRequested: (() -> Unit)? = null

    /** Benachrichtigt die Szene, damit sie die Bereichsauswahl des aktiven Spielers einblendet. */
    var onKartenPublizierenRequested: (() -> Unit)? = null


    init {
        // Sechs Buttons und Fehleranzeige zum Panel hinzufügen
        pane.addAll(
            neueIdeenButton,
            konkurrenzButton,
            button3,
            button4,
            publizierenButton,
            button6,
            fehlerLabel
        )

        // Panel ist am Anfang ausgeblendet
        pane.isVisible = false

        // Für Fehlermeldungen vom Service registrieren
        rootService.addRefreshable(this)
    }

    /**
     * Führt die Aktion "Neue Ideen gewinnen" aus.
     */
    fun neueIdeenGewinnen() {
        fehlerLabel.text = ""

        rootService.playerActionService.neueIdeenGewinnen()
    }

    /**
     * Startet die Aktion "Konkurrenz ausbremsen".
     * Der Spieler muss einen Gegner und
     * einen Forschungsbereich auswählen.
     */
    private fun konkurrenzAusbremsen() {
        fehlerLabel.text = ""

        onKonkurrenzAusbremsenRequested?.invoke()
    }

    /** Entfernt eine alte Meldung und startet die Bereichsauswahl in der Szene. */
    private fun startePublizieren() {
        fehlerLabel.text = ""
        onKartenPublizierenRequested?.invoke()
    }



    /**
     * Startet "Strategie anpassen" mit einer ausgewählten Handkarte.
     */
    fun strategieAnpassen(): List<ResearchCard>? {
        fehlerLabel.text = ""

        // Ausgewählte Handkarte aus HelloScene holen
        val handkarte = getSelectedCard()

        if (handkarte == null) {
            fehlerLabel.text =
                "Bitte wähle eine Handkarte aus und drücke dann auf Strategie anpassen."
            return null
        }

        // Handkarte abwerfen und zwei neue Karten ziehen
        val karten =
            rootService.playerActionService.starteStrategieAnpassen(handkarte)

        if (karten != null) {
            zeigeStrategieKarten(karten)

            fehlerLabel.text =
                "Wähle jetzt eine der beiden Karten zum ABWERFEN aus."
        }

        return karten
    }

    /**
     * Führt die Aktion "Forschung vorantreiben"
     * mit einer ausgewählten Handkarte aus.
     */
    fun forschungVorantreiben() {
        fehlerLabel.text = ""

        // Ausgewählte Handkarte aus HelloScene holen
        val handkarte = getSelectedCard()

        if (handkarte == null) {
            fehlerLabel.text = "Bitte wähle zuerst eine Handkarte aus."
            return
        }

        // Spiellogik aus US-5 aufrufen
        try {
            rootService.playerActionService.advanceResearch(handkarte)

            fehlerLabel.text =
                "Forschung erfolgreich vorangetrieben."

        } catch (e: IllegalArgumentException) {
            fehlerLabel.text =
                e.message ?: "Aktion nicht erlaubt."

        } catch (e: IllegalStateException) {
            fehlerLabel.text =
                e.message ?: "Kein Spiel gestartet."
        }
    }

    /**
     * Führt die Aktion "Literatur nutzen" mit der ausgewählten
     * Karte aus der zentralen Literatur aus.
     */
    fun literaturNutzen() {
        fehlerLabel.text = ""

        // Ausgewählte Karte aus der zentralen Literatur holen
        val index = getSelectedLiteratureIndex()

        if (index == null) {
            fehlerLabel.text =
                "Bitte wähle zuerst eine Karte aus der zentralen Literatur aus."
            return
        }

        // Während Strategie anpassen ist keine andere Aktion erlaubt
        if (rootService.playerActionService.istStrategieAnpassenAktiv()) {
            fehlerLabel.text =
                "Bitte zuerst Strategie anpassen beenden."
            return
        }

        // Spiellogik aus US-13 aufrufen
        try {
            rootService.playerActionService.useLiterature(index)

            fehlerLabel.text =
                "Literatur erfolgreich genutzt."

        } catch (e: IllegalArgumentException) {
            fehlerLabel.text =
                e.message ?: "Aktion nicht erlaubt."

        } catch (e: IllegalStateException) {
            fehlerLabel.text =
                e.message ?: "Kein Spiel gestartet."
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
