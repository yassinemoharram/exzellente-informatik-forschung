
package service

import entity.Faculty
import entity.ResearchArea
import entity.ResearchCard

/**
 * Verwaltet die Aktionen der Spieler.
 */
class PlayerActionService(
    private val rootService: RootService
) : AbstractRefreshingService() {

    // Speichert die zwei gezogenen Karten, bis der Spieler eine auswählt.
    private var strategieKarten: List<ResearchCard>? = null

    /**
     * Prüft, ob der Spieler noch eine der zwei
     * Strategiekarten auswählen muss.
     */
    fun istStrategieAnpassenAktiv(): Boolean {
        return strategieKarten != null
    }

    /**
     * Executes the "Use Literature" action (US-13).
     *
     * Removes the selected card from the central literature
     * and places it on the current player's corresponding research stack.
     * The action costs two action points and updates the GUI.
     *
     * @param index the index of the selected card in the central literature
     * @throws IllegalStateException if no game is active
     * @throws IllegalArgumentException if the index is invalid
     *         or the player has insufficient action points
     */
    fun useLiterature(index: Int) {
        // Keine andere Aktion während Strategie anpassen.
        if (istStrategieAnpassenAktiv()) {
            onAllRefreshables {
                meldeFehler("Bitte zuerst Strategie anpassen beenden.")
            }
            return
        }

        val game = checkNotNull(rootService.currentGame) {
            "Kein Spiel gestartet."
        }

        val faculty = game.faculties[game.facultyAtTurn]

        require(faculty.actionPoints >= 2) {
            "Nicht genügend Aktionspunkte."
        }

        require(index in game.centralLiterature.indices) {
            "Keine gültige Literaturkarte ausgewählt."
        }

        val card = game.centralLiterature.removeAt(index)

        faculty.addResearch(card)
        faculty.actionPoints -= 2

        // Aktion im Spielprotokoll speichern
        rootService.actionLogService.addEntry(
            "${faculty.name} hat Literatur genutzt (2 AP)."
        )

        onAllRefreshables {
            refreshLiteratureCards()
            refreshAfterActionPointsChanged()
        }
    }

    /**
     * Nimmt eine Karte aus der Hand
     * und legt sie auf den Ablagestapel.
     */
    fun discardCard(card: ResearchCard) {
        val game = checkNotNull(rootService.currentGame) {
            "Kein Spiel gestartet."
        }

        val faculty = rootService.gameService.getCurrentFaculty()

        require(card in faculty.handCards) {
            "Diese Karte befindet sich nicht auf deiner Hand."
        }

        faculty.handCards.remove(card)
        game.discardStack.push(card)

        onAllRefreshables {
            refreshAfterDiscardStackChanged()
        }
    }

    /**
     * Entfernt die oberste Karte aus dem Forschungsstapel eines Gegners.
     * Die Karte kommt auf den Ablagestapel.
     * Kostet 2 Aktionspunkte.
     */
    fun konkurrenzAusbremsen(
        opponent: Faculty,
        researchArea: ResearchArea
    ) {
        val game = rootService.currentGame
            ?: error("No active game")

        val currentFaculty =
            rootService.gameService.getCurrentFaculty()

        require(opponent !== currentFaculty) {
            "You cannot target yourself"
        }

        require(opponent in game.faculties) {
            "Opponent is not part of the game"
        }

        require(rootService.gameService.canPerformAction(2)) {
            "Not enough action points"
        }

        val researchStack = opponent.researchActivity[researchArea]
            ?: error("Invalid research area")

        require(researchStack.isNotEmpty()) {
            "Opponent's research stack is empty"
        }

        val removedCard = researchStack.pop()

        game.discardStack.push(removedCard)

        rootService.gameService.spendActionPoints(2)

        rootService.actionLogService.addEntry(
            "${currentFaculty.name} hat Konkurrenz ausgebremst: " +
                "${opponent.name} ($researchArea)."
        )

        onAllRefreshables {
            refreshAfterDiscardStackChanged()
            refreshAfterKonkurrenzAusbremsen()
        }
    }

    /**
     * Der aktuelle Spieler zieht eine Karte
     * und bezahlt dafür 1 AP.
     */
    fun neueIdeenGewinnen() {
        // Keine andere Aktion während Strategie anpassen.
        if (istStrategieAnpassenAktiv()) {
            onAllRefreshables {
                meldeFehler("Bitte zuerst Strategie anpassen beenden.")
            }
            return
        }

        val game = rootService.currentGame

        if (game == null) {
            onAllRefreshables {
                meldeFehler("Es wurde noch kein Spiel gestartet.")
            }
            return
        }

        val gameService = rootService.gameService
        val faculty = gameService.getCurrentFaculty()

        // Prüfen, ob die Hand voll ist.
        if (faculty.handCards.size >= 6) {
            onAllRefreshables {
                meldeFehler("Du hast schon 6 Handkarten.")
            }
            return
        }

        // Prüfen, ob genügend Aktionspunkte vorhanden sind.
        if (!gameService.canPerformAction(1)) {
            onAllRefreshables {
                meldeFehler("Nicht genug AP vorhanden.")
            }
            return
        }

        // Prüfen, ob der Nachziehstapel leer ist.
        if (game.drawStack.isEmpty()) {
            onAllRefreshables {
                meldeFehler("Der Nachziehstapel ist leer.")
            }
            return
        }

        // Karte ziehen und 1 AP abziehen.
        gameService.drawCard()
        gameService.spendActionPoints(1)

        // Im Textprotokoll speichern.
        rootService.actionLogService.addEntry(
            faculty.name + " hat eine neue Idee gewonnen (1 AP)."
        )

        // Handkarten aktualisieren.
        onAllRefreshables {
            refreshHandCardViews()
            refreshAfterDrawStackChanged()
        }
    }

    /**
     * Executes the "Advance Research" action (US-5).
     *
     * Moves the selected hand card to the corresponding research stack
     * and deducts one action point.
     * Updates the central literature with a card from the draw stack,
     * starts the endgame when the last card is drawn,
     * records the action in the log, and refreshes the GUI.
     *
     * @param card the research card selected from the player's hand
     * @throws IllegalStateException if no game is active
     * @throws IllegalArgumentException if the player has insufficient
     *         action points or the card is not in their hand
     */
    fun advanceResearch(card: ResearchCard) {
        val game = checkNotNull(rootService.currentGame) {
            "Kein Spiel gestartet."
        }

        val faculty = game.faculties[game.facultyAtTurn]

        require(faculty.actionPoints >= 1) {
            "Nicht genügend Aktionspunkte."
        }

        require(card in faculty.handCards) {
            "Die Karte befindet sich nicht auf der Hand."
        }

        // Handkarte auf den passenden Forschungsstapel legen.
        faculty.handCards.remove(card)
        faculty.addResearch(card)

        // Zentrale Literatur mit einer Karte vom Nachziehstapel ergänzen.
        var drawStackChanged = false
        var discardStackChanged = false
        if (game.drawStack.isNotEmpty()) {
            val newCard = game.drawStack.pop()
            drawStackChanged = true

            // Endphase starten, wenn die letzte Karte gezogen wurde.
            if (game.drawStack.isEmpty() && game.endgameTurnsLeft == -1) {
                game.endgameTurnsLeft = game.faculties.size - 1
            }

            // Maximal 6 Karten: älteste Karte zuerst entfernen.
            if (game.centralLiterature.size >= 6) {
                game.discardStack.push(game.centralLiterature.removeAt(0))
                discardStackChanged = true
            }

            game.centralLiterature.add(newCard)
        }

        // Einen Aktionspunkt abziehen.
        faculty.actionPoints -= 1

        // Aktion im Textprotokoll speichern.
        rootService.actionLogService.addEntry(
            "${faculty.name} hat Forschung vorangetrieben."
        )

        // GUI aktualisieren.
        onAllRefreshables {
            refreshHandCardViews()
            refreshLiteratureCards()
            if (discardStackChanged) {
                refreshAfterDiscardStackChanged()
            }
            if (drawStackChanged) {
                refreshAfterDrawStackChanged()
            }
            refreshAfterActionPointsChanged()
            refreshAfterKonkurrenzAusbremsen()
        }
    }

    /** Prüft, ob mindestens ein Forschungsbereich zwei passende Karten zum Publizieren enthält. */
    fun hasResearchToPublish(faculty: Faculty): Boolean =
        faculty.researchActivity.any { (researchArea, researchStack) ->
            researchStack.count { it.suit == researchArea } >= 2
        }

    /**
     * Veröffentlicht mindestens zwei Karten mit passendem Forschungsbereich für 2 Aktionspunkte.
     * Die erste Publikation eines Bereichs bringt zusätzlich den einmaligen Bonuspunkt.
     */
    fun kartePublizieren(researchArea: ResearchArea) {
        /** Eine offene Strategieauswahl muss vor einer weiteren Aktion abgeschlossen werden. */
        if (istStrategieAnpassenAktiv()) {
            onAllRefreshables {
                meldeFehler("Bitte zuerst Strategie anpassen beenden.")
            }
            return
        }

        val game = rootService.currentGame
        if (game == null) {
            onAllRefreshables {
                meldeFehler("Es wurde noch kein Spiel gestartet.")
            }
            return
        }

        val gameService = rootService.gameService
        if (!gameService.canPerformAction(2)) {
            onAllRefreshables {
                meldeFehler("Nicht genug AP vorhanden.")
            }
            return
        }

        val faculty = gameService.getCurrentFaculty()
        val researchStack = faculty.researchActivity.getValue(researchArea)
        val cardsToPublish = researchStack.filter { it.suit == researchArea }
        if (cardsToPublish.size < 2) {
            onAllRefreshables {
                meldeFehler(
                    "Zum Publizieren müssen mindestens 2 Karten desselben Forschungsbereichs " +
                            "im Forschungsstapel liegen."
                )
            }
            return
        }

        /** Sichert die Karten, bevor der Forschungsstapel geleert wird. */
        val isFirstPublicationInArea = game.faculties.none { otherFaculty ->
            otherFaculty.publications.any { it.suit == researchArea }
        }
        val publicationPoints = when (cardsToPublish.size) {
            2 -> 3
            3 -> 5
            4 -> 7
            in 5..13 -> 9
            else -> 0
        }

        /** Verschiebt die Karten, vergibt Punkte und protokolliert die erfolgreiche Aktion. */
        gameService.spendActionPoints(2)
        researchStack.removeAll(cardsToPublish.toSet())
        faculty.publications.addAll(cardsToPublish)
        faculty.researchPoints += publicationPoints + if (isFirstPublicationInArea) 1 else 0
        rootService.actionLogService.addEntry(
            "${faculty.name} hat im Bereich $researchArea ${cardsToPublish.size} Karten publiziert."
        )

        onAllRefreshables {
            refreshAfterPublication()
        }
    }


    /**
     * Startet "Strategie anpassen".
     * Der Spieler wirft eine Handkarte ab
     * und zieht zwei neue Karten.
     */
    fun starteStrategieAnpassen(
        handkarte: ResearchCard
    ): List<ResearchCard>? {
        val game = rootService.currentGame

        if (game == null) {
            onAllRefreshables {
                meldeFehler("Es wurde noch kein Spiel gestartet.")
            }
            return null
        }

        val gameService = rootService.gameService
        val faculty = gameService.getCurrentFaculty()

        // Strategie anpassen darf nicht zweimal gleichzeitig starten.
        if (strategieKarten != null) {
            onAllRefreshables {
                meldeFehler("Strategie anpassen läuft bereits.")
            }
            return null
        }

        // Prüfen, ob genügend AP vorhanden sind.
        if (!gameService.canPerformAction(1)) {
            onAllRefreshables {
                meldeFehler("Nicht genug AP vorhanden.")
            }
            return null
        }

        // Prüfen, ob die ausgewählte Karte auf der Hand liegt.
        if (!faculty.handCards.contains(handkarte)) {
            onAllRefreshables {
                meldeFehler("Bitte wähle eine Handkarte aus.")
            }
            return null
        }

        // Mindestens zwei Karten im Nachziehstapel erforderlich.
        if (game.drawStack.size < 2) {
            onAllRefreshables {
                meldeFehler("Nicht genug Karten im Nachziehstapel.")
            }
            return null
        }

        // Ausgewählte Handkarte abwerfen.
        faculty.handCards.remove(handkarte)
        game.discardStack.push(handkarte)

        // Zwei Karten ziehen.
        val karte1 = game.drawStack.pop()
        val karte2 = game.drawStack.pop()

        strategieKarten = listOf(karte1, karte2)

        // Prüfen, ob die Endphase beginnt.
        gameService.checkForEndgame()

        // Handkarten aktualisieren.
        onAllRefreshables {
            refreshHandCardViews()
            refreshAfterDrawStackChanged()
            refreshAfterDiscardStackChanged()
        }

        // Gezeichnete Karten für die GUI zurückgeben.
        return strategieKarten
    }

    /**
     * Beendet "Strategie anpassen".
     * Eine der gezogenen Karten wird abgeworfen,
     * die andere Karte wird behalten.
     */
    fun beendeStrategieAnpassen(
        karteZumAbwerfen: ResearchCard
    ): Boolean {
        val game = rootService.currentGame

        if (game == null) {
            onAllRefreshables {
                meldeFehler("Es wurde noch kein Spiel gestartet.")
            }
            return false
        }

        val karten = strategieKarten

        if (karten == null) {
            onAllRefreshables {
                meldeFehler("Strategie anpassen wurde noch nicht gestartet.")
            }
            return false
        }

        // Prüfen, ob die Karte zu den gezogenen Karten gehört.
        if (!karten.contains(karteZumAbwerfen)) {
            onAllRefreshables {
                meldeFehler("Bitte wähle eine der zwei gezogenen Karten aus.")
            }
            return false
        }

        val gameService = rootService.gameService

        // Prüfen, ob genügend AP vorhanden sind.
        if (!gameService.canPerformAction(1)) {
            onAllRefreshables {
                meldeFehler("Nicht genug AP vorhanden.")
            }
            return false
        }

        val faculty = gameService.getCurrentFaculty()

        // Ausgewählte Karte auf den Ablagestapel legen.
        game.discardStack.push(karteZumAbwerfen)

        // Andere Karte behalten.
        val karteZumBehalten =
            if (karteZumAbwerfen == karten[0]) {
                karten[1]
            } else {
                karten[0]
            }

        faculty.handCards.add(karteZumBehalten)

        // Einen Aktionspunkt abziehen.
        gameService.spendActionPoints(1)

        // Im Textprotokoll speichern.
        rootService.actionLogService.addEntry(
            faculty.name + " hat Strategie anpassen ausgeführt (1 AP)."
        )

        // Vorgang abschließen.
        strategieKarten = null

        // Handkarten aktualisieren.
        onAllRefreshables {
            refreshHandCardViews()
            refreshAfterDiscardStackChanged()
        }

        return true
    }
}
