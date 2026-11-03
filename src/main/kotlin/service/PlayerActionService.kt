package service

import entity.ResearchCard

/**
 * Verwaltet die Aktionen der Spieler.
 */
class PlayerActionService(
    private val rootService: RootService
) : AbstractRefreshingService() {

    /**
     *Nimmt eine Karte aus der Hand und legt sie auf den Ablagestapel
     */
    fun discardCard(card: ResearchCard) {
        val game = rootService.currentGame

        //Bricht direkt ab (falls noch gar kein Spiel gestartet wurde)
        if (game == null) {
            return
        }

        //holt sich den Spieler, der gerade am Zug ist
        val faculty = rootService.gameService.getCurrentFaculty()

        // nimmt die ausgewählte Karte aus den Handkarten weg
        faculty.handCards.remove(card)

        //legt genau diese Karte oben auf den Ablagestapel
        game.discardStack.push(card)
    }

    /**
     *Der aktuelle Spieler zieht eine Karte und bezahlt dafür 1 AP
     */
    fun neueIdeenGewinnen() {
        val game = rootService.currentGame

        //schickt eine Fehlermeldung an die Oberfläche, wenn noch kein Spiel läuft
        if (game == null) {
            onAllRefreshables {
                meldeFehler("Es wurde noch kein Spiel gestartet.")
            }
            return
        }

        val gameService = rootService.gameService
        val faculty = gameService.getCurrentFaculty()

        // Prüft vorher, ob die Hand voll ist
        if (faculty.handCards.size >= 6) {
            onAllRefreshables {
                meldeFehler("Du hast schon 6 Handkarten.")
            }
            return
        }

        //prüft ob der Spieler genug AP hat
        if (!gameService.canPerformAction(1)) {
            onAllRefreshables {
                meldeFehler("Nicht genug AP vorhanden.")
            }
            return
        }

        // OHNE karten, darf kein AP abgezogen werden bzw kein Aktion
        if (game.drawStack.isEmpty()) {
            onAllRefreshables {
                meldeFehler("Der Nachziehstapel ist leer.")
            }
            return
        }

        // Karte ziehen und 1 AP abziehen
        gameService.drawCard()
        gameService.spendActionPoints(1)

        //sagt der Anzeige Bescheid, dass die Karten auf der Hand neu gezeichnet werden sollen
        onAllRefreshables {
            refreshHandCardViews()
        }
    }

}