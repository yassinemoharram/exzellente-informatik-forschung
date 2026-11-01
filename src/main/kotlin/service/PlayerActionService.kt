package service

import entity.ResearchCard

/**
 * Verwaltet die Aktionen der Spieler.
 */
class PlayerActionService(
    private val rootService: RootService
) : AbstractRefreshingService() {

    /**
     *Nimmt eine Karte aus der Hand und legt sie auf den Ablagestapel
     */
    fun discardCard(card: ResearchCard) {
        val game = rootService.currentGame

        //Bricht direkt ab (falls noch gar kein Spiel gestartet wurde)
        if (game == null) {
            return
        }

        //holt sich den Spieler, der gerade am Zug ist
        val faculty = rootService.gameService.getCurrentFaculty()

        // nimmt die ausgewählte Karte aus den Handkarten weg
        faculty.handCards.remove(card)

        //legt genau diese Karte oben auf den Ablagestapel
        game.discardStack.push(card)
    }

}