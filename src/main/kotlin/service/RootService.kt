package service

import entity.FacultyGame

// Der Hauptservice der alle anderen Services und das laufende Spiel zusammenhält
class RootService {

    // Unterservices erstellen und mit diesem RootService verbinden
    val gameService = GameService(this)
    val playerActionService = PlayerActionService(this)

    // Das aktuelle Spiel (am Anfang noch null, also noch kein Spiel gestartet)
    var currentGame: FacultyGame? = null

    // Fügt ein Refreshable bei allen Services hinzu
    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
    }

    // Fügt mehrere Refreshables auf einmal hinzu
    fun addRefreshables(vararg newRefreshables: Refreshable) {
        newRefreshables.forEach { addRefreshable(it) }

    }
}