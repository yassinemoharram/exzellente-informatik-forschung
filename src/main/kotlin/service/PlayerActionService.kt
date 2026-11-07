
package service

import entity.ResearchCard
import entity.Faculty
import entity.ResearchArea
/**
 * Verwaltet die Aktionen der Spieler.
 */
class PlayerActionService(
    private val rootService: RootService
) : AbstractRefreshingService() {
    //Speichert die 2 gezogenen Karten, bis der Spieler eine auswählt
    private var strategieKarten: List<ResearchCard>? = null

    /**
     *Prüft, ob der Spieler noch eine der zwei Karten auswählen muss
     *true, wenn der Spieler noch eine Karte auswählen muss
     */
    fun istStrategieAnpassenAktiv(): Boolean {
        return strategieKarten != null
    }

    /**
     * US-13: Literatur nutzen.
     * Eine Karte aus der zentralen Literatur auf den passenden
     * Forschungsstapel legen. Kostet 2 Aktionspunkte.
     */
    fun useLiterature(index: Int) {
        //Keine andere Aktion während Strategie anpassen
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

        onAllRefreshables {
            refreshLiteratureCards()
            refreshAfterActionPointsChanged()
        }
    }

    /**
     * Nimmt eine Karte aus der Hand und legt sie auf den Ablagestapel.
     * Implementierung aus main.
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
    }
    /**
     * Removes the top research card from an opponent's research stack.
     * The removed card is placed on the discard stack.
     * This action costs 2 action points.
     */
    fun konkurrenzAusbremsen(
        opponent: Faculty,
        researchArea: ResearchArea
    ) {
        // Get the current game
        val game = rootService.currentGame
            ?: error("No active game")

        // Get the current player
        val currentFaculty =
            rootService.gameService.getCurrentFaculty()

        // Check that the target is an opponent
        require(opponent !== currentFaculty) {
            "You cannot target yourself"
        }

        // Check that the opponent belongs to the game
        require(opponent in game.faculties) {
            "Opponent is not part of the game"
        }

        // Check that the player has enough action points
        require(rootService.gameService.canPerformAction(2)) {
            "Not enough action points"
        }

        // Get the opponent's research stack
        val researchStack = opponent.researchActivity[researchArea]
            ?: error("Invalid research area")

        // Check that the stack is not empty
        require(researchStack.isNotEmpty()) {
            "Opponent's research stack is empty"
        }

        // Remove the top card
        val removedCard = researchStack.pop()

        // Move the card to the discard stack
        game.discardStack.push(removedCard)

        // Spend 2 action points
        rootService.gameService.spendActionPoints(2)

        // Record the successful action in the game log
        rootService.actionLogService.addEntry(
            "${currentFaculty.name} hat Konkurrenz ausgebremst: " +
                    "${opponent.name} ($researchArea)."
        )



        // Notify the GUI
        onAllRefreshables {
            refreshAfterKonkurrenzAusbremsen()
        }
    }

    /**
     *Der aktuelle Spieler zieht eine Karte und bezahlt dafür 1 AP
     */
    fun neueIdeenGewinnen() {
        //keine andere Aktion während Strategie anpassen
        if (istStrategieAnpassenAktiv()) {
            onAllRefreshables {
                meldeFehler("Bitte zuerst Strategie anpassen beenden.")
            }
            return
        }

        val game = rootService.currentGame

        //schickt eine Fehlermeldung an die Oberfläche, wenn noch kein Spiel läuft
        if (game == null) {
            onAllRefreshables {
                meldeFehler("Es wurde noch kein Spiel gestartet.")
            }
            return
        }

        val gameService = rootService.gameService
        val faculty = gameService.getCurrentFaculty()

        // Prüft vorher, ob die Hand voll ist
        if (faculty.handCards.size >= 6) {
            onAllRefreshables {
                meldeFehler("Du hast schon 6 Handkarten.")
            }
            return
        }

        //prüft ob der Spieler genug AP hat
        if (!gameService.canPerformAction(1)) {
            onAllRefreshables {
                meldeFehler("Nicht genug AP vorhanden.")
            }
            return
        }

        // OHNE karten, darf kein AP abgezogen werden bzw kein Aktion
        if (game.drawStack.isEmpty()) {
            onAllRefreshables {
                meldeFehler("Der Nachziehstapel ist leer.")
            }
            return
        }

        // Karte ziehen und 1 AP abziehen
        gameService.drawCard()
        gameService.spendActionPoints(1)

        //im Textprotokoll speichern
        rootService.actionLogService.addEntry(
            faculty.name + " hat eine neue Idee gewonnen (1 AP)."
        )

        //sagt der Anzeige Bescheid, dass die Karten auf der Hand neu gezeichnet werden sollen
        onAllRefreshables {
            refreshHandCardViews()
        }
    }

    /**
     * Veröffentlicht mindestens zwei Karten mit passendem Forschungsbereich für 2 Aktionspunkte.
     * Die erste Publikation eines Bereichs bringt zusätzlich den einmaligen Bonuspunkt.
     */
    fun kartePubliziueren(researchArea: ResearchArea) {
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
     * Startet "Strategie anpassen"
     *der Spieler wirft eine Handkarte ab und zieht 2 neue Karten
     */
    fun starteStrategieAnpassen(handkarte: ResearchCard): List<ResearchCard>? {
        val game = rootService.currentGame

        //prüfen ob Spiel läuft
        if (game == null) {
            onAllRefreshables {
                meldeFehler("Es wurde noch kein Spiel gestartet.")
            }
            return null
        }

        val gameService = rootService.gameService
        val faculty = gameService.getCurrentFaculty()

        //Strategie anpassen darf nicht 2 gleichzeitig starten
        if (strategieKarten != null) {
            onAllRefreshables {
                meldeFehler("Strategie anpassen läuft bereits.")
            }
            return null
        }

        //Prüfen ob der Spieler genug AP hat
        if (!gameService.canPerformAction(1)) {
            onAllRefreshables {
                meldeFehler("Nicht genug AP vorhanden.")
            }
            return null
        }

        //prüfen, ob die ausgewählte Karte auf der Hand liegt
        if (!faculty.handCards.contains(handkarte)) {
            onAllRefreshables {
                meldeFehler("Bitte wähle eine Handkarte aus.")
            }
            return null
        }

        //es müssen mindestens 2 Karten im Nachziehstapel sein
        if (game.drawStack.size < 2) {
            onAllRefreshables {
                meldeFehler("Nicht genug Karten im Nachziehstapel.")
            }
            return null
        }

        //die ausgewählte Handkarte abwerfen
        discardCard(handkarte)

        //2 Karten ziehen, aber noch nicht auf die Hand legen
        val karte1 = game.drawStack.pop()
        val karte2 = game.drawStack.pop()

        strategieKarten = listOf(karte1, karte2)

        //prüfen, ob dadurch die letzte Runde beginnt
        gameService.checkForEndgame()

        //Handkarten neu anzeigen
        onAllRefreshables {
            refreshHandCardViews()
        }

        //Die beiden Karten später in der GUI anzeigen
        return strategieKarten
    }


    /**
     * Beendet "Strategie anpassen"
     * eine von den gezogenen Karten wird abgeworfen, die andere behalten
     */
    fun beendeStrategieAnpassen(karteZumAbwerfen: ResearchCard): Boolean {
        val game = rootService.currentGame

        //Prüfen ob ein Spiel läuft
        if (game == null) {
            onAllRefreshables {
                meldeFehler("Es wurde noch kein Spiel gestartet.")
            }
            return false
        }

        //Die 2 gezogenen Karten holen
        val karten = strategieKarten

        if (karten == null) {
            onAllRefreshables {
                meldeFehler("Strategie anpassen wurde noch nicht gestartet.")
            }
            return false
        }

        //prüfen, ob die ausgewählte Karte zu den zwei Karten gehört
        if (!karten.contains(karteZumAbwerfen)) {
            onAllRefreshables {
                meldeFehler("Bitte wähle eine der zwei gezogenen Karten aus.")
            }
            return false
        }

        val gameService = rootService.gameService

        //prüfen, ob noch genug AP vorhanden sind
        if (!gameService.canPerformAction(1)) {
            onAllRefreshables {
                meldeFehler("Nicht genug AP vorhanden.")
            }
            return false
        }

        val faculty = gameService.getCurrentFaculty()

        //die ausgewählte Karte auf den Ablagestapel legen
        game.discardStack.push(karteZumAbwerfen)

        //Die andere Karte behalten
        val karteZumBehalten = if (karteZumAbwerfen == karten[0]) {
            karten[1]
        } else {
            karten[0]
        }

        faculty.handCards.add(karteZumBehalten)

        //1 AP für die Aktion abziehen
        gameService.spendActionPoints(1)


        //im Textprotokoll speichern
        rootService.actionLogService.addEntry(
            faculty.name +  " hat Strategie anpassen ausgeführt (1 AP)."
        )


        //ende!! die 2 Karten müssen nicht mehr gespeichert werden
        strategieKarten = null

        //Handkarten neu anzeigen
        onAllRefreshables {
            refreshHandCardViews()
        }

        //Die Aktion wurde erfolgreich beendet
        return true
    }



}
