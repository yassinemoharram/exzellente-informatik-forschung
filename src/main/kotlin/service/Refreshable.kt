package service
interface Refreshable {

    fun refreshAfterActionPointsChanged() {}

    fun refreshAfterTurnChanged() {}

    fun refreshLiteratureCards() {}

    fun refreshHandCardViews() {}

    /**
     * gibt eine Fehlermeldung an die GUI weiter
     *GUI zeigt dem Spieler, warum eine Aktion nicht möglich ist
     */
    fun meldeFehler(message: String) {}
}