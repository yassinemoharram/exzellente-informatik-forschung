package gui

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import service.Refreshable
import tools.aqua.bgw.components.container.CardStack
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * Gibt den Namen eines Forschungsbereichs zurück,
 * so wie er auf dem Bildschirm angezeigt werden soll.
 */
private fun displayName(area: ResearchArea): String = when (area) {
    ResearchArea.AI -> "AI"
    ResearchArea.IT_SECURITY -> "IT Security"
    ResearchArea.SE -> "SE"
    ResearchArea.THEORETICAL -> "Theoretical"
}

/**
 * Stellt die Spielszene dar.
 * Zeigt die zentrale Literatur, die Handkarten
 * und die verschiedenen Forschungsstapel an.
 */
class HelloScene : BoardGameScene(), Refreshable {

    private companion object {
        const val SCENE_WIDTH = 1920

        //Größe der Karten
        const val CARD_WIDTH = 120
        const val CARD_HEIGHT = 200

        //Position der Handkarten
        const val HAND_POS_Y = 880.0

        //Position und Größe der Überschrift
        const val LABEL_WIDTH = 600
        const val LABEL_HEIGHT = 60
        const val LABEL_POS_X = 660
        const val LABEL_POS_Y = 320
        const val LABEL_FONT_SIZE = 40

        //Größe und Abstand der Forschungsstapel
        const val STACK_WIDTH = 130
        const val STACK_HEIGHT = 200
        const val STACK_GAP = 5

        //Vertikale Positionen der beiden Stapelreihen
        const val RESEARCH_STACK_POS_Y = 620
        const val PUBLISH_STACK_POS_Y = 830

        //Abstand und Position der Literaturkarten
        const val LITERATURE_CARD_GAP = 15
        const val LITERATURE_CARD_Y = 400
        const val MAX_LITERATURE_CARDS = 6

        //Leicht durchsichtiger Hintergrund für leere Stapel
        val SLOT_VISUAL = ColorVisual(255, 255, 255, 50)
        //Die ausgewählte Handkarte
        private var selectedHandCard: CardView? = null
    }

    //Überschrift der zentralen Literatur
    private val centralLiteratureLabel = Label(
        width = LABEL_WIDTH,
        height = LABEL_HEIGHT,
        posX = LABEL_POS_X,
        posY = LABEL_POS_Y,
        text = "Central Literature",
        font = Font(size = LABEL_FONT_SIZE)
    )

    //Vorläufige Testdaten für die zentrale Literatur
    private val testFacultyGame = FacultyGame()
    private val literatureCards = testFacultyGame.centralLiterature

    //Speichert die angezeigten Ansichten der Literaturkarten
    private val literatureCardview = mutableListOf<CardView>()

    /**
     * Erstellt sechs Beispielkarten für die zentrale Literatur.
     * Diese Testdaten werden später durch echte Spieldaten ersetzt.
     */
    private fun createTestLiteratureCards() {
        //Verhindert, dass die Testkarten mehrfach hinzugefügt werden
        literatureCards.clear()

        literatureCards.add(ResearchCard(ResearchArea.SE, ResearchTopic.ACE))
        literatureCards.add(ResearchCard(ResearchArea.AI, ResearchTopic.JACK))
        literatureCards.add(ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.ACE))
        literatureCards.add(ResearchCard(ResearchArea.THEORETICAL, ResearchTopic.THREE))
        literatureCards.add(ResearchCard(ResearchArea.THEORETICAL, ResearchTopic.SIX))
        literatureCards.add(ResearchCard(ResearchArea.SE, ResearchTopic.NINE))
    }

    /**
     * Aktualisiert die angezeigten Karten der zentralen Literatur
     */
    fun refreshLiteratureCards() {
        //Es dürfen höchstens sechs Karten angezeigt werden.
        require(literatureCards.size <= MAX_LITERATURE_CARDS) {
            "Die zentrale Literatur darf höchstens sechs Karten enthalten"
        }

        // Alte Ansichten entfernen, damit keine Karten doppelt erscheinen
        removeComponents(literatureCardview)
        literatureCardview.clear()

        //Gesamtbreite der Karten inklusive ihrer Abstände berechnen
        val totalWidth =
            literatureCards.size * CARD_WIDTH +
                    (literatureCards.size - 1).coerceAtLeast(0) * LITERATURE_CARD_GAP

        //Die Kartenreihe horizontal in der Mitte platzieren
        var startX = (SCENE_WIDTH - totalWidth) / 2

        for (card in literatureCards) {
            val cardView = CardView(
                posX = startX,
                posY = LITERATURE_CARD_Y,
                width = CARD_WIDTH,
                height = CARD_HEIGHT,
                front = cardImageLoader.frontImageFor(card.suit, card.value)
            ).apply {
                //Ermöglicht vorläufig das Bewegen der Karten mit der Maus
                isDraggable = true
            }

            literatureCardview.add(cardView)
            addComponents(cardView)

            //Die nächste Karte folgt nach der aktuellen Karte und dem Abstand
            startX += CARD_WIDTH + LITERATURE_CARD_GAP
        }
    }

    /**
     * To do: Später durch echte Daten aus dem RootService ersetzen.
     */
    private val testFaculty = Faculty("player1")
    private val handCards = testFaculty.handCards

    // Lädt die Bilder für die Karten
    private val cardImageLoader = CardImageLoader()

    // Speichert die Ansichten der Handkarten
    private val handCardViews = mutableListOf<CardView>()

    /**
     * Erstellt Beispielkarten für die Hand des Spielers
     */
    private fun createTestHandCards() {
        // Verhindert doppelte Testkarten bei erneutem Aufruf
        handCards.clear()

        handCards.add(ResearchCard(ResearchArea.SE, ResearchTopic.SEVEN))
        handCards.add(ResearchCard(ResearchArea.AI, ResearchTopic.ACE))
        handCards.add(ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.FOUR))
        handCards.add(ResearchCard(ResearchArea.THEORETICAL, ResearchTopic.TWO))
    }

    /**
     * Aktualisiert die angezeigten Handkarten.
     * Die Karten werden horizontal mittig angeordnet.
     */
    fun refreshHandCardViews() {
        // Alte Kartenansichten entfernen.
        removeComponents(handCardViews)
        handCardViews.clear()

        // Die gesamte Kartenreihe berechnen und mittig platzieren.
        var cardPositionX =
            (SCENE_WIDTH - handCards.size * CARD_WIDTH) / 2

        for (card in handCards) {
            val cardView = CardView(
                posX = cardPositionX,
                posY = HAND_POS_Y,
                width = CARD_WIDTH,
                height = CARD_HEIGHT,
                front = cardImageLoader.frontImageFor(card.suit, card.value)
            ).apply {
                isDraggable = true
            }

            handCardViews.add(cardView)
            addComponents(cardView)
            cardView.onMouseClicked = {
                // Wenn die Karte bereits ausgewählt ist, Auswahl aufheben
                if (selectedHandCard == cardView) {
                    cardView.posY = HAND_POS_Y
                    selectedHandCard = null
                } else {
                    // Vorherige Auswahl zurücksetzen
                    selectedHandCard?.posY = HAND_POS_Y

                    // Neue Karte auswählen
                    selectedHandCard = cardView
                    cardView.posY = HAND_POS_Y - 30
                }
            }
            // Die nächste Handkarte direkt neben der aktuellen platzieren.
            cardPositionX += CARD_WIDTH
        }
    }

    // Gesamtbreite aller vier Forschungsstapel berechnen.
    private val stacksTotalWidth =
        ResearchArea.entries.size * STACK_WIDTH +
                (ResearchArea.entries.size - 1) * STACK_GAP

    // Startposition, damit die Stapelreihe mittig steht.
    private val stacksStartX = (SCENE_WIDTH - stacksTotalWidth) / 2

    // Leere Stapel für die Forschungskarten.
    val researchAreas: Map<ResearchArea, CardStack<CardView>> =
        ResearchArea.entries.withIndex().associate { (index, entry) ->
            entry to CardStack<CardView>(
                posX = stacksStartX + index * (STACK_WIDTH + STACK_GAP),
                posY = RESEARCH_STACK_POS_Y,
                width = STACK_WIDTH,
                height = STACK_HEIGHT,
                visual = SLOT_VISUAL
            )
        }

    // Leere Stapel für veröffentlichte Karten.
    val publishArea = CardStack<CardView>(
                posX = stacksStartX-(STACK_WIDTH + STACK_GAP) ,
                posY = PUBLISH_STACK_POS_Y,
                width = STACK_WIDTH,
                height = STACK_HEIGHT,
                visual = SLOT_VISUAL
            )
    val publishLabel= Label(
        posX = stacksStartX -(STACK_WIDTH + STACK_GAP) ,
        posY = PUBLISH_STACK_POS_Y ,
        width = STACK_WIDTH,
        height = 30,
        text = "Publish Area"

    )


    // Beschriftungen für die Forschungsstapel.
    val researchLabels: Map<ResearchArea, Label> =
        ResearchArea.entries.withIndex().associate { (index, entry) ->
            entry to Label(
                posX = stacksStartX + index * (STACK_WIDTH + STACK_GAP),
                posY = RESEARCH_STACK_POS_Y,
                width = STACK_WIDTH,
                height = 30,
                text = displayName(entry)
            )
        }

    init {
        // Hintergrundfarbe der Spielszene setzen.
        background = ColorVisual(108, 168, 59)

        // Überschrift der zentralen Literatur anzeigen.
        addComponents(centralLiteratureLabel)

        // Forschungsstapel und ihre Beschriftungen anzeigen.
        researchAreas.values.forEach { addComponents(it) }
        researchLabels.values.forEach { addComponents(it) }

        // Veröffentlichte Stapel und ihre Beschriftungen anzeigen.
        addComponents(publishArea)
        addComponents(publishLabel)

        // Testdaten erstellen und ihre Karten anzeigen.
        createTestLiteratureCards()
        refreshLiteratureCards()

        createTestHandCards()
        refreshHandCardViews()
    }
}