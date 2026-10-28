package service

import entity.ResearchCard

/**
 *Verwaltet den allgemeinen Spielablauf
 */

class GameService(
    private val rootService: RootService
) : AbstractRefreshingService() {
    /**
     *zieht eine Karte vom Nachziehstapel und gibt sie zurück
     *Die aufrufende Spielaktion soll AP, Handkartenlimit und weitere Spielregeln prüfen...
     *Sie entscheidet auch, wohin die gezogene Karte gelegt wird
     */
    fun drawCard(): ResearchCard {
        //holt das aktuelle Spiel und falls noch keins gestartet => bricht mit Fehlermeldung ab
        val game = rootService.currentGame
            ?: error("Es wurde noch kein Spiel gestartet")

        //!!Zusätzliche Absicherung!! Also falls der Nachziehstapel leer ist
        //Die Spielaktionen sollen vorher prüfen ob Ziehen erlaubt ist und bei ungültigen Aktionen eine Meldung in der GUI anzeigen
        check(game.drawStack.isNotEmpty()) {
            "Der Nachziehstapel ist leer"
        }
        // pop() entfernt die oberste Karte aus dem stapel und und gibt sie zurück
        return game.drawStack.pop()
    }
}