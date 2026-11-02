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

        // Notify the GUI
        onAllRefreshables {
            refreshAfterKonkurrenzAusbremsen()
        }
    }

}