package service

import entity.FacultyGame
/**
 * Central service for managing the game services.
 */
class RootService {

    // Game services
    val gameService = GameService(this)
    val playerActionService = PlayerActionService(this)

    // Action log service (US-8)
    val actionLogService = ActionLogService()

    // Current game
    var currentGame: FacultyGame? = null

    /**
     * Register a refreshable with all services
      */
    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
        actionLogService.addRefreshable(newRefreshable)
    }

    /**
     * Register multiple refreshables
      */
    fun addRefreshables(vararg newRefreshables: Refreshable) {
        newRefreshables.forEach { addRefreshable(it) }
    }
}
