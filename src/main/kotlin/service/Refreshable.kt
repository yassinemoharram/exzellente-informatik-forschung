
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
    /**
     * Called when the central literature changed  Implementing classes redraw the row of literature cards.
     * Does nothing by default, so a class only overrides it if it shows the central literature
     */
    fun refreshLiteratureCards() {}
    /**
     * Called when the hand cards of the active player changed. Implementing classes redraw the hand.
     */
    fun refreshHandCardViews() {}

    fun refreshAfterKonkurrenzAusbremsen() {}


    /**
     * gibt eine Fehlermeldung an die GUI weiter
     *GUI zeigt dem Spieler, warum eine Aktion nicht möglich ist
     */
    fun meldeFehler(message: String) {}



}
