package gui

import entity.FacultyGame
import entity.Faculty
import entity.ResearchArea
import entity.ResearchCard
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.container.Area
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.ComponentView
import tools.aqua.bgw.animation.DelayAnimation

/**
 * The game scene: central literature, the player areas and the hand cards.
 *
 * HOW THE TABLE WORKS (hotseat)
 * -----------------------------
 * - All players use the same screen and take turns.
 * - The ACTIVE player's area is always at the bottom, big, with his hand cards below it.
 * - The other players only show their hand face-down inside their own area.
 * - When the turn changes ([setActivePlayer]) all areas jump to new seats.
 */
@Suppress("TooManyFunctions") // Scene callbacks and UI actions belong to this single game scene.
class HelloScene(
    private val rootService: RootService
) : BoardGameScene(), Refreshable {




    /** Data */
    /** Use the real central literature cards from the current game instead of test data.*/
    private val literatureCards: List<ResearchCard>
        get() = rootService.currentGame?.centralLiterature ?: emptyList()


    /**The players, in the order of the names from the menu. */
    private val faculties = mutableListOf<Faculty>()


    /** Things that are drawn on the screen */
    private val cardImageLoader =CardImageLoader()
    /** Displays the draw and discard stacks. */
    private val stackView = StackView(rootService, cardImageLoader)
    /** Currently displayed discard card on the game board. */
    private var displayedDiscardCard: CardView? = null

    private val centralLiteratureLabel =Label(
        width =LABEL_WIDTH,
        height =LABEL_HEIGHT,
        posX =LABEL_POS_X,
        posY =LABEL_POS_Y,
        text ="Central Literature",
        alignment = Alignment.CENTER,
        font = Font(size =LABEL_FONT_SIZE,Color(0xE6C779))
    )

    private val literatureCardview =mutableListOf<CardView>()
    /**
     * Index der ausgewählten Karte aus der zentralen Literatur.
     * null bedeutet, dass keine Karte ausgewählt ist.
     */
    private var selectedLiteratureIndex: Int? = null

    /** The card pictures of the ACTIVE player's hand. */
    private val handCardViews = mutableListOf<CardView>()

    //um die Handkarten beim Spielerwechsel zu verstecken
    private var handkartenSichtbar = true

    //verhindert, dass mehrere Spielerwechsel gleichzeitig starten
    private var spielerwechselLaeuft = false

    //Die 2 gezogenen Karten für Strategie anpassen
    private val strategieKartenViews = mutableListOf<CardView>()

    /** The currently selected (lifted) hand card. null = none. */
    private var selectedHandCard: CardView? = null

    /** The selected hand card as entity, or null. For the later "play a card" stories. */
    val selectedCard: ResearchCard?
        get() {
            val view =selectedHandCard ?: return null
            val index =handCardViews.indexOf(view)
            return faculties.getOrNull(activeIndex)?.handCards?.getOrNull(index)
        }

    /** One PlayerAreaView per player, in the order of the names from the menu. */
    private val playerAreaViews = mutableListOf<PlayerAreaView>()

    /** Seat of each player when HE is active; the other seats follow clockwise. */
    private var seatOrder = listOf<PlayerAreaPosition>()

    /** Index of the active player (0 = first name from the menu). */
    private var activeIndex = 0

    /** An extra card area (from the class diagram) invisible and not used yet. */
    val area = Area<CardView>(
        posX = 200,
        posY = 100,
        width = 400,
        height = 200
    )

    /** Für die Menü mit den 6 Aktionen */
    private val actionPanel = ActionPanel(
        rootService,
        { selectedCard },
        { karten -> zeigeStrategieKarten(karten) },
        { selectedLiteratureIndex }
    )

    // True while the player is selecting a target for Konkurrenz ausbremsen.
    private var konkurrenzSelectionActive = false
    /** Gibt an, ob der aktive Spieler gerade einen Bereich zum Publizieren auswählt. */
    private var publicationSelectionActive = false


    /** Knopf links neben dem aktuellen Spieler (für die Menü mit den 6 Aktionen ) */
    private val aktionenButton = Button(
        posX = 25,
        posY = 620,
        width = 175,
        height = 60,
        text = "Aktionen",
        font = Font(20)
    ).apply {
        onMouseClicked = {
            val oeffnen = !actionPanel.pane.isVisible

            // Spielprotokoll schließen, wenn das Aktionsmenü geöffnet wird
            protokollPanel.isVisible = false

            // Aktionsmenü anzeigen oder schließen
            actionPanel.pane.isVisible = oeffnen

            if (oeffnen) {
                actionPanel.pane.toFront()
            }
        }
    }

    /** Called with the finished game when the last turn is over. Set by SopraApplication. */
    var onGameEnded: ((FacultyGame) -> Unit)? = null

    // NEU: Protokollfeld
    private val protokollPanel = Pane<ComponentView>(
        posX = 25,
        posY = 690,
        width = 390,
        height = 330
    ).apply {
        visual = ColorVisual(235, 245, 225)
        isVisible = false
    }

    private val protokollTitel = Label(
        posX = 0,
        posY = 10,
        width = 390,
        height = 40,
        text = "Spielprotokoll",
        font = Font(20),
        alignment = Alignment.CENTER
    )

    private val protokollEintraege = mutableListOf<Label>()

    private val protokollText = Label(
        posX = 15,
        posY = 55,
        width = 430,
        height = 250,
        text = "Noch keine Aktionen vorhanden.",
        font = Font(15),
        alignment = Alignment.TOP_LEFT
    )

    private val protokollButton = Button(
        posX = 210,
        posY = 620,
        width = 175,
        height = 60,
        text = "Protokoll",
        font = Font(20)
    ).apply {
        onMouseClicked = {
            val oeffnen = !protokollPanel.isVisible

            if (oeffnen) {
                actionPanel.pane.isVisible = false
                aktualisiereProtokoll()
                protokollPanel.toFront()
            }

            protokollPanel.isVisible = oeffnen
        }
    }

    /** Instructs the player to select an opponent's research stack. */
    private val konkurrenzInstructionLabel = Label(
        posX = 650,
        posY = 350,
        width = 620,
        height = 50,
        text = "Wähle einen Forschungsstapel eines Gegners aus.",
        font = Font(size = 22, color = Color.WHITE),
        alignment = Alignment.CENTER
    ).apply {
        isVisible = false
    }

    // Displays the remaining action points of the current player
    private val actionPointsLabel = Label(
        posX = 1620,
        posY = 830,
        width = 280,
        height = 55,
        text = "Aktionspunkte: 2/2",
        font = Font(size = 24, color = Color.WHITE),
        alignment = Alignment.CENTER
    )

    /** Label above the draw deck. */
    private val drawDeckLabel = Label(
        posX = 1680,
        posY = 570,
        width = 160,
        height = 35,
        text = "Draw Deck",
        font = Font(size = 22, color = Color.WHITE),
        alignment = Alignment.CENTER
    )

    /** Label above the discard deck. */
    private val discardDeckLabel = Label(
        posX = 1470,
        posY = 570,
        width = 180,
        height = 35,
        text = "Ablagestapel",
        font = Font(size = 22, color = Color.WHITE),
        alignment = Alignment.CENTER
    )

    /** Confirmation dialog for Konkurrenz ausbremsen. */
    private val konkurrenzDialog = Pane<ComponentView>(
        posX = 720,
        posY = 220,
        width = 480,
        height = 170
    ).apply {
        visual = ColorVisual(r = 235, g = 245, b = 225)
        isVisible = false
    }

    private val konkurrenzMessage = Label(
        posX = 20,
        posY = 15,
        width = 440,
        height = 75,
        text = "",
        alignment = Alignment.CENTER,
        font = Font(size = 18)
    )

    private val abbrechenButton = Button(
        posX = 30,
        posY = 105,
        width = 190,
        height = 45,
        text = "Abbrechen"
    )

    private val bestaetigenButton = Button(
        posX = 260,
        posY = 105,
        width = 190,
        height = 45,
        text = "Bestätigen"
    )

    //zeigt welcher Spieler als Nächstes dran ist
    private val bereitHinweis = Label(
        posX = 610,
        posY = 260,
        width = 700,
        height = 90,
        text = "",
        font = Font(size = 32, Color(0xFFFFFF)),
        alignment = Alignment.CENTER
    ).apply {
        isVisible = false
    }
    /**
     * HelloScene calls this when the game ends
     * SopraApplication sets it to show the final scores
     * It is null until SopraApplication connects it
     */
    //kleiner Hinweis zum Bereit-Button
    private val bereitErklaerung = Label(
        posX = 610,
        posY = 355,
        width = 700,
        height = 35,
        text = "Klicke auf Bereit, um deine Handkarten zu sehen.",
        font = Font(21, Color(0xFFFFFF)),
        alignment = Alignment.CENTER
    ).apply {
        isVisible = false
    }

    //Breit-knopf damit der neue Spieler bestätigt das er da ist
    private val bereitButton = Button(
        posX = 700,
        posY = 480,
        width = 520,
        height = 160,
        text = "Bereit",
        font = Font(size = 52)
    ).apply {
        isVisible = false
    }
    /** Start of the scene */

    init {

        background = ImageVisual("poker_table_background.jpg")

        addComponents(centralLiteratureLabel)

        /** Display the current player's action points*/
        addComponents(actionPointsLabel)

        /** The middle row with test cards */
        refreshLiteratureCards()

        addComponents(area)

        /** Display the deck labels */
        addComponents(drawDeckLabel, discardDeckLabel)

        /** Add the draw stack layers */
        stackView.views.forEach { addComponents(it) }

        /** Add the discard stack layers */
        stackView.discardViews.forEach { addComponents(it) }

        /** Update both stack thicknesses */
        stackView.refresh()

        /** Display the top discarded card */
        refreshDiscardStackView()


        /**Aktionsmenü und Knopf auf dem Spielfeld anzeigen*/
        addComponents(actionPanel.pane)
        addComponents(aktionenButton)

        /** Add the instruction label for selecting an opponent's research stack*/
        addComponents(konkurrenzInstructionLabel)



        /** Protokollfeld vorbereiten*/
        protokollPanel.addAll(
            protokollTitel,
            protokollText
        )

        /** Protokollfeld und Button auf dem Spielfeld anzeigen*/
        addComponents(protokollPanel)
        addComponents(protokollButton)

        /** Vorhandene Einträge anzeigen*/
        aktualisiereProtokoll()

        konkurrenzDialog.addAll(
            konkurrenzMessage,
            abbrechenButton,
            bestaetigenButton
        )

        addComponents(konkurrenzDialog)

        /**Bereit-Knopf zum Spielfeld hinzufügen*/
        addComponents(bereitHinweis, bereitErklaerung, bereitButton)

        /**Wenn der neue Spieler bereit ist*/
        bereitButton.onMouseClicked = {
            //Handkarten wieder anzeigen
            handkartenSichtbar = true
            refreshHandCardViews()

            //Bereit-Knopf ausblenden
            bereitHinweis.isVisible = false
            bereitErklaerung.isVisible = false
            bereitButton.isVisible = false

            //Aktionen wieder erlauben
            aktionenButton.isDisabled = false
        }

        actionPanel.onKonkurrenzAusbremsenRequested = {
            startKonkurrenzSelection()
        }
        actionPanel.onKartenPublizierenRequested = {
            startPublicationSelection()
        }

        rootService.addRefreshable(this)


    }

    /** Updates the visible discard card without briefly showing the previous card. */
    private fun refreshDiscardStackView() {
        stackView.refreshDiscardStack()
        val newCardView = stackView.discardCardView

        if (newCardView !== displayedDiscardCard) {
            displayedDiscardCard?.let { removeComponents(it) }
            newCardView?.let { addComponents(it) }
            displayedDiscardCard = newCardView
        }
    }




    /**
     * Updates the displayed action points of the current player.
     */
    private fun updateActionPoints() {
        val remainingAP = rootService.gameService.getRemainingActionPoints()
        actionPointsLabel.text = "Aktionspunkte: $remainingAP/2"
    }

    /**
     * Wechselt nach 5 Sekunden automatisch zum nächsten Spieler.
     */
    private fun starteAutomatischenSpielerwechsel() {

        //nicht 2 gleichzeitig starten
        if (spielerwechselLaeuft) return
        spielerwechselLaeuft = true

        //keine Aktionen mehr erlauben
        actionPanel.pane.isVisible = false
        aktionenButton.isDisabled = true
        bereitButton.isVisible = false

        //Karten bleiben noch 3 Sekunden sichtbar
        bereitHinweis.text = "0 AP - Nächster Spieler"
        bereitHinweis.isVisible = true
        bereitHinweis.toFront()

        //Während der Wartezeit keine Klicks erlauben
        lock()

        //Erste Pause (3 Sekunden)
        val erstePause = DelayAnimation(3000)

        erstePause.onFinished = {

            //Jetzt die Handkarten verstecken
            handkartenSichtbar = false
            refreshHandCardViews()

            bereitHinweis.text = "Nächster Spieler"
            bereitHinweis.toFront()

            //Zweite Pause(2 Sekunden)
            val zweitePause = DelayAnimation(2000)

            zweitePause.onFinished = {

                //Jetzt wirklich zum nächsten Spieler wechseln
                val spielBeendet = rootService.gameService.finishTurn()
                spielerwechselLaeuft = false
                unlock()

                if (spielBeendet) {
                    bereitHinweis.isVisible = false
                    bereitButton.isVisible = false
                    bereitErklaerung.isVisible = false
                    rootService.currentGame?.let { game ->
                        onGameEnded?.invoke(game)
                    }
                }


            }

            playAnimation(zweitePause)
        }

        playAnimation(erstePause)
    }






    /** Central literature (the row of cards in the middle) */


    /** Redraws the middle row: old pictures out, new pictures in. */
    /** Redraws the middle row: old pictures out, new pictures in. */
    override fun refreshLiteratureCards() {
        require(literatureCards.size <= MAX_LITERATURE_CARDS) {
            "The central literature may contain at most six cards"
        }

        removeComponents(literatureCardview)
        literatureCardview.clear()
        selectedLiteratureIndex = null

        val totalWidth =
            literatureCards.size * CARD_WIDTH +
                    (literatureCards.size - 1).coerceAtLeast(0) * LITERATURE_CARD_GAP

        var startX = (SCENE_WIDTH - totalWidth) / 2

        for ((index, card) in literatureCards.withIndex()) {
            val cardView = createLiteratureCardView(card, index, startX)

            literatureCardview.add(cardView)
            addComponents(cardView)

            startX += CARD_WIDTH + LITERATURE_CARD_GAP
        }
    }

    /**
     * Creates the picture of one literature card and connects its click.
     *
     * @param card the card to show
     * @param index position of the card in the central literature
     * @param x the x position of the picture
     */
    private fun createLiteratureCardView(card: ResearchCard, index: Int, x: Int): CardView {
        val cardView = CardView(
            posX = x,
            posY = LITERATURE_CARD_Y,
            width = CARD_WIDTH,
            height = CARD_HEIGHT,
            front = cardImageLoader.frontImageFor(card.suit, card.value)
        )

        cardView.isDraggable = true
        cardView.onMouseClicked = { toggleLiteratureSelection(index, cardView) }

        return cardView
    }

    /**
     * Selects a literature card (lifts it up) or puts it back if it was already selected.
     * Only one card can be selected at a time.
     */
    private fun toggleLiteratureSelection(index: Int, cardView: CardView) {
        if (selectedLiteratureIndex == index) {
            // Deselect
            selectedLiteratureIndex = null
            cardView.posY = LITERATURE_CARD_Y.toDouble()
        } else {
            // Put the previous card back, then lift the new one
            literatureCardview.forEach { it.posY = LITERATURE_CARD_Y.toDouble() }
            selectedLiteratureIndex = index
            cardView.posY = LITERATURE_CARD_Y.toDouble() - SELECT_LIFT
        }
    }

    // ------------------------------------------------------------------
    /** Hand cards (bottom of the screen) = hand of the ACTIVE player */
    // ------------------------------------------------------------------


    /**
     * Zeigt die 2 gezogenen Karten für "Strategie anpassen"
     */
    private fun zeigeStrategieKarten(karten: List<ResearchCard>) {
        //alte Kartenbilder entfernen
        removeComponents(strategieKartenViews)
        strategieKartenViews.clear()

        if (karten.size != 2) return

        //erste gezogene Karte anzeigen
        val karte1 = CardView(
            posX = 780,
            posY = 600,
            width = 150,
            height = 210,
            front = cardImageLoader.frontImageFor(
                karten[0].suit,
                karten[0].value
            )
        )

        //Zweite gezogene Karte anzeigen
        val karte2 = CardView(
            posX = 980,
            posY = 600,
            width = 150,
            height = 210,
            front = cardImageLoader.frontImageFor(
                karten[1].suit,
                karten[1].value
            )
        )


        //Erste Karte anklicken und abwerfen (Karte 2 wird behalten)
        karte1.onMouseClicked = {
            val erfolgreich =
                rootService.playerActionService.beendeStrategieAnpassen(karten[0])

            if (erfolgreich) {
                removeComponents(strategieKartenViews)
                strategieKartenViews.clear()
                actionPanel.zeigeHinweis(
                    "Strategie angepasst! Eine Karte abgeworfen, eine behalten. (-1 AP)"
                )
            }
        }

        //Zweite Karte anklicken und abwerfen (Karte 1 wird behalten)
        karte2.onMouseClicked = {
            val erfolgreich =
                rootService.playerActionService.beendeStrategieAnpassen(karten[1])

            if (erfolgreich) {
                removeComponents(strategieKartenViews)
                strategieKartenViews.clear()
            }
        }

        strategieKartenViews.add(karte1)
        strategieKartenViews.add(karte2)

        addComponents(karte1, karte2)

    }


    /** Redraws the hand of the active player. Clicking a card lifts it; clicking again puts it back. */
    override fun refreshHandCardViews() {
        /** Remove the old pictures. The old selection is gone with them. */
        removeComponents(handCardViews)
        handCardViews.clear()
        selectedHandCard=null

        //keine Handkarten anzeigen, solange der Spieler noch nciht auf bereit geclickt hat
        if (!handkartenSichtbar) {
            return
        }

        val handCards=faculties.getOrNull(activeIndex)?.handCards ?: emptyList()

        /** x of the first card, so that the hand is centered. */
        var cardPositionX=(SCENE_WIDTH - handCards.size * CARD_WIDTH) / 2

        for (card in handCards) {
            val cardView = CardView(
                posX =cardPositionX,
                posY =HAND_POS_Y,
                width =CARD_WIDTH,
                height =CARD_HEIGHT,
                front =cardImageLoader.frontImageFor(card.suit, card.value)
            )

            handCardViews.add(cardView)
            addComponents(cardView)

            cardView.onMouseClicked = {
                if (selectedHandCard ==cardView) {
                    // Already selected -> put it back down.
                    cardView.posY =HAND_POS_Y
                    selectedHandCard =null
                } else {
                    /** Put the other selected card down first, then lift this one. */
                    selectedHandCard?.posY =HAND_POS_Y
                    selectedHandCard =cardView
                    cardView.posY =HAND_POS_Y - SELECT_LIFT
                }
            }

            cardPositionX +=CARD_WIDTH
        }
    }

    // ------------------------------------------------------------------
    /** Player areas */
    // ------------------------------------------------------------------

    /**
     * Called from the main menu with the entered names.
     * Creates one area per player. The first player starts as the active one (bottom).
     */
    /**
     * Called from the main menu with the entered names.
     * Cleans up the previous game and creates one area per player.
     * The first player starts as the active one (bottom).
     */
    fun setPlayerNames(names: List<String>) {
        if (names.size !in 2..4) return

        // Get the prepared game from the service
        val game = rootService.currentGame ?: return

        resetLeftoversOfPreviousGame()

        // Update both stacks when the game starts.
        stackView.refresh()
        refreshDiscardStackView()

        removeOldPlayerAreas()

        seatOrder = seatsFor(names.size)
        activeIndex = 0

        // At the start of the game, player 1 may see his cards
        handkartenSichtbar = true

        names.indices.forEach { index ->
            addPlayerArea(game.faculties[index], index)
        }

        // The areas were added AFTER the hand cards, so they would be drawn on top of them.
        // Redrawing the hand puts the cards back on top.
        refreshHandCardViews()
    }

    /**
     * Resets everything on the screen that could still be left over from the last game:
     * the action menu, the "Bereit" texts, the log, selections and the two strategy cards.
     */
    private fun resetLeftoversOfPreviousGame() {
        aktionenButton.isDisabled = false
        actionPanel.pane.isVisible = false
        cancelKonkurrenzSelection()
        spielerwechselLaeuft = false
        bereitHinweis.isVisible = false
        bereitErklaerung.isVisible = false
        bereitButton.isVisible = false
        protokollPanel.isVisible = false
        removeComponents(strategieKartenViews)
        strategieKartenViews.clear()
    }

    /** Removes the areas and players of an earlier game, if there are any. */
    private fun removeOldPlayerAreas() {
        playerAreaViews.forEach { it.removeFrom(this) }
        playerAreaViews.clear()
        faculties.clear()
    }

    /**
     * Returns the seat of every player when HE is active; the other seats follow clockwise.
     *
     * @param playerCount number of players (2 to 4)
     */
    private fun seatsFor(playerCount: Int): List<PlayerAreaPosition> = when (playerCount) {
        2 -> listOf(PlayerAreaPosition.BOTTOM, PlayerAreaPosition.TOP)

        3 -> listOf(
            PlayerAreaPosition.BOTTOM,
            PlayerAreaPosition.LEFT,
            PlayerAreaPosition.TOP
        )

        else -> listOf(
            PlayerAreaPosition.BOTTOM,
            PlayerAreaPosition.LEFT,
            PlayerAreaPosition.TOP,
            PlayerAreaPosition.RIGHT
        )
    }

    /**
     * Creates the area of one player, connects its clicks and adds it to the scene.
     *
     * @param faculty the real player from the prepared game
     * @param index position of the player in turn order (0 = first player = active)
     */
    private fun addPlayerArea(faculty: Faculty, index: Int) {
        faculties.add(faculty)

        val playerAreaView = PlayerAreaView(
            faculty = faculty,
            position = seatOrder[index],
            initiallyActive = index == 0,
            loader = cardImageLoader
        )

        playerAreaView.onResearchAreaSelected = { opponent, area ->
            onOpponentAreaClicked(opponent, area)
        }
        playerAreaView.onPublicationSuitSelected = { area ->
            onPublicationAreaClicked(faculty, area)
        }

        playerAreaViews.add(playerAreaView)
        playerAreaView.addTo(this)
    }

    /**
     * Handles a click on an opponent's research stack.
     * Opens the confirmation for Konkurrenz ausbremsen, but only while the player
     * is selecting a target and only for a non-empty stack.
     */
    private fun onOpponentAreaClicked(opponent: Faculty, area: ResearchArea) {
        if (!konkurrenzSelectionActive) return

        if (opponent.researchActivity.getValue(area).isEmpty()) {
            actionPanel.meldeFehler("Dieser Forschungsstapel ist leer.")
        } else {
            showKonkurrenzConfirmation(opponent, area)
        }
    }

    /**
     * Handles a click on a research stack while the player chooses which area to publish.
     * Publishes only from a non-empty stack.
     */
    private fun onPublicationAreaClicked(faculty: Faculty, area: ResearchArea) {
        if (!publicationSelectionActive) return

        if (faculty.researchActivity.getValue(area).isEmpty()) {
            actionPanel.meldeFehler("Dieser Forschungsstapel ist leer.")
        } else {
            cancelPublicationSelection()
            rootService.playerActionService.kartePublizieren(area)
        }
    }


    /**
     * Makes one player active. The seats rotate so that he sits at the bottom
     * Also shows his hand at the bottom and hides it (face-down) in the other areas
     *
     * @param index which player (0 = first name from the menu)
     */
    fun setActivePlayer(index: Int) {
        val playerCount = playerAreaViews.size
        if (playerCount == 0 || index !in 0 until playerCount) return
        cancelKonkurrenzSelection()
        cancelPublicationSelection()
        activeIndex = index

        playerAreaViews.forEachIndexed { i, view ->
            val seat = seatOrder[(i - index + playerCount) % playerCount]
            val isActive = i == index

            //Border + "(active)" + redraw of the cards (face-down hand only if not active) ...
            view.updateActiveHighlight(isActive)
            //and seat + size.
            view.moveTo(seat, isActive)
        }

        /**Show the hand of the new active player.*/
        refreshHandCardViews()
    }
    /**
     * Zeigt die letzten acht Aktionen im Protokollfeld.
     * Jede Aktion wird in einer eigenen Zeile dargestellt.
     */
    private fun aktualisiereProtokoll() {
        val eintraege = rootService.actionLogService.getEntries()
        val letzteEintraege = eintraege.takeLast(8)

        // Alte Einträge entfernen
        protokollEintraege.forEach { protokollPanel.remove(it) }
        protokollEintraege.clear()

        // Platzhalter nur anzeigen, wenn das Protokoll leer ist
        protokollText.isVisible = letzteEintraege.isEmpty()

        letzteEintraege.forEachIndexed { index, eintrag ->
            val nummer = eintraege.size - letzteEintraege.size + index + 1

            val zeile = Label(
                posX = 15,
                posY = 55 + index * 32,
                width = 360,
                height = 30,
                text = "$nummer. $eintrag",
                font = Font(16),
                isWrapText = true,
                alignment = Alignment.TOP_LEFT
            )

            protokollEintraege.add(zeile)
            protokollPanel.add(zeile)
        }
    }

    /**
     * Updates the displayed action log after a new entry is added.
     */
    override fun refreshAfterLogEntry() {
        aktualisiereProtokoll()
    }

    /**
     * Updates the game scene when the active player changes.
     *
     * Resets the selected central literature card and restores
     * all literature cards to their original positions.
     * Updates the active player and the displayed action points.
     */

    override fun refreshAfterTurnChanged() {
        val game = rootService.currentGame ?: return

        //beim Spielerwechsel Handkarten verstecken
        handkartenSichtbar = false


        // Literaturauswahl beim Spielerwechsel zurücksetzen
        selectedLiteratureIndex = null
        literatureCardview.forEach {
            it.posY = LITERATURE_CARD_Y.toDouble()
        }

        setActivePlayer(game.facultyAtTurn)
        updateActionPoints()

        //keine Aktionen mehr(während des Spielerwechsels )
        actionPanel.pane.isVisible = false
        aktionenButton.isDisabled = true

        //Den nächsten Spieler anzeigen
        bereitHinweis.text =
            "${game.faculties[game.facultyAtTurn].name}, bist du bereit?"

        bereitHinweis.isVisible = true
        bereitButton.isVisible = true
        bereitErklaerung.isVisible = true

        //hinweis und Bereit-Button vor den Karten anzeigen
        bereitHinweis.toFront()
        bereitButton.toFront()
        bereitErklaerung.toFront()

    }


    /**
     * Updates the action points and the draw stack
     * after a player action.
     */
    override fun refreshAfterActionPointsChanged() {
        updateActionPoints()

        //bei 0 AP automatisch den Spielerwechsel starten
        if (rootService.gameService.canEndTurn() &&
            !rootService.gameService.isGameFinished()
        ) {
            starteAutomatischenSpielerwechsel()
        }
    }

    override fun refreshAfterDrawStackChanged() {
        stackView.refreshDrawStack()
    }

    override fun refreshAfterDiscardStackChanged() {
        stackView.refreshDiscardStackLevel()
        refreshDiscardStackView()
    }

    /** Updates all research stacks after Konkurrenz ausbremsen. */
    override fun refreshAfterKonkurrenzAusbremsen() {
        playerAreaViews.forEach { it.refresh() }
    }

    /** Redraws each player's area after their published cards have changed. */
    override fun refreshAfterPublication() {
        playerAreaViews.forEach { it.refresh() }
    }

    /**
     * From the class diagram: only changes the highlight of player 1 (no moving).
     * For the real turn change use [setActivePlayer].

    fun setPlayer1Active(isActive: Boolean) {
    playerAreaViews.forEachIndexed { index, view ->
    view.updateActiveHighlight(index == 0 && isActive)
    }

    }*/



    /** Shows a confirmation dialog before discarding an opponent's research card. */
    /** Shows a confirmation dialog before discarding an opponent's research card. */
    private fun showKonkurrenzConfirmation(
        opponent: Faculty,
        area: ResearchArea
    ) {
        konkurrenzInstructionLabel.isVisible = false
        konkurrenzMessage.text =
            "Oberste Karte von $area abwerfen?"

        // Show the dialog and temporarily disable the action menu.
        konkurrenzDialog.isVisible = true
        actionPanel.pane.isVisible = false
        aktionenButton.isDisabled = true

        // Cancel without executing the action.
        abbrechenButton.onMouseClicked = {
            konkurrenzDialog.isVisible = false
            aktionenButton.isDisabled = false
            cancelKonkurrenzSelection()
        }

        // Confirm and execute the action through the service.
        bestaetigenButton.onMouseClicked = {
            konkurrenzDialog.isVisible = false
            aktionenButton.isDisabled = false

            try {
                rootService.playerActionService.konkurrenzAusbremsen(opponent, area)
            } catch (e: IllegalArgumentException) {
                actionPanel.pane.isVisible = true
                actionPanel.meldeFehler(e.message ?: "Aktion nicht möglich")
            }
            cancelKonkurrenzSelection()
        }
    }






    /**
     * Starts the opponent selection mode for Konkurrenz ausbremsen.
     * Checks if the current player has enough action points (2 AP).
     * If not, displays an error message and prevents the selection.
     */
    private fun startKonkurrenzSelection() {
        if (rootService.gameService.getRemainingActionPoints() < 2) {
            konkurrenzSelectionActive = false
            actionPanel.meldeFehler("Nicht genügend Aktionspunkte (2 AP benötigt).")
            return
        }

        konkurrenzSelectionActive = true
        konkurrenzInstructionLabel.isVisible = true
    }

    /**
     * Blendet die Bereichsauswahl ein, wenn der aktive Spieler publizieren kann.
     * Der Service prüft die Voraussetzungen bei der Auswahl nochmals abschließend.
     */
    private fun startPublicationSelection() {
        if (rootService.currentGame == null) {
            actionPanel.meldeFehler("Es wurde noch kein Spiel gestartet.")
            return
        }
        if (rootService.playerActionService.istStrategieAnpassenAktiv()) {
            actionPanel.meldeFehler("Bitte zuerst Strategie anpassen beenden.")
            return
        }
        if (rootService.gameService.getRemainingActionPoints() < 2) {
            actionPanel.meldeFehler("Nicht genug AP vorhanden.")
            return
        }

        if (activeIndex !in faculties.indices) return
        val currentFaculty = faculties[activeIndex]
        if (!rootService.playerActionService.hasResearchToPublish(currentFaculty)) {
            actionPanel.meldeFehler(
                "Du brauchst mindestens zwei Karten desselben Forschungsbereichs, um zu publizieren."
            )
            return
        }

        cancelPublicationSelection()
        publicationSelectionActive = true
        playerAreaViews[activeIndex].showPublicationSuitSelection(true)
    }

    /** Blendet die Bereichsauswahl aus und beendet den Auswahlmodus. */
    private fun cancelPublicationSelection() {
        publicationSelectionActive = false
        playerAreaViews.forEach { it.showPublicationSuitSelection(false) }
    }

    /**
     * Cancels the current Konkurrenz ausbremsen selection.
     */
    /**
     * Cancels the opponent selection and restores the action controls.
     */
    private fun cancelKonkurrenzSelection() {
        konkurrenzInstructionLabel.isVisible = false
        konkurrenzSelectionActive = false
        konkurrenzDialog.isVisible = false
        aktionenButton.isDisabled = false
    }

    /** Constants */
    private companion object {
        const val SCENE_WIDTH = 1920

        /** Size of every card.*/
        const val CARD_WIDTH = 100
        const val CARD_HEIGHT = 140

        /** y position of the hand cards (at the bottom of the screen). */
        const val HAND_POS_Y = 910.0
        /** How far a selected hand card is lifted. */
        const val SELECT_LIFT = 30

        /** The title "Central Literature". */
        const val LABEL_WIDTH = 600
        const val LABEL_HEIGHT = 60
        const val LABEL_POS_X = 660
        const val LABEL_POS_Y = 390
        const val LABEL_FONT_SIZE = 40

        /** The row of cards in the middle. */
        const val LITERATURE_CARD_GAP = 15
        const val LITERATURE_CARD_Y = 450
        const val MAX_LITERATURE_CARDS = 6
    }
}