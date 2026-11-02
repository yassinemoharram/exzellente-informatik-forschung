package service
/**
 * Verwaltet die Aktionen der Spieler.
 */
class PlayerActionService(
    // Holt sich rootService
    private val rootService: RootService
//  automatische Aktualisieren
) : AbstractRefreshingService() {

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
}