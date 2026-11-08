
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

    /** Aktualisiert nach einer erfolgreichen Publikation die angezeigten Karten. */
    fun refreshAfterPublication() {}

    fun refreshLiteratureCards() {}

    fun refreshHandCardViews() {}

    fun refreshAfterDrawStackChanged() {}

    fun refreshAfterDiscardStackChanged() {}

    fun refreshAfterKonkurrenzAusbremsen() {}


    /**
     * gibt eine Fehlermeldung an die GUI weiter
     *GUI zeigt dem Spieler, warum eine Aktion nicht möglich ist
     */
    fun meldeFehler(message: String) {}



}
