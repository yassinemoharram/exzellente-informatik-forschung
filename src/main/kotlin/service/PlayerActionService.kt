
package service

import entity.ResearchCard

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
     * Legt eine Handkarte auf den passenden Forschungsstapel.
     * Kostet 1 Aktionspunkt.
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

        faculty.handCards.remove(card)
        faculty.addResearch(card)
        faculty.actionPoints -= 1

        onAllRefreshables {
            refreshHandCardViews()
            refreshLiteratureCards()
            refreshAfterActionPointsChanged()
        }
    }


}
