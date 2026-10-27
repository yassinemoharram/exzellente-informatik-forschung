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

        // Prüft ob der Stapel überhaupt noch Karten hat
        // Wenn nicht=> gibt es direkt eine Fehlermeldungg
        check(game.drawStack.isNotEmpty()) {
            "Der Nachziehstapel ist leer"
        }
        // pop() entfernt die oberste Karte aus dem stapel und und gibt sie zurück
        return game.drawStack.pop()
    }
}