
package service

/**
 * Manages the action log of the game.
 *
 * Stores performed game actions in chronological order
 * and notifies registered refreshables whenever a new
 * action is added to the log.
 */
class ActionLogService : AbstractRefreshingService() {

    private val entries = mutableListOf<String>()

    /**
     * Adds a new action message to the game log.
     *
     * After storing the message, all registered refreshables
     * are notified about the new log entry.
     *
     * @param message the description of the performed game action
     */
    fun addEntry(message: String) {
        entries.add(message)

        onAllRefreshables {
            refreshAfterLogEntry()
        }
    }

    /**
     * Returns all stored action log entries in chronological order.
     *
     * A copy of the entry list is returned to prevent external
     * modifications to the internal log.
     *
     * @return a list containing all recorded game actions
     */
    fun getEntries(): List<String> {
        return entries.toList()
    }
}
