
package service

/**
 * Manages the general game flow.
 */
class GameService(
    private val rootService: RootService
) : AbstractRefreshingService() {

    // Speichert, ob das Spiel beendet ist.
    private var gameFinished = false

    /**
     * Starts the endgame when the draw stack is empty.
     * Every other faculty gets one final turn.
     */
    fun checkForEndgame() {
        val game = rootService.currentGame ?: return

        if (game.drawStack.isEmpty() && game.endgameTurnsLeft == -1) {
            game.endgameTurnsLeft = game.faculties.size - 1
        }
    }

    /**
     * Ends the current turn.
     *
     * @return true if the game has ended.
     */
    fun finishTurn(): Boolean {
        val game = rootService.currentGame ?: return false

        // Kein weiterer Zug nach dem Spielende.
        if (gameFinished) {
            return true
        }

        checkForEndgame()

        // Der letzte Spieler hat seinen Zug beendet.
        if (game.endgameTurnsLeft == 0) {
            gameFinished = true
            return true
        }

        // Zur nächsten Fakultät wechseln.
        game.nextFaculty()
        return false
    }

    /**
     * Returns true if the game is finished.
     */
    fun isGameFinished(): Boolean {
        return gameFinished
    }
    /**
     * Resets the endgame state for a new game.
     */
    fun resetGameFinished() {
        gameFinished = false
    }
}
