package service

import entity.Faculty
import entity.FacultyGame

/**
 * Manages player turns, action points and the endgame.
 */
class GameService(
    private val rootService: RootService
) : AbstractRefreshingService() {

    private var gameFinished = false

    /** Creates a new game and makes it available through the root service. */
    fun startNewGame(): FacultyGame {
        val game = FacultyGame()
        rootService.currentGame = game
        gameFinished = false
        return game
    }

    /** Returns the currently active game. */
    private fun getGame(): FacultyGame {
        return checkNotNull(rootService.currentGame) {
            "No game has been started."
        }
    }

    /** Returns the current player. */
    fun getCurrentFaculty(): Faculty {
        val game = getGame()

        require(game.faculties.isNotEmpty()) {
            "There are no players."
        }

        return game.faculties[game.facultyAtTurn]
    }

    /** Returns the remaining action points. */
    fun getRemainingActionPoints(): Int {
        return getCurrentFaculty().actionPoints
    }

    /** Checks whether an action can be performed. */
    fun canPerformAction(cost: Int): Boolean {
        require(cost > 0) {
            "Action cost must be positive."
        }

        return !gameFinished && getRemainingActionPoints() >= cost
    }

    /** Deducts action points after a successful action. */
    fun spendActionPoints(cost: Int) {
        require(cost > 0) {
            "Action cost must be positive."
        }

        require(canPerformAction(cost)) {
            "Not enough action points or game already finished."
        }

        getCurrentFaculty().actionPoints -= cost

        onAllRefreshables {
            refreshAfterActionPointsChanged()
        }
    }

    /** Checks whether all action points have been spent. */
    fun canEndTurn(): Boolean {
        return getRemainingActionPoints() == 0
    }

    /**
     * Starts the final round when the draw stack becomes empty.
     */
    fun checkForEndgame() {
        val game = rootService.currentGame ?: return

        if (game.drawStack.isEmpty() &&
            game.endgameTurnsLeft == -1 &&
            game.faculties.size in 2..4
        ) {
            game.endgameTurnsLeft = game.faculties.size - 1
        }
    }

    /**
     * Ends the current turn and checks whether the game is over.
     * Returns true when the game is finished.
     */
    fun finishTurn(): Boolean {
        val game = getGame()

        if (gameFinished) {
            return true
        }

        require(game.faculties.size in 2..4) {
            "The game requires 2 to 4 players."
        }

        require(canEndTurn()) {
            "All action points must be used before ending the turn."
        }

        checkForEndgame()

        if (game.endgameTurnsLeft == 0) {
            gameFinished = true
            return true
        }

        game.nextFaculty()

        onAllRefreshables {
            refreshAfterTurnChanged()
        }

        return false
    }


    /**
     * Ends the turn using the normal game-flow interface
     * (Change just returns the finishTurn so it acutally can be usable)
     */
    fun endTurn(): Boolean {
       return finishTurn()
    }

    /** Returns true if the game is finished. */
    fun isGameFinished(): Boolean {
        return gameFinished
    }

    /** Resets the endgame state for a new game. */
    fun resetGameFinished() {
        gameFinished = false
    }

    /**
     * Draws the top card and adds it to the current faculty's hand.
     */
    fun drawCard() {
        val game = getGame()

        if (game.drawStack.isEmpty()) {
            return
        }

        val faculty = getCurrentFaculty()
        val card = game.drawStack.pop()
        faculty.handCards.add(card)

        if (game.drawStack.isEmpty() && game.endgameTurnsLeft == -1) {
            game.endgameTurnsLeft = game.faculties.size - 1
        }
    }
}
