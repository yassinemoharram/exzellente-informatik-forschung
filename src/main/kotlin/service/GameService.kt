package service

/**
 * Verwaltet den allgemeinen Spielablauf.
 */
class GameService(
    // Holt sich den rootService
    private val rootService: RootService
// automatisches Aktualisieren

) : AbstractRefreshingService()