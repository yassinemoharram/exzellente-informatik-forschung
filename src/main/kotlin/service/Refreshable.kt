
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

    fun refreshAfterActionPointsChanged() {}

    fun refreshAfterTurnChanged() {}


    fun refreshLiteratureCards() {}

    fun refreshHandCardViews() {}

    fun refreshAfterKonkurrenzAusbremsen() {}




}

