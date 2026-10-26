package service

import entity.Faculty
import entity.FacultyGame

/**
 * Manages player turns and action points.
 * Notifies the GUI when the game state changes.
 */
class GameService(
    private val game: FacultyGame
) : AbstractRefreshingService() {

    /**
     * Returns the current player.
     */
    fun getCurrentFaculty(): Faculty {
        require(game.faculties.isNotEmpty()) {
            "There are no players."
        }

        return game.faculties[game.facultyAtTurn]
    }

    /**
     * Returns the remaining action points.
     */
    fun getRemainingActionPoints(): Int {
        return getCurrentFaculty().actionPoints
    }

    /**
     * Checks whether an action can be performed.
     */
    fun canPerformAction(cost: Int): Boolean {
        require(cost > 0) {
            "Action cost must be positive."
        }

        return getRemainingActionPoints() >= cost
    }

    /**
     * Deducts action points after a successful action.
     */
    fun spendActionPoints(cost: Int) {
        require(cost > 0) {
            "Action cost must be positive."
        }

        require(canPerformAction(cost)) {
            "Not enough action points."
        }

        val player = getCurrentFaculty()
        player.actionPoints -= cost

        onAllRefreshables {
            refreshAfterActionPointsChanged()
        }
    }

    /**
     * Checks whether the current player can end their turn.
     */
    fun canEndTurn(): Boolean {
        return getRemainingActionPoints() == 0
    }

    /**
     * Ends the current turn and switches to the next player.
     */
    fun endTurn() {
        require(game.faculties.size in 2..4) {
            "The game requires 2 to 4 players."
        }

        require(canEndTurn()) {
            "All action points must be used before ending the turn."
        }

        game.nextFaculty()

        onAllRefreshables {
            refreshAfterTurnChanged()
        }
    }
}

