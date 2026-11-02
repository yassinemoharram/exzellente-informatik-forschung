package service

/**
 * Speichert die ausgeführten Spielaktionen.
 */
class ActionLogService : AbstractRefreshingService() {

    private val entries = mutableListOf<String>()

    /**
     * Speichert eine neue Aktion im Protokoll.
     */
    fun addEntry(message: String) {
        entries.add(message)

        onAllRefreshables {
            refreshAfterLogEntry()
        }
    }

    /**
     * Gibt alle gespeicherten Aktionen zurück.
     */
    fun getEntries(): List<String> {
        return entries.toList()
    }
}
