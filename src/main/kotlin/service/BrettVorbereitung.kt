package service 

import entity.Faculty 
import entity.FacultyGame 
import entity.ResearchArea 
import entity.ResearchCard 
import entity.ResearchTopic 




class BrettVorbereitung { 
    val facultyGame = FacultyGame() 

    fun prepareBoard(playerNames: List<String>) { 
        require(playerNames.isNotEmpty()) { //wenn die liste der Spielernamen leer ist, wird eine Ausnahme ausgelöst.
            "At least one player name is required." 
        } 

        ClearStates(facultyGame)

        require(playerNames.size * 5 <= ResearchArea.entries.size * ResearchTopic.entries.size) { 
            "There are not enough cards to deal five cards to every player." 
        } 

        playerNames.forEach { facultyGame.faculties.add(Faculty(it)) } // Erstellt für jeden spieler eine Fakultät
        shuffleDeck(generateDeck()).forEach { facultyGame.drawStack.push(it) } // Erzeugt, mischt und stapelt alle Karten.

        repeat(5) { // Wiederholt die Austeilrunde fünfmal.
            facultyGame.faculties.forEach { faculty -> // Teilt in jeder Runde an jede Fakultät eine Karte aus.
                faculty.handCards.add(facultyGame.drawStack.pop()) // Nimmt die oberste Karte vom Stapel und legt sie auf die Hand.
            }
        }
    }
    
    fun ClearStates(facultyGame: FacultyGame) { 
    //Leert die Zustände des Spiels, um ein neues Spiel zu starten.
        facultyGame.drawStack.clear()
        facultyGame.discardStack.clear() 
        facultyGame.centralLiterature.clear() 
        facultyGame.faculties.clear() 
        facultyGame.facultyAtTurn = 0 // Setzt den Zugbeginn auf die erste Fakultät zurück
        facultyGame.endgameTurnsLeft = -1 // Markiert dass das Endspiel noch nicht begonnen hat
    }
    fun generateDeck(): List<ResearchCard> = // Erstellt und gibt ein vollständiges Deck in Enum-Reihenfolge zurück.
        ResearchArea.entries.flatMap { area -> // Durchläuft die Forschungsbereiche in ihrer definierten Reihenfolge.
            ResearchTopic.entries.map { topic -> ResearchCard(area, topic) } // Erstellt pro Bereich eine Karte für jedes Thema.
        } 

    fun shuffleDeck(deck: List<ResearchCard>): List<ResearchCard> = deck.shuffled() 
} 