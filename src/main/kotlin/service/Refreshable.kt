
package service

/**
 * Defines callback methods used to update the GUI when the game state changes.
 *
 * Implementing classes can override the relevant methods to refresh
 * their displayed components after game actions or state changes.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable {

    /**
     * Called when a new action log entry has been added.
     */
    fun refreshAfterLogEntry() {
        // Default implementation
    }

    /**
     * Called when the current player's action points change.
     */
    fun refreshAfterActionPointsChanged() {}

    /**
     * Called when the active player changes.
     */
    fun refreshAfterTurnChanged() {}

    /** Aktualisiert nach einer erfolgreichen Publikation die angezeigten Karten. */
    fun refreshAfterPublication() {}


    /**
    * Called when the literature cards change.
    */
    fun refreshLiteratureCards() {}


    /**
     * Called when the player's hand cards change.
     */
    fun refreshHandCardViews() {}

    /**
     * Called when the draw stack changes.
     * Updates the draw stack display in the GUI.
     */
    fun refreshAfterDrawStackChanged() {}

    /**
     * Called when the discard stack changes.
     * Updates the discard stack display in the GUI.
     */
    fun refreshAfterDiscardStackChanged() {}

    /**
     * Called after the action "Konkurrenz ausbremsen".
     */
    fun refreshAfterKonkurrenzAusbremsen() {}

    /**
     * Notifies the GUI about an invalid or unsuccessful game action.
     *
     * Allows the GUI to display an error message explaining
     * why the requested action could not be performed.
     *
     * @param message the error message to display to the player
     */
    fun meldeFehler(message: String) {}
}
