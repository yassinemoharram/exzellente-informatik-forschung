
package service

import entity.ResearchCard

/**
 * Verwaltet die Aktionen der Spieler.
 */
class PlayerActionService(
    private val rootService: RootService
) : AbstractRefreshingService() {
    //Speichert die 2 gezogenen Karten, bis der Spieler eine auswählt
    private var strategieKarten: List<ResearchCard>? = null

    /**
     *Prüft, ob der Spieler noch eine der zwei Karten auswählen muss
     *true, wenn der Spieler noch eine Karte auswählen muss
     */
    fun istStrategieAnpassenAktiv(): Boolean {
        return strategieKarten != null
    }

    /**
     * US-13: Literatur nutzen.
     * Eine Karte aus der zentralen Literatur auf den passenden
     * Forschungsstapel legen. Kostet 2 Aktionspunkte.
     */
    fun useLiterature(index: Int) {
        //Keine andere Aktion während Strategie anpassen
        if (istStrategieAnpassenAktiv()) {
            onAllRefreshables {
                meldeFehler("Bitte zuerst Strategie anpassen beenden.")
            }
            return
        }

        val game = checkNotNull(rootService.currentGame) {
            "Kein Spiel gestartet."
        }

        val faculty = game.faculties[game.facultyAtTurn]

        require(faculty.actionPoints >= 2) {
            "Nicht genügend Aktionspunkte."
        }

        require(index in game.centralLiterature.indices) {
            "Keine gültige Literaturkarte ausgewählt."
        }

        val card = game.centralLiterature.removeAt(index)

        faculty.addResearch(card)
        faculty.actionPoints -= 2

        onAllRefreshables {
            refreshLiteratureCards()
            refreshAfterActionPointsChanged()
        }
    }

    /**
     * Nimmt eine Karte aus der Hand und legt sie auf den Ablagestapel.
     * Implementierung aus main.
     */
    fun discardCard(card: ResearchCard) {
        val game = rootService.currentGame

        if (game == null) {
            return
        }

        val faculty = rootService.gameService.getCurrentFaculty()

        faculty.handCards.remove(card)
        game.discardStack.push(card)
    }

    /**
     *Der aktuelle Spieler zieht eine Karte und bezahlt dafür 1 AP
     */
    fun neueIdeenGewinnen() {
        //keine andere Aktion während Strategie anpassen
        if (istStrategieAnpassenAktiv()) {
            onAllRefreshables {
                meldeFehler("Bitte zuerst Strategie anpassen beenden.")
            }
            return
        }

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

        //im Textprotokoll speichern
        rootService.actionLogService.addEntry(
            faculty.name + " hat eine neue Idee gewonnen (1 AP)."
        )

        //sagt der Anzeige Bescheid, dass die Karten auf der Hand neu gezeichnet werden sollen
        onAllRefreshables {
            refreshHandCardViews()
        }
    }


    /**
     * Startet "Strategie anpassen"
     *der Spieler wirft eine Handkarte ab und zieht 2 neue Karten
     */
    fun starteStrategieAnpassen(handkarte: ResearchCard): List<ResearchCard>? {
        val game = rootService.currentGame

        //prüfen ob Spiel läuft
        if (game == null) {
            onAllRefreshables {
                meldeFehler("Es wurde noch kein Spiel gestartet.")
            }
            return null
        }

        val gameService = rootService.gameService
        val faculty = gameService.getCurrentFaculty()

        //Strategie anpassen darf nicht 2 gleichzeitig starten
        if (strategieKarten != null) {
            onAllRefreshables {
                meldeFehler("Strategie anpassen läuft bereits.")
            }
            return null
        }

        //Prüfen ob der Spieler genug AP hat
        if (!gameService.canPerformAction(1)) {
            onAllRefreshables {
                meldeFehler("Nicht genug AP vorhanden.")
            }
            return null
        }

        //prüfen, ob die ausgewählte Karte auf der Hand liegt
        if (!faculty.handCards.contains(handkarte)) {
            onAllRefreshables {
                meldeFehler("Bitte wähle eine Handkarte aus.")
            }
            return null
        }

        //es müssen mindestens 2 Karten im Nachziehstapel sein
        if (game.drawStack.size < 2) {
            onAllRefreshables {
                meldeFehler("Nicht genug Karten im Nachziehstapel.")
            }
            return null
        }

        //die ausgewählte Handkarte abwerfen
        discardCard(handkarte)

        //2 Karten ziehen, aber noch nicht auf die Hand legen
        val karte1 = game.drawStack.pop()
        val karte2 = game.drawStack.pop()

        strategieKarten = listOf(karte1, karte2)

        //prüfen, ob dadurch die letzte Runde beginnt
        gameService.checkForEndgame()

        //Handkarten neu anzeigen
        onAllRefreshables {
            refreshHandCardViews()
        }

        //Die beiden Karten später in der GUI anzeigen
        return strategieKarten
    }


    /**
     * Beendet "Strategie anpassen"
     * eine von den gezogenen Karten wird abgeworfen, die andere behalten
     */
    fun beendeStrategieAnpassen(karteZumAbwerfen: ResearchCard): Boolean {
        val game = rootService.currentGame

        //Prüfen ob ein Spiel läuft
        if (game == null) {
            onAllRefreshables {
                meldeFehler("Es wurde noch kein Spiel gestartet.")
            }
            return false
        }

        //Die 2 gezogenen Karten holen
        val karten = strategieKarten

        if (karten == null) {
            onAllRefreshables {
                meldeFehler("Strategie anpassen wurde noch nicht gestartet.")
            }
            return false
        }

        //prüfen, ob die ausgewählte Karte zu den zwei Karten gehört
        if (!karten.contains(karteZumAbwerfen)) {
            onAllRefreshables {
                meldeFehler("Bitte wähle eine der zwei gezogenen Karten aus.")
            }
            return false
        }

        val gameService = rootService.gameService

        //prüfen, ob noch genug AP vorhanden sind
        if (!gameService.canPerformAction(1)) {
            onAllRefreshables {
                meldeFehler("Nicht genug AP vorhanden.")
            }
            return false
        }

        val faculty = gameService.getCurrentFaculty()

        //die ausgewählte Karte auf den Ablagestapel legen
        game.discardStack.push(karteZumAbwerfen)

        //Die andere Karte behalten
        val karteZumBehalten = if (karteZumAbwerfen == karten[0]) {
            karten[1]
        } else {
            karten[0]
        }

        faculty.handCards.add(karteZumBehalten)

        //1 AP für die Aktion abziehen
        gameService.spendActionPoints(1)


        //im Textprotokoll speichern
        rootService.actionLogService.addEntry(
            faculty.name +  " hat Strategie anpassen ausgeführt (1 AP)."
        )


        //ende!! die 2 Karten müssen nicht mehr gespeichert werden
        strategieKarten = null

        //Handkarten neu anzeigen
        onAllRefreshables {
            refreshHandCardViews()
        }

        //Die Aktion wurde erfolgreich beendet
        return true
    }



}
