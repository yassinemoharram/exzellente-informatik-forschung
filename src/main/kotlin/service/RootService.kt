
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
     * Registers a refreshable with all game services.
     *
     * @param newRefreshable the refreshable to register
     */
    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
        actionLogService.addRefreshable(newRefreshable)
    }

    /**
     * Registers multiple refreshables with all game services.
     *
     * @param newRefreshables the refreshables to register
     */
    fun addRefreshables(vararg newRefreshables: Refreshable) {
        newRefreshables.forEach { addRefreshable(it) }
    }
}
