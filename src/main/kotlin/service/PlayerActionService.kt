package service
/**
 * Verwaltet die Aktionen der Spieler.
 */
class PlayerActionService(
    // Holt sich rootService
    private val rootService: RootService
//  automatische Aktualisieren
) : AbstractRefreshingService()