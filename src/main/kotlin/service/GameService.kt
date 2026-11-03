package service

import entity.Faculty
import entity.FacultyGame

/**
 * Manages player turns and action points.
 * Notifies the GUI when the game state changes.
 */
class GameService(
    private val rootService: RootService
) : AbstractRefreshingService() {

    /** Creates a new game and makes it available through the root service. */
    fun startNewGame(): FacultyGame {
        val game = FacultyGame()
        rootService.currentGame = game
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

        return getRemainingActionPoints() >= cost
    }

    /** Deducts action points after a successful action. */
    fun spendActionPoints(cost: Int) {
        require(cost > 0) {
            "Action cost must be positive."
        }

        require(canPerformAction(cost)) {
            "Not enough action points."
        }

        getCurrentFaculty().actionPoints -= cost

        onAllRefreshables {
            refreshAfterActionPointsChanged()
        }
    }

    /** Checks whether the current player can end their turn. */
    fun canEndTurn(): Boolean {
        return getRemainingActionPoints() == 0
    }

    /** Ends the current turn and switches to the next player. */
    fun endTurn() {
        val game = getGame()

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

    /**
     *Zieht die oberste Karte vom Stapel und legt sie auf die Hand der aktuellen Fakultät
     * Wenn der Stapel leer ist, passiert einfach nichts. Zieht man die letzte Karte=>startet die letzte Runde
     *Bricht mit einer Fehlermeldung (IllegalStateException) ab, falls noch gar kein Spiel gestartet wurde
     */
    fun drawCard() {
        val game = getGame()

        // Wenn keine Karte mehr da ist, brechen wir hier direkt ab und machen nichts
        if (game.drawStack.isEmpty()) {
            return
        }

        //holt die Fakultät (Spieler) die gerade am Zug ist
        val faculty = getCurrentFaculty()

        //nimmt die oberste Karte vom Stapel weg und fügt sie direkt den Handkarten hinzu
        val card = game.drawStack.pop()
        faculty.handCards.add(card)

        // Wenn wir gerade die letzte Karte gezogen haben (Also stapel ist jetzt leer )
        //und die letzte Runde noch nicht läuft (-1), dann starten wir sie jetzt
        if (game.drawStack.isEmpty() && game.endgameTurnsLeft == -1) {
            game.endgameTurnsLeft = game.faculties.size
        }

    }
}