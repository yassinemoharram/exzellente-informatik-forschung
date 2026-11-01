package gui

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import service.Refreshable
import tools.aqua.bgw.components.container.Area
import tools.aqua.bgw.components.container.CardStack
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * Gibt den Namen eines Forschungsbereichs zurück
 * Dieser Name wird im Fenster angezeigt
 */
private fun displayName(area: ResearchArea): String = when (area) {
    ResearchArea.AI -> "AI"
    ResearchArea.IT_SECURITY -> "IT Security"
    ResearchArea.SE -> "SE"
    ResearchArea.THEORETICAL -> "Theoretical"
}

/**
 * Die Spielszene
 * Hier werden die Karten und Bereiche von Spieler 1 angezeigt
 */
class HelloScene : BoardGameScene(), Refreshable {

    /**
     * Werte, die an mehreren Stellen in dieser Szene benutzt werden.
     */
    private companion object {
        const val SCENE_WIDTH = 1920

        //Größe der Karten
        const val CARD_WIDTH = 100
        const val CARD_HEIGHT = 140

        //Höhe der Handkarten
        const val HAND_POS_Y = 910.0

        //Größe und Position der Überschrift
        const val LABEL_WIDTH = 600
        const val LABEL_HEIGHT = 60
        const val LABEL_POS_X = 660
        const val LABEL_POS_Y = 320
        const val LABEL_FONT_SIZE = 40

        //Größe und Abstand der Forschungsstapel
        const val STACK_WIDTH = 130
        const val STACK_HEIGHT = 200
        const val STACK_GAP = 5

        //Abstand und Höhe der Literaturkarten
        const val LITERATURE_CARD_GAP = 15
        const val LITERATURE_CARD_Y = 400
        const val MAX_LITERATURE_CARDS = 6

        //Heller, durchsichtiger Hintergrund für leere Stapel
        val SLOT_VISUAL = ColorVisual(255, 255, 255, 50)

        //Die Handkarte, die gerade ausgewählt ist
        private var selectedHandCard: CardView? = null
    }

    //Überschrift über den Karten in der Mitte
    private val centralLiteratureLabel = Label(
        width = LABEL_WIDTH,
        height = LABEL_HEIGHT,
        posX = LABEL_POS_X,
        posY = LABEL_POS_Y,
        text = "Central Literature",
        font = Font(size = LABEL_FONT_SIZE)
    )

    //Testdaten für die Karten in der Mitte
    private val testFacultyGame = FacultyGame()
    private val literatureCards = testFacultyGame.centralLiterature

    //Hier werden die sichtbaren Kartenansichten gespeichert
    private val literatureCardview = mutableListOf<CardView>()

    /**
     * Fügt sechs Testkarten zur Literatur in der Mitte hinzu.
     * Die alten Karten werden zuerst entfernt, damit keine doppelten entstehen.
     */
    private fun createTestLiteratureCards() {
        literatureCards.clear()

        literatureCards.add(ResearchCard(ResearchArea.SE, ResearchTopic.ACE))
        literatureCards.add(ResearchCard(ResearchArea.AI, ResearchTopic.JACK))
        literatureCards.add(ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.ACE))
        literatureCards.add(ResearchCard(ResearchArea.THEORETICAL, ResearchTopic.THREE))
        literatureCards.add(ResearchCard(ResearchArea.THEORETICAL, ResearchTopic.SIX))
        literatureCards.add(ResearchCard(ResearchArea.SE, ResearchTopic.NINE))
    }

    /**
     * Zeichnet die Karten in der Mitte neu.
     * Alte Kartenansichten werden entfernt und durch die aktuellen ersetzt.
     */
    override fun refreshLiteratureCards() {
        //Es dürfen höchstens sechs Karten in der Mitte liegen
        require(literatureCards.size <= MAX_LITERATURE_CARDS) {
            "Die zentrale Literatur darf höchstens sechs Karten enthalten"
        }

        //Alte Karten von der Szene entfernen
        removeComponents(literatureCardview)
        literatureCardview.clear()

        //Breite der ganzen Kartenreihe berechnen
        val totalWidth =
            literatureCards.size * CARD_WIDTH +
                    (literatureCards.size - 1).coerceAtLeast(0) * LITERATURE_CARD_GAP

        //Startpunkt so berechnen, dass die Reihe mittig steht
        var startX = (SCENE_WIDTH - totalWidth) / 2

        for (card in literatureCards) {
            //Ansicht für die Karte erstellen
            val cardView = CardView(
                posX = startX,
                posY = LITERATURE_CARD_Y,
                width = CARD_WIDTH,
                height = CARD_HEIGHT,
                front = cardImageLoader.frontImageFor(card.suit, card.value)
            ).apply {
                //Die Karte kann mit der Maus bewegt werden
                isDraggable = true
            }

            //Karte merken und auf der Szene anzeigen
            literatureCardview.add(cardView)
            addComponents(cardView)

            // nächste Karte rechts daneben platzieren
            startX += CARD_WIDTH + LITERATURE_CARD_GAP
        }
    }

    //Der äußere Bereich ist gelb, wenn Spieler 1 am Zug ist
    private val player1ActiveBackground = Pane<CardView>(
        posX = 440,
        posY = 650,
        width = 1040,
        height = 410,
        visual = ColorVisual(255, 225, 50)
    )

    //Grüner Bereich innerhalb des gelben Randes
    private val player1Background = Pane<CardView>(
        posX = 446,
        posY = 656,
        width = 1028,
        height = 398,
        visual = ColorVisual(145, 210, 125)
    )

    /**
     * Ändert die Anzeige von Spieler 1.
     * Wenn Spieler 1 am Zug ist, wird der Rand gelb und der Name zeigt „aktiv“.
     */
    fun setPlayer1Active(isActive: Boolean) {
        //Gelb anzeigen, wenn Spieler 1 am Zug ist
        player1ActiveBackground.visual = if (isActive) {
            ColorVisual(255, 225, 50)
        } else {
            //Gleiche Farbe wie der Hintergrund, damit der gelbe Rand verschwindet
            ColorVisual(108, 168, 59)
        }

        //Der innere Bereich bleibt grün
        player1Background.visual = ColorVisual(145, 210, 125)

        //Text an den Zug von Spieler 1 anpassen
        player1Label.text = if (isActive) "Spieler 1 (aktiv)" else "Spieler 1"
    }

    /**
     * It's job it's to take the name that will be given in the menu scene and actually use them
     */
    //Test-Spieler mit Beispielkarten
    private val testFaculty = Faculty("player1")
    private val handCards = testFaculty.handCards

    //Lädt die Bilder für die Karten
    private val cardImageLoader = CardImageLoader()

    // Hier werden die Ansichten der Handkarten gespeichert
    private val handCardViews = mutableListOf<CardView>()

    /**
     * Fügt vier Beispielkarten zur Hand hinzu.
     */
    private fun createTestHandCards() {
        handCards.clear()

        handCards.add(ResearchCard(ResearchArea.SE, ResearchTopic.SEVEN))
        handCards.add(ResearchCard(ResearchArea.AI, ResearchTopic.ACE))
        handCards.add(ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.FOUR))
        handCards.add(ResearchCard(ResearchArea.THEORETICAL, ResearchTopic.TWO))
    }

    // Ein zusätzlicher Kartenbereich. Er wird hier nur zur Szene hinzugefügt.
    val area =Area<CardView>(
        posX = 200,
        posY = 100,
        width = 400,
        height = 200
    )

    /**
     * Zeichnet die Handkarten neu.
     * Beim Anklicken einer Karte wird sie etwas nach oben geschoben.
     */
    override fun refreshHandCardViews() {
        //Alte Kartenansichten entfernen
        removeComponents(handCardViews)
        handCardViews.clear()

        // Startpunkt berechnen, damit die Karten mittig stehen
        var cardPositionX =
            (SCENE_WIDTH - handCards.size * CARD_WIDTH) / 2

        for (card in handCards) {
            //Ansicht für die Karte erstellen
            val cardView = CardView(
                posX = cardPositionX,
                posY = HAND_POS_Y,
                width = CARD_WIDTH,
                height = CARD_HEIGHT,
                front = cardImageLoader.frontImageFor(card.suit, card.value)
            ).apply {
                //Die Karte kann mit der Maus bewegt werden
                isDraggable = true
            }

            //Karte merken und auf der Szene anzeigen
            handCardViews.add(cardView)
            addComponents(cardView)

            //Karte beim Anklicken auswählen oder abwählen
            cardView.onMouseClicked = {
                if (selectedHandCard == cardView) {
                    //Ausgewählte Karte wieder nach unten setzen
                    cardView.posY = HAND_POS_Y
                    selectedHandCard = null
                } else {
                    //Zuerst eine andere ausgewählte Karte zurücksetzen
                    selectedHandCard?.posY = HAND_POS_Y

                    // Diese Karte auswählen und etwas anheben
                    selectedHandCard = cardView
                    cardView.posY = HAND_POS_Y - 30
                }
            }

            //Die nächste Karte rechts daneben platzieren
            cardPositionX += CARD_WIDTH
        }
    }

    //XPosition des ersten Forschungsstapels
    private val stacksStartX = 470

    //Ein leerer Stapel für jeden Forschungsbereich
    val researchAreas: Map<ResearchArea, CardStack<CardView>> =
        ResearchArea.entries.withIndex().associate { (index, entry) ->
            entry to CardStack<CardView>(
                posX = stacksStartX + index * (STACK_WIDTH + STACK_GAP),
                posY = 700,
                width = STACK_WIDTH,
                height = STACK_HEIGHT,
                visual = SLOT_VISUAL
            )
        }

    //Stapel für die veröffentlichten Karten
    val publishArea = CardStack<CardView>(
        posX = 1078,
        posY = 700,
        width = 370,
        height = STACK_HEIGHT,
        visual = SLOT_VISUAL
    )

    //Überschrift über dem Veröffentlichungsstapel
    val publishLabel = Label(
        posX = 1090,
        posY = 700,
        width = 300,
        height = 30,
        text = "Publish Area"
    )

    /**
     * Table for the player names the state of the player and the new lables im gonna add
     */
    private var playerNames: List<String> = listOf("Player 1")
    private var player1IsActive = false
    private val additionalPlayerLabels = mutableListOf<Label>()

    //Name von Spieler 1 oben im Spielerbereich
    private val player1Label = Label(
        posX = 320,
        posY = 660,
        width = 500,
        height = 40,
        text = "Spieler 1",
        font = Font(size = 30)
    )
    fun setPlayerNames(names : List<String>) {
        if (names.size !in 2..4) return

        playerNames = names

        // Remove labels left from an earlier call.
        removeComponents(additionalPlayerLabels)
        additionalPlayerLabels.clear()

        // Update the existing label for Player 1.
        val firstName = names[0]
        player1Label.text =
            if (player1IsActive) "$firstName (active)" else firstName

        // Place the other players around the board.
        val positions = when (names.size) {
            2 -> listOf(660 to 30)
            3 -> listOf(120 to 150, 660 to 30)
            else -> listOf(120 to 150, 660 to 30, 1300 to 150)
        }

        for (index in 1 until names.size) {
            val (x, y) = positions[index - 1]

            val label = Label(
                text = names[index],
                width = 300,
                height = 40,
                posX = x,
                posY = y,
                font = Font(size = 30)
            )

            additionalPlayerLabels.add(label)
            addComponents(label)
        }
    }
    //Überschriften über den Forschungsstapeln
    val researchLabels: Map<ResearchArea, Label> =
        ResearchArea.entries.withIndex().associate { (index, entry) ->
            entry to Label(
                posX = stacksStartX + index * (STACK_WIDTH + STACK_GAP),
                posY = 700,
                width = STACK_WIDTH,
                height = 30,
                text = displayName(entry)
            )
        }

    /**
     * Startet die Szene:
     * setzt den Hintergrund, fügt die Bereiche hinzu und zeigt die Testkarten.
     */
    init {
        //Hintergrundfarbe der ganzen Szene
        background = ColorVisual(108, 168, 59)

        //Überschrift für die Karten in der Mitte anzeigen
        addComponents(centralLiteratureLabel)

        //Spieler 1 ist am Anfang nicht aktiv.
        //Ändere false zu true, wenn Spieler 1 am Anfang am Zug ist.
        setPlayer1Active(true)

        //Erst äußeren, dann inneren Bereich hinzufügen, damit der gelbe Rand sichtbar bleibt
        addComponents(player1ActiveBackground)
        addComponents(player1Background)

        //Name nach den Hintergründen hinzufügen, damit er nicht verdeckt wird
        addComponents(player1Label)

        //Forschungsstapel und ihre Namen anzeigen
        researchAreas.values.forEach { addComponents(it) }
        researchLabels.values.forEach { addComponents(it) }

        //Veröffentlichungsstapel und Überschrift anzeigen
        addComponents(publishArea)
        addComponents(publishLabel)

        //Testkarten für die Mitte erstellen und anzeigen
        createTestLiteratureCards()
        refreshLiteratureCards()

        //Zusätzlichen Kartenbereich hinzufügen
        addComponents(area)

        //Handkarten erstellen und anzeigen
        createTestHandCards()
        refreshHandCardViews()
    }
}