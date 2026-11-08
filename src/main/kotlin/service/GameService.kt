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
    /** it is not used yet
    /** Creates a new game and makes it available through the root service. */
    fun startNewGame(): FacultyGame {
        val game = FacultyGame()
        rootService.currentGame = game
        gameFinished = false
        return game
    }*/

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

    /** Checks whether all action points have been spent or the player's hand is empty
     * and there are no cards left in the draw stack
     * and the player still has action points
     * */
    fun canEndTurn(): Boolean {
        val game = getGame()
        val faculty = getCurrentFaculty()
        val ap = faculty.actionPoints

        if (ap == 0) return true

        val canDraw = ap >= 1 &&
                game.drawStack.isNotEmpty() &&
                faculty.handCards.size < 6

        /** Research and strategy both need a hand card and 1 AP */
        val canPlayFromHand = ap >= 1 && faculty.handCards.isNotEmpty()

        val canUseLiterature = ap >= 2 && game.centralLiterature.isNotEmpty()

        val canSlowOpponent = ap >= 2 && game.faculties
            .filter { it !== faculty }
            .any { opponent ->
                opponent.researchActivity.values.any { it.isNotEmpty() }
            }

        // TODO: Add a publish check here too if publishing is implemented:*/
        /** ap >= 2 && faculty.researchActivity.values.any { it.size >= 2 }*/

        return !(canDraw || canPlayFromHand || canUseLiterature || canSlowOpponent)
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
     * (Change just returns the finishTurn so it actually can be usable)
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
