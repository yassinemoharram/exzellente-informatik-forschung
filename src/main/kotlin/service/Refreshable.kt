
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

    /** Called when the current player's action points change. */
    fun refreshAfterActionPointsChanged() {}

    /** Called when the active player changes. */
    fun refreshAfterTurnChanged() {}

    /** Called when the literature cards change. */
    fun refreshLiteratureCards() {}

    /** Called when the player's hand cards change. */
    fun refreshHandCardViews() {}

    /** Called after the action "Konkurrenz ausbremsen". */
    fun refreshAfterKonkurrenzAusbremsen() {}


    /**
     * gibt eine Fehlermeldung an die GUI weiter
     *GUI zeigt dem Spieler, warum eine Aktion nicht möglich ist
     */
    fun meldeFehler(message: String) {}



}

