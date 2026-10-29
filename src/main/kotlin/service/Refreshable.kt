
package service

/**
 * @see AbstractRefreshingService
 */
interface Refreshable {

    /**
     * Called when a new action log entry has been added.
     */
    fun refreshAfterLogEntry() {
        // Default implementation
    }

    fun refreshLiteratureCards() {}

    fun refreshHandCardViews() {}
}
