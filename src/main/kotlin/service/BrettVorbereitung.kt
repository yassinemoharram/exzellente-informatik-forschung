package service 

import entity.Faculty 
import entity.FacultyGame 
import entity.ResearchArea 
import entity.ResearchCard 
import entity.ResearchTopic 



/**
 * Erstellt ein neues Spielbrett mit Fakultäten, Kartenstapel und ausgeteilten Handkarten.
 */
class BrettVorbereitung {
    val facultyGame = FacultyGame() 
    /**wenn die liste der Spielernamen leer ist, wird eine Ausnahme ausgelöst.*/
    fun prepareBoard(playerNames: List<String>) { 
        require(playerNames.isNotEmpty()) {
            "At least one player name is required." 
        } 
        /*Board zurücksetzen */
        clearStates(facultyGame)

        require(playerNames.size * 5 <= ResearchArea.entries.size * ResearchTopic.entries.size) { 
            "There are not enough cards to deal five cards to every player." 
        } 
        /**
        Erstellt für jeden spieler eine Fakultät
        Erzeugt, mischt und stapelt alle Karten.**/
        playerNames.forEach { facultyGame.faculties.add(Faculty(it)) }

        //Der erste Spieler bekommt zu Beginn seine 2 AP
        facultyGame.faculties[0].resetActionPoints()

        shuffleDeck(generateDeck()).forEach { facultyGame.drawStack.push(it) } 
        /** 
        Wiederholt die Austeilrunde fünfmal.
        Teilt in jeder Runde an jede Fakultät eine Karte aus.
        Nimmt die oberste Karte vom Stapel und legt sie auf die Hand.
        */
        repeat(5) { 
            facultyGame.faculties.forEach { faculty -> 
                faculty.handCards.add(facultyGame.drawStack.pop()) 
            }
        }
        repeat(6) {
            facultyGame.centralLiterature.add(facultyGame.drawStack.pop())
        }

    }
     /**Leert die Zustände des Spiels, um ein neues Spiel zu starten.
         * Setzt den Zugbeginn auf die erste Fakultät zurück
         * Markiert dass das Endspiel noch nicht begonnen hat*/
    fun clearStates(facultyGame: FacultyGame) {
       
        facultyGame.drawStack.clear()
        facultyGame.discardStack.clear() 
        facultyGame.centralLiterature.clear() 
        facultyGame.faculties.clear() 
        facultyGame.facultyAtTurn = 0
        facultyGame.endgameTurnsLeft = -1
    }
    /** Erstellt und gibt ein vollständiges Deck in Enum-Reihenfolge zurück.
     * Durchläuft die Forschungsbereiche in ihrer definierten Reihenfolge.
     * Erstellt pro Bereich eine Karte für jedes Thema.**/
    fun generateDeck(): List<ResearchCard> =
        ResearchArea.entries.flatMap { area ->
            ResearchTopic.entries.map { topic -> ResearchCard(area, topic) }
        } 

    /** Gibt eine zufällige Reihenfolge der Karten zurück, ohne das ursprüngliche Deck zu verändern. */
    fun shuffleDeck(deck: List<ResearchCard>): List<ResearchCard> = deck.shuffled()
}