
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
}
