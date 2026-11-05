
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

    /**
     * US-13: Literatur nutzen.
     * Eine Karte aus der zentralen Literatur auf den passenden
     * Forschungsstapel legen. Kostet 2 Aktionspunkte.
     */
    fun useLiterature(index: Int) {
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
        val game = rootService.currentGame

        if (game == null) {
            return
        }

        val faculty = rootService.gameService.getCurrentFaculty()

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

        //sagt der Anzeige Bescheid, dass die Karten auf der Hand neu gezeichnet werden sollen
        onAllRefreshables {
            refreshHandCardViews()
        }
    }


    /**
     * US-5: Forschung vorantreiben.
     * Legt eine Handkarte auf den passenden Forschungsstapel,
     * aktualisiert die zentrale Literatur und kostet 1 AP.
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
        if (game.drawStack.isNotEmpty()) {
            val newCard = game.drawStack.pop()

            // Endphase starten, wenn die letzte Karte gezogen wurde.
            if (game.drawStack.isEmpty() && game.endgameTurnsLeft == -1) {
                game.endgameTurnsLeft = game.faculties.size
            }

            // Maximal 6 Karten: älteste Karte zuerst entfernen.
            if (game.centralLiterature.size >= 6) {
                game.centralLiterature.removeAt(0)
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
            refreshAfterActionPointsChanged()
        }
    }



}
