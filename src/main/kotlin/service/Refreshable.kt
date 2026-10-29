package service

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
<<<<<<< src/main/kotlin/service/Refreshable.kt
interface Refreshable {

    /**
     * Called when the current player's action points change.
     */
    fun refreshAfterActionPointsChanged() {}

    /**
     * Called when the turn switches to the next player.
     */
    fun refreshAfterTurnChanged() {}
=======
interface Refreshable {

    fun refreshAfterActionPointsChanged() {}

    fun refreshAfterTurnChanged() {}

    fun refreshLiteratureCards() {}

    fun refreshHandCardViews() {}
}